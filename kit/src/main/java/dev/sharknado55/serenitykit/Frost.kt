package dev.sharknado55.serenitykit

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.ColorUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlin.math.max

/** For pictures without a colour of their own. */
private val NEUTRAL = Color(0xFFA6B1C0)
private const val HUES = 36
private const val SHRINK = 10
/** The lightest the glass may be on average, before its white shine. */
private const val GLASS = 0.42f
/** Where glass begins to hold back bright parts. */
private const val BRIGHT = 0.46f

/**
 * What glass is made from. [frost] and [clear] paint the whole screen, aligned to its top left, for [Look.frost] and
 * [Look.clear]. [shade] is how much the picture has to be darkened for white words, in percent. [real] says that the
 * frost is the picture itself, and not only its colours.
 */
class Scene(val accent: Color, val frost: Shader, val clear: Shader?, val shade: Int, val real: Boolean)

/** Turns the picture behind an app into frosted glass and an accent. */
object Frost {
    /**
     * Takes a while, so not for the main thread. [picture] gives what is behind the app in the size it is asked for, as a
     * bitmap that can be changed, or null when it can't be read. Then the glass is a gradient of [colours].
     * [zoom] is how much larger than the screen it is shown. [blur] is for frosted glass, [mist] for [liquid] glass.
     */
    fun make(width: Int, height: Int, colours: List<Int>, liquid: Boolean, zoom: Float = 1f, blur: Int = 14, mist: Int = 0, picture: (Int, Int) -> Bitmap?): Scene {
        fun shader(of: Bitmap) = BitmapShader(of, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply {
            setLocalMatrix(Matrix().apply { setScale(width / of.width.toFloat(), height / of.height.toFloat()); postScale(zoom, zoom, width / 2f, height / 2f) })
            if (Build.VERSION.SDK_INT >= 33) filterMode = BitmapShader.FILTER_MODE_LINEAR
        }
        fun small(shrink: Int) = picture(max(1, width / shrink), max(1, height / shrink))
        val seen = small(SHRINK)
        val small = seen ?: gradient(colours, max(1, width / SHRINK), max(1, height / SHRINK))
        val light = if (seen != null) lightness(seen) else colours.firstOrNull()?.let { ColorUtils.calculateLuminance(it).toFloat().let { l -> Math.pow(l.toDouble(), 1 / 2.2).toFloat() } } ?: 0f
        val accent = accentFrom(if (seen != null) IntArray(seen.width * seen.height).also { seen.getPixels(it, 0, seen.width, 0, 0, seen.width, seen.height) } else colours.toIntArray())
        // White words need the glass to stay well below white.
        val most = if (light > GLASS) GLASS / light else if (seen != null) 2.2f else 1f
        soften(small, if (liquid) 2 + mist / 20 else 1 + blur / 5, most)
        val clear = if (liquid && seen != null) clear(::small, mist, most.coerceAtMost(1f)) else null
        return Scene(accent, shader(small), clear?.let(::shader), shade(light), seen != null)
    }

    /**
     * The colour that stands out in these pixels. How strong a colour is counts in real strength, from grey to pure.
     * Saturation would call a nearly black pixel with a trace of blue colourful, and black and white pictures would get a made-up accent.
     */
    private fun accentFrom(pixels: IntArray): Color {
        if (pixels.isEmpty()) return Ink.blue
        val strength = FloatArray(HUES)
        val hsl = FloatArray(3)
        var vivid = 0
        var all = 0f
        for (p in pixels) {
            val r = p shr 16 and 0xFF
            val g = p shr 8 and 0xFF
            val b = p and 0xFF
            val chroma = (maxOf(r, g, b) - minOf(r, g, b)) / 255f
            all += chroma
            if (chroma < 0.06f) continue
            if (chroma > 0.22f) vivid++
            ColorUtils.colorToHSL(p, hsl)
            strength[(hsl[0] / 360f * HUES).toInt() % HUES] += chroma * chroma
        }
        // A small bright spot in a grey picture is enough, and so is a light tint over all of it. Less than that is grey.
        if (vivid < pixels.size * 0.008f && all / pixels.size < 0.075f) return NEUTRAL
        fun around(i: Int) = strength[(i + HUES - 1) % HUES] + strength[i] + strength[(i + 1) % HUES]
        val best = (0 until HUES).maxBy(::around)
        val near = (-1..1).associateWith { strength[(best + it + HUES) % HUES] }
        val hue = (best + 0.5f + near.entries.sumOf { (by, much) -> (by * much).toDouble() }.toFloat() / around(best).coerceAtLeast(1e-6f)) * 360f / HUES
        return Color(ColorUtils.HSLToColor(floatArrayOf((hue + 360f) % 360f, if (vivid > pixels.size * 0.05f) 0.85f else 0.65f, 0.58f)))
    }

    /** Sharp, as through clear glass, only darker when the picture is bright, and softer when the user wants that. */
    private fun clear(picture: (Int) -> Bitmap?, mist: Int, most: Float): Bitmap? {
        if (mist > 0) return picture(4)?.also { soften(it, 1 + mist / 12, most) }
        val sharp = picture(1) ?: return null
        if (most == 1f) return sharp
        val part = (most * 255).toInt()
        Canvas(sharp).drawColor(android.graphics.Color.rgb(part, part, part), android.graphics.PorterDuff.Mode.MULTIPLY)
        return sharp
    }

    private fun shade(light: Float) = ((light - 0.5f) * 95).toInt().coerceIn(0, 42)

    /** How much [of] has to be darkened behind white words, in percent. */
    fun shade(of: Bitmap) = shade(lightness(Bitmap.createScaledBitmap(of, 60, 120, true)))

    /** From 0 for black to 1 for white, as the eye sees it, on average. */
    private fun lightness(of: Bitmap): Float {
        val pixels = IntArray(of.width * of.height)
        of.getPixels(pixels, 0, of.width, 0, 0, of.width, of.height)
        return pixels.sumOf { 0.299 * (it shr 16 and 0xFF) + 0.587 * (it shr 8 and 0xFF) + 0.114 * (it and 0xFF) }.toFloat() / pixels.size / 255f
    }

    private fun gradient(colours: List<Int>, w: Int, h: Int): Bitmap {
        val stops = (colours.ifEmpty { listOf(0xFF16283F.toInt()) } + 0xFF0A0E14.toInt())
            .map { ColorUtils.blendARGB(it, 0xFF0A0E14.toInt(), 0.5f) }.toIntArray()
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val paint = Paint().apply {
            shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), stops, null, Shader.TileMode.CLAMP)
        }
        Canvas(bitmap).drawPaint(paint)
        return bitmap
    }

    /** Three box blurs look like a real one. Then dark pictures are lifted so the glass can glow. */
    private fun soften(bitmap: Bitmap, radius: Int, most: Float) {
        val w = bitmap.width
        val h = bitmap.height
        val pixels = IntArray(w * h)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)
        val channel = Array(3) { c -> FloatArray(w * h) { (pixels[it] shr (16 - 8 * c) and 0xFF).toFloat() } }
        for (values in channel) repeat(3) {
            blurLines(values, h, w, 1, w, radius)
            blurLines(values, w, h, w, 1, radius)
        }
        val light = FloatArray(w * h) { max(channel[0][it], max(channel[1][it], channel[2][it])) }
        light.sort()
        val lift = (165f / light[(light.size * 0.95f).toInt()].coerceAtLeast(1f)).coerceIn(minOf(1f, most), most)
        for (i in pixels.indices) {
            // The brightest parts are held back, so white words can be read on them too.
            val bright = (0.299f * channel[0][i] + 0.587f * channel[1][i] + 0.114f * channel[2][i]) * lift / 255f
            val held = if (bright > BRIGHT) lift * (BRIGHT + (bright - BRIGHT) * 0.3f) / bright else lift
            var p = 0xFF
            for (values in channel) p = p shl 8 or (values[i] * held).toInt().coerceAtMost(255)
            pixels[i] = p
        }
        bitmap.setPixels(pixels, 0, w, 0, 0, w, h)
    }
}

/** Blurs a picture that may be see-through in places. */
suspend fun blurred(picture: Bitmap, radius: Int): Bitmap = coroutineScope {
    val w = picture.width
    val h = picture.height
    val pixels = IntArray(w * h)
    picture.getPixels(pixels, 0, w, 0, 0, w, h)
    // Colours count as much as they are visible, or edges would get dark rims.
    val channel = (0..3).map { c ->
        async(Dispatchers.Default) {
            val values = FloatArray(w * h) {
                val alpha = pixels[it] ushr 24
                if (c == 0) alpha.toFloat() else (pixels[it] shr (24 - 8 * c) and 0xFF) * alpha / 255f
            }
            repeat(3) {
                blurLines(values, h, w, 1, w, radius)
                blurLines(values, w, h, w, 1, radius)
            }
            values
        }
    }.awaitAll()
    for (i in pixels.indices) {
        val alpha = channel[0][i]
        var p = alpha.toInt().coerceIn(0, 255)
        for (c in 1..3) p = p shl 8 or (if (alpha < 1f) 0 else (channel[c][i] * 255f / alpha).toInt().coerceIn(0, 255))
        pixels[i] = p
    }
    Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
}

private fun blurLines(values: FloatArray, lines: Int, length: Int, step: Int, next: Int, radius: Int) {
    val line = FloatArray(length)
    for (n in 0 until lines) {
        val start = n * next
        for (i in 0 until length) line[i] = values[start + i * step]
        var sum = 0f
        for (i in -radius..radius) sum += line[i.coerceIn(0, length - 1)]
        for (i in 0 until length) {
            values[start + i * step] = sum / (2 * radius + 1)
            sum += line[(i + radius + 1).coerceAtMost(length - 1)] - line[(i - radius).coerceAtLeast(0)]
        }
    }
}
