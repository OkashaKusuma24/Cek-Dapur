package com.cekdapur.app

import android.content.Context

data class ReminderSettings(
    val isEnabled: Boolean = true,
    val daysBefore: Int = 3,
    val reminderTime: String = "08:00"
)

object ReminderSettingsStore {

    private const val PREF_NAME = "reminder_settings"

    fun getSettings(context: Context): ReminderSettings {
        val preferences = context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

        return ReminderSettings(
            isEnabled = preferences.getBoolean("is_enabled", true),
            daysBefore = preferences.getInt("days_before", 3),
            reminderTime = preferences.getString(
                "reminder_time",
                "08:00"
            ) ?: "08:00"
        )
    }

    fun saveSettings(
        context: Context,
        settings: ReminderSettings
    ) {
        context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        ).edit()
            .putBoolean("is_enabled", settings.isEnabled)
            .putInt("days_before", settings.daysBefore)
            .putString("reminder_time", settings.reminderTime)
            .apply()
    }
}