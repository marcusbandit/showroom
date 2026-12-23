package com.marcusrosado.showroom.scenes

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal fun clock(seconds: Int): String = "%d:%02d".format(seconds / 60, seconds % 60)

internal fun mix(a: Float, b: Float, t: Float) = a + (b - a) * t

/** A morph as an outline. Two paths take turns, because a layer ignores a path it already holds. */
internal class MorphOutline(private val morph: Morph) {
    private val paths = arrayOf(Path(), Path())
    private val matrix = Matrix()
    private var turn = 0

    fun path(progress: Float, degrees: Float, size: Size): Path {
        turn = 1 - turn
        val path = paths[turn]
        morph.toPath(progress, path)
        path.transform(matrix.fit(size, degrees))
        return path
    }

    fun at(progress: Float, degrees: Float): Shape = object : Shape {
        override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
            Outline.Generic(path(progress, degrees, size))
    }
}

/** Takes a shape drawn in 0..1 to [size], turned around its middle. */
internal fun Matrix.fit(size: Size, degrees: Float): Matrix {
    val a = degrees / 180f * PI.toFloat()
    val c = cos(a)
    val s = sin(a)
    reset()
    this[0, 0] = c * size.width
    this[0, 1] = s * size.width
    this[1, 0] = -s * size.height
    this[1, 1] = c * size.height
    this[3, 0] = size.width / 2 - (c * size.width - s * size.height) / 2
    this[3, 1] = size.height / 2 - (s * size.width + c * size.height) / 2
    return this
}

@Composable
internal fun rememberMorph(from: RoundedPolygon, to: RoundedPolygon): Morph = remember(from, to) { Morph(from, to) }

/** Clips to a shape on its way to another. Both lambdas are read while drawing, so nothing recomposes. */
@Composable
internal fun Modifier.morph(morph: Morph, turn: () -> Float = { 0f }, progress: () -> Float): Modifier {
    val outline = remember(morph) { MorphOutline(morph) }
    return graphicsLayer {
        clip = true
        shape = outline.at(progress(), turn())
    }
}

/** Clips to one of [shapes] and springs on to the next one whenever [step] goes up. */
@Composable
internal fun Modifier.shifting(step: Int, shapes: List<RoundedPolygon>, turn: () -> Float = { 0f }): Modifier {
    val outlines = remember(shapes) { shapes.indices.map { MorphOutline(Morph(shapes[it], shapes[(it + 1) % shapes.size])) } }
    val at by animateFloatAsState(step.toFloat(), MaterialTheme.motionScheme.defaultSpatialSpec(), label = "shape")
    return graphicsLayer {
        val n = floor(at).toInt()
        clip = true
        shape = outlines[n.mod(outlines.size)].at(at - n, turn())
    }
}

internal val Faces: List<RoundedPolygon> = listOf(
    MaterialShapes.Cookie9Sided, MaterialShapes.Clover4Leaf, MaterialShapes.Sunny, MaterialShapes.Pentagon,
    MaterialShapes.Cookie4Sided, MaterialShapes.Flower, MaterialShapes.Arch, MaterialShapes.Cookie6Sided,
    MaterialShapes.Gem, MaterialShapes.Clover8Leaf, MaterialShapes.Slanted, MaterialShapes.Cookie12Sided,
)

/**
 * A list and the page that opens out of it. The page follows the finger back, and what both
 * mark as shared travels between them.
 */
@Composable
internal fun <T : Any> Depth(
    open: T?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable SharedTransitionScope.(T?, AnimatedVisibilityScope) -> Unit,
) {
    val seek = remember { SeekableTransitionState(open) }
    val transition = rememberTransition(seek, label = "depth")
    val scope = rememberCoroutineScope()
    val close by rememberUpdatedState(onClose)
    val enter = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val exit = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    // The list is gone while a page covers it, and finds its settings again when it is back.
    val kept = rememberSaveableStateHolder()
    LaunchedEffect(open) { seek.animateTo(open) }
    PredictiveBackHandler(open != null) { events ->
        try {
            events.collect { seek.seekTo(it.progress * 0.6f, null) }
            close()
        } catch (e: CancellationException) {
            scope.launch { seek.animateTo(open) }
            throw e
        }
    }
    SharedTransitionLayout(modifier) {
        transition.AnimatedContent(
            transitionSpec = {
                (fadeIn(enter) togetherWith fadeOut(exit)).apply { targetContentZIndex = if (targetState != null) 1f else 0f }
            },
        ) { kept.SaveableStateProvider(it ?: "list") { content(it, this) } }
    }
}

/**
 * A stage and its controls: under each other on a phone held upright, side by side in a low
 * window that is at least [wide]. The two slide between the places, they are never built again.
 */
@Composable
internal fun Halves(
    below: Dp,
    modifier: Modifier = Modifier,
    wide: Dp = 440.dp,
    first: @Composable BoxScope.() -> Unit,
    second: @Composable BoxScope.() -> Unit,
) = BoxWithConstraints(modifier) {
    val beside = maxHeight < below + 180.dp && maxWidth > wide
    val t by animateFloatAsState(if (beside) 1f else 0f, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "halves")
    Layout(
        content = {
            Box(contentAlignment = Alignment.Center, content = first)
            Box(contentAlignment = Alignment.Center, content = second)
        },
        modifier = Modifier.fillMaxSize(),
    ) { (a, b), c ->
        val w = c.maxWidth.toFloat()
        val h = c.maxHeight.toFloat()
        val low = below.toPx().coerceAtMost(h * 0.7f)
        val split = w * 0.46f
        fun at(v: Float) = v.roundToInt().coerceAtLeast(0)
        val pa = a.measure(Constraints.fixed(at(mix(w, split, t)), at(mix(h - low, h, t))))
        val pb = b.measure(Constraints.fixed(at(mix(w, w - split, t)), at(mix(low, h, t))))
        layout(c.maxWidth, c.maxHeight) {
            pa.place(0, 0)
            pb.place(at(mix(0f, split, t)), at(mix(h - low, 0f, t)))
        }
    }
}

/** Dragging rows of a lazy list to new places. [movable] says which keys take part. */
@Stable
internal class Reorder(
    private val list: LazyListState,
    private val scope: CoroutineScope,
    private val haptics: HapticFeedback,
    private val movable: (Any) -> Boolean,
    private val onMove: (from: Any, to: Any) -> Unit,
) {
    var held by mutableStateOf<Any?>(null)
        private set
    private var settling = false
    private var pull by mutableFloatStateOf(0f)

    private fun row(key: Any?) = list.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key }

    /** Where the held row is drawn: under the finger, but never outside the list. */
    private fun place(row: LazyListItemInfo): Float {
        val top = list.layoutInfo.viewportStartOffset.toFloat()
        return pull.coerceIn(top, (list.layoutInfo.viewportEndOffset - row.size).toFloat().coerceAtLeast(top))
    }

    fun shift(key: Any): Float = if (key != held) 0f else row(key)?.let { place(it) - it.offset } ?: 0f

    fun start(key: Any) {
        if (held != null) return
        val row = row(key) ?: return
        held = key
        pull = row.offset.toFloat()
        haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
        scope.launch {
            // Near an edge the list moves under the row, once per frame.
            while (held == key && !settling) {
                withFrameNanos { }
                // Taken away while it was held, and nothing is left to let go of.
                val r = row(key) ?: run { held = null; return@launch }
                val info = list.layoutInfo
                val room = r.size * 0.6f
                val over = when {
                    pull < info.viewportStartOffset + room -> pull - info.viewportStartOffset - room
                    pull + r.size > info.viewportEndOffset - room -> pull + r.size - info.viewportEndOffset + room
                    else -> 0f
                }
                if (over != 0f) {
                    list.scrollBy(over.coerceIn(-room, room) * 0.18f)
                    swap()
                }
            }
        }
    }

    fun drag(by: Float) {
        if (held == null || settling) return
        pull += by
        swap()
    }

    private fun swap() {
        val key = held ?: return
        val row = row(key) ?: return
        val middle = place(row) + row.size / 2f
        val over = list.layoutInfo.visibleItemsInfo.firstOrNull {
            it.key != key && movable(it.key) && middle > it.offset && middle < it.offset + it.size
        } ?: return
        // The list holds on to its first row by key, which would drag the view along with it.
        if (row.index == list.firstVisibleItemIndex || over.index == list.firstVisibleItemIndex) {
            list.requestScrollToItem(list.firstVisibleItemIndex, list.firstVisibleItemScrollOffset)
        }
        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        onMove(key, over.key)
    }

    fun end() {
        val key = held ?: return
        if (settling) return
        haptics.performHapticFeedback(HapticFeedbackType.GestureEnd)
        scope.launch {
            settling = true
            row(key)?.let { animate(place(it), it.offset.toFloat()) { v, _ -> pull = v } }
            settling = false
            held = null
        }
    }
}

@Composable
internal fun rememberReorder(list: LazyListState, movable: (Any) -> Boolean = { true }, onMove: (Any, Any) -> Unit): Reorder {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val move by rememberUpdatedState(onMove)
    val can by rememberUpdatedState(movable)
    return remember(list) { Reorder(list, scope, haptics, { can(it) }) { a, b -> move(a, b) } }
}

/** On the row: follows the finger while held, springs into place otherwise. */
@Composable
internal fun LazyItemScope.reorderRow(reorder: Reorder, key: Any): Modifier =
    if (reorder.held == key) {
        Modifier.zIndex(1f).graphicsLayer {
            translationY = reorder.shift(key)
            scaleX = 1.03f
            scaleY = 1.03f
        }
    } else {
        Modifier.animateItem(placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
    }

/** On the handle inside the row. */
internal fun Modifier.reorderHandle(reorder: Reorder, key: Any): Modifier = pointerInput(reorder, key) {
    detectVerticalDragGestures(
        onDragStart = { reorder.start(key) },
        onDragEnd = { reorder.end() },
        onDragCancel = { reorder.end() },
    ) { change, by ->
        change.consume()
        reorder.drag(by)
    }
}

private class Bit(val path: Path, val color: Int, val angle: Float, val speed: Float, val size: Float, val spin: Float)

/** Shapes thrown out from the middle each time [round] goes up. */
@Composable
internal fun Celebration(round: Int, modifier: Modifier = Modifier, middle: Offset = Offset(0.5f, 0.3f)) {
    val c = MaterialTheme.colorScheme
    val colors = listOf(c.primary, c.tertiary, c.secondary, c.primaryContainer, c.tertiaryContainer, c.inversePrimary)
    val bits = remember {
        val random = Random(7)
        List(42) {
            val shape = Faces[it % Faces.size]
            Bit(
                Morph(shape, shape).toPath(0f, Path()), it % 6,
                angle = random.nextFloat() * 2 * PI.toFloat(), speed = 0.35f + random.nextFloat() * 0.75f,
                size = 14f + random.nextFloat() * 26f, spin = (random.nextFloat() - 0.5f) * 900f,
            )
        }
    }
    val t = remember { Animatable(1f) }
    var seen by remember { mutableStateOf(round) }
    LaunchedEffect(round) {
        if (round > seen) {
            t.snapTo(0f)
            t.animateTo(1f, tween(2200, easing = LinearEasing))
        }
        seen = round
    }
    Box(modifier.drawWithCache {
        onDrawBehind {
            val p = t.value
            if (p >= 1f) return@onDrawBehind
            val reach = size.maxDimension * 0.7f
            val out = 1f - (1f - p) * (1f - p) * (1f - p)
            bits.forEach { bit ->
                val x = size.width * middle.x + cos(bit.angle) * reach * bit.speed * out
                val y = size.height * middle.y + sin(bit.angle) * reach * bit.speed * out + size.height * 0.45f * p * p
                val s = bit.size.dp.toPx() * minOf(1f, p * 12f) * minOf(1f, (1f - p) * 3f)
                withTransform({
                    translate(x - s / 2, y - s / 2)
                    rotate(bit.spin * p, Offset(s / 2, s / 2))
                    scale(s, s, Offset.Zero)
                }) { drawPath(bit.path, colors[bit.color]) }
            }
        }
    })
}

/** A colour that can be read on [this] picture or surface, for flashes and blinks. */
internal fun lightest(a: Color, b: Color): Color = if (a.red + a.green + a.blue > b.red + b.green + b.blue) a else b
