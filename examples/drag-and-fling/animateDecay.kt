// animateDecay, from the Drag and fling page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.dragandfling.animatedecay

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
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Cubic
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.MutableCubic
import androidx.graphics.shapes.RoundedPolygon
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun AnimateDecayExample() {
    FlungShape()
}

@Composable
private fun FlungShape() {
    val scope = rememberCoroutineScope()
    val x = remember { Animatable(0f) }
    val y = remember { Animatable(0f) }
    val decay = remember { exponentialDecay<Float>(0.45f) }
    var box by remember { mutableStateOf(IntSize.Zero) }
    val trail = remember { ShapeTrail(MaterialShapes.Sunny) }
    val shapes = remember {
        listOf(MaterialShapes.Cookie7Sided, MaterialShapes.Clover4Leaf, MaterialShapes.Gem, MaterialShapes.Flower, MaterialShapes.Sunny)
    }
    var hits by remember { mutableIntStateOf(0) }
    val side = 96.dp
    val room = with(LocalDensity.current) { side.toPx() }
    val reachX = ((box.width - room) / 2).coerceAtLeast(0f)
    val reachY = ((box.height - room) / 2).coerceAtLeast(0f)
    suspend fun fling(axis: Animatable<Float, AnimationVector1D>, reach: Float, start: Float) {
        axis.updateBounds(-reach, reach)
        var v = start
        while (abs(v) > 40f) {
            val end = axis.animateDecay(v, decay)
            if (end.endReason != AnimationEndReason.BoundReached) break
            v = -end.endState.velocity * 0.86f
            hits++
            val to = shapes[hits % shapes.size]
            scope.launch { trail.go(to) }
        }
    }
    val color = MaterialTheme.colorScheme.tertiary
    Box(Modifier.fillMaxWidth().height(320.dp).onSizeChanged { box = it }, Alignment.Center) {
        Box(
            Modifier.graphicsLayer { translationX = x.value; translationY = y.value }.size(side)
                .pointerInput(reachX, reachY) {
                    val speed = VelocityTracker()
                    var at = Offset.Zero
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        down.consume()
                        speed.resetTracking()
                        at = Offset(x.value, y.value)
                        scope.launch { x.stop() }
                        scope.launch { y.stop() }
                        drag(down.id) {
                            at += it.position - it.previousPosition
                            speed.addPosition(it.uptimeMillis, at)
                            it.consume()
                            scope.launch { x.snapTo(at.x.coerceIn(-reachX, reachX)) }
                            scope.launch { y.snapTo(at.y.coerceIn(-reachY, reachY)) }
                        }
                        val v = speed.calculateVelocity()
                        scope.launch { fling(x, reachX, v.x) }
                        scope.launch { fling(y, reachY, v.y) }
                    }
                }
                .ink(trail, color) { trail.steps * 360f + (x.value + y.value) * 0.25f },
        )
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

internal fun Modifier.ink(
    trail: ShapeTrail,
    color: Color,
    scale: () -> Float = { 1f },
    turn: () -> Float = { 0f },
): Modifier = drawWithCache {
    val shape = ShapePath()
    onDrawBehind { drawPath(trail.load(shape).fit(size, scale(), turn()), color) }
}

internal val ShapeSpring: AnimationSpec<Float> = spring(0.6f, 200f, 0.0005f)

private val Corner.value: String get() = radius?.let { "${it.value.roundToInt()} dp" } ?: "50%"
