package com.cekdapur.app

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class ExpiryReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        // Logika pengecekan kedaluwarsa akan ditambahkan
        // setelah integrasi tabel food_items selesai.

        return Result.success()
    }
}