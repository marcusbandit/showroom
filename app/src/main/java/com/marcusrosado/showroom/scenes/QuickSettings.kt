package com.marcusrosado.showroom.scenes

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.scene
import com.marcusrosado.showroom.ui.BackButton
import com.marcusrosado.showroom.ui.LocalNavBar
import com.marcusrosado.showroom.ui.PersonPhoto
import com.marcusrosado.showroom.ui.Sym
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay

@Stable
private class Tile(val name: String, val icon: Int, val iconOn: Int, on: Boolean, wide: Boolean) {
    var on by mutableStateOf(on)
    var wide by mutableStateOf(wide)
}

private fun tiles() = listOf(
    Tile("Wi-Fi", R.drawable.sym_wifi_off, R.drawable.sym_wifi, true, true),
    Tile("Bluetooth", R.drawable.sym_bluetooth, R.drawable.sym_bluetooth_connected, false, true),
    Tile("Flashlight", R.drawable.sym_flashlight_off, R.drawable.sym_flashlight_on_fill, false, false),
    Tile("Do not disturb", R.drawable.sym_do_not_disturb_on, R.drawable.sym_do_not_disturb_on_fill, false, false),
    Tile("Dark theme", R.drawable.sym_contrast, R.drawable.sym_contrast, true, true),
    Tile("Airplane mode", R.drawable.sym_travel, R.drawable.sym_travel, false, false),
    Tile("Location", R.drawable.sym_location_off, R.drawable.sym_location_on_fill, true, false),
    Tile("Rotation", R.drawable.sym_screen_lock_rotation, R.drawable.sym_screen_rotation, false, false),
    Tile("Battery saver", R.drawable.sym_battery_android_full, R.drawable.sym_battery_android_shield, false, false),
)

private val Gap = 8.dp

/** Tiles packed into rows of [columns]. Each one springs to its new place and size when any of them changes. */
@Composable
private fun TileGrid(tiles: List<Tile>, columns: Int, high: Dp, editing: Boolean, modifier: Modifier = Modifier, onTap: (Tile) -> Unit) {
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Dp>()
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val cell = (maxWidth - Gap * (columns - 1)) / columns
        var row = 0
        var col = 0
        val places = tiles.map { t ->
            val span = if (t.wide) 2 else 1
            if (col + span > columns) { row++; col = 0 }
            (row to col).also { col += span }
        }
        val tall by animateDpAsState((high + Gap) * (row + 1) - Gap, spec, label = "tall")
        Box(Modifier.fillMaxWidth().height(tall)) {
            tiles.forEachIndexed { i, t ->
                val (r, c) = places[i]
                val x by animateDpAsState((cell + Gap) * c, spec, label = "x")
                val y by animateDpAsState((high + Gap) * r, spec, label = "y")
                val w by animateDpAsState(if (t.wide) cell * 2 + Gap else cell, spec, label = "w")
                Cell(t, editing, i, Modifier.graphicsLayer { translationX = x.toPx(); translationY = y.toPx() }.size(w, high)) { onTap(t) }
            }
        }
    }
}

@Composable
private fun Cell(tile: Tile, editing: Boolean, index: Int, modifier: Modifier, onTap: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val touch = remember { MutableInteractionSource() }
    val pressed by touch.collectIsPressedAsState()
    val back by animateColorAsState(if (tile.on) c.primary else c.surfaceContainerHighest, motion.defaultEffectsSpec(), label = "back")
    val ink by animateColorAsState(if (tile.on) c.onPrimary else c.onSurface, motion.defaultEffectsSpec(), label = "ink")
    // A pill while it is off, a rounded square while it is on, tighter under a finger.
    val corner by animateDpAsState(if (pressed) 12.dp else if (tile.on) 22.dp else 38.dp, motion.fastSpatialSpec(), label = "corner")
    val squeeze by animateFloatAsState(if (pressed) 0.95f else 1f, motion.fastSpatialSpec(), label = "squeeze")
    val shake = if (!editing) null else rememberInfiniteTransition(label = "shake")
        .animateFloat(-1f, 1f, infiniteRepeatable(tween(150 + index * 7, easing = LinearEasing), RepeatMode.Reverse), label = "shake")
    Box(
        modifier.graphicsLayer {
            scaleX = squeeze
            scaleY = squeeze
            rotationZ = (shake?.value ?: 0f) * if (tile.wide) 0.7f else 1.4f
        },
    ) {
        Row(
            Modifier.fillMaxSize().graphicsLayer { clip = true; shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)) }.background(back)
                .clickable(touch, ripple(), role = Role.Switch, onClick = onTap)
                .semantics { contentDescription = tile.name; toggleableState = ToggleableState(tile.on) }
                .padding(horizontal = if (tile.wide) 18.dp else 0.dp),
            if (tile.wide) Arrangement.spacedBy(12.dp) else Arrangement.Center, Alignment.CenterVertically,
        ) {
            AnimatedContent(tile.on, transitionSpec = { scaleIn(motion.fastSpatialSpec()) + fadeIn() togetherWith fadeOut() }, label = "icon") {
                Sym(if (it) tile.iconOn else tile.icon, Modifier.size(26.dp), tint = ink)
            }
            // One line for one word, so a narrow tile makes it smaller and does not break it.
            if (tile.wide) Text(
                tile.name, color = ink, style = MaterialTheme.typography.titleSmallEmphasized, maxLines = if (' ' in tile.name) 2 else 1,
                autoSize = TextAutoSize.StepBased(9.sp, MaterialTheme.typography.titleSmallEmphasized.fontSize, 0.5.sp), overflow = TextOverflow.Ellipsis,
            )
        }
        AnimatedVisibility(editing, Modifier.align(Alignment.CenterEnd), enter = scaleIn(motion.defaultSpatialSpec()), exit = scaleOut()) {
            Box(Modifier.size(width = 8.dp, height = 28.dp).clip(RoundedCornerShape(4.dp)).background(c.tertiary))
        }
    }
}

/** As thick as a finger, with its icon in the filled part. */
@Composable
private fun Thick(state: SliderState, icon: Int, name: String, high: Dp = 64.dp, onChange: (Float) -> Unit) {
    val haptics = LocalHapticFeedback.current
    val touch = remember { MutableInteractionSource() }
    val c = MaterialTheme.colorScheme
    val colors = SliderDefaults.colors(inactiveTrackColor = c.surfaceContainerHighest)
    Slider(
        state = state,
        onValueChange = {
            if (it != state.value && (it == 0f || it == 1f)) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            onChange(it)
        },
        modifier = Modifier.semantics { contentDescription = name },
        interactionSource = touch, colors = colors,
        thumb = { SliderDefaults.Thumb(touch, colors = colors, thumbSize = DpSize(4.dp, high + 12.dp)) },
        track = {
            Box(contentAlignment = Alignment.CenterStart) {
                SliderDefaults.Track(state, 22.dp, Modifier.height(high), colors = colors, drawStopIndicator = null)
                val filled = state.value > 0.2f
                val ink by animateColorAsState(if (filled) c.onPrimary else c.onSurface, label = "ink")
                val x by animateDpAsState(if (filled) 18.dp else 72.dp, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "x")
                AnimatedContent(icon, Modifier.graphicsLayer { translationX = x.toPx() }, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "icon") {
                    Sym(it, Modifier.size(28.dp), tint = ink)
                }
            }
        },
    )
}

@Stable
private class Playing {
    var on by mutableStateOf(true)
    var track by mutableIntStateOf(3)
    var at by mutableFloatStateOf(0.3f)
}

@Composable
private fun Media(play: Playing, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val haptics = LocalHapticFeedback.current
    val playing = play.on
    val track = play.track
    fun next() {
        play.at = 0f
        play.track = (play.track + 1) % Sample.tracks.size
    }
    LaunchedEffect(playing, track) {
        var last = withFrameNanos { it }
        while (play.on) withFrameNanos {
            play.at += (it - last) / 1e9f / Sample.tracks[play.track].seconds
            last = it
            if (play.at >= 1f) next()
        }
    }
    Surface(modifier.fillMaxWidth().height(184.dp), RoundedCornerShape(36.dp), c.primaryContainer) {
        Box {
            AnimatedContent(track, transitionSpec = { fadeIn(motion.slowEffectsSpec()) togetherWith fadeOut(motion.slowEffectsSpec()) }, label = "photo") {
                Row(Modifier.fillMaxSize()) {
                    Spacer(Modifier.weight(0.34f))
                    PersonPhoto(
                        it, Modifier.weight(0.66f).fillMaxSize().drawFade(c.primaryContainer), zoom = 0.1f,
                    )
                }
            }
            Column(Modifier.fillMaxSize().padding(20.dp)) {
                AnimatedContent(track, Modifier.fillMaxWidth(0.62f), label = "title") {
                    Column {
                        Text(Sample.tracks[it].title, style = MaterialTheme.typography.titleLargeEmphasized, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(Sample.tracks[it].artist, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Spacer(Modifier.weight(1f))
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    FilledIconToggleButton(
                        playing,
                        {
                            haptics.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                            play.on = it
                        },
                        IconButtonDefaults.toggleableShapes(IconButtonDefaults.mediumRoundShape, IconButtonDefaults.mediumPressedShape, IconButtonDefaults.mediumSquareShape),
                        Modifier.size(72.dp, 60.dp),
                        colors = IconButtonDefaults.filledIconToggleButtonColors(c.primary, c.onPrimary, checkedContainerColor = c.primary, checkedContentColor = c.onPrimary),
                    ) { Sym(if (playing) R.drawable.sym_pause_fill else R.drawable.sym_play_arrow_fill, Modifier.size(32.dp), if (playing) "Pause" else "Play") }
                    // Over the photo, so it stands on a colour of its own.
                    Row(
                        Modifier.weight(1f).height(60.dp).clip(RoundedCornerShape(30.dp)).background(c.primaryContainer.copy(alpha = 0.86f)).padding(start = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LinearWavyProgressIndicator(
                            { play.at }, Modifier.weight(1f), trackColor = c.onPrimaryContainer.copy(alpha = 0.24f), amplitude = if (playing) MediaWave else MediaStill,
                        )
                        IconButton({ next(); haptics.performHapticFeedback(HapticFeedbackType.ContextClick) }, IconButtonDefaults.shapes()) {
                            Sym(R.drawable.sym_skip_next_fill, description = "Next")
                        }
                    }
                }
            }
        }
    }
}

private val MediaWave: (Float) -> Float = { 1f }
private val MediaStill: (Float) -> Float = { 0f }

/** Lets a picture come out of [color] on its left side. */
private fun Modifier.drawFade(color: Color) = drawWithContent {
    drawContent()
    drawRect(Brush.horizontalGradient(0f to color, 0.55f to color.copy(alpha = 0f)))
}

private val HourMinute = DateTimeFormatter.ofPattern("HH:mm")

@Composable
private fun QuickSettingsApp() {
    val c = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val haptics = LocalHapticFeedback.current
    val tiles = remember { tiles() }
    var editing by remember { mutableStateOf(false) }
    val brightness = rememberSliderState(0.7f)
    val volume = rememberSliderState(0.45f)
    val notices = remember { mutableStateListOf(0, 1, 2, 3) }
    val play = remember { Playing() }
    val time by produceState(LocalTime.now()) {
        while (true) {
            value = LocalTime.now()
            delay(60_000 - System.currentTimeMillis() % 60_000)
        }
    }
    BackHandler(editing) { editing = false }
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = LocalNavBar.current

    Box(Modifier.fillMaxSize().background(c.surface)) {
        PersonPhoto(1, Modifier.fillMaxSize().blur(36.dp))
        Box(Modifier.fillMaxSize().drawBehind { drawRect(c.surface, alpha = 0.72f - 0.24f * brightness.value) })
        LazyColumn(
            Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = top + 8.dp, bottom = bottom + 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item(key = "head") {
                Row(Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    BackButton()
                    Text(time.format(HourMinute), Modifier.weight(1f).padding(start = 8.dp), color = c.onSurface, style = MaterialTheme.typography.displaySmallEmphasized)
                    FilledTonalIconToggleButton(
                        editing, { editing = it; haptics.performHapticFeedback(HapticFeedbackType.ContextClick) },
                        IconButtonDefaults.toggleableShapes(), Modifier.size(56.dp, 48.dp),
                    ) { Sym(if (editing) R.drawable.sym_check else R.drawable.sym_edit, description = "Edit") }
                }
            }
            item(key = "sliders") {
                Column(Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(bottom = 12.dp)) {
                    Thick(brightness, R.drawable.sym_brightness_6_fill, "Brightness") { brightness.value = it }
                    Thick(
                        volume,
                        if (volume.value == 0f) R.drawable.sym_volume_off_fill else if (volume.value < 0.5f) R.drawable.sym_volume_down_fill else R.drawable.sym_volume_up_fill,
                        "Volume",
                    ) { volume.value = it }
                }
            }
            item(key = "tiles") {
                TileGrid(tiles, 4, 76.dp, editing, Modifier.widthIn(max = 560.dp)) { t ->
                    if (editing) {
                        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        t.wide = !t.wide
                    } else {
                        haptics.performHapticFeedback(if (t.on) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn)
                        t.on = !t.on
                    }
                }
            }
            item(key = "media") { Media(play, Modifier.widthIn(max = 560.dp).padding(vertical = 16.dp)) }
            itemsIndexed(notices, key = { _, n -> n }) { i, n ->
                val state = rememberSwipeToDismissBoxState()
                SwipeToDismissBox(
                    state, {},
                    Modifier.widthIn(max = 560.dp).padding(bottom = ListItemDefaults.SegmentedGap).animateItem(placementSpec = motion.defaultSpatialSpec()),
                    onDismiss = { notices -= n; haptics.performHapticFeedback(HapticFeedbackType.GestureEnd) },
                ) {
                    val m = Sample.mails[listOf(0, 4, 2, 6)[n]]
                    SegmentedListItem(
                        onClick = {}, shapes = ListItemDefaults.segmentedShapes(i, notices.size),
                        leadingContent = { Sender(m.from, 48.dp) },
                        supportingContent = { Text(m.snippet, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                        trailingContent = { Text(m.time) },
                    ) { Text(m.from, style = MaterialTheme.typography.titleMediumEmphasized, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                }
            }
            item(key = "clear") {
                AnimatedVisibility(notices.isNotEmpty(), Modifier.animateItem(), enter = scaleIn(), exit = scaleOut()) {
                    FilledTonalButton(
                        { notices.clear(); haptics.performHapticFeedback(HapticFeedbackType.Confirm) },
                        shapes = ButtonDefaults.shapes(), modifier = Modifier.padding(top = 12.dp),
                    ) { Text("Clear all") }
                }
            }
        }
    }
}

internal val QuickSettingsScene = scene(
    name = "Quick settings",
    icon = R.drawable.sym_tune,
    keywords = "panel tiles brightness volume notifications shade",
    tile = {
        val tiles = remember { tiles().take(6) }
        val level = rememberSliderState(0.6f)
        val spec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
        LaunchedEffect(beat) { animate(level.value, listOf(0.35f, 0.85f, 0.6f)[beat % 3], animationSpec = spec) { v, _ -> level.value = v.coerceIn(0f, 1f) } }
        LaunchedEffect(beat) {
            // One tile is switched on each beat, and every other time another one changes its size.
            tiles[(beat * 5).mod(6)].let { it.on = !it.on }
            if (beat % 2 == 0) {
                val grown = (beat / 2).mod(3)
                tiles.forEachIndexed { i, t -> t.wide = i == grown || i == grown + 3 }
            }
        }
        Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp), Arrangement.SpaceEvenly) {
            TileGrid(tiles, 4, 60.dp, false) {}
            Thick(level, R.drawable.sym_brightness_6_fill, "", 48.dp) {}
        }
    },
) { QuickSettingsApp() }
