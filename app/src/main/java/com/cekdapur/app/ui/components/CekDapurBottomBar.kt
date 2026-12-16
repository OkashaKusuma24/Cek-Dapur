package com.cekdapur.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cekdapur.app.ui.theme.CekDapurColors
import com.cekdapur.app.ui.theme.CekDapurText

/** Tiga tab utama aplikasi, sesuai Figma: Stok, Pengingat, Riwayat. */
enum class TabUtama(
    val label: String,
    val ikon: ImageVector,
    val ikonAktif: ImageVector
) {
    STOK("Stok", Icons.Outlined.Kitchen, Icons.Filled.Kitchen),
    PENGINGAT("Pengingat", Icons.Outlined.Notifications, Icons.Filled.Notifications),
    RIWAYAT("Riwayat", Icons.Outlined.History, Icons.Filled.History)
}

/**
 * Bottom navigation bersama. Tab aktif berwarna Primary, ikon outline saat tidak aktif
 * dan filled saat aktif (sesuai DESIGN.md). Dipakai semua layar utama supaya tampilannya sama.
 *
 * Catatan: ikon Kitchen dan History ada di library material-icons-extended.
 */
@Composable
fun CekDapurBottomBar(
    selected: TabUtama,
    onTabClick: (TabUtama) -> Unit = {}
) {
    Surface(color = CekDapurColors.Surface, shadowElevation = 4.dp) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp
        ) {
            TabUtama.entries.forEach { tab ->
                val aktif = tab == selected
                NavigationBarItem(
                    selected = aktif,
                    onClick = { onTabClick(tab) },
                    icon = {
                        Icon(
                            imageVector = if (aktif) tab.ikonAktif else tab.ikon,
                            contentDescription = null
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            style = CekDapurText.LabelSm.copy(
                                fontWeight = if (aktif) FontWeight.SemiBold else FontWeight.Normal
                            )
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CekDapurColors.Primary,
                        selectedTextColor = CekDapurColors.Primary,
                        unselectedIconColor = CekDapurColors.OnSurfaceVariant,
                        unselectedTextColor = CekDapurColors.OnSurfaceVariant,
                        indicatorColor = Color.Transparent
                    )
                )
            }
        }
    }
}
