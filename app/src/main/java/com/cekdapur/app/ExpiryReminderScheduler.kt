package com.cekdapur.app

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object ExpiryReminderScheduler {

    private const val WORK_NAME = "expiry_reminder_work"

    fun applySettings(context: Context) {
        val settings = ReminderSettingsStore.getSettings(context)

        if (settings.isEnabled) {
            schedule(context)
        } else {
            cancel(context)
        }
    }

    private fun schedule(context: Context) {
        val workRequest =
            PeriodicWorkRequestBuilder<ExpiryReminderWorker>(
                1, TimeUnit.DAYS
            ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context)
            .cancelUniqueWork(WORK_NAME)
    }
}