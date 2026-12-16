package com.cekdapur.app.ui.riwayat

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cekdapur.app.ui.theme.CekDapurColors
import com.cekdapur.app.ui.theme.CekDapurText
import com.cekdapur.app.ui.theme.CekDapurTheme

/** Data yang ditampilkan di Detail Riwayat*/
data class DetailRiwayatData(
    val name: String = "Susu UHT",
    val tipe: TipeKejadian = TipeKejadian.DIPAKAI,
    val time: String = "9 Des 2026, 18.00",
    val before: String = "2 pcs",
    val after: String = "1 pcs",
    val change: String = "-1 pcs",
    val category: String? = "Susu dan olahan",
    val bisaLihatBarang: Boolean = true
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailRiwayatScreen(
    data: DetailRiwayatData = DetailRiwayatData(),
    onBack: () -> Unit = {},
    onLihatBarang: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    // rememberSaveable: sheet tetap terbuka saat layar diputar
    var showDeleteSheet by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = CekDapurColors.Background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Detail Riwayat",
                        style = CekDapurText.HeadlineSm,
                        color = CekDapurColors.OnSurface
                    )
                },
                navigationIcon = { BackButton(onClick = onBack) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CekDapurColors.Background,
                    scrolledContainerColor = CekDapurColors.Background
                )
            )
        },
        bottomBar = {
            TextButton(
                onClick = { showDeleteSheet = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = "Hapus Catatan",
                    style = CekDapurText.LabelLg,
                    color = CekDapurColors.Error
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HeaderCard(data)
            InfoCard(data)
            if (data.bisaLihatBarang) {
                LihatBarangButton(onClick = onLihatBarang)
            }
        }
    }

    if (showDeleteSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDeleteSheet = false },
            containerColor = CekDapurColors.Surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            HapusCatatanSheetContent(
                onCancel = { showDeleteSheet = false },
                onConfirm = {
                    showDeleteSheet = false
                    onDelete()
                }
            )
        }
    }
}

/** Tombol kembali bulat putih, sesuai Figma. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BackButton(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.padding(start = 8.dp).size(40.dp),
        shape = CircleShape,
        color = CekDapurColors.Surface,
        shadowElevation = 1.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Kembali",
                tint = CekDapurColors.OnSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun HeaderCard(data: DetailRiwayatData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CekDapurColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = data.tipe.wadah
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = data.tipe.ikon,
                        contentDescription = null,
                        tint = data.tipe.warna,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Text(
                text = data.name,
                style = CekDapurText.HeadlineLg,
                color = CekDapurColors.OnSurface
            )

            Surface(shape = RoundedCornerShape(50), color = data.tipe.wadah) {
                Text(
                    text = data.tipe.label,
                    style = CekDapurText.LabelMd,
                    color = data.tipe.warna,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun InfoCard(data: DetailRiwayatData) {
    // Baris Kategori hanya muncul jika datanya ada
    val baris = buildList {
        add(Triple("Waktu", data.time, CekDapurColors.OnSurface))
        add(Triple("Jumlah sebelum", data.before, CekDapurColors.OnSurface))
        add(Triple("Jumlah sesudah", data.after, CekDapurColors.OnSurface))
        add(Triple("Perubahan", data.change, data.tipe.warna))
        data.category?.let { add(Triple("Kategori", it, CekDapurColors.OnSurface)) }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CekDapurColors.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            baris.forEachIndexed { index, (label, nilai, warna) ->
                DetailRow(
                    label = label,
                    value = nilai,
                    valueColor = warna,
                    showDivider = index < baris.lastIndex
                )
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    valueColor: Color,
    showDivider: Boolean
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = CekDapurText.BodyMd, color = CekDapurColors.OnSurfaceVariant)
            Text(text = value, style = CekDapurText.LabelLg, color = valueColor)
        }
        if (showDivider) {
            HorizontalDivider(color = CekDapurColors.OutlineVariant, thickness = 1.dp)
        }
    }
}

@Composable
private fun LihatBarangButton(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, CekDapurColors.Border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = CekDapurColors.Surface,
            contentColor = CekDapurColors.OnSurface
        )
    ) {
        Text(text = "Lihat Barang", style = CekDapurText.LabelMd)
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
        )
    }
}

/** Isi bottom sheet konfirmasi hapus (frame 8a di Figma). */
@Composable
private fun HapusCatatanSheetContent(
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier.size(56.dp),
            shape = CircleShape,
            color = CekDapurColors.ErrorContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = CekDapurColors.Error,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Text(
            text = "Hapus catatan ini?",
            style = CekDapurText.HeadlineMd,
            color = CekDapurColors.OnSurface
        )

        Text(
            text = "Catatan hanya dihapus dari riwayat. Jumlah stok barang tidak berubah.",
            style = CekDapurText.BodySm,
            color = CekDapurColors.OnSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, CekDapurColors.Border),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CekDapurColors.Surface,
                    contentColor = CekDapurColors.OnSurface
                )
            ) { Text("Batal", style = CekDapurText.LabelLg) }

            Button(
                onClick = onConfirm,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CekDapurColors.Error,
                    contentColor = Color.White
                )
            ) { Text("Hapus", style = CekDapurText.LabelLg) }
        }
    }
}

// ---------- Preview (untuk screenshot layout di laporan) ----------

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun DetailRiwayatScreenPreview() {
    CekDapurTheme { DetailRiwayatScreen() }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
private fun DetailRiwayatDibuangPreview() {
    CekDapurTheme {
        DetailRiwayatScreen(
            data = DetailRiwayatData(
                name = "Bayam Segar",
                tipe = TipeKejadian.DIBUANG,
                time = "9 Des 2026, 16.30",
                before = "2 pcs",
                after = "0 pcs",
                change = "-2 pcs",
                category = null
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HapusCatatanSheetPreview() {
    CekDapurTheme {
        Surface(color = CekDapurColors.Surface) {
            HapusCatatanSheetContent(onCancel = {}, onConfirm = {})
        }
    }
}