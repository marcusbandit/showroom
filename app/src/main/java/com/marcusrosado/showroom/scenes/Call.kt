package com.marcusrosado.showroom.scenes

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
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
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.*
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.rectangle
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.scene
import com.marcusrosado.showroom.ui.BarShade
import com.marcusrosado.showroom.ui.LocalBack
import com.marcusrosado.showroom.ui.PersonPhoto
import com.marcusrosado.showroom.ui.Sym
import kotlin.math.absoluteValue
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class Line { Ringing, Talking, Over }

private val Pane = RoundedPolygon.rectangle(1f, 1f, CornerRounding(0.001f), centerX = 0.5f, centerY = 0.5f)

@Composable
private fun CallApp() {
    var who by remember { mutableIntStateOf(5) }
    var line by remember { mutableStateOf(Line.Ringing) }
    var seconds by remember { mutableIntStateOf(0) }
    val on = remember { mutableStateListOf<String>() }
    val haptics = LocalHapticFeedback.current
    val motion = MaterialTheme.motionScheme
    val c = MaterialTheme.colorScheme

    LaunchedEffect(line) {
        when (line) {
            Line.Ringing -> repeat(5) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                delay(260)
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                delay(1900)
            }
            Line.Talking -> while (true) { delay(1000); if ("Hold" !in on) seconds++ }
            Line.Over -> Unit
        }
    }

    // Full pane while it rings or on video, a cookie while it is only a voice.
    val small by animateFloatAsState(if (line == Line.Ringing || line == Line.Talking && "Video" in on) 0f else 1f, motion.slowSpatialSpec(), label = "small")
    val spin = rememberInfiniteTransition(label = "spin").animateFloat(0f, 360f, infiniteRepeatable(tween(40_000, easing = LinearEasing)), label = "spin")
    val waves = rememberInfiniteTransition(label = "waves").animateFloat(0f, 1f, infiniteRepeatable(tween(3000, easing = LinearEasing)), label = "waves")
    val held by animateFloatAsState(if ("Hold" in on && line == Line.Talking) 1f else 0f, motion.defaultEffectsSpec(), label = "held")

    BoxWithConstraints(Modifier.fillMaxSize().background(c.surface)) {
        val low = maxHeight < 520.dp || maxHeight < 700.dp && maxWidth > 440.dp
        val density = LocalDensity.current
        // Between the top of the screen and the name, however tall the name and the buttons are.
        var panel by remember { mutableIntStateOf(0) }
        val free = if (low) Dp.Infinity else maxHeight * 0.92f - 72.dp - with(density) { panel.toDp() }
        val face = minOf(minOf(maxWidth * if (low) 0.36f else 0.72f, maxHeight * if (low) 0.62f else 0.34f, 340.dp), free).coerceAtLeast(96.dp)
        val spot = with(density) {
            Offset((maxWidth * if (low) 0.2f else 0.5f).toPx(), (if (low) maxHeight * 0.52f else maxHeight * 0.08f + 56.dp + face / 2).toPx())
        }
        Rings(line != Line.Over, { waves.value }, { spin.value }, { small }, spot, face)
        val rise by animateFloatAsState(if (line == Line.Ringing) 0f else 1f, motion.defaultEffectsSpec(), label = "rise")
        val shape = remember { Morph(Pane, MaterialShapes.Cookie9Sided) }
        Box(
            Modifier.layout { m, cs ->
                val s = small.coerceIn(0f, 1.05f)
                val w = mix(cs.maxWidth.toFloat(), face.toPx(), s).roundToInt().coerceAtLeast(1)
                val h = mix(cs.maxHeight.toFloat(), face.toPx(), s).roundToInt().coerceAtLeast(1)
                val p = m.measure(Constraints.fixed(w, h))
                layout(cs.maxWidth, cs.maxHeight) {
                    p.place(
                        (mix(cs.maxWidth / 2f, spot.x, s) - w / 2f).roundToInt(),
                        (mix(cs.maxHeight / 2f, spot.y, s) - h / 2f).roundToInt(),
                    )
                }
            }.morph(shape, { if (small > 0f) spin.value * small.coerceIn(0f, 1f) else 0f }) { small.coerceIn(0f, 1f) },
        ) {
            AnimatedContent(who, label = "who") {
                PersonPhoto(it, Modifier.fillMaxSize().graphicsLayer {
                    if (held > 0f) colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(1f - held) })
                })
            }
            // The name and the buttons stand on the scene's own surface, which rises over the photo.
            Box(Modifier.fillMaxSize().graphicsLayer { alpha = 1f - small.coerceIn(0f, 1f) }.drawBehind {
                val clear = c.surface.copy(alpha = 0f)
                val dense = c.surface.copy(alpha = 0.88f)
                drawRect(
                    if (low) Brush.horizontalGradient(0.25f to clear, 0.5f to dense, 1f to c.surface)
                    else Brush.verticalGradient(mix(0.42f, 0.24f, rise) to clear, mix(0.7f, 0.5f, rise) to dense, 1f to c.surface),
                )
            })
            BarShade(Modifier.graphicsLayer { alpha = 1f - small.coerceIn(0f, 1f) })
        }
        val middle = with(density) { Offset(maxWidth.toPx() * if (low) 0.2f else 0.5f, maxHeight.toPx() * if (low) 0.5f else 0.36f) }
        Rings(line == Line.Ringing, { waves.value }, { spin.value }, { 1f - small }, middle, face * 0.8f)

        LocalBack.current?.let { back ->
            FilledTonalIconButton(back, IconButtonDefaults.shapes(), Modifier.statusBarsPadding().padding(12.dp).size(48.dp)) {
                Sym(R.drawable.sym_arrow_back, description = "Back")
            }
        }
        AnimatedVisibility(
            "Add" in on && line == Line.Talking,
            Modifier.align(if (low) Alignment.TopStart else Alignment.TopEnd).statusBarsPadding().padding(top = 16.dp, start = if (low) 76.dp else 0.dp, end = 20.dp),
            enter = scaleIn(motion.defaultSpatialSpec()), exit = scaleOut(),
        ) {
            PersonPhoto(who + 3, Modifier.size(104.dp).clip(MaterialShapes.Clover4Leaf.toShape()), zoom = 0.5f)
        }

        Column(
            Modifier.align(if (low) Alignment.CenterEnd else Alignment.BottomCenter).onSizeChanged { panel = it.height }
                .widthIn(max = if (low) maxWidth * 0.6f else 560.dp).fillMaxWidth().navigationBarsPadding()
                .padding(horizontal = if (low) 12.dp else 24.dp, vertical = if (low) 8.dp else 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AnimatedContent(who, label = "name") {
                val style = if (low) MaterialTheme.typography.headlineLargeEmphasized else MaterialTheme.typography.displayMediumEmphasized
                Text(
                    Sample.people[it % Sample.people.size].name, Modifier.fillMaxWidth(), color = c.onSurface, maxLines = 1,
                    autoSize = TextAutoSize.StepBased(20.sp, style.fontSize, 1.sp), style = style.copy(textAlign = TextAlign.Center),
                )
            }
            AnimatedVisibility(line != Line.Ringing) {
                Text(
                    clock(seconds), Modifier.padding(top = 4.dp), color = c.primary,
                    style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                )
            }
            AnimatedContent(
                line, Modifier.padding(top = if (low) 12.dp else 28.dp),
                transitionSpec = {
                    (slideInVertically(motion.defaultSpatialSpec()) { it / 2 } + fadeIn()) togetherWith (slideOutVertically { it / 2 } + fadeOut())
                },
                contentAlignment = Alignment.BottomCenter,
                label = "line",
            ) { state ->
                when (state) {
                    Line.Ringing -> Answer(
                        onAnswer = { on.clear(); seconds = 0; line = Line.Talking },
                        onDecline = { seconds = 0; line = Line.Over },
                    )
                    Line.Talking -> Controls(on, low) {
                        haptics.performHapticFeedback(HapticFeedbackType.Reject)
                        line = Line.Over
                    }
                    Line.Over -> Row(Modifier.fillMaxWidth(), Arrangement.Center) {
                        LargeExtendedFloatingActionButton(
                            text = { Text("Call") }, icon = { Sym(R.drawable.sym_call_fill, Modifier.size(36.dp)) },
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                                who = (who + 1) % Sample.people.size
                                line = Line.Ringing
                            },
                        )
                    }
                }
            }
        }
    }
}

/** Outlines of one shape that grow out from the face and fade. */
@Composable
private fun Rings(live: Boolean, wave: () -> Float, turn: () -> Float, small: () -> Float, spot: Offset, face: androidx.compose.ui.unit.Dp) {
    val color = MaterialTheme.colorScheme.primary
    val outline = remember { MorphOutline(Morph(MaterialShapes.Cookie9Sided, MaterialShapes.Cookie9Sided)) }
    val on by animateFloatAsState(if (live) 1f else 0f, label = "rings")
    Box(Modifier.fillMaxSize().drawBehind {
        val a = small().coerceIn(0f, 1f) * on
        if (a <= 0f) return@drawBehind
        repeat(3) { i ->
            val p = (wave() + i / 3f) % 1f
            val d = face.toPx() * (1f + 0.55f * p)
            translate(spot.x - d / 2, spot.y - d / 2) {
                drawPath(outline.path(0f, turn(), Size(d, d)), color, alpha = a * (1f - p) * 0.55f, style = Stroke(mix(10f, 2f, p).dp.toPx()))
            }
        }
    })
}

/** Drag the button to the right to answer, to the left to say no. */
@Composable
private fun Answer(onAnswer: () -> Unit, onDecline: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val motion = MaterialTheme.motionScheme
    val at = remember { Animatable(0f) }
    var touched by remember { mutableStateOf(false) }
    val nudge = rememberInfiniteTransition(label = "nudge").animateFloat(-1f, 1f, infiniteRepeatable(tween(620), RepeatMode.Reverse), label = "nudge")
    val pulse = rememberInfiniteTransition(label = "pulse").animateFloat(0f, 360f, infiniteRepeatable(tween(6000, easing = LinearEasing)), label = "pulse")
    BoxWithConstraints(
        Modifier.widthIn(max = 460.dp).fillMaxWidth().height(104.dp).clip(CircleShape).background(c.surfaceContainerHighest),
        Alignment.Center,
    ) {
        val reach = with(LocalDensity.current) { ((maxWidth - 104.dp) / 2).toPx() }
        fun far() = (at.value / reach).coerceIn(-1f, 1f)
        Row(Modifier.fillMaxSize().padding(horizontal = 32.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Sym(R.drawable.sym_call_end_fill, Modifier.size(32.dp).graphicsLayer { val s = 1f + 0.4f * (-far()).coerceAtLeast(0f); scaleX = s; scaleY = s }, tint = c.error)
            Sym(R.drawable.sym_call_fill, Modifier.size(32.dp).graphicsLayer { val s = 1f + 0.4f * far().coerceAtLeast(0f); scaleX = s; scaleY = s }, tint = c.primary)
        }
        val morph = rememberMorph(MaterialShapes.Cookie9Sided, MaterialShapes.Circle)
        Box(
            Modifier
                .graphicsLayer { translationX = at.value + if (touched) 0f else nudge.value * 6.dp.toPx() }
                .draggable(
                    rememberDraggableState { by ->
                        val was = far().absoluteValue > 0.7f
                        scope.launch { at.snapTo((at.value + by).coerceIn(-reach, reach)) }
                        if (!was && far().absoluteValue > 0.7f) haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                    },
                    Orientation.Horizontal,
                    onDragStarted = { touched = true },
                    onDragStopped = {
                        when {
                            far() > 0.7f -> { haptics.performHapticFeedback(HapticFeedbackType.Confirm); at.animateTo(reach, motion.fastSpatialSpec()); onAnswer() }
                            far() < -0.7f -> { haptics.performHapticFeedback(HapticFeedbackType.Reject); at.animateTo(-reach, motion.fastSpatialSpec()); onDecline() }
                            else -> { at.animateTo(0f, motion.defaultSpatialSpec()); touched = false }
                        }
                    },
                )
                .semantics {
                    contentDescription = "Call"
                    customActions = listOf(
                        CustomAccessibilityAction("Answer") { onAnswer(); true },
                        CustomAccessibilityAction("Decline") { onDecline(); true },
                    )
                }
                .size(92.dp)
                .morph(morph, { pulse.value }) { far().absoluteValue }
                .drawBehind { drawRect(if (far() >= 0f) lerp(c.primaryContainer, c.primary, far()) else lerp(c.primaryContainer, c.error, -far())) },
            Alignment.Center,
        ) {
            Icon(
                painterResource(R.drawable.sym_call_fill),
                tint = { lerp(c.onPrimaryContainer, if (far() >= 0f) c.onPrimary else c.onError, far().absoluteValue) },
                contentDescription = null,
                modifier = Modifier.size(38.dp).graphicsLayer { rotationZ = (-far()).coerceAtLeast(0f) * 135f },
            )
        }
    }
}

@Composable
private fun Controls(on: MutableList<String>, low: Boolean, onEnd: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    val c = MaterialTheme.colorScheme
    val rows = listOf(
        listOf(
            Triple("Mute", R.drawable.sym_mic, R.drawable.sym_mic_off_fill),
            Triple("Speaker", R.drawable.sym_volume_up, R.drawable.sym_volume_up_fill),
            Triple("Video", R.drawable.sym_videocam, R.drawable.sym_videocam_fill),
        ),
        listOf(
            Triple("Hold", R.drawable.sym_pause, R.drawable.sym_play_arrow_fill),
            Triple("Add", R.drawable.sym_person_add, R.drawable.sym_person_remove_fill),
            Triple("Record", R.drawable.sym_radio_button_checked, R.drawable.sym_stop_fill),
        ),
    )
    val tall = if (low) 56.dp else 72.dp
    Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            val touches = remember { List(row.size) { MutableInteractionSource() } }
            ButtonGroup(overflowIndicator = {}, modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), expandedRatio = 0.25f) {
                row.forEachIndexed { i, (name, icon, active) ->
                    customItem({
                        val lit = name in on
                        FilledTonalIconToggleButton(
                            lit,
                            {
                                haptics.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                                if (it) on += name else on -= name
                            },
                            IconButtonDefaults.toggleableShapes(
                                shape = IconButtonDefaults.largeRoundShape, pressedShape = IconButtonDefaults.largePressedShape,
                                checkedShape = IconButtonDefaults.largeSquareShape,
                            ),
                            Modifier.weight(1f).height(tall).animateWidth(touches[i]), interactionSource = touches[i],
                            colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
                                containerColor = c.surfaceContainerHighest, contentColor = c.onSurface,
                                checkedContainerColor = c.primary, checkedContentColor = c.onPrimary,
                            ),
                        ) { Sym(if (lit) active else icon, Modifier.size(32.dp), name) }
                    }, {})
                }
            }
        }
        FilledIconButton(
            onEnd,
            IconButtonDefaults.shapes(CircleShape, RoundedCornerShape(24.dp)),
            Modifier.fillMaxWidth().height(if (low) 64.dp else 84.dp),
            colors = IconButtonDefaults.filledIconButtonColors(c.error, c.onError),
        ) { Sym(R.drawable.sym_call_end_fill, Modifier.size(44.dp), "Hang up") }
    }
}

internal val CallScene = scene(
    name = "Call",
    icon = R.drawable.sym_call,
    keywords = "phone incoming answer dialer ring",
    tile = {
        val motion = MaterialTheme.motionScheme
        val c = MaterialTheme.colorScheme
        val step = beat % 3
        val slide by animateFloatAsState(if (step == 2) 1f else 0f, motion.slowSpatialSpec(), label = "slide")
        val wave = rememberInfiniteTransition(label = "wave").animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "wave")
        val outline = remember { MorphOutline(Morph(MaterialShapes.Cookie9Sided, MaterialShapes.Cookie9Sided)) }
        BoxWithConstraints(Modifier.fillMaxSize().background(c.primaryContainer), Alignment.TopCenter) {
            val run = with(LocalDensity.current) { ((minOf(maxWidth - 24.dp, 320.dp) - 60.dp) / 2).toPx() }
            Box(
                Modifier.padding(top = 14.dp).size(118.dp).drawBehind {
                    repeat(3) { i ->
                        val p = (wave.value + i / 3f) % 1f
                        val d = size.width * (1f + 0.9f * p)
                        translate((size.width - d) / 2, (size.height - d) / 2) {
                            drawPath(outline.path(0f, p * 40f, Size(d, d)), c.primary, alpha = (1f - p) * 0.6f, style = Stroke(mix(8f, 2f, p).dp.toPx()))
                        }
                    }
                },
            ) { PersonPhoto(5 + beat / 3, Modifier.fillMaxSize().clip(MaterialShapes.Cookie9Sided.toShape()), zoom = 0.5f) }
            Box(
                Modifier.align(Alignment.BottomCenter).padding(12.dp).widthIn(max = 320.dp).fillMaxWidth().height(60.dp)
                    .clip(CircleShape).background(c.surface),
            ) {
                Row(Modifier.fillMaxSize().padding(horizontal = 20.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Sym(R.drawable.sym_call_end_fill, tint = c.error)
                    Sym(R.drawable.sym_call_fill, tint = c.primary)
                }
                val morph = rememberMorph(MaterialShapes.Cookie9Sided, MaterialShapes.Circle)
                Box(
                    Modifier.align(Alignment.Center).graphicsLayer { translationX = run * slide }.size(52.dp)
                        .morph(morph, { slide * 180f }) { slide }.background(c.primary),
                    Alignment.Center,
                ) { Sym(R.drawable.sym_call_fill, tint = c.onPrimary) }
            }
        }
    },
) { CallApp() }
