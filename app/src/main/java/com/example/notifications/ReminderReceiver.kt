package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.RuntunApplication
import com.example.util.LauncherIconManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val app = context.applicationContext as? RuntunApplication
        if (app == null) {
            pendingResult.finish()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = app.container.repository
                val (remaining, total) = repo.getTodayIncompleteCount()
                LauncherIconManager.sync(
                    context = context.applicationContext,
                    isStreakLit = total > 0 && remaining == 0
                )

                val settings = repo.preferences.getReminderSettingsOnce()
                if (!settings.enabled) return@launch

                // Schedule tomorrow's alarm regardless so the daily cadence persists.
                ReminderScheduler.scheduleDaily(
                    context = context.applicationContext,
                    hour = settings.hour,
                    minute = settings.minute,
                    forceNextDay = true
                )

                if (settings.smartOnlyIncomplete && total > 0 && remaining == 0) {
                    return@launch
                }

                val stats = repo.getCurrentStats()
                NotificationHelper.showDailyReminder(
                    context = context.applicationContext,
                    remainingTasks = remaining,
                    totalTasks = total,
                    currentStreak = stats.currentStreak
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
