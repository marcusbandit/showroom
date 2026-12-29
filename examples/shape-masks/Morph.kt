// Morph, from the Shape masks page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.shapemasks.morph

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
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
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun MorphExample() {
    HeroMask()
}

@Composable
private fun HeroMask() {
    val scope = rememberCoroutineScope()
    var i by remember { mutableIntStateOf(0) }
    val front = remember { ShapeTrail(Masks[0].shape) }
    val back = remember { ShapeTrail(Masks[0].shape) }
    val zoom = remember { Animatable(1f) }
    val round = rememberRound(24_000)
    val behind = MaterialTheme.colorScheme.primaryContainer
    Box(
        Modifier.widthIn(max = 380.dp).fillMaxWidth().aspectRatio(1f).quietClick {
            i++
            val to = Masks[i.mod(Masks.size)].shape
            scope.launch { front.go(to) }
            // The one behind is heavier, so it arrives late and shows around the edges.
            scope.launch { back.go(to, spring(0.5f, 70f, 0.0005f)) }
            scope.launch { zoom.animateTo(1.16f, spring(1f, 900f)); zoom.animateTo(1f, spring(0.5f, 120f)) }
        },
    ) {
        Box(Modifier.fillMaxSize().ink(back, behind, scale = { 0.98f }) { 14f + wave(round.value) * 10f })
        Box(Modifier.fillMaxSize().cut(front, scale = { 0.88f })) {
            PersonPhoto(
                0, Modifier.fillMaxSize().graphicsLayer { scaleX = zoom.value; scaleY = zoom.value },
                zoom = 0.35f, contentDescription = Sample.people[0].name,
            )
        }
    }
}

data class Person(val name: String, val note: String)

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
private fun rememberRound(millis: Int): State<Float> =
    rememberInfiniteTransition(label = "round").animateFloat(
        0f, 1f, infiniteRepeatable(tween(millis, easing = LinearEasing)), label = "round",
    )

@Composable
fun Modifier.quietClick(onClick: () -> Unit) = clickable(interactionSource = null, indication = null, onClick = onClick)

internal fun Modifier.ink(
    trail: ShapeTrail,
    color: Color,
    scale: () -> Float = { 1f },
    turn: () -> Float = { 0f },
): Modifier = drawWithCache {
    val shape = ShapePath()
    onDrawBehind { drawPath(trail.load(shape).fit(size, scale(), turn()), color) }
}

private fun wave(at: Float) = sin(at * 2f * PI.toFloat())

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

object Sample {
    val people: List<Person> = listOf(
        Person("Emma", "555 0104"),
        Person("David", "555 0112"),
        Person("Clara", "555 0119"),
        Person("Sam", "555 0123"),
        Person("Hannah", "555 0136"),
        Person("Ben", "555 0141"),
        Person("Julia", "555 0148"),
        Person("Mark", "555 0152"),
        Person("Nina", "555 0159"),
        Person("Alex", "555 0164"),
        Person("Laura", "555 0171"),
        Person("Tom", "555 0178"),
        Person("Grace", "555 0183"),
        Person("Owen", "555 0189"),
        Person("Kate", "555 0192"),
        Person("Paul", "555 0197")
    )
}
