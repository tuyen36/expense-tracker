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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.data.Budget
import com.example.expensetracker.data.EXPENSE_CATEGORIES
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun BudgetScreen(vm: ExpenseViewModel) {
    val budgets by vm.budgets.collectAsState()
    val spentMap by vm.categorySpent.collectAsState()
    val fmt = remember { NumberFormat.getCurrencyInstance(Locale("vi", "VN")) }
    var showDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Ngân sách tháng", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                Button(onClick = { showDialog = true }) {
                    Icon(Icons.Default.Add, null)
                    Spacer(Modifier.width(4.dp))
                    Text("Đặt")
                }
            }
        }

        if (budgets.isEmpty()) {
            item {
                Card(shape = RoundedCornerShape(12.dp)) {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Savings, null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        Text("Chưa đặt ngân sách", style = MaterialTheme.typography.titleMedium)
                        Text("Nhấn nút 'Đặt' để bắt đầu theo dõi chi tiêu theo danh mục", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(budgets, key = { it.category }) { b ->
                val spent = spentMap[b.category] ?: 0.0
                val progress = (spent / b.limitAmount).coerceIn(0.0, 1.0).toFloat()
                val over = spent > b.limitAmount
                val warn = spent > b.limitAmount * 0.8 && !over
                val barColor = when {
                    over -> BudgetOver
                    warn -> BudgetWarn
                    else -> BudgetSafe
                }
                Card(shape = RoundedCornerShape(12.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(b.category, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            IconButton(onClick = { vm.deleteBudget(b) }) {
                                Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(10.dp),
                            color = barColor,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Đã chi: ${fmt.format(spent)}", fontSize = 13.sp, color = barColor)
                            Text("Hạn mức: ${fmt.format(b.limitAmount)}", fontSize = 13.sp)
                        }
                        if (over) {
                            Text("Vượt ${fmt.format(spent - b.limitAmount)}", fontSize = 12.sp, color = BudgetOver, fontWeight = FontWeight.SemiBold)
                        } else {
                            Text("Còn lại: ${fmt.format(b.limitAmount - spent)}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        var cat by remember { mutableStateOf("") }
        var limit by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Đặt ngân sách") },
            text = {
                Column {
                    Text("Chọn danh mục", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(8.dp))
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EXPENSE_CATEGORIES.forEach { c ->
                            FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c) })
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = limit,
                        onValueChange = { limit = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Hạn mức (VND)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val l = limit.toDoubleOrNull()
                    if (cat.isNotBlank() && l != null && l > 0) {
                        vm.setBudget(cat, l)
                        showDialog = false
                    }
                }) { Text("Lưu") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Hủy") }
            }
        )
    }
}
