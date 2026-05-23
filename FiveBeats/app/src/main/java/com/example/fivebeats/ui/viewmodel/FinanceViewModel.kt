package com.example.fivebeats.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fivebeats.data.local.dao.FinanceDao
import com.example.fivebeats.data.local.entity.ExpenseItemEntity
import com.example.fivebeats.data.local.entity.FundItemEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FinanceViewModel(
    private val dao: FinanceDao,
    private val projectId: Long
) : ViewModel() {

    // ── Funds ──────────────────────────────────────────────────────────────────

    val funds: StateFlow<List<FundItemEntity>> =
        dao.observeFundsForProject(projectId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addFund() {
        viewModelScope.launch {
            dao.insertFund(
                FundItemEntity(
                    projectId    = projectId,
                    amountFrom   = "",
                    amount       = "",
                    dateReceived = ""
                )
            )
        }
    }

    fun updateFund(entity: FundItemEntity) {
        viewModelScope.launch { dao.updateFund(entity) }
    }

    fun deleteFund(entity: FundItemEntity) {
        viewModelScope.launch { dao.deleteFund(entity) }
    }

    // ── Expenses ───────────────────────────────────────────────────────────────

    val expenses: StateFlow<List<ExpenseItemEntity>> =
        dao.observeExpensesForProject(projectId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addExpense() {
        viewModelScope.launch {
            dao.insertExpense(
                ExpenseItemEntity(
                    projectId   = projectId,
                    name        = "",
                    unit        = "",
                    costPerUnit = "",
                    quantity    = "",
                    batchCost   = "",
                    dateBought  = ""
                )
            )
        }
    }

    fun updateExpense(entity: ExpenseItemEntity) {
        viewModelScope.launch { dao.updateExpense(entity) }
    }

    fun deleteExpense(entity: ExpenseItemEntity) {
        viewModelScope.launch { dao.deleteExpense(entity) }
    }

    // ── Factory ────────────────────────────────────────────────────────────────

    class Factory(
        private val dao: FinanceDao,
        private val projectId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            FinanceViewModel(dao, projectId) as T
    }
}
