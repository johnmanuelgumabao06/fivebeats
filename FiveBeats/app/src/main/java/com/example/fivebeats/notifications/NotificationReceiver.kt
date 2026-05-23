package com.example.fivebeats.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

/**
 * Fired by AlarmManager at each scheduled reminder time.
 * Reads the event title and reminder label from the Intent extras and
 * posts a status-bar notification.
 *
 * Uses a built-in Android system icon — no custom drawable required.
 */
class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val title         = intent.getStringExtra(EXTRA_TITLE)         ?: "Upcoming Event"
        val reminderLabel = intent.getStringExtra(EXTRA_REMINDER_LABEL) ?: ""
        val notifId       = intent.getIntExtra(EXTRA_NOTIF_ID, 0)

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager

        // Create channel (no-op on subsequent calls)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Schedule Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for upcoming schedule events"
            }
            manager.createNotificationChannel(channel)
        }

        val body = if (reminderLabel.isNotBlank()) "$reminderLabel: $title" else title

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
        builder.setSmallIcon(android.R.drawable.ic_popup_reminder)
        builder.setContentTitle("FiveBeats Reminder")
        builder.setContentText(body)
        builder.setStyle(NotificationCompat.BigTextStyle().bigText(body))
        builder.setPriority(NotificationCompat.PRIORITY_HIGH)
        builder.setAutoCancel(true)

        manager.notify(notifId, builder.build())
    }

    companion object {
        const val CHANNEL_ID           = "fivebeats_reminders"
        const val EXTRA_TITLE          = "extra_title"
        const val EXTRA_REMINDER_LABEL = "extra_reminder_label"
        const val EXTRA_NOTIF_ID       = "extra_notif_id"
    }
}