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
import com.example.data.model.ThemeMode

@Immutable
data class LumiGlassPalette(
    val isDark: Boolean,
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
    glassFill = LumiLightGlassFill,
    glassFillStrong = LumiLightGlassFillStrong,
    glassFillSubtle = LumiLightGlassFillSubtle,
    borderTop = LumiLightGlassBorderTop,
    borderBottom = LumiLightGlassBorderBottom,
    specularSheen = Color(0x66FFFFFF),
    dockActivePill = Color(0x221D6CE5),
    incomingBubble = LumiLightIncomingBubble,
    outgoingBubble = LumiLightOutgoingBubble,
    mutedInk = LumiLightInkMuted,
    success = LumiEmeraldLight,
    warning = LumiAmberLight,
    danger = LumiRoseLight,
    scrim = Color(0x240F172A)
)

private val DarkGlassPalette = LumiGlassPalette(
    isDark = true,
    glassFill = LumiDarkGlassFill,
    glassFillStrong = LumiDarkGlassFillStrong,
    glassFillSubtle = LumiDarkGlassFillSubtle,
    borderTop = LumiDarkGlassBorderTop,
    borderBottom = LumiDarkGlassBorderBottom,
    specularSheen = Color(0x18FFFFFF),
    dockActivePill = Color(0x3360A5FA),
    incomingBubble = LumiDarkIncomingBubble,
    outgoingBubble = LumiDarkOutgoingBubble,
    mutedInk = LumiDarkInkMuted,
    success = LumiEmeraldDark,
    warning = LumiAmberDark,
    danger = LumiRoseDark,
    scrim = Color(0x66020617)
)

val LocalLumiGlass = staticCompositionLocalOf { LightGlassPalette }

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
    onPrimary = Color(0xFF071A38),
    primaryContainer = Color(0xFF173664),
    onPrimaryContainer = Color(0xFFD6E6FF),
    secondary = LumiCyanHighlight,
    onSecondary = Color(0xFF042230),
    secondaryContainer = Color(0xFF10364B),
    onSecondaryContainer = Color(0xFFCFF2FF),
    tertiary = LumiEmeraldDark,
    onTertiary = Color(0xFF022C22),
    background = LumiDarkBg,
    onBackground = LumiDarkInk,
    surface = LumiDarkSurface,
    onSurface = LumiDarkInk,
    surfaceVariant = Color(0xFF1A273B),
    onSurfaceVariant = LumiDarkInkMuted,
    outline = Color(0xFF2B3C56),
    outlineVariant = Color(0xFF1E2D45),
    error = LumiRoseDark,
    onError = Color(0xFF3E0A0A)
)

@Composable
fun LumiTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colors = if (isDark) DarkColorScheme else LightColorScheme
    val glass = if (isDark) DarkGlassPalette else LightGlassPalette

    CompositionLocalProvider(LocalLumiGlass provides glass) {
        MaterialTheme(
            colorScheme = colors,
            typography = LumiTypography,
            shapes = LumiShapes,
            content = content
        )
    }
}
