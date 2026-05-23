package com.example.fivebeats.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fivebeats.data.AppRepository
import com.example.fivebeats.data.local.entity.ScheduleEventEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

/** Holds the currently viewed (year, month 0-based, day) triple. */
data class SelectedDay(val year: Int, val month: Int, val day: Int)

@OptIn(ExperimentalCoroutinesApi::class)
class ScheduleViewModel(private val repository: AppRepository) : ViewModel() {

    // ── Selected day state ────────────────────────────────────────────────────

    private val _selectedDay = MutableStateFlow(
        Calendar.getInstance().let { cal ->
            SelectedDay(
                year  = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH),
                day   = cal.get(Calendar.DAY_OF_MONTH)
            )
        }
    )
    val selectedDay: StateFlow<SelectedDay> = _selectedDay.asStateFlow()

    fun selectDay(year: Int, month: Int, day: Int) {
        _selectedDay.value = SelectedDay(year, month, day)
    }

    // ── Events for selected day (reactive) ────────────────────────────────────

    val eventsForSelectedDay: StateFlow<List<ScheduleEventEntity>> =
        _selectedDay
            .flatMapLatest { d ->
                repository.scheduleEventsForDay(d.year, d.month, d.day)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ── CRUD ──────────────────────────────────────────────────────────────────

    fun addEvent(event: ScheduleEventEntity) {
        viewModelScope.launch { repository.addScheduleEvent(event) }
    }

    fun deleteEvent(event: ScheduleEventEntity) {
        viewModelScope.launch { repository.deleteScheduleEvent(event) }
    }

    // ── Factory ───────────────────────────────────────────────────────────────

    class Factory(private val repository: AppRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ScheduleViewModel(repository) as T
    }
}
