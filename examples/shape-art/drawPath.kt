// drawPath, from the Shape art page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.shapeart.drawpath

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Cubic
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.MutableCubic
import androidx.graphics.shapes.RoundedPolygon
import com.marcusrosado.showroom.R
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun DrawPathExample() {
    Kaleidoscope()
}

@Composable
private fun Kaleidoscope() {
    val scope = rememberCoroutineScope()
    val rings = remember {
        listOf(
            MaterialShapes.Cookie12Sided, MaterialShapes.Clover8Leaf, MaterialShapes.SoftBurst,
            MaterialShapes.Cookie7Sided, MaterialShapes.Flower, MaterialShapes.Cookie4Sided,
        ).map { ShapeTrail(it) }
    }
    val springs = remember { Springs(rings.size) }
    var frame by remember { mutableLongStateOf(0L) }
    val goal = remember { FloatArray(2) }
    var turns by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        var last = 0L
        while (true) withFrameNanos { t ->
            val dt = if (last == 0L) 0f else ((t - last) / 1e9f).coerceAtMost(0.04f)
            last = t
            // goal[1] is the speed the finger left behind. It fades to a slow idle turn.
            goal[1] += (10f - goal[1]) * dt * 1.2f
            goal[0] += goal[1] * dt
            springs.step(dt, 0.42f, { 160f / (1f + it * 0.9f) }) { goal[0] }
            frame = t
        }
    }
    val c = MaterialTheme.colorScheme
    val colors = listOf(c.primaryContainer, c.primary, c.tertiaryContainer, c.tertiary, c.secondaryContainer)
    Box(
        Modifier.fillMaxSize()
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    val middle = Offset(size.width / 2f, size.height / 2f)
                    fun angle(p: Offset) = atan2(p.y - middle.y, p.x - middle.x) * 180f / PI.toFloat()
                    var way = 0f
                    drag(down.id) {
                        val by = (angle(it.position) - angle(it.previousPosition) + 540f).mod(360f) - 180f
                        val seconds = (it.uptimeMillis - it.previousUptimeMillis).coerceAtLeast(1) / 1000f
                        way += (it.position - it.previousPosition).getDistance()
                        goal[0] += by
                        goal[1] = (goal[1] * 0.6f + by / seconds * 0.4f).coerceIn(-1400f, 1400f)
                        it.consume()
                    }
                    if (way < viewConfiguration.touchSlop) {
                        turns++
                        rings.forEachIndexed { i, ring ->
                            scope.launch { delay(i * 55L); ring.go(Masks[(turns * 3 + i * 2).mod(Masks.size)].shape) }
                        }
                    }
                }
            },
        Alignment.Center,
    ) {
        Box(Modifier.padding(16.dp).widthIn(max = 640.dp).aspectRatio(1f), Alignment.Center) {
            rings.forEachIndexed { i, ring ->
                val turn = { if (frame < 0) 0f else springs.at[i] * if (i % 2 == 0) 1f else -1f }
                val size = Modifier.fillMaxSize(1f - i * 0.15f)
                if (i < colors.size) Box(size.ink(ring, colors[i], scale = { 0.98f }, turn = turn))
                else PersonPhoto(9, Modifier.fillMaxSize(0.3f).cut(ring, turn = turn), zoom = 0.7f)
            }
        }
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

private fun family(vararg names: String): List<Named> = names.map { n -> Every.first { it.name == n } }

private class Named(val name: String, val shape: RoundedPolygon)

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

internal fun Modifier.cut(
    trail: ShapeTrail,
    scale: () -> Float = { 1f },
    turn: () -> Float = { 0f },
): Modifier = drawWithCache {
    val shape = ShapePath()
    onDrawWithContent {
        clipPath(trail.load(shape).fit(size, scale(), turn())) { this@onDrawWithContent.drawContent() }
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

private val Masks by lazy {
    family(
        "Cookie9Sided", "Clover4Leaf", "SoftBurst", "Arch", "Flower", "Pentagon", "Sunny", "Pill",
        "Cookie4Sided", "Gem", "Heart", "PuffyDiamond", "Clover8Leaf", "Cookie6Sided", "SoftBoom", "Circle",
    )
}

private val Corner.value: String get() = radius?.let { "${it.value.roundToInt()} dp" } ?: "50%"
