package dev.sharknado55.serenitykit

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

/**
 * Reads whatever is moving the glass on this screen. Glass shows what is behind it, so it has to be
 * drawn again when it moves; calling this while drawing makes that happen.
 */
val LocalMoves = staticCompositionLocalOf<() -> Unit> { {} }

private fun frostPaint() = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

@Composable
fun Modifier.glass(radius: Dp, shared: Boolean = false, tint: Color = Color.Transparent): Modifier {
    val moves = LocalMoves.current
    val place = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val paint = remember { frostPaint() }
    val open = LocalClear.current
    return onPlaced { place[0] = it }.drawWithCache {
        val look = Kit.look
        val corner = radius.toPx().coerceAtMost(size.minDimension / 2)
        val round = CornerRadius(corner)
        val on = look.glass
        val liquid = Kit.liquid
        // Liquid glass is clearer in the middle, and its rim catches light from two sides.
        val white = if (liquid) look.milk / 100f else look.strength / 100f
        val fill = Brush.verticalGradient(
            listOf(Color.White.copy(alpha = if (liquid) white * 1.5f else white + 0.05f), Color.White.copy(alpha = if (liquid) white * 0.5f else (white - 0.04f).coerceAtLeast(0f))),
        )
        val edge = if (liquid) Brush.linearGradient(
            0f to Color.White.copy(alpha = 0.7f), 0.35f to Color.White.copy(alpha = 0.12f), 0.65f to Color.White.copy(alpha = 0.1f), 1f to Color.White.copy(alpha = 0.5f),
        ) else Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.34f), Color.White.copy(alpha = 0.09f)))
        val line = 1.dp.toPx()
        fun DrawScope.rim() = drawRoundRect(
            edge, Offset(line / 2, line / 2), Size(size.width - line, size.height - line),
            CornerRadius(corner - line / 2), style = Stroke(line),
        )
        // The lens lights the edge of liquid glass itself.
        fun DrawScope.shine() {
            drawRoundRect(fill, cornerRadius = round)
            if (!liquid) rim()
        }
        val tinted = tint.alpha > 0f
        // Dozens of tiles look the same, so they share one picture of the shine.
        val picture = if (shared && on) shine(listOf(size, corner, white, liquid)) {
            ImageBitmap(size.width.toInt(), size.height.toInt()).also {
                CanvasDrawScope().draw(this, layoutDirection, androidx.compose.ui.graphics.Canvas(it), size) { shine() }
            }
        } else null
        onDrawBehind {
            if (!on || tinted && !liquid) {
                drawRoundRect(if (tinted) tint else Ink.solid, cornerRadius = round)
                return@onDrawBehind
            }
            moves()
            val frost = Kit.look.frost
            val at = place[0]?.takeIf { it.isAttached }?.positionInRoot()
            var lens = false
            if (frost != null && at != null) drawIntoCanvas {
                // The shader is fixed to the screen, so move the canvas there and draw in screen space.
                val canvas = it.nativeCanvas
                // A picture of a page can be drawn without the graphics chip, which only knows the frosted kind.
                paint.shader = if (liquid && android.os.Build.VERSION.SDK_INT >= 33 && canvas.isHardwareAccelerated) {
                    lens = true
                    Lens.over((if (open) Kit.look.clear else null) ?: frost, at.x, at.y, size.width, size.height, corner, 1.dp.toPx(), tint.copy(alpha = tint.alpha * STAIN))
                } else frost
                canvas.save()
                canvas.translate(-at.x, -at.y)
                canvas.drawRoundRect(at.x, at.y, at.x + size.width, at.y + size.height, corner, corner, paint)
                canvas.restore()
            }
            if (tinted) { if (!lens) drawRoundRect(tint, cornerRadius = round) }
            else if (picture != null) drawImage(picture) else shine()
            if (liquid && !lens) rim()
        }
    }
}

/** How much of its colour coloured liquid glass keeps. The rest is what lies behind it. */
const val STAIN = 0.76f

/** Where something is on the screen, for glass that is only a part of what a modifier draws. */
class Anchor {
    var at: LayoutCoordinates? = null
    val paint = frostPaint()
}

/** Liquid glass over [area] of what is being drawn. False when it can't be, and then a plain shape has to do. */
fun DrawScope.lens(place: Anchor, area: Rect, tint: Color): Boolean {
    val frost = Kit.look.frost
    val at = place.at?.takeIf { it.isAttached }?.positionInRoot()
    val canvas = drawContext.canvas.nativeCanvas
    if (android.os.Build.VERSION.SDK_INT < 33 || !Kit.liquid || frost == null || at == null || !canvas.isHardwareAccelerated) return false
    val corner = area.minDimension / 2
    val on = area.translate(at)
    place.paint.shader = Lens.over(frost, on.left, on.top, on.width, on.height, corner, 1.dp.toPx(), tint)
    canvas.save()
    canvas.translate(-at.x, -at.y)
    canvas.drawRoundRect(on.left, on.top, on.right, on.bottom, corner, corner, place.paint)
    canvas.restore()
    return true
}

private val shines = object : LinkedHashMap<Any, ImageBitmap>(8, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Any, ImageBitmap>) = size > 6
}

private fun shine(key: Any, make: () -> ImageBitmap) = shines.getOrPut(key, make)

/** The whole screen frosted. [amount] fades it in. */
@Composable
fun Backdrop(scrim: Float, modifier: Modifier = Modifier, amount: () -> Float) = Backdrop(scrim, modifier, amount, true) { null }

/** With [behind], what is under it still shows through, already blurred. Without [frosted] so does what lies behind the glass. */
@Composable
fun Backdrop(scrim: Float, modifier: Modifier = Modifier, amount: () -> Float, frosted: Boolean, behind: () -> ImageBitmap?) {
    val paint = remember { frostPaint() }
    Box(
        modifier.fillMaxSize().graphicsLayer {
            alpha = amount().coerceIn(0f, 1f)
            compositingStrategy = CompositingStrategy.ModulateAlpha
        }.drawBehind {
            val frost = Kit.look.frost
            if (!frosted) Unit
            else if (!Kit.look.glass || frost == null) drawRect(Ink.scrim)
            else {
                paint.shader = frost
                drawIntoCanvas { it.nativeCanvas.drawRect(0f, 0f, size.width, size.height, paint) }
            }
            behind()?.let { drawImage(it, dstSize = IntSize(size.width.toInt(), size.height.toInt()), filterQuality = FilterQuality.Medium) }
            drawRect(Ink.scrim.copy(alpha = scrim))
        },
    )
}

/** The background of a screen that is pulled in is complete a little before the screen is. */
const val FROST = 1.15f

/** From 0 to 1 over the last bit of the way, after the background is complete. */
fun frosted(open: Float) = ((open * FROST - 1f) / (FROST - 1f)).coerceIn(0f, 1f)

/** A strip of the same frosted background as [Backdrop], solid at one end and clear at the other. */
@Composable
fun Fade(scrim: Float, modifier: Modifier, top: Boolean = false) {
    val moves = LocalMoves.current
    val place = remember { arrayOfNulls<LayoutCoordinates>(1) }
    Box(modifier.onPlaced { place[0] = it }.drawWithCache {
        val frost = Kit.look.frost
        val paint = frostPaint()
        val shade = Ink.scrim.toArgb()
        if (frost != null) {
            // The same sum the scrim does, in one pass: background * (1 - scrim) + scrim colour * scrim.
            val keep = ((1 - scrim) * 255).toInt()
            fun part(channel: Int) = (channel * scrim).toInt()
            paint.colorFilter = android.graphics.LightingColorFilter(
                android.graphics.Color.rgb(keep, keep, keep),
                android.graphics.Color.rgb(part(shade shr 16 and 255), part(shade shr 8 and 255), part(shade and 255)),
            )
        }
        val plain = if (top) Brush.verticalGradient(0.5f to Ink.scrim, 1f to Ink.scrim.copy(alpha = 0f))
        else Brush.verticalGradient(0f to Ink.scrim.copy(alpha = 0f), 0.5f to Ink.scrim)
        var shaded = Float.NaN
        onDrawBehind {
            if (!Kit.look.glass || frost == null) return@onDrawBehind drawRect(plain)
            moves()
            val at = place[0]?.takeIf { it.isAttached }?.positionInRoot() ?: return@onDrawBehind
            if (shaded != at.y) {
                shaded = at.y
                paint.shader = android.graphics.ComposeShader(
                    frost,
                    android.graphics.LinearGradient(0f, at.y + if (top) size.height else 0f, 0f, at.y + size.height / 2, 0, -0x1000000, android.graphics.Shader.TileMode.CLAMP),
                    android.graphics.PorterDuff.Mode.DST_IN,
                )
            }
            drawIntoCanvas {
                val canvas = it.nativeCanvas
                canvas.save()
                canvas.translate(-at.x, -at.y)
                canvas.drawRect(at.x, at.y, at.x + size.width, at.y + size.height, paint)
                canvas.restore()
            }
        }
    })
}
