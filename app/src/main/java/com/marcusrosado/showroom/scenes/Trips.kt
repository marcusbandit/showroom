package com.marcusrosado.showroom.scenes

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.carousel.CarouselState
import androidx.compose.material3.carousel.HorizontalCenteredHeroCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.scene
import com.marcusrosado.showroom.ui.BackButton
import com.marcusrosado.showroom.ui.Flow
import com.marcusrosado.showroom.ui.PersonPhoto
import com.marcusrosado.showroom.ui.Sym
import com.marcusrosado.showroom.ui.quietClick
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.launch

/** The picture in the middle is the large one. Its name is on it, and leaves before the edge gets there. */
@Composable
private fun Places(state: CarouselState, modifier: Modifier, style: TextStyle, onPick: (Int) -> Unit) {
    HorizontalCenteredHeroCarousel(state, modifier, itemSpacing = 8.dp, contentPadding = PaddingValues(horizontal = 12.dp)) { i ->
        Box(Modifier.fillMaxSize().maskClip(RoundedCornerShape(36.dp)).quietClick { onPick(i) }) {
            PersonPhoto(i + 4, Modifier.fillMaxSize())
            Surface(
                Modifier.align(Alignment.BottomStart).padding(14.dp).graphicsLayer {
                    val info = carouselItemDrawInfo
                    val open = if (info.maxSize <= info.minSize) 1f else (info.size - info.minSize) / (info.maxSize - info.minSize)
                    alpha = ((open - 0.7f) / 0.3f).coerceIn(0f, 1f)
                    translationX = info.maskRect.left
                },
                CircleShape, MaterialTheme.colorScheme.surface,
            ) {
                Row(Modifier.padding(horizontal = 18.dp, vertical = 8.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                    Text(Sample.places[i].name, style = style, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

private class Sky(val icon: Int, val shape: RoundedPolygon)

private val Skies = listOf(
    Sky(R.drawable.sym_sunny_fill, MaterialShapes.Sunny), Sky(R.drawable.sym_partly_cloudy_day_fill, MaterialShapes.Cookie9Sided),
    Sky(R.drawable.sym_rainy_fill, MaterialShapes.Gem), Sky(R.drawable.sym_cloud_fill, MaterialShapes.Puffy),
    Sky(R.drawable.sym_air, MaterialShapes.Clover8Leaf),
)
private val SkyShapes = Skies.map { it.shape }

private fun sky(place: Int, day: Int) = (place * 3 + day * day + day) % Skies.size
private fun degrees(place: Int, day: Int) = listOf(9, 18, 14, 3, 24, 6, 22, 19, 26, 8)[place] + listOf(0, 2, -1, 1, 3)[day]

@Composable
private fun TripsApp() {
    val motion = MaterialTheme.motionScheme
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val carousel = rememberCarouselState { Sample.places.size }
    val place = carousel.currentItem.coerceIn(0, Sample.places.lastIndex)
    val loved = remember { mutableStateListOf(1) }
    val seats = remember { mutableStateListOf<Int>() }
    val packed = remember { mutableStateListOf(1) }
    var from by remember { mutableStateOf(LocalDate.now().plusDays(12)) }
    var to by remember { mutableStateOf(LocalDate.now().plusDays(19)) }
    var picking by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(true) }
    var booked by remember { mutableStateOf(0) }
    val host = remember { SnackbarHostState() }
    LaunchedEffect(place) { seats.clear() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Trips", style = MaterialTheme.typography.titleLargeEmphasized) }, navigationIcon = { BackButton() }) },
        snackbarHost = { SnackbarHost(host, Modifier.padding(bottom = 88.dp)) },
    ) { padding ->
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val hero = minOf(maxHeight * 0.46f, 380.dp).coerceAtLeast(180.dp)
            Column(
                Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())
                    .then(with(FloatingToolbarDefaults) { Modifier.floatingToolbarVerticalNestedScroll(expanded, { expanded = true }, { expanded = false }) })
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = padding.calculateBottomPadding() + 112.dp),
                Arrangement.spacedBy(16.dp), Alignment.CenterHorizontally,
            ) {
                Places(carousel, Modifier.fillMaxWidth().height(hero), MaterialTheme.typography.headlineMediumEmphasized) { scope.launch { carousel.animateScrollToItem(it) } }
                Column(Modifier.widthIn(max = 620.dp).fillMaxWidth().padding(horizontal = 16.dp), Arrangement.spacedBy(16.dp)) {
                    AnimatedContent(
                        place,
                        transitionSpec = { (slideInVertically(motion.defaultSpatialSpec()) { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut()) },
                        label = "area",
                    ) {
                        Text(
                            Sample.places[it].area, Modifier.fillMaxWidth().padding(start = 4.dp),
                            style = MaterialTheme.typography.displaySmallEmphasized, color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Dates(from, to) { picking = true }
                    Weather(place, from)
                    Cabin(place, seats)
                    Bags(packed)
                }
            }
            HorizontalFloatingToolbar(
                expanded = expanded,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = padding.calculateBottomPadding() + 16.dp),
                colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors(),
                floatingActionButton = {
                    FloatingToolbarDefaults.VibrantFloatingActionButton({
                        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                        booked++
                    }) {
                        val fly by animateFloatAsState(booked * 360f, motion.slowSpatialSpec(), label = "fly")
                        Sym(R.drawable.sym_travel, Modifier.graphicsLayer { rotationZ = fly }, "Book")
                    }
                },
            ) {
                val on = place in loved
                IconToggleButton(on, {
                    haptics.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                    if (it) loved += place else loved -= place
                }) { Sym(if (on) R.drawable.sym_favorite_fill else R.drawable.sym_favorite, description = "Favorite") }
                IconButton({ picking = true }) { Sym(R.drawable.sym_calendar_month, description = "Dates") }
                IconButton({ scope.launch { host.tell(Sample.notices[2], action = false) } }) { Sym(R.drawable.sym_link, description = "Copy link") }
            }
            Celebration(booked, Modifier.fillMaxSize(), androidx.compose.ui.geometry.Offset(0.5f, 0.8f))
        }
    }

    if (picking) {
        val state = rememberDateRangePickerState(from, to)
        DatePickerDialog(
            onDismissRequest = { picking = false },
            confirmButton = {
                TextButton(
                    {
                        from = state.getSelectedStartDate() ?: from
                        to = state.getSelectedEndDate() ?: from
                        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                        picking = false
                    },
                    enabled = state.selectedStartDateMillis != null && state.selectedEndDateMillis != null,
                ) { Text("Save") }
            },
            dismissButton = { TextButton({ picking = false }) { Text("Cancel") } },
        ) { DateRangePicker(state, Modifier.weight(1f), title = null, showModeToggle = false) }
    }
}

@Composable
private fun Dates(from: LocalDate, to: LocalDate, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val month = remember { DateTimeFormatter.ofPattern("MMM") }
    @Composable
    fun RowScope.Day(day: LocalDate, start: Boolean) = Surface(
        onClick, Modifier.weight(1f),
        shape = if (start) RoundedCornerShape(36.dp, 10.dp, 10.dp, 36.dp) else RoundedCornerShape(10.dp, 36.dp, 36.dp, 10.dp),
        color = if (start) c.primaryContainer else c.secondaryContainer,
    ) {
        Column(Modifier.padding(horizontal = 24.dp, vertical = 14.dp), horizontalAlignment = if (start) Alignment.Start else Alignment.End) {
            Text(day.format(month), style = MaterialTheme.typography.titleMediumEmphasized)
            Text("${day.dayOfMonth}", style = MaterialTheme.typography.displayMediumEmphasized)
        }
    }
    Box(Modifier.fillMaxWidth(), Alignment.Center) {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(4.dp)) {
            Day(from, true)
            Day(to, false)
        }
        val nights = ChronoUnit.DAYS.between(from, to).toInt()
        Box(Modifier.size(76.dp).shifting(nights, NightShapes).background(c.tertiary), Alignment.Center) {
            Row(Modifier.quietClick(onClick), verticalAlignment = Alignment.CenterVertically) {
                Text("$nights", color = c.onTertiary, style = MaterialTheme.typography.titleLargeEmphasized)
                Sym(R.drawable.sym_bedtime_fill, Modifier.padding(start = 2.dp).size(18.dp), "Nights", c.onTertiary)
            }
        }
    }
}

private val NightShapes = listOf(MaterialShapes.Cookie9Sided, MaterialShapes.Clover8Leaf, MaterialShapes.SoftBurst, MaterialShapes.Cookie12Sided)

@Composable
private fun Weather(place: Int, from: LocalDate) {
    val c = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    var day by remember { mutableStateOf(0) }
    val names = remember { DateTimeFormatter.ofPattern("EEE") }
    val turn = rememberInfiniteTransition(label = "sky").animateFloat(0f, 360f, infiniteRepeatable(tween(30_000, easing = LinearEasing)), label = "sky")
    Surface(Modifier.fillMaxWidth(), RoundedCornerShape(36.dp), c.surfaceContainerHigh) {
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth().padding(start = 8.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                AnimatedContent(
                    degrees(place, day),
                    transitionSpec = {
                        val up = if (targetState > initialState) 1 else -1
                        (slideInVertically(motion.defaultSpatialSpec()) { it * up } + fadeIn()) togetherWith (slideOutVertically(motion.defaultSpatialSpec()) { -it * up } + fadeOut())
                    },
                    label = "degrees",
                ) { Text("$it°", style = MaterialTheme.typography.displayLargeEmphasized) }
                Box(Modifier.size(116.dp).shifting(sky(place, day), SkyShapes, { turn.value }).background(c.tertiaryContainer), Alignment.Center) {
                    AnimatedContent(sky(place, day), label = "icon") { Sym(Skies[it].icon, Modifier.size(52.dp), tint = c.onTertiaryContainer) }
                }
            }
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
                val haptics = LocalHapticFeedback.current
                repeat(5) { d ->
                    ToggleButton(
                        d == day, { day = d; haptics.performHapticFeedback(HapticFeedbackType.SegmentTick) }, Modifier.weight(1f).heightIn(min = 84.dp),
                        shapes = ToggleButtonDefaults.shapesFor(56.dp), contentPadding = PaddingValues(vertical = 10.dp, horizontal = 2.dp),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(from.plusDays(d.toLong()).format(names), style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            Sym(Skies[sky(place, d)].icon, Modifier.size(24.dp))
                            Text("${degrees(place, d)}°", style = MaterialTheme.typography.labelLargeEmphasized, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

/** Free seats are buttons, taken ones have somebody in them. */
@Composable
private fun Cabin(place: Int, seats: MutableList<Int>) {
    val haptics = LocalHapticFeedback.current
    val c = MaterialTheme.colorScheme
    Surface(Modifier.fillMaxWidth(), RoundedCornerShape(topStart = 120.dp, topEnd = 120.dp, bottomStart = 36.dp, bottomEnd = 36.dp), c.surfaceContainerHigh) {
        BoxWithConstraints(Modifier.padding(start = 12.dp, end = 12.dp, top = 56.dp, bottom = 20.dp), Alignment.TopCenter) {
            val aisle = 24.dp
            val seat: Dp = ((maxWidth - aisle - 4.dp * 6) / 6).coerceAtMost(56.dp)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(5) { row ->
                    Row(Modifier, Arrangement.spacedBy(4.dp), Alignment.CenterVertically) {
                        repeat(6) { col ->
                            if (col == 3) {
                                Box(Modifier.width(aisle), Alignment.Center) {
                                    Text("${row + 11}", style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant, maxLines = 1, softWrap = false)
                                }
                            }
                            val n = row * 6 + col
                            val taken = (n * 7 + place * 5) % 11 < 4
                            if (taken) {
                                PersonPhoto(n + place, Modifier.size(seat).clip(CircleShape), zoom = 0.7f)
                            } else {
                                val on = n in seats
                                FilledTonalIconToggleButton(
                                    on,
                                    {
                                        haptics.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                                        if (it) seats += n else seats -= n
                                    },
                                    IconButtonDefaults.toggleableShapes(RoundedCornerShape(12.dp), RoundedCornerShape(6.dp), CircleShape),
                                    Modifier.size(seat),
                                    colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
                                        containerColor = c.secondaryContainer, contentColor = c.onSecondaryContainer,
                                        checkedContainerColor = c.primary, checkedContentColor = c.onPrimary,
                                    ),
                                ) {
                                    if (on) Sym(R.drawable.sym_check, description = "${row + 11}${'A' + col}")
                                    else Text("${'A' + col}", style = MaterialTheme.typography.titleMediumEmphasized)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private val Bag = listOf(
    "Jacket" to R.drawable.sym_apparel, "Passport" to R.drawable.sym_id_card, "Camera" to R.drawable.sym_photo_camera,
    "Boots" to R.drawable.sym_hiking, "Umbrella" to R.drawable.sym_umbrella, "Headphones" to R.drawable.sym_headphones, "Books" to R.drawable.sym_menu_book,
)

@Composable
private fun Bags(packed: MutableList<Int>) {
    val haptics = LocalHapticFeedback.current
    Flow(Modifier.fillMaxWidth(), gap = 8.dp, align = Alignment.Start) {
        Bag.forEachIndexed { i, (name, icon) ->
            val on = i in packed
            ToggleButton(
                on,
                {
                    haptics.performHapticFeedback(if (it) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                    if (it) packed += i else packed -= i
                },
                buttonSize = ToggleButtonSize.Medium,
                icon = { Sym(if (on) R.drawable.sym_check else icon, Modifier.size(24.dp)) },
            ) { Text(name) }
        }
    }
}

internal val TripsScene = scene(
    name = "Trips",
    icon = R.drawable.sym_travel_explore,
    keywords = "travel carousel dates weather seats packing flight",
    tile = {
        val carousel = rememberCarouselState { Sample.places.size }
        LaunchedEffect(beat) { carousel.animateScrollToItem(beat % Sample.places.size) }
        Places(carousel, Modifier.fillMaxSize().padding(vertical = 12.dp), MaterialTheme.typography.titleMediumEmphasized) {}
    },
) { TripsApp() }
