package com.example.fivebeats.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fivebeats.data.AppRepository
import com.example.fivebeats.data.local.entity.ProjectEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ProjectsViewModel(private val repository: AppRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    /** Live-filtered project list — empty query shows all. */
    val projects: StateFlow<List<ProjectEntity>> = _searchQuery
        .debounce(200)
        .flatMapLatest { query ->
            if (query.isBlank()) repository.projectsFlow
            else repository.searchProjects(query)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun addProject(
        filmTitle: String,
        genre: String,
        description: String,
        director: String,
        production: String
    ) {
        viewModelScope.launch {
            repository.addProject(
                ProjectEntity(
                    filmTitle   = filmTitle.trim(),
                    genre       = genre.trim(),
                    description = description.trim(),
                    director    = director.trim(),
                    production  = production.trim()
                )
            )
        }
    }

    fun deleteProject(project: ProjectEntity) {
        viewModelScope.launch { repository.deleteProject(project) }
    }

    // ── Factory ───────────────────────────────────────────────────────────────

    class Factory(private val repository: AppRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ProjectsViewModel(repository) as T
    }
}
