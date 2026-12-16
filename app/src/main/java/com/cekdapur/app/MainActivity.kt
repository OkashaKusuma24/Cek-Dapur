
package com.cekdapur.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.cekdapur.app.ui.riwayat.RiwayatNavigation
import com.cekdapur.app.ui.theme.CekDapurTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ReminderNotification.createNotificationChannel(this)

        enableEdgeToEdge()

        setContent {
            CekDapurTheme {
                RiwayatNavigation()
            }
        }
    }
}
