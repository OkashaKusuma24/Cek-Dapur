package com.cekdapur.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Typography tokens matching `design_system.md` (CekDapur v2.0.0) and `CekDapurBottomBar`.
 */
object CekDapurText {
    val DisplayLg = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 34.sp
    )
    val HeadlineLg = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    )
    val HeadlineMd = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    )
    val HeadlineSm = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 23.4.sp
    )
    val TitleLg = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 21.6.sp
    )
    val TitleMd = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.25.sp
    )
    val BodyMd = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp
    )
    val BodySm = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.85.sp
    )
    val LabelLg = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.2.sp
    )
    val LabelMd = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 15.6.sp
    )
    val LabelSm = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 13.2.sp,
        letterSpacing = 0.55.sp
    )
}

val Typography = Typography(
    displaySmall = CekDapurText.DisplayLg,
    headlineLarge = CekDapurText.HeadlineLg,
    headlineMedium = CekDapurText.HeadlineMd,
    headlineSmall = CekDapurText.HeadlineSm,
    titleLarge = CekDapurText.TitleLg,
    titleMedium = CekDapurText.TitleMd,
    bodyLarge = CekDapurText.BodyMd,
    bodyMedium = CekDapurText.BodyMd,
    bodySmall = CekDapurText.BodySm,
    labelLarge = CekDapurText.LabelLg,
    labelMedium = CekDapurText.LabelMd,
    labelSmall = CekDapurText.LabelSm
)
