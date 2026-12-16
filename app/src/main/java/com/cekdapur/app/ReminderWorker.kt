package com.cekdapur.app

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.cekdapur.app.data.repository.FoodRepository
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId

class ReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        Log.d("ReminderWorker", "WORKER MULAI DIJALANKAN")

        val context = applicationContext

        val preferences = context.getSharedPreferences(
            "reminder_settings",
            Context.MODE_PRIVATE
        )

        if (!preferences.getBoolean("reminder_enabled", true)) {
            return Result.success()
        }

        return try {
            ReminderNotification.createNotificationChannel(context)

            val daysBefore = preferences.getInt(
                "reminder_days_before",
                3
            ).coerceIn(1, 7)

            val today = LocalDate.now()

            val foodItems = FoodRepository().getFoodItems().getOrThrow()
            val snoozePrefs = context.getSharedPreferences("reminder_snooze", Context.MODE_PRIVATE)

            Log.d(
                "ReminderWorker",
                "Jumlah makanan dari Supabase: ${foodItems.size}"
            )

            val matchingItems = foodItems.filter { item ->

                if (item.isDemo || (item.status != null && item.status != "active")) {
                    return@filter false
                }

                val expiryDate = runCatching {
                    LocalDate.parse(item.expiryDate)
                }.getOrNull() ?: return@filter false

                if (!expiryDate.isAfter(today)) {
                    return@filter false
                }

                val reminderStartDate = expiryDate.minusDays(
                    daysBefore.toLong()
                )

                if (today.isBefore(reminderStartDate)) {
                    return@filter false
                }

                val snoozedValue = snoozePrefs.getString(item.id, null) ?: item.snoozedUntil
                val snoozedUntil = snoozedValue?.let { value ->
                    runCatching {
                        Instant.parse(value)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                    }.getOrElse {
                        runCatching {
                            LocalDate.parse(value.take(10))
                        }.getOrNull()
                    }
                }

                if (snoozedUntil != null &&
                    today.isBefore(snoozedUntil)
                ) {
                    return@filter false
                }

                true
            }

            val lastNotificationDate = preferences.getString(
                "last_notification_date",
                ""
            )

            if (matchingItems.isNotEmpty() &&
                lastNotificationDate != today.toString()
            ) {
                ReminderNotification.showExpiryNotification(
                    context,
                    matchingItems.map { it.name }
                )

                preferences.edit()
                    .putString(
                        "last_notification_date",
                        today.toString()
                    )
                    .apply()
            }

            ReminderScheduler.scheduleNext(context)

            Log.d("ReminderWorker", "WORKER SELESAI")

            Result.success()

        } catch (e: Exception) {
            Log.e(
                "ReminderWorker",
                "Gagal menjalankan pengingat",
                e
            )

            Result.retry()
        }
    }
}