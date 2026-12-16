package com.cekdapur.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Token dari DESIGN.md (CekDapur Design System v2.0.0).
 * Semua layar memakai nama token ini, bukan kode hex di dalam layar.
 * Dibungkus object supaya tidak bentrok dengan Color.kt bawaan Android Studio.
 */
object CekDapurColors {
    val Primary = Color(0xFFD9441F)
    val Secondary = Color(0xFFE8702A)
    val Background = Color(0xFFFAF7F5)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceDim = Color(0xFFF3EEEA)

    val OnSurface = Color(0xFF1F1A17)          // text-primary
    val OnSurfaceVariant = Color(0xFF6B7280)   // text-secondary
    val TextMuted = Color(0xFF9CA3AF)

    val Border = Color(0xFFE8E2DD)
    val OutlineVariant = Color(0xFFF1ECE8)

    val Error = Color(0xFFDC2626)
    val ErrorContainer = Color(0xFFFEE2E2)
    val Warning = Color(0xFFF59E0B)
    val WarningContainer = Color(0xFFFEF3C7)
    val Success = Color(0xFF16A34A)
    val SuccessContainer = Color(0xFFDCFCE7)

    // TIDAK ADA di DESIGN.md. Diambil dari Figma (ikon "Ditambahkan").
    // Sebaiknya ditambahkan ke DESIGN.md supaya tim memakai nilai yang sama.
    val Info = Color(0xFF2563EB)
    val InfoContainer = Color(0xFFDBEAFE)
}

/**
 * Font desain: Plus Jakarta Sans. Sementara memakai font bawaan sistem.
 * Untuk memasangnya: taruh file font di res/font, lalu ganti dengan
 *   FontFamily(Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal), ...)
 */
val CekDapurFontFamily: FontFamily = FontFamily.Default

/** Gaya teks dari DESIGN.md. lineHeight = fontSize x rasio di DESIGN.md. */
object CekDapurText {
    val HeadlineLg = TextStyle(fontFamily = CekDapurFontFamily, fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp)
    val HeadlineMd = TextStyle(fontFamily = CekDapurFontFamily, fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp)
    val HeadlineSm = TextStyle(fontFamily = CekDapurFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 23.sp)
    val TitleLg = TextStyle(fontFamily = CekDapurFontFamily, fontSize = 16.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp)
    val BodyMd = TextStyle(fontFamily = CekDapurFontFamily, fontSize = 14.sp, fontWeight = FontWeight.Normal, lineHeight = 21.sp)
    val BodySm = TextStyle(fontFamily = CekDapurFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Normal, lineHeight = 19.sp)
    val LabelLg = TextStyle(fontFamily = CekDapurFontFamily, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, lineHeight = 18.sp)
    val LabelMd = TextStyle(fontFamily = CekDapurFontFamily, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, lineHeight = 16.sp)
    val LabelSm = TextStyle(fontFamily = CekDapurFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, lineHeight = 13.sp)
}