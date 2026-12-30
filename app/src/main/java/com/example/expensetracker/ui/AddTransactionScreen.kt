package com.example.expensetracker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.example.expensetracker.data.INCOME_CATEGORIES

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun AddTransactionScreen(vm: ExpenseViewModel, onDone: () -> Unit) {
    var type by remember { mutableStateOf("EXPENSE") }
    var amountText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var selectedWalletId by remember { mutableStateOf(1L) }
    val wallets by vm.wallets.collectAsState()

    // Natural-language quick input: "phở 45k" -> auto parse
    var quickInput by remember { mutableStateOf("") }
    fun parseQuick(input: String) {
        val s = input.lowercase().trim()
        val numRegex = Regex("([0-9]+(?:[.,][0-9]+)?)\\s*(k|nghìn|tr|triệu)?")
        val m = numRegex.find(s) ?: return
        val raw = m.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return
        val unit = m.groupValues[2]
        val amount = when (unit) {
            "k", "nghìn" -> raw * 1000
            "tr", "triệu" -> raw * 1_000_000
            else -> raw
        }
        amountText = amount.toLong().toString()
        val rest = s.removeRange(m.range).trim()
        if (rest.isNotBlank()) {
            // Try match category
            val matched = EXPENSE_CATEGORIES.find { it.equals(rest, ignoreCase = true) }
                ?: INCOME_CATEGORIES.find { it.equals(rest, ignoreCase = true) }
            if (matched != null) {
                category = matched
            } else {
                note = rest
            }
        }
    }

    val categories = if (type == "EXPENSE") EXPENSE_CATEGORIES else INCOME_CATEGORIES

    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(androidx.compose.foundation.rememberScrollState())) {
        Text("Thêm giao dịch", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        // Natural language quick input
        OutlinedTextField(
            value = quickInput,
            onValueChange = { quickInput = it },
            label = { Text("Nhập nhanh (vd: phở 45k)") },
            trailingIcon = {
                IconButton(onClick = { parseQuick(quickInput) }) {
                    Icon(Icons.Default.AutoFixHigh, null)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        // Type toggle
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("EXPENSE" to "Chi tiêu", "INCOME" to "Thu nhập").forEach { (t, label) ->
                val selected = type == t
                Button(
                    onClick = { type = t; category = "" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selected) {
                            if (t == "INCOME") IncomeGreen else ExpenseRed
                        } else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) { Text(label) }
            }
        }

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
            label = { Text("Số tiền (VND)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        Text("Phân loại", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach { cat ->
                FilterChip(
                    selected = category == cat,
                    onClick = { category = cat },
                    label = { Text(cat) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Text("Ví", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(4.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            wallets.forEach { w ->
                FilterChip(
                    selected = selectedWalletId == w.id,
                    onClick = { selectedWalletId = w.id },
                    label = { Text(w.name) }
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Ghi chú (tùy chọn)") },
            modifier = Modifier.fillMaxWidth()
        )

        if (error != null) {
            Spacer(Modifier.height(8.dp))
            Text(error!!, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                val amount = amountText.toDoubleOrNull()
                if (amount == null || amount <= 0) {
                    error = "Vui lòng nhập số tiền hợp lệ"
                } else if (category.isBlank()) {
                    error = "Vui lòng chọn phân loại"
                } else {
                    vm.addTransaction(amount, type, category, note, selectedWalletId)
                    onDone()
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Lưu giao dịch", style = MaterialTheme.typography.titleMedium)
        }
    }
}
