package dev.sharknado55.serenitykit

import android.graphics.Shader
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontFamily

/**
 * What an app decides about its look. The kit saves nothing itself: an app overrides what its users can change and
 * leaves out the rest. Values that lie in Compose state redraw whatever uses them by themselves.
 */
interface Look {
    /** Off gives plain dark panels. */
    val glass get() = true
    /** Liquid glass instead of frosted, where Android can draw it. See [Kit.liquid]. */
    val liquid get() = true

    /** What lies behind the glass, made by [Frost.make]. Null while there is nothing. */
    val frost: Shader? get() = null
    /** The same hardly blurred, for liquid glass in a place that is [LocalClear]. */
    val clear: Shader? get() = null
    val accent get() = Ink.blue

    /** How white frosted glass is, in percent. */
    val strength get() = 13

    // Liquid glass, from 0 to 100
    val bend get() = 50
    val rim get() = 50
    val vivid get() = 25
    val split get() = 25
    val shine get() = 50
    /** How white liquid glass is, in percent. */
    val milk get() = 5

    val font: FontFamily get() = FontFiles.flex
    /** Added to the weight of every text. */
    val weight get() = 0
    /** The size of every text, in percent. */
    val textSize get() = 100

    /** Of everything that moves, in percent. */
    val speed get() = 100
}

object Kit {
    /** Set once, before anything is drawn. */
    var look by mutableStateOf<Look>(object : Look {})

    /** Whether glass is liquid here. Only Android 13 and later can draw it. */
    val liquid get() = Build.VERSION.SDK_INT >= 33 && look.glass && look.liquid
}
