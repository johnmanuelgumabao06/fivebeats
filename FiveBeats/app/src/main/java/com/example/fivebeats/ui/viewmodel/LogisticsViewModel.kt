package com.example.fivebeats.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fivebeats.data.local.dao.LogisticsItemDao
import com.example.fivebeats.data.local.entity.LogisticsItemEntity
import com.example.fivebeats.ui.ItemOrigin
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// ─── Origin helpers ───────────────────────────────────────────────────────────

private const val ORIGIN_NOT_YET_FOUND = "NOT_YET_FOUND"
private const val ORIGIN_BORROWED_FROM = "BORROWED_FROM"
private const val ORIGIN_BROUGHT_FROM  = "BROUGHT_FROM"

internal fun ItemOrigin.toTypeString(): String = when (this) {
    is ItemOrigin.NotYetFound  -> ORIGIN_NOT_YET_FOUND
    is ItemOrigin.BorrowedFrom -> ORIGIN_BORROWED_FROM
    is ItemOrigin.BroughtFrom  -> ORIGIN_BROUGHT_FROM
}

internal fun ItemOrigin.toSourceString(): String = when (this) {
    is ItemOrigin.NotYetFound  -> ""
    is ItemOrigin.BorrowedFrom -> source
    is ItemOrigin.BroughtFrom  -> source
}

internal fun originFromStrings(type: String, source: String): ItemOrigin = when (type) {
    ORIGIN_BORROWED_FROM -> ItemOrigin.BorrowedFrom(source)
    ORIGIN_BROUGHT_FROM  -> ItemOrigin.BroughtFrom(source)
    else                 -> ItemOrigin.NotYetFound
}

// ─── ViewModel ────────────────────────────────────────────────────────────────

@OptIn(ExperimentalCoroutinesApi::class)
class LogisticsViewModel(
    private val dao: LogisticsItemDao,
    private val projectId: Long
) : ViewModel() {

    /** Live list of entities for the current project, mapped to UI model. */
    val items: StateFlow<List<LogisticsItemEntity>> =
        dao.observeForProject(projectId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ── CRUD ──────────────────────────────────────────────────────────────────

    fun addItem() {
        viewModelScope.launch {
            dao.insert(
                LogisticsItemEntity(
                    projectId    = projectId,
                    quantity     = "",
                    unit         = "",
                    name         = "",
                    category     = "Technical",
                    originType   = ORIGIN_NOT_YET_FOUND,
                    originSource = ""
                )
            )
        }
    }

    fun updateItem(entity: LogisticsItemEntity) {
        viewModelScope.launch { dao.update(entity) }
    }

    fun deleteItem(entity: LogisticsItemEntity) {
        viewModelScope.launch { dao.delete(entity) }
    }

    // ── Factory ───────────────────────────────────────────────────────────────

    class Factory(
        private val dao: LogisticsItemDao,
        private val projectId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            LogisticsViewModel(dao, projectId) as T
    }
}
