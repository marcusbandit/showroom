// spring, from the Spring page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.spring.spring

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Cubic
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.MutableCubic
import androidx.graphics.shapes.RoundedPolygon
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun SpringExample() {
    SpringLab()
}

@Composable
private fun SpringLab() {
    var damping by remember { mutableFloatStateOf(0.35f) }
    // The slider runs over the logarithm, since stiffness is felt in ratios.
    var stiff by remember { mutableFloatStateOf(ln(200f)) }
    val stiffness = exp(stiff)
    val scope = rememberCoroutineScope()
    val clock = remember { Animatable(1f) }
    val seconds = 1.6f
    val c = MaterialTheme.colorScheme
    fun play() {
        scope.launch {
            clock.snapTo(0f)
            clock.animateTo(1f, tween((seconds * 1000).toInt(), easing = LinearEasing))
        }
    }
    LaunchedEffect(damping, stiffness) {
        delay(140)
        play()
    }
    Stack(Modifier.widthIn(max = 560.dp).fillMaxWidth(), gap = 16.dp) {
        Box(
            Modifier.fillMaxWidth().height(210.dp).quietClick { play() }.drawWithCache {
                val spec = FloatSpringSpec(damping, stiffness)
                fun value(t: Float) = spec.getValueFromNanos((t * seconds * 1e9f).toLong(), 0f, 1f, 0f)
                val shape = ShapePath()
                val cookie = ShapeTrail(MaterialShapes.Cookie9Sided)
                val side = 44.dp.toPx()
                val right = size.width - side - 12.dp.toPx()
                val low = size.height - side * 0.6f
                val high = size.height * 0.36f
                fun y(v: Float) = low + (high - low) * v
                val curve = Path().apply {
                    moveTo(0f, y(0f))
                    for (i in 1..220) lineTo(right * i / 220f, y(value(i / 220f)))
                }
                val under = Path().apply {
                    addPath(curve)
                    lineTo(right, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                val line = Stroke(4.dp.toPx(), cap = StrokeCap.Round)
                onDrawBehind {
                    val t = clock.value
                    val v = value(t)
                    drawPath(under, c.primaryContainer.copy(alpha = 0.45f))
                    drawLine(c.outlineVariant, Offset(0f, y(1f)), Offset(size.width, y(1f)), 1.dp.toPx())
                    drawPath(curve, c.primary, style = line)
                    drawLine(c.tertiary, Offset(right * t, y(v)), Offset(size.width - side / 2, y(v)), 2.dp.toPx())
                    drawCircle(c.tertiary, 7.dp.toPx(), Offset(right * t, y(v)))
                    drawContext.transform.translate(size.width - side, y(v) - side / 2)
                    drawPath(cookie.load(shape).fit(Size(side, side), 1f, v * 180f), c.tertiary)
                    drawContext.transform.translate(side - size.width, side / 2 - y(v))
                }
            },
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Tag("Damping", Modifier.width(76.dp))
            Slider(damping, { damping = it }, Modifier.weight(1f), valueRange = 0.08f..1.2f)
            Tag("${(damping * 100).roundToInt() / 100f}", Modifier.padding(start = 12.dp).width(40.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Tag("Stiffness", Modifier.width(76.dp))
            Slider(stiff, { stiff = it }, Modifier.weight(1f), valueRange = ln(50f)..ln(4000f))
            Tag("${stiffness.roundToInt()}", Modifier.padding(start = 12.dp).width(40.dp))
        }
        Flow(gap = 8.dp) {
            listOf(
                Triple("Bouncy", Spring.DampingRatioHighBouncy, Spring.StiffnessMediumLow),
                Triple("Soft", Spring.DampingRatioMediumBouncy, Spring.StiffnessLow),
                Triple("Snappy", Spring.DampingRatioLowBouncy, Spring.StiffnessMedium),
                Triple("Calm", Spring.DampingRatioNoBouncy, Spring.StiffnessLow),
            ).forEach { (name, d, s) ->
                SuggestionChip({ damping = d; stiff = ln(s) }, { Text(name) })
            }
        }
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

@Composable
fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(remember(text) { text.wrappable() }, modifier, color = color, style = MaterialTheme.typography.labelMedium)

fun String.wrappable() = replace(Hump, "\u200B")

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

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")

internal val ShapeSpring: AnimationSpec<Float> = spring(0.6f, 200f, 0.0005f)

private val Corner.value: String get() = radius?.let { "${it.value.roundToInt()} dp" } ?: "50%"
