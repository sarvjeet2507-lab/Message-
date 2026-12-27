package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.data.model.AppWallpaper
import com.example.data.model.DarkModeLevel
import com.example.data.model.ThemeMode

@Immutable
data class LumiGlassPalette(
    val isDark: Boolean,
    val darkLevel: DarkModeLevel = DarkModeLevel.MEDIUM,
    val hasCustomWallpaper: Boolean = false,
    val glassFill: Color,
    val glassFillStrong: Color,
    val glassFillSubtle: Color,
    val borderTop: Color,
    val borderBottom: Color,
    val specularSheen: Color,
    val dockActivePill: Color,
    val incomingBubble: Color,
    val outgoingBubble: Color,
    val mutedInk: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val scrim: Color
) {
    val isHighDark: Boolean
        get() = isDark && darkLevel == DarkModeLevel.HIGH && !hasCustomWallpaper
}

private val LightGlassPalette = LumiGlassPalette(
    isDark = false,
    hasCustomWallpaper = false,
    glassFill = LumiLightGlassFill,
    glassFillStrong = LumiLightGlassFillStrong,
    glassFillSubtle = LumiLightGlassFillSubtle,
    borderTop = LumiLightGlassBorderTop,
    borderBottom = LumiLightGlassBorderBottom,
    specularSheen = Color(0x8AFFFFFF),
    dockActivePill = Color(0x281D6CE5),
    incomingBubble = LumiLightIncomingBubble,
    outgoingBubble = LumiLightOutgoingBubble,
    mutedInk = LumiLightInkMuted,
    success = LumiEmeraldLight,
    warning = LumiAmberLight,
    danger = LumiRoseLight,
    scrim = Color(0x240F172A)
)

private val LightWallpaperGlassPalette = LightGlassPalette.copy(
    hasCustomWallpaper = true,
    glassFill = Color(0x9CFFFFFF),
    glassFillStrong = Color(0xBEFFFFFF),
    glassFillSubtle = Color(0x7CFFFFFF),
    incomingBubble = Color(0xB8FFFFFF),
    outgoingBubble = Color(0xC21D6CE5)
)

// Level 1: Low (soft slate frosted dark)
private val DarkLowGlassPalette = LumiGlassPalette(
    isDark = true,
    darkLevel = DarkModeLevel.LOW,
    hasCustomWallpaper = false,
    glassFill = LumiDarkLowGlassFill,
    glassFillStrong = LumiDarkLowGlassFillStrong,
    glassFillSubtle = LumiDarkLowGlassFillSubtle,
    borderTop = LumiDarkLowBorderTop,
    borderBottom = LumiDarkLowBorderBottom,
    specularSheen = Color(0x1CFFFFFF),
    dockActivePill = Color(0xFF343C4E),
    incomingBubble = LumiDarkLowIncomingBubble,
    outgoingBubble = LumiDarkLowOutgoingBubble,
    mutedInk = LumiDarkLowInkMuted,
    success = LumiEmeraldDark,
    warning = LumiAmberDark,
    danger = LumiRoseDark,
    scrim = Color(0x99000000)
)

// Level 2: Medium (balanced deep graphite)
private val DarkMediumGlassPalette = LumiGlassPalette(
    isDark = true,
    darkLevel = DarkModeLevel.MEDIUM,
    hasCustomWallpaper = false,
    glassFill = LumiDarkGlassFill,
    glassFillStrong = LumiDarkGlassFillStrong,
    glassFillSubtle = LumiDarkGlassFillSubtle,
    borderTop = LumiDarkGlassBorderTop,
    borderBottom = LumiDarkGlassBorderBottom,
    specularSheen = Color(0x12FFFFFF),
    dockActivePill = Color(0xFF282D38),
    incomingBubble = LumiDarkIncomingBubble,
    outgoingBubble = LumiDarkOutgoingBubble,
    mutedInk = LumiDarkInkMuted,
    success = LumiEmeraldDark,
    warning = LumiAmberDark,
    danger = LumiRoseDark,
    scrim = Color(0xB8000000)
)

// Level 3: High (very dark obsidian)
private val DarkHighGlassPalette = LumiGlassPalette(
    isDark = true,
    darkLevel = DarkModeLevel.HIGH,
    hasCustomWallpaper = false,
    glassFill = LumiDarkHighGlassFill,
    glassFillStrong = LumiDarkHighGlassFillStrong,
    glassFillSubtle = LumiDarkHighGlassFillSubtle,
    borderTop = LumiDarkHighBorderTop,
    borderBottom = LumiDarkHighBorderBottom,
    specularSheen = Color.Transparent,
    dockActivePill = Color(0xFF1A1A20),
    incomingBubble = LumiDarkHighIncomingBubble,
    outgoingBubble = LumiDarkHighOutgoingBubble,
    mutedInk = LumiDarkHighInkMuted,
    success = LumiEmeraldDark,
    warning = LumiAmberDark,
    danger = LumiRoseDark,
    scrim = Color(0xD9000000)
)

private fun darkWallpaperGlassPalette(level: DarkModeLevel): LumiGlassPalette {
    return when (level) {
        DarkModeLevel.LOW -> DarkLowGlassPalette.copy(
            hasCustomWallpaper = true,
            glassFill = Color(0x781B1F29),
            glassFillStrong = Color(0x9C212633),
            glassFillSubtle = Color(0x5E171B24),
            borderTop = Color(0x66FFFFFF),
            borderBottom = Color(0x2EFFFFFF),
            specularSheen = Color(0x1EFFFFFF),
            dockActivePill = Color(0x47FFFFFF),
            incomingBubble = Color(0x881A1E28),
            outgoingBubble = Color(0xB02B3548),
            mutedInk = Color(0xFFE0E4EC)
        )
        DarkModeLevel.MEDIUM -> DarkMediumGlassPalette.copy(
            hasCustomWallpaper = true,
            glassFill = LumiDarkWallpaperGlassFill,
            glassFillStrong = LumiDarkWallpaperGlassFillStrong,
            glassFillSubtle = LumiDarkWallpaperGlassFillSubtle,
            borderTop = LumiDarkWallpaperGlassBorderTop,
            borderBottom = LumiDarkWallpaperGlassBorderBottom,
            specularSheen = Color(0x14FFFFFF),
            dockActivePill = Color(0x40FFFFFF),
            incomingBubble = LumiDarkWallpaperIncomingBubble,
            outgoingBubble = LumiDarkWallpaperOutgoingBubble,
            mutedInk = Color(0xFFD4D4D8)
        )
        DarkModeLevel.HIGH -> DarkHighGlassPalette.copy(
            hasCustomWallpaper = true,
            glassFill = Color(0xB8050507),
            glassFillStrong = Color(0xD608080B),
            glassFillSubtle = Color(0x9E040406),
            borderTop = Color(0x36FFFFFF),
            borderBottom = Color(0x18FFFFFF),
            specularSheen = Color(0x0AFFFFFF),
            dockActivePill = Color(0x2BFFFFFF),
            incomingBubble = Color(0xBA050507),
            outgoingBubble = Color(0xD4141419),
            mutedInk = Color(0xFFC4C4CC)
        )
    }
}

val LocalLumiGlass = staticCompositionLocalOf { LightGlassPalette }
val LocalLumiWallpaper = staticCompositionLocalOf { AppWallpaper.DEFAULT }

private val LightColorScheme = lightColorScheme(
    primary = LumiAzureLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = LumiDeepBlue,
    secondary = Color(0xFF0EA5E9),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = LumiEmeraldLight,
    onTertiary = Color.White,
    background = LumiLightBg,
    onBackground = LumiLightInk,
    surface = LumiLightSurface,
    onSurface = LumiLightInk,
    surfaceVariant = Color(0xFFE8F0FA),
    onSurfaceVariant = LumiLightInkMuted,
    outline = Color(0xFFCBD8EA),
    outlineVariant = Color(0xFFE2EBF6),
    error = LumiRoseLight,
    onError = Color.White
)

private val DarkLowColorScheme = darkColorScheme(
    primary = LumiAzureDark,
    onPrimary = Color(0xFF14171D),
    primaryContainer = Color(0xFF2E3544),
    onPrimaryContainer = Color(0xFFF5F5F7),
    secondary = Color(0xFFD4D8E2),
    onSecondary = Color(0xFF14171D),
    secondaryContainer = Color(0xFF262C38),
    onSecondaryContainer = Color(0xFFE8ECF2),
    tertiary = LumiEmeraldDark,
    onTertiary = Color(0xFF022C22),
    background = LumiDarkLowBg,
    onBackground = LumiDarkInk,
    surface = LumiDarkLowSurface,
    onSurface = LumiDarkInk,
    surfaceVariant = Color(0xFF242936),
    onSurfaceVariant = LumiDarkLowInkMuted,
    outline = Color(0xFF3E4658),
    outlineVariant = Color(0xFF2A303E),
    error = LumiRoseDark,
    onError = Color(0xFF1C0505)
)

private val DarkMediumColorScheme = darkColorScheme(
    primary = LumiAzureDark,
    onPrimary = Color(0xFF0C0E12),
    primaryContainer = Color(0xFF232833),
    onPrimaryContainer = Color(0xFFF5F5F7),
    secondary = Color(0xFFD4D4D8),
    onSecondary = Color(0xFF0C0E12),
    secondaryContainer = Color(0xFF1C2029),
    onSecondaryContainer = Color(0xFFE4E4E7),
    tertiary = LumiEmeraldDark,
    onTertiary = Color(0xFF022C22),
    background = LumiDarkBg,
    onBackground = LumiDarkInk,
    surface = LumiDarkSurface,
    onSurface = LumiDarkInk,
    surfaceVariant = Color(0xFF1B1F27),
    onSurfaceVariant = LumiDarkInkMuted,
    outline = Color(0xFF323743),
    outlineVariant = Color(0xFF21252E),
    error = LumiRoseDark,
    onError = Color(0xFF1C0505)
)

private val DarkHighColorScheme = darkColorScheme(
    primary = LumiAzureDark,
    onPrimary = Color(0xFF040406),
    primaryContainer = Color(0xFF15151A),
    onPrimaryContainer = Color(0xFFF5F5F5),
    secondary = Color(0xFFD4D4D8),
    onSecondary = Color(0xFF040406),
    secondaryContainer = Color(0xFF111116),
    onSecondaryContainer = Color(0xFFE4E4E7),
    tertiary = LumiEmeraldDark,
    onTertiary = Color(0xFF022C22),
    background = LumiDarkHighBg,
    onBackground = LumiDarkInk,
    surface = LumiDarkHighSurface,
    onSurface = LumiDarkInk,
    surfaceVariant = Color(0xFF0F0F13),
    onSurfaceVariant = LumiDarkHighInkMuted,
    outline = Color(0xFF222228),
    outlineVariant = Color(0xFF141418),
    error = LumiRoseDark,
    onError = Color(0xFF1C0505)
)

@Composable
fun LumiTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    darkModeLevel: DarkModeLevel = DarkModeLevel.MEDIUM,
    wallpaper: AppWallpaper = AppWallpaper.DEFAULT,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val hasCustomWallpaper = wallpaper != AppWallpaper.DEFAULT
    val themeAccent = Color(wallpaper.accentHex)
    val themeSecondary = Color(wallpaper.secondaryAccentHex)
    val baseColors = if (!isDark) {
        LightColorScheme
    } else {
        when (darkModeLevel) {
            DarkModeLevel.LOW -> DarkLowColorScheme
            DarkModeLevel.MEDIUM -> DarkMediumColorScheme
            DarkModeLevel.HIGH -> DarkHighColorScheme
        }
    }
    val colors = if (hasCustomWallpaper) {
        baseColors.copy(
            primary = themeAccent,
            secondary = themeSecondary,
            primaryContainer = themeAccent.copy(alpha = if (isDark) 0.24f else 0.18f),
            secondaryContainer = themeSecondary.copy(alpha = if (isDark) 0.20f else 0.16f)
        )
    } else {
        baseColors
    }
    val baseGlass = when {
        isDark && hasCustomWallpaper -> darkWallpaperGlassPalette(darkModeLevel)
        isDark -> when (darkModeLevel) {
            DarkModeLevel.LOW -> DarkLowGlassPalette
            DarkModeLevel.MEDIUM -> DarkMediumGlassPalette
            DarkModeLevel.HIGH -> DarkHighGlassPalette
        }
        hasCustomWallpaper -> LightWallpaperGlassPalette
        else -> LightGlassPalette
    }
    val glass = if (hasCustomWallpaper) {
        baseGlass.copy(
            dockActivePill = themeAccent.copy(alpha = if (isDark) 0.34f else 0.24f),
            outgoingBubble = themeAccent.copy(alpha = if (isDark) 0.42f else 0.78f),
            borderTop = if (isDark) themeAccent.copy(alpha = 0.34f) else baseGlass.borderTop
        )
    } else {
        baseGlass
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            // Keep time, network, battery & notification icons crisp white in Dark mode and dark in Light mode
            controller.isAppearanceLightStatusBars = !isDark
            controller.isAppearanceLightNavigationBars = !isDark
        }
    }

    CompositionLocalProvider(
        LocalLumiGlass provides glass,
        LocalLumiWallpaper provides wallpaper
    ) {
        MaterialTheme(
            colorScheme = colors,
            typography = LumiTypography,
            shapes = LumiShapes,
            content = content
        )
    }
}
