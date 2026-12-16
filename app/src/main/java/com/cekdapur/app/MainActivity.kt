package com.cekdapur.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.cekdapur.app.navigation.CekDapurNavGraph
import com.cekdapur.app.ui.theme.CekDapurTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CekDapurTheme {
                CekDapurNavGraph()
            }
        }
    }
}
