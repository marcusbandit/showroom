// RoundedCornerShape, from the Corner scale page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.cornerscale.roundedcornershape

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.graphics.shapes.Cubic
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.MutableCubic
import androidx.graphics.shapes.RoundedPolygon
import com.marcusrosado.showroom.R
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun RoundedCornerShapeExample() {
    Flow {
        UnevenBlock(listOf(28.dp, 28.dp, 28.dp, 4.dp), ink(0))
        UnevenBlock(listOf(48.dp, 4.dp, 48.dp, 4.dp), ink(1))
        UnevenBlock(listOf(32.dp, 32.dp, 0.dp, 0.dp), ink(2))
        UnevenBlock(listOf(48.dp, 0.dp, 0.dp, 0.dp), ink(3))
        UnevenBlock(listOf(48.dp, 24.dp, 12.dp, 4.dp), ink(4))
        UnevenBlock(listOf(40.dp, 8.dp, 40.dp, 40.dp), ink(1)) { PersonPhoto(6, Modifier.fillMaxSize(), zoom = 0.3f) }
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
private fun UnevenBlock(sizes: List<Dp>, color: Color, cut: Boolean = false, content: @Composable BoxScope.() -> Unit = {}) {
    val scope = rememberCoroutineScope()
    val twirl = remember { Twirl() }
    Box(
        Modifier.size(120.dp, 96.dp)
            .graphicsLayer {
                scaleX = twirl.squeeze
                scaleY = twirl.squeeze
                val gone = twirl.turns * 4
                val whole = floor(gone)
                fun corner(i: Int): Dp {
                    val from = i - whole.toInt()
                    return lerp(sizes[from.mod(4)], sizes[(from - 1).mod(4)], gone - whole)
                }
                shape = if (cut) CutCornerShape(corner(0), corner(1), corner(2), corner(3))
                else RoundedCornerShape(corner(0), corner(1), corner(2), corner(3))
                clip = true
            }
            .background(color).clickable { twirl.play(scope, 0.88f) },
        Alignment.Center, content = content,
    )
}

@Stable
private class Twirl {
    private val spin = Animatable(0f)
    private val squash = Animatable(1f)
    private var goal = 0

    /** Turns made so far, a whole number at rest. */
    val turns: Float get() = spin.value

    /** 1 at rest. A round shape shows the tap by this alone. */
    val squeeze: Float get() = squash.value

    fun play(scope: CoroutineScope, low: Float = 0.7f) {
        goal++
        scope.launch { spin.animateTo(goal.toFloat(), spring(0.65f, 160f, 0.0005f)) }
        scope.launch { squash.squash(low) }
    }
}

private class Corner(val name: String, val shape: Shape, val radius: Dp?)

internal suspend fun Animatable<Float, *>.squash(low: Float = 0.7f) {
    animateTo(low, spring(1f, 2400f))
    animateTo(1f, spring(0.34f, 420f))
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
private fun ink(i: Int): Color = with(MaterialTheme.colorScheme) {
    when (i.mod(5)) {
        0 -> primary
        1 -> tertiaryContainer
        2 -> secondary
        3 -> primaryContainer
        else -> tertiary
    }
}

@Composable
fun PersonPhoto(index: Int, modifier: Modifier = Modifier, zoom: Float = 0f, contentDescription: String? = null) =
    Nobody(index, modifier, contentDescription)

@Composable
private fun Nobody(index: Int, modifier: Modifier, contentDescription: String?) {
    val c = MaterialTheme.colorScheme
    val (back, front) = when (index.mod(4)) {
        0 -> c.primaryContainer to c.onPrimaryContainer
        1 -> c.tertiaryContainer to c.onTertiaryContainer
        2 -> c.secondaryContainer to c.onSecondaryContainer
        else -> c.primaryFixedDim to c.onPrimaryFixedVariant
    }
    Box(modifier.background(back).clipToBounds(), contentAlignment = Alignment.Center) {
        Icon(
            painterResource(R.drawable.sym_person_fill), contentDescription,
            Modifier.fillMaxSize(0.6f), tint = front.copy(alpha = 0.7f),
        )
    }
}

internal val ShapeSpring: AnimationSpec<Float> = spring(0.6f, 200f, 0.0005f)

private val Corner.value: String get() = radius?.let { "${it.value.roundToInt()} dp" } ?: "50%"
