package com.cekdapur.app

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

object ReminderNotification {

    const val CHANNEL_ID = "expiry_reminder_channel"
    private const val NOTIFICATION_ID = 1001
    private const val BRAND_ORANGE = 0xFFE04A1F.toInt()

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pengingat Kedaluwarsa",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi bahan makanan yang mendekati kedaluwarsa"
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun showExpiryNotification(context: Context, itemNames: List<String>) {
        if (itemNames.isEmpty()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        val title = "${itemNames.size} barang hampir kedaluwarsa"
        val message = "${formatNames(itemNames)} perlu segera dihabiskan"

        val openIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_fridge)
            .setColor(BRAND_ORANGE)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setShowWhen(true)
            .setWhen(System.currentTimeMillis())
            .setContentIntent(openIntent)
            .addAction(0, "Buka Pengingat", openIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    private fun formatNames(names: List<String>): String = when {
        names.size == 1 -> names[0]
        names.size == 2 -> "${names[0]} dan ${names[1]}"
        names.size == 3 -> "${names[0]}, ${names[1]}, dan ${names[2]}"
        else -> "${names[0]}, ${names[1]}, dan ${names.size - 2} lainnya"
    }
}