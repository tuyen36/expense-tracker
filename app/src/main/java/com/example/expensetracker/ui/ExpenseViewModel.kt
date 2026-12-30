package com.example.expensetracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class ExpenseViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).transactionDao()

    val allTransactions: StateFlow<List<Transaction>> = dao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _monthBalance = MutableStateFlow(0.0)
    val monthBalance: StateFlow<Double> = _monthBalance

    private val _monthIncome = MutableStateFlow(0.0)
    val monthIncome: StateFlow<Double> = _monthIncome

    private val _monthExpense = MutableStateFlow(0.0)
    val monthExpense: StateFlow<Double> = _monthExpense

    private val _categorySums = MutableStateFlow<List<CategorySum>>(emptyList())
    val categorySums: StateFlow<List<CategorySum>> = _categorySums

    private val _monthlyTrend = MutableStateFlow<List<Pair<Int, Double>>>(emptyList())
    val monthlyTrend: StateFlow<List<Pair<Int, Double>>> = _monthlyTrend

    init {
        refreshStats()
    }

    private fun monthRange(offset: Int = 0): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.add(Calendar.MONTH, offset)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        return start to cal.timeInMillis
    }

    fun refreshStats() {
        viewModelScope.launch {
            val (start, end) = monthRange(0)
            val income = dao.sumByType("INCOME", start, end)
            val expense = dao.sumByType("EXPENSE", start, end)
            _monthIncome.value = income
            _monthExpense.value = expense
            _monthBalance.value = income - expense
            _categorySums.value = dao.sumByCategory("EXPENSE", start, end)

            val trend = mutableListOf<Pair<Int, Double>>()
            for (i in 5 downTo 0) {
                val (s, e) = monthRange(-i)
                val total = dao.sumByType("EXPENSE", s, e)
                trend.add(i to total)
            }
            _monthlyTrend.value = trend
        }
    }

    fun addTransaction(amount: Double, type: String, category: String, note: String) {
        viewModelScope.launch {
            dao.insert(Transaction(amount = amount, type = type, category = category, note = note))
            refreshStats()
        }
    }

    fun deleteTransaction(t: Transaction) {
        viewModelScope.launch {
            dao.delete(t)
            refreshStats()
        }
    }

    fun updateTransaction(t: Transaction) {
        viewModelScope.launch {
            dao.update(t)
            refreshStats()
        }
    }
}
