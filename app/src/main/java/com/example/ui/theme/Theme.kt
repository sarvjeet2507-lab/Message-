package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.model.AppWallpaper
import com.example.data.model.ThemeMode

@Immutable
data class LumiGlassPalette(
    val isDark: Boolean,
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
)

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

// Pure Ultra-Dark AMOLED Glass: zero white dots, zero aurora colors
private val UltraDarkGlassPalette = LumiGlassPalette(
    isDark = true,
    hasCustomWallpaper = false,
    glassFill = LumiDarkGlassFill,
    glassFillStrong = LumiDarkGlassFillStrong,
    glassFillSubtle = LumiDarkGlassFillSubtle,
    borderTop = LumiDarkGlassBorderTop,
    borderBottom = LumiDarkGlassBorderBottom,
    specularSheen = Color.Transparent,
    dockActivePill = Color(0xFF1A1A1A),
    incomingBubble = LumiDarkIncomingBubble,
    outgoingBubble = LumiDarkOutgoingBubble,
    mutedInk = LumiDarkInkMuted,
    success = LumiEmeraldDark,
    warning = LumiAmberDark,
    danger = LumiRoseDark,
    scrim = Color(0xCC000000)
)

// Translucent obsidian blurred-glass palette used when user picks a custom wallpaper in Dark Mode
private val DarkWallpaperGlassPalette = UltraDarkGlassPalette.copy(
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

private val DarkColorScheme = darkColorScheme(
    primary = LumiAzureDark,
    onPrimary = Color(0xFF050505),
    primaryContainer = Color(0xFF1A1A1A),
    onPrimaryContainer = Color(0xFFF5F5F5),
    secondary = Color(0xFFD4D4D8),
    onSecondary = Color(0xFF050505),
    secondaryContainer = Color(0xFF141414),
    onSecondaryContainer = Color(0xFFE4E4E7),
    tertiary = LumiEmeraldDark,
    onTertiary = Color(0xFF022C22),
    background = LumiDarkBg,
    onBackground = LumiDarkInk,
    surface = LumiDarkSurface,
    onSurface = LumiDarkInk,
    surfaceVariant = Color(0xFF121212),
    onSurfaceVariant = LumiDarkInkMuted,
    outline = Color(0xFF262626),
    outlineVariant = Color(0xFF181818),
    error = LumiRoseDark,
    onError = Color(0xFF1C0505)
)

@Composable
fun LumiTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    wallpaper: AppWallpaper = AppWallpaper.DEFAULT,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val hasCustomWallpaper = wallpaper != AppWallpaper.DEFAULT
    val colors = if (isDark) DarkColorScheme else LightColorScheme
    val glass = when {
        isDark && hasCustomWallpaper -> DarkWallpaperGlassPalette
        isDark -> UltraDarkGlassPalette
        hasCustomWallpaper -> LightWallpaperGlassPalette
        else -> LightGlassPalette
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
