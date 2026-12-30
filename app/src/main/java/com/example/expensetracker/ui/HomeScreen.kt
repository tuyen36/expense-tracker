package com.example.expensetracker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.data.Transaction
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: ExpenseViewModel, onOpenRecurring: () -> Unit = {}) {
    val balance by vm.monthBalance.collectAsState()
    val income by vm.monthIncome.collectAsState()
    val expense by vm.monthExpense.collectAsState()
    val lastExpense by vm.lastMonthExpense.collectAsState()
    val list by vm.filteredTransactions.collectAsState()
    val query by vm.searchQuery.collectAsState()
    val filterType by vm.filterType.collectAsState()
    val budgets by vm.budgets.collectAsState()
    val spentMap by vm.categorySpent.collectAsState()

    val fmt = remember { NumberFormat.getCurrencyInstance(Locale("vi", "VN")) }
    val df = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    var showDelete by remember { mutableStateOf<Transaction?>(null) }

    val overBudget = budgets.filter { b ->
        val spent = spentMap[b.category] ?: 0.0
        spent > b.limitAmount
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Tổng quan tháng này", style = MaterialTheme.typography.titleMedium)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("Số dư", color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                    Text(
                        fmt.format(balance),
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Thu nhập", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                            Text(fmt.format(income), color = Color(0xFFB9F6CA), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Chi tiêu", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                            Text(fmt.format(expense), color = Color(0xFFFF8A80), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                            if (lastExpense > 0) {
                                val pct = ((expense - lastExpense) / lastExpense * 100).toInt()
                                val arrow = if (pct >= 0) "▲" else "▼"
                                val col = if (pct >= 0) Color(0xFFFF8A80) else Color(0xFFB9F6CA)
                                Text("$arrow ${abs(pct)}% so với tháng trước", color = col, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }

        if (overBudget.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = WarningOrange.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, null, tint = WarningOrange)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "${overBudget.size} danh mục đã vượt ngân sách: ${overBudget.joinToString { it.category }}",
                            fontSize = 13.sp,
                            color = WarningOrange
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { vm.setSearchQuery(it) },
                placeholder = { Text("Tìm theo phân loại hoặc ghi chú...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { vm.setSearchQuery("") }) {
                            Icon(Icons.Default.Clear, null)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL" to "Tất cả", "EXPENSE" to "Chi", "INCOME" to "Thu").forEach { (t, label) ->
                    FilterChip(
                        selected = filterType == t,
                        onClick = { vm.setFilterType(t) },
                        label = { Text(label) }
                    )
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { onOpenRecurring() }) {
                    Icon(Icons.Default.Repeat, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Định kỳ")
                }
            }
        }

        item {
            Text("Giao dịch (${list.size})", style = MaterialTheme.typography.titleMedium)
        }

        if (list.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    Text("Không có giao dịch nào", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            items(list, key = { it.id }) { t ->
                TransactionRow(t, fmt, df) { showDelete = t }
            }
        }
    }

    showDelete?.let { t ->
        AlertDialog(
            onDismissRequest = { showDelete = null },
            title = { Text("Xóa giao dịch") },
            text = { Text("Bạn có chắc muốn xóa giao dịch này?\n${t.category} - ${fmt.format(t.amount)}") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteTransaction(t)
                    showDelete = null
                }) { Text("Xóa", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = null }) { Text("Hủy") }
            }
        )
    }
}

@Composable
private fun TransactionRow(t: Transaction, fmt: NumberFormat, df: SimpleDateFormat, onClick: () -> Unit) {
    val isIncome = t.type == "INCOME"
    val tint = if (isIncome) IncomeGreen else ExpenseRed
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val icon = if (isIncome) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward
            Icon(icon, null, tint = tint)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(t.category, fontWeight = FontWeight.SemiBold)
                Text(df.format(Date(t.timestamp)), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (t.note.isNotBlank()) {
                    Text(t.note, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
            Text(
                (if (isIncome) "+" else "-") + fmt.format(t.amount),
                color = tint,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
