// animateFloatAsState, from the Shape art page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.shapeart.animatefloatasstate

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.zIndex
import androidx.graphics.shapes.Cubic
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.MutableCubic
import androidx.graphics.shapes.RoundedPolygon
import com.marcusrosado.showroom.R
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun AnimateFloatAsStateExample() {
    Collage()
}

@Composable
private fun Collage() {
    val scope = rememberCoroutineScope()
    // Which slot each picture is in. The last two are plain shapes and stay where they are.
    val slotOf = remember { mutableStateListOf(0, 1, 2, 3, 4) }
    val trails = remember { Slots.indices.map { ShapeTrail(Masks[it].shape) } }
    var round by remember { mutableIntStateOf(0) }
    fun reshape() {
        round++
        trails.forEachIndexed { i, t ->
            scope.launch { delay(i * 45L); t.go(Masks[(i + round * 5).mod(Masks.size)].shape) }
        }
    }
    BoxWithConstraints(Modifier.widthIn(max = 480.dp).fillMaxWidth().aspectRatio(1f)) {
        val side = maxWidth
        for (i in Slots.indices) {
            val slot = Slots[if (i < 5) slotOf[i] else i]
            val spec = spring<Float>(0.62f, 150f - i * 12f, 0.0005f)
            val x = animateFloatAsState(slot.x, spec, label = "x")
            val y = animateFloatAsState(slot.y, spec, label = "y")
            val s = animateFloatAsState(slot.size, spec, label = "size")
            val full = Slots[0].size
            val place = Modifier.zIndex(if (slot === Slots[0]) 0f else 1f).size(side * full).graphicsLayer {
                translationX = side.toPx() * (x.value - full / 2)
                translationY = side.toPx() * (y.value - full / 2)
                scaleX = s.value / full
                scaleY = s.value / full
            }
            if (i < 5) {
                PersonPhoto(
                    i + 2,
                    place.cut(trails[i]) { trails[i].steps * 360f }.quietClick {
                        val mine = slotOf[i]
                        if (mine == 0) {
                            for (k in slotOf.indices) slotOf[k] = (slotOf[k] + 1) % slotOf.size
                        } else {
                            slotOf[slotOf.indexOf(0)] = mine
                            slotOf[i] = 0
                        }
                        reshape()
                    },
                    zoom = 0.45f, contentDescription = Sample.people[i + 2].name,
                )
            } else {
                Box(place.ink(trails[i], ink(i)) { trails[i].steps * 360f })
            }
        }
    }
}

data class Person(val name: String, val note: String)

private class Slot(val x: Float, val y: Float, val size: Float)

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

private val Slots = listOf(
    Slot(0.31f, 0.31f, 0.58f), Slot(0.79f, 0.22f, 0.38f), Slot(0.81f, 0.62f, 0.36f),
    Slot(0.49f, 0.78f, 0.38f), Slot(0.17f, 0.77f, 0.3f), Slot(0.8f, 0.92f, 0.14f), Slot(0.57f, 0.06f, 0.11f),
)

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
