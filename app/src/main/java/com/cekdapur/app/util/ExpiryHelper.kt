package com.cekdapur.app.util

import androidx.compose.ui.graphics.Color
import com.cekdapur.app.ui.theme.CekDapurColors
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

enum class ExpiryUrgency {
    CRITICAL, // < 3 days or expired
    WARNING,  // 3..7 days
    SAFE,     // > 7 days
    NONE      // no expiry date set
}

data class ExpiryBadgeInfo(
    val label: String,
    val urgency: ExpiryUrgency,
    val containerColor: Color,
    val contentColor: Color
)

object ExpiryHelper {

    private val indonesianLocale = Locale.forLanguageTag("id-ID")
    private val displayFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", indonesianLocale)

    fun parseIsoDate(isoDate: String?): LocalDate? {
        if (isoDate.isNullOrBlank()) return null
        return runCatching { LocalDate.parse(isoDate.take(10)) }.getOrNull()
    }

    fun formatDisplayDate(isoDate: String?): String {
        val date = parseIsoDate(isoDate) ?: return "Belum diatur"
        return date.format(displayFormatter)
    }

    fun daysUntilExpiry(isoDate: String?, today: LocalDate = LocalDate.now()): Long? {
        val date = parseIsoDate(isoDate) ?: return null
        return ChronoUnit.DAYS.between(today, date)
    }

    fun getBadgeInfo(isoDate: String?, today: LocalDate = LocalDate.now()): ExpiryBadgeInfo {
        val days = daysUntilExpiry(isoDate, today)
            ?: return ExpiryBadgeInfo(
                label = "Tanpa tanggal",
                urgency = ExpiryUrgency.NONE,
                containerColor = CekDapurColors.SurfaceDim,
                contentColor = CekDapurColors.TextSecondary
            )

        return when {
            days < 0 -> ExpiryBadgeInfo(
                label = "Kedaluwarsa",
                urgency = ExpiryUrgency.CRITICAL,
                containerColor = CekDapurColors.ErrorContainer,
                contentColor = CekDapurColors.OnErrorContainer
            )
            days == 0L -> ExpiryBadgeInfo(
                label = "Hari ini",
                urgency = ExpiryUrgency.CRITICAL,
                containerColor = CekDapurColors.ErrorContainer,
                contentColor = CekDapurColors.OnErrorContainer
            )
            days < 3 -> ExpiryBadgeInfo(
                label = "$days hari lagi",
                urgency = ExpiryUrgency.CRITICAL,
                containerColor = CekDapurColors.ErrorContainer,
                contentColor = CekDapurColors.OnErrorContainer
            )
            days <= 7 -> ExpiryBadgeInfo(
                label = "$days hari lagi",
                urgency = ExpiryUrgency.WARNING,
                containerColor = CekDapurColors.WarningContainer,
                contentColor = CekDapurColors.OnWarningContainer
            )
            else -> ExpiryBadgeInfo(
                label = "$days hari lagi",
                urgency = ExpiryUrgency.SAFE,
                containerColor = CekDapurColors.SuccessContainer,
                contentColor = CekDapurColors.OnSuccessContainer
            )
        }
    }

    fun formatQuantity(quantity: BigDecimal, unit: String): String {
        val cleanNumber = quantity.stripTrailingZeros().toPlainString()
        return "$cleanNumber $unit"
    }

    fun getFunFact(name: String, storageLocation: String?): String {
        val lowerName = name.lowercase(indonesianLocale)
        return when {
            "susu" in lowerName ->
                "Susu yang sudah dibuka sebaiknya disimpan di kulkas suhu 4°C dan dihabiskan dalam 3–4 hari agar tetap segar dan aman diminum."
            "roti" in lowerName ->
                "Roti tawar lebih awet jika disimpan di tempat sejuk dan kering. Hindari kulkas biasa karena membuat roti cepat kering."
            "telur" in lowerName ->
                "Simpan telur di rak bagian dalam kulkas (bukan di pintu) agar suhunya stabil dan bertahan hingga 3–5 minggu."
            "mie" in lowerName || "mi" in lowerName ->
                "Simpan mie instan di wadah kering dan kedap udara agar bumbu dan teksturnya tetap terjaga."
            storageLocation.equals("Freezer", ignoreCase = true) ->
                "Bahan di freezer bertahan jauh lebih lama pada suhu -18°C. Beri label tanggal masuk agar mudah dipantau."
            storageLocation.equals("Kulkas", ignoreCase = true) ->
                "Atur bahan yang paling cepat kedaluwarsa di bagian depan kulkas agar selalu terlihat dan tidak terlupa."
            else ->
                "Periksa stok secara berkala dan dahulukan bahan dengan tanggal kedaluwarsa terdekat untuk mengurangi makanan terbuang."
        }
    }
}
