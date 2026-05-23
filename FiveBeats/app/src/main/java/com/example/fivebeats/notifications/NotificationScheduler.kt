package com.example.fivebeats.notifications

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.fivebeats.data.local.entity.ScheduleEventEntity
import java.util.Calendar

/**
 * Schedules (and cancels) AlarmManager-based reminders for a
 * [ScheduleEventEntity].
 *
 * Reminder offsets (in days before the event):
 *   0  = day-of  (fires at 08:00 on the event day)
 *   1  = 1 day before
 *   2  = 2 days before
 *   3  = 3 days before
 *   7  = 1 week before
 *
 * Each alarm is uniquely identified by a deterministic request code:
 *   eventId * 10 + offsetIndex
 * so it can be individually cancelled.
 */
object NotificationScheduler {

    /** Days-before-event offsets that will be scheduled. */
    val REMINDER_OFFSETS_DAYS = listOf(0, 1, 2, 3, 7)

    val REMINDER_LABELS = mapOf(
        0 to "Today",
        1 to "1 day before",
        2 to "2 days before",
        3 to "3 days before",
        7 to "1 week before"
    )

    /**
     * Schedule all reminder alarms for [event].
     * Alarms whose trigger time is already in the past are skipped.
     */
    @SuppressLint("ScheduleExactAlarm")
    fun schedule(context: Context, event: ScheduleEventEntity) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        REMINDER_OFFSETS_DAYS.forEachIndexed { index, offsetDays ->
            val triggerMs = triggerMillis(event, offsetDays) ?: return@forEachIndexed
            if (triggerMs <= System.currentTimeMillis()) return@forEachIndexed

            val requestCode = requestCode(event.id, index)
            val pending     = buildPendingIntent(context, event, offsetDays, requestCode)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                !alarmManager.canScheduleExactAlarms()
            ) {
                // Fall back to inexact if exact-alarm permission not granted
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerMs, pending)
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerMs,
                    pending
                )
            }
        }
    }

    /** Cancel all reminders previously set for [event]. */
    fun cancel(context: Context, event: ScheduleEventEntity) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        REMINDER_OFFSETS_DAYS.forEachIndexed { index, offsetDays ->
            val requestCode = requestCode(event.id, index)
            val pending     = buildPendingIntent(context, event, offsetDays, requestCode)
            alarmManager.cancel(pending)
        }
    }

    /**
     * Returns the list of upcoming trigger times (epoch ms) for [event],
     * including only those still in the future. Used by the UI to display
     * pending reminders.
     */
    fun pendingReminders(event: ScheduleEventEntity): List<Pair<Int, Long>> {
        val now = System.currentTimeMillis()
        return REMINDER_OFFSETS_DAYS.mapNotNull { offsetDays ->
            val ms = triggerMillis(event, offsetDays) ?: return@mapNotNull null
            if (ms > now) offsetDays to ms else null
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Compute the alarm trigger time in epoch milliseconds.
     *
     * For the day-of reminder (offset = 0) the alarm fires at 08:00 on the
     * event day. For all other offsets it fires at 08:00 on (event date – N days).
     *
     * Returns null if the event date cannot be constructed.
     */
    private fun triggerMillis(event: ScheduleEventEntity, offsetDays: Int): Long? {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR,         event.year)
        cal.set(Calendar.MONTH,        event.month)        // already 0-based
        cal.set(Calendar.DAY_OF_MONTH, event.dayOfMonth)
        cal.set(Calendar.HOUR_OF_DAY,  8)
        cal.set(Calendar.MINUTE,       0)
        cal.set(Calendar.SECOND,       0)
        cal.set(Calendar.MILLISECOND,  0)
        cal.add(Calendar.DAY_OF_MONTH, -offsetDays)
        return cal.timeInMillis
    }

    private fun requestCode(eventId: Long, offsetIndex: Int): Int =
        (eventId * 10 + offsetIndex).toInt()

    private fun buildPendingIntent(
        context:     Context,
        event:       ScheduleEventEntity,
        offsetDays:  Int,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra(NotificationReceiver.EXTRA_TITLE,          event.title)
            putExtra(NotificationReceiver.EXTRA_REMINDER_LABEL, REMINDER_LABELS[offsetDays] ?: "")
            putExtra(NotificationReceiver.EXTRA_NOTIF_ID,       requestCode)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
