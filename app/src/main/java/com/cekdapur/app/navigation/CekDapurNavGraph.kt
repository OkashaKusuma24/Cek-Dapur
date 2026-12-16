package com.cekdapur.app.navigation

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cekdapur.app.ReminderScheduler
import com.cekdapur.app.ui.components.CekDapurBottomBar
import com.cekdapur.app.ui.components.TabUtama
import com.cekdapur.app.ui.pengingat.ReminderScreen
import com.cekdapur.app.ui.pengingat.ReminderSettingsScreen
import com.cekdapur.app.ui.riwayat.RiwayatNavigation
import com.cekdapur.app.ui.stok.BerandaStokScreen
import com.cekdapur.app.ui.stok.DetailBarangScreen
import com.cekdapur.app.ui.stok.StokViewModel
import com.cekdapur.app.ui.stok.TambahUbahBarangScreen

object CekDapurRoutes {
    const val STOK_BERANDA = "stok/beranda"
    const val STOK_TAMBAH = "stok/tambah"
    const val STOK_DETAIL = "stok/detail/{itemId}"
    const val STOK_UBAH = "stok/ubah/{itemId}"
    const val PENGINGAT = "pengingat"
    const val PENGINGAT_SETTINGS = "pengingat/settings"
    const val RIWAYAT = "riwayat"

    fun detail(itemId: String) = "stok/detail/$itemId"
    fun ubah(itemId: String) = "stok/ubah/$itemId"
}

@Composable
fun CekDapurNavGraph(
    navController: NavHostController = rememberNavController(),
    stokViewModel: StokViewModel = viewModel()
) {
    val context = LocalContext.current
    val navigateToTab: (TabUtama) -> Unit = { tab ->
        val route = when (tab) {
            TabUtama.STOK -> CekDapurRoutes.STOK_BERANDA
            TabUtama.PENGINGAT -> CekDapurRoutes.PENGINGAT
            TabUtama.RIWAYAT -> CekDapurRoutes.RIWAYAT
        }
        navController.navigate(route) {
            popUpTo(CekDapurRoutes.STOK_BERANDA) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = CekDapurRoutes.STOK_BERANDA
    ) {
        composable(CekDapurRoutes.STOK_BERANDA) {
            BerandaStokScreen(
                viewModel = stokViewModel,
                onAddClick = { navController.navigate(CekDapurRoutes.STOK_TAMBAH) },
                onItemClick = { item -> navController.navigate(CekDapurRoutes.detail(item.id)) },
                onTabClick = navigateToTab
            )
        }

        composable(CekDapurRoutes.STOK_TAMBAH) {
            TambahUbahBarangScreen(
                viewModel = stokViewModel,
                onBackClick = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(
            route = CekDapurRoutes.STOK_DETAIL,
            arguments = listOf(navArgument("itemId") { type = NavType.StringType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getString("itemId").orEmpty()
            DetailBarangScreen(
                itemId = itemId,
                viewModel = stokViewModel,
                onBackClick = { navController.popBackStack() },
                onEditClick = { item -> navController.navigate(CekDapurRoutes.ubah(item.id)) },
                onOpenReminderClick = { navigateToTab(TabUtama.PENGINGAT) },
                onOpenHistoryClick = { navigateToTab(TabUtama.RIWAYAT) },
                onDeleted = { navController.popBackStack() }
            )
        }

        composable(
            route = CekDapurRoutes.STOK_UBAH,
            arguments = listOf(navArgument("itemId") { type = NavType.StringType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getString("itemId").orEmpty()
            val item = stokViewModel.getItemById(itemId)
            TambahUbahBarangScreen(
                viewModel = stokViewModel,
                existingItem = item,
                onBackClick = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        composable(CekDapurRoutes.PENGINGAT) {
            ReminderScreen(
                onSettingsClick = {
                    navController.navigate(CekDapurRoutes.PENGINGAT_SETTINGS)
                },
                onMarkFinishedClick = { reminderItem ->
                    navController.navigate(CekDapurRoutes.detail(reminderItem.id))
                },
                bottomBar = {
                    CekDapurBottomBar(
                        selected = TabUtama.PENGINGAT,
                        onTabClick = navigateToTab
                    )
                }
            )
        }

        composable(CekDapurRoutes.PENGINGAT_SETTINGS) {
            val preferences = remember {
                context.getSharedPreferences("reminder_settings", Context.MODE_PRIVATE)
            }
            val savedEnabled = preferences.getBoolean("reminder_enabled", true)
            val savedDaysBefore = preferences.getInt("reminder_days_before", 3)
            val savedTime = preferences.getString("reminder_time", "08.00") ?: "08.00"

            ReminderSettingsScreen(
                previewItemCount = 3,
                initialEnabled = savedEnabled,
                initialDaysBefore = savedDaysBefore,
                initialTime = savedTime,
                onBackClick = { navController.popBackStack() },
                onSaveClick = { enabled, daysBefore, time ->
                    preferences.edit()
                        .putBoolean("reminder_enabled", enabled)
                        .putInt("reminder_days_before", daysBefore)
                        .putString("reminder_time", time)
                        .apply()

                    if (enabled) {
                        ReminderScheduler.schedule(context)
                        ReminderScheduler.runNow(context, resetDailyThrottle = true)
                    } else {
                        ReminderScheduler.cancel(context)
                    }
                    navController.popBackStack()
                }
            )
        }

        composable(CekDapurRoutes.RIWAYAT) {
            RiwayatNavigation(
                bottomBar = {
                    CekDapurBottomBar(
                        selected = TabUtama.RIWAYAT,
                        onTabClick = navigateToTab
                    )
                }
            )
        }
    }
}
