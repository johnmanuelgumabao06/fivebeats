package com.example.fivebeats.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Receives ACTION_BOOT_COMPLETED so the app can re-schedule any alarms or
 * notifications that were cleared when the device restarted.
 *
 * Declared in AndroidManifest.xml with:
 *   <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
 *   <receiver android:name=".notifications.BootReceiver"
 *             android:exported="true">
 *       <intent-filter>
 *           <action android:name="android.intent.action.BOOT_COMPLETED" />
 *       </intent-filter>
 *   </receiver>
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // TODO: Re-schedule notification alarms here.
            // Example:
            //   val scheduler = NotificationScheduler(context)
            //   scheduler.rescheduleAll()
        }
    }
}
