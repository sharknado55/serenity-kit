package dev.sharknado55.serenitykit

import android.graphics.Paint
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

// Menus

private enum class Side { Above, Below, Beside }

/**
 * A glass card that is pulled out of whatever is at [bounds] like a drop, and hangs on to it until it is too far away.
 * With [aside] it never lies over what it came from: a card too tall for the room above and below goes to the side,
 * and what is there moves over by [aside] when the card needs its place.
 */
@Composable
fun Popup(bounds: Rect, width: Dp, amount: () -> Float, aside: MutableFloatState? = null, content: @Composable ColumnScope.() -> Unit) {
    var card by remember { mutableStateOf(Rect.Zero) }
    var side by remember { mutableStateOf<Side?>(null) }
    val paint = remember { Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG) }
    /** The glass on its way from what was held to the card. */
    fun body(v: Float): Rect {
        val grown = v.coerceAtLeast(0f)
        val wide = bounds.width * 0.7f + (card.width - bounds.width * 0.7f) * grown
        val tall = bounds.height * 0.7f + (card.height - bounds.height * 0.7f) * grown
        val middle = bounds.center + (card.center - bounds.center) * grown
        return Rect(middle.x - wide / 2, middle.y - tall / 2, middle.x + wide / 2, middle.y + tall / 2)
    }
    Box(Modifier.fillMaxSize().graphicsLayer {
        alpha = (amount() * 5f).coerceIn(0f, 1f)
        compositingStrategy = CompositingStrategy.ModulateAlpha
    }.drawBehind {
        if (card.isEmpty || bounds.isEmpty) return@drawBehind
        val body = body(amount())
        val held = bounds.center + Offset((aside?.floatValue ?: 0f) * amount(), 0f)
        val corner = minOf(32.dp.toPx(), body.minDimension / 2)
        // The neck sits on the part of the card that is closest to what was held.
        val r = minOf(bounds.width / 2, body.minDimension / 2)
        val near = Offset(
            maxOf(minOf(held.x, body.right - r), body.left + r),
            maxOf(minOf(held.y, body.bottom - r), body.top + r),
        )
        pour(round(body, corner).with(neck(held, bounds.width * 0.48f, near, r, 13.dp.toPx())), paint, listOf(Blob(body, corner), Blob(Rect(held, bounds.width * 0.48f), bounds.width)))
    })
    Column(
        Modifier
            .layout { measurable, limits ->
                val gap = 18.dp.roundToPx()
                val edge = 14.dp.roundToPx()
                // What is held may be a tenth bigger than its place.
                val grown = (bounds.width * 0.05f).roundToInt()
                val most = if (aside == null) limits.maxWidth else limits.maxWidth - 3 * edge - bounds.width.roundToInt() - 2 * grown
                val it = measurable.measure(limits.copy(minWidth = 0, minHeight = 0, maxWidth = most))
                val right = bounds.center.x > limits.maxWidth / 2f
                // Once it is open it stays on its side, even when what is in it changes.
                val on = side ?: when {
                    bounds.top - it.height - gap > 40.dp.toPx() -> Side.Above
                    aside == null || bounds.bottom + gap + it.height <= limits.maxHeight - 2 * edge -> Side.Below
                    else -> Side.Beside
                }.also { side = it }
                val x = if (on != Side.Beside) (if (right) bounds.right - it.width else bounds.left).roundToInt().coerceIn(edge, limits.maxWidth - it.width - edge) else {
                    val at = if (right) bounds.left.roundToInt() - grown - edge - it.width else bounds.right.roundToInt() + grown + edge
                    at.coerceIn(edge, limits.maxWidth - it.width - edge).also { x -> aside?.floatValue = (x - at).toFloat() }
                }
                val y = when (on) {
                    Side.Above -> (bounds.top.roundToInt() - it.height - gap).coerceAtLeast(3 * edge)
                    Side.Below -> (bounds.bottom.roundToInt() + gap).coerceAtMost(limits.maxHeight - it.height - 2 * edge)
                    Side.Beside -> (bounds.center.y - it.height / 2f).roundToInt().coerceAtMost(limits.maxHeight - it.height - 2 * edge).coerceAtLeast(3 * edge)
                }
                card = Rect(Offset(x.toFloat(), y.toFloat()), Size(it.width.toFloat(), it.height.toFloat()))
                layout(limits.maxWidth, limits.maxHeight) {
                    it.placeWithLayer(x, y) {
                        // What is written on it moves with the glass and shows once there is room.
                        val v = amount()
                        val body = body(v)
                        translationX = body.center.x - card.center.x
                        translationY = body.center.y - card.center.y
                        scaleX = minOf(body.width / card.width, body.height / card.height)
                        scaleY = scaleX
                        alpha = ((v - 0.3f) * 1.8f).coerceIn(0f, 1f)
                    }
                }
            }
            .width(width).blocks().animateContentSize(Motion.follow()).padding(8.dp),
        content = content,
    )
}

@Composable
fun MenuRow(sign: Sign, text: String, switch: Boolean? = null, chosen: Boolean = false, onTap: () -> Unit) = Row(
    Modifier.fillMaxWidth()
        .tap(role = if (switch != null) Role.Switch else Role.Button, onTap = onTap)
        .then(if (switch != null) Modifier.semantics { toggleableState = ToggleableState(switch) } else Modifier)
        .heightIn(min = 48.dp).padding(horizontal = 16.dp),
    Arrangement.spacedBy(16.dp), Alignment.CenterVertically,
) {
    SignIcon(sign, 22.dp)
    Words(text, Type.body, Modifier.weight(1f), lines = 1)
    if (switch != null) Switch(switch)
    if (chosen) SignIcon(Sign.Check, 20.dp)
}

// Out of focus

/** How much smaller the picture of an [Under] is than the screen. */
private const val BEHIND = 6

/** Everything under something that opened. It stays in place, but out of focus. */
class Under {
    /** A small blurred picture of it. Null until it is ready. */
    var picture by mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null)
    /** While true, it is also drawn into [layer], at a [BEHIND]th of its size. */
    var looking by mutableStateOf(false)
    var layer: androidx.compose.ui.graphics.layer.GraphicsLayer? = null
    /** How far the sharp page has given way to [picture], where nothing covers it. */
    var faded by mutableStateOf<() -> Float>({ 0f })

    /** Takes a new [picture]. */
    suspend fun look() {
        layer = null
        looking = true
        val seen = try {
            // One frame takes what is held out of the picture and one draws it.
            repeat(2) { androidx.compose.runtime.withFrameNanos {} }
            runCatching { layer?.toImageBitmap()?.asAndroidBitmap()?.copy(android.graphics.Bitmap.Config.ARGB_8888, false) }.getOrNull()
        } finally {
            looking = false
        }
        if (seen != null) picture = blurred(seen, 2).asImageBitmap()
    }
}

/** Holds what lies under a menu, so that it can blur while that is open. */
@Composable
fun OutOfFocus(under: Under, content: @Composable () -> Unit) {
    val layer = rememberGraphicsLayer()
    Box(Modifier.fillMaxSize().graphicsLayer { alpha = 1f - under.faded() }.drawWithContent {
        if (under.looking) {
            layer.record(size = IntSize(size.width.toInt() / BEHIND, size.height.toInt() / BEHIND)) {
                scale(1f / BEHIND, Offset.Zero) { this@drawWithContent.drawContent() }
            }
            under.layer = layer
        }
        drawContent()
    }) { content() }
}

/**
 * Everything under a menu stays where it is, only out of focus. [opened] is what is open now, and [live] is false once it closes.
 * [bare] is for a page that nothing covers: then the page itself fades and the glass behind it is left out.
 */
@Composable
fun Unfocus(under: Under, opened: Any, live: Boolean, amount: () -> Float, bare: Boolean = false, close: () -> Unit) {
    // Nothing fades until its picture is there, so nothing flickers.
    LaunchedEffect(opened) { under.look() }
    val ready = animateFloatAsState(if (under.picture != null) 1f else 0f, Motion.calm(), label = "behind")
    val now by rememberUpdatedState(amount)
    val shade = { minOf(now(), ready.value).coerceIn(0f, 1f) }
    DisposableEffect(Unit) {
        if (bare) under.faded = shade
        onDispose { under.picture = null; under.faded = { 0f } }
    }
    Backdrop(0.3f, if (live) Modifier.blocks(close) else Modifier, shade, !bare) { under.picture }
}

// Cards and messages

/** A card at the bottom of the screen, over everything else. */
@Composable
fun Card(open: Boolean, amount: () -> Float, onClose: () -> Unit, content: @Composable () -> Unit) {
    Backdrop(0.45f, if (open) Modifier.blocks(onClose) else Modifier, amount)
    CompositionLocalProvider(LocalMoves provides { amount() }) {
        Box(Modifier.fillMaxSize().navigationBarsPadding().imePadding().padding(16.dp), Alignment.BottomCenter) {
            Column(
                Modifier.graphicsLayer {
                    val v = amount()
                    wells(v)
                }.fillMaxWidth().blocks().glass(36.dp).padding(24.dp),
            ) { content() }
        }
    }
}

class Ask(val title: String, val text: String, val yes: String, val onNo: () -> Unit = {}, val more: (@Composable () -> Unit)? = null, val onYes: () -> Unit)

@Composable
fun AskCard(ask: Ask?, onClose: () -> Unit) = Presence(ask, Motion.rise()) { now, amount ->
    val no = { onClose(); now.onNo() }
    Card(ask != null, amount, no) {
        Words(now.title, Type.head)
        Words(now.text, Type.body, Modifier.padding(top = 16.dp, bottom = 24.dp), Ink.soft)
        now.more?.let { more -> more(); Spacer(Modifier.height(16.dp)) }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Pill(now.yes, Modifier.weight(1f), strong = true) { onClose(); now.onYes() }
            Pill("Not now", Modifier.weight(1f)) { no() }
        }
    }
}

class Toast(val text: String, val undo: (() -> Unit)?)

/** A short message with a way back, gone after a few seconds. [onGone] gets the message whose time is over. */
@Composable
fun ToastPill(toast: Toast?, onGone: (Toast) -> Unit) = Presence(toast, Motion.pop()) { now, amount ->
    LaunchedEffect(now) { delay(if (now.undo != null) 5_000 else 2_500); onGone(now) }
    Box(Modifier.fillMaxWidth().statusBarsPadding().padding(16.dp, 8.dp), Alignment.TopCenter) {
        Row(
            Modifier.graphicsLayer { val v = amount(); translationY = (v - 1f) * 120.dp.toPx(); alpha = v.coerceIn(0f, 1f) }
                .glass(28.dp, tint = Ink.solid).heightIn(min = 52.dp).padding(horizontal = 22.dp),
            Arrangement.spacedBy(18.dp), Alignment.CenterVertically,
        ) {
            Words(now.text, Type.body, Modifier.weight(1f, fill = false), lines = 2)
            if (now.undo != null) Box(Modifier.heightIn(min = 48.dp).tap { now.undo.invoke(); onGone(now) }, Alignment.Center) {
                Words("Undo", Type.body.copy(fontWeight = FontWeight(700)), color = Kit.look.accent)
            }
        }
    }
}
