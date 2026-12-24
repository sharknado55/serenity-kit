package dev.sharknado55.serenitykit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt

/** Slower than this, in dp per second, is a drag and not a flick. */
const val FLICK = 160f
/** How long a swipe coasts on after the finger lets go, in seconds. */
private const val COAST = 0.3f

object Motion {
    private fun <T> make(damping: Float, stiffness: Float): SpringSpec<T> {
        val speed = Kit.look.speed / 100f
        return spring(damping, stiffness * speed * speed)
    }

    fun <T> follow(): SpringSpec<T> = make(0.82f, 380f)
    fun <T> pop(): SpringSpec<T> = make(0.62f, 520f)
    fun <T> calm(): SpringSpec<T> = make(0.9f, 200f)
    /** Pages and tabs. It comes to rest exactly where it is going and never swings past. */
    fun <T> glide(): SpringSpec<T> = make(1f, 400f)
    /** Something large that the finger pulls in. */
    fun <T> swift(): SpringSpec<T> = make(1f, 640f)
    /** A bar coming down. It gives a hair at the end instead of stopping dead. */
    fun <T> land(): SpringSpec<T> = make(0.84f, 420f)
    /** Whole screens and cards. */
    fun <T> rise(): SpringSpec<T> = make(0.84f, 340f)
    /** A menu pulled out of what was held. Slow enough at first to see it let go. */
    fun <T> drip(): SpringSpec<T> = make(0.7f, 330f)
    /** The two ends of a drop, see [Flow]. */
    fun <T> front(): SpringSpec<T> = make(0.72f, 900f)
    fun <T> back(): SpringSpec<T> = make(0.78f, 260f)
    /** A whole page changing size. */
    fun <T> ease(): SpringSpec<T> = make(1f, 260f)

    /** Compose stops a spring 1 % short and jumps the rest. On something as wide as the screen that jump can be seen. */
    fun fine(spec: SpringSpec<Float>): SpringSpec<Float> = spring(spec.dampingRatio, spec.stiffness, 0.0004f)
}

/**
 * Where a swipe ends up, from its momentum. [goal] is where things were or were already going, [speed] is in dp per
 * second and [span] is how many dp one step is long. A flick goes one step on from the goal, or back to it when it
 * undoes the drag. Slower swipes go where they would coast to.
 */
fun settle(value: Float, start: Float, goal: Float, speed: Float, span: Float, last: Float, first: Float = 0f): Float {
    val moved = value - start
    return when {
        abs(speed) < FLICK -> (value + speed / span * COAST).roundToInt().toFloat()
        speed * moved < 0f -> goal
        speed > 0 -> goal + 1
        else -> goal - 1
    }.coerceIn(first, last)
}

/** Lets a drag go past the ends, but only with resistance. */
fun resist(value: Float, last: Float) = when {
    value < 0f -> value * 0.3f
    value > last -> last + (value - last) * 0.3f
    else -> value
}

/**
 * Keeps the last value on screen while it animates away. The content gets 0 to 1. It starts to move once it has been
 * built and [ready] says so, or the first part of the way would be over before the first picture of it.
 */
@Composable
fun <T : Any> Presence(value: T?, spec: SpringSpec<Float>, ready: () -> Boolean = { true }, content: @Composable (T, () -> Float) -> Unit) {
    var shown by remember { mutableStateOf(value) }
    if (value != null) shown = value
    val amount = remember { Animatable(0f) }
    LaunchedEffect(value != null) {
        if (value != null && amount.value == 0f) {
            var frames = 0
            do withFrameNanos {} while (++frames < 2 || !ready() && frames < 8)
        }
        amount.animateTo(if (value != null) 1f else 0f, Motion.fine(spec))
        if (value == null) shown = null
    }
    shown?.let { content(it) { amount.value } }
}

/** A whole screen coming up from below, and sinking back. */
fun Modifier.rises(amount: () -> Float) = graphicsLayer {
    val v = amount()
    translationY = (1f - v) * size.height * 0.24f
    scaleX = 0.9f + 0.1f * v
    scaleY = scaleX
    alpha = (v * 2f).coerceIn(0f, 1f)
}

/** A card that wells up from the bottom edge: narrow at first, then as wide as the screen. */
fun GraphicsLayerScope.wells(v: Float) {
    transformOrigin = TransformOrigin(0.5f, 1f)
    translationY = (1f - v) * (size.height * 0.6f + 60.dp.toPx())
    scaleX = 0.62f + 0.38f * v
    scaleY = 0.8f + 0.2f * v
    alpha = (v * 2.5f).coerceIn(0f, 1f)
}
