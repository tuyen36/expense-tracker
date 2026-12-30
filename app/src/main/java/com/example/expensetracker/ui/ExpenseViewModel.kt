package com.example.expensetracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class ExpenseViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    private val dao = db.transactionDao()
    private val walletDao = db.walletDao()
    private val budgetDao = db.budgetDao()
    private val goalDao = db.savingsGoalDao()
    private val recurringDao = db.recurringDao()

    val allTransactions: StateFlow<List<Transaction>> = dao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wallets: StateFlow<List<Wallet>> = walletDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val budgets: StateFlow<List<Budget>> = budgetDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savingsGoals: StateFlow<List<SavingsGoal>> = goalDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recurrings: StateFlow<List<RecurringTransaction>> = recurringDao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _filterType = MutableStateFlow("ALL")
    val filterType: StateFlow<String> = _filterType

    val filteredTransactions: StateFlow<List<Transaction>> = combine(
        allTransactions, _searchQuery, _filterType
    ) { list, q, type ->
        list.filter { t ->
            val matchQ = q.isBlank() || t.category.contains(q, ignoreCase = true) ||
                t.note.contains(q, ignoreCase = true)
            val matchType = type == "ALL" || t.type == type
            matchQ && matchType
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _monthBalance = MutableStateFlow(0.0)
    val monthBalance: StateFlow<Double> = _monthBalance
    private val _monthIncome = MutableStateFlow(0.0)
    val monthIncome: StateFlow<Double> = _monthIncome
    private val _monthExpense = MutableStateFlow(0.0)
    val monthExpense: StateFlow<Double> = _monthExpense
    private val _lastMonthExpense = MutableStateFlow(0.0)
    val lastMonthExpense: StateFlow<Double> = _lastMonthExpense
    private val _categorySums = MutableStateFlow<List<CategorySum>>(emptyList())
    val categorySums: StateFlow<List<CategorySum>> = _categorySums
    private val _monthlyTrend = MutableStateFlow<List<Pair<Int, Double>>>(emptyList())
    val monthlyTrend: StateFlow<List<Pair<Int, Double>>> = _monthlyTrend
    private val _categorySpent = MutableStateFlow<Map<String, Double>>(emptyMap())
    val categorySpent: StateFlow<Map<String, Double>> = _categorySpent

    init {
        viewModelScope.launch {
            if (walletDao.count() == 0) {
                walletDao.insert(Wallet(name = "Tiền mặt", colorHex = "#1976D2"))
                walletDao.insert(Wallet(name = "Ngân hàng", colorHex = "#388E3C"))
            }
            runDueRecurring()
            refreshStats()
        }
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
            val (ls, le) = monthRange(-1)
            _lastMonthExpense.value = dao.sumByType("EXPENSE", ls, le)

            val spentMap = mutableMapOf<String, Double>()
            EXPENSE_CATEGORIES.forEach { cat ->
                spentMap[cat] = dao.sumByCategoryAndType("EXPENSE", cat, start, end)
            }
            _categorySpent.value = spentMap

            val trend = mutableListOf<Pair<Int, Double>>()
            for (i in 5 downTo 0) {
                val (s, e) = monthRange(-i)
                trend.add(i to dao.sumByType("EXPENSE", s, e))
            }
            _monthlyTrend.value = trend
        }
    }

    fun setSearchQuery(q: String) { _searchQuery.value = q }
    fun setFilterType(t: String) { _filterType.value = t }

    fun addTransaction(amount: Double, type: String, category: String, note: String, walletId: Long = 1) {
        viewModelScope.launch {
            dao.insert(Transaction(amount = amount, type = type, category = category, note = note, walletId = walletId))
            updateWalletBalance(walletId, if (type == "INCOME") amount else -amount)
            refreshStats()
        }
    }

    fun deleteTransaction(t: Transaction) {
        viewModelScope.launch {
            dao.delete(t)
            updateWalletBalance(t.walletId, if (t.type == "INCOME") -t.amount else t.amount)
            refreshStats()
        }
    }

    fun updateTransaction(t: Transaction) {
        viewModelScope.launch {
            dao.update(t)
            refreshStats()
        }
    }

    private suspend fun updateWalletBalance(walletId: Long, delta: Double) {
        val w = wallets.value.find { it.id == walletId } ?: return
        walletDao.update(w.copy(balance = w.balance + delta))
    }

    // Budgets
    fun setBudget(category: String, limit: Double) {
        viewModelScope.launch { budgetDao.upsert(Budget(category, limit)) }
    }

    fun deleteBudget(b: Budget) {
        viewModelScope.launch { budgetDao.delete(b) }
    }

    // Savings goals
    fun addGoal(name: String, target: Double, deadline: Long) {
        viewModelScope.launch { goalDao.insert(SavingsGoal(name = name, targetAmount = target, deadline = deadline)) }
    }

    fun addToGoal(g: SavingsGoal, amount: Double) {
        viewModelScope.launch { goalDao.update(g.copy(savedAmount = (g.savedAmount + amount).coerceAtMost(g.targetAmount))) }
    }

    fun deleteGoal(g: SavingsGoal) {
        viewModelScope.launch { goalDao.delete(g) }
    }

    // Recurring
    fun addRecurring(amount: Double, type: String, category: String, note: String, dayOfMonth: Int) {
        viewModelScope.launch {
            recurringDao.insert(RecurringTransaction(amount = amount, type = type, category = category, note = note, dayOfMonth = dayOfMonth))
        }
    }

    fun deleteRecurring(r: RecurringTransaction) {
        viewModelScope.launch { recurringDao.delete(r) }
    }

    private suspend fun runDueRecurring() {
        val now = Calendar.getInstance()
        val day = now.get(Calendar.DAY_OF_MONTH)
        val todayStart = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        recurringDao.getAll().first().forEach { r ->
            if (r.dayOfMonth == day && r.lastRun < todayStart) {
                dao.insert(Transaction(amount = r.amount, type = r.type, category = r.category, note = r.note + " (định kỳ)", walletId = 1))
                recurringDao.update(r.copy(lastRun = System.currentTimeMillis()))
            }
        }
    }
}
