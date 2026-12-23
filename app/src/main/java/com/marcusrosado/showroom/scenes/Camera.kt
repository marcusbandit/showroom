package com.marcusrosado.showroom.scenes

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.scene
import com.marcusrosado.showroom.ui.LocalBack
import com.marcusrosado.showroom.ui.FaceSpot
import com.marcusrosado.showroom.ui.PersonPhoto
import com.marcusrosado.showroom.ui.Sym
import com.marcusrosado.showroom.ui.zoomTo
import kotlin.math.absoluteValue
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private enum class Mode(val label: String) { Portrait("Portrait"), Photo("Photo"), Video("Video") }

private val Zooms = listOf(".6" to 1f, "1" to 1.35f, "2" to 2f, "5" to 3.4f)

@Composable
private fun CameraApp() {
    var viewing by remember { mutableStateOf<Int?>(null) }
    val shots = remember { mutableStateListOf<Int>() }
    val loved = remember { mutableStateListOf<Int>() }
    var subject by remember { mutableIntStateOf(0) }
    Depth(viewing, { viewing = null }) { at, visible ->
        if (at == null) {
            Finder(shots, subject, { subject = it }, onView = { viewing = shots.lastOrNull() })
        } else {
            Viewer(
                shots.reversed().distinct(), at, loved, visible,
                onClose = { viewing = null }, onShown = {},
                onBin = { gone -> viewing = null; shots.removeAll { it == gone } },
            )
        }
    }
}

@Composable
private fun Finder(shots: MutableList<Int>, subject: Int, onSubject: (Int) -> Unit, onView: () -> Unit) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val motion = MaterialTheme.motionScheme
    var mode by remember { mutableStateOf(Mode.Photo) }
    var flash by remember { mutableStateOf(true) }
    var wait by remember { mutableStateOf(false) }
    var lines by remember { mutableStateOf(false) }
    var recording by remember { mutableStateOf(false) }
    var count by remember { mutableIntStateOf(0) }
    val zoom = remember { Animatable(1.35f) }
    val light = remember { Animatable(0f) }
    val fly = remember { Animatable(1f) }
    val turn = remember { Animatable(0f) }
    var flying by remember { mutableStateOf<Int?>(null) }
    val pop = remember { Animatable(1f) }
    // The whole scene, the viewfinder and the last photo.
    val places = remember { arrayOfNulls<LayoutCoordinates>(3) }
    var frame by remember { mutableStateOf(Rect.Zero) }
    var corner by remember { mutableStateOf(Rect.Zero) }
    fun place(i: Int): Rect {
        val c = places[i]?.takeIf { it.isAttached } ?: return Rect.Zero
        return places[0]?.takeIf { it.isAttached }?.localBoundingBoxOf(c, clipBounds = false) ?: Rect.Zero
    }

    fun shoot() {
        if (count > 0) return
        scope.launch {
            if (wait) for (n in 3 downTo 1) {
                count = n
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                delay(800)
            }
            count = 0
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            flying?.let { shots += it }
            frame = place(1)
            corner = place(2)
            flying = subject
            launch { turn.animateTo(turn.targetValue + 60f, motion.slowSpatialSpec()) }
            launch {
                light.snapTo(1f)
                light.animateTo(0f, tween(if (flash) 520 else 160))
            }
            fly.snapTo(0f)
            fly.animateTo(1f, motion.slowSpatialSpec())
            flying?.let { shots += it }
            flying = null
            pop.snapTo(1.25f)
            pop.animateTo(1f, motion.defaultSpatialSpec())
        }
    }

    Box(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerLowest).onGloballyPositioned { places[0] = it },
    ) {
        Halves(
            below = 212.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            wide = 600.dp,
            first = {
                Box(
                    Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 4.dp)
                        .onGloballyPositioned { places[1] = it }
                        .clip(RoundedCornerShape(36.dp))
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false)
                                do {
                                    val e = awaitPointerEvent()
                                    if (e.changes.count { it.pressed } > 1) {
                                        val z = (zoom.value * e.calculateZoom()).coerceIn(1f, 4f)
                                        scope.launch { zoom.snapTo(z) }
                                        e.changes.forEach { it.consume() }
                                    }
                                } while (e.changes.any { it.pressed })
                            }
                        },
                ) {
                    Live(subject, mode, { zoom.value })
                    if (lines) Thirds()
                    AnimatedContent(count, Modifier.align(Alignment.Center), transitionSpec = { scaleIn(motion.fastSpatialSpec(), 1.8f) + fadeIn() togetherWith fadeOut() + scaleOut() }, label = "count") {
                        if (it > 0) {
                            Box(Modifier.size(160.dp).shifting(it, Counting).background(MaterialTheme.colorScheme.primaryContainer), Alignment.Center) {
                                Text("$it", style = MaterialTheme.typography.displayLargeEmphasized, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                    }
                    TopControls(flash, { flash = it }, wait, { wait = it }, lines, { lines = it })
                    ZoomGroup({ zoom.value }, Modifier.align(Alignment.BottomCenter).padding(12.dp)) {
                        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        scope.launch { zoom.animateTo(it, motion.defaultSpatialSpec()) }
                    }
                    if (recording) Elapsed(Modifier.align(Alignment.TopCenter).padding(top = 72.dp))
                    val c = MaterialTheme.colorScheme
                    val bright = lightest(c.surface, c.inverseSurface)
                    val dark = c.scrim
                    Box(Modifier.fillMaxSize().drawBehind { if (light.value > 0f) drawRect(if (flash) bright else dark, alpha = light.value) })
                }
            },
            second = {
                Column(
                    Modifier.fillMaxSize().navigationBarsPadding().padding(horizontal = 16.dp),
                    Arrangement.SpaceEvenly, Alignment.CenterHorizontally,
                ) {
                    Row(Modifier.widthIn(max = 420.dp).fillMaxWidth(), Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
                        Mode.entries.forEachIndexed { i, m ->
                            Joined(i, Mode.entries.size, m == mode, {
                                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                mode = m
                                recording = false
                            }) { Text(m.label, maxLines = 1) }
                        }
                    }
                    Row(Modifier.widthIn(max = 420.dp).fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        val last = shots.lastOrNull()
                        Box(
                            Modifier.size(64.dp).onGloballyPositioned { places[2] = it }.graphicsLayer { scaleX = pop.value; scaleY = pop.value }
                                .clip(RoundedCornerShape(22.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .clickable(enabled = last != null, role = Role.Button, onClick = onView)
                                .semantics { contentDescription = "Last photo" },
                            Alignment.Center,
                        ) {
                            if (last != null) PersonPhoto(last, Modifier.fillMaxSize()) else Sym(R.drawable.sym_photo_library)
                        }
                        Shutter(mode, recording, { turn.value }) {
                            if (mode == Mode.Video) {
                                haptics.performHapticFeedback(if (recording) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn)
                                if (recording) shots += subject
                                recording = !recording
                            } else shoot()
                        }
                        var spun by remember { mutableIntStateOf(0) }
                        val spin by animateFloatAsState(spun * 180f, motion.defaultSpatialSpec(), label = "spin")
                        FilledTonalIconButton(
                            {
                                spun++
                                haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                                onSubject(subject + 1)
                            },
                            IconButtonDefaults.shapes(), Modifier.size(64.dp),
                        ) { Sym(R.drawable.sym_cameraswitch, Modifier.size(28.dp).graphicsLayer { rotationZ = -spin }, "Switch camera") }
                    }
                }
            },
        )
        flying?.let { photo ->
            PersonPhoto(
                photo,
                Modifier.layout { m, _ ->
                    // The size arrives first and the way there bends, as if it was thrown.
                    val t = fly.value
                    val quick = (t * 1.25f).coerceIn(0f, 1.06f)
                    val w = mix(frame.width, corner.width, quick).roundToInt().coerceAtLeast(1)
                    val h = mix(frame.height, corner.height, quick).roundToInt().coerceAtLeast(1)
                    val p = m.measure(Constraints.fixed(w, h))
                    layout(w, h) {
                        p.place(
                            (mix(frame.center.x, corner.center.x, t * t.coerceIn(0f, 1f)) - w / 2f).roundToInt(),
                            (mix(frame.center.y, corner.center.y, t) - h / 2f).roundToInt(),
                        )
                    }
                }.graphicsLayer {
                    clip = true
                    shape = RoundedCornerShape(mix(36f, 22f, fly.value.coerceIn(0f, 1f)).dp)
                },
            )
        }
    }
}

private val Counting = listOf(MaterialShapes.Cookie12Sided, MaterialShapes.Clover4Leaf, MaterialShapes.SoftBurst, MaterialShapes.Cookie7Sided)

/** The picture breathes as if a hand held it. Portrait blurs everything around the face. */
@Composable
private fun Live(subject: Int, mode: Mode, zoom: () -> Float) {
    val hand = rememberInfiniteTransition(label = "hand")
    val x by hand.animateFloat(-1f, 1f, infiniteRepeatable(tween(3700, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "x")
    val y by hand.animateFloat(-1f, 1f, infiniteRepeatable(tween(2900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "y")
    val soft by animateFloatAsState(if (mode == Mode.Portrait) 1f else 0f, tween(500), label = "soft")
    AnimatedContent(
        subject,
        transitionSpec = { fadeIn(tween(280, 120)) + scaleIn(tween(400, 120), 1.2f) togetherWith fadeOut(tween(160)) + scaleOut(tween(200), 0.9f) },
        label = "subject",
    ) { who ->
        val spot = remember { FaceSpot() }
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                scaleX = 1.03f
                scaleY = 1.03f
                translationX = x * 5.dp.toPx()
                translationY = y * 4.dp.toPx()
            }.graphicsLayer { zoomTo(spot, zoom()) },
        ) {
            PersonPhoto(who, Modifier.fillMaxSize(), spot = spot)
            if (soft > 0f) {
                PersonPhoto(who, Modifier.fillMaxSize().graphicsLayer { alpha = soft }.blur(14.dp))
                PersonPhoto(
                    who,
                    Modifier.fillMaxSize().graphicsLayer { alpha = soft; compositingStrategy = CompositingStrategy.Offscreen }
                        .drawWithContent {
                            drawContent()
                            drawRect(
                                Brush.radialGradient(
                                    0.55f to Color.Black, 1f to Color.Transparent,
                                    center = Offset(size.width * spot.at.x, size.height * spot.at.y), radius = size.minDimension * 0.55f,
                                ),
                                blendMode = BlendMode.DstIn,
                            )
                        },
                )
            }
        }
    }
}

@Composable
private fun Thirds() {
    val color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.6f)
    Box(Modifier.fillMaxSize().drawBehind {
        for (i in 1..2) {
            drawLine(color, Offset(size.width * i / 3, 0f), Offset(size.width * i / 3, size.height), 1.dp.toPx())
            drawLine(color, Offset(0f, size.height * i / 3), Offset(size.width, size.height * i / 3), 1.dp.toPx())
        }
    })
}

@Composable
private fun TopControls(
    flash: Boolean, onFlash: (Boolean) -> Unit,
    wait: Boolean, onWait: (Boolean) -> Unit,
    lines: Boolean, onLines: (Boolean) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    Row(Modifier.fillMaxWidth().padding(12.dp), Arrangement.spacedBy(8.dp)) {
        LocalBack.current?.let { back ->
            FilledTonalIconButton(back, IconButtonDefaults.shapes(), Modifier.size(48.dp)) { Sym(R.drawable.sym_arrow_back, description = "Back") }
        }
        Box(Modifier.weight(1f))
        @Composable
        fun Toggle(on: Boolean, set: (Boolean) -> Unit, icon: Int, name: String) = FilledTonalIconToggleButton(
            on,
            {
                haptics.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                set(it)
            },
            IconButtonDefaults.toggleableShapes(), Modifier.size(48.dp),
        ) { Sym(icon, description = name) }
        Toggle(flash, onFlash, if (flash) R.drawable.sym_flash_on_fill else R.drawable.sym_flash_off, "Flash")
        Toggle(wait, onWait, R.drawable.sym_timer_3_select, "Timer")
        Toggle(lines, onLines, R.drawable.sym_grid_3x3, "Grid")
    }
}

/** One of a row of connected toggle buttons where exactly one is on. */
@Composable
internal fun RowScope.Joined(index: Int, count: Int, on: Boolean, onPick: () -> Unit, content: @Composable RowScope.() -> Unit) {
    ToggleButton(
        checked = on,
        onCheckedChange = { onPick() },
        modifier = Modifier.weight(1f).height(48.dp).semantics { role = Role.RadioButton },
        shapes = when (index) {
            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
            count - 1 -> ButtonGroupDefaults.connectedTrailingButtonShapes()
            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
        },
        contentPadding = PaddingValues(horizontal = 4.dp),
        content = content,
    )
}

@Composable
private fun ZoomGroup(zoom: () -> Float, modifier: Modifier, onPick: (Float) -> Unit) {
    val near by remember(zoom) { derivedStateOf { Zooms.minBy { (it.second - zoom()).absoluteValue } } }
    Surface(modifier, CircleShape, MaterialTheme.colorScheme.surfaceContainer) {
        Row(Modifier.padding(4.dp).size(width = 232.dp, height = 48.dp), Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
            Zooms.forEachIndexed { i, z ->
                Joined(i, Zooms.size, near == z, { onPick(z.second) }) {
                    Text(if (near == z) "${z.first}x" else z.first, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

@Composable
private fun Elapsed(modifier: Modifier) {
    var seconds by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { while (isActive) { delay(1000); seconds++ } }
    Surface(modifier, CircleShape, MaterialTheme.colorScheme.errorContainer) {
        Text(clock(seconds), Modifier.padding(horizontal = 16.dp, vertical = 6.dp), style = MaterialTheme.typography.titleMediumEmphasized.copy(fontFeatureSettings = "tnum"))
    }
}

/** A cookie around a dot. Pressed it blooms, filming it closes to a square inside a turning ring. */
@Composable
private fun Shutter(mode: Mode, recording: Boolean, turn: () -> Float, onClick: () -> Unit) {
    val touch = remember { MutableInteractionSource() }
    val pressed by touch.collectIsPressedAsState()
    val motion = MaterialTheme.motionScheme
    val c = MaterialTheme.colorScheme
    val press by animateFloatAsState(if (pressed) 1f else 0f, motion.fastSpatialSpec(), label = "press")
    val film by animateFloatAsState(if (recording) 1f else 0f, motion.defaultSpatialSpec(), label = "film")
    val fill by animateColorAsState(if (mode == Mode.Video) c.error else c.primary, label = "fill")
    val ring by animateColorAsState(if (mode == Mode.Video) c.errorContainer else c.primaryContainer, label = "ring")
    val outer = rememberMorph(MaterialShapes.Cookie12Sided, MaterialShapes.SoftBurst)
    val dot = rememberMorph(MaterialShapes.Circle, MaterialShapes.Cookie7Sided)
    val stop = rememberMorph(MaterialShapes.Circle, MaterialShapes.Square)
    val reel = rememberInfiniteTransition(label = "reel")
    val spin = reel.animateFloat(0f, 360f, infiniteRepeatable(tween(9000, easing = LinearEasing)), label = "spin")
    Box(
        Modifier.size(104.dp).clip(CircleShape)
            .clickable(touch, null, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Shutter" },
        Alignment.Center,
    ) {
        Box(Modifier.fillMaxSize().morph(outer, { turn() + if (film > 0f) spin.value * film else 0f }) { press }.background(ring))
        Box(
            Modifier.size(76.dp).graphicsLayer { val s = 1f - 0.12f * press - 0.45f * film; scaleX = s; scaleY = s }
                .morph(if (mode == Mode.Video) stop else dot, { turn() * 0.5f * (1f - film) }) { if (mode == Mode.Video) film else press }
                .background(fill),
        )
    }
}

internal val CameraScene = scene(
    name = "Camera",
    icon = R.drawable.sym_photo_camera,
    keywords = "photo viewfinder shutter zoom video",
    tile = {
        val motion = MaterialTheme.motionScheme
        val snap = beat % 2 == 1
        val who = (beat + 1) / 2
        val c = MaterialTheme.colorScheme
        val blink = remember { Animatable(0f) }
        LaunchedEffect(snap) { if (snap) { blink.snapTo(0.9f); blink.animateTo(0f, tween(420)) } }
        val zoom by animateFloatAsState(if (snap) 1f else 1.5f, motion.slowSpatialSpec(), label = "zoom")
        val press by animateFloatAsState(if (snap) 1f else 0f, motion.defaultSpatialSpec(), label = "press")
        val morph = rememberMorph(MaterialShapes.Circle, MaterialShapes.SoftBurst)
        Box(Modifier.fillMaxSize()) {
            val spot = remember { FaceSpot() }
            PersonPhoto(who, Modifier.fillMaxSize().graphicsLayer { zoomTo(spot, zoom) }, zoom = 0.15f, spot = spot)
            val bright = lightest(c.surface, c.inverseSurface)
            Box(Modifier.fillMaxSize().drawBehind { drawRect(bright, alpha = blink.value) })
            Row(Modifier.align(Alignment.BottomCenter).padding(12.dp).fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                AnimatedContent((beat / 2), transitionSpec = { scaleIn(motion.defaultSpatialSpec(), 0.3f) togetherWith fadeOut() }, label = "last") {
                    PersonPhoto(it, Modifier.size(52.dp).clip(RoundedCornerShape(18.dp)), zoom = 0.4f)
                }
                Box(Modifier.size(84.dp).morph(rememberMorph(MaterialShapes.Cookie12Sided, MaterialShapes.Cookie12Sided), { press * 60f }) { 0f }.background(c.primaryContainer), Alignment.Center) {
                    Box(Modifier.size(60.dp).morph(morph, { press * 40f }) { press }.background(c.primary))
                }
                Box(Modifier.size(52.dp).clip(CircleShape).background(c.secondaryContainer), Alignment.Center) {
                    Sym(R.drawable.sym_cameraswitch, tint = c.onSecondaryContainer)
                }
            }
        }
    },
) { CameraApp() }
