// MaterialTheme.shapes, from the Corner scale page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.cornerscale.materialthemeshapes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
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
fun MaterialThemeShapesExample() {
    Flow(gap = 14.dp) { corners().forEachIndexed { i, c -> CornerBlock(c, ink(i)) } }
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
private fun corners(): List<Corner> {
    val density = LocalDensity.current
    val s = MaterialTheme.shapes
    return remember(s, density) {
        fun named(name: String, shape: CornerBasedShape) =
            Corner(name, shape, with(density) { shape.topStart.toPx(Size(4000f, 4000f), this).toDp() })
        listOf(
            Corner("none", s.none, 0.dp),
            named("extraSmall", s.extraSmall),
            named("small", s.small),
            named("medium", s.medium),
            named("large", s.large),
            named("largeIncreased", s.largeIncreased),
            named("extraLarge", s.extraLarge),
            named("extraLargeIncreased", s.extraLargeIncreased),
            named("extraExtraLarge", s.extraExtraLarge),
            Corner("full", s.full, null),
        )
    }
}

private class Corner(val name: String, val shape: Shape, val radius: Dp?)

@Composable
private fun CornerBlock(corner: Corner, color: Color) {
    val touch = remember { MutableInteractionSource() }
    val pressed by touch.collectIsPressedAsState()
    val rest = corner.radius ?: 44.dp
    val radius by animateDpAsState(
        if (pressed) (if (rest > 24.dp) 4.dp else 44.dp) else rest,
        MaterialTheme.motionScheme.fastSpatialSpec(), label = "corner",
    )
    // A quick tap never counts as pressed in something that scrolls, so it is shown for a while after it.
    var taps by remember { mutableIntStateOf(0) }
    var tapped by remember { mutableStateOf(false) }
    LaunchedEffect(taps) {
        if (taps == 0) return@LaunchedEffect
        tapped = true
        delay(1000)
        tapped = false
    }
    val shown = pressed || tapped
    val value by animateFloatAsState(if (shown) 1f else 0f, tween(if (shown) 80 else 500), label = "value")
    Column(Modifier.width(134.dp), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
        Box(
            Modifier.fillMaxWidth().height(88.dp).clip(RoundedCornerShape(radius.coerceAtLeast(0.dp)))
                .background(color).clickable(touch, ripple()) { taps++ },
            Alignment.Center,
        ) { Tag(corner.value, Modifier.graphicsLayer { alpha = value }, contentColorFor(color)) }
        Tag(corner.name)
    }
}

@Composable
fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(remember(text) { text.wrappable() }, modifier, color = color, style = MaterialTheme.typography.labelMedium)

fun String.wrappable() = replace(Hump, "\u200B")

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

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")

internal val ShapeSpring: AnimationSpec<Float> = spring(0.6f, 200f, 0.0005f)

private val Corner.value: String get() = radius?.let { "${it.value.roundToInt()} dp" } ?: "50%"
