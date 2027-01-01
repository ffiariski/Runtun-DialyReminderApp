package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object NotificationHelper {
    const val CHANNEL_REMINDER_ID = "runtun_daily_reminder"
    const val CHANNEL_CELEBRATION_ID = "runtun_streak_celebration"

    private const val NOTIF_ID_REMINDER = 1001
    private const val NOTIF_ID_TEST = 1002
    private const val NOTIF_ID_CELEBRATION = 1003

    private const val ACCENT_COLOR = 0xFFE85D2A.toInt()

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return

            val reminderChannel = NotificationChannel(
                CHANNEL_REMINDER_ID,
                context.getString(R.string.notif_channel_reminder_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notif_channel_reminder_desc)
                enableVibration(true)
            }

            val celebrationChannel = NotificationChannel(
                CHANNEL_CELEBRATION_ID,
                context.getString(R.string.notif_channel_celebration_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notif_channel_celebration_desc)
            }

            manager.createNotificationChannel(reminderChannel)
            manager.createNotificationChannel(celebrationChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun showDailyReminder(
        context: Context,
        remainingTasks: Int,
        totalTasks: Int,
        currentStreak: Int
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannels(context)

        val body = when {
            totalTasks == 0 -> context.getString(R.string.notif_reminder_body_no_tasks)
            remainingTasks > 0 -> context.getString(
                R.string.notif_reminder_body_incomplete,
                remainingTasks,
                currentStreak + 1
            )
            else -> context.getString(R.string.notif_reminder_body_all_done, currentStreak)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDER_ID)
            .setSmallIcon(R.drawable.ic_stat_streak)
            .setColor(ACCENT_COLOR)
            .setContentTitle(context.getString(R.string.notif_reminder_title))
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(createLaunchIntent(context))
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_REMINDER, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun showTestNotification(context: Context): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannels(context)

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDER_ID)
            .setSmallIcon(R.drawable.ic_stat_streak)
            .setColor(ACCENT_COLOR)
            .setContentTitle(context.getString(R.string.notif_test_title))
            .setContentText(context.getString(R.string.notif_test_body))
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(context.getString(R.string.notif_test_body))
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(createLaunchIntent(context))
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_TEST, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun showCelebrationNotification(context: Context, streakDays: Int): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannels(context)

        val notification = NotificationCompat.Builder(context, CHANNEL_CELEBRATION_ID)
            .setSmallIcon(R.drawable.ic_stat_streak)
            .setColor(ACCENT_COLOR)
            .setContentTitle(context.getString(R.string.notif_celebration_title, streakDays))
            .setContentText(context.getString(R.string.notif_celebration_body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(createLaunchIntent(context))
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_CELEBRATION, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun createLaunchIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
