// collectIsPressedAsState, from the Shape press page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.shapepress.collectispressedasstate

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Cubic
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.MutableCubic
import androidx.graphics.shapes.RoundedPolygon
import com.marcusrosado.showroom.R
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first

@Composable
fun CollectIsPressedAsStateExample() {
    Flow(gap = 12.dp) {
        PressShape(MaterialShapes.Circle, MaterialShapes.Cookie9Sided, R.drawable.sym_favorite, R.drawable.sym_favorite_fill, "Favorite", ink(0))
        PressShape(MaterialShapes.Square, MaterialShapes.Clover4Leaf, R.drawable.sym_star, R.drawable.sym_star_fill, "Star", ink(1))
        PressShape(MaterialShapes.Cookie4Sided, MaterialShapes.Circle, R.drawable.sym_bookmark, R.drawable.sym_bookmark_fill, "Bookmark", ink(4))
        PressShape(MaterialShapes.Pill, MaterialShapes.SoftBurst, R.drawable.sym_notifications, R.drawable.sym_notifications_fill, "Notify", ink(3))
    }
}

@Composable
fun Flow(
    modifier: Modifier = Modifier,
    gap: Dp = 12.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable FlowRowScope.() -> Unit,
) = FlowRow(
    modifier,
    horizontalArrangement = Arrangement.spacedBy(gap, align),
    verticalArrangement = Arrangement.spacedBy(gap),
    itemVerticalAlignment = Alignment.CenterVertically,
    content = content,
)

@Composable
private fun PressShape(from: RoundedPolygon, to: RoundedPolygon, icon: Int, iconFill: Int, name: String, color: Color) {
    val touch = remember { MutableInteractionSource() }
    val pressed by touch.collectIsPressedAsState()
    var on by remember { mutableStateOf(false) }
    val press = animateFloatAsState(if (pressed) 1f else 0f, spring(0.4f, 600f), label = "press")
    val turned = animateFloatAsState(if (on) 1f else 0f, spring(0.55f, 180f, 0.0005f), label = "turn")
    val morph = remember { Morph(from, to) }
    Box(
        Modifier.size(104.dp).clickable(touch, null) { on = !on }
            .graphicsLayer { val s = 1f + press.value * 0.14f; scaleX = s; scaleY = s }
            .drawWithCache {
                val shape = ShapePath()
                onDrawBehind {
                    drawPath(shape.load(morph, press.value).fit(size, 0.86f, press.value * 30f + turned.value * 180f), color)
                }
            },
        Alignment.Center,
    ) { Sym(if (on) iconFill else icon, Modifier.size(36.dp), name, contentColorFor(color)) }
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

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

internal fun Modifier.ink(
    trail: ShapeTrail,
    color: Color,
    scale: () -> Float = { 1f },
    turn: () -> Float = { 0f },
): Modifier = drawWithCache {
    val shape = ShapePath()
    onDrawBehind { drawPath(trail.load(shape).fit(size, scale(), turn()), color) }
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

private val Corner.value: String get() = radius?.let { "${it.value.roundToInt()} dp" } ?: "50%"
