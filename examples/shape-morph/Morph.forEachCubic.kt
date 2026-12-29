// Morph.forEachCubic, from the Shape morph page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.shapemorph.morphforeachcubic

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Cubic
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.MutableCubic
import androidx.graphics.shapes.RoundedPolygon
import kotlin.math.roundToInt

@Composable
fun MorphForEachCubicExample() {
    Cubics()
}

@Composable
private fun Cubics() {
    var pair by remember { mutableIntStateOf(0) }
    val pairs = remember { listOf(16 to 25, 34 to 22, 5 to 28, 12 to 14).map { (a, b) -> Morph(Every[a].shape, Every[b].shape) } }
    val morph = pairs[pair % pairs.size]
    val progress = rememberInfiniteTransition(label = "cubics")
        .animateFloat(0f, 1f, infiniteRepeatable(tween(2600), RepeatMode.Reverse), label = "cubics")
    val c = MaterialTheme.colorScheme
    Box(
        Modifier.size(260.dp).quietClick { pair++ }.drawWithCache {
            val shape = ShapePath()
            val cubic = MutableCubic()
            val side = size.minDimension * 0.8f
            val edge = (size.minDimension - side) / 2
            val dot = 4.dp.toPx()
            val small = 2.5.dp.toPx()
            val line = 1.dp.toPx()
            fun at(x: Float, y: Float) = Offset(edge + x * side, edge + y * side)
            onDrawBehind {
                drawPath(shape.load(morph, progress.value).fit(size, 0.8f), c.primaryContainer)
                morph.forEachCubic(progress.value, cubic) {
                    val from = at(it.anchor0X, it.anchor0Y)
                    val to = at(it.anchor1X, it.anchor1Y)
                    val pullFrom = at(it.control0X, it.control0Y)
                    val pullTo = at(it.control1X, it.control1Y)
                    drawLine(c.tertiary, from, pullFrom, line)
                    drawLine(c.tertiary, to, pullTo, line)
                    drawCircle(c.tertiary, small, pullFrom)
                    drawCircle(c.tertiary, small, pullTo)
                    drawCircle(c.primary, dot, from)
                }
            }
        },
    )
}

private class Named(val name: String, val shape: RoundedPolygon)

@Composable
fun Modifier.quietClick(onClick: () -> Unit) = clickable(interactionSource = null, indication = null, onClick = onClick)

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
