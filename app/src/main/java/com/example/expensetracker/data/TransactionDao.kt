package com.example.expensetracker.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAll(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE timestamp >= :start AND timestamp < :end ORDER BY timestamp DESC")
    fun getByRange(start: Long, end: Long): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE (category LIKE '%' || :q || '%' OR note LIKE '%' || :q || '%') ORDER BY timestamp DESC")
    fun search(q: String): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE type = :type ORDER BY timestamp DESC")
    fun getByType(type: String): Flow<List<Transaction>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE type = :type AND timestamp >= :start AND timestamp < :end")
    suspend fun sumByType(type: String, start: Long, end: Long): Double

    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE type = :type AND category = :category AND timestamp >= :start AND timestamp < :end")
    suspend fun sumByCategoryAndType(type: String, category: String, start: Long, end: Long): Double

    @Query("SELECT category, SUM(amount) as total FROM transactions WHERE type = :type AND timestamp >= :start AND timestamp < :end GROUP BY category ORDER BY total DESC")
    suspend fun sumByCategory(type: String, start: Long, end: Long): List<CategorySum>

    @Insert
    suspend fun insert(t: Transaction): Long

    @Update
    suspend fun update(t: Transaction)

    @Delete
    suspend fun delete(t: Transaction)

    @Query("DELETE FROM transactions")
    suspend fun clearAll()
}

@Dao
interface WalletDao {
    @Query("SELECT * FROM wallets ORDER BY id")
    fun getAll(): Flow<List<Wallet>>

    @Insert
    suspend fun insert(w: Wallet): Long

    @Update
    suspend fun update(w: Wallet)

    @Delete
    suspend fun delete(w: Wallet)

    @Query("SELECT COUNT(*) FROM wallets")
    suspend fun count(): Int
}

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets")
    fun getAll(): Flow<List<Budget>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(b: Budget)

    @Delete
    suspend fun delete(b: Budget)
}

@Dao
interface SavingsGoalDao {
    @Query("SELECT * FROM savings_goals ORDER BY id DESC")
    fun getAll(): Flow<List<SavingsGoal>>

    @Insert
    suspend fun insert(g: SavingsGoal): Long

    @Update
    suspend fun update(g: SavingsGoal)

    @Delete
    suspend fun delete(g: SavingsGoal)
}

@Dao
interface RecurringDao {
    @Query("SELECT * FROM recurring")
    fun getAll(): Flow<List<RecurringTransaction>>

    @Insert
    suspend fun insert(r: RecurringTransaction): Long

    @Delete
    suspend fun delete(r: RecurringTransaction)

    @Query("SELECT * FROM recurring WHERE id = :id")
    suspend fun getById(id: Long): RecurringTransaction?

    @Update
    suspend fun update(r: RecurringTransaction)
}

data class CategorySum(val category: String, val total: Double)
