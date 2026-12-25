package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalHandheldPalette = staticCompositionLocalOf { paletteForShell(ShellStyle.CREAM_SOLAR) }

private val RetroShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PixoPetTheme(
    shellStyle: ShellStyle = ShellStyle.CREAM_SOLAR,
    content: @Composable () -> Unit
) {
    val palette = paletteForShell(shellStyle)
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = Color(0xFF101915),
            primaryContainer = palette.accentSoft,
            onPrimaryContainer = palette.ink,
            secondary = palette.buttonSecondary,
            onSecondary = Color(0xFF1C160C),
            background = palette.screenBackdropBottom,
            onBackground = palette.ink,
            surface = palette.cardSurface,
            onSurface = palette.ink,
            surfaceVariant = palette.shellTop,
            onSurfaceVariant = palette.inkMuted,
            outline = palette.cardBorder,
            error = PixelDanger,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            primaryContainer = palette.accentSoft,
            onPrimaryContainer = palette.ink,
            secondary = palette.buttonSecondary,
            onSecondary = palette.ink,
            background = palette.screenBackdropBottom,
            onBackground = palette.ink,
            surface = palette.cardSurface,
            onSurface = palette.ink,
            surfaceVariant = palette.shellTop,
            onSurfaceVariant = palette.inkMuted,
            outline = palette.cardBorder,
            error = PixelDanger,
            onError = Color.White
        )
    }

    CompositionLocalProvider(LocalHandheldPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PixoPetTypography,
            shapes = RetroShapes,
            content = content
        )
    }
}
