package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

data class AuraStatusColors(
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
)

val LocalAuraStatusColors = staticCompositionLocalOf {
    AuraStatusColors(
        success = StatusSuccessLight,
        successContainer = StatusSuccessContainerLight,
        warning = StatusWarningLight,
        warningContainer = StatusWarningContainerLight,
    )
}

enum class AccentPreset(
    val key: String,
    val displayName: String,
    val lightPrimary: Color,
    val darkPrimary: Color,
) {
    PURPLE("purple", "Purple", AuraViolet, AuraVioletLight),
    BLUE("blue", "Blue", AuraBlue, AuraBlueLight),
    GREEN("green", "Green", AuraEmerald, AuraEmeraldLight),
    INDIGO("indigo", "Indigo", AuraIndigo, AuraIndigoLight),
    ROSE("rose", "Rose", AuraRose, AuraRoseLight),
    CUSTOM("custom", "Custom", AuraViolet, AuraVioletLight),
}

enum class ThemePreference(val key: String, val displayName: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark"),
}

private val AuraShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private fun buildLightScheme(primary: Color): ColorScheme {
    val container = lerp(Color.White, primary, 0.14f)
    val onContainer = lerp(Color.Black, primary, 0.65f)
    val onPrimary = if (primary.luminance() > 0.5f) LightOnBackground else Color.White
    return lightColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = container,
        onPrimaryContainer = onContainer,
        secondary = lerp(primary, LightOnSurfaceVariant, 0.35f),
        onSecondary = Color.White,
        secondaryContainer = LightSurfaceVariant,
        onSecondaryContainer = LightOnBackground,
        background = LightBackground,
        onBackground = LightOnBackground,
        surface = LightSurface,
        onSurface = LightOnBackground,
        surfaceVariant = LightSurfaceVariant,
        onSurfaceVariant = LightOnSurfaceVariant,
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = LightSurfaceContainerLow,
        surfaceContainer = LightSurface,
        surfaceContainerHigh = LightSurfaceVariant,
        outline = LightOutline,
        outlineVariant = LightOutlineStrong,
    )
}

private fun buildDarkScheme(primary: Color): ColorScheme {
    val container = lerp(DarkSurface, primary, 0.24f)
    val onContainer = lerp(Color.White, primary, 0.35f)
    val onPrimary = if (primary.luminance() > 0.45f) Color(0xFF140B29) else Color.White
    return darkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = container,
        onPrimaryContainer = onContainer,
        secondary = lerp(primary, DarkOnSurfaceVariant, 0.35f),
        onSecondary = Color(0xFF171226),
        secondaryContainer = DarkSurfaceVariant,
        onSecondaryContainer = DarkOnBackground,
        background = DarkBackground,
        onBackground = DarkOnBackground,
        surface = DarkSurface,
        onSurface = DarkOnBackground,
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = DarkOnSurfaceVariant,
        surfaceContainerLowest = DarkBackground,
        surfaceContainerLow = DarkSurfaceContainerLow,
        surfaceContainer = DarkSurface,
        surfaceContainerHigh = DarkSurfaceVariant,
        outline = DarkOutline,
        outlineVariant = DarkOutlineStrong,
    )
}

fun resolveAccentColor(
    preset: AccentPreset,
    customHex: Long,
    isDark: Boolean,
): Color {
    return if (preset == AccentPreset.CUSTOM) {
        val base = Color(customHex or 0xFF000000L)
        if (isDark) lerp(base, Color.White, 0.25f) else base
    } else {
        if (isDark) preset.darkPrimary else preset.lightPrimary
    }
}

@Composable
fun AuraTypeTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    accentPreset: AccentPreset = AccentPreset.PURPLE,
    customAccentHex: Long = 0xFF7C3AEDL,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    val primary = resolveAccentColor(accentPreset, customAccentHex, darkTheme)
    val colorScheme = if (darkTheme) buildDarkScheme(primary) else buildLightScheme(primary)
    val statusColors = if (darkTheme) {
        AuraStatusColors(
            success = StatusSuccessDark,
            successContainer = StatusSuccessContainerDark,
            warning = StatusWarningDark,
            warningContainer = StatusWarningContainerDark,
        )
    } else {
        AuraStatusColors(
            success = StatusSuccessLight,
            successContainer = StatusSuccessContainerLight,
            warning = StatusWarningLight,
            warningContainer = StatusWarningContainerLight,
        )
    }

    CompositionLocalProvider(LocalAuraStatusColors provides statusColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AuraTypography,
            shapes = AuraShapes,
            content = content,
        )
    }
}
