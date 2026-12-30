package com.monolith.tv.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme
import com.monolith.tv.data.ThemePreset

val ThemePreset.background
    get() = when (this) {
        ThemePreset.OLED_BLACK -> OledBlack
        ThemePreset.GRAPHITE -> Graphite
        ThemePreset.NIGHT_BLUE -> NightBlue
    }

@Composable
fun MonolithTheme(preset: ThemePreset, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Paper,
            background = preset.background,
            surface = preset.background,
            onBackground = Paper,
            onSurface = Paper,
            onSurfaceVariant = Muted,
        ),
    ) {
        CompositionLocalProvider(LocalContentColor provides Paper, content = content)
    }
}
