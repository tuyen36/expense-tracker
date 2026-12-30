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
    val timestamp: Long = System.currentTimeMillis(),
    val walletId: Long = 1
)

@Entity(tableName = "wallets")
data class Wallet(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val balance: Double = 0.0,
    val colorHex: String = "#1976D2"
)

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey val category: String,
    val limitAmount: Double
)

@Entity(tableName = "savings_goals")
data class SavingsGoal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetAmount: Double,
    val savedAmount: Double = 0.0,
    val deadline: Long = 0L
)

@Entity(tableName = "recurring")
data class RecurringTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val type: String,
    val category: String,
    val note: String = "",
    val dayOfMonth: Int,
    val lastRun: Long = 0L
)

val EXPENSE_CATEGORIES = listOf(
    "Ăn uống", "Đi lại", "Mua sắm", "Giải trí", "Y tế", "Giáo dục", "Hóa đơn", "Khác"
)

val INCOME_CATEGORIES = listOf(
    "Lương", "Thưởng", "Đầu tư", "Bán hàng", "Khác"
)
