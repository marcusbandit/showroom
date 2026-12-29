// Animatable, from the Shape press page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.shapepress.animatable

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.VectorConverter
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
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
import kotlin.math.atan2
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun AnimatableExample() {
    TetheredShape()
}

@Composable
private fun TetheredShape() {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val place = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val trail = remember { ShapeTrail(MaterialShapes.Cookie9Sided) }
    var far by remember { mutableStateOf(false) }
    val ghost = MaterialTheme.colorScheme.surfaceContainerHighest
    val line = MaterialTheme.colorScheme.primaryContainer
    Box(Modifier.fillMaxWidth().height(300.dp), Alignment.Center) {
        Box(
            Modifier.size(132.dp).drawBehind {
                drawCircle(ghost, size.minDimension * 0.32f)
                drawLine(line, center, center + place.value, 18.dp.toPx(), StrokeCap.Round)
            },
        )
        PersonPhoto(
            4,
            Modifier.graphicsLayer { translationX = place.value.x; translationY = place.value.y }
                .size(132.dp)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        down.consume()
                        var goal = place.value
                        drag(down.id) { change ->
                            goal += change.position - change.previousPosition
                            change.consume()
                            // Harder to pull the further it goes, like a rubber band.
                            val reach = 140.dp.toPx()
                            val d = goal.getDistance()
                            val to = if (d == 0f) goal else goal / d * (reach * (1f - 1f / (d / reach + 1f)))
                            scope.launch { place.snapTo(to) }
                            val now = to.getDistance() > 64.dp.toPx()
                            if (now != far) {
                                far = now
                                haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                                scope.launch { trail.go(if (now) MaterialShapes.Circle else MaterialShapes.Cookie9Sided) }
                            }
                        }
                        if (far) scope.launch { trail.go(MaterialShapes.Cookie9Sided) }
                        far = false
                        scope.launch { place.animateTo(Offset.Zero, spring(0.28f, 260f)) }
                    }
                }
                .stretch { place.value }
                .cut(trail),
            zoom = 0.6f,
            contentDescription = Sample.people[4].name,
        )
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

private fun Modifier.stretch(pull: () -> Offset): Modifier = drawWithContent {
    val p = pull()
    val much = (p.getDistance() / (size.minDimension * 2.4f)).coerceIn(0f, 0.45f)
    val lean = atan2(p.y, p.x) * 180f / PI.toFloat()
    withTransform({
        rotate(lean, center)
        scale(1f + much, 1f / (1f + much), center)
        rotate(-lean, center)
    }) { this@drawWithContent.drawContent() }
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
