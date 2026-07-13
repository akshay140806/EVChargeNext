package com.evchargenext.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.evchargenext.app.data.model.ExpenseRecord
import com.evchargenext.app.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AnalyticsUiState(
    val weeklyTotal: Double = 0.0,
    val monthlyTotal: Double = 0.0,
    val yearlyTotal: Double = 0.0,
    val weeklyCount: Int = 0,
    val monthlyCount: Int = 0,
    val yearlyCount: Int = 0,
    val recentExpenses: List<ExpenseRecord> = emptyList(),
    val isLoading: Boolean = true
)

class AnalyticsViewModel : ViewModel() {
    private val repository = ExpenseRepository()

    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    val expenses: StateFlow<List<ExpenseRecord>> = repository.getExpensesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val summary: StateFlow<ExpenseRepository.ExpenseSummary> = expenses.map { records ->
        repository.calculateSummary(records)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExpenseRepository.ExpenseSummary())

    val weeklyBreakdown: StateFlow<List<ExpenseRecord>> = expenses.map { records ->
        val now = System.currentTimeMillis()
        val weekAgo = now - 7 * 24 * 60 * 60 * 1000L
        records.filter { it.timestamp >= weekAgo }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monthlyBreakdown: StateFlow<List<ExpenseRecord>> = expenses.map { records ->
        val now = System.currentTimeMillis()
        val monthAgo = now - 30 * 24 * 60 * 60 * 1000L
        records.filter { it.timestamp >= monthAgo }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.loadExpenses()
            summary.collect { s ->
                _uiState.value = _uiState.value.copy(
                    weeklyTotal = s.weeklyTotal,
                    monthlyTotal = s.monthlyTotal,
                    yearlyTotal = s.yearlyTotal,
                    weeklyCount = s.weeklyCount,
                    monthlyCount = s.monthlyCount,
                    yearlyCount = s.yearlyCount,
                    isLoading = false
                )
            }
        }
        viewModelScope.launch {
            expenses.collect { e ->
                _uiState.value = _uiState.value.copy(recentExpenses = e.take(20))
            }
        }
    }

    fun addExpense(record: ExpenseRecord) {
        viewModelScope.launch {
            repository.addExpense(record)
        }
    }
}
