package com.cekdapur.app

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    private const val WORK_NAME = "daily_expiry_reminder"

    fun schedule(context: Context) {
        val preferences = context.getSharedPreferences(
            "reminder_settings",
            Context.MODE_PRIVATE
        )

        if (!preferences.getBoolean("reminder_enabled", true)) {
            cancel(context)
            return
        }

        enqueueNext(context, ExistingWorkPolicy.REPLACE)
    }

    fun runNow(context: Context, resetDailyThrottle: Boolean = false) {
        val preferences = context.getSharedPreferences(
            "reminder_settings",
            Context.MODE_PRIVATE
        )

        if (!preferences.getBoolean("reminder_enabled", true)) {
            return
        }

        if (resetDailyThrottle) {
            preferences.edit().remove("last_notification_date").apply()
        }

        val immediateRequest = OneTimeWorkRequestBuilder<ReminderWorker>().build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "${WORK_NAME}_immediate",
            ExistingWorkPolicy.REPLACE,
            immediateRequest
        )
    }

    fun ensureScheduled(context: Context) {
        val preferences = context.getSharedPreferences(
            "reminder_settings",
            Context.MODE_PRIVATE
        )

        if (!preferences.getBoolean("reminder_enabled", true)) {
            cancel(context)
            return
        }

        enqueueNext(context, ExistingWorkPolicy.KEEP)
    }

    fun scheduleNext(context: Context) {
        val preferences = context.getSharedPreferences(
            "reminder_settings",
            Context.MODE_PRIVATE
        )

        if (!preferences.getBoolean("reminder_enabled", true)) {
            return
        }

        enqueueNext(context, ExistingWorkPolicy.APPEND_OR_REPLACE)
    }

    private fun enqueueNext(
        context: Context,
        policy: ExistingWorkPolicy
    ) {
        val preferences = context.getSharedPreferences(
            "reminder_settings",
            Context.MODE_PRIVATE
        )

        val savedTime = preferences.getString(
            "reminder_time",
            "08.00"
        ) ?: "08.00"

        val reminderTime = try {
            LocalTime.parse(savedTime.replace('.', ':'))
        } catch (e: Exception) {
            LocalTime.of(8, 0)
        }

        val now = LocalDateTime.now()
        var nextRun = now.toLocalDate().atTime(reminderTime)

        if (!nextRun.isAfter(now)) {
            nextRun = nextRun.plusDays(1)
        }

        val delayMillis = java.time.Duration.between(
            now,
            nextRun
        ).toMillis()

        val request =
            OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            WORK_NAME,
            policy,
            request
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context)
            .cancelUniqueWork(WORK_NAME)
    }
}