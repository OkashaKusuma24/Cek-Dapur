package com.cekdapur.app.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cekdapur.app.ui.components.CekDapurBottomBar
import com.cekdapur.app.ui.components.TabUtama
import com.cekdapur.app.ui.stok.BerandaStokScreen
import com.cekdapur.app.ui.stok.DetailBarangScreen
import com.cekdapur.app.ui.stok.StokViewModel
import com.cekdapur.app.ui.stok.TambahUbahBarangScreen
import com.cekdapur.app.ui.theme.CekDapurColors
import com.cekdapur.app.ui.theme.CekDapurText

object CekDapurRoutes {
    const val STOK_BERANDA = "stok/beranda"
    const val STOK_TAMBAH = "stok/tambah"
    const val STOK_DETAIL = "stok/detail/{itemId}"
    const val STOK_UBAH = "stok/ubah/{itemId}"
    const val PENGINGAT = "pengingat"
    const val RIWAYAT = "riwayat"

    fun detail(itemId: String) = "stok/detail/$itemId"
    fun ubah(itemId: String) = "stok/ubah/$itemId"
}

@Composable
fun CekDapurNavGraph(
    navController: NavHostController = rememberNavController(),
    stokViewModel: StokViewModel = viewModel()
) {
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
            PlaceholderTabScreen(
                tab = TabUtama.PENGINGAT,
                title = "Pengingat Kedaluwarsa",
                subtitle = "Modul Use Case 2 akan terhubung di sini.",
                onTabClick = navigateToTab
            )
        }

        composable(CekDapurRoutes.RIWAYAT) {
            PlaceholderTabScreen(
                tab = TabUtama.RIWAYAT,
                title = "Riwayat Stok",
                subtitle = "Modul Use Case 3 akan terhubung di sini.",
                onTabClick = navigateToTab
            )
        }
    }
}

@Composable
private fun PlaceholderTabScreen(
    tab: TabUtama,
    title: String,
    subtitle: String,
    onTabClick: (TabUtama) -> Unit
) {
    Scaffold(
        containerColor = CekDapurColors.Background,
        bottomBar = {
            CekDapurBottomBar(
                selected = tab,
                onTabClick = onTabClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = CekDapurText.HeadlineMd,
                color = CekDapurColors.TextPrimary
            )
            Text(
                text = subtitle,
                style = CekDapurText.BodyMd,
                color = CekDapurColors.TextSecondary
            )
        }
    }
}
