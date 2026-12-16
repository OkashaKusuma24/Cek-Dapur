package com.cekdapur.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.util.Log

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope

import kotlinx.coroutines.launch

import com.cekdapur.app.data.remote.AnonymousAuth
import com.cekdapur.app.ui.pengingat.ReminderScreen
import com.cekdapur.app.ui.pengingat.ReminderSettingsScreen
import com.cekdapur.app.ui.theme.CekDapurTheme

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            Log.d(
                "CekDapurNotification",
                "Izin notifikasi diberikan: $granted"
            )
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            try {
                val userId = AnonymousAuth.ensureAnonymousUser()
                Log.d("CekDapurAuth", "User ID: $userId")
            } catch (e: Exception) {
                Log.e(
                    "CekDapurAuth",
                    "Auth gagal: ${e.message}",
                    e
                )
            }
        }

        ReminderNotification.createNotificationChannel(this)

        ReminderScheduler.ensureScheduled(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }

        enableEdgeToEdge()

        setContent {
            CekDapurTheme {

                var showSettings by remember {
                    mutableStateOf(false)
                }

                val preferences = remember {
                    getSharedPreferences(
                        "reminder_settings",
                        MODE_PRIVATE
                    )
                }

                val savedEnabled = preferences.getBoolean(
                    "reminder_enabled",
                    true
                )

                val savedDaysBefore = preferences.getInt(
                    "reminder_days_before",
                    3
                )

                val savedTime = preferences.getString(
                    "reminder_time",
                    "08.00"
                ) ?: "08.00"

                if (showSettings) {

                    ReminderSettingsScreen(
                        previewItemCount = 3,
                        initialEnabled = savedEnabled,
                        initialDaysBefore = savedDaysBefore,
                        initialTime = savedTime,

                        onBackClick = {
                            showSettings = false
                        },

                        onSaveClick = { enabled, daysBefore, time ->

                            preferences.edit()
                                .putBoolean(
                                    "reminder_enabled",
                                    enabled
                                )
                                .putInt(
                                    "reminder_days_before",
                                    daysBefore
                                )
                                .putString(
                                    "reminder_time",
                                    time
                                )
                                .apply()

                            if (enabled) {
                                ReminderScheduler.schedule(this@MainActivity)
                            } else {
                                ReminderScheduler.cancel(this@MainActivity)
                            }

                            Log.d(
                                "CekDapurSettings",
                                "Pengaturan tersimpan: " +
                                        "enabled=$enabled, " +
                                        "daysBefore=$daysBefore, " +
                                        "time=$time"
                            )

                            showSettings = false
                        }
                    )

                } else {

                    ReminderScreen(
                        onSettingsClick = {
                            showSettings = true
                        }
                    )
                }
            }
        }
    }
}