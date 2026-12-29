// fastSpatialSpec, from the Spring page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.spring.fastspatialspec

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Cubic
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.MutableCubic
import androidx.graphics.shapes.RoundedPolygon
import com.marcusrosado.showroom.R
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first

@Composable
fun FastSpatialSpecExample() {
    SchemeRace { on, speed, scheme, color, modifier -> Lane(on, speed.spatial(scheme), color, modifier) }
}

@Composable
private fun SchemeRace(start: Boolean = false, lane: @Composable (Boolean, Speed, MotionScheme, Color, Modifier) -> Unit) {
    var on by remember { mutableStateOf(start) }
    Stack(Modifier.widthIn(max = 560.dp).fillMaxWidth(), gap = 20.dp) {
        listOf(MotionScheme.expressive() to "Expressive", MotionScheme.standard() to "Standard").forEach { (scheme, name) ->
            val color = if (name == "Expressive") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
            Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
                Text(name, style = MaterialTheme.typography.titleMediumEmphasized, color = color)
                Speeds.forEach { speed ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Tag(speed.name, Modifier.width(60.dp))
                        lane(on, speed, scheme, color, Modifier.weight(1f))
                    }
                }
            }
        }
        PlayButton { on = !on }
    }
}

private class Speed(val name: String, val spatial: (MotionScheme) -> FiniteAnimationSpec<Float>, val effects: (MotionScheme) -> FiniteAnimationSpec<Float>)

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

@Composable
fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(remember(text) { text.wrappable() }, modifier, color = color, style = MaterialTheme.typography.labelMedium)

fun String.wrappable() = replace(Hump, "\u200B")

@Composable
private fun PlayButton(onClick: () -> Unit) =
    FilledIconButton(onClick, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_play_arrow_fill, description = "Play") }

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun Lane(on: Boolean, spec: AnimationSpec<Float>, color: Color, modifier: Modifier = Modifier, height: Dp = 36.dp) {
    // In thousandths, so the spring is not cut off a few pixels before the end.
    val at = animateFloatAsState(if (on) 1000f else 0f, spec, label = "lane")
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val shape = remember { ShapeTrail(MaterialShapes.Cookie9Sided) }
    Box(
        modifier.height(height).drawWithCache {
            val path = ShapePath()
            val side = size.height
            // Room past both ends, so an overshoot stays on the track.
            val room = side * 0.35f
            val run = size.width - side - room * 2
            onDrawBehind {
                drawLine(track, Offset(side / 2, side / 2), Offset(size.width - side / 2, side / 2), side * 0.5f, StrokeCap.Round)
                val v = at.value / 1000f
                val x = room + run * v
                drawContext.transform.translate(x, 0f)
                drawPath(shape.load(path).fit(Size(side, side), 0.96f, v * 270f), color)
                drawContext.transform.translate(-x, 0f)
            }
        },
    )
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

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")

internal val ShapeSpring: AnimationSpec<Float> = spring(0.6f, 200f, 0.0005f)

private val Corner.value: String get() = radius?.let { "${it.value.roundToInt()} dp" } ?: "50%"

private val Speeds = listOf(
    Speed("Fast", { it.fastSpatialSpec() }, { it.fastEffectsSpec() }),
    Speed("Default", { it.defaultSpatialSpec() }, { it.defaultEffectsSpec() }),
    Speed("Slow", { it.slowSpatialSpec() }, { it.slowEffectsSpec() }),
)
