package dev.sharknado55.serenitykit

import androidx.annotation.FontRes
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import java.io.File

/** Makes font families from files. Android reads a font file only once something is written in it. */
object FontFiles {
    private val weights = (1..9).map { it * 100 }

    /** Google Sans Flex with round ends, the default of every app. */
    val flex by lazy { shipped(R.font.google_sans_flex, FontVariation.Setting("ROND", 100f)) }

    /** A variable font that comes with the app. */
    @OptIn(ExperimentalTextApi::class)
    fun shipped(@FontRes file: Int, vararg more: FontVariation.Setting) = FontFamily(weights.map {
        Font(file, FontWeight(it), variationSettings = FontVariation.Settings(FontVariation.weight(it), *more))
    })

    /** A font file of the user's own. */
    @OptIn(ExperimentalTextApi::class)
    fun read(file: File) =
        // A file with one weight is given once, so Android thickens it for headings.
        if (!variable(file)) FontFamily(Font(file, FontWeight.Normal))
        else FontFamily(weights.map { Font(file, FontWeight(it), variationSettings = FontVariation.Settings(FontVariation.weight(it))) })

    /** Fonts with adjustable weight carry an "fvar" table. */
    private fun variable(file: File) = runCatching {
        file.inputStream().use { input ->
            val head = ByteArray(1024).let { it.copyOf(input.read(it).coerceAtLeast(0)) }
            String(head, Charsets.ISO_8859_1).contains("fvar")
        }
    }.getOrDefault(false)
}

/** Makes text styles in one font. [weight] is added to every weight, and [scale] makes every size larger or smaller. */
class Letters(private val family: FontFamily, private val weight: Int, private val scale: Float) {
    fun type(size: Int, weight: Int, tracking: Double = 0.0, line: Double = 1.3) = TextStyle(
        color = Color.White,
        fontFamily = family,
        fontSize = (size * scale).sp,
        fontWeight = FontWeight((weight + this.weight).coerceIn(100, 900)),
        letterSpacing = tracking.em,
        lineHeight = line.em,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
    )
}

/** Every text style, in the font, weight and size of the [Look]. Screens use these and nothing else. */
object Type {
    private class Made(letters: Letters) {
        val title = letters.type(68, 700, -0.045, 0.95)
        val head = letters.type(43, 700, -0.03, 1.02)
        val name = letters.type(31, 700, -0.03, 1.0)
        val section = letters.type(24, 700, -0.02, 1.1)
        val large = letters.type(21, 500)
        val body = letters.type(18, 500)
        val small = letters.type(14, 400)
        val label = letters.type(14, 500, 0.0, 1.2)
    }

    private val made by derivedStateOf { Kit.look.let { Made(Letters(it.font, it.weight, it.textSize / 100f)) } }

    val title get() = made.title
    val head get() = made.head
    val name get() = made.name
    val section get() = made.section
    val large get() = made.large
    val body get() = made.body
    val small get() = made.small
    val label get() = made.label
}
