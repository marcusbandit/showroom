// onDoubleTap, from the Gestures page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.gestures.ondoubletap

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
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
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun OnDoubleTapExample() {
    DoubleTapHeart()
}

@Composable
private fun DoubleTapHeart() {
    val haptics = LocalHapticFeedback.current
    var liked by remember { mutableStateOf(false) }
    var burst by remember { mutableIntStateOf(0) }
    var spot by remember { mutableStateOf(Offset.Zero) }
    val grow = remember { Animatable(0f) }
    val gone = remember { Animatable(1f) }
    val bits = remember { Animatable(1f) }
    val c = MaterialTheme.colorScheme
    LaunchedEffect(burst) {
        if (burst == 0) return@LaunchedEffect
        gone.snapTo(0f)
        grow.snapTo(0f)
        launch { bits.snapTo(0f); bits.animateTo(1f, tween(700, easing = EaseOutCubic)) }
        grow.animateTo(1f, spring(0.38f, 420f))
        gone.animateTo(1f, tween(260))
    }
    Box(
        Modifier.size(280.dp).clip(RoundedCornerShape(36.dp)).pointerInput(Unit) {
            detectTapGestures(onDoubleTap = {
                spot = it
                liked = true
                burst++
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            })
        },
    ) {
        PersonPhoto(15, Modifier.fillMaxSize(), zoom = 0.2f, contentDescription = name(15))
        Box(
            Modifier.fillMaxSize().drawWithCache {
                val heart = ShapePath()
                val shape = ShapeTrail(MaterialShapes.Heart)
                val side = 120.dp.toPx()
                fun DrawScope.heart(at: Offset, scale: Float, turn: Float, color: Color) {
                    if (scale <= 0.01f) return
                    drawContext.transform.translate(at.x - side / 2, at.y - side / 2)
                    drawPath(shape.load(heart).fit(Size(side, side), scale, turn), color)
                    drawContext.transform.translate(side / 2 - at.x, side / 2 - at.y)
                }
                onDrawBehind {
                    val b = bits.value
                    if (b < 1f) for (k in 0 until 9) {
                        val angle = k / 9f * 6.283f + k * 0.4f
                        val far = (70 + k % 3 * 26).dp.toPx() * b
                        heart(
                            spot + Offset(cos(angle) * far, sin(angle) * far), (0.2f + k % 3 * 0.06f) * (1f - b), angle * 40f,
                            if (k % 2 == 0) c.primaryContainer else c.tertiaryContainer,
                        )
                    }
                    heart(spot, grow.value * (1f - gone.value), (1f - grow.value) * -30f, c.primary)
                }
            },
        )
        FilledIconToggleButton(liked, { liked = it }, IconButtonDefaults.toggleableShapes(), Modifier.align(Alignment.BottomEnd).padding(12.dp)) {
            Sym(if (liked) R.drawable.sym_favorite_fill else R.drawable.sym_favorite, description = "Favorite")
        }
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

private fun name(i: Int) = Sample.people[i.mod(Sample.people.size)].name

data class Person(val name: String, val note: String)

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
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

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
