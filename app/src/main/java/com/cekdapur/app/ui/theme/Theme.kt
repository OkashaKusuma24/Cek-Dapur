package com.cekdapur.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val CekDapurLightColorScheme = lightColorScheme(
    primary = CekDapurColors.Primary,
    onPrimary = CekDapurColors.OnPrimary,
    primaryContainer = CekDapurColors.PrimaryContainer,
    onPrimaryContainer = CekDapurColors.OnPrimaryContainer,
    secondary = CekDapurColors.Secondary,
    onSecondary = CekDapurColors.OnSecondary,
    secondaryContainer = CekDapurColors.SecondaryContainer,
    onSecondaryContainer = CekDapurColors.OnSecondaryContainer,
    background = CekDapurColors.Background,
    onBackground = CekDapurColors.OnBackground,
    surface = CekDapurColors.Surface,
    onSurface = CekDapurColors.OnSurface,
    onSurfaceVariant = CekDapurColors.OnSurfaceVariant,
    surfaceVariant = CekDapurColors.SurfaceDim,
    outline = CekDapurColors.Outline,
    outlineVariant = CekDapurColors.OutlineVariant,
    error = CekDapurColors.Error,
    onError = CekDapurColors.OnError,
    errorContainer = CekDapurColors.ErrorContainer,
    onErrorContainer = CekDapurColors.OnErrorContainer
)

@Composable
fun CekDapurTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CekDapurLightColorScheme,
        typography = Typography,
        content = content
    )
}
