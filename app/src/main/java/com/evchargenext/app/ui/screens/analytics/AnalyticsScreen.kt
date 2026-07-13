package com.evchargenext.app.ui.screens.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.evchargenext.app.data.model.ExpenseRecord
import com.evchargenext.app.ui.viewmodel.AnalyticsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(onBack: () -> Unit) {
    val vm: AnalyticsViewModel = viewModel()
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    var selectedPeriod by remember { mutableStateOf(0) }

    val weeklyExpenses by vm.weeklyBreakdown.collectAsStateWithLifecycle()
    val monthlyExpenses by vm.monthlyBreakdown.collectAsStateWithLifecycle()
    val displayExpenses = remember(selectedPeriod, weeklyExpenses, monthlyExpenses, uiState.recentExpenses) {
        when (selectedPeriod) {
            0 -> weeklyExpenses
            1 -> monthlyExpenses
            else -> uiState.recentExpenses
        }
    }

    Scaffold(
        containerColor = Color(0xFFF9FAFB),
        topBar = {
            TopAppBar(
                title = { Text("Expense Analytics", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFF111827)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color(0xFF111827))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF10B981))
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text("Spending Overview", style = MaterialTheme.typography.titleMedium, color = Color(0xFF111827), fontWeight = FontWeight.Bold)
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ExpenseSummaryCard(
                            modifier = Modifier.weight(1f),
                            title = "Weekly",
                            amount = uiState.weeklyTotal,
                            count = uiState.weeklyCount,
                            color = Color(0xFF10B981)
                        )
                        ExpenseSummaryCard(
                            modifier = Modifier.weight(1f),
                            title = "Monthly",
                            amount = uiState.monthlyTotal,
                            count = uiState.monthlyCount,
                            color = Color(0xFF10B981)
                        )
                        ExpenseSummaryCard(
                            modifier = Modifier.weight(1f),
                            title = "Yearly",
                            amount = uiState.yearlyTotal,
                            count = uiState.yearlyCount,
                            color = Color(0xFF10B981)
                        )
                    }
                }

                item {
                    Spacer(Modifier.height(8.dp))
                    Text("Recent Activity", style = MaterialTheme.typography.titleMedium, color = Color(0xFF111827), fontWeight = FontWeight.Bold)
                }

                item {
                    TabRow(
                        selectedTabIndex = selectedPeriod,
                        containerColor = Color.White,
                        contentColor = Color(0xFF10B981)
                    ) {
                        listOf("Weekly", "Monthly", "Yearly").forEachIndexed { i, label ->
                            Tab(
                                selected = selectedPeriod == i,
                                onClick = { selectedPeriod = i },
                                text = {
                                    Text(label, fontWeight = if (selectedPeriod == i) FontWeight.Bold else FontWeight.Normal,
                                        style = MaterialTheme.typography.labelLarge)
                                }
                            )
                        }
                    }
                }

                if (displayExpenses.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("💰", fontSize = 36.sp)
                                Spacer(Modifier.height(8.dp))
                                Text("No expenses yet", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF6B7280))
                                Text("Your charging sessions will appear here", style = MaterialTheme.typography.bodySmall, color = Color(0xFF6B7280))
                            }
                        }
                    }
                } else {
                    items(displayExpenses, key = { it.id.ifBlank { it.hashCode().toString() } }) { expense ->
                        ExpenseItem(expense)
                    }
                }

                item {
                    Spacer(Modifier.height(8.dp))
                    Text("Quick Stats", style = MaterialTheme.typography.titleMedium, color = Color(0xFF111827), fontWeight = FontWeight.Bold)
                }

                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            val avgCost = if (uiState.monthlyCount > 0) "₹${"%.0f".format(uiState.monthlyTotal / uiState.monthlyCount)}" else "₹0"
                            StatRow("Avg Cost / Session", avgCost)
                            StatRow("Total Sessions (Monthly)", "${uiState.monthlyCount}")
                            StatRow("Total Sessions (Yearly)", "${uiState.yearlyCount}")
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun ExpenseSummaryCard(
    modifier: Modifier = Modifier,
    title: String,
    amount: Double,
    count: Int,
    color: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("₹${"%.0f".format(amount)}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color)
            Spacer(Modifier.height(4.dp))
            Text("$count sessions", style = MaterialTheme.typography.labelSmall, color = color.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun ExpenseItem(expense: ExpenseRecord) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.getDefault()) }
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(42.dp).clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFECFDF5)),
                contentAlignment = Alignment.Center
            ) {
                Text("⚡", fontSize = 20.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(expense.stationName.ifBlank { expense.network },
                    style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF111827))
                Text(expense.network, style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF6B7280))
                Text(dateFormat.format(Date(expense.timestamp)),
                    style = MaterialTheme.typography.labelSmall, color = Color(0xFF6B7280))
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("₹${"%.0f".format(expense.costRs)}",
                    fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                if (expense.energyKwh > 0) {
                    Text("${"%.1f".format(expense.energyKwh)} kWh",
                        style = MaterialTheme.typography.labelSmall, color = Color(0xFF6B7280))
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF6B7280))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
    }
}