package com.example.expensetracker.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAll(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE timestamp >= :start AND timestamp < :end ORDER BY timestamp DESC")
    fun getByRange(start: Long, end: Long): Flow<List<Transaction>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE type = :type AND timestamp >= :start AND timestamp < :end")
    suspend fun sumByType(type: String, start: Long, end: Long): Double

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

data class CategorySum(val category: String, val total: Double)
