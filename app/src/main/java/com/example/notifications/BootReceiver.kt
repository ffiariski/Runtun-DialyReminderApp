package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.RuntunApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        val app = context.applicationContext as? RuntunApplication
        if (app == null) {
            pendingResult.finish()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = app.container.preferences.getReminderSettingsOnce()
                if (settings.enabled) {
                    ReminderScheduler.scheduleDaily(
                        context = context.applicationContext,
                        hour = settings.hour,
                        minute = settings.minute
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
