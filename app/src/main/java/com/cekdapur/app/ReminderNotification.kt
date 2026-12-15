package com.cekdapur.app

import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

object ReminderNotification {

    const val CHANNEL_ID = "expiry_reminder_channel"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pengingat Kedaluwarsa",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description =
                    "Notifikasi bahan makanan yang mendekati kedaluwarsa"
            }

            val manager = context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

            manager.createNotificationChannel(channel)
        }
    }

    fun showExpiryNotification(
        context: Context,
        itemName: String,
        daysRemaining: Long
    ) {
        val message = when (daysRemaining) {
            0L -> "$itemName kedaluwarsa hari ini!"
            1L -> "$itemName akan kedaluwarsa besok!"
            else -> "$itemName akan kedaluwarsa dalam $daysRemaining hari!"
        }

        val notification = NotificationCompat.Builder(
            context,
            CHANNEL_ID
        )
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Pengingat Kedaluwarsa")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        NotificationManagerCompat.from(context)
            .notify(itemName.hashCode(), notification)
    }
}