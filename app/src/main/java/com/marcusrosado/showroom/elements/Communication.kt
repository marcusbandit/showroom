package com.marcusrosado.showroom.elements

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.Mail
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.element
import com.marcusrosado.showroom.ui.Flow
import com.marcusrosado.showroom.ui.MiniScreen
import com.marcusrosado.showroom.ui.PersonPhoto
import com.marcusrosado.showroom.ui.Stack
import com.marcusrosado.showroom.ui.Sym
import com.marcusrosado.showroom.ui.Tag
import com.marcusrosado.showroom.ui.quietClick
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** A slider no wider than it is useful. */
@Composable
private fun Dial(value: Float, range: ClosedFloatingPointRange<Float> = 0f..1f, onChange: (Float) -> Unit) =
    Slider(value, onChange, Modifier.widthIn(max = 420.dp), valueRange = range)

@Composable
internal fun MailRow(mail: Mail, modifier: Modifier = Modifier, trailing: (@Composable () -> Unit)? = null) = ListItem(
    modifier,
    leadingContent = {
        val person = Sample.people.indexOfFirst { it.name == mail.from }
        if (person >= 0) {
            PersonPhoto(person, Modifier.size(48.dp).clip(CircleShape), zoom = 0.8f)
        } else {
            Surface(Modifier.size(48.dp), CircleShape, MaterialTheme.colorScheme.secondaryContainer) {
                Sym(R.drawable.sym_mail, Modifier.padding(12.dp))
            }
        }
    },
    supportingContent = { Text(mail.subject, maxLines = 1, overflow = TextOverflow.Ellipsis) },
    trailingContent = trailing,
) { Text(mail.from, maxLines = 1, overflow = TextOverflow.Ellipsis) }

// Badges

/** A badge that pops in and out, and rolls its number over. Zero hides it, null is a plain dot. */
@Composable
private fun LiveBadge(count: Int?, modifier: Modifier = Modifier, color: Color = BadgeDefaults.containerColor) {
    val motion = MaterialTheme.motionScheme
    // On its way out it keeps showing what it had.
    val last = remember { arrayOf(count) }
    if (count != 0) last[0] = count
    val shown = last[0]
    AnimatedVisibility(
        visible = count != 0,
        modifier = modifier,
        enter = scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
        exit = scaleOut(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
    ) {
        if (shown == null) {
            Badge(containerColor = color)
        } else {
            Badge(containerColor = color) {
                AnimatedContent(
                    shown,
                    transitionSpec = {
                        val up = if (targetState > initialState) 1 else -1
                        (slideInVertically(motion.fastSpatialSpec()) { it * up } + fadeIn(motion.fastEffectsSpec())) togetherWith
                            (slideOutVertically(motion.fastSpatialSpec()) { -it * up } + fadeOut(motion.fastEffectsSpec()))
                    },
                    label = "count",
                ) { Text(if (it > 999) "999+" else "$it") }
            }
        }
    }
}

private class Place(val label: String, val icon: Int, val fill: Int)

private val Places = listOf(
    Place(Sample.tabs[0], R.drawable.sym_home, R.drawable.sym_home_fill),
    Place(Sample.tabs[1], R.drawable.sym_inbox, R.drawable.sym_inbox_fill),
    Place(Sample.tabs[2], R.drawable.sym_calendar_month, R.drawable.sym_calendar_month_fill),
    Place(Sample.tabs[3], R.drawable.sym_music_note, R.drawable.sym_music_note_fill),
)

private val Badges = element(
    name = "Badge",
    icon = R.drawable.sym_mark_chat_unread,
    keywords = "count dot notification unread",
    tile = {
        // Badges are tiny at their own size.
        Row(
            Modifier.graphicsLayer { scaleX = 1.7f; scaleY = 1.7f },
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            BadgedBox({ LiveBadge(1 + beat % 12) }) { Sym(R.drawable.sym_mail_fill) }
            BadgedBox({ LiveBadge(if (on) null else 0) }) { Sym(R.drawable.sym_notifications_fill) }
        }
    },
) {
    specimen("Badge") {
        Flow(gap = 24.dp) {
            listOf(null, 3, 24, 1000).forEachIndexed { i, count ->
                var shown by remember { mutableStateOf(true) }
                // A tap pops the badge out, and it comes back by itself.
                LaunchedEffect(shown) { if (!shown) { delay(600); shown = true } }
                // Not an icon button: its shape would cut off the wide badges.
                Box(Modifier.size(56.dp).quietClick { shown = false }, contentAlignment = Alignment.Center) {
                    BadgedBox({ LiveBadge(if (shown) count else 0) }) { Sym(Places[i].icon, description = Places[i].label) }
                }
            }
        }
    }
    specimen("BadgedBox") {
        var count by remember { mutableIntStateOf(997) }
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton({ if (count > 0) count-- }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_remove, description = "Remove") }
            BadgedBox({ LiveBadge(count) }) { Sym(R.drawable.sym_mail, Modifier.size(40.dp)) }
            FilledTonalIconButton({ if (count < 1000) count++ }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_add, description = "Add") }
            FilledTonalIconButton({ count = 0 }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_done_all, description = "Mark read") }
        }
    }
    specimen("ShortNavigationBarItem", "BadgedBox", bleed = true) {
        var here by remember { mutableIntStateOf(0) }
        val counts = remember { mutableStateListOf(0, 12, 1, 3) }
        ShortNavigationBar {
            Places.forEachIndexed { i, place ->
                ShortNavigationBarItem(
                    selected = here == i,
                    onClick = {
                        if (here != i) {
                            counts[here] = counts[here] + 1 + i
                            here = i
                            counts[i] = 0
                        }
                    },
                    icon = { BadgedBox({ LiveBadge(counts[i]) }) { Sym(if (here == i) place.fill else place.icon) } },
                    label = { Text(place.label, maxLines = 1) },
                )
            }
        }
    }
    specimen("BadgeDefaults.containerColor") {
        val c = MaterialTheme.colorScheme
        Flow(gap = 20.dp) {
            listOf(BadgeDefaults.containerColor, c.primary, c.secondary, c.tertiary).forEachIndexed { i, color ->
                var count by remember { mutableIntStateOf(i + 1) }
                BadgedBox({ LiveBadge(count, color = color) }) {
                    Surface({ count++ }, shape = CircleShape) {
                        PersonPhoto(i, Modifier.size(56.dp), zoom = 0.8f, contentDescription = Sample.people[i].name)
                    }
                }
            }
        }
    }
}

// Progress

private val Steps = listOf(0.2f, 0.45f, 0.7f, 1f)

@Composable
private fun steppedProgress(beat: Int) =
    animateFloatAsState(Steps[beat % Steps.size], ProgressIndicatorDefaults.ProgressAnimationSpec, label = "progress")

private val Bar = Modifier.widthIn(max = 420.dp).fillMaxWidth()

private val Progress = element(
    name = "Progress indicator",
    icon = R.drawable.sym_progress_activity,
    keywords = "loading linear circular bar spinner",
    tile = {
        val progress = steppedProgress(beat)
        Stack(Modifier.padding(horizontal = 24.dp), gap = 20.dp) {
            CircularProgressIndicator({ progress.value }, Modifier.size(56.dp), strokeWidth = 6.dp)
            LinearProgressIndicator({ progress.value }, Modifier.fillMaxWidth())
        }
    },
) {
    specimen("LinearProgressIndicator", "determinate") {
        var value by remember { mutableFloatStateOf(0.4f) }
        Stack(gap = 24.dp) {
            LinearProgressIndicator({ value }, Bar)
            Dial(value) { value = it }
        }
    }
    specimen("ProgressIndicatorDefaults.linearColor", "linearTrackColor", "indeterminate") {
        Stack(gap = 24.dp) {
            LinearProgressIndicator(Bar)
            LinearProgressIndicator(Bar, MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.tertiaryContainer)
        }
    }
    specimen("CircularProgressIndicator", "determinate") {
        var target by remember { mutableFloatStateOf(0.5f) }
        val value = animateFloatAsState(target, ProgressIndicatorDefaults.ProgressAnimationSpec, label = "value")
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton({ target = (target - 0.25f).coerceAtLeast(0f) }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_remove, description = "Remove") }
            CircularProgressIndicator({ value.value }, Modifier.size(72.dp))
            FilledTonalIconButton({ target = (target + 0.25f).coerceAtMost(1f) }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_add, description = "Add") }
        }
    }
    specimen("circularIndeterminateTrackColor", "CircularProgressIndicator", "indeterminate") {
        Flow(gap = 32.dp) {
            CircularProgressIndicator()
            CircularProgressIndicator(
                Modifier.size(56.dp), color = MaterialTheme.colorScheme.tertiary, trackColor = MaterialTheme.colorScheme.tertiaryContainer,
            )
        }
    }
    specimen("strokeWidth", "CircularStrokeWidth", "thickness") {
        var value by remember { mutableFloatStateOf(0.65f) }
        Stack(gap = 24.dp) {
            Flow(gap = 24.dp) {
                listOf(2.dp, 4.dp, 8.dp, 14.dp).forEach { width ->
                    Stack(gap = 8.dp) {
                        CircularProgressIndicator({ value }, Modifier.size(72.dp), strokeWidth = width)
                        Tag("${width.value.toInt()} dp")
                    }
                }
            }
            listOf(4.dp, 8.dp, 16.dp).forEach { LinearProgressIndicator({ value }, Bar.height(it)) }
            Dial(value) { value = it }
        }
    }
    specimen("strokeCap", "gapSize", "drawStopIndicator") {
        var value by remember { mutableFloatStateOf(0.65f) }
        Stack(gap = 24.dp) {
            LinearProgressIndicator({ value }, Bar.height(8.dp), strokeCap = StrokeCap.Butt, gapSize = 0.dp, drawStopIndicator = {})
            LinearProgressIndicator({ value }, Bar.height(8.dp), strokeCap = StrokeCap.Round, gapSize = 12.dp)
            CircularProgressIndicator({ value }, Modifier.size(72.dp), strokeWidth = 8.dp, strokeCap = StrokeCap.Butt, gapSize = 0.dp)
            Dial(value) { value = it }
        }
    }
}

@Composable
private fun thick(width: Dp): Stroke {
    val density = LocalDensity.current
    return remember(width, density) { Stroke(with(density) { width.toPx() }, cap = StrokeCap.Round) }
}

private val Wavy = element(
    name = "Wavy progress",
    icon = R.drawable.sym_airwave,
    wide = true,
    keywords = "loading linear circular wave expressive",
    tile = {
        val progress = steppedProgress(beat)
        val stroke = thick(8.dp)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircularWavyProgressIndicator({ progress.value }, Modifier.size(84.dp), stroke = stroke, trackStroke = stroke, wavelength = 26.dp)
            LinearWavyProgressIndicator(
                { progress.value }, Modifier.weight(1f).height(24.dp), stroke = stroke, trackStroke = stroke, wavelength = 48.dp,
            )
        }
    },
) {
    specimen("LinearWavyProgressIndicator") {
        var value by remember { mutableFloatStateOf(0.5f) }
        Stack(gap = 24.dp) {
            LinearWavyProgressIndicator({ value }, Bar)
            Dial(value) { value = it }
        }
    }
    specimen("CircularWavyProgressIndicator") {
        var value by remember { mutableFloatStateOf(0.6f) }
        val stroke = thick(12.dp)
        Stack(gap = 24.dp) {
            Box(contentAlignment = Alignment.Center) {
                CircularWavyProgressIndicator({ value }, Modifier.size(192.dp), stroke = stroke, trackStroke = stroke, wavelength = 40.dp, gapSize = 8.dp)
                Text("${(value * 100).roundToInt()}%", style = MaterialTheme.typography.displaySmallEmphasized)
            }
            Dial(value) { value = it }
        }
    }
    specimen("LinearIndeterminateWavelength", "indeterminate") {
        val stroke = thick(10.dp)
        Stack(gap = 28.dp) {
            LinearWavyProgressIndicator(Bar)
            LinearWavyProgressIndicator(
                Bar.height(28.dp), color = MaterialTheme.colorScheme.tertiary, trackColor = MaterialTheme.colorScheme.tertiaryContainer,
                stroke = stroke, trackStroke = stroke, wavelength = 56.dp,
            )
        }
    }
    specimen("CircularWavelength", "indeterminate") {
        val stroke = thick(8.dp)
        Flow(gap = 32.dp) {
            CircularWavyProgressIndicator()
            CircularWavyProgressIndicator(
                Modifier.size(112.dp), color = MaterialTheme.colorScheme.tertiary, trackColor = MaterialTheme.colorScheme.tertiaryContainer,
                stroke = stroke, trackStroke = stroke, wavelength = 32.dp,
            )
        }
    }
    specimen("amplitude") {
        var value by remember { mutableFloatStateOf(1f) }
        WaveStage("%.1f".format(value), amplitude = value) { Dial(value) { value = it } }
    }
    specimen("wavelength") {
        var value by remember { mutableFloatStateOf(40f) }
        WaveStage("${value.roundToInt()} dp", wavelength = value.roundToInt().dp) { Dial(value, 24f..96f) { value = it } }
    }
    specimen("waveSpeed") {
        var value by remember { mutableFloatStateOf(80f) }
        WaveStage("${value.roundToInt()} dp/s", speed = value.roundToInt().dp) { Dial(value, 0f..200f) { value = it } }
    }
    specimen("stroke", "trackStroke", "thickness") {
        var value by remember { mutableFloatStateOf(8f) }
        WaveStage("${value.roundToInt()} dp", width = value.roundToInt().dp) { Dial(value, 2f..20f) { value = it } }
    }
}

/** Both wavy indicators with one thing about them left to a slider. */
@Composable
private fun WaveStage(
    tag: String,
    amplitude: Float = 1f,
    wavelength: Dp = 40.dp,
    speed: Dp = 40.dp,
    width: Dp = 8.dp,
    slider: @Composable () -> Unit,
) {
    val stroke = thick(width)
    Stack(gap = 24.dp) {
        CircularWavyProgressIndicator(
            { 0.7f }, Modifier.size(120.dp), stroke = stroke, trackStroke = stroke,
            amplitude = { amplitude }, wavelength = wavelength, waveSpeed = speed, gapSize = 8.dp,
        )
        LinearWavyProgressIndicator(
            { 0.7f }, Bar.height(36.dp), stroke = stroke, trackStroke = stroke,
            amplitude = { amplitude }, wavelength = wavelength, waveSpeed = speed, gapSize = 8.dp,
        )
        Tag(tag)
        slider()
    }
}

private val Garden by lazy {
    listOf(MaterialShapes.Flower, MaterialShapes.Clover4Leaf, MaterialShapes.Sunny, MaterialShapes.Clover8Leaf, MaterialShapes.Puffy)
}
private val Sweets by lazy {
    listOf(MaterialShapes.Heart, MaterialShapes.Cookie7Sided, MaterialShapes.Bun, MaterialShapes.Cookie12Sided, MaterialShapes.Gem)
}
private val Pixels by lazy {
    listOf(MaterialShapes.PixelCircle, MaterialShapes.PixelTriangle, MaterialShapes.Diamond, MaterialShapes.Square)
}

private val Loading = element(
    name = "Loading indicator",
    icon = R.drawable.sym_hourglass_top,
    keywords = "morph shapes spinner contained",
    tile = { ContainedLoadingIndicator(Modifier.size(104.dp)) },
) {
    specimen("LoadingIndicator") {
        Flow(gap = 24.dp) {
            listOf(48.dp, 72.dp, 96.dp).forEach { LoadingIndicator(Modifier.size(it)) }
        }
    }
    specimen("ContainedLoadingIndicator") {
        val c = MaterialTheme.colorScheme
        Flow(gap = 24.dp) {
            ContainedLoadingIndicator()
            ContainedLoadingIndicator(Modifier.size(72.dp), c.tertiaryContainer, c.onTertiaryContainer)
            ContainedLoadingIndicator(Modifier.size(96.dp), c.primary, c.onPrimary, RoundedCornerShape(28.dp))
        }
    }
    specimen("progress", "DeterminateIndicatorPolygons") {
        var value by remember { mutableFloatStateOf(0.3f) }
        Stack(gap = 24.dp) {
            Flow(gap = 24.dp) {
                LoadingIndicator({ value }, Modifier.size(96.dp))
                ContainedLoadingIndicator({ value }, Modifier.size(96.dp))
            }
            Dial(value) { value = it }
        }
    }
    specimen("polygons", "IndeterminateIndicatorPolygons") {
        val c = MaterialTheme.colorScheme
        Flow(gap = 24.dp) {
            LoadingIndicator(Modifier.size(96.dp), c.tertiary, Garden)
            LoadingIndicator(Modifier.size(96.dp), c.error, Sweets)
            ContainedLoadingIndicator(Modifier.size(96.dp), c.secondaryContainer, c.onSecondaryContainer, polygons = Pixels)
        }
    }
    specimen("DeterminateIndicatorPolygons", "polygons", "progress") {
        var value by remember { mutableFloatStateOf(0f) }
        Stack(gap = 24.dp) {
            LoadingIndicator({ value }, Modifier.size(144.dp), MaterialTheme.colorScheme.tertiary, Sweets)
            Dial(value) { value = it }
        }
    }
    specimen("IndicatorSize", "large") { LoadingIndicator(Modifier.size(224.dp)) }
}

// Pull to refresh

/** A list that brings its last mail to the top each time it is pulled. */
@Composable
private fun Mailbox(
    push: Dp = 0.dp,
    indicator: @Composable BoxScope.(state: PullToRefreshState, busy: Boolean) -> Unit,
) {
    val mails = remember { Sample.mails.toMutableStateList() }
    val list = rememberLazyListState()
    val pull = rememberPullToRefreshState()
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    val refresh: () -> Unit = {
        busy = true
        scope.launch {
            delay(2200)
            list.requestScrollToItem(0)
            mails.add(0, mails.removeAt(mails.lastIndex))
            busy = false
        }
    }
    // Once by itself, so the indicator is seen before anyone pulls.
    LaunchedEffect(Unit) { delay(400); refresh() }
    PullToRefreshBox(
        isRefreshing = busy,
        onRefresh = refresh,
        modifier = Modifier.fillMaxSize(),
        state = pull,
        indicator = { if (push == 0.dp) indicator(pull, busy) },
    ) {
        // An indicator that pushes the list down is uncovered by it, so it sits underneath.
        if (push > 0.dp) indicator(pull, busy)
        LazyColumn(
            Modifier.fillMaxSize()
                .graphicsLayer { translationY = pull.distanceFraction * push.toPx() }
                .background(MaterialTheme.colorScheme.surface),
            list,
        ) {
            items(mails, key = { it.subject }) { MailRow(it, Modifier.animateItem()) }
            item { Spacer(Modifier.navigationBarsPadding()) }
        }
    }
}

private val PullToRefresh = element(
    name = "Pull to refresh",
    icon = R.drawable.sym_refresh,
    keywords = "swipe reload list",
    tile = {
        val pull = rememberPullToRefreshState()
        PullToRefreshBox(
            isRefreshing = on,
            onRefresh = {},
            modifier = Modifier.fillMaxSize(),
            state = pull,
            indicator = { PullToRefreshDefaults.LoadingIndicator(pull, on, Modifier.align(Alignment.TopCenter)) },
        ) {
            Column(
                Modifier.fillMaxWidth().padding(16.dp).graphicsLayer { translationY = pull.distanceFraction * 72.dp.toPx() },
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                repeat(3) { i ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PersonPhoto(i, Modifier.size(28.dp).clip(CircleShape), zoom = 0.8f)
                        Text(Sample.people[i].name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    },
) {
    screen("PullToRefreshDefaults.LoadingIndicator", "PullToRefreshBox") {
        Mailbox { pull, busy -> PullToRefreshDefaults.LoadingIndicator(pull, busy, Modifier.align(Alignment.TopCenter)) }
    }
    screen("PullToRefreshBox", "PullToRefreshDefaults.Indicator") {
        Mailbox { pull, busy -> PullToRefreshDefaults.Indicator(pull, busy, Modifier.align(Alignment.TopCenter)) }
    }
    screen("distanceFraction", "PullToRefreshState", "LoadingIndicator") {
        Mailbox(push = 120.dp) { pull, busy ->
            Box(
                Modifier.align(Alignment.TopCenter).padding(top = 12.dp).size(96.dp).graphicsLayer {
                    val scale = pull.distanceFraction.coerceIn(0f, 1.25f)
                    scaleX = scale
                    scaleY = scale
                    alpha = scale.coerceAtMost(1f)
                },
            ) {
                Crossfade(busy, animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(), label = "busy") {
                    if (it) LoadingIndicator(Modifier.size(96.dp), MaterialTheme.colorScheme.tertiary)
                    else LoadingIndicator({ pull.distanceFraction }, Modifier.size(96.dp), MaterialTheme.colorScheme.tertiary)
                }
            }
        }
    }
    screen("PullToRefreshDefaults.IndicatorBox", "CircularWavyProgressIndicator") {
        Mailbox { pull, busy ->
            PullToRefreshDefaults.IndicatorBox(
                state = pull,
                isRefreshing = busy,
                modifier = Modifier.align(Alignment.TopCenter).size(64.dp),
                maxDistance = 96.dp,
                shape = RoundedCornerShape(24.dp),
                containerColor = MaterialTheme.colorScheme.primary,
            ) {
                val color = MaterialTheme.colorScheme.onPrimary
                val track = color.copy(alpha = 0.3f)
                if (busy) CircularWavyProgressIndicator(Modifier.size(40.dp), color, track)
                else CircularWavyProgressIndicator({ pull.distanceFraction.coerceIn(0f, 1f) }, Modifier.size(40.dp), color, track)
            }
        }
    }
}

// Snackbars

/** One snackbar after another: the next comes in when this one is answered, dismissed or timed out. */
@Composable
private fun SnackStage(
    height: Dp = 104.dp,
    snackbar: @Composable (SnackbarData) -> Unit = { Snackbar(it) },
    show: suspend SnackbarHostState.(Int) -> Unit,
) = MiniScreen(height) {
    val host = remember { SnackbarHostState() }
    LaunchedEffect(host) {
        var turn = 0
        while (true) {
            host.show(turn++)
            delay(500)
        }
    }
    SnackbarHost(host, Modifier.align(Alignment.Center).widthIn(max = 600.dp), snackbar)
}

private fun notice(i: Int) = Sample.notices[i % Sample.notices.size]

private val Snackbars = element(
    name = "Snackbar",
    icon = R.drawable.sym_toast,
    wide = true,
    keywords = "toast message undo notice",
    tile = {
        val host = remember { SnackbarHostState() }
        val i = beat / 2
        LaunchedEffect(i) { notice(i).let { host.showSnackbar(it.text, it.action) } }
        SnackbarHost(host)
    },
) {
    screen("SnackbarHost", "SnackbarHostState", "showSnackbar", "SnackbarResult") {
        val host = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        val mails = remember { Sample.mails.toMutableStateList() }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 72.dp)) {
            items(mails, key = { it.subject }) { mail ->
                MailRow(mail, Modifier.animateItem()) {
                    IconButton(
                        onClick = {
                            val at = mails.indexOf(mail)
                            if (at >= 0) {
                                mails.removeAt(at)
                                host.currentSnackbarData?.dismiss()
                                scope.launch {
                                    val result = host.showSnackbar(notice(0).text, notice(0).action, duration = SnackbarDuration.Short)
                                    if (result == SnackbarResult.ActionPerformed) mails.add(at.coerceAtMost(mails.size), mail)
                                }
                            }
                        },
                        shapes = IconButtonDefaults.shapes(),
                    ) { Sym(R.drawable.sym_archive, description = "Archive") }
                }
            }
            item { Spacer(Modifier.navigationBarsPadding()) }
        }
        SnackbarHost(host, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().widthIn(max = 600.dp))
    }
    specimen("Snackbar", bleed = true) {
        SnackStage { showSnackbar(notice(it).text) }
    }
    specimen("actionLabel", "performAction", bleed = true) {
        SnackStage { showSnackbar(notice(it).text, notice(it).action) }
    }
    specimen("withDismissAction", bleed = true) {
        SnackStage {
            showSnackbar(notice(it).text, notice(it).action, withDismissAction = true)
        }
    }
    specimen("message", "showSnackbar", bleed = true) {
        SnackStage(128.dp) { showSnackbar(Sample.asks[it % Sample.asks.size].text, duration = SnackbarDuration.Short) }
    }
    specimen("actionOnNewLine", bleed = true) {
        SnackStage(168.dp, { Snackbar(it, actionOnNewLine = true) }) {
            val ask = Sample.asks[it % Sample.asks.size]
            showSnackbar(ask.text, ask.confirm, withDismissAction = true)
        }
    }
    specimen("SnackbarDefaults.color", "SnackbarDefaults.shape", "contentColor", bleed = true) {
        val c = MaterialTheme.colorScheme
        SnackStage(
            snackbar = {
                Snackbar(
                    it, shape = RoundedCornerShape(24.dp), containerColor = c.tertiaryContainer, contentColor = c.onTertiaryContainer,
                    actionColor = c.tertiary, dismissActionContentColor = c.onTertiaryContainer,
                )
            },
        ) { showSnackbar(notice(it).text, notice(it).action, withDismissAction = true) }
    }
    specimen("SnackbarData", "SnackbarVisuals", bleed = true) {
        SnackStage(
            snackbar = { data ->
                Snackbar(
                    modifier = Modifier.padding(12.dp),
                    action = {
                        TextButton(
                            data::performAction, ButtonDefaults.shapes(),
                            colors = ButtonDefaults.textButtonColors(contentColor = SnackbarDefaults.actionContentColor),
                        ) { Text(data.visuals.actionLabel.orEmpty()) }
                    },
                    shape = CircleShape,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val i = Sample.people.indexOfFirst { it.name == data.visuals.message }
                        PersonPhoto(i, Modifier.size(36.dp).clip(CircleShape), zoom = 0.8f)
                        Spacer(Modifier.width(12.dp))
                        Text(data.visuals.message, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            },
        ) { showSnackbar(Sample.people[it % Sample.people.size].name, Sample.actions[3]) }
    }
    specimen("SnackbarDuration", "Short", "Long", "Indefinite", bleed = true) {
        MiniScreen(232.dp) {
            val host = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
            Flow(Modifier.align(Alignment.TopCenter).padding(top = 32.dp, start = 16.dp, end = 16.dp), gap = 8.dp) {
                SnackbarDuration.entries.forEachIndexed { i, duration ->
                    FilledTonalButton(
                        onClick = {
                            host.currentSnackbarData?.dismiss()
                            scope.launch { host.showSnackbar(notice(i).text, withDismissAction = true, duration = duration) }
                        },
                        shapes = ButtonDefaults.shapes(),
                    ) { Text(duration.name) }
                }
            }
            SnackbarHost(host, Modifier.align(Alignment.BottomCenter).widthIn(max = 600.dp))
        }
    }
}

// Tooltips

/** A button that shows a plain tooltip on a tap as well as on the usual long press. */
@Composable
private fun Hinted(icon: Int, text: String, position: TooltipAnchorPosition, caret: Boolean) {
    val state = rememberTooltipState()
    val scope = rememberCoroutineScope()
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(position),
        tooltip = {
            if (caret) PlainTooltip(caretShape = TooltipDefaults.caretShape()) { Text(text) } else PlainTooltip { Text(text) }
        },
        state = state,
    ) {
        FilledTonalIconButton({ scope.launch { state.show() } }, IconButtonDefaults.shapes()) { Sym(icon, description = text) }
    }
}

@Composable
private fun RichHint(ask: Int, icon: Int, action: Boolean, caret: Boolean, colors: RichTooltipColors = TooltipDefaults.richTooltipColors()) {
    val state = rememberTooltipState(isPersistent = true)
    val scope = rememberCoroutineScope()
    val words = Sample.asks[ask]
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = {
            RichTooltip(
                title = { Text(words.title) },
                action = if (action) {
                    { TextButton({ state.dismiss() }, ButtonDefaults.shapes()) { Text(words.confirm) } }
                } else null,
                caretShape = if (caret) TooltipDefaults.caretShape() else null,
                colors = colors,
            ) { Text(words.text) }
        },
        state = state,
        // It stays until it is answered, so the back gesture has to close it and not the page.
        focusable = true,
        hasAction = action,
    ) {
        FilledTonalIconButton({ scope.launch { state.show() } }, IconButtonDefaults.shapes()) { Sym(icon, description = words.title) }
    }
}

private val Tooltips = element(
    name = "Tooltip",
    icon = R.drawable.sym_tooltip,
    keywords = "hint plain rich caret label",
    tile = {
        // A real tooltip is a window of its own and would float over the gallery.
        val motion = MaterialTheme.motionScheme
        val scale = animateFloatAsState(if (on) 1.3f else 1f, motion.fastSpatialSpec(), label = "scale")
        val alpha = animateFloatAsState(if (on) 1f else 0f, motion.fastEffectsSpec(), label = "alpha")
        Stack(gap = 0.dp) {
            Stack(
                Modifier.graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    this.alpha = alpha.value
                    transformOrigin = TransformOrigin(0.5f, 1f)
                },
                gap = 0.dp,
            ) {
                Surface(
                    shape = TooltipDefaults.plainTooltipContainerShape,
                    color = TooltipDefaults.plainTooltipContainerColor,
                    contentColor = TooltipDefaults.plainTooltipContentColor,
                ) { Text(Sample.actions[9], Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.bodySmall) }
                Box(Modifier.size(1.dp, 8.dp).background(TooltipDefaults.plainTooltipContainerColor, TooltipDefaults.caretShape()))
            }
            Spacer(Modifier.height(4.dp))
            FilledTonalIconButton({}, IconButtonDefaults.shapes(), Modifier.size(56.dp)) { Sym(R.drawable.sym_schedule_send) }
        }
    },
) {
    specimen("PlainTooltip", "TooltipBox", "rememberTooltipState") {
        Flow {
            Hinted(R.drawable.sym_share, Sample.actions[1], TooltipAnchorPosition.Above, caret = false)
            Hinted(R.drawable.sym_archive, Sample.actions[4], TooltipAnchorPosition.Above, caret = false)
            Hinted(R.drawable.sym_schedule_send, Sample.actions[9], TooltipAnchorPosition.Above, caret = false)
        }
    }
    specimen("TooltipDefaults.caretShape", "caretSize") {
        Flow {
            Hinted(R.drawable.sym_download, Sample.actions[5], TooltipAnchorPosition.Above, caret = true)
            Hinted(R.drawable.sym_edit, Sample.actions[6], TooltipAnchorPosition.Above, caret = true)
            Hinted(R.drawable.sym_print, Sample.actions[8], TooltipAnchorPosition.Above, caret = true)
        }
    }
    specimen("TooltipAnchorPosition", "Above", "Below", "Left", "Right", "Start", "End") {
        Flow(Modifier.widthIn(max = 220.dp), gap = 20.dp) {
            listOf(
                R.drawable.sym_arrow_upward to TooltipAnchorPosition.Above,
                R.drawable.sym_arrow_downward to TooltipAnchorPosition.Below,
                R.drawable.sym_arrow_back to TooltipAnchorPosition.Left,
                R.drawable.sym_arrow_forward to TooltipAnchorPosition.Right,
                R.drawable.sym_first_page to TooltipAnchorPosition.Start,
                R.drawable.sym_last_page to TooltipAnchorPosition.End,
            ).forEach { (icon, position) -> Hinted(icon, position.toString(), position, caret = true) }
        }
    }
    specimen("RichTooltip") {
        Flow {
            RichHint(3, R.drawable.sym_location_on, action = false, caret = false)
            RichHint(1, R.drawable.sym_logout, action = false, caret = true)
        }
    }
    specimen("action", "isPersistent", "hasAction", "richTooltipColors") {
        val c = MaterialTheme.colorScheme
        Flow {
            RichHint(3, R.drawable.sym_my_location, action = true, caret = true)
            RichHint(
                4, R.drawable.sym_restart_alt, action = true, caret = true,
                colors = TooltipDefaults.richTooltipColors(
                    containerColor = c.tertiaryContainer, contentColor = c.onTertiaryContainer,
                    titleContentColor = c.onTertiaryContainer, actionContentColor = c.tertiary,
                ),
            )
        }
    }
    specimen("Label") {
        val state = rememberSliderState(40f, trackRange = 0f..100f)
        val touch = remember { MutableInteractionSource() }
        Slider(
            state = state,
            onValueChange = { state.value = it },
            modifier = Modifier.widthIn(max = 420.dp),
            interactionSource = touch,
            thumb = {
                Label(
                    label = { PlainTooltip(caretShape = TooltipDefaults.caretShape()) { Text("${state.value.roundToInt()}") } },
                    interactionSource = touch,
                ) { SliderDefaults.Thumb(touch) }
            },
        )
    }
}

val CommunicationElements = listOf(Badges, Progress, Wavy, Loading, PullToRefresh, Snackbars, Tooltips)
