/*
 * Copyright (c) 2026 sameerasw.com
 * License: MIT License
 *
 * Feature Module: UI Module
 * File: Theme.kt
 * Description: UI layout element for Theme.kt.
 */

package com.sameerasw.overcast.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalHapticFeedback
import com.sameerasw.overcast.utils.HapticUtil
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val Signal = Color(0xFFD71921)

private val DarkColorScheme =
    darkColorScheme(
        primary = Color(0xFFFFFFFF),
        onPrimary = Color(0xFF000000),
        primaryContainer = Color(0xFFFFFFFF),
        onPrimaryContainer = Color(0xFF000000),
        secondary = Color(0xFFFFFFFF),
        onSecondary = Color(0xFF000000),
        secondaryContainer = Color(0xFF242424),
        onSecondaryContainer = Color(0xFFFFFFFF),
        tertiary = Color(0xFFFFFFFF),
        onTertiary = Color(0xFF000000),
        tertiaryContainer = Color(0xFF171717),
        onTertiaryContainer = Color(0xFFFFFFFF),
        background = Color(0xFF000000),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF000000),
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF171717),
        onSurfaceVariant = Color(0xFFA0A0A0),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF0E0E0E),
        surfaceContainer = Color(0xFF0E0E0E),
        surfaceContainerHigh = Color(0xFF171717),
        surfaceContainerHighest = Color(0xFF242424),
        surfaceBright = Color(0xFF242424),
        surfaceDim = Color(0xFF000000),
        outline = Color(0xFF555555),
        outlineVariant = Color(0xFF242424),
        inverseSurface = Color(0xFFFFFFFF),
        inverseOnSurface = Color(0xFF000000),
        inversePrimary = Color(0xFF000000),
        surfaceTint = Color(0xFFFFFFFF),
        error = Signal,
    )

private val LightColorScheme =
    lightColorScheme(
        primary = Color(0xFF0A0A0A),
        onPrimary = Color(0xFFF2F2F2),
        primaryContainer = Color(0xFF0A0A0A),
        onPrimaryContainer = Color(0xFFF2F2F2),
        secondary = Color(0xFF0A0A0A),
        onSecondary = Color(0xFFF2F2F2),
        secondaryContainer = Color(0xFFDCDCDC),
        onSecondaryContainer = Color(0xFF0A0A0A),
        tertiary = Color(0xFF0A0A0A),
        onTertiary = Color(0xFFF2F2F2),
        tertiaryContainer = Color(0xFFE8E8E8),
        onTertiaryContainer = Color(0xFF0A0A0A),
        background = Color(0xFFF2F2F2),
        onBackground = Color(0xFF0A0A0A),
        surface = Color(0xFFF2F2F2),
        onSurface = Color(0xFF0A0A0A),
        surfaceVariant = Color(0xFFE8E8E8),
        onSurfaceVariant = Color(0xFF555555),
        surfaceContainerLowest = Color(0xFFF2F2F2),
        surfaceContainerLow = Color(0xFFFFFFFF),
        surfaceContainer = Color(0xFFFFFFFF),
        surfaceContainerHigh = Color(0xFFE8E8E8),
        surfaceContainerHighest = Color(0xFFDCDCDC),
        surfaceBright = Color(0xFFDCDCDC),
        surfaceDim = Color(0xFFF2F2F2),
        outline = Color(0xFF999999),
        outlineVariant = Color(0xFFDCDCDC),
        inverseSurface = Color(0xFF0A0A0A),
        inverseOnSurface = Color(0xFFF2F2F2),
        inversePrimary = Color(0xFFF2F2F2),
        surfaceTint = Color(0xFF0A0A0A),
        error = Signal,
    )

@Composable
fun OvercastTheme(
    darkTheme: Boolean = isAppInDarkTheme(),
    pitchBlackTheme: Boolean = false,
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    // Monochrome by design: wallpaper colors are ignored.
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    SystemBarsAppearance(darkTheme)
    val gatedHaptics = HapticUtil.gate(LocalContext.current, LocalHapticFeedback.current)
    CompositionLocalProvider(LocalHapticFeedback provides gatedHaptics) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = Shapes,
            content = content,
        )
    }
}
