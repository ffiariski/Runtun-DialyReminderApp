package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "runtun_prefs")

data class ReminderSettings(
    val enabled: Boolean = true,
    val hour: Int = 20,
    val minute: Int = 0,
    val smartOnlyIncomplete: Boolean = true,
    val celebrateStreak: Boolean = true
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val SMART_INCOMPLETE = booleanPreferencesKey("smart_only_incomplete")
        val CELEBRATE_STREAK = booleanPreferencesKey("celebrate_streak")
    }

    val reminderSettings: Flow<ReminderSettings> = context.dataStore.data.map { prefs ->
        ReminderSettings(
            enabled = prefs[Keys.REMINDER_ENABLED] ?: true,
            hour = prefs[Keys.REMINDER_HOUR] ?: 20,
            minute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            smartOnlyIncomplete = prefs[Keys.SMART_INCOMPLETE] ?: true,
            celebrateStreak = prefs[Keys.CELEBRATE_STREAK] ?: true
        )
    }

    suspend fun getReminderSettingsOnce(): ReminderSettings = reminderSettings.first()

    suspend fun setReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REMINDER_ENABLED] = enabled }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.REMINDER_HOUR] = hour
            it[Keys.REMINDER_MINUTE] = minute
        }
    }

    suspend fun setSmartOnlyIncomplete(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SMART_INCOMPLETE] = enabled }
    }

    suspend fun setCelebrateStreak(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CELEBRATE_STREAK] = enabled }
    }
}
