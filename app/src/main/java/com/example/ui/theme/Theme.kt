package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class CustomThemeConfig(
    val primaryColorHex: String = "#D4AF37",
    val secondaryColorHex: String = "#2A0845",
    val accentColorHex: String = "#FFD700",
    val backgroundColorHex: String = "#0D061A",
    val cardRadiusDp: Int = 16,
    val themeMode: String = "dark" // "light", "dark", "custom"
)

val LocalThemeConfig = staticCompositionLocalOf { CustomThemeConfig() }

fun parseHexColor(hex: String, default: Color): Color {
    return try {
        val clean = hex.removePrefix("#")
        val colorInt = if (clean.length == 6) {
            ("FF" + clean).toLong(16)
        } else {
            clean.toLong(16)
        }
        Color(colorInt)
    } catch (e: Exception) {
        default
    }
}

fun createCustomColorScheme(config: CustomThemeConfig, isDark: Boolean): ColorScheme {
    val primary = parseHexColor(config.primaryColorHex, GoldPrimary)
    val secondary = parseHexColor(config.secondaryColorHex, RoyalPurplePrimary)
    val tertiary = parseHexColor(config.accentColorHex, GoldAccent)

    return if (isDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = MidnightBlack,
            primaryContainer = RoyalPurpleDeep,
            onPrimaryContainer = GoldLight,
            secondary = secondary,
            onSecondary = Color.White,
            secondaryContainer = SurfaceDarkElevated,
            onSecondaryContainer = TextPrimaryDark,
            tertiary = tertiary,
            onTertiary = MidnightBlack,
            background = parseHexColor(config.backgroundColorHex, MidnightBlack),
            onBackground = TextPrimaryDark,
            surface = SurfaceDark,
            onSurface = TextPrimaryDark,
            surfaceVariant = SurfaceDarkElevated,
            onSurfaceVariant = TextSecondaryDark,
            outline = SurfaceBorderDark,
            outlineVariant = Color(0x33D4AF37)
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFFF4D6),
            onPrimaryContainer = GoldDark,
            secondary = secondary,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFF0E6FA),
            onSecondaryContainer = RoyalPurpleDeep,
            tertiary = tertiary,
            onTertiary = Color.White,
            background = CreamBackground,
            onBackground = TextPrimaryLight,
            surface = SurfaceLight,
            onSurface = TextPrimaryLight,
            surfaceVariant = SurfaceLightElevated,
            onSurfaceVariant = TextSecondaryLight,
            outline = SurfaceBorderLight,
            outlineVariant = Color(0x33D4AF37)
        )
    }
}

private val WishJinnyDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = MidnightBlack,
    primaryContainer = RoyalPurpleDeep,
    onPrimaryContainer = GoldLight,
    secondary = RoyalPurpleLight,
    onSecondary = Color.White,
    secondaryContainer = SurfaceDarkElevated,
    onSecondaryContainer = TextPrimaryDark,
    tertiary = GoldAccent,
    onTertiary = MidnightBlack,
    background = MidnightBlack,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceDarkElevated,
    onSurfaceVariant = TextSecondaryDark,
    outline = SurfaceBorderDark,
    outlineVariant = Color(0x44D4AF37)
)

private val WishJinnyLightColorScheme = lightColorScheme(
    primary = GoldDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFF3D6),
    onPrimaryContainer = GoldDark,
    secondary = RoyalPurplePrimary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3EBFA),
    onSecondaryContainer = RoyalPurpleDeep,
    tertiary = GoldPrimary,
    onTertiary = Color.White,
    background = CreamBackground,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceLightElevated,
    onSurfaceVariant = TextSecondaryLight,
    outline = SurfaceBorderLight,
    outlineVariant = Color(0x33D4AF37)
)

@Composable
fun WishJinnyTheme(
    customConfig: CustomThemeConfig? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val config = customConfig ?: CustomThemeConfig()
    val isDark = when (config.themeMode) {
        "dark" -> true
        "light" -> false
        "custom" -> darkTheme
        else -> darkTheme
    }

    val colorScheme = if (customConfig != null && config.themeMode == "custom") {
        createCustomColorScheme(config, isDark)
    } else if (isDark) {
        WishJinnyDarkColorScheme
    } else {
        WishJinnyLightColorScheme
    }

    CompositionLocalProvider(LocalThemeConfig provides config) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
