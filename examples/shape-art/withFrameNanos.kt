// withFrameNanos, from the Shape art page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.shapeart.withframenanos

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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Cubic
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.MutableCubic
import androidx.graphics.shapes.RoundedPolygon
import com.marcusrosado.showroom.R
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.random.Random
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun WithFrameNanosExample() {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // The shapes grow with the water, so it is as full on a tablet as on a phone.
        val grow = sqrt(maxWidth / 380.dp * (maxHeight / 480.dp)).coerceIn(0.7f, 1.6f)
        FloatingShapes(
            listOf(116.dp, 72.dp, 92.dp, 48.dp, 104.dp, 60.dp, 84.dp, 40.dp, 88.dp, 54.dp, 66.dp, 36.dp).map { it * grow },
            setOf(0, 2, 4, 6, 8), 5, Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun FloatingShapes(sizes: List<Dp>, photos: Set<Int>, seed: Int, modifier: Modifier, live: Boolean = true) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val pond = remember { Pond(sizes.size, seed) }
    val trails = remember { sizes.indices.map { ShapeTrail(Masks[(it * 5 + seed).mod(Masks.size)].shape) } }
    val squash = remember { sizes.indices.map { Animatable(1f) } }
    val calm = with(density) { (if (live) 26.dp else 16.dp).toPx() }
    LaunchedEffect(pond) {
        var last = 0L
        while (true) withFrameNanos { t ->
            if (last != 0L) pond.step((t - last) / 1e9f, calm)
            last = t
            pond.frame = t
        }
    }
    val touch = if (!live) Modifier else Modifier.pointerInput(pond) {
        awaitEachGesture {
            val down = awaitFirstDown()
            val i = pond.hit(down.position)
            if (i < 0) return@awaitEachGesture
            down.consume()
            pond.finger = down.position
            pond.held = i
            scope.launch { squash[i].animateTo(1.14f, spring(0.4f, 500f)) }
            var way = 0f
            drag(down.id) {
                way += (it.position - it.previousPosition).getDistance()
                pond.finger = it.position
                it.consume()
            }
            pond.held = -1
            scope.launch { squash[i].animateTo(1f, spring(0.35f, 400f)) }
            if (way < viewConfiguration.touchSlop) {
                scope.launch { trails[i].go(Masks[Random.nextInt(Masks.size)].shape) }
            }
        }
    }
    Box(
        modifier.clipToBounds().onSizeChanged { box ->
            pond.fill(Size(box.width.toFloat(), box.height.toFloat()), calm) { with(density) { sizes[it].toPx() / 2 } }
        }.then(touch),
    ) {
        sizes.forEachIndexed { i, size ->
            val turn = { if (pond.frame < 0) 0f else pond.angle[i] }
            val body = Modifier.size(size).graphicsLayer {
                if (pond.frame < 0) return@graphicsLayer
                translationX = pond.x[i] - pond.radius[i]
                translationY = pond.y[i] - pond.radius[i]
                scaleX = squash[i].value
                scaleY = squash[i].value
            }
            if (i in photos) PersonPhoto(i, body.cut(trails[i], turn = turn), zoom = 0.6f)
            else Box(body.ink(trails[i], ink(i), turn = turn))
        }
    }
}

@Stable
private class Pond(val count: Int, seed: Int) {
    private val random = Random(seed)
    val radius = FloatArray(count)
    val x = FloatArray(count)
    val y = FloatArray(count)
    val angle = FloatArray(count)
    private val vx = FloatArray(count)
    private val vy = FloatArray(count)
    private val spin = FloatArray(count) { (random.nextFloat() - 0.5f) * 60f }
    private var width = 0f
    private var height = 0f
    var held = -1
    var finger = Offset.Zero
    var frame by mutableLongStateOf(0L)

    fun fill(size: Size, calm: Float, reach: (Int) -> Float) {
        if (size.width == 0f || size.width == width && size.height == height) return
        val first = width == 0f
        for (i in 0 until count) {
            radius[i] = reach(i)
            x[i] = if (first) random.nextFloat() * size.width else x[i] / width * size.width
            y[i] = if (first) random.nextFloat() * size.height else y[i] / height * size.height
            if (first) { vx[i] = (random.nextFloat() - 0.5f) * calm * 2; vy[i] = (random.nextFloat() - 0.5f) * calm * 2 }
        }
        width = size.width
        height = size.height
        repeat(60) { part() }
    }

    fun hit(at: Offset): Int = (count - 1 downTo 0).firstOrNull { hypot(x[it] - at.x, y[it] - at.y) < radius[it] } ?: -1

    fun step(seconds: Float, calm: Float) {
        if (width == 0f) return
        val dt = seconds.coerceAtMost(0.04f)
        for (i in 0 until count) {
            if (i == held) {
                vx[i] = (finger.x - x[i]) * 14f
                vy[i] = (finger.y - y[i]) * 14f
            } else {
                // Thrown ones slow down to a drift, and none ever quite stops.
                val v = hypot(vx[i], vy[i]).coerceAtLeast(0.01f)
                val keep = 1f + ((calm / v).coerceAtMost(1.5f) - 1f) * dt * 1.1f
                vx[i] = vx[i] * keep
                vy[i] = vy[i] * keep
            }
            x[i] += vx[i] * dt
            y[i] += vy[i] * dt
            angle[i] += spin[i] * dt
            spin[i] += (spin[i].coerceIn(-28f, 28f) - spin[i]) * dt
            if (x[i] < radius[i] && vx[i] < 0 || x[i] > width - radius[i] && vx[i] > 0) { spin[i] += vy[i] * 0.1f; vx[i] *= -0.85f }
            if (y[i] < radius[i] && vy[i] < 0 || y[i] > height - radius[i] && vy[i] > 0) { spin[i] -= vx[i] * 0.1f; vy[i] *= -0.85f }
        }
        part()
    }

    private fun part() {
        for (i in 0 until count) for (j in i + 1 until count) {
            val dx = x[j] - x[i]
            val dy = y[j] - y[i]
            val d = hypot(dx, dy).coerceAtLeast(0.01f)
            val over = radius[i] + radius[j] - d
            if (over <= 0) continue
            val nx = dx / d
            val ny = dy / d
            val mi = if (i == held) 1e6f else radius[i] * radius[i]
            val mj = if (j == held) 1e6f else radius[j] * radius[j]
            val share = mj / (mi + mj)
            x[i] -= nx * over * share * 0.5f
            y[i] -= ny * over * share * 0.5f
            x[j] += nx * over * (1 - share) * 0.5f
            y[j] += ny * over * (1 - share) * 0.5f
            val closing = (vx[j] - vx[i]) * nx + (vy[j] - vy[i]) * ny
            if (closing >= 0) continue
            val push = -1.8f * closing
            vx[i] -= nx * push * share
            vy[i] -= ny * push * share
            vx[j] += nx * push * (1 - share)
            vy[j] += ny * push * (1 - share)
            spin[i] += closing * 0.08f
            spin[j] -= closing * 0.08f
        }
        for (i in 0 until count) {
            x[i] = x[i].coerceIn(radius[i], maxOf(radius[i], width - radius[i]))
            y[i] = y[i].coerceIn(radius[i], maxOf(radius[i], height - radius[i]))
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

private fun family(vararg names: String): List<Named> = names.map { n -> Every.first { it.name == n } }

private class Named(val name: String, val shape: RoundedPolygon)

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

private val Masks by lazy {
    family(
        "Cookie9Sided", "Clover4Leaf", "SoftBurst", "Arch", "Flower", "Pentagon", "Sunny", "Pill",
        "Cookie4Sided", "Gem", "Heart", "PuffyDiamond", "Clover8Leaf", "Cookie6Sided", "SoftBoom", "Circle",
    )
}

private val Corner.value: String get() = radius?.let { "${it.value.roundToInt()} dp" } ?: "50%"
