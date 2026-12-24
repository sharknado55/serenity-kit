package dev.sharknado55.serenitykit

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/** The colours that never change. The accent is in the [Look]. */
object Ink {
    /** The accent as long as nothing else gives one. */
    val blue = Color(0xFF0A9BFF)
    val soft = Color.White.copy(alpha = 0.78f)
    val line = Color.White.copy(alpha = 0.14f)
    val well = Color.Black.copy(alpha = 0.28f)
    val scrim = Color(0xFF0A0E14)
    val solid = Color(0xFF1C2430)
    val night = Color(0xFF0B1220)

    /** The accent for thin lines and small signs, which get lost on the dark glass in a deep colour. */
    fun bright(accent: Color) = androidx.compose.ui.graphics.lerp(accent, Color.White, ((0.45f - accent.luminance()) * 1.3f).coerceIn(0f, 0.5f))
    fun on(accent: Color) = if (accent.luminance() > 0.4f) night else Color.White
}
