
package com.cekdapur.app.ui.riwayat

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cekdapur.app.data.model.StockHistory
import com.cekdapur.app.ui.components.CekDapurBottomBar
import com.cekdapur.app.ui.components.TabUtama
import com.cekdapur.app.ui.riwayat.RiwayatViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun RiwayatNavigation(
    bottomBar: @Composable () -> Unit = {
        CekDapurBottomBar(selected = TabUtama.RIWAYAT)
    }
) {
    val viewModel: RiwayatViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    var selectedItemId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(Unit) {
        viewModel.loadRiwayat()
    }

    BackHandler(enabled = selectedItemId != null) {
        selectedItemId = null
    }

    val selectedHistory = uiState.riwayat.firstOrNull {
        it.id == selectedItemId
    }

    if (selectedHistory != null) {
        DetailRiwayatScreen(
            data = selectedHistory.toDetailRiwayatData(),
            onBack = {
                selectedItemId = null
            },
            onLihatBarang = {
                // Belum dihubungkan ke halaman Detail Barang.
            },
            onDelete = {
                // Riwayat bersifat read-only, tidak dihapus dari layar ini.
            }
        )
    } else {
        RiwayatScreen(
            riwayat = uiState.riwayat,
            isLoading = uiState.isLoading,
            error = uiState.error,
            onRiwayatClick = { clickedId ->
                selectedItemId = clickedId
            },
            bottomBar = bottomBar
        )
    }
}

private fun StockHistory.toDetailRiwayatData(): DetailRiwayatData {
    val zone = ZoneId.systemDefault()

    val formattedTime = runCatching {
        Instant.parse(createdAt)
            .atZone(zone)
            .format(
                DateTimeFormatter.ofPattern(
                    "d MMM yyyy, HH.mm",
                    Locale.forLanguageTag("id-ID")
                )
            )
    }.getOrDefault("-")

    fun formatQuantity(value: Double?): String {
        if (value == null) return "-"
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            value.toString()
        }
    }

    val beforeValue = formatQuantity(quantityBefore)
    val afterValue = formatQuantity(quantityAfter)

    val changeValue = if (
        quantityBefore != null && quantityAfter != null
    ) {
        val difference = quantityAfter - quantityBefore
        val formattedDifference = formatQuantity(kotlin.math.abs(difference))
        val sign = when {
            difference > 0 -> "+"
            difference < 0 -> "-"
            else -> ""
        }
        "$sign$formattedDifference $unit"
    } else {
        "-"
    }

    return DetailRiwayatData(
        name = itemName,
        tipe = TipeKejadian.dariAksi(action),
        time = formattedTime,
        before = "$beforeValue $unit",
        after = "$afterValue $unit",
        change = changeValue,
        category = null,
        bisaLihatBarang = false
    )
}
