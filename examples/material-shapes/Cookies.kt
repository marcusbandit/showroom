// Cookies, from the Material shapes page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.materialshapes.cookies

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Cubic
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.MutableCubic
import androidx.graphics.shapes.RoundedPolygon
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun CookiesExample() {
    Family(Cookies, Habit.Gear)
}

@Composable
private fun Family(shapes: List<Named>, habit: Habit) {
    val round = rememberRound(16_000)
    Flow(gap = 10.dp) {
        shapes.forEachIndexed { i, shape -> LiveShape(shape, i, 84.dp, ink(i), habit, round) }
    }
}

private class Named(val name: String, val shape: RoundedPolygon)

private enum class Habit { Still, Gear, Sway, Pulse, Hop }

@Composable
private fun rememberRound(millis: Int): State<Float> =
    rememberInfiniteTransition(label = "round").animateFloat(
        0f, 1f, infiniteRepeatable(tween(millis, easing = LinearEasing)), label = "round",
    )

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
private fun LiveShape(
    shape: Named,
    i: Int,
    size: Dp,
    color: Color,
    habit: Habit = Habit.Still,
    round: State<Float>? = null,
    named: Boolean = false,
) {
    val scope = rememberCoroutineScope()
    val trail = remember { ShapeTrail(shape.shape) }
    val twirl = remember { Twirl() }
    val lean = i * 0.17f
    // Gears side by side turn against each other, and a tap pushes each the way it was going.
    val way = if (habit == Habit.Gear && i % 2 == 1) -360f else 360f
    Column(
        Modifier.width(if (named) 88.dp else size).quietClick { twirl.play(scope) }.padding(vertical = if (named) 4.dp else 0.dp),
        Arrangement.spacedBy(6.dp), Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(size)
                .graphicsLayer {
                    val t = round?.value ?: 0f
                    val w = wave(t * 4 + lean)
                    scaleX = 2f - twirl.squeeze
                    scaleY = twirl.squeeze
                    if (habit == Habit.Pulse) {
                        scaleX *= 1f + w * 0.07f
                        scaleY *= 1f + w * 0.07f
                    }
                    if (habit == Habit.Hop) {
                        val up = abs(wave(t * 3 + lean))
                        translationY = (1f - up * 2f) * 7.dp.toPx()
                        scaleY *= 0.92f + up * 0.1f
                        scaleX *= 1.06f - up * 0.08f
                    }
                }
                .ink(trail, color, scale = { 0.94f }) {
                    val t = round?.value ?: 0f
                    twirl.turns * way + when (habit) {
                        Habit.Gear -> t * way
                        Habit.Sway -> wave(t * 3 + lean) * 16f
                        Habit.Pulse -> t * 360f
                        else -> 0f
                    }
                },
        )
        if (named) Tag(shape.name)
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

internal suspend fun Animatable<Float, *>.squash(low: Float = 0.7f) {
    animateTo(low, spring(1f, 2400f))
    animateTo(1f, spring(0.34f, 420f))
}

@Composable
fun Modifier.quietClick(onClick: () -> Unit) = clickable(interactionSource = null, indication = null, onClick = onClick)

private fun wave(at: Float) = sin(at * 2f * PI.toFloat())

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
fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(remember(text) { text.wrappable() }, modifier, color = color, style = MaterialTheme.typography.labelMedium)

fun String.wrappable() = replace(Hump, "\u200B")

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

private fun family(vararg names: String): List<Named> = names.map { n -> Every.first { it.name == n } }

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")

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

private val Cookies by lazy { family("Cookie4Sided", "Cookie6Sided", "Cookie7Sided", "Cookie9Sided", "Cookie12Sided") }

private val Corner.value: String get() = radius?.let { "${it.value.roundToInt()} dp" } ?: "50%"
