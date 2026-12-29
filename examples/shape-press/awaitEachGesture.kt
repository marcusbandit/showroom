// awaitEachGesture, from the Shape press page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.shapepress.awaiteachgesture

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.graphics.shapes.Cubic
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.MutableCubic
import androidx.graphics.shapes.RoundedPolygon
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlinx.coroutines.flow.first

@Composable
fun AwaitEachGestureExample() {
    var touch by remember { mutableStateOf<Offset?>(null) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val columns = (maxWidth / 44.dp).toInt().coerceIn(7, 14)
        val rows = (maxHeight / (maxWidth / columns)).roundToInt().coerceAtLeast(1)
        ShapeField(columns, rows, Modifier.fillMaxSize().pointerInput(Unit) { finger { touch = it } }) { touch }
    }
}

@Composable
private fun ShapeField(columns: Int, rows: Int, modifier: Modifier, touch: () -> Offset?) {
    val springs = remember(columns, rows) { Springs(columns * rows) }
    val morph = remember { Morph(MaterialShapes.Circle, MaterialShapes.Cookie9Sided) }
    var frame by remember { mutableLongStateOf(0L) }
    var box by remember { mutableStateOf(Size.Zero) }
    val finger = remember { mutableStateOf(Offset.Zero) }
    val now by rememberUpdatedState(touch)
    val calm = MaterialTheme.colorScheme.secondaryContainer
    val hot = MaterialTheme.colorScheme.primary

    LaunchedEffect(springs) {
        var last = 0L
        while (true) {
            var moving = true
            withFrameNanos { t ->
                val dt = if (last == 0L) 0.016f else (t - last) / 1e9f
                last = t
                val at = now()
                if (at != null) finger.value = at
                val w = box.width / columns
                val h = box.height / rows
                moving = springs.step(dt, 0.32f, { 260f }) { i ->
                    if (at == null || w == 0f) return@step 0f
                    val dx = ((i % columns + 0.5f) * w - at.x) / w
                    val dy = ((i / columns + 0.5f) * h - at.y) / h
                    exp(-(dx * dx + dy * dy) / 2.4f)
                }
                frame = t
            }
            if (!moving && now() == null) {
                snapshotFlow { now() }.first { it != null }
                last = 0L
            }
        }
    }
    Box(
        modifier.onSizeChanged { box = Size(it.width.toFloat(), it.height.toFloat()) }.drawWithCache {
            val shape = ShapePath()
            onDrawBehind {
                if (frame < 0) return@onDrawBehind
                val w = size.width / columns
                val h = size.height / rows
                val cell = Size(w, h)
                for (i in 0 until springs.count) {
                    val s = springs.at[i]
                    val left = i % columns * w
                    val top = i / columns * h
                    val dx = left + w / 2 - finger.value.x
                    val dy = top + h / 2 - finger.value.y
                    val far = hypot(dx, dy).coerceAtLeast(1f)
                    val push = s * (1f - s.coerceIn(0f, 1f)) * w * 0.9f
                    // A dot the finger is far from is a plain circle, which costs next to nothing to draw.
                    if (abs(s) < 0.05f) {
                        drawCircle(
                            lerp(calm, hot, s.coerceIn(0f, 1f)), cell.minDimension / 2 * (0.46f + s * 0.62f),
                            Offset(left + w / 2 + dx / far * push, top + h / 2 + dy / far * push),
                        )
                    } else translate(left + dx / far * push, top + dy / far * push) {
                        drawPath(
                            shape.load(morph, s.coerceIn(-0.4f, 1.6f)).fit(cell, (0.46f + s * 0.62f).coerceAtLeast(0.1f), s * 120f),
                            lerp(calm, hot, s.coerceIn(0f, 1f)),
                        )
                    }
                }
            }
        },
    )
}

private class Springs(val count: Int) {
    val at = FloatArray(count)
    private val speed = FloatArray(count)

    /** Moves all of them on by [seconds]. True while any is still moving. */
    inline fun step(seconds: Float, damping: Float, stiffness: (Int) -> Float, goal: (Int) -> Float): Boolean {
        var moving = false
        val h = seconds.coerceAtMost(0.05f) / 4
        for (i in 0 until count) {
            val to = goal(i)
            val k = stiffness(i)
            val c = 2f * damping * sqrt(k)
            repeat(4) { nudge(i, h, k, c, to) }
            if (abs(at[i] - to) > 0.001f || !calm(i)) moving = true
        }
        return moving
    }

    fun nudge(i: Int, h: Float, k: Float, c: Float, to: Float) {
        speed[i] += (-k * (at[i] - to) - c * speed[i]) * h
        at[i] += speed[i] * h
    }

    fun calm(i: Int) = abs(speed[i]) < 0.005f
}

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

private class Corner(val name: String, val shape: Shape, val radius: Dp?)

internal suspend fun PointerInputScope.finger(move: (Offset?) -> Unit) = awaitEachGesture {
    val down = awaitFirstDown()
    down.consume()
    move(down.position)
    drag(down.id) { it.consume(); move(it.position) }
    move(null)
}

private val Corner.value: String get() = radius?.let { "${it.value.roundToInt()} dp" } ?: "50%"
