package com.marcusrosado.showroom.elements

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.zIndex
import androidx.graphics.shapes.Cubic
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.MutableCubic
import androidx.graphics.shapes.RoundedPolygon
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.element
import com.marcusrosado.showroom.ui.Flow
import com.marcusrosado.showroom.ui.PersonPhoto
import com.marcusrosado.showroom.ui.Stack
import com.marcusrosado.showroom.ui.Sym
import com.marcusrosado.showroom.ui.Tag
import com.marcusrosado.showroom.ui.quietClick
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** The spring the loading indicator morphs with. The fine threshold keeps a full turn from ending in a jump. */
internal val ShapeSpring: AnimationSpec<Float> = spring(0.6f, 200f, 0.0005f)

/** The library's unit shapes as one path that is filled again for every frame instead of made anew. */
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

/**
 * A shape that can be told to become another at any moment. Every order is queued behind the last
 * and one spring runs through all of them, so quick taps never make it jump.
 */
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

/** Fills the place with the shape. */
internal fun Modifier.ink(
    trail: ShapeTrail,
    color: Color,
    scale: () -> Float = { 1f },
    turn: () -> Float = { 0f },
): Modifier = drawWithCache {
    val shape = ShapePath()
    onDrawBehind { drawPath(trail.load(shape).fit(size, scale(), turn()), color) }
}

/** Cuts the content to the shape. [turn] turns the cut and leaves the picture upright. */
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

/** Follows a finger from the first touch, over the shapes, without giving the drag to the page. */
internal suspend fun PointerInputScope.finger(move: (Offset?) -> Unit) = awaitEachGesture {
    val down = awaitFirstDown()
    down.consume()
    move(down.position)
    drag(down.id) { it.consume(); move(it.position) }
    move(null)
}

/**
 * The same for what only cares how far across the finger is. Up and down still scrolls the page.
 * [onMeant] is called once the touch is a tap, a hold or a drag across, and not the start of a scroll.
 */
internal suspend fun PointerInputScope.fingerAcross(onMeant: () -> Unit = {}, move: (Offset?) -> Unit) = awaitEachGesture {
    val down = awaitFirstDown()
    down.consume()
    move(down.position)
    var start: PointerInputChange? = null
    val decided = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
        start = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
        true
    }
    if (decided == null) {
        onMeant()
        start = awaitHorizontalTouchSlopOrCancellation(down.id) { change, _ -> change.consume() }
    }
    val across = start
    if (across != null) {
        onMeant()
        move(across.position)
        horizontalDrag(across.id) { it.consume(); move(it.position) }
    } else if (currentEvent.changes.none { it.pressed || it.isConsumed }) {
        onMeant()
    }
    move(null)
}

internal suspend fun Animatable<Float, *>.squash(low: Float = 0.7f) {
    animateTo(low, spring(1f, 2400f))
    animateTo(1f, spring(0.34f, 420f))
}

/**
 * What a tap does to something that has to stay what it is: a whole turn and a squash. Every tap adds
 * one more turn to where it is going, so quick taps wind it up and it still lands the way it was.
 */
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

private class Named(val name: String, val shape: RoundedPolygon)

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

private fun family(vararg names: String): List<Named> = names.map { n -> Every.first { it.name == n } }

private val Cookies by lazy { family("Cookie4Sided", "Cookie6Sided", "Cookie7Sided", "Cookie9Sided", "Cookie12Sided") }
private val Clovers by lazy { family("Clover4Leaf", "Clover8Leaf", "Flower", "Puffy", "PuffyDiamond") }
private val Bursts by lazy { family("Sunny", "VerySunny", "Burst", "SoftBurst", "Boom", "SoftBoom") }
private val Round by lazy { family("Circle", "Oval", "Pill", "SemiCircle", "Square", "Slanted", "Arch", "Fan") }
private val Angular by lazy { family("Triangle", "Diamond", "Pentagon", "Gem", "Arrow", "ClamShell") }
private val Other by lazy { family("Heart", "Ghostish", "Bun", "PixelCircle", "PixelTriangle") }

/** Shapes that cut a face well and look far apart from each other. */
private val Masks by lazy {
    family(
        "Cookie9Sided", "Clover4Leaf", "SoftBurst", "Arch", "Flower", "Pentagon", "Sunny", "Pill",
        "Cookie4Sided", "Gem", "Heart", "PuffyDiamond", "Clover8Leaf", "Cookie6Sided", "SoftBoom", "Circle",
    )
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

/** Runs from 0 to 1 and starts over, for as long as it is on screen. */
@Composable
private fun rememberRound(millis: Int): State<Float> =
    rememberInfiniteTransition(label = "round").animateFloat(
        0f, 1f, infiniteRepeatable(tween(millis, easing = LinearEasing)), label = "round",
    )

private enum class Habit { Still, Gear, Sway, Pulse, Hop }

private fun wave(at: Float) = sin(at * 2f * PI.toFloat())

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

@Composable
private fun Family(shapes: List<Named>, habit: Habit) {
    val round = rememberRound(16_000)
    Flow(gap = 10.dp) {
        shapes.forEachIndexed { i, shape -> LiveShape(shape, i, 84.dp, ink(i), habit, round) }
    }
}

private val ShapeLibrary = element(
    name = "Material shapes",
    icon = R.drawable.sym_interests,
    wide = true,
    keywords = "polygon cookie clover burst flower heart pixel",
    tile = {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp), Arrangement.spacedBy(10.dp)) {
            repeat(2) { row ->
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    repeat(5) { col ->
                        val i = row * 5 + col
                        val at = i * 13 + beat * 4
                        val trail = remember { ShapeTrail(Every[(i * 13).mod(Every.size)].shape) }
                        LaunchedEffect(at) {
                            delay(col * 60L + row * 90L)
                            trail.go(Every[at.mod(Every.size)].shape)
                        }
                        Box(Modifier.size(54.dp).ink(trail, ink(i + row), scale = { 0.96f }) { trail.steps * 360f })
                    }
                }
            }
        }
    },
) {
    specimen("MaterialShapes") {
        Flow(gap = 8.dp) {
            Every.forEachIndexed { i, shape -> LiveShape(shape, i, 68.dp, ink(i), named = true) }
        }
    }
    extra("Cookies", "Cookie4Sided", "Cookie6Sided", "Cookie7Sided", "Cookie9Sided", "Cookie12Sided") {
        Family(Cookies, Habit.Gear)
    }
    extra("Clovers", "Clover4Leaf", "Clover8Leaf", "Flower", "Puffy", "PuffyDiamond") { Family(Clovers, Habit.Sway) }
    extra("Bursts", "Sunny", "VerySunny", "Burst", "SoftBurst", "Boom", "SoftBoom") { Family(Bursts, Habit.Pulse) }
    extra("Round", "Circle", "Oval", "Pill", "SemiCircle", "Square", "Slanted", "Arch", "Fan") { Family(Round, Habit.Sway) }
    extra("Angular", "Triangle", "Diamond", "Pentagon", "Gem", "Arrow", "ClamShell") { Family(Angular, Habit.Sway) }
    extra("Other", "Heart", "Ghostish", "Bun", "PixelCircle", "PixelTriangle") { Family(Other, Habit.Hop) }
}

@Composable
private fun MaskedPhoto(person: Int, mask: Int, modifier: Modifier, zoom: Float = 0.6f, turn: () -> Float = { 0f }) {
    val scope = rememberCoroutineScope()
    val trail = remember { ShapeTrail(Masks[mask].shape) }
    val twirl = remember { Twirl() }
    PersonPhoto(
        person,
        modifier
            .quietClick { twirl.play(scope, 0.82f) }
            .graphicsLayer { scaleX = twirl.squeeze; scaleY = twirl.squeeze }
            .cut(trail) { turn() + twirl.turns * 360f },
        zoom = zoom,
        contentDescription = Sample.people[person.mod(Sample.people.size)].name,
    )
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

private val ShapeMasks = element(
    name = "Shape masks",
    icon = R.drawable.sym_photo_library,
    keywords = "photo picture clip crop avatar",
    tile = {
        val trail = remember { ShapeTrail(Masks[0].shape) }
        val back = remember { ShapeTrail(Masks[0].shape) }
        LaunchedEffect(beat) {
            val to = Masks[beat.mod(Masks.size)].shape
            launch { back.go(to, spring(0.5f, 90f, 0.0005f)) }
            trail.go(to)
        }
        Box(Modifier.size(118.dp), Alignment.Center) {
            Box(Modifier.fillMaxSize().ink(back, MaterialTheme.colorScheme.tertiaryContainer) { 14f })
            PersonPhoto(1, Modifier.size(104.dp).cut(trail), zoom = 0.6f)
        }
    },
) {
    specimen("Morph", "RoundedPolygon", "clipPath") { HeroMask() }
    specimen("MaterialShapes") {
        Flow(gap = 12.dp) { repeat(12) { i -> MaskedPhoto(i + 1, i, Modifier.size(88.dp)) } }
    }
    extra("rememberInfiniteTransition") {
        val round = rememberRound(14_000)
        Flow(gap = 16.dp) {
            listOf(0 to 1f, 4 to -1f, 6 to 2f).forEachIndexed { i, (shape, way) ->
                MaskedPhoto(i + 5, shape, Modifier.size(128.dp), turn = { round.value * 360f * way })
            }
        }
    }
    specimen("RoundedPolygon.toShape", "toShape") {
        Flow(gap = 16.dp) {
            var liked by remember { mutableStateOf(false) }
            FilledIconToggleButton(liked, { liked = it }, Modifier.size(80.dp), shape = MaterialShapes.Cookie9Sided.toShape()) {
                Sym(if (liked) R.drawable.sym_favorite_fill else R.drawable.sym_favorite, Modifier.size(32.dp), "Favorite")
            }
            FilledTonalIconButton({}, Modifier.size(80.dp), shape = MaterialShapes.Clover4Leaf.toShape()) {
                Sym(R.drawable.sym_edit, Modifier.size(32.dp), "Edit")
            }
            FloatingActionButton({}, Modifier.size(80.dp), shape = MaterialShapes.Sunny.toShape()) {
                Sym(R.drawable.sym_add, Modifier.size(32.dp), "Add")
            }
            Surface(
                Modifier.size(80.dp), shape = MaterialShapes.Pentagon.toShape(), color = MaterialTheme.colorScheme.tertiary,
            ) { Box(contentAlignment = Alignment.Center) { Text("5", style = MaterialTheme.typography.headlineLargeEmphasized) } }
        }
    }
    extra("startAngle") {
        var angle by remember { mutableFloatStateOf(1f) }
        Stack(gap = 20.dp) {
            Flow(gap = 16.dp) {
                listOf(MaterialShapes.Arch, MaterialShapes.Slanted).forEachIndexed { i, shape ->
                    PersonPhoto(i + 8, Modifier.size(120.dp).clip(shape.toShape(angle.roundToInt())), zoom = 0.6f)
                }
            }
            Slider(angle, { angle = it }, Modifier.widthIn(max = 420.dp), valueRange = 1f..360f)
            Tag("${angle.roundToInt()}°")
        }
    }
}

private class Corner(val name: String, val shape: Shape, val radius: Dp?)

@Composable
private fun corners(): List<Corner> {
    val density = LocalDensity.current
    val s = MaterialTheme.shapes
    return remember(s, density) {
        fun named(name: String, shape: CornerBasedShape) =
            Corner(name, shape, with(density) { shape.topStart.toPx(Size(4000f, 4000f), this).toDp() })
        listOf(
            Corner("none", s.none, 0.dp),
            named("extraSmall", s.extraSmall),
            named("small", s.small),
            named("medium", s.medium),
            named("large", s.large),
            named("largeIncreased", s.largeIncreased),
            named("extraLarge", s.extraLarge),
            named("extraLargeIncreased", s.extraLargeIncreased),
            named("extraExtraLarge", s.extraExtraLarge),
            Corner("full", s.full, null),
        )
    }
}

private val Corner.value: String get() = radius?.let { "${it.value.roundToInt()} dp" } ?: "50%"

@Composable
private fun CornerBlock(corner: Corner, color: Color) {
    val touch = remember { MutableInteractionSource() }
    val pressed by touch.collectIsPressedAsState()
    val rest = corner.radius ?: 44.dp
    val radius by animateDpAsState(
        if (pressed) (if (rest > 24.dp) 4.dp else 44.dp) else rest,
        MaterialTheme.motionScheme.fastSpatialSpec(), label = "corner",
    )
    // A quick tap never counts as pressed in something that scrolls, so it is shown for a while after it.
    var taps by remember { mutableIntStateOf(0) }
    var tapped by remember { mutableStateOf(false) }
    LaunchedEffect(taps) {
        if (taps == 0) return@LaunchedEffect
        tapped = true
        delay(1000)
        tapped = false
    }
    val shown = pressed || tapped
    val value by animateFloatAsState(if (shown) 1f else 0f, tween(if (shown) 80 else 500), label = "value")
    Column(Modifier.width(134.dp), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
        Box(
            Modifier.fillMaxWidth().height(88.dp).clip(RoundedCornerShape(radius.coerceAtLeast(0.dp)))
                .background(color).clickable(touch, ripple()) { taps++ },
            Alignment.Center,
        ) { Tag(corner.value, Modifier.graphicsLayer { alpha = value }, contentColorFor(color)) }
        Tag(corner.name)
    }
}

@Composable
private fun CornerDial() {
    val steps = corners()
    var at by remember { mutableIntStateOf(6) }
    val radius by animateDpAsState(steps[at].radius ?: 110.dp, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "radius")
    Stack(gap = 16.dp) {
        PersonPhoto(
            3, Modifier.widthIn(max = 420.dp).fillMaxWidth().height(220.dp).clip(RoundedCornerShape(radius.coerceAtLeast(0.dp))),
        )
        Slider(at.toFloat(), { at = it.roundToInt() }, Modifier.widthIn(max = 420.dp), valueRange = 0f..9f, steps = 8)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(steps[at].name, style = MaterialTheme.typography.labelLargeEmphasized)
            Tag(steps[at].value)
        }
    }
}

/** Four corners of their own. A tap sends each corner's size all the way round and back to where it was. */
@Composable
private fun UnevenBlock(sizes: List<Dp>, color: Color, cut: Boolean = false, content: @Composable BoxScope.() -> Unit = {}) {
    val scope = rememberCoroutineScope()
    val twirl = remember { Twirl() }
    Box(
        Modifier.size(120.dp, 96.dp)
            .graphicsLayer {
                scaleX = twirl.squeeze
                scaleY = twirl.squeeze
                val gone = twirl.turns * 4
                val whole = floor(gone)
                fun corner(i: Int): Dp {
                    val from = i - whole.toInt()
                    return lerp(sizes[from.mod(4)], sizes[(from - 1).mod(4)], gone - whole)
                }
                shape = if (cut) CutCornerShape(corner(0), corner(1), corner(2), corner(3))
                else RoundedCornerShape(corner(0), corner(1), corner(2), corner(3))
                clip = true
            }
            .background(color).clickable { twirl.play(scope, 0.88f) },
        Alignment.Center, content = content,
    )
}

private val CornerScale = element(
    name = "Corner scale",
    icon = R.drawable.sym_rounded_corner,
    keywords = "radius rounded shapes none small medium large full",
    tile = {
        val radii = listOf(0.dp, 8.dp, 16.dp, 28.dp, 48.dp, 56.dp, 28.dp, 12.dp)
        val radius by animateDpAsState(radii[beat % radii.size], MaterialTheme.motionScheme.slowSpatialSpec(), label = "radius")
        val c = MaterialTheme.colorScheme
        Box(contentAlignment = Alignment.Center) {
            listOf(c.primaryContainer, c.primary, c.onPrimary).forEachIndexed { i, color ->
                val inset = 18.dp * i
                Box(
                    Modifier.size(112.dp - inset * 2)
                        .clip(RoundedCornerShape((radius - inset).coerceAtLeast(if (radius > 2.dp) 4.dp else 0.dp)))
                        .background(color),
                )
            }
        }
    },
) {
    specimen("MaterialTheme.shapes", "Shapes", "ShapeDefaults", "largeIncreased", "extraLargeIncreased", "extraExtraLarge") {
        Flow(gap = 14.dp) { corners().forEachIndexed { i, c -> CornerBlock(c, ink(i)) } }
    }
    specimen("CornerBasedShape", "RoundedCornerShape") { CornerDial() }
    specimen("RoundedCornerShape", "topStart", "bottomEnd") {
        Flow {
            UnevenBlock(listOf(28.dp, 28.dp, 28.dp, 4.dp), ink(0))
            UnevenBlock(listOf(48.dp, 4.dp, 48.dp, 4.dp), ink(1))
            UnevenBlock(listOf(32.dp, 32.dp, 0.dp, 0.dp), ink(2))
            UnevenBlock(listOf(48.dp, 0.dp, 0.dp, 0.dp), ink(3))
            UnevenBlock(listOf(48.dp, 24.dp, 12.dp, 4.dp), ink(4))
            UnevenBlock(listOf(40.dp, 8.dp, 40.dp, 40.dp), ink(1)) { PersonPhoto(6, Modifier.fillMaxSize(), zoom = 0.3f) }
        }
    }
    extra("CutCornerShape") {
        Flow {
            UnevenBlock(listOf(24.dp, 24.dp, 24.dp, 24.dp), ink(2), cut = true)
            UnevenBlock(listOf(40.dp, 0.dp, 40.dp, 0.dp), ink(0), cut = true)
            UnevenBlock(listOf(0.dp, 48.dp, 0.dp, 0.dp), ink(1), cut = true) { PersonPhoto(7, Modifier.fillMaxSize(), zoom = 0.3f) }
        }
    }
}

val ShapeLibraryElements = listOf(ShapeLibrary, ShapeMasks, CornerScale)

@Composable
private fun ShapeRow(picked: Int, onPick: (Int) -> Unit) {
    val state = rememberLazyListState((picked - 2).coerceAtLeast(0))
    val on = MaterialTheme.colorScheme.onSecondaryContainer
    val off = MaterialTheme.colorScheme.outline
    val under = MaterialTheme.colorScheme.secondaryContainer
    LazyRow(state = state, contentPadding = PaddingValues(horizontal = 12.dp)) {
        items(Every.size) { i ->
            val chosen by animateFloatAsState(if (i == picked) 1f else 0f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "chosen")
            val trail = remember(i) { ShapeTrail(Every[i].shape) }
            Box(
                Modifier.size(52.dp).clip(CircleShape).clickable { onPick(i) }
                    .semantics { contentDescription = Every[i].name; selected = i == picked }
                    .drawBehind { drawCircle(under, size.minDimension / 2 * chosen.coerceAtLeast(0f)) }
                    .ink(trail, if (i == picked) on else off, scale = { 0.5f + chosen * 0.06f }),
            )
        }
    }
}

@Composable
private fun MorphBench() {
    val scope = rememberCoroutineScope()
    var a by remember { mutableIntStateOf(20) }
    var b by remember { mutableIntStateOf(34) }
    val morph = remember(a, b) { Morph(Every[a].shape, Every[b].shape) }
    val progress = remember { Animatable(0f) }
    val pop = remember { Animatable(1f) }
    val fill = MaterialTheme.colorScheme.primary
    val ghost = MaterialTheme.colorScheme.outlineVariant
    fun play(to: Float = if (progress.targetValue > 0.5f) 0f else 1f) {
        scope.launch { progress.animateTo(to, spring(0.45f, 90f, 0.0005f)) }
    }
    Column(Modifier.fillMaxWidth().padding(vertical = 16.dp), Arrangement.spacedBy(16.dp), Alignment.CenterHorizontally) {
        ShapeRow(a) { a = it; scope.launch { pop.squash(0.9f) }; play(0f) }
        Box(
            Modifier.size(232.dp).quietClick { play() }.drawWithCache {
                val from = ShapePath().load(Every[a].shape).fit(size, 0.92f)
                val to = ShapePath().load(Every[b].shape).fit(size, 0.92f)
                val now = ShapePath()
                val line = Stroke(2.dp.toPx())
                onDrawBehind {
                    drawPath(now.load(morph, progress.value).fit(size, 0.92f * pop.value), fill)
                    drawPath(from, ghost, style = line)
                    drawPath(to, ghost, style = line)
                }
            },
        )
        Row(
            Modifier.widthIn(max = 460.dp).fillMaxWidth().padding(horizontal = 16.dp),
            Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
        ) {
            FilledIconButton({ play() }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_play_arrow_fill, description = "Play") }
            Slider(progress.value.coerceIn(0f, 1f), { scope.launch { progress.snapTo(it) } }, Modifier.weight(1f))
        }
        ShapeRow(b) { b = it; scope.launch { pop.squash(0.9f) }; play(1f) }
    }
}

/** The outline as a stroke that grows and shrinks from where the path starts. */
@Composable
private fun StartAngle() {
    var angle by remember { mutableFloatStateOf(270f) }
    val morph = remember { Morph(MaterialShapes.Cookie9Sided, MaterialShapes.Clover4Leaf) }
    val run = rememberInfiniteTransition(label = "trim")
    val trim = run.animateFloat(0.12f, 0.96f, infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "trim")
    val bend = run.animateFloat(0f, 1f, infiniteRepeatable(tween(2700), RepeatMode.Reverse), label = "bend")
    val color = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.secondaryContainer
    Stack(gap = 20.dp) {
        Box(
            Modifier.size(200.dp).drawWithCache {
                val whole = Path()
                val part = Path()
                val measure = PathMeasure()
                val matrix = Matrix()
                val stroke = Stroke(14.dp.toPx(), cap = StrokeCap.Round)
                onDrawBehind {
                    morph.toPath(bend.value, whole, angle.roundToInt())
                    val side = size.minDimension - stroke.width
                    matrix.reset()
                    matrix.scale(side, side)
                    whole.transform(matrix)
                    whole.translate(size.center - whole.getBounds().center)
                    measure.setPath(whole, false)
                    part.rewind()
                    measure.getSegment(0f, measure.length * trim.value, part)
                    drawPath(whole, track, style = stroke)
                    drawPath(part, color, style = stroke)
                }
            },
        )
        Slider(angle, { angle = it }, Modifier.widthIn(max = 420.dp), valueRange = 1f..360f)
        Tag("${angle.roundToInt()}°")
    }
}

/** The curves a morph is made of, with the points that pull them. */
@Composable
private fun Cubics() {
    var pair by remember { mutableIntStateOf(0) }
    val pairs = remember { listOf(16 to 25, 34 to 22, 5 to 28, 12 to 14).map { (a, b) -> Morph(Every[a].shape, Every[b].shape) } }
    val morph = pairs[pair % pairs.size]
    val progress = rememberInfiniteTransition(label = "cubics")
        .animateFloat(0f, 1f, infiniteRepeatable(tween(2600), RepeatMode.Reverse), label = "cubics")
    val c = MaterialTheme.colorScheme
    Box(
        Modifier.size(260.dp).quietClick { pair++ }.drawWithCache {
            val shape = ShapePath()
            val cubic = MutableCubic()
            val side = size.minDimension * 0.8f
            val edge = (size.minDimension - side) / 2
            val dot = 4.dp.toPx()
            val small = 2.5.dp.toPx()
            val line = 1.dp.toPx()
            fun at(x: Float, y: Float) = Offset(edge + x * side, edge + y * side)
            onDrawBehind {
                drawPath(shape.load(morph, progress.value).fit(size, 0.8f), c.primaryContainer)
                morph.forEachCubic(progress.value, cubic) {
                    val from = at(it.anchor0X, it.anchor0Y)
                    val to = at(it.anchor1X, it.anchor1Y)
                    val pullFrom = at(it.control0X, it.control0Y)
                    val pullTo = at(it.control1X, it.control1Y)
                    drawLine(c.tertiary, from, pullFrom, line)
                    drawLine(c.tertiary, to, pullTo, line)
                    drawCircle(c.tertiary, small, pullFrom)
                    drawCircle(c.tertiary, small, pullTo)
                    drawCircle(c.primary, dot, from)
                }
            }
        },
    )
}

private val ShapeMorph = element(
    name = "Shape morph",
    icon = R.drawable.sym_category,
    wide = true,
    keywords = "transform interpolate polygon",
    tile = {
        val order = listOf(20, 34, 25, 22, 12, 28, 14, 3)
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            listOf(-1, 0, 1).forEach { side ->
                val to = Every[order[(beat + side).mod(order.size)]].shape
                val trail = remember { ShapeTrail(to) }
                LaunchedEffect(to) { if (trail.shape != to) trail.go(to) }
                val color = if (side == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                Box(Modifier.size(if (side == 0) 124.dp else 60.dp).ink(trail, color, scale = { 0.96f }) { trail.steps * 360f })
            }
        }
    },
) {
    specimen("Morph", "Morph.toPath", bleed = true) { MorphBench() }
    extra("startAngle", "PathMeasure") { StartAngle() }
    extra("Morph.forEachCubic", "Cubic") { Cubics() }
}

/** Walks through [shapes] for ever, one about every 650 ms at a [pace] of 1. */
@Composable
private fun rememberLoop(shapes: List<RoundedPolygon>, pace: () -> Float = { 1f }, wait: Long = 0): ShapeTrail {
    val trail = remember { ShapeTrail(shapes[0]) }
    LaunchedEffect(shapes) {
        delay(wait)
        var i = 0
        while (true) {
            val p = pace()
            launch { trail.go(shapes[i++ % shapes.size], spring(0.6f, 200f * p * p, 0.0005f)) }
            delay((650 / p).toLong())
        }
    }
    return trail
}

private class Sequence(val name: String, val shapes: List<RoundedPolygon>)

private val Sequences by lazy {
    listOf(
        Sequence("Loading", LoadingIndicatorDefaults.IndeterminateIndicatorPolygons),
        Sequence("Cookies", Cookies.map { it.shape }),
        Sequence("Flowers", Clovers.map { it.shape }),
        Sequence("Bursts", Bursts.map { it.shape }),
        Sequence("Everything", Every.map { it.shape }),
    )
}

@Composable
private fun LoopBench() {
    var picked by remember { mutableIntStateOf(0) }
    var pace by remember { mutableFloatStateOf(1f) }
    val trail = rememberLoop(Sequences[picked].shapes, { pace })
    val round = rememberRound(4666)
    Stack(gap = 24.dp) {
        Box(
            Modifier.size(220.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                .ink(trail, MaterialTheme.colorScheme.onPrimaryContainer, scale = { 0.66f }) { trail.steps * 90f + round.value * 360f },
        )
        Flow(gap = 8.dp) {
            Sequences.forEachIndexed { i, s ->
                ToggleButton(i == picked, { picked = i }) { Text(s.name) }
            }
        }
        Row(
            Modifier.widthIn(max = 460.dp).fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
        ) {
            Sym(R.drawable.sym_speed, tint = MaterialTheme.colorScheme.onSurfaceVariant, description = "Speed")
            Slider(pace, { pace = it }, Modifier.weight(1f), valueRange = 0.4f..3f)
            Tag("${(pace * 10).roundToInt() / 10f}x", Modifier.width(36.dp))
        }
    }
}

private val ShapeLoop = element(
    name = "Shape loop",
    icon = R.drawable.sym_all_inclusive,
    keywords = "endless loading rotate infinite sequence",
    tile = {
        val trail = rememberLoop(Sequences[0].shapes)
        val round = rememberRound(4666)
        Box(
            Modifier.size(116.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                .ink(trail, MaterialTheme.colorScheme.primary, scale = { 0.68f }) { trail.steps * 90f + round.value * 360f },
        )
    },
) {
    specimen("Morph", "spring") { LoopBench() }
    specimen("LoadingIndicator", "ContainedLoadingIndicator", "LoadingIndicatorDefaults") {
        Flow(gap = 20.dp) {
            LoadingIndicator(Modifier.size(96.dp))
            LoadingIndicator(Modifier.size(96.dp), MaterialTheme.colorScheme.tertiary, Sequences[2].shapes)
            ContainedLoadingIndicator(Modifier.size(96.dp), polygons = Sequences[1].shapes)
            ContainedLoadingIndicator(
                Modifier.size(96.dp), MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer,
                MaterialShapes.Cookie12Sided.toShape(), Sequences[3].shapes,
            )
        }
    }
    specimen("clipPath") {
        val round = rememberRound(9000)
        Flow(gap = 16.dp) {
            repeat(3) { i ->
                val trail = rememberLoop(Sequences[i].shapes, { 0.5f }, i * 300L)
                PersonPhoto(
                    i + 10, Modifier.size(128.dp).cut(trail) { trail.steps * 90f + round.value * if (i == 1) -360f else 360f }, zoom = 0.55f,
                )
            }
        }
    }
    specimen("LaunchedEffect", "stagger") {
        val shapes = remember { listOf(0, 20, 25, 22, 34, 16).map { Every[it].shape } }
        Row(Modifier.widthIn(max = 460.dp).fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
            repeat(6) { i ->
                val trail = rememberLoop(shapes, { 0.7f }, i * 110L)
                Box(Modifier.weight(1f).aspectRatio(1f).ink(trail, ink(i), scale = { 0.96f }) { trail.steps * 360f })
            }
        }
    }
}

/** Many springs stepped by hand in one frame callback, which is far cheaper than an animation for each. */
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

/** Dots that swell, sharpen and lean away around the finger, and ring out when it lifts. */
@Composable
private fun ShapeField(columns: Int, rows: Int, modifier: Modifier, touch: () -> Offset?) {
    val springs = remember(columns, rows) { Springs(columns * rows) }
    val morph = remember { Morph(MaterialShapes.Circle, MaterialShapes.Cookie9Sided) }
    var frame by remember { mutableLongStateOf(0L) }
    var box by remember { mutableStateOf(Size.Zero) }
    val finger = remember { mutableStateOf(Offset.Zero) }
    val now by rememberUpdatedState(touch)
    val calm = MaterialTheme.colorScheme.secondaryContainer
    val hot = MaterialTheme.colorScheme.primary

    LaunchedEffect(springs) {
        var last = 0L
        while (true) {
            var moving = true
            withFrameNanos { t ->
                val dt = if (last == 0L) 0.016f else (t - last) / 1e9f
                last = t
                val at = now()
                if (at != null) finger.value = at
                val w = box.width / columns
                val h = box.height / rows
                moving = springs.step(dt, 0.32f, { 260f }) { i ->
                    if (at == null || w == 0f) return@step 0f
                    val dx = ((i % columns + 0.5f) * w - at.x) / w
                    val dy = ((i / columns + 0.5f) * h - at.y) / h
                    exp(-(dx * dx + dy * dy) / 2.4f)
                }
                frame = t
            }
            if (!moving && now() == null) {
                snapshotFlow { now() }.first { it != null }
                last = 0L
            }
        }
    }
    Box(
        modifier.onSizeChanged { box = Size(it.width.toFloat(), it.height.toFloat()) }.drawWithCache {
            val shape = ShapePath()
            onDrawBehind {
                if (frame < 0) return@onDrawBehind
                val w = size.width / columns
                val h = size.height / rows
                val cell = Size(w, h)
                for (i in 0 until springs.count) {
                    val s = springs.at[i]
                    val left = i % columns * w
                    val top = i / columns * h
                    val dx = left + w / 2 - finger.value.x
                    val dy = top + h / 2 - finger.value.y
                    val far = hypot(dx, dy).coerceAtLeast(1f)
                    val push = s * (1f - s.coerceIn(0f, 1f)) * w * 0.9f
                    // A dot the finger is far from is a plain circle, which costs next to nothing to draw.
                    if (abs(s) < 0.05f) {
                        drawCircle(
                            lerp(calm, hot, s.coerceIn(0f, 1f)), cell.minDimension / 2 * (0.46f + s * 0.62f),
                            Offset(left + w / 2 + dx / far * push, top + h / 2 + dy / far * push),
                        )
                    } else translate(left + dx / far * push, top + dy / far * push) {
                        drawPath(
                            shape.load(morph, s.coerceIn(-0.4f, 1.6f)).fit(cell, (0.46f + s * 0.62f).coerceAtLeast(0.1f), s * 120f),
                            lerp(calm, hot, s.coerceIn(0f, 1f)),
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun PressShape(from: RoundedPolygon, to: RoundedPolygon, icon: Int, iconFill: Int, name: String, color: Color) {
    val touch = remember { MutableInteractionSource() }
    val pressed by touch.collectIsPressedAsState()
    var on by remember { mutableStateOf(false) }
    val press = animateFloatAsState(if (pressed) 1f else 0f, spring(0.4f, 600f), label = "press")
    val turned = animateFloatAsState(if (on) 1f else 0f, spring(0.55f, 180f, 0.0005f), label = "turn")
    val morph = remember { Morph(from, to) }
    Box(
        Modifier.size(104.dp).clickable(touch, null) { on = !on }
            .graphicsLayer { val s = 1f + press.value * 0.14f; scaleX = s; scaleY = s }
            .drawWithCache {
                val shape = ShapePath()
                onDrawBehind {
                    drawPath(shape.load(morph, press.value).fit(size, 0.86f, press.value * 30f + turned.value * 180f), color)
                }
            },
        Alignment.Center,
    ) { Sym(if (on) iconFill else icon, Modifier.size(36.dp), name, contentColorFor(color)) }
}

/** Stretches what it is on along [pull] and thins it across, the way something soft would go. */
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

private val ShapePress = element(
    name = "Shape press",
    icon = R.drawable.sym_touch_app,
    keywords = "touch tap hold spring bounce grid react",
    tile = {
        val spots = listOf(0.2f to 0.3f, 0.75f to 0.7f, 0.5f to 0.4f, 0.15f to 0.8f, 0.85f to 0.2f)
        var touch by remember { mutableStateOf<Offset?>(null) }
        var box by remember { mutableStateOf(Size.Zero) }
        LaunchedEffect(beat) {
            val (x, y) = spots[beat % spots.size]
            touch = Offset(box.width * x, box.height * y)
            delay(420)
            touch = null
        }
        ShapeField(
            8, 6,
            Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 6.dp).onSizeChanged { box = Size(it.width.toFloat(), it.height.toFloat()) },
        ) { touch }
    },
) {
    specimen("collectIsPressedAsState", "MutableInteractionSource") {
        Flow(gap = 12.dp) {
            PressShape(MaterialShapes.Circle, MaterialShapes.Cookie9Sided, R.drawable.sym_favorite, R.drawable.sym_favorite_fill, "Favorite", ink(0))
            PressShape(MaterialShapes.Square, MaterialShapes.Clover4Leaf, R.drawable.sym_star, R.drawable.sym_star_fill, "Star", ink(1))
            PressShape(MaterialShapes.Cookie4Sided, MaterialShapes.Circle, R.drawable.sym_bookmark, R.drawable.sym_bookmark_fill, "Bookmark", ink(4))
            PressShape(MaterialShapes.Pill, MaterialShapes.SoftBurst, R.drawable.sym_notifications, R.drawable.sym_notifications_fill, "Notify", ink(3))
        }
    }
    screen("awaitEachGesture", "pointerInput") {
        var touch by remember { mutableStateOf<Offset?>(null) }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val columns = (maxWidth / 44.dp).toInt().coerceIn(7, 14)
            val rows = (maxHeight / (maxWidth / columns)).roundToInt().coerceAtLeast(1)
            ShapeField(columns, rows, Modifier.fillMaxSize().pointerInput(Unit) { finger { touch = it } }) { touch }
        }
    }
    specimen("Animatable", "spring", bleed = true) { TetheredShape() }
}

/** Round bodies that float, bump into each other and can be thrown. */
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

private class Slot(val x: Float, val y: Float, val size: Float)

private val Slots = listOf(
    Slot(0.31f, 0.31f, 0.58f), Slot(0.79f, 0.22f, 0.38f), Slot(0.81f, 0.62f, 0.36f),
    Slot(0.49f, 0.78f, 0.38f), Slot(0.17f, 0.77f, 0.3f), Slot(0.8f, 0.92f, 0.14f), Slot(0.57f, 0.06f, 0.11f),
)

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

/** Rings that follow a turning finger, each a little later than the one around it. */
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

private val ShapeArt = element(
    name = "Shape art",
    icon = R.drawable.sym_brush,
    keywords = "collage play physics throw kaleidoscope composition",
    tile = {
        FloatingShapes(
            listOf(58.dp, 34.dp, 44.dp, 26.dp, 50.dp, 22.dp), setOf(0, 4), 3, Modifier.fillMaxSize().padding(4.dp), live = false,
        )
    },
) {
    screen("withFrameNanos", "drag") {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // The shapes grow with the water, so it is as full on a tablet as on a phone.
            val grow = sqrt(maxWidth / 380.dp * (maxHeight / 480.dp)).coerceIn(0.7f, 1.6f)
            FloatingShapes(
                listOf(116.dp, 72.dp, 92.dp, 48.dp, 104.dp, 60.dp, 84.dp, 40.dp, 88.dp, 54.dp, 66.dp, 36.dp).map { it * grow },
                setOf(0, 2, 4, 6, 8), 5, Modifier.fillMaxSize(),
            )
        }
    }
    specimen("animateFloatAsState", "graphicsLayer") { Collage() }
    screen("drawPath", "kaleidoscope") { Kaleidoscope() }
}

val ShapeMotionElements = listOf(ShapeMorph, ShapeLoop, ShapePress, ShapeArt)
