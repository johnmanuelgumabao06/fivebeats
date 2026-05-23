package com.example.fivebeats.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fivebeats.data.AppRepository
import com.example.fivebeats.data.local.entity.ScheduleEventEntity
import com.example.fivebeats.notifications.NotificationScheduler
import kotlinx.coroutines.flow.*
import java.util.Calendar

/**
 * Holds the state for the Notifications screen.
 *
 * Fetches all schedule events in the next 30 days and exposes them together
 * with their pending reminder times so the UI can render each reminder pill.
 */
data class EventReminderUiState(
    val event:           ScheduleEventEntity,
    /** offsetDays → trigger epoch-ms, only future alarms. */
    val pendingReminders: List<Pair<Int, Long>>
)

class NotificationsViewModel(
    private val repository: AppRepository,
    private val context:    Context
) : ViewModel() {

    // ── Upcoming events window ────────────────────────────────────────────────

    /** YYYYMMDD int for today. */
    private fun todayYmd(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) * 10_000 +
               (cal.get(Calendar.MONTH) + 1) * 100 +
               cal.get(Calendar.DAY_OF_MONTH)
    }

    /** YYYYMMDD int for 30 days from today. */
    private fun maxYmd(): Int {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_MONTH, 30)
        return cal.get(Calendar.YEAR) * 10_000 +
               (cal.get(Calendar.MONTH) + 1) * 100 +
               cal.get(Calendar.DAY_OF_MONTH)
    }

    val upcomingEvents: StateFlow<List<EventReminderUiState>> =
        repository.scheduleEventsUpcoming(todayYmd(), maxYmd())
            .map { events ->
                events.map { event ->
                    EventReminderUiState(
                        event            = event,
                        pendingReminders = NotificationScheduler.pendingReminders(event)
                    )
                }
            }
            .stateIn(
                scope   = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    // ── Actions ───────────────────────────────────────────────────────────────

    /** Schedule all reminders for [event] and refresh pending state. */
    fun scheduleReminders(event: ScheduleEventEntity) {
        NotificationScheduler.schedule(context, event)
        // The Flow will recompute pendingReminders automatically on next collect
    }

    /** Cancel all reminders for [event]. */
    fun cancelReminders(event: ScheduleEventEntity) {
        NotificationScheduler.cancel(context, event)
    }

    // ── Factory ───────────────────────────────────────────────────────────────

    class Factory(
        private val repository: AppRepository,
        private val context:    Context
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            NotificationsViewModel(repository, context.applicationContext) as T
    }
}
