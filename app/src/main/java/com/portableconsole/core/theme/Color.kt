package com.portableconsole.core.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.abs

val Background = Color(0xFF0A0A0F)
val Surface = Color(0xFF14141C)
val SurfaceHigh = Color(0xFF1E1E2A)
val NeonCyan = Color(0xFF00E5FF)
val NeonMagenta = Color(0xFFFF2E93)
val TextPrimary = Color(0xFFF2F2F7)
val TextSecondary = Color(0xFF9A9AB0)

/** Deterministic accent colour for a title; used until real cover art is loaded (stage 9). */
fun accentFor(seed: String?): Color {
    if (seed == null) return NeonCyan
    val hue = (abs(seed.hashCode()) % 360).toFloat()
    return Color.hsv(hue, 0.65f, 0.85f)
}
