package com.portableconsole.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ConsoleColors = darkColorScheme(
    primary = NeonCyan,
    secondary = NeonMagenta,
    background = Background,
    surface = Surface,
    surfaceVariant = SurfaceHigh,
    onPrimary = Background,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
)

@Composable
fun PortableConsoleTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ConsoleColors, content = content)
}
