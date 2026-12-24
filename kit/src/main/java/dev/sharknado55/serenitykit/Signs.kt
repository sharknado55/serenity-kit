package dev.sharknado55.serenitykit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp

/** A line icon on a 24 by 24 grid. An app can make its own beside the ones here: `val Usb = Sign("M12 3v18")`. */
@Immutable
class Sign(private val data: String) {
    val path by lazy { PathParser().parsePathString(data).toPath() }

    companion object {
        val Chat = Sign("M21 12a8 8 0 0 1-8.5 8c-1.5 0-2.9-.3-4-1L4 20l1.200-3.800A8 8 0 1 1 21 12zM9 12h.01M12.500 12h.01M16 12h.01")
        val Social = Sign("M9 11a3.500 3.500 0 1 0 0-7 3.500 3.500 0 0 0 0 7zM2.500 20c.4-4 3-6 6.500-6s6.100 2 6.500 6M16 4.500a3.500 3.500 0 0 1 0 6M18.500 14.500c1.800.9 2.800 2.700 3 5.500")
        val Games = Sign("M7 7h10a5 5 0 0 1 4.900 4.200l.6 4a2.700 2.700 0 0 1-4.700 2.100L16 15H8l-1.800 2.300a2.700 2.700 0 0 1-4.700-2.100l.6-4A5 5 0 0 1 7 7zM8 9.500v3M6.500 11h3M16 11h.01")
        val Media = Sign("M5 4h14a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2zM10 9v6l5-3z")
        val Tools = Sign("M12 3l4 6H8zM4 14h6v6H4zM17 20a3 3 0 1 0 0-6 3 3 0 0 0 0 6z")
        val Search = Sign("M10.500 17a6.500 6.500 0 1 0 0-13 6.500 6.500 0 0 0 0 13zM15.500 15.500L20 20")
        val Close = Sign("M5 5l14 14M19 5L5 19")
        val Back = Sign("M15 4l-8 8 8 8")
        val Next = Sign("M9 4l8 8-8 8")
        val Check = Sign("M4 13l5 5L20 6")
        val Plus = Sign("M12 4v16M4 12h16")
        val Look = Sign("M12 3a9 9 0 1 0 0 18c1.700 0 2-1.200 1.400-2.200-.8-1.400.1-2.800 1.700-2.800H18a3 3 0 0 0 3-3c0-5.500-4-10-9-10zM7.500 12h.01M10 7.500h.01M15 7.500h.01")
        val Pause = Sign("M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM10 9v6M14 9v6")
        val Hand = Sign("M8 12V6a1.500 1.500 0 0 1 3 0v5V4.500a1.500 1.500 0 0 1 3 0V11V6a1.500 1.500 0 0 1 3 0v8c0 4-2 7-6 7s-5-2-7-6c-.8-1.600 1-2.600 2-1.500z")
        val Home = Sign("M4 11l8-7 8 7v9H4z")
        val Info = Sign("M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM12 11v5M12 8h.01")
        val Move = Sign("M12 3v18M3 12h18M9 6l3-3 3 3M9 18l3 3 3-3M6 9l-3 3 3 3M18 9l3 3-3 3")
        val Remove = Sign("M5 7h14M9 7V4h6v3M7 7l1 13h8l1-13")
        val Bolt = Sign("M13 3L5 13h6l-1 8 8-10h-6z")
        val Wall = Sign("M4 4h16v16H4zM4 16l5-5 4 4 3-3 4 4")
        val Folder = Sign("M4 5h5l2 2.500h9V19H4z")
        val Battery = Sign("M3 8h15a1 1 0 0 1 1 1v6a1 1 0 0 1-1 1H3a1 1 0 0 1-1-1V9a1 1 0 0 1 1-1zM22 11v2")
        val Note = Sign("M14 3H6a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V9zM14 3v6h6M8 13h8M8 17h5")
        val Alarm = Sign("M12 21a7.500 7.500 0 1 0 0-15 7.500 7.500 0 0 0 0 15zM12 9.500v4l2.500 1.500M3 6l3-3M21 6l-3-3")
        val Calendar = Sign("M5 5h14a1 1 0 0 1 1 1v13a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1V6a1 1 0 0 1 1-1zM4 10h16M8 3v4M16 3v4")
        val Clock = Sign("M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM12 7v5l3 2")
        val Target = Sign("M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6z")
        val Swipe = Sign("M12 21V8M7 12l5-5 5 5M6 3h12")
        val Pages = Sign("M4 5h6v14H4zM14 5h6v14h-6z")
        val Glass = Sign("M5 4h14a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2zM7 13l6-6M8 17l9-9")
        val Widget = Sign("M4 4h7v7H4zM13 4h7v7h-7zM4 13h7v7H4zM13 13h7v7h-7z")
        val Grip = Sign("M4 9h16M4 15h16")
        val Forward = Sign("M8 7l4-4 4 4M12 10l8 4.500-8 4.500-8-4.500z")
        val Backward = Sign("M12 5l8 4.500-8 4.500-8-4.500zM8 17l4 4 4-4")
        val Drop = Sign("M12 3c4 4.500 6.500 7.700 6.500 11a6.500 6.500 0 0 1-13 0C5.500 10.700 8 7.500 12 3z")
        val Timer = Sign("M12 21a8 8 0 1 0 0-16 8 8 0 0 0 0 16zM12 13l3-3M9.500 2h5")
        val Routine = Sign("M17 2l3.500 3.500L17 9M20 5.500H8a4.500 4.500 0 0 0-4.500 4.500v1M7 22l-3.500-3.500L7 15M4 18.500h12a4.500 4.500 0 0 0 4.500-4.500v-1")
        val List = Sign("M11 6h9M11 12h9M11 18h9M3.500 6l1.200 1.200L7 5M3.500 12l1.200 1.200L7 11M3.500 18l1.200 1.200L7 17")
        val Flag = Sign("M5 21V4M5 4h13l-3 4 3 4H5")
        val Thought = Sign("M9 18h6M10 21h4M8.500 15c-1.700-1.200-3-3-3-5.500a6.500 6.500 0 0 1 13 0c0 2.500-1.300 4.300-3 5.500z")
        val Photo = Sign("M5 4h14a1.500 1.500 0 0 1 1.500 1.500v13a1.500 1.500 0 0 1-1.500 1.500H5a1.500 1.500 0 0 1-1.500-1.500v-13A1.500 1.500 0 0 1 5 4zM4 17l5-5 4.500 4.500 2.500-2.500 4 4M15.500 9h.01")
        val Compass = Sign("M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM15.500 8.500l-2 5-5 2 2-5z")
        val Export = Sign("M12 15V4M8 8l4-4 4 4M5 14v4.500a1.500 1.500 0 0 0 1.500 1.500h11a1.500 1.500 0 0 0 1.500-1.500V14")
        val Drawer = Sign("M5 5h4v4H5zM15 5h4v4h-4zM5 15h4v4H5zM15 15h4v4h-4z")
        val Settings = Sign("M4 7h7M19 7h1M4 17h1M13 17h7M15 10a3 3 0 1 0 0-6 3 3 0 0 0 0 6zM9 20a3 3 0 1 0 0-6 3 3 0 0 0 0 6z")
        /** In front of what the keyboard's button opens. */
        val Enter = Sign("M5 4v6.500a4.500 4.500 0 0 0 4.500 4.500H20M15 10l5 5-5 5")
        val Weather = Sign("M7.500 19a4 4 0 0 1-.4-8 5.500 5.500 0 0 1 10.600 1.200A3.500 3.500 0 0 1 17.500 19zM15.500 5.500a3.500 3.500 0 0 1 5 4.500M17 2.500V2M22 7h.5")
        val Pin = Sign("M12 21c-4-4.500-6.500-7.700-6.500-11a6.500 6.500 0 0 1 13 0c0 3.300-2.500 6.500-6.500 11zM12 12a2 2 0 1 0 0-4 2 2 0 0 0 0 4z")
        val Bell = Sign("M6 16V11a6 6 0 0 1 12 0v5l1.500 2h-15zM10 21h4")
        val Letters = Sign("M3 19l5.500-14L14 19M5 14h7M21 12v7M21 15.500a3 3.500 0 1 1-6 0 3 3.500 0 0 1 6 0z")
    }
}

@Composable
fun SignIcon(sign: Sign, size: Dp, modifier: Modifier = Modifier, color: Color = Color.White) =
    Canvas(modifier.size(size)) {
        scale(this.size.width / 24f, Offset.Zero) {
            drawPath(sign.path, color, style = Stroke(2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
