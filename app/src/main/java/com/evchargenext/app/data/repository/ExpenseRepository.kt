package com.evchargenext.app.data.repository

import com.evchargenext.app.data.model.ExpenseRecord
import com.evchargenext.app.data.remote.ApiClient
import com.evchargenext.app.data.remote.ExpenseRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

class ExpenseRepository {
    private val api = ApiClient.apiService

    private val _expenses = MutableStateFlow<List<ExpenseRecord>>(emptyList())

    fun getExpensesFlow(): Flow<List<ExpenseRecord>> = _expenses.asStateFlow()

    data class ExpenseSummary(
        val weeklyTotal: Double = 0.0,
        val monthlyTotal: Double = 0.0,
        val yearlyTotal: Double = 0.0,
        val weeklyCount: Int = 0,
        val monthlyCount: Int = 0,
        val yearlyCount: Int = 0
    )

    suspend fun loadExpenses() {
        try {
            val response = api.getExpenses()
            if (response.isSuccessful) {
                val body = response.body()
                _expenses.value = body?.expenses?.map { e ->
                    e.copy(timestamp = e.timestamp)
                } ?: emptyList()
            }
        } catch (_: Exception) {}
    }

    suspend fun addExpense(record: ExpenseRecord) {
        try {
            val request = ExpenseRequest(
                stationId = record.stationId,
                stationName = record.stationName,
                network = record.network,
                energyKwh = record.energyKwh,
                costRs = record.costRs,
                category = record.category
            )
            api.addExpense(request)
            loadExpenses()
        } catch (_: Exception) {}
    }

    suspend fun deleteExpense(id: String) {
        try {
            api.deleteExpense(id)
            loadExpenses()
        } catch (_: Exception) {}
    }

    fun calculateSummary(records: List<ExpenseRecord>): ExpenseSummary {
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance()

        cal.timeInMillis = now
        cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
        val weekStart = cal.timeInMillis
        cal.add(Calendar.WEEK_OF_YEAR, 1)
        val weekEnd = cal.timeInMillis

        cal.timeInMillis = now
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val monthStart = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        val monthEnd = cal.timeInMillis

        cal.timeInMillis = now
        cal.set(Calendar.DAY_OF_YEAR, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val yearStart = cal.timeInMillis
        cal.add(Calendar.YEAR, 1)
        val yearEnd = cal.timeInMillis

        var weekly = 0.0
        var monthly = 0.0
        var yearly = 0.0
        var wCount = 0
        var mCount = 0
        var yCount = 0

        records.forEach { r ->
            when {
                r.timestamp in weekStart..weekEnd -> { weekly += r.costRs; wCount++ }
                r.timestamp in monthStart..monthEnd -> { monthly += r.costRs; mCount++ }
                r.timestamp in yearStart..yearEnd -> { yearly += r.costRs; yCount++ }
            }
        }

        return ExpenseSummary(weekly, monthly, yearly, wCount, mCount, yCount)
    }
}
