package com.example.fivebeats.data.local.dao

import androidx.room.*
import com.example.fivebeats.data.local.entity.ExpenseItemEntity
import com.example.fivebeats.data.local.entity.FundItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {

    // ── Funds ──────────────────────────────────────────────────────────────────

    @Query("SELECT * FROM fund_item WHERE projectId = :projectId ORDER BY id ASC")
    fun observeFundsForProject(projectId: Long): Flow<List<FundItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFund(item: FundItemEntity): Long

    @Update
    suspend fun updateFund(item: FundItemEntity)

    @Delete
    suspend fun deleteFund(item: FundItemEntity)

    @Query("DELETE FROM fund_item WHERE projectId = :projectId")
    suspend fun deleteAllFundsForProject(projectId: Long)

    // ── Expenses ───────────────────────────────────────────────────────────────

    @Query("SELECT * FROM expense_item WHERE projectId = :projectId ORDER BY id ASC")
    fun observeExpensesForProject(projectId: Long): Flow<List<ExpenseItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(item: ExpenseItemEntity): Long

    @Update
    suspend fun updateExpense(item: ExpenseItemEntity)

    @Delete
    suspend fun deleteExpense(item: ExpenseItemEntity)

    @Query("DELETE FROM expense_item WHERE projectId = :projectId")
    suspend fun deleteAllExpensesForProject(projectId: Long)
}
