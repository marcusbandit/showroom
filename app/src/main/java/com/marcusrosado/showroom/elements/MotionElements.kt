package com.marcusrosado.showroom.elements

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.overscroll
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.withoutVisualEffect
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.graphics.shapes.Morph
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.element
import com.marcusrosado.showroom.ui.BackButton
import com.marcusrosado.showroom.ui.BarShade
import com.marcusrosado.showroom.ui.Flow
import com.marcusrosado.showroom.ui.LocalNavBar
import com.marcusrosado.showroom.ui.MiniScreen
import com.marcusrosado.showroom.ui.PersonPhoto
import com.marcusrosado.showroom.ui.Stack
import com.marcusrosado.showroom.ui.keepsTouch
import com.marcusrosado.showroom.ui.Sym
import com.marcusrosado.showroom.ui.Tag
import com.marcusrosado.showroom.ui.quietClick
import com.marcusrosado.showroom.ui.wrappable
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sin
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun name(i: Int) = Sample.people[i.mod(Sample.people.size)].name

@Composable
private fun PlayButton(onClick: () -> Unit) =
    FilledIconButton(onClick, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_play_arrow_fill, description = "Play") }

/** One choice out of a few, as a connected row. */
@Composable
private fun Choice(names: List<String>, picked: Int, onPick: (Int) -> Unit) {
    Flow(gap = ButtonGroupDefaults.ConnectedSpaceBetween) {
        names.forEachIndexed { i, name ->
            ToggleButton(
                i == picked, { onPick(i) },
                shapes = when (i) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    names.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
            ) { Text(name) }
        }
    }
}

// Springs

private class Speed(val name: String, val spatial: (MotionScheme) -> FiniteAnimationSpec<Float>, val effects: (MotionScheme) -> FiniteAnimationSpec<Float>)

private val Speeds = listOf(
    Speed("Fast", { it.fastSpatialSpec() }, { it.fastEffectsSpec() }),
    Speed("Default", { it.defaultSpatialSpec() }, { it.defaultEffectsSpec() }),
    Speed("Slow", { it.slowSpatialSpec() }, { it.slowEffectsSpec() }),
)

/** A shape sent from one end of a track to the other. */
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

/** A spring drawn as a curve from its real numbers, with a shape that moves by it. */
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

private val SpringElement = element(
    name = "Spring",
    icon = R.drawable.sym_airwave,
    wide = true,
    keywords = "physics bounce damping stiffness motion scheme spatial effects",
    tile = {
        val c = MaterialTheme.colorScheme
        val scheme = MotionScheme.expressive()
        Stack(Modifier.fillMaxWidth().padding(horizontal = 20.dp), gap = 6.dp) {
            Speeds.forEachIndexed { i, s ->
                Lane(on, s.spatial(scheme), listOf(c.primary, c.tertiary, c.secondary)[i], Modifier.fillMaxWidth())
            }
        }
    },
) {
    specimen("fastSpatialSpec", "defaultSpatialSpec", "slowSpatialSpec", "MotionScheme.expressive", "MotionScheme.standard") {
        SchemeRace { on, speed, scheme, color, modifier -> Lane(on, speed.spatial(scheme), color, modifier) }
    }
    specimen("fastEffectsSpec", "defaultEffectsSpec", "slowEffectsSpec", "MotionScheme.expressive", "MotionScheme.standard") {
        SchemeRace(start = true) { on, speed, scheme, color, modifier ->
            val at = animateFloatAsState(if (on) 1f else 0f, speed.effects(scheme), label = "effects")
            val from = MaterialTheme.colorScheme.surfaceContainerHighest
            Box(
                modifier.padding(horizontal = 6.dp).height(36.dp).clip(CircleShape)
                    .drawBehind { drawRect(lerp(from, color, at.value.coerceIn(0f, 1f))) },
            )
        }
    }
    specimen("spring", "FloatSpringSpec", "Spring.DampingRatioHighBouncy", "Spring.StiffnessLow") { SpringLab() }
}

// Easing

private class Curve(val name: String, val easing: Easing)

private val Curves: List<Pair<String, List<Curve>>> by lazy {
    listOf(
        "Material" to listOf(
            Curve("Emphasized", CubicBezierEasing(0.2f, 0f, 0f, 1f)),
            Curve("Emphasized accelerate", CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)),
            Curve("Emphasized decelerate", CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)),
            Curve("Standard accelerate", CubicBezierEasing(0.3f, 0f, 1f, 1f)),
            Curve("Standard decelerate", CubicBezierEasing(0f, 0f, 0f, 1f)),
            Curve("FastOutSlowIn", FastOutSlowInEasing),
            Curve("LinearOutSlowIn", LinearOutSlowInEasing),
            Curve("FastOutLinearIn", FastOutLinearInEasing),
            Curve("Linear", LinearEasing),
        ),
        "In" to listOf(
            Curve("EaseIn", EaseIn), Curve("EaseInSine", EaseInSine), Curve("EaseInQuad", EaseInQuad),
            Curve("EaseInCubic", EaseInCubic), Curve("EaseInQuart", EaseInQuart), Curve("EaseInQuint", EaseInQuint),
            Curve("EaseInExpo", EaseInExpo), Curve("EaseInCirc", EaseInCirc), Curve("EaseInBack", EaseInBack),
            Curve("EaseInElastic", EaseInElastic), Curve("EaseInBounce", EaseInBounce),
        ),
        "Out" to listOf(
            Curve("EaseOut", EaseOut), Curve("EaseOutSine", EaseOutSine), Curve("EaseOutQuad", EaseOutQuad),
            Curve("EaseOutCubic", EaseOutCubic), Curve("EaseOutQuart", EaseOutQuart), Curve("EaseOutQuint", EaseOutQuint),
            Curve("EaseOutExpo", EaseOutExpo), Curve("EaseOutCirc", EaseOutCirc), Curve("EaseOutBack", EaseOutBack),
            Curve("EaseOutElastic", EaseOutElastic), Curve("EaseOutBounce", EaseOutBounce),
        ),
        "In out" to listOf(
            Curve("Ease", Ease),
            Curve("EaseInOut", EaseInOut), Curve("EaseInOutSine", EaseInOutSine), Curve("EaseInOutQuad", EaseInOutQuad),
            Curve("EaseInOutCubic", EaseInOutCubic), Curve("EaseInOutQuart", EaseInOutQuart), Curve("EaseInOutQuint", EaseInOutQuint),
            Curve("EaseInOutExpo", EaseInOutExpo), Curve("EaseInOutCirc", EaseInOutCirc), Curve("EaseInOutBack", EaseInOutBack),
            Curve("EaseInOutElastic", EaseInOutElastic), Curve("EaseInOutBounce", EaseInOutBounce),
        ),
    )
}

/** The curve in a box, leaving a third of the height for the ones that shoot past. */
private fun Modifier.plot(easing: Easing, line: Color, dot: Color, width: Dp, at: () -> Float): Modifier = drawWithCache {
    val left = 8.dp.toPx()
    val run = size.width - left * 2
    val low = size.height * 0.83f
    val rise = size.height * 0.66f
    val curve = Path().apply {
        for (i in 0..90) {
            val x = i / 90f
            val y = low - rise * easing.transform(x)
            if (i == 0) moveTo(left, y) else lineTo(left + run * x, y)
        }
    }
    val stroke = Stroke(width.toPx(), cap = StrokeCap.Round)
    onDrawBehind {
        drawPath(curve, line, style = stroke)
        val t = at()
        drawCircle(dot, width.toPx() * 1.9f, Offset(left + run * t, low - rise * easing.transform(t)))
    }
}

private const val RestBefore = 250
private const val RestAfter = 900

/** Runs from 0 to 1 over and over, and stays at the end long enough to be seen there. */
private suspend fun Animatable<Float, AnimationVector1D>.loop(millis: Int) {
    while (true) {
        snapTo(0f)
        delay(RestBefore.toLong())
        animateTo(1f, tween(millis, easing = LinearEasing))
        delay(RestAfter.toLong())
    }
}

@Composable
private fun EasingRace() {
    var group by remember { mutableIntStateOf(0) }
    val clock = remember { Animatable(0f) }
    var runs by remember { mutableIntStateOf(0) }
    val c = MaterialTheme.colorScheme
    LaunchedEffect(group, runs) { clock.loop(1500) }
    Stack(Modifier.widthIn(max = 560.dp).fillMaxWidth(), gap = 16.dp) {
        Choice(Curves.map { it.first }, group) { group = it }
        Column(Modifier.fillMaxWidth().quietClick { runs++ }.padding(vertical = 4.dp), Arrangement.spacedBy(2.dp)) {
            Curves[group].second.forEachIndexed { i, curve ->
                val color = listOf(c.primary, c.tertiary, c.secondary)[i % 3]
                Tag(curve.name)
                Box(
                    Modifier.fillMaxWidth().height(22.dp).drawBehind {
                        val r = 9.dp.toPx()
                        val room = size.width * 0.2f
                        val run = size.width - room * 2
                        val y = size.height / 2
                        drawLine(c.surfaceContainerHighest, Offset(room, y), Offset(room + run, y), 4.dp.toPx(), StrokeCap.Round)
                        val x = room + run * curve.easing.transform(clock.value)
                        // Where it was a moment ago, drawn fainter, shows the speed.
                        for (k in 5 downTo 1) {
                            val before = room + run * curve.easing.transform((clock.value - k * 0.012f).coerceAtLeast(0f))
                            drawCircle(color.copy(alpha = 0.16f), r * (1f - k * 0.08f), Offset(before, y))
                        }
                        drawCircle(color, r, Offset(x, y))
                    },
                )
            }
        }
    }
}

@Composable
private fun CurveCards() {
    val clock = rememberInfiniteTransition(label = "curves").animateFloat(
        0f, 1f,
        infiniteRepeatable(
            keyframes {
                val end = RestBefore + 1500
                durationMillis = end + RestAfter
                0f at 0
                0f at RestBefore using LinearEasing
                1f at end
                1f at end + RestAfter
            },
        ),
        label = "curves",
    )
    val c = MaterialTheme.colorScheme
    Flow(gap = 8.dp) {
        Curves.flatMap { it.second }.forEach { curve ->
            Column(Modifier.width(88.dp), Arrangement.spacedBy(6.dp), Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(88.dp).clip(RoundedCornerShape(20.dp)).background(c.surfaceContainerHighest)
                        .plot(curve.easing, c.primary, c.tertiary, 3.dp) { clock.value },
                )
                Text(
                    curve.name.replace("Ease", "Ease\u200B").replace("Emphasized", "Emphasized\u200B").replace("Slow", "\u200BSlow").replace("Linear", "\u200BLinear"),
                    Modifier.heightIn(min = 32.dp), c.onSurfaceVariant, style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** A curve whose two handles can be dragged. */
@Composable
private fun BezierLab() {
    var a by remember { mutableStateOf(Offset(0.2f, 0f)) }
    var b by remember { mutableStateOf(Offset(0f, 1f)) }
    val easing = remember(a, b) { CubicBezierEasing(a.x, a.y, b.x, b.y) }
    val clock = remember { Animatable(0f) }
    var runs by remember { mutableIntStateOf(0) }
    val c = MaterialTheme.colorScheme
    LaunchedEffect(runs) { clock.loop(1100) }
    Stack(Modifier.widthIn(max = 420.dp).fillMaxWidth(), gap = 16.dp) {
        Box(
            Modifier.fillMaxWidth().height(300.dp).pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    val side = 220.dp.toPx()
                    val left = (size.width - side) / 2
                    val low = (size.height + side) / 2
                    fun Offset.unit() = Offset((x - left) / side, (low - y) / side)
                    fun Offset.px() = Offset(left + x * side, low - y * side)
                    val first = (down.position - a.px()).getDistance() < (down.position - b.px()).getDistance()
                    if (minOf((down.position - a.px()).getDistance(), (down.position - b.px()).getDistance()) > 40.dp.toPx()) return@awaitEachGesture
                    down.consume()
                    drag(down.id) {
                        val to = it.position.unit().let { p -> Offset(p.x.coerceIn(0f, 1f), p.y.coerceIn(-0.15f, 1.15f)) }
                        if (first) a = to else b = to
                        it.consume()
                    }
                    runs++
                }
            }.drawWithCache {
                val side = 220.dp.toPx()
                val left = (size.width - side) / 2
                val low = (size.height + side) / 2
                fun at(x: Float, y: Float) = Offset(left + x * side, low - y * side)
                val curve = Path().apply {
                    val s = at(0f, 0f); val p = at(a.x, a.y); val q = at(b.x, b.y); val e = at(1f, 1f)
                    moveTo(s.x, s.y)
                    cubicTo(p.x, p.y, q.x, q.y, e.x, e.y)
                }
                val stroke = Stroke(5.dp.toPx(), cap = StrokeCap.Round)
                val thin = 2.dp.toPx()
                onDrawBehind {
                    for (i in 0..4) {
                        drawLine(c.outlineVariant, at(i / 4f, 0f), at(i / 4f, 1f), 1.dp.toPx())
                        drawLine(c.outlineVariant, at(0f, i / 4f), at(1f, i / 4f), 1.dp.toPx())
                    }
                    drawLine(c.tertiary, at(0f, 0f), at(a.x, a.y), thin)
                    drawLine(c.tertiary, at(1f, 1f), at(b.x, b.y), thin)
                    drawPath(curve, c.primary, style = stroke)
                    drawCircle(c.tertiary, 13.dp.toPx(), at(a.x, a.y))
                    drawCircle(c.tertiary, 13.dp.toPx(), at(b.x, b.y))
                    val t = clock.value
                    drawCircle(c.primary, 9.dp.toPx(), at(t, easing.transform(t)))
                }
            },
        )
        Tag(listOf(a.x, a.y, b.x, b.y).joinToString(", ") { "${(it * 100).roundToInt() / 100f}" })
        Box(
            Modifier.fillMaxWidth().height(52.dp).drawWithCache {
                val shape = ShapePath()
                val clover = ShapeTrail(MaterialShapes.Clover4Leaf)
                val side = size.height
                onDrawBehind {
                    val v = easing.transform(clock.value)
                    val x = side * 0.3f + (size.width - side * 1.6f) * v
                    drawContext.transform.translate(x, 0f)
                    drawPath(clover.load(shape).fit(Size(side, side), 1f, v * 360f), c.primary)
                    drawContext.transform.translate(-x, 0f)
                }
            },
        )
    }
}

private val EasingElement = element(
    name = "Easing",
    icon = R.drawable.sym_line_curve,
    wide = true,
    keywords = "bezier curve tween duration emphasized standard",
    tile = {
        val picks = listOf(0 to 0, 2 to 9, 3 to 9, 2 to 10, 0 to 2, 2 to 8, 3 to 7)
        val (g, i) = picks[beat % picks.size]
        val easing = Curves[g].second[i].easing
        val clock = remember { Animatable(0f) }
        LaunchedEffect(beat) {
            clock.snapTo(0f)
            clock.animateTo(1f, tween(1500, 150, LinearEasing))
        }
        val c = MaterialTheme.colorScheme
        Box(
            Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 10.dp).drawWithCache {
                val shape = ShapePath()
                val cookie = ShapeTrail(MaterialShapes.Cookie9Sided)
                val side = 40.dp.toPx()
                val run = size.width - side - 20.dp.toPx()
                val low = size.height * 0.82f
                val rise = size.height * 0.62f
                val curve = Path().apply {
                    for (k in 0..120) {
                        val y = low - rise * easing.transform(k / 120f)
                        if (k == 0) moveTo(6f, y) else lineTo(6f + run * k / 120f, y)
                    }
                }
                val stroke = Stroke(5.dp.toPx(), cap = StrokeCap.Round)
                onDrawBehind {
                    val y = low - rise * easing.transform(clock.value)
                    drawPath(curve, c.primary, style = stroke)
                    drawCircle(c.tertiary, 9.dp.toPx(), Offset(6f + run * clock.value, y))
                    drawContext.transform.translate(size.width - side, y - side / 2)
                    drawPath(cookie.load(shape).fit(Size(side, side), 1f, (low - y) / rise * 180f), c.tertiary)
                    drawContext.transform.translate(side - size.width, side / 2 - y)
                }
            },
        )
    },
) {
    specimen("tween", "Easing", "FastOutSlowInEasing", "EaseOutBounce", "EaseOutElastic") { EasingRace() }
    extra(
        "Easing", "LinearEasing", "LinearOutSlowInEasing", "FastOutLinearInEasing", "EaseInOut", "EaseInBack", "EaseInOutCubic",
        "EaseInExpo", "EaseInCirc",
    ) { CurveCards() }
    specimen("CubicBezierEasing") { BezierLab() }
}

// Drag and fling

private val CardSize = DpSize(120.dp, 160.dp)

/** A photo that keeps the speed it is thrown with and comes to rest on the nearest spot. */
@Composable
private fun ThrownCard() {
    val scope = rememberCoroutineScope()
    val place = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val decay = rememberSplineBasedDecay<Offset>()
    var box by remember { mutableStateOf(IntSize.Zero) }
    var held by remember { mutableStateOf(false) }
    val lift by animateFloatAsState(if (held) 1f else 0f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "lift")
    val spots = MaterialTheme.colorScheme.surfaceContainerHighest
    val card = CardSize
    val density = LocalDensity.current
    val stops = remember(box) {
        with(density) {
            val x = (box.width - card.width.toPx()) / 2 - 16.dp.toPx()
            val y = (box.height - card.height.toPx()) / 2 - 16.dp.toPx()
            listOf(Offset.Zero, Offset(-x, -y), Offset(x, -y), Offset(-x, y), Offset(x, y))
        }
    }
    Box(
        Modifier.fillMaxWidth().height(440.dp).onSizeChanged { box = it }.drawBehind {
            stops.forEach { drawCircle(spots, 14.dp.toPx(), center + it) }
        },
        Alignment.Center,
    ) {
        Box(
            Modifier.graphicsLayer {
                translationX = place.value.x
                translationY = place.value.y
                rotationZ = (place.velocity.x / 160f).coerceIn(-18f, 18f)
                val s = 1f + lift * 0.07f
                scaleX = s
                scaleY = s
                shadowElevation = (3f + lift * 14f).dp.toPx()
                shape = RoundedCornerShape(28.dp)
                clip = true
            }.size(card.width, card.height).keepsTouch().pointerInput(stops) {
                val speed = VelocityTracker()
                var at = Offset.Zero
                fun land(v: Velocity) {
                    held = false
                    val throwing = Offset(v.x, v.y)
                    // Where it would slide to on its own decides which spot takes it.
                    val end = decay.calculateTargetValue(Offset.VectorConverter, place.value, throwing)
                    val spot = stops.minBy { (it - end).getDistance() }
                    scope.launch { place.animateTo(spot, spring(0.62f, 220f, Offset(0.5f, 0.5f)), throwing) }
                }
                detectDragGestures(
                    onDragStart = { held = true; speed.resetTracking(); at = place.value },
                    onDragEnd = { land(speed.calculateVelocity()) },
                    onDragCancel = { land(Velocity.Zero) },
                ) { change, by ->
                    change.consume()
                    at += by
                    // The card moves under the finger, so its own position is what has a speed.
                    speed.addPosition(change.uptimeMillis, at)
                    scope.launch { place.snapTo(at) }
                }
            },
        ) { PersonPhoto(2, Modifier.fillMaxSize(), contentDescription = name(2)) }
    }
}

/** Slides until it runs out of speed, and turns round at the walls. */
@Composable
private fun FlungShape() {
    val scope = rememberCoroutineScope()
    val x = remember { Animatable(0f) }
    val y = remember { Animatable(0f) }
    val decay = remember { exponentialDecay<Float>(0.45f) }
    var box by remember { mutableStateOf(IntSize.Zero) }
    val trail = remember { ShapeTrail(MaterialShapes.Sunny) }
    val shapes = remember {
        listOf(MaterialShapes.Cookie7Sided, MaterialShapes.Clover4Leaf, MaterialShapes.Gem, MaterialShapes.Flower, MaterialShapes.Sunny)
    }
    var hits by remember { mutableIntStateOf(0) }
    val side = 96.dp
    val room = with(LocalDensity.current) { side.toPx() }
    val reachX = ((box.width - room) / 2).coerceAtLeast(0f)
    val reachY = ((box.height - room) / 2).coerceAtLeast(0f)
    suspend fun fling(axis: Animatable<Float, AnimationVector1D>, reach: Float, start: Float) {
        axis.updateBounds(-reach, reach)
        var v = start
        while (abs(v) > 40f) {
            val end = axis.animateDecay(v, decay)
            if (end.endReason != AnimationEndReason.BoundReached) break
            v = -end.endState.velocity * 0.86f
            hits++
            val to = shapes[hits % shapes.size]
            scope.launch { trail.go(to) }
        }
    }
    val color = MaterialTheme.colorScheme.tertiary
    Box(Modifier.fillMaxWidth().height(320.dp).onSizeChanged { box = it }, Alignment.Center) {
        Box(
            Modifier.graphicsLayer { translationX = x.value; translationY = y.value }.size(side)
                .pointerInput(reachX, reachY) {
                    val speed = VelocityTracker()
                    var at = Offset.Zero
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        down.consume()
                        speed.resetTracking()
                        at = Offset(x.value, y.value)
                        scope.launch { x.stop() }
                        scope.launch { y.stop() }
                        drag(down.id) {
                            at += it.position - it.previousPosition
                            speed.addPosition(it.uptimeMillis, at)
                            it.consume()
                            scope.launch { x.snapTo(at.x.coerceIn(-reachX, reachX)) }
                            scope.launch { y.snapTo(at.y.coerceIn(-reachY, reachY)) }
                        }
                        val v = speed.calculateVelocity()
                        scope.launch { fling(x, reachX, v.x) }
                        scope.launch { fling(y, reachY, v.y) }
                    }
                }
                .ink(trail, color) { trail.steps * 360f + (x.value + y.value) * 0.25f },
        )
    }
}

private enum class Stop { Start, Middle, End }

@Composable
private fun AnchoredCard() {
    val state = remember { AnchoredDraggableState(Stop.Start) }
    val density = LocalDensity.current
    val c = MaterialTheme.colorScheme
    val height = 88.dp
    BoxWithConstraints(Modifier.widthIn(max = 520.dp).fillMaxWidth()) {
        val run = with(density) { (maxWidth - height).toPx() }
        SideEffect {
            state.updateAnchors(DraggableAnchors { Stop.Start at 0f; Stop.Middle at run / 2; Stop.End at run })
        }
        val at = { if (state.offset.isNaN()) 0f else state.offset }
        Box(
            Modifier.fillMaxWidth().height(height).clip(CircleShape).background(c.surfaceContainerHighest).drawBehind {
                val r = size.height / 2
                drawRoundRect(
                    c.primaryContainer, size = Size(at() + size.height, size.height),
                    cornerRadius = CornerRadius(r, r),
                )
                for (i in 0..2) drawCircle(c.primary, 5.dp.toPx(), Offset(r + run * i / 2, r))
            },
        ) {
            val trail = remember { ShapeTrail(MaterialShapes.Cookie9Sided) }
            LaunchedEffect(state.targetValue) {
                trail.go(
                    when (state.targetValue) {
                        Stop.Start -> MaterialShapes.Cookie9Sided
                        Stop.Middle -> MaterialShapes.Clover4Leaf
                        Stop.End -> MaterialShapes.Sunny
                    },
                )
            }
            PersonPhoto(
                5,
                Modifier.graphicsLayer { translationX = at() }.size(height)
                    .anchoredDraggable(state, Orientation.Horizontal).padding(6.dp).cut(trail),
                zoom = 0.7f, contentDescription = name(5),
            )
        }
    }
}

/** A pile of photos. The top one goes off to the side and comes back in at the bottom. */
@Composable
private fun CardStack() {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val order = remember { mutableStateListOf(6, 7, 8, 9, 10, 11) }
    Box(Modifier.fillMaxWidth().height(380.dp), Alignment.Center) {
        (6..11).forEach { person ->
            key(person) {
                val depth = order.indexOf(person)
                val rank = animateFloatAsState(depth.toFloat(), spring(0.6f, 260f), label = "rank")
                val slide = remember { Animatable(0f) }
                Box(
                    Modifier.zIndex(-depth.toFloat()).size(230.dp, 300.dp)
                        .graphicsLayer {
                            val r = rank.value
                            translationX = slide.value
                            translationY = r.coerceAtMost(3.4f) * 15.dp.toPx() - 14.dp.toPx()
                            val s = 1f - r * 0.055f
                            scaleX = s
                            scaleY = s
                            alpha = (4f - r).coerceIn(0f, 1f)
                            rotationZ = slide.value / size.width * 14f + if (person % 2 == 0) r * 1.6f else -r * 1.6f
                            transformOrigin = TransformOrigin(0.5f, 1f)
                            shadowElevation = 4.dp.toPx()
                            shape = RoundedCornerShape(32.dp)
                            clip = true
                        }
                        .keepsTouch().pointerInput(depth == 0) {
                            if (depth != 0) return@pointerInput
                            val speed = VelocityTracker()
                            var at = 0f
                            fun drop(v: Float) {
                                val far = abs(at + v * 0.12f) > size.width * 0.45f
                                scope.launch {
                                    if (!far) {
                                        slide.animateTo(0f, spring(0.55f, 380f), v)
                                        return@launch
                                    }
                                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                                    val way = sign(at + v * 0.12f)
                                    slide.animateTo(way * size.width * 1.25f, spring(1f, 700f), v)
                                    order.remove(person)
                                    order.add(person)
                                    slide.animateTo(0f, spring(0.75f, 260f))
                                }
                            }
                            detectHorizontalDragGestures(
                                onDragStart = { speed.resetTracking(); at = slide.value },
                                onDragEnd = { drop(speed.calculateVelocity().x) },
                                onDragCancel = { drop(0f) },
                            ) { change, by ->
                                change.consume()
                                at += by
                                speed.addPosition(change.uptimeMillis, Offset(at, 0f))
                                scope.launch { slide.snapTo(at) }
                            }
                        },
                ) {
                    PersonPhoto(person, Modifier.fillMaxSize(), zoom = 0.15f, contentDescription = name(person))
                    Surface(
                        Modifier.align(Alignment.BottomStart).padding(16.dp), CircleShape, MaterialTheme.colorScheme.surface,
                    ) {
                        Text(name(person), Modifier.padding(horizontal = 16.dp, vertical = 8.dp), style = MaterialTheme.typography.titleMediumEmphasized)
                    }
                }
            }
        }
    }
}

private val DragAndFling = element(
    name = "Drag and fling",
    icon = R.drawable.sym_swipe,
    keywords = "throw velocity decay swipe cards snap anchors gesture",
    tile = {
        val n = 4
        Box(Modifier.fillMaxSize(), Alignment.Center) {
            for (i in n - 1 downTo 0) key(i) {
                val depth = (i - beat).mod(n)
                val rank = animateFloatAsState(depth.toFloat(), spring(0.62f, 200f), label = "rank")
                // Only the one that was on top flies out before it goes under the others.
                val out = remember { Animatable(0f) }
                LaunchedEffect(depth) {
                    if (depth == n - 1) {
                        out.animateTo(1f, spring(1f, 700f))
                        out.animateTo(0f, spring(0.8f, 260f))
                    }
                }
                PersonPhoto(
                    i + 1,
                    Modifier.zIndex(if (depth == n - 1 && out.value > 0.5f && out.isRunning) 1f else -depth.toFloat())
                        .size(78.dp, 100.dp)
                        .graphicsLayer {
                            translationX = out.value * 104.dp.toPx()
                            translationY = (rank.value * 6f - 6f).dp.toPx()
                            rotationZ = out.value * 16f + (rank.value - 0.5f) * if (i % 2 == 0) 5f else -5f
                            val s = 1f - rank.value * 0.06f
                            scaleX = s
                            scaleY = s
                        }
                        .clip(RoundedCornerShape(20.dp)),
                    zoom = 0.4f,
                )
            }
        }
    },
) {
    specimen("detectHorizontalDragGestures", "swipe", bleed = true) { CardStack() }
    specimen("rememberSplineBasedDecay", "VelocityTracker", "detectDragGestures", bleed = true) { ThrownCard() }
    extra("animateDecay", "exponentialDecay", "updateBounds", bleed = true) { FlungShape() }
    specimen("anchoredDraggable", "AnchoredDraggableState", "DraggableAnchors") { AnchoredCard() }
}

// Overscroll

/** The whole pane stretches, not only the rows: the list hands its own stretch to the box around it. */
@Composable
private fun StretchList() {
    val effect = rememberOverscrollEffect()
    Box(Modifier.fillMaxSize().overscroll(effect)) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp, 12.dp, 12.dp, 12.dp + LocalNavBar.current),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            overscrollEffect = effect?.withoutVisualEffect(),
        ) {
            items(Sample.people.size) { i ->
                SegmentedListItem(
                    onClick = {},
                    shapes = ListItemDefaults.segmentedShapes(i, Sample.people.size),
                    leadingContent = { PersonPhoto(i, Modifier.size(48.dp).clip(CircleShape), zoom = 0.8f) },
                    supportingContent = { Text(Sample.people[i].note) },
                    colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
                ) { Text(name(i)) }
            }
        }
    }
}

private val Overscroll = element(
    name = "Overscroll",
    icon = R.drawable.sym_expand,
    keywords = "stretch edge bounce list end",
    tile = {
        val pull = animateFloatAsState(
            if (on) 1f else 0f, if (on) tween(700, easing = EaseOutCubic) else spring(0.6f, 260f), label = "pull",
        )
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp).graphicsLayer {
                // The platform's stretch: everything grows away from the edge that was pulled.
                transformOrigin = TransformOrigin(0.5f, 0f)
                scaleY = 1f + pull.value * 0.2f
                translationY = -4.dp.toPx()
            }.padding(top = 4.dp),
            Arrangement.spacedBy(3.dp),
        ) {
            repeat(3) { i ->
                Row(
                    Modifier.fillMaxWidth().height(32.dp).clip(RoundedCornerShape(if (i == 0) 14.dp else 5.dp, if (i == 0) 14.dp else 5.dp, if (i == 2) 14.dp else 5.dp, if (i == 2) 14.dp else 5.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer).padding(horizontal = 6.dp),
                    Arrangement.spacedBy(8.dp), Alignment.CenterVertically,
                ) {
                    PersonPhoto(i, Modifier.size(24.dp).clip(CircleShape), zoom = 0.8f)
                    Text(
                        name(i), color = MaterialTheme.colorScheme.onSecondaryContainer, style = MaterialTheme.typography.labelMedium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    },
) {
    screen("rememberOverscrollEffect", "LazyColumn", "Modifier.overscroll") { StretchList() }
    specimen("HorizontalPager", bleed = true) {
        val state = rememberPagerState { 3 }
        HorizontalPager(state, Modifier.fillMaxWidth().padding(vertical = 16.dp), contentPadding = PaddingValues(horizontal = 16.dp), pageSpacing = 12.dp) { i ->
            PersonPhoto(i + 3, Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(28.dp)), contentDescription = name(i + 3))
        }
    }
    extra("LazyRow", bleed = true) {
        LazyRow(
            Modifier.fillMaxWidth().padding(vertical = 20.dp), contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(9) { i -> PersonPhoto(i, Modifier.size(96.dp).clip(CircleShape), zoom = 0.75f, contentDescription = name(i)) }
        }
    }
}

val PhysicsElements = listOf(SpringElement, EasingElement, DragAndFling, Overscroll)

// Transitions

@Composable
private fun PhotoGrowsHere() {
    // Seekable, so a back gesture can hold the transition anywhere between the two screens.
    val state = remember { SeekableTransitionState<Int?>(null) }
    val transition = rememberTransition(state, label = "photo")
    val scope = rememberCoroutineScope()
    val motion = MaterialTheme.motionScheme
    val grid = rememberLazyGridState()
    val open = state.targetState != null || state.currentState != null
    PredictiveBackHandler(open) { progress ->
        try {
            progress.collect { state.seekTo(it.progress, targetState = null) }
            state.animateTo(null)
        } catch (e: CancellationException) {
            scope.launch { state.animateTo(state.currentState) }
            throw e
        }
    }
    val bounds = BoundsTransform { _, _ -> motion.defaultSpatialSpec() }
    SharedTransitionLayout(Modifier.fillMaxSize()) {
        transition.AnimatedContent(
            transitionSpec = { fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.defaultEffectsSpec()) },
        ) { person ->
            if (person == null) {
                Scaffold(topBar = { TopAppBar({ Text(Sample.tabs[4]) }, navigationIcon = { BackButton() }) }) { inner ->
                    LazyVerticalGrid(
                        GridCells.Adaptive(96.dp), Modifier.fillMaxSize().padding(top = inner.calculateTopPadding()), grid,
                        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 12.dp + inner.calculateBottomPadding()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(32) { i ->
                            PersonPhoto(
                                i,
                                Modifier.aspectRatio(1f)
                                    .sharedBounds(
                                        rememberSharedContentState("photo $i"), this@AnimatedContent,
                                        enter = fadeIn(), exit = fadeOut(), boundsTransform = bounds,
                                        resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
                                        clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(20.dp)),
                                    )
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(enabled = !open) { scope.launch { state.animateTo(i) } },
                                contentDescription = name(i),
                            )
                        }
                    }
                }
            } else {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        PersonPhoto(
                            person,
                            Modifier.fillMaxWidth().height(360.dp)
                                .sharedBounds(
                                    rememberSharedContentState("photo $person"), this@AnimatedContent,
                                    enter = fadeIn(), exit = fadeOut(), boundsTransform = bounds,
                                    resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
                                    clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(28.dp)),
                                )
                                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)),
                            contentDescription = name(person),
                        )
                        Column(
                            Modifier.padding(20.dp).navigationBarsPadding().animateEnterExit(
                                slideInVertically(motion.defaultSpatialSpec()) { it / 3 } + fadeIn(motion.defaultEffectsSpec()),
                                fadeOut(motion.fastEffectsSpec()),
                            ),
                            Arrangement.spacedBy(8.dp),
                        ) {
                            Text(name(person), style = MaterialTheme.typography.headlineMediumEmphasized)
                            Tag(Sample.people[person.mod(Sample.people.size)].note)
                            Text(Sample.paragraph, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    BarShade(Modifier.renderInSharedTransitionScopeOverlay(zIndexInOverlay = 1f).animateEnterExit())
                    FilledTonalIconButton(
                        { scope.launch { state.animateTo(null) } }, IconButtonDefaults.shapes(),
                        Modifier.statusBarsPadding().padding(12.dp).renderInSharedTransitionScopeOverlay(zIndexInOverlay = 2f).animateEnterExit(),
                    ) { Sym(R.drawable.sym_arrow_back, description = "Back") }
                }
            }
        }
    }
}

/** A button that becomes the card it opens. */
@Composable
private fun ButtonGrowsHere() {
    var open by remember { mutableStateOf(false) }
    val motion = MaterialTheme.motionScheme
    val c = MaterialTheme.colorScheme
    PredictiveBackHandler(open) { it.collect { }; open = false }
    SharedTransitionLayout(Modifier.fillMaxSize()) {
        AnimatedContent(
            open, transitionSpec = { fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()) }, label = "fab",
        ) { big ->
            val box = Modifier.sharedBounds(
                rememberSharedContentState("box"), this,
                enter = fadeIn(motion.defaultEffectsSpec()), exit = fadeOut(motion.fastEffectsSpec()),
                boundsTransform = { _, _ -> motion.defaultSpatialSpec() },
                resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.FillWidth, Alignment.TopStart),
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(28.dp)),
            )
            Box(Modifier.fillMaxSize().padding(16.dp), Alignment.BottomEnd) {
                if (!big) {
                    MediumFloatingActionButton({ open = true }, box) { Sym(R.drawable.sym_edit, Modifier.size(28.dp), Sample.actions[6]) }
                } else {
                    Surface(box.fillMaxSize(), RoundedCornerShape(28.dp), c.primaryContainer) {
                        Column(Modifier.padding(20.dp), Arrangement.spacedBy(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PersonPhoto(1, Modifier.size(48.dp).clip(MaterialShapes.Cookie9Sided.toShape()), zoom = 0.8f)
                                Text(name(1), Modifier.weight(1f).padding(horizontal = 12.dp), style = MaterialTheme.typography.titleLargeEmphasized)
                                IconButton({ open = false }) { Sym(R.drawable.sym_close, description = "Close") }
                            }
                            Text(Sample.chat[1].text, style = MaterialTheme.typography.headlineSmall)
                            Spacer(Modifier.weight(1f))
                            Button({ open = false }, ButtonDefaults.shapes(), Modifier.align(Alignment.End)) { Text(Sample.actions[2]) }
                        }
                    }
                }
            }
        }
    }
}

/** A small bar whose picture and title travel into a big card. */
@Composable
private fun PlayerGrows() {
    var open by remember { mutableStateOf(false) }
    val motion = MaterialTheme.motionScheme
    val track = Sample.tracks[0]
    val spec = BoundsTransform { _, _ -> motion.defaultSpatialSpec() }
    SharedTransitionLayout(Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
        AnimatedContent(
            open,
            transitionSpec = {
                (fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()))
                    .using(SizeTransform(clip = false) { _, _ -> motion.defaultSpatialSpec() })
            },
            label = "player",
        ) { big ->
            val picture = Modifier.sharedElement(
                rememberSharedContentState("cover"), this, spec,
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(24.dp)),
            ).clip(RoundedCornerShape(if (big) 28.dp else 16.dp))
            val card = Modifier.sharedBounds(
                rememberSharedContentState("card"), this, boundsTransform = spec,
                resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(36.dp)),
            )
            val title = Modifier.sharedBounds(rememberSharedContentState("title"), this, boundsTransform = spec)
            Surface(
                { open = !open }, card.fillMaxWidth(), shape = RoundedCornerShape(if (big) 40.dp else 28.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer,
            ) {
                if (big) {
                    Column(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp), Alignment.CenterHorizontally) {
                        PersonPhoto(12, picture.fillMaxWidth().aspectRatio(1.1f))
                        Text(track.title, title, style = MaterialTheme.typography.headlineSmallEmphasized)
                        Text(track.artist, style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    Row(Modifier.padding(12.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
                        PersonPhoto(12, picture.size(56.dp))
                        Text(track.title, title, style = MaterialTheme.typography.titleMediumEmphasized)
                    }
                }
            }
        }
    }
}

private val ContainerTransform = element(
    name = "Container transform",
    icon = R.drawable.sym_open_in_full,
    wide = true,
    keywords = "shared element hero morph photo detail predictive back",
    tile = {
        val motion = MaterialTheme.motionScheme
        val chosen = (beat / 2) % 4
        SharedTransitionLayout(Modifier.fillMaxSize()) {
            AnimatedContent(
                if (on) chosen else -1,
                transitionSpec = { fadeIn(motion.slowEffectsSpec()) togetherWith fadeOut(motion.slowEffectsSpec()) }, label = "tile",
            ) { big ->
                val scope = this
                @Composable
                fun shared(i: Int) = Modifier.sharedElement(
                    rememberSharedContentState(i), scope, { _, _ -> motion.slowSpatialSpec() },
                    clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(22.dp)),
                ).clip(RoundedCornerShape(22.dp))
                if (big < 0) {
                    Row(Modifier.fillMaxSize().padding(16.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                        repeat(4) { i -> PersonPhoto(i, shared(i).weight(1f).height(84.dp), zoom = 0.3f) }
                    }
                } else {
                    Row(Modifier.fillMaxSize().padding(14.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
                        PersonPhoto(big, shared(big).weight(1.4f).fillMaxHeight(), zoom = 0.3f)
                        Text(name(big), Modifier.weight(1f), style = MaterialTheme.typography.titleLargeEmphasized)
                    }
                }
            }
        }
    },
) {
    screen("SharedTransitionLayout", "sharedBounds", "SeekableTransitionState", "PredictiveBackHandler", ownBar = true) { PhotoGrowsHere() }
    specimen("sharedBounds", "MediumFloatingActionButton", bleed = true) { MiniScreen(400.dp) { ButtonGrowsHere() } }
    specimen("sharedElement", "SizeTransform") { PlayerGrows() }
}

private enum class Axis { X, Y, Z }

/** Material's shared axis: a short move along one line while the old fades out and the new fades in. */
@Composable
private fun axisTransform(axis: Axis, forward: Boolean): ContentTransform {
    val motion = MaterialTheme.motionScheme
    val shift = with(LocalDensity.current) { 48.dp.roundToPx() } * if (forward) 1 else -1
    val enter = fadeIn(tween(210, 60, LinearOutSlowInEasing))
    val exit = fadeOut(tween(90, easing = FastOutLinearInEasing))
    return when (axis) {
        Axis.X -> (slideInHorizontally(motion.defaultSpatialSpec()) { shift } + enter) togetherWith
            (slideOutHorizontally(motion.defaultSpatialSpec()) { -shift } + exit)
        Axis.Y -> (slideInVertically(motion.defaultSpatialSpec()) { shift } + enter) togetherWith
            (slideOutVertically(motion.defaultSpatialSpec()) { -shift } + exit)
        Axis.Z -> (scaleIn(motion.defaultSpatialSpec(), if (forward) 0.8f else 1.12f) + enter) togetherWith
            (scaleOut(motion.defaultSpatialSpec(), if (forward) 1.12f else 0.8f) + exit)
    }
}

@Composable
private fun AxisSteps(axis: Axis) {
    var step by remember { mutableIntStateOf(0) }
    var forward by remember { mutableStateOf(true) }
    val spec = axisTransform(axis, forward)
    val icons = when (axis) {
        Axis.X -> R.drawable.sym_arrow_back to R.drawable.sym_arrow_forward
        Axis.Y -> R.drawable.sym_arrow_upward to R.drawable.sym_arrow_downward
        Axis.Z -> R.drawable.sym_zoom_out to R.drawable.sym_zoom_in
    }
    Stack(Modifier.widthIn(max = 420.dp).fillMaxWidth(), gap = 20.dp) {
        AnimatedContent(
            step, Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(28.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest),
            transitionSpec = { spec }, label = "axis",
        ) { i ->
            Row(Modifier.fillMaxSize().padding(20.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
                val shape = listOf(MaterialShapes.Cookie9Sided, MaterialShapes.Clover4Leaf, MaterialShapes.Sunny, MaterialShapes.Arch)[i.mod(4)]
                PersonPhoto(i.mod(16), Modifier.size(112.dp).clip(shape.toShape()), zoom = 0.6f)
                Column(Modifier.weight(1f), Arrangement.spacedBy(4.dp)) {
                    Text(name(i), style = MaterialTheme.typography.titleLargeEmphasized)
                    Text(Sample.people[i.mod(16)].note, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilledTonalIconButton({ forward = false; step-- }, IconButtonDefaults.shapes()) { Sym(icons.first, description = "Previous") }
            FilledIconButton({ forward = true; step++ }, IconButtonDefaults.shapes()) { Sym(icons.second, description = "Next") }
        }
    }
}

private val SharedAxis = element(
    name = "Shared axis",
    icon = R.drawable.sym_swipe_right_alt,
    keywords = "slide scale step forward backward navigation",
    tile = {
        val specs = Axis.entries.map { axisTransform(it, true) }
        AnimatedContent(beat, transitionSpec = { specs[targetState % 3] }, label = "axis") { i ->
            Row(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterVertically) {
                val shape = listOf(MaterialShapes.Cookie9Sided, MaterialShapes.Clover4Leaf, MaterialShapes.Sunny)[i.mod(3)]
                PersonPhoto(i, Modifier.size(100.dp).clip(shape.toShape()), zoom = 0.6f)
            }
        }
    },
) {
    specimen("Shared axis X", "slideInHorizontally", "slideOutHorizontally") { AxisSteps(Axis.X) }
    specimen("Shared axis Y", "slideInVertically", "slideOutVertically") { AxisSteps(Axis.Y) }
    specimen("Shared axis Z", "scaleIn", "scaleOut") { AxisSteps(Axis.Z) }
}

@Composable
private fun fadeThrough(): ContentTransform {
    val motion = MaterialTheme.motionScheme
    return (fadeIn(tween(210, 90, LinearOutSlowInEasing)) + scaleIn(motion.defaultSpatialSpec(), 0.9f)) togetherWith
        fadeOut(tween(90, easing = FastOutLinearInEasing))
}

private val FadeThrough = element(
    name = "Fade through",
    icon = R.drawable.sym_transition_fade,
    keywords = "tabs navigation bar switch crossfade",
    tile = {
        val spec = fadeThrough()
        val icons = listOf(
            R.drawable.sym_home_fill to R.drawable.sym_home, R.drawable.sym_mail_fill to R.drawable.sym_mail,
            R.drawable.sym_music_note_fill to R.drawable.sym_music_note,
        )
        Stack(gap = 10.dp) {
            AnimatedContent(beat % 3, transitionSpec = { spec }, label = "page") { i ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(3) { k -> PersonPhoto(i * 3 + k, Modifier.size(42.dp, 64.dp).clip(RoundedCornerShape(14.dp)), zoom = 0.4f) }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                icons.forEachIndexed { i, (fill, line) ->
                    val here = beat % 3 == i
                    val width by animateDpAsState(if (here) 52.dp else 32.dp, MaterialTheme.motionScheme.fastSpatialSpec(), label = "pill")
                    val color by animateColorAsState(
                        if (here) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0f), label = "pill",
                    )
                    Box(Modifier.size(width.coerceAtLeast(0.dp), 30.dp).background(color, CircleShape), Alignment.Center) {
                        Sym(if (here) fill else line, Modifier.size(20.dp))
                    }
                }
            }
        }
    },
) {
    specimen("fadeIn", "scaleIn", "fadeOut", "ShortNavigationBar", bleed = true) {
        var tab by remember { mutableIntStateOf(0) }
        val spec = fadeThrough()
        MiniScreen(460.dp) {
            Column(Modifier.fillMaxSize()) {
                AnimatedContent(tab, Modifier.weight(1f).fillMaxWidth(), transitionSpec = { spec }, label = "tab") { i ->
                    when (i) {
                        0 -> PersonPhoto(4, Modifier.fillMaxSize().padding(16.dp).clip(RoundedCornerShape(28.dp)))
                        1 -> Column(Modifier.fillMaxSize().padding(16.dp).clipToBounds(), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                            repeat(4) { k ->
                                SegmentedListItem(
                                    {}, ListItemDefaults.segmentedShapes(k, 4),
                                    leadingContent = { PersonPhoto(k, Modifier.size(44.dp).clip(CircleShape), zoom = 0.8f) },
                                    supportingContent = { Text(Sample.mails[k].subject, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                ) { Text(name(k)) }
                            }
                        }
                        else -> Column(Modifier.fillMaxSize().padding(16.dp), Arrangement.spacedBy(8.dp)) {
                            repeat(2) { r ->
                                Row(Modifier.weight(1f), Arrangement.spacedBy(8.dp)) {
                                    repeat(2) { k ->
                                        PersonPhoto(6 + r * 2 + k, Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(28.dp)), zoom = 0.2f)
                                    }
                                }
                            }
                        }
                    }
                }
                ShortNavigationBar {
                    listOf(
                        Triple(R.drawable.sym_home, R.drawable.sym_home_fill, 0), Triple(R.drawable.sym_mail, R.drawable.sym_mail_fill, 1),
                        Triple(R.drawable.sym_bookmark, R.drawable.sym_bookmark_fill, 4),
                    ).forEachIndexed { i, (line, fill, label) ->
                        ShortNavigationBarItem(i == tab, { tab = i }, { Sym(if (i == tab) fill else line) }, { Text(Sample.tabs[label]) })
                    }
                }
            }
        }
    }
    specimen("Crossfade") {
        var i by remember { mutableIntStateOf(0) }
        Crossfade(i, Modifier.quietClick { i++ }, tween(500), label = "crossfade") { n ->
            PersonPhoto(n, Modifier.size(220.dp).clip(RoundedCornerShape(40.dp)), zoom = 0.2f, contentDescription = name(n))
        }
    }
}

private class Reveal(val name: String, val enter: EnterTransition, val exit: ExitTransition)

@Composable
private fun pairs(): List<Reveal> {
    val m = MaterialTheme.motionScheme
    val veil = MaterialTheme.colorScheme.primary
    return remember(m, veil) {
        listOf(
            Reveal("fadeIn", fadeIn(m.slowEffectsSpec()), fadeOut(m.slowEffectsSpec())),
            Reveal("scaleIn", scaleIn(m.slowSpatialSpec()), scaleOut(m.defaultEffectsSpec())),
            Reveal("slideIn", slideIn(m.slowSpatialSpec()) { IntOffset(it.width, -it.height) }, slideOut(m.slowSpatialSpec()) { IntOffset(-it.width, it.height) }),
            Reveal("slideInHorizontally", slideInHorizontally(m.slowSpatialSpec()) { -it }, slideOutHorizontally(m.slowSpatialSpec()) { it }),
            Reveal("slideInVertically", slideInVertically(m.slowSpatialSpec()) { it }, slideOutVertically(m.slowSpatialSpec()) { it }),
            Reveal("expandIn", expandIn(m.slowSpatialSpec(), Alignment.Center), shrinkOut(m.defaultSpatialSpec(), Alignment.Center)),
            Reveal("expandHorizontally", expandHorizontally(m.slowSpatialSpec(), Alignment.CenterHorizontally), shrinkHorizontally(m.defaultSpatialSpec(), Alignment.CenterHorizontally)),
            Reveal("expandVertically", expandVertically(m.slowSpatialSpec(), Alignment.CenterVertically), shrinkVertically(m.defaultSpatialSpec(), Alignment.CenterVertically)),
            Reveal("unveilIn", unveilIn(tween(500), veil), veilOut(tween(400), veil)),
        )
    }
}

@Composable
private fun combined(): List<Reveal> {
    val m = MaterialTheme.motionScheme
    return remember(m) {
        val corner = TransformOrigin(0f, 1f)
        listOf(
            Reveal("fadeIn + scaleIn", fadeIn(m.defaultEffectsSpec()) + scaleIn(m.slowSpatialSpec(), 0.4f), fadeOut(m.defaultEffectsSpec()) + scaleOut(m.defaultSpatialSpec(), 1.4f)),
            Reveal("fadeIn + slideIn", fadeIn(m.defaultEffectsSpec()) + slideInVertically(m.slowSpatialSpec()) { it / 2 }, fadeOut(m.defaultEffectsSpec()) + slideOutVertically(m.slowSpatialSpec()) { -it / 2 }),
            Reveal("scaleIn + slideIn", scaleIn(m.slowSpatialSpec(), 0f, corner) + slideInHorizontally(m.slowSpatialSpec()) { -it / 2 }, scaleOut(m.defaultSpatialSpec(), 0f, corner) + slideOutHorizontally(m.slowSpatialSpec()) { -it / 2 }),
            Reveal("expandIn + fadeIn", expandIn(m.slowSpatialSpec(), Alignment.BottomEnd) + fadeIn(m.slowEffectsSpec()), shrinkOut(m.slowSpatialSpec(), Alignment.TopStart) + fadeOut(m.slowEffectsSpec())),
        )
    }
}

@Composable
private fun PairGrid(list: List<Reveal>) {
    val shown = remember { mutableStateListOf<Boolean>().apply { repeat(list.size) { add(true) } } }
    val scope = rememberCoroutineScope()
    Stack(gap = 20.dp) {
        Flow(gap = 12.dp) {
            list.forEachIndexed { i, p ->
                Column(Modifier.width(134.dp), Arrangement.spacedBy(6.dp), Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(112.dp).clip(RoundedCornerShape(28.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest)
                            .clickable { shown[i] = !shown[i] },
                        Alignment.Center,
                    ) {
                        androidx.compose.animation.AnimatedVisibility(shown[i], enter = p.enter, exit = p.exit) {
                            PersonPhoto(i + 2, Modifier.size(112.dp).clip(RoundedCornerShape(28.dp)), zoom = 0.4f)
                        }
                    }
                    Tag(p.name)
                }
            }
        }
        FilledIconButton(
            {
                val to = shown.count { it } <= shown.size / 2
                scope.launch { shown.indices.forEach { shown[it] = to; delay(50) } }
            },
            IconButtonDefaults.shapes(),
        ) { Sym(R.drawable.sym_visibility_fill, description = "Toggle all") }
    }
}

private val Visibility = element(
    name = "Visibility",
    icon = R.drawable.sym_visibility,
    keywords = "enter exit appear disappear show hide",
    tile = {
        val list = pairs()
        val picks = listOf(1, 4, 3)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            picks.forEachIndexed { i, p ->
                var show by remember { mutableStateOf(true) }
                LaunchedEffect(on) { delay(i * 110L); show = !on }
                Box(
                    Modifier.size(46.dp, 92.dp).clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    Alignment.Center,
                ) {
                    androidx.compose.animation.AnimatedVisibility(show, enter = list[p].enter, exit = list[p].exit) {
                        PersonPhoto(i + 2, Modifier.size(46.dp, 92.dp).clip(RoundedCornerShape(18.dp)), zoom = 0.4f)
                    }
                }
            }
        }
    },
) {
    specimen(
        "AnimatedVisibility", "fadeIn", "fadeOut", "scaleIn", "scaleOut", "slideIn", "slideOut", "expandIn", "shrinkOut",
        "expandHorizontally", "shrinkHorizontally", "expandVertically", "shrinkVertically", "unveilIn", "veilOut",
    ) { PairGrid(pairs()) }
    extra("EnterTransition.plus", "ExitTransition") { PairGrid(combined()) }
    extra("animateEnterExit") {
        var show by remember { mutableStateOf(true) }
        val m = MaterialTheme.motionScheme
        Stack(gap = 20.dp) {
            Box(Modifier.widthIn(max = 420.dp).fillMaxWidth().height(220.dp)) {
                androidx.compose.animation.AnimatedVisibility(show, enter = fadeIn(), exit = fadeOut()) {
                    Row(Modifier.fillMaxSize(), Arrangement.spacedBy(8.dp)) {
                        repeat(4) { i ->
                            val up = if (i % 2 == 0) 1 else -1
                            PersonPhoto(
                                i + 8,
                                Modifier.weight(1f).fillMaxHeight().animateEnterExit(
                                    slideInVertically(spring(0.6f, 260f - i * 45f, IntOffset(1, 1))) { it * up },
                                    slideOutVertically(m.slowSpatialSpec()) { it * up },
                                ).clip(CircleShape),
                                zoom = 0.2f,
                            )
                        }
                    }
                }
            }
            FilledIconToggleButton(show, { show = it }, IconButtonDefaults.toggleableShapes()) {
                Sym(if (show) R.drawable.sym_visibility_fill else R.drawable.sym_visibility_off, description = "Toggle")
            }
        }
    }
}

/** A number whose digits each roll on their own, up when it grows and down when it shrinks. */
@Composable
private fun RollingNumber(value: Int, style: TextStyle, color: Color = LocalContentColor.current) {
    val motion = MaterialTheme.motionScheme
    val text = value.toString()
    Row(Modifier.clipToBounds()) {
        text.forEachIndexed { i, digit ->
            // Counted from the right, so the ones stay the ones when a digit is added.
            key(text.length - i) {
                AnimatedContent(
                    digit to value,
                    transitionSpec = {
                        val up = if (targetState.second >= initialState.second) 1 else -1
                        (slideInVertically(motion.defaultSpatialSpec()) { it * up } + fadeIn(motion.fastEffectsSpec())) togetherWith
                            (slideOutVertically(motion.defaultSpatialSpec()) { -it * up } + fadeOut(motion.fastEffectsSpec())) using SizeTransform(false)
                    },
                    contentKey = { it.first },
                    label = "digit",
                ) { (d, _) -> Text(d.toString(), color = color, style = style) }
            }
        }
    }
}

/** A button that turns into its own progress and then into a tick. */
@Composable
private fun SendButton() {
    var stage by remember { mutableIntStateOf(0) }
    val progress = remember { Animatable(0f) }
    val haptics = LocalHapticFeedback.current
    val motion = MaterialTheme.motionScheme
    val c = MaterialTheme.colorScheme
    val color by animateColorAsState(listOf(c.primary, c.primaryContainer, c.tertiary)[stage], motion.defaultEffectsSpec(), label = "color")
    LaunchedEffect(stage) {
        if (stage == 1) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(1800, 200, FastOutSlowInEasing))
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            stage = 2
        }
        if (stage == 2) {
            delay(1600)
            stage = 0
        }
    }
    Surface({ if (stage == 0) stage = 1 }, shape = CircleShape, color = color) {
        AnimatedContent(
            stage, contentAlignment = Alignment.Center,
            transitionSpec = {
                (fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.fastSpatialSpec(), 0.5f)) togetherWith fadeOut(motion.fastEffectsSpec()) using
                    SizeTransform(false) { _, _ -> motion.fastSpatialSpec() }
            },
            label = "send",
        ) { s ->
            when (s) {
                0 -> Row(Modifier.height(80.dp).padding(horizontal = 36.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    Sym(R.drawable.sym_send, Modifier.size(28.dp), tint = c.onPrimary)
                    Text(Sample.actions[2], color = c.onPrimary, style = MaterialTheme.typography.titleLargeEmphasized)
                }
                1 -> Box(Modifier.size(80.dp), Alignment.Center) {
                    CircularWavyProgressIndicator({ progress.value }, Modifier.size(56.dp))
                }
                else -> Box(Modifier.size(120.dp, 80.dp), Alignment.Center) {
                    Sym(R.drawable.sym_check, Modifier.size(40.dp), tint = c.onTertiary)
                }
            }
        }
    }
}

private val ContentChange = element(
    name = "Content change",
    icon = R.drawable.sym_pin,
    keywords = "counter digits number roll swap progress check button",
    tile = {
        val numbers = listOf(128, 247, 936, 1024, 583, 72)
        RollingNumber(numbers[beat % numbers.size], MaterialTheme.typography.displayLargeEmphasized, MaterialTheme.colorScheme.primary)
    },
) {
    specimen("AnimatedContent", "slideInVertically", "SizeTransform") {
        var n by remember { mutableIntStateOf(98) }
        Row(Modifier.widthIn(max = 420.dp).fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            FilledTonalIconButton({ if (n > 0) n-- }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_remove, description = "Remove") }
            RollingNumber(n, MaterialTheme.typography.displayLargeEmphasized, MaterialTheme.colorScheme.primary)
            FilledIconButton({ n++ }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_add, description = "Add") }
        }
    }
    specimen("SizeTransform", "CircularWavyProgressIndicator") {
        Box(Modifier.height(96.dp), Alignment.Center) { SendButton() }
    }
    specimen("ContentTransform", "togetherWith") {
        var i by remember { mutableIntStateOf(0) }
        val motion = MaterialTheme.motionScheme
        Button({ i++ }, ButtonDefaults.shapesFor(ButtonDefaults.LargeContainerHeight), Modifier.heightIn(min = ButtonDefaults.LargeContainerHeight)) {
            AnimatedContent(
                i % Sample.filters.size,
                transitionSpec = {
                    (slideInVertically(motion.defaultSpatialSpec()) { it } + fadeIn(motion.defaultEffectsSpec())) togetherWith
                        (slideOutVertically(motion.defaultSpatialSpec()) { -it } + fadeOut(motion.fastEffectsSpec())) using
                        SizeTransform(false) { _, _ -> motion.defaultSpatialSpec() }
                },
                label = "word",
            ) { Text(Sample.filters[it], style = MaterialTheme.typography.headlineSmallEmphasized, softWrap = false) }
        }
    }
    specimen("scaleIn", "scaleOut", "FilledIconToggleButton") {
        val motion = MaterialTheme.motionScheme
        Flow(gap = 16.dp) {
            listOf(
                Triple(R.drawable.sym_play_arrow_fill, R.drawable.sym_pause_fill, "Play"),
                Triple(R.drawable.sym_favorite, R.drawable.sym_favorite_fill, "Favorite"),
                Triple(R.drawable.sym_volume_up_fill, R.drawable.sym_volume_off_fill, "Mute"),
            ).forEach { (off, on, label) ->
                var checked by remember { mutableStateOf(false) }
                FilledIconToggleButton(checked, { checked = it }, IconButtonDefaults.toggleableShapes(), Modifier.size(72.dp)) {
                    AnimatedContent(
                        checked,
                        transitionSpec = {
                            (scaleIn(motion.fastSpatialSpec(), 0.3f) + fadeIn(motion.fastEffectsSpec())) togetherWith
                                (scaleOut(motion.fastSpatialSpec(), 0.3f) + fadeOut(motion.fastEffectsSpec()))
                        },
                        label = "icon",
                    ) { Sym(if (it) on else off, Modifier.size(32.dp), label) }
                }
            }
        }
    }
}

@Composable
private fun ExpandingCard(person: Int, open: Boolean, onClick: () -> Unit) {
    val motion = MaterialTheme.motionScheme
    val corner by animateDpAsState(if (open) 36.dp else 20.dp, motion.defaultSpatialSpec(), label = "corner")
    val color by animateColorAsState(
        if (open) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest, motion.defaultEffectsSpec(), label = "color",
    )
    val turn = animateFloatAsState(if (open) 180f else 0f, motion.defaultSpatialSpec(), label = "turn")
    Surface(onClick, Modifier.fillMaxWidth(), shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)), color = color) {
        Column(Modifier.animateContentSize(motion.defaultSpatialSpec()).padding(16.dp), Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
                PersonPhoto(person, Modifier.size(48.dp).clip(CircleShape), zoom = 0.8f)
                Text(name(person), Modifier.weight(1f), style = MaterialTheme.typography.titleMediumEmphasized)
                Sym(R.drawable.sym_keyboard_arrow_down, Modifier.graphicsLayer { rotationZ = turn.value })
            }
            if (open) Text(Sample.mails[person % Sample.mails.size].snippet, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

private val SizeChange = element(
    name = "Size change",
    icon = R.drawable.sym_expand_content,
    keywords = "expand collapse accordion grow shrink",
    tile = {
        val motion = MaterialTheme.motionScheme
        val rows = listOf(1, 3, 2)
        Surface(Modifier.width(134.dp), RoundedCornerShape(24.dp), MaterialTheme.colorScheme.primaryContainer) {
            Column(Modifier.animateContentSize(motion.defaultSpatialSpec()).padding(10.dp), Arrangement.spacedBy(6.dp)) {
                repeat(rows[beat % 3]) { r ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(3) { i -> PersonPhoto(r * 3 + i, Modifier.weight(1f).height(28.dp).clip(CircleShape), zoom = 0.7f) }
                    }
                }
            }
        }
    },
) {
    specimen("animateContentSize") {
        var open by remember { mutableStateOf(false) }
        Surface({ open = !open }, Modifier.widthIn(max = 480.dp).fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.tertiaryContainer) {
            Text(
                Sample.paragraph, Modifier.padding(20.dp).animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()),
                style = MaterialTheme.typography.titleLarge, maxLines = if (open) 20 else 2, overflow = TextOverflow.Ellipsis,
            )
        }
    }
    specimen("animateDpAsState", "accordion") {
        var open by remember { mutableIntStateOf(0) }
        Column(Modifier.widthIn(max = 480.dp).fillMaxWidth(), Arrangement.spacedBy(6.dp)) {
            repeat(4) { i -> ExpandingCard(i, open == i) { open = if (open == i) -1 else i } }
        }
    }
    specimen("Modifier.weight", "animateFloatAsState") {
        var wide by remember { mutableIntStateOf(1) }
        Row(Modifier.widthIn(max = 560.dp).fillMaxWidth().height(260.dp), Arrangement.spacedBy(8.dp)) {
            repeat(4) { i ->
                val weight by animateFloatAsState(if (i == wide) 3.4f else 1f, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "weight")
                PersonPhoto(
                    i + 9, Modifier.weight(weight.coerceAtLeast(0.1f)).fillMaxHeight().clip(RoundedCornerShape(28.dp)).clickable { wide = i },
                    contentDescription = name(i + 9),
                )
            }
        }
    }
}

private const val MostRows = 6

/** Never more rows than fit, so the list has nothing to scroll and the page keeps the drag. */
@Composable
private fun LivingList() {
    val rows = remember { mutableStateListOf(0, 1, 2, 3) }
    val state = rememberLazyListState()
    val motion = MaterialTheme.motionScheme
    val haptics = LocalHapticFeedback.current
    var held by remember { mutableStateOf<Int?>(null) }
    var pulled by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()
    var landing by remember { mutableStateOf<Job?>(null) }
    // It springs into its place before it goes back to being an ordinary row.
    fun land() {
        landing = scope.launch {
            animate(pulled, 0f, 0f, spring(0.7f, 420f)) { v, _ -> pulled = v }
            held = null
        }
    }
    Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), Arrangement.spacedBy(12.dp), Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilledIconButton(
                { (0..15).firstOrNull { it !in rows }?.let { rows.add(minOf(1, rows.size), it) } }, IconButtonDefaults.shapes(),
                enabled = rows.size < MostRows,
            ) { Sym(R.drawable.sym_add, description = "Add") }
            FilledTonalIconButton({ if (rows.isNotEmpty()) rows.removeAt(rows.size / 2) }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_remove, description = "Remove") }
            FilledTonalIconButton({ rows.shuffle() }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_shuffle, description = "Shuffle") }
        }
        LazyColumn(
            Modifier.fillMaxWidth().height(64.dp * MostRows + 6.dp * (MostRows - 1)), state, userScrollEnabled = false,
            contentPadding = PaddingValues(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(rows, key = { it }) { person ->
                val mine = held == person
                val lift by animateFloatAsState(if (mine) 1f else 0f, motion.fastSpatialSpec(), label = "lift")
                val color by animateColorAsState(
                    if (mine) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest, motion.fastEffectsSpec(), label = "color",
                )
                Surface(
                    Modifier.fillMaxWidth().zIndex(if (mine) 1f else 0f)
                        .then(
                            if (mine) Modifier else Modifier.animateItem(motion.defaultEffectsSpec(), motion.defaultSpatialSpec(), motion.fastEffectsSpec()),
                        )
                        .graphicsLayer {
                            if (mine) translationY = pulled
                            scaleX = 1f + lift * 0.03f
                            scaleY = 1f + lift * 0.03f
                        },
                    RoundedCornerShape((20f + lift * 12f).coerceAtLeast(0f).dp), color,
                ) {
                    Row(Modifier.padding(start = 14.dp, top = 8.dp, bottom = 8.dp, end = 4.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
                        PersonPhoto(person, Modifier.size(48.dp).clip(CircleShape), zoom = 0.8f)
                        Text(
                            name(person), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        Box(
                            Modifier.size(48.dp).keepsTouch().pointerInput(person) {
                                detectDragGestures(
                                    onDragStart = {
                                        landing?.cancel()
                                        if (held != person) pulled = 0f
                                        held = person
                                        haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                                    },
                                    onDragEnd = { land(); haptics.performHapticFeedback(HapticFeedbackType.GestureEnd) },
                                    onDragCancel = { land() },
                                ) { change, by ->
                                    change.consume()
                                    pulled += by.y
                                    val shown = state.layoutInfo.visibleItemsInfo
                                    val me = shown.firstOrNull { it.key == person } ?: return@detectDragGestures
                                    val middle = me.offset + me.size / 2 + pulled
                                    val over = shown.firstOrNull { it.key != person && middle > it.offset && middle < it.offset + it.size } ?: return@detectDragGestures
                                    val from = rows.indexOf(person)
                                    val to = rows.indexOf(over.key as Int)
                                    if (from < 0 || to < 0) return@detectDragGestures
                                    // The first row drags the scroll along when it moves, unless it is told to stay.
                                    if (from == state.firstVisibleItemIndex || to == state.firstVisibleItemIndex) {
                                        state.requestScrollToItem(state.firstVisibleItemIndex, state.firstVisibleItemScrollOffset)
                                    }
                                    rows.add(to, rows.removeAt(from))
                                    pulled += (me.offset - over.offset).toFloat()
                                    haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                }
                            },
                            Alignment.Center,
                        ) { Sym(R.drawable.sym_drag_handle, description = "Reorder") }
                    }
                }
            }
        }
    }
}

private val ListMotion = element(
    name = "List motion",
    icon = R.drawable.sym_reorder,
    keywords = "reorder shuffle add remove stagger drag",
    tile = {
        val orders = listOf(listOf(0, 1, 2), listOf(2, 0, 1), listOf(2, 1, 3), listOf(3, 2, 0), listOf(0, 3, 1))
        val motion = MaterialTheme.motionScheme
        LazyColumn(Modifier.width(138.dp).height(116.dp), userScrollEnabled = false, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(orders[beat % orders.size], key = { it }) { i ->
                val c = MaterialTheme.colorScheme
                Row(
                    Modifier.fillMaxWidth().animateItem(motion.defaultEffectsSpec(), motion.defaultSpatialSpec(), motion.fastEffectsSpec())
                        .height(36.dp).clip(CircleShape).background(listOf(c.primaryContainer, c.tertiaryContainer, c.secondaryContainer, c.primaryFixedDim)[i])
                        .padding(4.dp),
                ) { PersonPhoto(i, Modifier.size(28.dp).clip(CircleShape), zoom = 0.8f) }
            }
        }
    },
) {
    specimen("animateItem", "LazyColumn", bleed = true) { LivingList() }
    specimen("LazyVerticalGrid", "animateItem", bleed = true) {
        val order = remember { mutableStateListOf<Int>().apply { addAll(0..11) } }
        val motion = MaterialTheme.motionScheme
        Column(Modifier.fillMaxWidth().padding(16.dp), Arrangement.spacedBy(16.dp), Alignment.CenterHorizontally) {
            LazyVerticalGrid(
                GridCells.Fixed(4), Modifier.widthIn(max = 420.dp).fillMaxWidth().aspectRatio(4f / 3f), userScrollEnabled = false,
                horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(order, key = { it }) { i ->
                    PersonPhoto(
                        i, Modifier.animateItem(placementSpec = motion.slowSpatialSpec()).aspectRatio(1f).clip(RoundedCornerShape(24.dp)),
                        zoom = 0.5f, contentDescription = name(i),
                    )
                }
            }
            FilledIconButton({ order.shuffle() }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_shuffle, description = "Shuffle") }
        }
    }
    specimen("Animatable", "stagger") {
        var run by remember { mutableIntStateOf(0) }
        Stack(Modifier.widthIn(max = 480.dp).fillMaxWidth(), gap = 16.dp) {
            key(run) {
                Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                    repeat(5) { i ->
                        val rise = remember { Animatable(0f) }
                        LaunchedEffect(Unit) { delay(80L + i * 70L); rise.animateTo(1f, spring(0.62f, 260f)) }
                        SegmentedListItem(
                            {}, ListItemDefaults.segmentedShapes(i, 5),
                            Modifier.graphicsLayer {
                                alpha = (rise.value * 1.6f).coerceIn(0f, 1f)
                                translationY = (1f - rise.value) * 72.dp.toPx()
                                val s = 0.9f + rise.value * 0.1f
                                scaleX = s
                                scaleY = s
                            },
                            leadingContent = { PersonPhoto(i + 4, Modifier.size(44.dp).clip(CircleShape), zoom = 0.8f) },
                            colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
                        ) { Text(name(i + 4)) }
                    }
                }
            }
            PlayButton { run++ }
        }
    }
}

val TransitionElements = listOf(ContainerTransform, SharedAxis, FadeThrough, Visibility, ContentChange, SizeChange, ListMotion)

// Delight

@Composable
private fun Pool(
    shape: Shape, color: Color, indication: IndicationNodeFactory, clip: Boolean = true,
    content: @Composable BoxScope.() -> Unit = {},
) {
    Box(
        Modifier.size(136.dp, 112.dp).then(if (clip) Modifier.clip(shape) else Modifier).background(color, shape)
            .clickable(null, indication) {},
        Alignment.Center, content = content,
    )
}

private val RippleElement = element(
    name = "Ripple",
    icon = R.drawable.sym_water_drop,
    keywords = "touch press feedback indication state layer",
    tile = {
        val touch = remember { MutableInteractionSource() }
        val spots = listOf(0.25f to 0.35f, 0.75f to 0.65f, 0.5f to 0.5f, 0.8f to 0.2f)
        var box by remember { mutableStateOf(IntSize.Zero) }
        LaunchedEffect(beat, box) {
            if (box == IntSize.Zero) return@LaunchedEffect
            val (x, y) = spots[beat % spots.size]
            val press = PressInteraction.Press(Offset(box.width * x, box.height * y))
            touch.emit(press)
            try { delay(650) } finally { touch.tryEmit(PressInteraction.Release(press)) }
        }
        Box(
            Modifier.size(108.dp).onSizeChanged { box = it }.clip(MaterialShapes.Cookie9Sided.toShape())
                .background(MaterialTheme.colorScheme.primary).clickable(touch, ripple(color = MaterialTheme.colorScheme.onPrimary)) {},
        )
    },
) {
    specimen("ripple", "Modifier.clickable") {
        val c = MaterialTheme.colorScheme
        Flow {
            Pool(RoundedCornerShape(28.dp), c.primaryContainer, ripple())
            Pool(RoundedCornerShape(28.dp), c.surfaceContainerHighest, ripple())
        }
    }
    specimen("bounded", "radius") {
        val c = MaterialTheme.colorScheme
        Flow(gap = 32.dp) {
            Pool(CircleShape, Color.Transparent, ripple(bounded = false), false) { Sym(R.drawable.sym_favorite, Modifier.size(40.dp), "Favorite", c.primary) }
            Pool(CircleShape, Color.Transparent, ripple(bounded = false, radius = 36.dp), false) { Sym(R.drawable.sym_star, Modifier.size(40.dp), "Star", c.tertiary) }
        }
    }
    extra("ripple(color)", "ColorProducer") {
        val c = MaterialTheme.colorScheme
        Flow {
            listOf(c.primary, c.tertiary, c.error, c.secondary).forEach { color ->
                Pool(RoundedCornerShape(28.dp), c.surfaceContainerHighest, ripple(color = color))
            }
        }
    }
    extra("toShape", "MaterialShapes") {
        val c = MaterialTheme.colorScheme
        Flow(gap = 16.dp) {
            listOf(
                MaterialShapes.Cookie9Sided to c.primary, MaterialShapes.Clover4Leaf to c.tertiaryContainer,
                MaterialShapes.Sunny to c.secondary, MaterialShapes.Heart to c.error,
            ).forEach { (shape, color) ->
                Box(Modifier.size(128.dp).clip(shape.toShape()).background(color).clickable(null, ripple(color = contentColorFor(color))) {})
            }
        }
    }
    extra("LocalRippleConfiguration", "RippleConfiguration") {
        val c = MaterialTheme.colorScheme
        Flow {
            listOf(RippleConfiguration(c.tertiary), null).forEach { config ->
                CompositionLocalProvider(LocalRippleConfiguration provides config) {
                    OutlinedButton({}) { Text(if (config == null) "None" else "Tertiary") }
                }
            }
        }
    }
}

private class Buzz(val name: String, val type: HapticFeedbackType, val icon: Int, val kicks: List<Float>)

private val Buzzes = listOf(
    Buzz("Confirm", HapticFeedbackType.Confirm, R.drawable.sym_check, listOf(0.4f, 1f)),
    Buzz("Reject", HapticFeedbackType.Reject, R.drawable.sym_close, listOf(1f, -1f, 1f)),
    Buzz("LongPress", HapticFeedbackType.LongPress, R.drawable.sym_touch_long, listOf(1f)),
    Buzz("ToggleOn", HapticFeedbackType.ToggleOn, R.drawable.sym_toggle_on, listOf(0.7f)),
    Buzz("ToggleOff", HapticFeedbackType.ToggleOff, R.drawable.sym_toggle_off, listOf(-0.5f)),
    Buzz("ContextClick", HapticFeedbackType.ContextClick, R.drawable.sym_right_click, listOf(0.6f)),
    Buzz("VirtualKey", HapticFeedbackType.VirtualKey, R.drawable.sym_smart_button, listOf(0.6f)),
    Buzz("KeyboardTap", HapticFeedbackType.KeyboardTap, R.drawable.sym_keyboard, listOf(0.4f)),
    Buzz("TextHandleMove", HapticFeedbackType.TextHandleMove, R.drawable.sym_text_select_move_forward_character, listOf(0.25f)),
    Buzz("SegmentTick", HapticFeedbackType.SegmentTick, R.drawable.sym_linear_scale, listOf(0.35f)),
    Buzz("SegmentFrequentTick", HapticFeedbackType.SegmentFrequentTick, R.drawable.sym_more_horiz, listOf(0.2f)),
    Buzz("GestureThresholdActivate", HapticFeedbackType.GestureThresholdActivate, R.drawable.sym_swipe_up, listOf(0.6f)),
    Buzz("GestureEnd", HapticFeedbackType.GestureEnd, R.drawable.sym_do_not_touch, listOf(-0.4f)),
)

@Composable
private fun BuzzButton(buzz: Buzz) {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val shake = remember { Animatable(0f) }
    Column(Modifier.width(134.dp), Arrangement.spacedBy(6.dp), Alignment.CenterHorizontally) {
        FilledTonalIconButton(
            {
                haptics.performHapticFeedback(buzz.type)
                scope.launch {
                    shake.snapTo(0f)
                    // Each kick is a push on the same spring, as strong as the buzz feels.
                    buzz.kicks.forEach { shake.animateTo(it * 0.5f, spring(0.5f, 6000f), it * 60f) }
                    shake.animateTo(0f, spring(0.18f, 1600f))
                }
            },
            IconButtonDefaults.shapes(), Modifier.size(72.dp),
        ) { Sym(buzz.icon, Modifier.size(30.dp).graphicsLayer { rotationZ = shake.value * 36f }, buzz.name) }
        Text(
            buzz.name.wrappable(), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
        )
    }
}

/** A slider that clicks on every step it passes. */
@Composable
private fun TickSlider(steps: Int, type: HapticFeedbackType) {
    val haptics = LocalHapticFeedback.current
    var at by remember { mutableFloatStateOf(0f) }
    var last by remember { mutableIntStateOf(0) }
    Row(Modifier.widthIn(max = 460.dp).fillMaxWidth(), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
        Slider(
            at,
            {
                at = it
                val step = it.roundToInt()
                if (step != last) {
                    last = step
                    haptics.performHapticFeedback(type)
                }
            },
            Modifier.weight(1f), valueRange = 0f..steps.toFloat(), steps = if (steps <= 10) steps - 1 else 0,
        )
        Box(Modifier.width(56.dp), Alignment.CenterEnd) { RollingNumber(last, MaterialTheme.typography.headlineSmallEmphasized) }
    }
}

private val Haptics = element(
    name = "Haptics",
    icon = R.drawable.sym_vibration,
    keywords = "vibration vibrate buzz tick feedback",
    tile = {
        val shake = remember { Animatable(0f) }
        val ring = remember { Animatable(1f) }
        LaunchedEffect(beat) {
            launch { ring.snapTo(0f); ring.animateTo(1f, tween(900, easing = EaseOutCubic)) }
            shake.animateTo(0f, spring(0.12f, 2600f), 90f)
        }
        val c = MaterialTheme.colorScheme
        Box(
            Modifier.size(120.dp).drawBehind {
                for (k in 0..1) {
                    val r = (ring.value - k * 0.2f).coerceIn(0f, 1f)
                    drawCircle(c.primary.copy(alpha = (1f - r) * 0.5f), size.minDimension / 2 * (0.5f + r * 0.5f), style = Stroke(4.dp.toPx() * (1f - r)))
                }
            },
            Alignment.Center,
        ) {
            Box(
                Modifier.graphicsLayer { rotationZ = shake.value * 14f }.size(44.dp, 76.dp).clip(RoundedCornerShape(14.dp)).background(c.primaryContainer),
                Alignment.Center,
            ) { Sym(R.drawable.sym_favorite_fill, tint = c.primary) }
        }
    },
) {
    specimen(
        "HapticFeedbackType", "performHapticFeedback", "Confirm", "Reject", "LongPress", "ToggleOn", "ToggleOff", "ContextClick", "VirtualKey",
        "KeyboardTap", "TextHandleMove", "SegmentTick", "SegmentFrequentTick", "GestureThresholdActivate", "GestureEnd",
    ) { Flow(gap = 12.dp) { Buzzes.forEach { BuzzButton(it) } } }
    specimen("SegmentTick", "Slider") { TickSlider(10, HapticFeedbackType.SegmentTick) }
    specimen("SegmentFrequentTick", "Slider") { TickSlider(100, HapticFeedbackType.SegmentFrequentTick) }
}

private fun PagerState.away(page: Int) = (currentPage - page) + currentPageOffsetFraction

/** A photo that leans with the finger, its layers sliding by their depth. */
@Composable
private fun TiltCard() {
    val scope = rememberCoroutineScope()
    val lean = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    Box(
        Modifier.size(260.dp, 330.dp)
            .pointerInput(Unit) {
                finger { at ->
                    val to = if (at == null) Offset.Zero else Offset(
                        (at.x / size.width * 2f - 1f).coerceIn(-1.2f, 1.2f), (at.y / size.height * 2f - 1f).coerceIn(-1.2f, 1.2f),
                    )
                    scope.launch { lean.animateTo(to, if (at == null) spring(0.3f, 180f) else spring(0.7f, 500f)) }
                }
            }
            .graphicsLayer {
                rotationY = lean.value.x * 14f
                rotationX = -lean.value.y * 14f
                cameraDistance = 14f * density
                shadowElevation = 10.dp.toPx()
                shape = RoundedCornerShape(36.dp)
                clip = true
            },
    ) {
        PersonPhoto(
            13,
            Modifier.fillMaxSize().graphicsLayer {
                scaleX = 1.18f
                scaleY = 1.18f
                translationX = -lean.value.x * 18.dp.toPx()
                translationY = -lean.value.y * 18.dp.toPx()
            },
            contentDescription = name(13),
        )
        Surface(
            Modifier.align(Alignment.BottomStart).padding(20.dp).graphicsLayer {
                translationX = lean.value.x * 14.dp.toPx()
                translationY = lean.value.y * 14.dp.toPx()
            },
            CircleShape, MaterialTheme.colorScheme.surface,
        ) { Text(name(13), Modifier.padding(horizontal = 18.dp, vertical = 10.dp), style = MaterialTheme.typography.titleMediumEmphasized) }
    }
}

private val Parallax = element(
    name = "Parallax",
    icon = R.drawable.sym_layers,
    keywords = "depth scroll photo tilt 3d",
    tile = {
        val state = rememberPagerState { 6 }
        LaunchedEffect(beat) { state.animateScrollToPage(beat % 6, animationSpec = spring(0.9f, 60f)) }
        ParallaxPager(state, 0, 110.dp, 28.dp, 6.dp)
    },
) {
    specimen("HorizontalPager", "getOffsetDistanceInPages", bleed = true) {
        val state = rememberPagerState { 8 }
        Box(Modifier.padding(vertical = 20.dp)) { ParallaxPager(state, 2, 320.dp, 32.dp, 12.dp) }
    }
    screen("LazyListLayoutInfo", "LazyColumn") {
        val state = rememberLazyListState()
        LazyColumn(
            Modifier.fillMaxSize(), state, contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 16.dp + LocalNavBar.current), verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(8) { i ->
                Box(Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(28.dp))) {
                    PersonPhoto(
                        i + 5,
                        Modifier.fillMaxWidth().requiredHeight(300.dp).graphicsLayer {
                            val info = state.layoutInfo
                            val me = info.visibleItemsInfo.firstOrNull { it.index == i } ?: return@graphicsLayer
                            val middle = (info.viewportStartOffset + info.viewportEndOffset) / 2f
                            val off = (me.offset + me.size / 2f - middle) / info.viewportSize.height
                            translationY = (-off * 90.dp.toPx()).coerceIn(-60.dp.toPx(), 60.dp.toPx())
                        },
                        contentDescription = name(i + 5),
                    )
                }
            }
        }
    }
    screen("rotationX", "rotationY", "cameraDistance") { Box(Modifier.fillMaxSize(), Alignment.Center) { TiltCard() } }
}

/** Each photo is wider than its window and moves slower than the page it is on. */
@Composable
private fun ParallaxPager(state: PagerState, first: Int, height: Dp, corner: Dp, gap: Dp) {
    HorizontalPager(state, Modifier.fillMaxWidth(), PaddingValues(horizontal = corner), pageSpacing = gap) { page ->
        Box(Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(corner)), Alignment.Center) {
            PersonPhoto(
                page + first,
                Modifier.fillMaxSize().graphicsLayer {
                    scaleX = 1.34f
                    scaleY = 1.34f
                    translationX = state.away(page).coerceIn(-1f, 1f) * size.width * 0.17f * 2f
                },
                contentDescription = name(page + first),
            )
        }
    }
}

private enum class Turn(val label: String) { Cube("Cube"), Depth("Depth"), Stack("Stack"), Flip("Flip") }

/** Dots that stretch into the one being turned to. */
@Composable
private fun MorphDots(state: PagerState, vertical: Boolean = false) {
    val c = MaterialTheme.colorScheme
    val morph = remember { Morph(MaterialShapes.Circle, MaterialShapes.Cookie9Sided) }
    @Composable
    fun Dot(i: Int) {
        Box(
            Modifier.size(28.dp).drawWithCache {
                val shape = ShapePath()
                onDrawBehind {
                    val near = (1f - abs(state.away(i))).coerceIn(0f, 1f)
                    drawPath(shape.load(morph, near).fit(size, 0.34f + near * 0.5f, state.away(i) * 180f), lerp(c.outlineVariant, c.primary, near))
                }
            },
        )
    }
    if (vertical) Column { repeat(state.pageCount) { Dot(it) } } else Row { repeat(state.pageCount) { Dot(it) } }
}

@Composable
private fun TurningPager() {
    var turn by remember { mutableStateOf(Turn.Cube) }
    val state = rememberPagerState { 7 }
    Column(Modifier.fillMaxWidth().padding(vertical = 20.dp), Arrangement.spacedBy(16.dp), Alignment.CenterHorizontally) {
        Choice(Turn.entries.map { it.label }, turn.ordinal) { turn = Turn.entries[it] }
        HorizontalPager(state, Modifier.fillMaxWidth(), PaddingValues(horizontal = 48.dp), beyondViewportPageCount = 2) { page ->
            PersonPhoto(
                page + 1,
                Modifier.zIndex(if (turn == Turn.Stack || turn == Turn.Depth) -page.toFloat() else 0f).fillMaxWidth().height(320.dp).graphicsLayer {
                    // Above 0 the page has gone to the left, below 0 it is still to come.
                    val off = state.away(page)
                    val far = abs(off).coerceAtMost(1f)
                    cameraDistance = 18f * density
                    when (turn) {
                        Turn.Cube -> {
                            transformOrigin = TransformOrigin(if (off < 0) 0f else 1f, 0.5f)
                            rotationY = -off.coerceIn(-1f, 1f) * 72f
                        }
                        Turn.Depth -> if (off < 0) {
                            translationX = off * size.width
                            scaleX = 1f - far * 0.25f
                            scaleY = scaleX
                            alpha = 1f - far
                        }
                        Turn.Stack -> if (off < 0) {
                            val back = (-off).coerceAtMost(3f)
                            translationX = off * size.width + back * 18.dp.toPx()
                            scaleX = 1f - back * 0.08f
                            scaleY = scaleX
                            alpha = (3f - back).coerceIn(0f, 1f)
                        } else {
                            rotationZ = -off * 10f
                        }
                        Turn.Flip -> {
                            translationX = off * size.width
                            rotationY = off * 180f
                            alpha = if (abs(off) < 0.5f) 1f else 0f
                        }
                    }
                    shape = RoundedCornerShape(32.dp)
                    clip = true
                },
                contentDescription = name(page + 1),
            )
        }
        MorphDots(state)
    }
}

private val PagerElement = element(
    name = "Pager",
    icon = R.drawable.sym_view_carousel,
    keywords = "swipe pages carousel indicator dots cube",
    tile = {
        val state = rememberPagerState { 4 }
        LaunchedEffect(beat) { state.animateScrollToPage(beat % 4, animationSpec = spring(0.8f, 110f)) }
        Stack(gap = 4.dp) {
            HorizontalPager(state, Modifier.fillMaxWidth(), PaddingValues(horizontal = 42.dp)) { page ->
                PersonPhoto(
                    page + 2,
                    Modifier.fillMaxWidth().height(88.dp).graphicsLayer {
                        val off = state.away(page).coerceIn(-1f, 1f)
                        cameraDistance = 14f * density
                        rotationY = -off * 40f
                        val s = 1f - abs(off) * 0.16f
                        scaleX = s
                        scaleY = s
                    }.clip(RoundedCornerShape(22.dp)),
                    zoom = 0.4f,
                )
            }
            MorphDots(state)
        }
    },
) {
    specimen("HorizontalPager", "PagerState", "currentPageOffsetFraction", bleed = true) { TurningPager() }
    screen("VerticalPager") {
        val state = rememberPagerState { 5 }
        Box(Modifier.fillMaxSize()) {
            VerticalPager(state, Modifier.fillMaxSize(), PaddingValues(vertical = 36.dp), pageSpacing = 12.dp) { page ->
                PersonPhoto(
                    page + 8,
                    Modifier.fillMaxSize().padding(start = 20.dp, end = 60.dp).graphicsLayer {
                        val off = state.away(page).coerceIn(-1f, 1f)
                        cameraDistance = 16f * density
                        rotationX = off * 28f
                        val s = 1f - abs(off) * 0.1f
                        scaleX = s
                        scaleY = s
                    }.clip(RoundedCornerShape(36.dp)),
                    contentDescription = name(page + 8),
                )
            }
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 16.dp)) { MorphDots(state, vertical = true) }
        }
    }
    extra("PageSize.Fixed", "PageSize.Fill", bleed = true) {
        val state = rememberPagerState { 12 }
        HorizontalPager(
            state, Modifier.fillMaxWidth().padding(vertical = 20.dp), PaddingValues(horizontal = 16.dp), PageSize.Fixed(132.dp), pageSpacing = 8.dp,
        ) { page ->
            PersonPhoto(
                page, Modifier.fillMaxWidth().height(190.dp).graphicsLayer {
                    val near = (1f - abs(state.away(page)) * 0.5f).coerceIn(0f, 1f)
                    scaleX = 0.9f + near * 0.1f
                    scaleY = 0.86f + near * 0.14f
                }.clip(RoundedCornerShape(28.dp)),
                contentDescription = name(page),
            )
        }
    }
}

/** Pinch, turn and move with two fingers. One finger moves it once it is zoomed in, and scrolls the page until then. */
@Composable
private fun PinchPhoto() {
    val scope = rememberCoroutineScope()
    val zoom = remember { Animatable(1f) }
    val turn = remember { Animatable(0f) }
    val pan = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val state = rememberTransformableState { by, move, spin ->
        scope.launch { zoom.snapTo((zoom.value * by).coerceIn(0.6f, 6f)) }
        scope.launch { turn.snapTo(turn.value + spin) }
        scope.launch { pan.snapTo(pan.value + move) }
    }
    val back = spring<Float>(0.6f, 260f)
    fun home() {
        scope.launch { zoom.animateTo(1f, back) }
        scope.launch { turn.animateTo((turn.value / 360f).roundToInt() * 360f, back) }
        scope.launch { pan.animateTo(Offset.Zero, spring(0.6f, 260f)) }
    }
    var room by remember { mutableStateOf(IntSize.Zero) }
    LaunchedEffect(state.isTransformInProgress) {
        if (state.isTransformInProgress) return@LaunchedEffect
        if (zoom.value < 1.02f) return@LaunchedEffect home()
        // Let go of further out than its own edge, it comes back to the edge.
        val x = room.width * (zoom.value - 1f) / 2
        val y = room.height * (zoom.value - 1f) / 2
        val at = pan.value
        pan.animateTo(Offset(at.x.coerceIn(-x, x), at.y.coerceIn(-y, y)), spring(0.8f, 260f))
    }
    Box(
        Modifier.fillMaxWidth().height(380.dp).onSizeChanged { room = it }.clipToBounds()
            .transformable(state, canPan = { zoom.value > 1.02f })
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { at ->
                        if (zoom.value > 1.05f) home()
                        else {
                            val middle = Offset(size.width / 2f, size.height / 2f)
                            scope.launch { zoom.animateTo(2.6f, back) }
                            scope.launch { pan.animateTo((middle - at) * 1.6f, spring(0.6f, 260f)) }
                        }
                    },
                )
            },
        Alignment.Center,
    ) {
        PersonPhoto(
            14,
            Modifier.fillMaxSize().graphicsLayer {
                scaleX = zoom.value
                scaleY = zoom.value
                rotationZ = turn.value
                translationX = pan.value.x
                translationY = pan.value.y
            }.padding(16.dp).clip(RoundedCornerShape(28.dp)),
            contentDescription = name(14),
        )
    }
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

/** Fills while it is held and turns into something else when it is full. */
@Composable
private fun HoldShape() {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val fill = remember { Animatable(0f) }
    val trail = remember { ShapeTrail(MaterialShapes.Circle) }
    val squash = remember { Animatable(1f) }
    val shapes = remember {
        listOf(MaterialShapes.Cookie9Sided, MaterialShapes.Heart, MaterialShapes.Clover4Leaf, MaterialShapes.SoftBurst, MaterialShapes.Circle)
    }
    var count by remember { mutableIntStateOf(0) }
    val c = MaterialTheme.colorScheme
    Box(
        Modifier.size(196.dp).pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    val filling = scope.launch {
                        launch { squash.animateTo(0.88f, spring(0.6f, 300f)) }
                        fill.animateTo(1f, tween(((1f - fill.value) * 900).toInt(), easing = LinearEasing))
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        val to = shapes[count++ % shapes.size]
                        // These two run to their end even when the next press stops the rest.
                        scope.launch { trail.go(to) }
                        scope.launch { squash.animateTo(1f, spring(0.3f, 380f)) }
                        fill.animateTo(0f, tween(420, easing = EaseOutCubic))
                    }
                    tryAwaitRelease()
                    if (fill.isRunning && fill.targetValue == 1f) {
                        filling.cancel()
                        scope.launch { fill.animateTo(0f, spring(1f, 300f)) }
                        scope.launch { squash.animateTo(1f, spring(0.35f, 400f)) }
                    }
                },
            )
        }.graphicsLayer { scaleX = squash.value; scaleY = squash.value },
        Alignment.Center,
    ) {
        Box(Modifier.fillMaxSize().ink(trail, c.primaryContainer) { trail.steps * 180f })
        Box(Modifier.fillMaxSize().ink(trail, c.primary, scale = { fill.value }) { trail.steps * 180f })
        Sym(R.drawable.sym_touch_long, Modifier.size(44.dp), "Hold", lerp(c.onPrimaryContainer, c.onPrimary, (fill.value * 2f).coerceIn(0f, 1f)))
    }
}

private val Gestures = element(
    name = "Gestures",
    icon = R.drawable.sym_pinch,
    keywords = "zoom rotate pan double tap long press hold like",
    tile = {
        val m = MaterialTheme.motionScheme
        val poses = listOf(Triple(1f, 0f, 0f), Triple(1.45f, 14f, 10f), Triple(0.8f, -18f, 0f), Triple(1.7f, 0f, -16f))
        val (s, r, x) = poses[beat % poses.size]
        val zoom = animateFloatAsState(s, m.slowSpatialSpec(), label = "zoom")
        val turn = animateFloatAsState(r, m.slowSpatialSpec(), label = "turn")
        val pan = animateFloatAsState(x, m.slowSpatialSpec(), label = "pan")
        val c = MaterialTheme.colorScheme
        Box(Modifier.fillMaxSize(), Alignment.Center) {
            PersonPhoto(
                6,
                Modifier.size(80.dp).graphicsLayer {
                    scaleX = zoom.value
                    scaleY = zoom.value
                    rotationZ = turn.value
                    translationX = pan.value.dp.toPx()
                }.clip(RoundedCornerShape(20.dp)),
                zoom = 0.4f,
            )
            // The two fingers doing it.
            Box(
                Modifier.fillMaxSize().drawBehind {
                    val far = 34.dp.toPx() * zoom.value * 0.8f
                    val a = Math.toRadians(turn.value * 1.0 - 45.0)
                    val by = Offset((cos(a) * far).toFloat(), (sin(a) * far).toFloat())
                    val middle = center + Offset(pan.value.dp.toPx(), 0f)
                    for (p in listOf(middle + by, middle - by)) {
                        drawCircle(c.primary.copy(alpha = 0.35f), 13.dp.toPx(), p)
                        drawCircle(c.primaryContainer, 9.dp.toPx(), p)
                    }
                },
            )
        }
    },
) {
    specimen("transformable", "rememberTransformableState", "pinch", bleed = true) { PinchPhoto() }
    specimen("onDoubleTap", "detectTapGestures") { DoubleTapHeart() }
    specimen("tryAwaitRelease", "onPress", "detectTapGestures") { HoldShape() }
}

val DelightElements = listOf(RippleElement, Haptics, Parallax, PagerElement, Gestures)
