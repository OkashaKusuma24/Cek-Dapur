@file:OptIn(ExperimentalMaterial3Api::class)

package com.cekdapur.app.ui.riwayat

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cekdapur.app.ui.components.CekDapurBottomBar
import com.cekdapur.app.ui.components.TabUtama
import com.cekdapur.app.ui.theme.CekDapurColors
import com.cekdapur.app.ui.theme.CekDapurText
import com.cekdapur.app.ui.theme.CekDapurTheme
import com.cekdapur.app.data.model.StockHistory
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Satu kejadian di daftar. Data contoh sampai ViewModel dan Supabase tersambung. */
private data class RiwayatItem(
    val id: String,
    val name: String,
    val tipe: TipeKejadian,
    val before: String,
    val after: String,
    val unit: String,
    val time: String,
    val dateGroup: String
)


// Angka ringkasan bulan ini (sementara tetap). Nanti dihitung dari kejadian Dipakai
// dan Dibuang pada bulan berjalan.
private const val RINGKASAN_DIPAKAI = 12
private const val RINGKASAN_DIBUANG = 3

private enum class FilterRiwayat(val label: String, val tipe: TipeKejadian?) {
    SEMUA("Semua", null),
    DITAMBAHKAN("Ditambahkan", TipeKejadian.DITAMBAHKAN),
    DIPAKAI("Dipakai", TipeKejadian.DIPAKAI),
    DIBUANG("Dibuang", TipeKejadian.DIBUANG),
    DIKOREKSI("Dikoreksi", TipeKejadian.DIKOREKSI)
}

/**
 * Daftar Riwayat (tab "Riwayat").
 *
 * bottomBar: bawaannya bottom navigation bersama dengan tab Riwayat aktif, jadi tampilan
 * tidak berubah. Kalau nanti navigasi utama tim sudah memegang bottom bar sendiri,
 * isi dengan `{}` supaya tidak muncul dua kali.
 */
@Composable
fun RiwayatScreen(
    riwayat: List<StockHistory> = emptyList(),
    isLoading: Boolean = false,
    error: String? = null,
    onRiwayatClick: (String) -> Unit = {},
    bottomBar: @Composable () -> Unit = {
        CekDapurBottomBar(selected = TabUtama.RIWAYAT)
    }
) {
    var filterName by rememberSaveable {
        mutableStateOf(FilterRiwayat.SEMUA.name)
    }

    val selectedFilter = FilterRiwayat.valueOf(filterName)

    val zone = remember {
        ZoneId.systemDefault()
    }

    val today = remember {
        LocalDate.now(zone)
    }

    val formatter = remember {
        DateTimeFormatter.ofPattern("HH.mm", Locale("id", "ID"))
    }

    val items = remember(riwayat) {
        riwayat.map { history ->
            val dateTime = Instant.parse(history.createdAt)
                .atZone(zone)

            RiwayatItem(
                id = history.id,
                name = history.itemName,
                tipe = TipeKejadian.dariAksi(history.action),
                before = history.quantityBefore?.toString() ?: "-",
                after = history.quantityAfter?.toString() ?: "-",
                unit = history.unit,
                time = dateTime.format(formatter),
                dateGroup = when (dateTime.toLocalDate()) {
                    today -> "HARI INI"
                    today.minusDays(1) -> "KEMARIN"
                    else -> dateTime.format(
                        DateTimeFormatter.ofPattern(
                            "dd MMM",
                            Locale("id", "ID")
                        )
                    ).uppercase(Locale("id", "ID"))
                }
            )
        }
    }

    val groups = remember(items, selectedFilter) {
        items
            .filter {
                selectedFilter.tipe == null ||
                        it.tipe == selectedFilter.tipe
            }
            .groupBy { it.dateGroup }
            .toList()
    }

    val bulanIni = remember(riwayat) {
        riwayat.filter {
            runCatching {
                Instant.parse(it.createdAt)
                    .atZone(zone)
                    .toLocalDate()
                    .let { date ->
                        date.month == today.month &&
                                date.year == today.year
                    }
            }.getOrDefault(false)
        }
    }

    val dipakai = bulanIni.count { it.action == "used" }
    val dibuang = bulanIni.count { it.action == "wasted" }

    Scaffold(
        containerColor = CekDapurColors.Background,
        topBar = {
            Text(
                text = "Riwayat",
                style = CekDapurText.HeadlineLg,
                color = CekDapurColors.OnSurface,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = 8.dp
                    )
            )
        },
        bottomBar = bottomBar
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SummaryCard(
                    dipakai = dipakai,
                    dibuang = dibuang
                )
            }

            item {
                FilterRow(
                    selected = selectedFilter,
                    onSelect = { filterName = it.name }
                )
            }

            if (isLoading) {
                item {
                    Text(
                        text = "Memuat riwayat...",
                        style = CekDapurText.BodyMd,
                        color = CekDapurColors.OnSurfaceVariant
                    )
                }
            } else if (error != null) {
                item {
                    Text(
                        text = "Gagal memuat riwayat: $error",
                        style = CekDapurText.BodyMd,
                        color = CekDapurColors.Error
                    )
                }
            } else if (groups.isEmpty()) {
                item {
                    Text(
                        text = "Belum ada riwayat untuk kategori ini.",
                        style = CekDapurText.BodyMd,
                        color = CekDapurColors.OnSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            } else {
                groups.forEach { (tanggal, daftar) ->

                    item(key = "header_$tanggal") {
                        Text(
                            text = tanggal,
                            style = CekDapurText.LabelSm,
                            color = CekDapurColors.Primary
                        )
                    }

                    items(
                        items = daftar,
                        key = { it.id }
                    ) { item ->
                        HistoryCard(
                            item = item,
                            onClick = {
                                onRiwayatClick(item.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

// ---------- Kartu ringkasan + donut ----------

@Composable
private fun SummaryCard(dipakai: Int, dibuang: Int) {
    val total = dipakai + dibuang
    val persen = if (total == 0) 0 else dipakai * 100 / total

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CekDapurColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "RINGKASAN BULAN INI",
                style = CekDapurText.LabelSm,
                color = CekDapurColors.Primary
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DonutChart(dipakai = dipakai, dibuang = dibuang, persen = persen)

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "$dipakai Dipakai",
                            style = CekDapurText.LabelLg,
                            color = CekDapurColors.Success
                        )
                        Text(
                            text = "$dibuang Dibuang",
                            style = CekDapurText.LabelLg,
                            color = CekDapurColors.Error
                        )
                    }
                    Text(
                        text = when {
                            total == 0 -> "Belum ada pemakaian bulan ini."
                            persen >= 80 -> "$persen% makananmu terpakai. Pertahankan!"
                            else -> "$persen% makananmu terpakai. Yuk kurangi yang terbuang."
                        },
                        style = CekDapurText.BodySm,
                        color = CekDapurColors.OnSurfaceVariant
                    )
                }
            }
        }
    }
}

/** Donut hijau (dipakai) dan merah (dibuang), proporsinya dihitung dari angka. */
@Composable
private fun DonutChart(dipakai: Int, dibuang: Int, persen: Int) {
    val total = dipakai + dibuang
    val sweepDipakai = if (total == 0) 0f else 360f * dipakai / total

    Box(modifier = Modifier.size(76.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val tebal = 10.dp.toPx()
            // Digeser setengah tebal garis supaya tidak terpotong di tepi Canvas
            val topLeft = Offset(tebal / 2, tebal / 2)
            val ukuran = Size(size.width - tebal, size.height - tebal)

            if (total == 0) {
                drawArc(
                    color = CekDapurColors.OutlineVariant,
                    startAngle = -90f, sweepAngle = 360f, useCenter = false,
                    topLeft = topLeft, size = ukuran, style = Stroke(width = tebal)
                )
            } else {
                drawArc(
                    color = CekDapurColors.Success,
                    startAngle = -90f, sweepAngle = sweepDipakai, useCenter = false,
                    topLeft = topLeft, size = ukuran, style = Stroke(width = tebal)
                )
                drawArc(
                    color = CekDapurColors.Error,
                    startAngle = -90f + sweepDipakai, sweepAngle = 360f - sweepDipakai, useCenter = false,
                    topLeft = topLeft, size = ukuran, style = Stroke(width = tebal)
                )
            }
        }
        Text(text = "$persen%", style = CekDapurText.TitleLg, color = CekDapurColors.OnSurface)
    }
}

// ---------- Filter ----------

@Composable
private fun FilterRow(selected: FilterRiwayat, onSelect: (FilterRiwayat) -> Unit) {
    // Lima filter tidak muat satu layar, jadi barisnya bisa digeser ke samping
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterRiwayat.entries.forEach { filter ->
            val dipilih = filter == selected
            FilterChip(
                selected = dipilih,
                onClick = { onSelect(filter) },
                label = { Text(text = filter.label, style = CekDapurText.LabelMd, maxLines = 1) },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = CekDapurColors.Surface,
                    labelColor = CekDapurColors.OnSurfaceVariant,
                    selectedContainerColor = CekDapurColors.Primary,
                    selectedLabelColor = Color.White
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = dipilih,
                    borderColor = CekDapurColors.Border,
                    selectedBorderColor = CekDapurColors.Primary
                )
            )
        }
    }
}

// ---------- Kartu kejadian (RowView/ItemView) ----------

@Composable
private fun HistoryCard(item: RiwayatItem, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CekDapurColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IkonKejadian(item.tipe)

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = item.name, style = CekDapurText.LabelLg, color = CekDapurColors.OnSurface)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = item.tipe.label, style = CekDapurText.LabelMd, color = item.tipe.warna)
                    Text(
                        text = "  •  ${item.before} -> ${item.after} ${item.unit}",
                        style = CekDapurText.BodySm,
                        color = CekDapurColors.OnSurfaceVariant
                    )
                }
            }

            // Jam di kanan atas kartu
            Text(
                text = item.time,
                style = CekDapurText.BodySm,
                color = CekDapurColors.OnSurfaceVariant,
                modifier = Modifier.align(Alignment.Top)
            )
        }
    }
}

@Composable
private fun IkonKejadian(tipe: TipeKejadian) {
    Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = tipe.wadah) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = tipe.ikon,
                contentDescription = null,
                tint = tipe.warna,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// ---------- Preview (untuk laporan: Layout Screen dan RowView/ItemView) ----------

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun RiwayatScreenPreview() {
    CekDapurTheme {
        RiwayatScreen()
    }
}

