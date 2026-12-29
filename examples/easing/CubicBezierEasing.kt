// CubicBezierEasing, from the Easing page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.easing.cubicbeziereasing

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Cubic
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.MutableCubic
import androidx.graphics.shapes.RoundedPolygon
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

@Composable
fun CubicBezierEasingExample() {
    BezierLab()
}

@Composable
private fun BezierLab() {
    var a by remember { mutableStateOf(Offset(0.2f, 0f)) }
    var b by remember { mutableStateOf(Offset(0f, 1f)) }
    val easing = remember(a, b) { CubicBezierEasing(a.x, a.y, b.x, b.y) }
    val clock = remember { Animatable(0f) }
    var runs by remember { mutableIntStateOf(0) }
    val c = MaterialTheme.colorScheme
    LaunchedEffect(runs) { clock.loop(1100) }
    Stack(Modifier.widthIn(max = 420.dp).fillMaxWidth(), gap = 16.dp) {
        Box(
            Modifier.fillMaxWidth().height(300.dp).pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    val side = 220.dp.toPx()
                    val left = (size.width - side) / 2
                    val low = (size.height + side) / 2
                    fun Offset.unit() = Offset((x - left) / side, (low - y) / side)
                    fun Offset.px() = Offset(left + x * side, low - y * side)
                    val first = (down.position - a.px()).getDistance() < (down.position - b.px()).getDistance()
                    if (minOf((down.position - a.px()).getDistance(), (down.position - b.px()).getDistance()) > 40.dp.toPx()) return@awaitEachGesture
                    drag(down.id) {
                        val to = it.position.unit().let { p -> Offset(p.x.coerceIn(0f, 1f), p.y.coerceIn(-0.15f, 1.15f)) }
                        if (first) a = to else b = to
                        it.consume()
                    }
                    runs++
                }
            }.drawWithCache {
                val side = 220.dp.toPx()
                val left = (size.width - side) / 2
                val low = (size.height + side) / 2
                fun at(x: Float, y: Float) = Offset(left + x * side, low - y * side)
                val curve = Path().apply {
                    val s = at(0f, 0f); val p = at(a.x, a.y); val q = at(b.x, b.y); val e = at(1f, 1f)
                    moveTo(s.x, s.y)
                    cubicTo(p.x, p.y, q.x, q.y, e.x, e.y)
                }
                val stroke = Stroke(5.dp.toPx(), cap = StrokeCap.Round)
                val thin = 2.dp.toPx()
                onDrawBehind {
                    for (i in 0..4) {
                        drawLine(c.outlineVariant, at(i / 4f, 0f), at(i / 4f, 1f), 1.dp.toPx())
                        drawLine(c.outlineVariant, at(0f, i / 4f), at(1f, i / 4f), 1.dp.toPx())
                    }
                    drawLine(c.tertiary, at(0f, 0f), at(a.x, a.y), thin)
                    drawLine(c.tertiary, at(1f, 1f), at(b.x, b.y), thin)
                    drawPath(curve, c.primary, style = stroke)
                    drawCircle(c.tertiary, 13.dp.toPx(), at(a.x, a.y))
                    drawCircle(c.tertiary, 13.dp.toPx(), at(b.x, b.y))
                    val t = clock.value
                    drawCircle(c.primary, 9.dp.toPx(), at(t, easing.transform(t)))
                }
            },
        )
        Tag(listOf(a.x, a.y, b.x, b.y).joinToString(", ") { "${(it * 100).roundToInt() / 100f}" })
        Box(
            Modifier.fillMaxWidth().height(52.dp).drawWithCache {
                val shape = ShapePath()
                val clover = ShapeTrail(MaterialShapes.Clover4Leaf)
                val side = size.height
                onDrawBehind {
                    val v = easing.transform(clock.value)
                    val x = side * 0.3f + (size.width - side * 1.6f) * v
                    drawContext.transform.translate(x, 0f)
                    drawPath(clover.load(shape).fit(Size(side, side), 1f, v * 360f), c.primary)
                    drawContext.transform.translate(-x, 0f)
                }
            },
        )
    }
}

private suspend fun Animatable<Float, AnimationVector1D>.loop(millis: Int) {
    while (true) {
        snapTo(0f)
        delay(RestBefore.toLong())
        animateTo(1f, tween(millis, easing = LinearEasing))
        delay(RestAfter.toLong())
    }
}

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

@Composable
fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(remember(text) { text.wrappable() }, modifier, color = color, style = MaterialTheme.typography.labelMedium)

fun String.wrappable() = replace(Hump, "\u200B")

internal class ShapePath {
    private val path = Path()
    private val cubic = MutableCubic()
    private val matrix = Matrix()
    private var started = false
    private val add: (Cubic) -> Unit = { c ->
        if (!started) path.moveTo(c.anchor0X, c.anchor0Y)
        started = true
        path.cubicTo(c.control0X, c.control0Y, c.control1X, c.control1Y, c.anchor1X, c.anchor1Y)
    }

    fun load(polygon: RoundedPolygon): ShapePath {
        path.rewind()
        started = false
        polygon.cubics.forEach(add)
        path.close()
        return this
    }

    fun load(morph: Morph, progress: Float): ShapePath {
        path.rewind()
        started = false
        morph.forEachCubic(progress, cubic, add)
        path.close()
        return this
    }

    /** Centres what was loaded in [size], turned by [turn] degrees. */
    fun fit(size: Size, scale: Float = 1f, turn: Float = 0f): Path {
        val side = size.minDimension * scale
        matrix.reset()
        matrix.translate(size.width / 2, size.height / 2)
        matrix.rotateZ(turn)
        matrix.scale(side, side)
        matrix.translate(-0.5f, -0.5f)
        path.transform(matrix)
        return path
    }
}

@Stable
internal class ShapeTrail(first: RoundedPolygon) {
    var shape by mutableStateOf(first)
        private set
    private val morphs = ArrayList<Morph>()
    private val spot = Animatable(0f)
    private var base = 0

    /** How many shapes it has been through, with the fraction of the one under way. */
    val steps: Float get() = spot.value

    suspend fun go(to: RoundedPolygon, spec: AnimationSpec<Float> = ShapeSpring) {
        // Only what the spring is past can go. A morph that was stopped halfway is still where it goes on from.
        val passed = (floor(spot.value).toInt() - base).coerceIn(0, morphs.size)
        morphs.subList(0, passed).clear()
        base += passed
        morphs += Morph(shape, to)
        shape = to
        spot.animateTo((base + morphs.size).toFloat(), spec)
    }

    fun load(into: ShapePath): ShapePath {
        val at = spot.value - base
        val still = shape
        if (morphs.isEmpty()) return into.load(still)
        val i = floor(at).toInt().coerceIn(0, morphs.lastIndex)
        return into.load(morphs[i], (at - i).coerceIn(-0.25f, 1.4f))
    }
}

private class Corner(val name: String, val shape: Shape, val radius: Dp?)

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")

internal val ShapeSpring: AnimationSpec<Float> = spring(0.6f, 200f, 0.0005f)

private val Corner.value: String get() = radius?.let { "${it.value.roundToInt()} dp" } ?: "50%"

private const val RestBefore = 250

private const val RestAfter = 900
