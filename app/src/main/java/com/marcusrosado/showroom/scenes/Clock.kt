package com.marcusrosado.showroom.scenes

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.scene
import com.marcusrosado.showroom.ui.BackButton
import com.marcusrosado.showroom.ui.Sym
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

private enum class Page(val label: String, val icon: Int, val iconOn: Int) {
    Alarms("Alarms", R.drawable.sym_alarm, R.drawable.sym_alarm_fill),
    Clock("Clock", R.drawable.sym_schedule, R.drawable.sym_schedule_fill),
    Timer("Timer", R.drawable.sym_hourglass_empty, R.drawable.sym_hourglass_full_fill),
    Stopwatch("Stopwatch", R.drawable.sym_timer, R.drawable.sym_timer_fill),
}

private val Tabular = "tnum"

@Stable
private class Wake(val id: Int, val time: String, val label: String, days: Set<Int>, on: Boolean) {
    var on by mutableStateOf(on)
    var days by mutableStateOf(days)
}

private val DayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

private fun daysOf(text: String): Set<Int> = when (text) {
    "Weekdays" -> (0..4).toSet()
    "Every day" -> (0..6).toSet()
    "Sun to Thu" -> setOf(6, 0, 1, 2, 3)
    else -> text.split(", ").map { DayNames.indexOf(it) }.filter { it >= 0 }.toSet()
}

private fun textOf(days: Set<Int>): String = when (days) {
    (0..6).toSet() -> "Every day"
    (0..4).toSet() -> "Weekdays"
    emptySet<Int>() -> "Once"
    else -> days.sorted().joinToString { DayNames[it] }
}

/** Both the timer and the stopwatch run on when another page is shown, and while the phone sleeps. */
@Stable
private class Running {
    var total by mutableFloatStateOf(0f)
        private set
    var left by mutableFloatStateOf(0f)
        private set
    var ticking by mutableStateOf(false)
        private set
    var rounds by mutableIntStateOf(0)
        private set
    var watch by mutableFloatStateOf(0f)
        private set
    var watching by mutableStateOf(false)
        private set
    val laps = mutableStateListOf<Float>()

    // When the timer is done, and when the stopwatch began if its pauses are left out.
    private var end = 0L
    private var start = 0L

    fun set(seconds: Float) {
        total = seconds
        left = seconds
    }

    fun clear() {
        ticking = false
        set(0f)
    }

    fun more(seconds: Int) {
        left += seconds
        end += seconds * 1000L
        total = maxOf(total, left)
    }

    fun tick(on: Boolean) {
        end = SystemClock.elapsedRealtime() + (left * 1000).toLong()
        ticking = on
    }

    fun watch(on: Boolean) {
        start = SystemClock.elapsedRealtime() - (watch * 1000).toLong()
        watching = on
    }

    fun lap() = laps.add(0, watch)

    fun reset() {
        watch = 0f
        laps.clear()
    }

    fun frame() {
        val now = SystemClock.elapsedRealtime()
        if (watching) watch = (now - start) / 1000f
        if (ticking) {
            left = ((end - now) / 1000f).coerceAtLeast(0f)
            if (left == 0f) {
                ticking = false
                rounds++
            }
        }
    }
}

@Composable
private fun ClockApp() {
    var page by rememberSaveable { mutableStateOf(Page.Clock) }
    val alarms = remember {
        mutableStateListOf(*Sample.alarms.mapIndexed { i, a -> Wake(i, a.time, a.label, daysOf(a.days), i % 2 == 1) }.toTypedArray())
    }
    var made by remember { mutableIntStateOf(alarms.size) }
    val run = remember { Running() }
    val motion = MaterialTheme.motionScheme
    val haptics = LocalHapticFeedback.current
    BackHandler(page != Page.Clock) { page = Page.Clock }

    LaunchedEffect(run.ticking, run.watching) {
        while (run.ticking || run.watching) withFrameNanos { run.frame() }
    }
    LaunchedEffect(run.rounds) {
        if (run.rounds > 0) repeat(3) { haptics.performHapticFeedback(HapticFeedbackType.LongPress); delay(220) }
    }

    var adding by remember { mutableStateOf(false) }
    Scaffold(
        topBar = { TopAppBar(title = { Text(page.label, style = MaterialTheme.typography.titleLargeEmphasized) }, navigationIcon = { BackButton() }) },
        bottomBar = {
            ShortNavigationBar {
                Page.entries.forEach { p ->
                    ShortNavigationBarItem(
                        selected = p == page,
                        onClick = { if (p != page) { haptics.performHapticFeedback(HapticFeedbackType.SegmentTick); page = p } },
                        icon = { Sym(if (p == page) p.iconOn else p.icon) },
                        label = { Text(p.label, maxLines = 1, softWrap = false) },
                    )
                }
            }
        },
        floatingActionButton = {
            LargeFloatingActionButton(
                { adding = true },
                Modifier.animateFloatingActionButton(page == Page.Alarms, Alignment.BottomEnd),
                shape = MaterialShapes.Cookie9Sided.toShape(),
                elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
            ) { Sym(R.drawable.sym_add, Modifier.size(36.dp), "Add") }
        },
    ) { padding ->
        AnimatedContent(
            page, Modifier.fillMaxSize().padding(padding),
            transitionSpec = { fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), 0.9f) togetherWith fadeOut(motion.fastEffectsSpec()) },
            label = "page",
        ) {
            when (it) {
                Page.Alarms -> Alarms(alarms)
                Page.Clock -> World()
                Page.Timer -> Timer(run)
                Page.Stopwatch -> Stopwatch(run)
            }
        }
    }
    if (adding) {
        val state = rememberTimePickerState(7, 30, is24Hour = true)
        TimePickerDialog(
            onDismissRequest = { adding = false },
            title = { TimePickerDialogDefaults.Title(TimePickerDisplayMode.Picker) },
            confirmButton = {
                TextButton({
                    alarms.add(0, Wake(made++, "%02d:%02d".format(state.hour, state.minute), "Alarm", emptySet(), true))
                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    adding = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton({ adding = false }) { Text("Cancel") } },
        ) { TimePicker(state) }
    }
}

@Composable
private fun Alarms(alarms: MutableList<Wake>) {
    var open by remember { mutableStateOf<Int?>(null) }
    val haptics = LocalHapticFeedback.current
    val motion = MaterialTheme.motionScheme
    BackHandler(open != null) { open = null }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items(alarms, key = { it.id }) { a ->
            val c = MaterialTheme.colorScheme
            val out = open == a.id
            val back by animateColorAsState(if (a.on) c.primaryContainer else c.surfaceContainerHigh, motion.defaultEffectsSpec(), label = "back")
            val ink by animateColorAsState(if (a.on) c.onPrimaryContainer else c.onSurfaceVariant, motion.defaultEffectsSpec(), label = "ink")
            val corner by animateDpAsState(if (a.on) 40.dp else 24.dp, motion.defaultSpatialSpec(), label = "corner")
            Surface(
                onClick = { open = if (out) null else a.id },
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().animateItem(placementSpec = motion.defaultSpatialSpec()),
                shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)), color = back, contentColor = ink,
            ) {
                Column(Modifier.padding(horizontal = 24.dp, vertical = 18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(a.time, style = MaterialTheme.typography.displayMediumEmphasized.copy(fontFeatureSettings = Tabular), maxLines = 1)
                            Text(a.label, style = MaterialTheme.typography.titleMedium)
                            Text(textOf(a.days), style = MaterialTheme.typography.bodyMedium)
                        }
                        Switch(
                            a.on,
                            {
                                haptics.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                                a.on = it
                            },
                            thumbContent = { Sym(if (a.on) R.drawable.sym_check else R.drawable.sym_close, Modifier.size(SwitchDefaults.IconSize)) },
                        )
                    }
                    AnimatedVisibility(out, enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(), exit = shrinkVertically(motion.defaultSpatialSpec()) + fadeOut()) {
                        Column(Modifier.padding(top = 16.dp), Arrangement.spacedBy(12.dp)) {
                            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
                                DayNames.forEachIndexed { d, name ->
                                    Joined(d, 7, d in a.days, {
                                        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                        a.days = if (d in a.days) a.days - d else a.days + d
                                    }) { Text(name.take(1)) }
                                }
                            }
                            FilledTonalButton({ alarms -= a; open = null }, shapes = ButtonDefaults.shapes(), modifier = Modifier.align(Alignment.End)) {
                                Sym(R.drawable.sym_delete, Modifier.size(ButtonDefaults.IconSize), "Delete")
                            }
                        }
                    }
                }
            }
        }
    }
}

/** A cookie that turns one bump every five seconds, with hands on it. */
@Composable
private fun Face(size: Dp, seconds: () -> Double, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val cookie = remember { MorphOutline(Morph(MaterialShapes.Cookie12Sided, MaterialShapes.Cookie12Sided)) }
    val sun = remember { MorphOutline(Morph(MaterialShapes.Sunny, MaterialShapes.Sunny)) }
    Box(modifier.size(size).drawBehind {
        val s = seconds()
        val r = this.size.minDimension / 2
        drawPath(cookie.path(0f, (s * 6 % 360).toFloat(), this.size), c.primaryContainer)
        repeat(12) { i ->
            val a = i / 12.0 * 2 * PI
            val at = center + Offset(sin(a).toFloat(), -cos(a).toFloat()) * (r * 0.74f)
            drawCircle(c.onPrimaryContainer, if (i % 3 == 0) r * 0.035f else r * 0.018f, at)
        }
        hand(s / 43200, r * 0.42f, r * 0.13f, c.primary)
        hand(s / 3600, r * 0.62f, r * 0.085f, c.onPrimaryContainer)
        val a = s / 60 * 2 * PI
        val dot = r * 0.24f
        val at = center + Offset(sin(a).toFloat(), -cos(a).toFloat()) * (r * 0.74f)
        translate(at.x - dot / 2, at.y - dot / 2) { drawPath(sun.path(0f, (s * 30 % 360).toFloat(), Size(dot, dot)), c.tertiary) }
        drawCircle(c.tertiary, r * 0.045f)
    })
}

private fun DrawScope.hand(turns: Double, length: Float, width: Float, color: androidx.compose.ui.graphics.Color) {
    val a = turns * 2 * PI
    drawLine(color, center, center + Offset(sin(a).toFloat(), -cos(a).toFloat()) * length, width, StrokeCap.Round)
}

private val Zones = listOf(
    "Asia/Tokyo", "Europe/Lisbon", "America/Lima", "Atlantic/Reykjavik", "Asia/Amman",
    "Europe/Oslo", "Africa/Casablanca", "Europe/Athens", "America/Mexico_City", "Europe/Brussels",
).map { ZoneId.of(it) }

@Composable
private fun World() {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) withFrameNanos { now = System.currentTimeMillis() } }
    val zone = remember { ZoneId.systemDefault() }
    val offset = remember { ZonedDateTime.now(zone).offset.totalSeconds }
    val minute by remember { derivedStateOf { now / 60_000 } }
    val short = remember { DateTimeFormatter.ofPattern("HH:mm") }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val size = minOf(maxWidth - 48.dp, maxHeight * 0.86f, 380.dp)
        LazyColumn(
            Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            item { Face(size, { now / 1000.0 + offset }, Modifier.padding(top = 8.dp)) }
            item {
                Text(
                    minute.let { LocalTime.now().format(short) }, Modifier.padding(vertical = 12.dp),
                    style = MaterialTheme.typography.displayLargeEmphasized.copy(fontFeatureSettings = Tabular), color = MaterialTheme.colorScheme.primary,
                )
            }
            itemsIndexed(Zones) { i, z ->
                SegmentedListItem(
                    shapes = ListItemDefaults.segmentedShapes(i, Zones.size),
                    modifier = Modifier.widthIn(max = 600.dp),
                    supportingContent = { Text(Sample.places[i].area) },
                    trailingContent = {
                        Text(
                            minute.let { ZonedDateTime.now(z).format(short) },
                            style = MaterialTheme.typography.headlineMediumEmphasized.copy(fontFeatureSettings = Tabular),
                        )
                    },
                ) { Text(Sample.places[i].name) }
            }
        }
    }
}

@Composable
private fun Timer(run: Running) {
    val motion = MaterialTheme.motionScheme
    val haptics = LocalHapticFeedback.current
    val set = run.total > 0f
    val hours = rememberScrollFieldState(24, 0)
    val minutes = rememberScrollFieldState(60, 1)
    val seconds = rememberScrollFieldState(60, 30)
    listOf(hours, minutes, seconds).forEach { s ->
        LaunchedEffect(s) {
            var first = true
            androidx.compose.runtime.snapshotFlow { s.selectedOption }.collect {
                if (!first) haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
                first = false
            }
        }
    }
    val chosen by remember { derivedStateOf { hours.selectedOption * 3600 + minutes.selectedOption * 60 + seconds.selectedOption } }

    Box(Modifier.fillMaxSize()) {
        Halves(
            below = 128.dp,
            modifier = Modifier.fillMaxSize(),
            first = {
                AnimatedContent(
                    set, contentAlignment = Alignment.Center,
                    transitionSpec = { scaleIn(motion.defaultSpatialSpec(), 0.6f) + fadeIn() togetherWith scaleOut(targetScale = 0.8f) + fadeOut() },
                    label = "set",
                ) { going ->
                    if (going) Ring(run) else Row(
                        Modifier.widthIn(max = 420.dp).padding(horizontal = 24.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically,
                    ) {
                        listOf(hours to "Hours", minutes to "Minutes", seconds to "Seconds").forEach { (s, name) ->
                            ScrollField(
                                s, name, Modifier.weight(1f).height(220.dp),
                                colors = ScrollFieldDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, selectedContentColor = MaterialTheme.colorScheme.primary),
                            )
                        }
                    }
                }
            },
            second = {
                val touches = remember { List(3) { MutableInteractionSource() } }
                val done by remember { derivedStateOf { run.total > 0f && run.left == 0f } }
                ButtonGroup(overflowIndicator = {}, modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth().padding(horizontal = 24.dp), expandedRatio = 0.25f) {
                    if (set) customItem({
                        FilledTonalIconButton({ run.clear() }, IconButtonDefaults.shapes(), Modifier.weight(1f).height(96.dp).animateWidth(touches[0]), interactionSource = touches[0]) {
                            Sym(R.drawable.sym_close, Modifier.size(32.dp), "Clear")
                        }
                    }, {})
                    customItem({
                        FilledIconToggleButton(
                            run.ticking,
                            {
                                haptics.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                                if (!set) run.set(chosen.toFloat()) else if (done) run.set(run.total)
                                run.tick(it)
                            },
                            IconButtonDefaults.toggleableShapes(IconButtonDefaults.largeRoundShape, IconButtonDefaults.largePressedShape, IconButtonDefaults.largeSquareShape),
                            Modifier.weight(1.8f).height(96.dp).animateWidth(touches[1]), enabled = set || chosen > 0, interactionSource = touches[1],
                            colors = strong(),
                        ) {
                            Sym(
                                if (run.ticking) R.drawable.sym_pause_fill else if (done) R.drawable.sym_replay else R.drawable.sym_play_arrow_fill,
                                Modifier.size(44.dp), if (run.ticking) "Pause" else "Start",
                            )
                        }
                    }, {})
                    if (set) customItem({
                        FilledTonalButton(
                            { run.more(60); haptics.performHapticFeedback(HapticFeedbackType.ContextClick) },
                            shapes = ButtonDefaults.shapesFor(96.dp), modifier = Modifier.weight(1f).height(96.dp).animateWidth(touches[2]),
                            contentPadding = PaddingValues(4.dp), interactionSource = touches[2],
                        ) { Text("+1:00", style = MaterialTheme.typography.titleLargeEmphasized, maxLines = 1, softWrap = false) }
                    }, {})
                }
            },
        )
        Celebration(run.rounds, Modifier.fillMaxSize())
    }
}

@Composable
private fun strong() = MaterialTheme.colorScheme.run {
    IconButtonDefaults.filledIconToggleButtonColors(
        containerColor = primary, contentColor = onPrimary, checkedContainerColor = primary, checkedContentColor = onPrimary,
    )
}

@Composable
private fun Ring(run: Running) {
    val c = MaterialTheme.colorScheme
    BoxWithConstraints(Modifier.fillMaxSize().padding(16.dp), Alignment.Center) {
        val size = minOf(maxWidth, maxHeight, 400.dp)
        val stroke = with(LocalDensity.current) { Stroke(14.dp.toPx(), cap = StrokeCap.Round) }
        val amplitude = remember(run.ticking) { { _: Float -> if (run.ticking) 1f else 0f } }
        val done by remember { derivedStateOf { run.left == 0f } }
        Box(Modifier.size(size), Alignment.Center) {
            Box(
                Modifier.fillMaxSize(0.76f).shifting(if (done) 1 else 0, RingShapes, { run.left * 12f })
                    .background(if (done) c.tertiaryContainer else c.surfaceContainerHigh),
            )
            CircularWavyProgressIndicator(
                progress = { if (run.total > 0f) run.left / run.total else 0f },
                modifier = Modifier.fillMaxSize(), stroke = stroke, trackStroke = stroke, amplitude = amplitude,
                wavelength = 48.dp, gapSize = 10.dp,
            )
            val left by remember { derivedStateOf { ceil(run.left).toInt() } }
            val text = if (left >= 3600) "%d:%02d:%02d".format(left / 3600, left / 60 % 60, left % 60) else clock(left)
            Text(
                text, maxLines = 1, softWrap = false, color = if (done) c.onTertiaryContainer else c.onSurface,
                style = when {
                    size < 150.dp -> MaterialTheme.typography.titleLargeEmphasized
                    size < 240.dp -> MaterialTheme.typography.headlineMediumEmphasized
                    left >= 3600 || size < 300.dp -> MaterialTheme.typography.displaySmallEmphasized
                    else -> MaterialTheme.typography.displayLargeEmphasized
                }
                    .copy(fontFeatureSettings = Tabular),
            )
        }
    }
}

private val RingShapes = listOf(MaterialShapes.Cookie12Sided, MaterialShapes.SoftBurst)
private val WatchShapes = listOf(MaterialShapes.Circle, MaterialShapes.Cookie12Sided)

private fun exact(t: Float): String = "%d:%02d.%02d".format((t / 60).toInt(), (t % 60).toInt(), (t * 100 % 100).toInt())

@Composable
private fun Stopwatch(run: Running) {
    val c = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val haptics = LocalHapticFeedback.current
    Halves(
        below = 330.dp,
        modifier = Modifier.fillMaxSize(),
        wide = 360.dp,
        first = {
            BoxWithConstraints(Modifier.fillMaxSize(), Alignment.Center) {
                val size = minOf(maxWidth - 32.dp, maxHeight - 8.dp, 380.dp)
                Box(Modifier.size(size).shifting(if (run.watching) 1 else 0, WatchShapes, { run.watch * 20f }).background(c.tertiaryContainer))
                Elapsed({ run.watch }, small = size < 260.dp)
            }
        },
        second = {
            Column(Modifier.widthIn(max = 480.dp).fillMaxSize().padding(horizontal = 24.dp, vertical = 8.dp)) {
                val touches = remember { List(2) { MutableInteractionSource() } }
                ButtonGroup(overflowIndicator = {}, modifier = Modifier.fillMaxWidth(), expandedRatio = 0.25f) {
                    customItem({
                        FilledIconToggleButton(
                            run.watching,
                            {
                                haptics.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                                run.watch(it)
                            },
                            IconButtonDefaults.toggleableShapes(IconButtonDefaults.largeRoundShape, IconButtonDefaults.largePressedShape, IconButtonDefaults.largeSquareShape),
                            Modifier.weight(1.8f).height(96.dp).animateWidth(touches[0]), interactionSource = touches[0], colors = strong(),
                        ) { Sym(if (run.watching) R.drawable.sym_pause_fill else R.drawable.sym_play_arrow_fill, Modifier.size(44.dp), if (run.watching) "Pause" else "Start") }
                    }, {})
                    customItem({
                        FilledTonalIconButton(
                            {
                                haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                                if (run.watching) run.lap() else run.reset()
                            },
                            IconButtonDefaults.shapes(), Modifier.weight(1f).height(96.dp).animateWidth(touches[1]),
                            enabled = run.watching || run.watch > 0f, interactionSource = touches[1],
                        ) { Sym(if (run.watching) R.drawable.sym_flag_fill else R.drawable.sym_replay, Modifier.size(32.dp), if (run.watching) "Lap" else "Reset") }
                    }, {})
                }
                LazyColumn(
                    Modifier.fillMaxWidth().weight(1f).padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
                ) {
                    itemsIndexed(run.laps, key = { i, _ -> run.laps.size - i }) { i, lap ->
                        val n = run.laps.size - i
                        SegmentedListItem(
                            shapes = ListItemDefaults.segmentedShapes(i, run.laps.size),
                            modifier = Modifier.animateItem(placementSpec = motion.defaultSpatialSpec()),
                            leadingContent = { Text("$n", style = MaterialTheme.typography.titleMediumEmphasized, color = c.primary) },
                            trailingContent = { Text(exact(lap), style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = Tabular)) },
                        ) {
                            Text(exact(lap - (run.laps.getOrNull(i + 1) ?: 0f)), style = MaterialTheme.typography.titleLargeEmphasized.copy(fontFeatureSettings = Tabular))
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun Elapsed(time: () -> Float, small: Boolean) = Text(
    exact(time()), maxLines = 1, softWrap = false, color = MaterialTheme.colorScheme.onTertiaryContainer,
    style = (if (small) MaterialTheme.typography.displaySmallEmphasized else MaterialTheme.typography.displayLargeEmphasized).copy(fontFeatureSettings = Tabular),
)

internal val ClockScene = scene(
    name = "Clock",
    icon = R.drawable.sym_schedule,
    keywords = "alarm timer stopwatch time world analog",
    tile = {
        val c = MaterialTheme.colorScheme
        val motion = MaterialTheme.motionScheme
        var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
        LaunchedEffect(Unit) { while (true) withFrameNanos { now = System.currentTimeMillis() } }
        val offset = remember { ZonedDateTime.now().offset.totalSeconds }
        Row(Modifier.fillMaxSize().padding(horizontal = 14.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
            Face(172.dp, { now / 1000.0 + offset })
            Column(Modifier.weight(1f), Arrangement.spacedBy(8.dp)) {
                repeat(2) { i ->
                    val lit = on == (i == 0)
                    val back by animateColorAsState(if (lit) c.tertiaryContainer else c.surfaceContainerHighest, motion.defaultEffectsSpec(), label = "back")
                    val corner by animateDpAsState(if (lit) 36.dp else 18.dp, motion.defaultSpatialSpec(), label = "corner")
                    Column(
                        Modifier.fillMaxWidth().graphicsLayer { clip = true; shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)) }.background(back)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        Text(
                            Sample.alarms[i].time, style = MaterialTheme.typography.headlineSmallEmphasized, maxLines = 1,
                            color = if (lit) c.onTertiaryContainer else c.onSurfaceVariant,
                        )
                        Switch(lit, {}, Modifier.align(Alignment.End))
                    }
                }
            }
        }
    },
) { ClockApp() }
