package com.example.expensetracker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.data.Transaction
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: ExpenseViewModel) {
    val balance by vm.monthBalance.collectAsState()
    val income by vm.monthIncome.collectAsState()
    val expense by vm.monthExpense.collectAsState()
    val list by vm.allTransactions.collectAsState()
    val fmt = remember { NumberFormat.getCurrencyInstance(Locale("vi", "VN")) }
    val df = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    var showDelete by remember { mutableStateOf<Transaction?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Tổng quan tháng này", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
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
                    Column {
                        Text("Chi tiêu", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                        Text(fmt.format(expense), color = Color(0xFFFF8A80), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("Giao dịch gần đây", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        if (list.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Chưa có giao dịch nào", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(list, key = { it.id }) { t ->
                    TransactionRow(t, fmt, df) { showDelete = t }
                }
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
            val tint = if (isIncome) Color(0xFF2E7D32) else Color(0xFFC62828)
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
