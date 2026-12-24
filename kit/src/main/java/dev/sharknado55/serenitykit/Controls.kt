package dev.sharknado55.serenitykit

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

// Touch

/** A button: shrinks under the finger and springs back. */
@Composable
fun Modifier.tap(enabled: Boolean = true, role: Role = Role.Button, label: String? = null, onTap: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val size = animateFloatAsState(if (pressed) 0.93f else 1f, Motion.pop(), label = "press")
    return graphicsLayer { scaleX = size.value; scaleY = size.value }
        .clickable(source, null, enabled, label, role, onTap)
        .then(if (label != null) Modifier.semantics { contentDescription = label } else Modifier)
}

/** Stops touches from reaching whatever is underneath, and closes on a tap. */
fun Modifier.blocks(onTap: () -> Unit = {}): Modifier = pointerInput(Unit) { detectTapGestures { onTap() } }

// Words

@Composable
fun Words(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    align: TextAlign = TextAlign.Start,
    lines: Int = Int.MAX_VALUE,
) = BasicText(text, modifier, style.copy(color = color, textAlign = align), maxLines = lines, overflow = TextOverflow.Ellipsis)

/** A page's name on one line, as large as its length and font allow. */
@Composable
fun Title(text: String, modifier: Modifier = Modifier) = BoxWithConstraints(modifier.fillMaxWidth()) {
    val most = Type.title.fontSize.value
    val size = fit(AnnotatedString(text), Type.title, maxWidth.value, 400f).coerceAtMost(most)
    // Too long even for a small heading, so it may take two lines.
    if (size < 34) Words(text, Type.head, lines = 2) else Words(text, Type.title.copy(fontSize = size.sp), lines = 1)
}

/** The size in sp at which a text fills the space. */
@Composable
fun fit(text: AnnotatedString, style: TextStyle, wide: Float, tall: Float): Float {
    val measurer = rememberTextMeasurer(1)
    val density = LocalDensity.current
    return remember(text, style, wide, tall, density) {
        val size = measurer.measure(text, style.copy(fontSize = 100.sp), softWrap = false, density = density).size
        with(density) { 100f * minOf(wide.dp.toPx() / size.width, tall.dp.toPx() / size.height) }.coerceAtLeast(1f)
    }
}

// Buttons and fields

/** A button. A [strong] one has the colour [tint]. One that is not [enabled] is faint and can't be tapped. */
@Composable
fun Pill(
    text: String,
    modifier: Modifier = Modifier,
    strong: Boolean = false,
    plain: Boolean = false,
    enabled: Boolean = true,
    tint: Color = Kit.look.accent,
    onTap: () -> Unit,
) {
    val look = if (strong) Modifier.glass(28.dp, tint = tint) else if (plain) Modifier.background(Ink.well, RoundedCornerShape(28.dp)) else Modifier.glass(28.dp)
    val faint = if (enabled) Modifier else Modifier.graphicsLayer { alpha = 0.4f }
    Box(modifier.tap(enabled, onTap = onTap).then(faint).then(look).heightIn(min = 56.dp).padding(horizontal = 20.dp, vertical = 12.dp), Alignment.Center) {
        Words(text, Type.body, color = if (strong) Ink.on(tint) else Color.White, align = TextAlign.Center, lines = 2)
    }
}

@Composable
fun Field(
    value: String,
    hint: String,
    modifier: Modifier = Modifier,
    action: ImeAction = ImeAction.Done,
    look: Modifier = Modifier.glass(32.dp),
    onDone: () -> Unit = {},
    onChange: (String) -> Unit,
) = BasicTextField(
    value,
    onChange,
    modifier.fillMaxWidth().then(look).heightIn(min = 60.dp).padding(horizontal = 24.dp, vertical = 16.dp),
    textStyle = Type.large,
    singleLine = true,
    cursorBrush = SolidColor(Kit.look.accent),
    keyboardOptions = KeyboardOptions(KeyboardCapitalization.Sentences, imeAction = action),
    keyboardActions = KeyboardActions { onDone() },
) { field ->
    Box(contentAlignment = Alignment.CenterStart) {
        if (value.isEmpty()) Words(hint, Type.large, color = Ink.soft, lines = 1)
        field()
    }
}

@Composable
fun RoundButton(sign: Sign, label: String, size: Dp, modifier: Modifier = Modifier, onTap: () -> Unit) =
    Box(modifier.tap(label = label, onTap = onTap).size(size).glass(size / 2), Alignment.Center) {
        SignIcon(sign, size * 0.42f)
    }

/** A plain icon that can be tapped, without a tile of its own. */
@Composable
fun SmallButton(sign: Sign, label: String, onTap: () -> Unit) =
    Box(Modifier.tap(label = label, onTap = onTap).size(44.dp), Alignment.Center) { SignIcon(sign, 20.dp, color = Ink.soft) }

// Choices

@Composable
fun Switch(on: Boolean) {
    val accent = Kit.look.accent
    val flow = rememberFlow(if (on) 1f else 0f)
    val place = remember { Anchor() }
    val moves = LocalMoves.current
    Box(Modifier.size(54.dp, 32.dp).onPlaced { place.at = it }.drawBehind {
        moves()
        val round = CornerRadius(size.height / 2)
        if (!lens(place, Rect(Offset.Zero, size), Color.White.copy(alpha = 0.18f))) drawRoundRect(Color.White.copy(alpha = 0.22f), cornerRadius = round)
        val r = size.height / 2
        val way = size.width - 2 * r
        // The colour runs in behind the knob.
        val filled = 2 * r + way * flow.at.coerceIn(0f, 1f)
        val colour = accent.copy(alpha = (flow.to * 2.5f).coerceIn(0f, 1f))
        if (flow.to <= 0.01f || !lens(place, Rect(0f, 0f, filled, size.height), colour.copy(alpha = colour.alpha * 0.86f)))
            drawRoundRect(colour, size = Size(filled, size.height), cornerRadius = round)
        val knob = r - 4.dp.toPx()
        drop(Color.White, r + way * flow.from.coerceAtLeast(-0.05f) - knob, r + way * flow.to.coerceAtMost(1.05f) + knob, r, 2 * knob, 2 * knob)
    })
}

@Composable
fun Choice(names: List<String>, chosen: Int, onChoose: (Int) -> Unit) {
    val flow = rememberFlow(chosen.toFloat())
    val place = remember { Anchor() }
    val moves = LocalMoves.current
    val liquid = Kit.liquid
    Row(Modifier.padding(8.dp).fillMaxWidth().background(Ink.well, RoundedCornerShape(26.dp)).padding(4.dp).onPlaced { place.at = it }.drawBehind {
        moves()
        val slot = size.width / names.size
        val area = drop(flow.from * slot, (flow.to + 1) * slot, size.height / 2, size.height, slot)
        if (!lens(place, area, Color.White.copy(alpha = 0.26f))) drawRoundRect(Color.White, area.topLeft, area.size, CornerRadius(area.height / 2))
    }) {
        names.forEachIndexed { index, name ->
            Box(Modifier.weight(1f).heightIn(min = 44.dp).tap(role = Role.RadioButton) { onChoose(index) }, Alignment.Center) {
                Words(name, Type.body, color = if (index == chosen && !liquid) Ink.night else Color.White, lines = 1)
            }
        }
    }
}

/** Hue around the circle, strength from the middle out. */
@Composable
fun ColumnScope.Wheel(value: Color, onPick: (Color) -> Unit) {
    val hsl = FloatArray(3).also { ColorUtils.colorToHSL(value.toArgb(), it) }
    val rim = remember { List(13) { Color(ColorUtils.HSLToColor(floatArrayOf((it * 30f) % 360f, 1f, 0.5f))) } }
    Box(
        Modifier.padding(16.dp).size(216.dp).align(Alignment.CenterHorizontally)
            .semantics { contentDescription = "Accent colour" }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    var touch = down
                    while (true) {
                        touch.consume()
                        val x = touch.position.x - size.width / 2f
                        val y = touch.position.y - size.height / 2f
                        val far = (kotlin.math.hypot(x, y) / (size.width * 0.41f)).coerceIn(0f, 1f)
                        val hue = ((atan2(y, x) * 180 / PI).toFloat() + 360f) % 360f
                        onPick(Color(ColorUtils.HSLToColor(floatArrayOf(hue, far, 0.72f - 0.17f * far))))
                        touch = awaitPointerEvent().changes.firstOrNull { it.id == down.id && it.pressed } ?: break
                    }
                }
            }
            .drawBehind {
                drawCircle(Brush.sweepGradient(rim))
                drawCircle(Brush.radialGradient(listOf(Color.White, Color.Transparent), radius = size.width * 0.38f))
                val angle = hsl[0] * PI.toFloat() / 180f
                val far = hsl[1] * size.width * 0.41f
                val at = center + Offset(cos(angle) * far, sin(angle) * far)
                drawCircle(value, 20.dp.toPx(), at)
                drawCircle(Color.White, 20.dp.toPx(), at, style = Stroke(4.dp.toPx()))
            },
    )
}
