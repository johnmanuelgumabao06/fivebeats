package com.example.fivebeats.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fivebeats.data.AppRepository
import com.example.fivebeats.data.local.entity.ScriptEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ScriptVaultViewModel(
    private val repository: AppRepository,
    private val projectId: Long
) : ViewModel() {

    val scripts: StateFlow<List<ScriptEntity>> = repository
        .scriptsFlow(projectId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun addScript(fileName: String, filePath: String, fileSizeBytes: Long) {
        viewModelScope.launch {
            repository.addScript(
                ScriptEntity(
                    projectId     = projectId,
                    fileName      = fileName,
                    filePath      = filePath,
                    fileSizeBytes = fileSizeBytes
                )
            )
        }
    }

    fun deleteScript(script: ScriptEntity) {
        viewModelScope.launch { repository.deleteScript(script) }
    }

    // ── Factory ───────────────────────────────────────────────────────────────

    class Factory(
        private val repository: AppRepository,
        private val projectId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ScriptVaultViewModel(repository, projectId) as T
    }
}
