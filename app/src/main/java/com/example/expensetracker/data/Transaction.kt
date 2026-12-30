package com.example.expensetracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val type: String, // "INCOME" or "EXPENSE"
    val category: String,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

val EXPENSE_CATEGORIES = listOf(
    "Ăn uống", "Đi lại", "Mua sắm", "Giải trí", "Y tế", "Giáo dục", "Hóa đơn", "Khác"
)

val INCOME_CATEGORIES = listOf(
    "Lương", "Thưởng", "Đầu tư", "Bán hàng", "Khác"
)
