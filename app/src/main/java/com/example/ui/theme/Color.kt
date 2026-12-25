package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Shared LCD & Semantic Status Tokens
val LcdDayTop = Color(0xFFD6E3BD)
val LcdDayBottom = Color(0xFFBACBA0)
val LcdNightTop = Color(0xFF283A30)
val LcdNightBottom = Color(0xFF1D2B23)
val LcdInkDark = Color(0xFF202F21)
val LcdInkMid = Color(0xFF425941)
val LcdInkSoft = Color(0xFF7D9372)
val LcdNightInk = Color(0xFFA7D49B)
val LcdNightSoft = Color(0xFF496649)

val PixelCoral = Color(0xFFE76F51)
val PixelAmber = Color(0xFFF4B942)
val PixelMint = Color(0xFF4DB38A)
val PixelSky = Color(0xFF53A8D8)
val PixelBerry = Color(0xFFD64B7A)
val PixelDanger = Color(0xFFD94343)

val CreamSurface = Color(0xFFFBF3E0)
val CreamBg = Color(0xFFF2E2BE)
val InkCharcoal = Color(0xFF2B241D)
val InkMuted = Color(0xFF6B5D4D)

enum class ShellStyle(val id: String, val displayName: String, val subtitle: String) {
    CREAM_SOLAR("cream_solar", "Crema Solar", "Clásico cálido"),
    MINT_POCKET("mint_pocket", "Menta Pocket", "Retro pastel"),
    GRAPE_90S("grape_90s", "Uva 90s", "Baya nostálgica"),
    NIGHT_NEO("night_neo", "Noche Neo", "Edición oscura")
}

@Immutable
data class HandheldPalette(
    val style: ShellStyle,
    val isDark: Boolean,
    val screenBackdropTop: Color,
    val screenBackdropBottom: Color,
    val shellTop: Color,
    val shellBottom: Color,
    val shellHighlight: Color,
    val shellShadow: Color,
    val bezelOuter: Color,
    val bezelInner: Color,
    val cardSurface: Color,
    val cardBorder: Color,
    val buttonPrimary: Color,
    val buttonPrimaryShadow: Color,
    val buttonSecondary: Color,
    val buttonSecondaryShadow: Color,
    val accent: Color,
    val accentSoft: Color,
    val ink: Color,
    val inkMuted: Color,
    val lcdDayTop: Color,
    val lcdDayBottom: Color
)

fun paletteForShell(style: ShellStyle): HandheldPalette = when (style) {
    ShellStyle.CREAM_SOLAR -> HandheldPalette(
        style = style,
        isDark = false,
        screenBackdropTop = Color(0xFFFFF4D9),
        screenBackdropBottom = Color(0xFFEAD29C),
        shellTop = Color(0xFFF8E5B9),
        shellBottom = Color(0xFFE7C580),
        shellHighlight = Color(0xFFFFF8E7),
        shellShadow = Color(0xFFA88346),
        bezelOuter = Color(0xFF3E4C3E),
        bezelInner = Color(0xFF263126),
        cardSurface = Color(0xFFFFF9EC),
        cardBorder = Color(0xFFDBC089),
        buttonPrimary = Color(0xFFE76F51),
        buttonPrimaryShadow = Color(0xFFA44028),
        buttonSecondary = Color(0xFFF0B43C),
        buttonSecondaryShadow = Color(0xFFAD7B1A),
        accent = Color(0xFFE76F51),
        accentSoft = Color(0xFFFBD9CE),
        ink = Color(0xFF2E261E),
        inkMuted = Color(0xFF6F5E4B),
        lcdDayTop = LcdDayTop,
        lcdDayBottom = LcdDayBottom
    )

    ShellStyle.MINT_POCKET -> HandheldPalette(
        style = style,
        isDark = false,
        screenBackdropTop = Color(0xFFE7F7F0),
        screenBackdropBottom = Color(0xFFBCE2D2),
        shellTop = Color(0xFF9ED5C3),
        shellBottom = Color(0xFF6CB8A2),
        shellHighlight = Color(0xFFD6F3E9),
        shellShadow = Color(0xFF3C7A68),
        bezelOuter = Color(0xFF224249),
        bezelInner = Color(0xFF142B30),
        cardSurface = Color(0xFFF2FBF7),
        cardBorder = Color(0xFF8CC5B3),
        buttonPrimary = Color(0xFFF2BC38),
        buttonPrimaryShadow = Color(0xFFB58515),
        buttonSecondary = Color(0xFFEB7C66),
        buttonSecondaryShadow = Color(0xFFA94D3B),
        accent = Color(0xFF2B8A72),
        accentSoft = Color(0xFFCDEEE4),
        ink = Color(0xFF1B3330),
        inkMuted = Color(0xFF476B66),
        lcdDayTop = Color(0xFFDCEFD4),
        lcdDayBottom = Color(0xFFB8D6AE)
    )

    ShellStyle.GRAPE_90S -> HandheldPalette(
        style = style,
        isDark = false,
        screenBackdropTop = Color(0xFFF3EBFA),
        screenBackdropBottom = Color(0xFFD5BFEA),
        shellTop = Color(0xFFC4A7E2),
        shellBottom = Color(0xFF9E7BC4),
        shellHighlight = Color(0xFFEADCF8),
        shellShadow = Color(0xFF65468A),
        bezelOuter = Color(0xFF3B294E),
        bezelInner = Color(0xFF241732),
        cardSurface = Color(0xFFFAF6FE),
        cardBorder = Color(0xFFBFA2DF),
        buttonPrimary = Color(0xFFE05285),
        buttonPrimaryShadow = Color(0xFF9D2C56),
        buttonSecondary = Color(0xFF5DC4B0),
        buttonSecondaryShadow = Color(0xFF318474),
        accent = Color(0xFFD04178),
        accentSoft = Color(0xFFF7D6E4),
        ink = Color(0xFF2E1F3D),
        inkMuted = Color(0xFF644E7A),
        lcdDayTop = Color(0xFFD7E2C5),
        lcdDayBottom = Color(0xFFB5C79D)
    )

    ShellStyle.NIGHT_NEO -> HandheldPalette(
        style = style,
        isDark = true,
        screenBackdropTop = Color(0xFF222731),
        screenBackdropBottom = Color(0xFF14181F),
        shellTop = Color(0xFF3A414E),
        shellBottom = Color(0xFF252A33),
        shellHighlight = Color(0xFF525C6E),
        shellShadow = Color(0xFF101318),
        bezelOuter = Color(0xFF171C22),
        bezelInner = Color(0xFF0B0E12),
        cardSurface = Color(0xFF262C36),
        cardBorder = Color(0xFF3D4655),
        buttonPrimary = Color(0xFF7FD1AE),
        buttonPrimaryShadow = Color(0xFF428267),
        buttonSecondary = Color(0xFFF0B44A),
        buttonSecondaryShadow = Color(0xFF9E7021),
        accent = Color(0xFF7FD1AE),
        accentSoft = Color(0xFF26473B),
        ink = Color(0xFFF2ECE1),
        inkMuted = Color(0xFFAAB2BE),
        lcdDayTop = Color(0xFFC2D4A9),
        lcdDayBottom = Color(0xFF9FB485)
    )
}
