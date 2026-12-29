// LaunchedEffect, from the Shape loop page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.shapeloop.launchedeffect

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.translate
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
import kotlinx.coroutines.launch

@Composable
fun LaunchedEffectExample() {
    val shapes = remember { listOf(0, 20, 25, 22, 34, 16).map { Every[it].shape } }
    Row(Modifier.widthIn(max = 460.dp).fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
        repeat(6) { i ->
            val trail = rememberLoop(shapes, { 0.7f }, i * 110L)
            Box(Modifier.weight(1f).aspectRatio(1f).ink(trail, ink(i), scale = { 0.96f }) { trail.steps * 360f })
        }
    }
}

private class Named(val name: String, val shape: RoundedPolygon)

@Composable
private fun rememberLoop(shapes: List<RoundedPolygon>, pace: () -> Float = { 1f }, wait: Long = 0): ShapeTrail {
    val trail = remember { ShapeTrail(shapes[0]) }
    LaunchedEffect(shapes) {
        delay(wait)
        var i = 0
        while (true) {
            val p = pace()
            launch { trail.go(shapes[i++ % shapes.size], spring(0.6f, 200f * p * p, 0.0005f)) }
            delay((650 / p).toLong())
        }
    }
    return trail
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

@Composable
private fun ink(i: Int): Color = with(MaterialTheme.colorScheme) {
    when (i.mod(5)) {
        0 -> primary
        1 -> tertiaryContainer
        2 -> secondary
        3 -> primaryContainer
        else -> tertiary
    }
}

internal val ShapeSpring: AnimationSpec<Float> = spring(0.6f, 200f, 0.0005f)

private val Every: List<Named> by lazy {
    listOf(
        Named("Circle", MaterialShapes.Circle),
        Named("Square", MaterialShapes.Square),
        Named("Slanted", MaterialShapes.Slanted),
        Named("Arch", MaterialShapes.Arch),
        Named("Fan", MaterialShapes.Fan),
        Named("Arrow", MaterialShapes.Arrow),
        Named("SemiCircle", MaterialShapes.SemiCircle),
        Named("Oval", MaterialShapes.Oval),
        Named("Pill", MaterialShapes.Pill),
        Named("Triangle", MaterialShapes.Triangle),
        Named("Diamond", MaterialShapes.Diamond),
        Named("ClamShell", MaterialShapes.ClamShell),
        Named("Pentagon", MaterialShapes.Pentagon),
        Named("Gem", MaterialShapes.Gem),
        Named("Sunny", MaterialShapes.Sunny),
        Named("VerySunny", MaterialShapes.VerySunny),
        Named("Cookie4Sided", MaterialShapes.Cookie4Sided),
        Named("Cookie6Sided", MaterialShapes.Cookie6Sided),
        Named("Cookie7Sided", MaterialShapes.Cookie7Sided),
        Named("Cookie9Sided", MaterialShapes.Cookie9Sided),
        Named("Cookie12Sided", MaterialShapes.Cookie12Sided),
        Named("Ghostish", MaterialShapes.Ghostish),
        Named("Clover4Leaf", MaterialShapes.Clover4Leaf),
        Named("Clover8Leaf", MaterialShapes.Clover8Leaf),
        Named("Burst", MaterialShapes.Burst),
        Named("SoftBurst", MaterialShapes.SoftBurst),
        Named("Boom", MaterialShapes.Boom),
        Named("SoftBoom", MaterialShapes.SoftBoom),
        Named("Flower", MaterialShapes.Flower),
        Named("Puffy", MaterialShapes.Puffy),
        Named("PuffyDiamond", MaterialShapes.PuffyDiamond),
        Named("PixelCircle", MaterialShapes.PixelCircle),
        Named("PixelTriangle", MaterialShapes.PixelTriangle),
        Named("Bun", MaterialShapes.Bun),
        Named("Heart", MaterialShapes.Heart),
    )
}

private val Corner.value: String get() = radius?.let { "${it.value.roundToInt()} dp" } ?: "50%"
