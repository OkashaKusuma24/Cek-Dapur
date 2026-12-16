package com.cekdapur.app.ui.riwayat

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.cekdapur.app.ui.theme.CekDapurColors

/**
 * Gaya tampilan tiap jenis kejadian di Riwayat (sesuai Figma):
 * dipakai hijau, dibuang merah, ditambahkan biru, sisanya abu-abu.
 * Dipakai bersama oleh Daftar Riwayat dan Detail Riwayat.
 */
enum class TipeKejadian(
    val label: String,
    val warna: Color,
    val wadah: Color,
    val ikon: ImageVector
) {
    DIPAKAI("Dipakai", CekDapurColors.Success, CekDapurColors.SuccessContainer, Icons.Default.Check),
    DIBUANG("Dibuang", CekDapurColors.Error, CekDapurColors.ErrorContainer, Icons.Default.Delete),
    DITAMBAHKAN("Ditambahkan", CekDapurColors.Info, CekDapurColors.InfoContainer, Icons.Default.Add),
    DIKOREKSI("Dikoreksi", CekDapurColors.OnSurfaceVariant, CekDapurColors.SurfaceDim, Icons.Default.Edit),
    DIHAPUS("Dihapus", CekDapurColors.OnSurfaceVariant, CekDapurColors.SurfaceDim, Icons.Default.Close);

    companion object {
        fun dariAksi(aksi: String?): TipeKejadian = when (aksi) {
            "used" -> DIPAKAI
            "wasted" -> DIBUANG
            "added" -> DITAMBAHKAN
            "deleted" -> DIHAPUS
            "adjusted" -> DIKOREKSI
            "restored" -> DIKOREKSI
            else -> DIKOREKSI
        }
    }
}