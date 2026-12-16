package com.cekdapur.app.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cekdapur.app.R

enum class TabUtama(val label: String) {
    STOK("Stok"),
    PENGINGAT("Pengingat"),
    RIWAYAT("Riwayat")
}

@Composable
fun CekDapurBottomBar(
    selected: TabUtama,
    onTabClick: (TabUtama) -> Unit = {}
) {
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        color = colorScheme.surface,
        shadowElevation = 4.dp
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp
        ) {
            TabUtama.entries.forEach { tab ->
                val aktif = tab == selected

                val iconRes = when (tab) {
                    TabUtama.STOK -> R.drawable.ic_fridge
                    TabUtama.PENGINGAT -> R.drawable.ic_bell
                    TabUtama.RIWAYAT -> R.drawable.ic_history
                }

                NavigationBarItem(
                    selected = aktif,
                    onClick = { onTabClick(tab) },
                    icon = {
                        Icon(
                            painter = painterResource(id = iconRes),
                            contentDescription = tab.label
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (aktif) {
                                    FontWeight.SemiBold
                                } else {
                                    FontWeight.Normal
                                }
                            )
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colorScheme.primary,
                        selectedTextColor = colorScheme.primary,
                        unselectedIconColor = colorScheme.onSurfaceVariant,
                        unselectedTextColor = colorScheme.onSurfaceVariant,
                        indicatorColor = Color.Transparent
                    )
                )
            }
        }
    }
}
