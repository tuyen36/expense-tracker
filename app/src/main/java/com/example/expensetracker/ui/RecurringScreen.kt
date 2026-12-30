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
import com.example.expensetracker.data.EXPENSE_CATEGORIES
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun RecurringScreen(vm: ExpenseViewModel, onBack: () -> Unit) {
    val list by vm.recurrings.collectAsState()
    val fmt = remember { NumberFormat.getCurrencyInstance(Locale("vi", "VN")) }
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) }
                Text("Giao dịch định kỳ", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                Button(onClick = { showAdd = true }) {
                    Icon(Icons.Default.Add, null)
                    Spacer(Modifier.width(4.dp))
                    Text("Thêm")
                }
            }
        }

        item {
            Text(
                "Các giao dịch này sẽ tự động được ghi vào ngày bạn chọn mỗi tháng (tiền nhà, hóa đơn, subscription...).",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (list.isEmpty()) {
            item {
                Card(shape = RoundedCornerShape(12.dp)) {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Repeat, null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        Text("Chưa có giao dịch định kỳ", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        } else {
            items(list, key = { it.id }) { r ->
                Card(shape = RoundedCornerShape(12.dp)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Repeat, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(r.category, fontWeight = FontWeight.SemiBold)
                            Text("Ngày ${r.dayOfMonth} hàng tháng", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (r.note.isNotBlank()) Text(r.note, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(fmt.format(r.amount), fontWeight = FontWeight.SemiBold, color = if (r.type == "INCOME") IncomeGreen else ExpenseRed)
                        IconButton(onClick = { vm.deleteRecurring(r) }) {
                            Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var amount by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var day by remember { mutableStateOf("1") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Thêm giao dịch định kỳ") },
            text = {
                Column {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it.filter { c -> c.isDigit() } },
                        label = { Text("Số tiền") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Phân loại", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(4.dp))
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        EXPENSE_CATEGORIES.forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c, fontSize = 12.sp) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Ghi chú") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = day,
                        onValueChange = { day = it.filter { c -> c.isDigit() } },
                        label = { Text("Ngày trong tháng (1-28)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val a = amount.toDoubleOrNull()
                    val d = day.toIntOrNull()?.coerceIn(1, 28)
                    if (a != null && a > 0 && category.isNotBlank() && d != null) {
                        vm.addRecurring(a, "EXPENSE", category, note, d)
                        showAdd = false
                    }
                }) { Text("Lưu") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Hủy") } }
        )
    }
}
