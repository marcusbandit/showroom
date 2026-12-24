package com.marcusrosado.showroom.elements

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.RoundedPolygon
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.element
import com.marcusrosado.showroom.ui.Flow
import com.marcusrosado.showroom.ui.PersonPhoto
import com.marcusrosado.showroom.ui.Stack
import com.marcusrosado.showroom.ui.Sym
import com.marcusrosado.showroom.ui.Tag
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Lays [content] out as if everything were [scale] times its size, so it stays sharp and touchable. */
@Composable
private fun Shrink(scale: Float, content: @Composable () -> Unit) {
    val d = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(d.density * scale, d.fontScale), content = content)
}

/** Room for something at least [width] wide. Only stages narrower than that make it smaller. */
@Composable
private fun Fit(width: Dp, content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Shrink((maxWidth / width).coerceAtMost(1f), content)
    }
}

// Checkbox, radio button and switch

/** A full width row that is one touch target with its control. */
@Composable
private fun Choice(text: String, modifier: Modifier, dim: Boolean = false, control: @Composable () -> Unit) {
    val color by animateColorAsState(
        if (dim) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface,
        MaterialTheme.motionScheme.defaultEffectsSpec(), label = "text",
    )
    Row(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large).then(modifier).heightIn(min = 52.dp).padding(horizontal = 12.dp),
        Arrangement.spacedBy(16.dp), Alignment.CenterVertically,
    ) {
        control()
        Text(text, Modifier.weight(1f), color = color, style = MaterialTheme.typography.bodyLarge)
    }
}

private val ColumnWidth = Modifier.widthIn(max = 420.dp).fillMaxWidth()

private val Checkboxes = element(
    name = "Checkbox",
    icon = R.drawable.sym_check_box,
    keywords = "tick tristate select multiple",
    tile = {
        // Gray code, so exactly one box changes on every beat.
        val bits = beat xor (beat shr 1)
        Stack(gap = 14.dp, align = Alignment.Start) {
            listOf(0, 1, 3).forEachIndexed { i, n ->
                Row(Modifier, Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    Checkbox(bits shr i and 1 == 1, null)
                    Text(Sample.interests[n], style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    },
) {
    specimen("Checkbox") {
        Stack(ColumnWidth, gap = 0.dp) {
            Sample.tasks.take(4).forEachIndexed { i, task ->
                var done by remember { mutableStateOf(i == 1) }
                Choice(task, Modifier.toggleable(done, role = Role.Checkbox) { done = it }, dim = done) { Checkbox(done, null) }
            }
        }
    }
    specimen("TriStateCheckbox", "ToggleableState") {
        val picked = remember { mutableStateListOf(true, false, true, false) }
        val all = when {
            picked.all { it } -> ToggleableState.On
            picked.none { it } -> ToggleableState.Off
            else -> ToggleableState.Indeterminate
        }
        val flip = { val to = all != ToggleableState.On; picked.indices.forEach { picked[it] = to } }
        Stack(ColumnWidth, gap = 0.dp) {
            Choice(Sample.menu[7], Modifier.triStateToggleable(all, role = Role.Checkbox) { flip() }) {
                TriStateCheckbox(all, null)
            }
            picked.forEachIndexed { i, on ->
                Box(Modifier.padding(start = 32.dp)) {
                    Choice(Sample.interests[i], Modifier.toggleable(on, role = Role.Checkbox) { picked[i] = it }) { Checkbox(on, null) }
                }
            }
        }
    }
    specimen("CheckboxDefaults.colors") {
        val c = MaterialTheme.colorScheme
        Flow(gap = 20.dp) {
            listOf(c.error to c.onError, c.tertiary to c.onTertiary, c.secondary to c.onSecondary).forEach { (box, mark) ->
                val colors = CheckboxDefaults.colors(checkedColor = box, uncheckedColor = box, checkmarkColor = mark)
                Row {
                    repeat(2) { i ->
                        var on by remember { mutableStateOf(i == 0) }
                        Checkbox(on, { on = it }, colors = colors)
                    }
                }
            }
        }
    }
    specimen("CheckboxDefaults.StrokeWidth", "checkmarkStroke", "outlineStroke") {
        Flow(gap = 20.dp) {
            listOf(1.dp, CheckboxDefaults.StrokeWidth, 3.dp, 4.dp).forEachIndexed { i, width ->
                val stroke = with(LocalDensity.current) { remember(this, width) { Stroke(width.toPx(), cap = StrokeCap.Round) } }
                var on by remember { mutableStateOf(i % 2 == 0) }
                Stack(gap = 0.dp) {
                    Checkbox(on, { on = it }, stroke, stroke)
                    Tag("${width.value.roundToInt()} dp")
                }
            }
        }
    }
    specimen("enabled", "disabled Checkbox") {
        Flow {
            Checkbox(true, {}, enabled = false)
            Checkbox(false, {}, enabled = false)
            TriStateCheckbox(ToggleableState.Indeterminate, {}, enabled = false)
        }
    }
}

private val RadioButtons = element(
    name = "Radio button",
    icon = R.drawable.sym_radio_button_checked,
    keywords = "option single choice",
    tile = {
        Stack(gap = 14.dp, align = Alignment.Start) {
            listOf(0, 1, 4).forEachIndexed { i, n ->
                Row(Modifier, Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    RadioButton(beat % 3 == i, null)
                    Text(Sample.places[n].name, style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    },
) {
    specimen("RadioButton") {
        var at by remember { mutableIntStateOf(0) }
        Stack(ColumnWidth.selectableGroup(), gap = 0.dp) {
            Sample.places.take(4).forEachIndexed { i, place ->
                Choice(place.name, Modifier.selectable(at == i, role = Role.RadioButton) { at = i }) { RadioButton(at == i, null) }
            }
        }
    }
    specimen("RadioButtonDefaults.colors") {
        val c = MaterialTheme.colorScheme
        Flow(gap = 20.dp) {
            listOf(c.error, c.tertiary, c.onSurface).forEach { color ->
                var at by remember { mutableIntStateOf(0) }
                Row(Modifier.selectableGroup()) {
                    repeat(2) { i ->
                        RadioButton(at == i, { at = i }, colors = RadioButtonDefaults.colors(selectedColor = color, unselectedColor = color))
                    }
                }
            }
        }
    }
    specimen("enabled", "disabled RadioButton") {
        Flow {
            RadioButton(true, {}, enabled = false)
            RadioButton(false, {}, enabled = false)
        }
    }
}

@Composable
private fun ThumbIcon(on: Boolean) =
    Sym(if (on) R.drawable.sym_check else R.drawable.sym_close, Modifier.size(SwitchDefaults.IconSize))

private val Switches = element(
    name = "Switch",
    icon = R.drawable.sym_toggle_on,
    keywords = "toggle on off",
    tile = {
        Stack(gap = 16.dp) {
            Switch(on, {}, thumbContent = { ThumbIcon(on) })
            Switch(!on, {})
        }
    },
) {
    specimen("Switch") {
        Flow(gap = 24.dp) {
            repeat(2) { i ->
                var on by remember { mutableStateOf(i == 0) }
                Switch(on, { on = it })
            }
        }
    }
    specimen("thumbContent", "SwitchDefaults.IconSize") {
        Flow(gap = 24.dp) {
            var both by remember { mutableStateOf(false) }
            var one by remember { mutableStateOf(true) }
            var night by remember { mutableStateOf(false) }
            Switch(both, { both = it }, thumbContent = { ThumbIcon(both) })
            Switch(one, { one = it }, thumbContent = if (one) { { ThumbIcon(true) } } else null)
            Switch(night, { night = it }, thumbContent = {
                Sym(if (night) R.drawable.sym_dark_mode_fill else R.drawable.sym_light_mode_fill, Modifier.size(SwitchDefaults.IconSize))
            })
        }
    }
    specimen("SegmentedListItem", "Switch") {
        val alarms = Sample.alarms
        Stack(ColumnWidth, gap = ListItemDefaults.SegmentedGap) {
            alarms.forEachIndexed { i, alarm ->
                var on by remember { mutableStateOf(i % 2 == 0) }
                SegmentedListItem(
                    checked = on,
                    onCheckedChange = { on = it },
                    shapes = ListItemDefaults.segmentedShapes(i, alarms.size),
                    supportingContent = { Text(alarm.label) },
                    trailingContent = { Switch(on, null, thumbContent = if (on) { { ThumbIcon(true) } } else null) },
                ) { Text(alarm.time, style = MaterialTheme.typography.headlineSmallEmphasized) }
            }
        }
    }
    specimen("SwitchDefaults.colors") {
        val c = MaterialTheme.colorScheme
        Flow(gap = 24.dp) {
            listOf(
                Triple(c.tertiary, c.onTertiary, c.tertiary),
                Triple(c.error, c.onError, c.error),
                Triple(c.primaryContainer, c.onPrimaryContainer, c.primaryContainer),
            ).forEach { (track, thumb, icon) ->
                var on by remember { mutableStateOf(true) }
                Switch(
                    on, { on = it },
                    thumbContent = { ThumbIcon(on) },
                    colors = SwitchDefaults.colors(checkedTrackColor = track, checkedThumbColor = thumb, checkedIconColor = icon),
                )
            }
        }
    }
    specimen("enabled", "disabled Switch") {
        Flow(gap = 24.dp) {
            Switch(true, {}, enabled = false)
            Switch(false, {}, enabled = false)
            Switch(true, {}, enabled = false, thumbContent = { ThumbIcon(true) })
            Switch(false, {}, enabled = false, thumbContent = { ThumbIcon(false) })
        }
    }
}

// Chips

private val ActionIcons = listOf(
    R.drawable.sym_save, R.drawable.sym_share, R.drawable.sym_send, R.drawable.sym_reply, R.drawable.sym_archive, R.drawable.sym_download,
)
private val FilterIcons = listOf(R.drawable.sym_mail, R.drawable.sym_star, R.drawable.sym_today, R.drawable.sym_date_range)

@Composable
private fun Face(index: Int, size: Dp, zoom: Float = 0.8f) = PersonPhoto(index, Modifier.size(size).clip(CircleShape), zoom = zoom)

private val Chips = element(
    name = "Chip",
    icon = R.drawable.sym_label,
    wide = true,
    keywords = "tag filter pill token",
    tile = {
        val colors = FilterChipDefaults.tonalFilterChipColors()
        Stack(gap = 0.dp) {
            Row(Modifier, Arrangement.spacedBy(8.dp)) {
                repeat(3) { i ->
                    val picked = beat % 3 == i
                    FilterChip(
                        picked, {}, { Text(Sample.filters[i], maxLines = 1) }, FilterChipDefaults.shapes(),
                        leadingIcon = { Sym(if (picked) R.drawable.sym_check else FilterIcons[i], Modifier.size(FilterChipDefaults.IconSize)) },
                        colors = colors,
                    )
                }
            }
            Row(Modifier, Arrangement.spacedBy(8.dp)) {
                InputChip(
                    on, {}, { Text(Sample.people[0].name, maxLines = 1) }, InputChipDefaults.shapes(),
                    avatar = { Face(0, InputChipDefaults.AvatarSize) },
                    trailingIcon = { Sym(R.drawable.sym_close, Modifier.size(InputChipDefaults.IconSize)) },
                )
                AssistChip({}, { Text(Sample.actions[1], maxLines = 1) }, leadingIcon = { Sym(ActionIcons[1], Modifier.size(AssistChipDefaults.IconSize)) })
            }
        }
    },
) {
    specimen("AssistChip") {
        Flow(gap = 8.dp) {
            repeat(3) { i ->
                var done by remember { mutableStateOf(false) }
                AssistChip({ done = !done }, { Text(Sample.actions[i]) }, leadingIcon = {
                    Sym(if (done) R.drawable.sym_check else ActionIcons[i], Modifier.size(AssistChipDefaults.IconSize))
                })
            }
            AssistChip({}, { Text(Sample.actions[3]) }, enabled = false)
        }
    }
    specimen("ElevatedAssistChip") {
        Flow(gap = 8.dp) {
            repeat(3) { i ->
                var done by remember { mutableStateOf(false) }
                ElevatedAssistChip({ done = !done }, { Text(Sample.actions[i + 3]) }, leadingIcon = {
                    Sym(if (done) R.drawable.sym_check else ActionIcons[i + 3], Modifier.size(AssistChipDefaults.IconSize))
                })
            }
            ElevatedAssistChip({}, { Text(Sample.actions[1]) }, enabled = false)
        }
    }
    specimen("FilterChip", "FilterChipDefaults.shapes", "tonalFilterChipColors") {
        Flow(gap = 8.dp) {
            FilterIcons.forEachIndexed { i, icon ->
                var on by remember { mutableStateOf(i == 1) }
                FilterChip(on, { on = !on }, { Text(Sample.filters[i]) }, FilterChipDefaults.shapes(), leadingIcon = {
                    Sym(if (on) R.drawable.sym_check else icon, Modifier.size(FilterChipDefaults.IconSize))
                })
            }
            FilterChip(true, {}, { Text(Sample.filters[7]) }, FilterChipDefaults.shapes(), enabled = false)
        }
    }
    specimen("FilterChipDefaults.filterChipColors", "FilterChip") {
        Flow(gap = 8.dp) {
            repeat(3) { i ->
                var on by remember { mutableStateOf(i == 0) }
                FilterChip(on, { on = !on }, { Text(Sample.filters[i + 5]) })
            }
            var at by remember { mutableIntStateOf(0) }
            var open by remember { mutableStateOf(false) }
            Box {
                FilterChip(true, { open = true }, { Text(Sample.interests[at]) }, trailingIcon = {
                    Sym(R.drawable.sym_arrow_drop_down, Modifier.size(FilterChipDefaults.IconSize))
                })
                PickMenu(open, { open = false }, Sample.interests.take(4), at) { at = it }
            }
        }
    }
    specimen("ElevatedFilterChip") {
        Flow(gap = 8.dp) {
            FilterIcons.take(3).forEachIndexed { i, icon ->
                var on by remember { mutableStateOf(i == 2) }
                ElevatedFilterChip(on, { on = !on }, { Text(Sample.filters[i]) }, FilterChipDefaults.shapes(), leadingIcon = {
                    Sym(if (on) R.drawable.sym_check else icon, Modifier.size(FilterChipDefaults.IconSize))
                })
            }
            ElevatedFilterChip(false, {}, { Text(Sample.filters[7]) }, FilterChipDefaults.shapes(), enabled = false)
        }
    }
    specimen("InputChip", "InputChipDefaults.shapes") { Guests() }
    specimen("SuggestionChip") {
        Flow(gap = 8.dp) {
            Sample.quickReplies.take(4).forEach { SentChip(it, elevated = false) }
            SuggestionChip({}, { Text(Sample.quickReplies[4]) }, enabled = false)
        }
    }
    specimen("ElevatedSuggestionChip") {
        Flow(gap = 8.dp) {
            Sample.interests.take(4).forEach { SentChip(it, elevated = true) }
            ElevatedSuggestionChip({}, { Text(Sample.interests[5]) }, enabled = false)
        }
    }
}

@Composable
private fun SentChip(text: String, elevated: Boolean) {
    var sent by remember { mutableStateOf(false) }
    val icon: (@Composable () -> Unit)? =
        if (sent) { { Sym(R.drawable.sym_check, Modifier.size(SuggestionChipDefaults.IconSize)) } } else null
    if (elevated) ElevatedSuggestionChip({ sent = !sent }, { Text(text) }, icon = icon)
    else SuggestionChip({ sent = !sent }, { Text(text) }, icon = icon)
}

/** People who can be taken off the list with their chip's own close button, and put back. */
@Composable
private fun Guests() {
    val here = remember { mutableStateListOf(true, true, true, true, true) }
    val motion = MaterialTheme.motionScheme
    Flow(gap = 0.dp) {
        here.forEachIndexed { i, shown ->
            AnimatedVisibility(
                shown,
                enter = expandHorizontally(motion.defaultSpatialSpec()) + scaleIn(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
                exit = shrinkHorizontally(motion.defaultSpatialSpec()) + scaleOut(motion.defaultSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
            ) {
                var picked by remember { mutableStateOf(i == 0) }
                InputChip(
                    picked, { picked = !picked }, { Text(Sample.people[i].name) }, InputChipDefaults.shapes(),
                    Modifier.padding(horizontal = 4.dp),
                    avatar = { Face(i, InputChipDefaults.AvatarSize) },
                    trailingIcon = {
                        // The target is larger than the icon without making the chip any wider.
                        Box(Modifier.size(InputChipDefaults.IconSize), contentAlignment = Alignment.Center) {
                            Box(
                                Modifier.requiredSize(48.dp)
                                    .clickable(null, null, onClickLabel = "Remove", role = Role.Button) { here[i] = false },
                                contentAlignment = Alignment.Center,
                            ) { Sym(R.drawable.sym_close, Modifier.size(InputChipDefaults.IconSize), description = "Remove") }
                        }
                    },
                )
            }
        }
        AssistChip(
            onClick = { here.indexOf(false).takeIf { it >= 0 }?.let { here[it] = true } },
            label = { Text("Add") },
            modifier = Modifier.padding(horizontal = 4.dp),
            enabled = false in here,
            leadingIcon = { Sym(R.drawable.sym_person_add, Modifier.size(AssistChipDefaults.IconSize)) },
        )
    }
}

// Sliders

private class TrackSize(val name: String, val track: Dp, val handle: Dp, val corner: Dp, val icon: Dp)

private val TrackSizes = listOf(
    TrackSize("XS", 16.dp, 44.dp, 8.dp, 0.dp),
    TrackSize("S", 24.dp, 44.dp, 8.dp, 0.dp),
    TrackSize("M", 40.dp, 52.dp, 12.dp, 24.dp),
    TrackSize("L", 56.dp, 68.dp, 16.dp, 24.dp),
    TrackSize("XL", 96.dp, 108.dp, 28.dp, 32.dp),
)

private fun volume(f: Float) = when {
    f <= 0.001f -> R.drawable.sym_volume_off_fill
    f < 0.5f -> R.drawable.sym_volume_down_fill
    else -> R.drawable.sym_volume_up_fill
}

private fun ContentDrawScope.icon(painter: Painter, x: Float, y: Float, side: Float, alpha: Float, color: Color) {
    if (alpha > 0.01f) translate(x, y) { with(painter) { draw(Size(side, side), alpha.coerceIn(0f, 1f), ColorFilter.tint(color)) } }
}

/**
 * A slider of a given size with an icon inside its track. The icon crosses to the other side of the
 * handle when there is no room left for it on this one.
 */
@Composable
private fun InsetSlider(
    state: SliderState,
    size: TrackSize,
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
    enabled: Boolean = true,
    icon: (Float) -> Int = ::volume,
) {
    val touch = remember { MutableInteractionSource() }
    val track: @Composable (SliderState) -> Unit = { s ->
        val c = MaterialTheme.colorScheme
        val near = if (enabled) c.onPrimary else c.surface
        val far = if (enabled) c.onSecondaryContainer else c.onSurface.copy(alpha = 0.38f)
        val id by remember(s) { derivedStateOf { icon(s.coercedValueAsFraction) } }
        val painter = painterResource(id)
        var length by remember { mutableIntStateOf(0) }
        val room = with(LocalDensity.current) { (size.icon + 28.dp).toPx() }
        val fits by remember(s, room) { derivedStateOf { length * s.coercedValueAsFraction > room } }
        val inside by animateFloatAsState(if (fits) 1f else 0f, MaterialTheme.motionScheme.fastEffectsSpec(), label = "inside")
        val inset = Modifier.onSizeChanged { length = if (vertical) it.height else it.width }.drawWithContent {
            drawContent()
            if (size.icon == 0.dp) return@drawWithContent
            val side = size.icon.toPx()
            val pad = 12.dp.toPx()
            val gap = 8.dp.toPx()
            if (vertical) {
                val x = (this.size.width - side) / 2
                val at = this.size.height * (1f - s.coercedValueAsFraction)
                icon(painter, x, this.size.height - pad - side, side, inside, near)
                icon(painter, x, at - gap - pad - side, side, 1f - inside, far)
            } else {
                val y = (this.size.height - side) / 2
                val at = this.size.width * s.coercedValueAsFraction
                icon(painter, pad, y, side, inside, near)
                icon(painter, at + gap + pad, y, side, 1f - inside, far)
            }
        }
        SliderDefaults.Track(
            s, size.corner,
            if (vertical) Modifier.width(size.track).fillMaxHeight().then(inset) else Modifier.height(size.track).then(inset),
            enabled = enabled,
        )
    }
    if (vertical) {
        VerticalSlider(
            state, { state.value = it }, modifier, enabled, topToBottom = false, interactionSource = touch,
            thumb = { SliderDefaults.Thumb(touch, isVertical = true, enabled = enabled, thumbSize = DpSize(size.handle, 4.dp)) },
            track = track,
        )
    } else {
        Slider(
            state, { state.value = it }, modifier, enabled, interactionSource = touch,
            thumb = { SliderDefaults.Thumb(touch, enabled = enabled, thumbSize = DpSize(4.dp, size.handle)) },
            track = track,
        )
    }
}

private fun clock(seconds: Float) = "%d:%02d".format(seconds.toInt() / 60, seconds.toInt() % 60)

private val Sliders = element(
    name = "Slider",
    icon = R.drawable.sym_tune,
    wide = true,
    keywords = "range volume brightness seek knob vertical equalizer",
    tile = {
        val state = rememberSliderState(0.3f)
        val to = listOf(0.3f, 0.75f, 0.12f, 0.9f, 0.55f)[beat % 5]
        val spec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
        LaunchedEffect(to) { animate(state.value, to, animationSpec = spec) { v, _ -> state.value = v } }
        InsetSlider(state, TrackSizes[4], Modifier.padding(horizontal = 24.dp))
    },
) {
    specimen("Slider", "SliderState", "steps") {
        Stack(ColumnWidth) {
            val plain = rememberSliderState(0.4f)
            Slider(plain, { plain.value = it })
            val size = rememberSliderState(26f, steps = 4, trackRange = 14f..44f)
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
                Slider(size, { size.value = it }, Modifier.weight(1f))
                Box(Modifier.size(72.dp, 56.dp), contentAlignment = Alignment.Center) {
                    val sp by animateFloatAsState(size.value, MaterialTheme.motionScheme.fastSpatialSpec(), label = "size")
                    Text("Aa", Modifier.wrapContentSize(unbounded = true), fontSize = sp.sp, softWrap = false)
                }
            }
            Slider(rememberSliderState(0.6f), {}, enabled = false)
        }
    }
    specimen("SliderDefaults.Track", "trackCornerSize", "XS", "XL") {
        Stack(ColumnWidth, gap = 12.dp) {
            TrackSizes.forEachIndexed { i, size ->
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    Tag(size.name, Modifier.width(20.dp))
                    InsetSlider(rememberSliderState(0.7f - i * 0.1f), size, Modifier.weight(1f))
                }
            }
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                Spacer(Modifier.width(20.dp))
                InsetSlider(rememberSliderState(0.5f), TrackSizes[2], Modifier.weight(1f), enabled = false)
            }
        }
    }
    specimen("SliderDefaults.CenteredTrack") {
        Stack(ColumnWidth) {
            val plain = rememberSliderState(-0.4f, trackRange = -1f..1f)
            Slider(plain, { plain.value = it }, track = { SliderDefaults.CenteredTrack(it) })
            val warm = rememberSliderState(2f, steps = 9, trackRange = -5f..5f)
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                Slider(
                    warm, { warm.value = it }, Modifier.weight(1f),
                    track = { SliderDefaults.CenteredTrack(it, Modifier.height(40.dp), trackCornerSize = 12.dp) },
                )
                val v = warm.value.roundToInt()
                Text(if (v > 0) "+$v" else "$v", Modifier.width(36.dp), style = MaterialTheme.typography.titleLargeEmphasized)
            }
        }
    }
    specimen("RangeSlider", "RangeSliderState") { Ranges() }
    specimen("VerticalSlider") {
        Stack(gap = 32.dp) {
            Row(Modifier, Arrangement.spacedBy(4.dp)) {
                listOf(6f, 3f, -2f, -5f, 4f).forEachIndexed { i, start ->
                    val state = rememberSliderState(start, trackRange = -12f..12f)
                    Stack(gap = 8.dp) {
                        VerticalSlider(
                            state, { state.value = it }, Modifier.height(200.dp), topToBottom = false,
                            track = { SliderDefaults.CenteredTrack(it) },
                        )
                        Tag(listOf("60", "230", "910", "4k", "14k")[i])
                    }
                }
            }
            Row(Modifier, Arrangement.spacedBy(16.dp)) {
                InsetSlider(rememberSliderState(0.6f), TrackSizes[4], Modifier.height(220.dp), vertical = true)
                InsetSlider(rememberSliderState(0.35f), TrackSizes[3], Modifier.height(220.dp), vertical = true) { R.drawable.sym_light_mode_fill }
            }
        }
    }
    specimen("SliderDefaults.Thumb", "thumbSize", "thumb") {
        Stack(ColumnWidth, gap = 24.dp) {
            val own = rememberSliderState(0.35f)
            val touch = remember { MutableInteractionSource() }
            val tint = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.tertiary, activeTrackColor = MaterialTheme.colorScheme.tertiary)
            Slider(
                own, { own.value = it }, colors = tint, interactionSource = touch,
                thumb = { SliderDefaults.Thumb(touch, colors = tint, thumbSize = DpSize(12.dp, 56.dp)) },
            )
            Roller()
            val who = rememberSliderState(2f, steps = 6, trackRange = 0f..7f)
            Slider(
                who, { who.value = it },
                thumb = { s ->
                    val grow by animateFloatAsState(if (s.isDragging) 1.2f else 1f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "grow")
                    Box(Modifier.graphicsLayer { scaleX = grow; scaleY = grow }) { Face(s.value.roundToInt(), 56.dp) }
                },
                track = { SliderDefaults.Track(it, 12.dp, Modifier.height(24.dp)) },
            )
        }
    }
    specimen("track", "LinearWavyProgressIndicator", "SliderState") {
        Stack(ColumnWidth, gap = 24.dp) {
            Scrubber()
            Waveform()
        }
    }
    specimen("Label", "PlainTooltip") {
        Stack(ColumnWidth.padding(top = 48.dp), gap = 40.dp) {
            Pin()
            val state = rememberSliderState(40f, trackRange = 0f..100f)
            val touch = remember { MutableInteractionSource() }
            Slider(
                state, { state.value = it }, interactionSource = touch,
                thumb = { s ->
                    Label(
                        label = {
                            PlainTooltip(Modifier.sizeIn(minWidth = 48.dp, minHeight = 32.dp).wrapContentWidth()) {
                                Text("${s.value.roundToInt()}", style = MaterialTheme.typography.labelLarge)
                            }
                        },
                        interactionSource = touch,
                    ) { SliderDefaults.Thumb(touch) }
                },
            )
        }
    }
}

@Composable
private fun Ranges() {
    val price = rememberRangeSliderState(24f, 68f, trackRange = 0f..100f)
    val counts = remember { List(28) { 0.18f + 0.8f * abs(sin(it * 0.21f) * sin(it * 0.9f + 1f)) } }
    val c = MaterialTheme.colorScheme
    Stack(ColumnWidth) {
        Stack(gap = 0.dp) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Text("$${price.startValue.roundToInt()}", style = MaterialTheme.typography.titleLargeEmphasized)
                Text("$${price.endValue.roundToInt()}", style = MaterialTheme.typography.titleLargeEmphasized)
            }
            Canvas(Modifier.fillMaxWidth().height(72.dp).padding(top = 8.dp)) {
                val step = size.width / counts.size
                counts.forEachIndexed { i, count ->
                    val at = (i + 0.5f) / counts.size * 100f
                    val h = size.height * count
                    drawRoundRect(
                        if (at in price.startValue..price.endValue) c.primary else c.secondaryContainer,
                        Offset(i * step + step * 0.15f, size.height - h), Size(step * 0.7f, h), CornerRadius(step * 0.35f),
                    )
                }
            }
            RangeSlider(price, { price.startValue = it.start; price.endValue = it.endInclusive })
        }
        val stepped = rememberRangeSliderState(2f, 6f, steps = 7, trackRange = 0f..8f)
        RangeSlider(
            stepped, { stepped.startValue = it.start; stepped.endValue = it.endInclusive },
            startThumb = { ShapeThumb(MaterialShapes.Clover4Leaf, c.tertiary) },
            endThumb = { ShapeThumb(MaterialShapes.Sunny, c.tertiary) },
            track = {
                SliderDefaults.Track(
                    it, 12.dp, Modifier.height(24.dp),
                    colors = SliderDefaults.colors(activeTrackColor = c.tertiary, activeTickColor = c.onTertiary, inactiveTrackColor = c.tertiaryContainer, inactiveTickColor = c.onTertiaryContainer),
                )
            },
        )
        RangeSlider(rememberRangeSliderState(0.3f, 0.7f), {}, enabled = false)
    }
}

@Composable
private fun ShapeThumb(shape: RoundedPolygon, color: Color) =
    Box(Modifier.size(44.dp).background(color, shape.toShape()))

/** The handle rolls along the track and carries the value. */
@Composable
private fun Roller() {
    val state = rememberSliderState(40f, trackRange = 0f..100f)
    Slider(
        state, { state.value = it },
        thumb = { s ->
            val grow by animateFloatAsState(if (s.isDragging) 1.25f else 1f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "grow")
            Box(Modifier.size(56.dp).graphicsLayer { scaleX = grow; scaleY = grow }, contentAlignment = Alignment.Center) {
                Box(
                    Modifier.fillMaxSize().graphicsLayer { rotationZ = s.coercedValueAsFraction * 540f }
                        .background(MaterialTheme.colorScheme.primary, MaterialShapes.Cookie9Sided.toShape()),
                )
                Text("${s.value.roundToInt()}", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.titleMediumEmphasized)
            }
        },
    )
}

/** A player's position: the track waves while it plays and lies flat while it is paused. */
@Composable
private fun Scrubber() {
    val track = Sample.tracks[0]
    val state = rememberSliderState(64f, trackRange = 0f..track.seconds.toFloat())
    var playing by remember { mutableStateOf(true) }
    LaunchedEffect(playing) {
        while (playing) {
            delay(250)
            if (!state.isDragging) state.value = if (state.value >= track.seconds) 0f else state.value + 0.25f
        }
    }
    val touch = remember { MutableInteractionSource() }
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
        FilledIconToggleButton(playing, { playing = it }, shapes = IconButtonDefaults.toggleableShapes(), modifier = Modifier.size(56.dp)) {
            Sym(if (playing) R.drawable.sym_pause_fill else R.drawable.sym_play_arrow_fill, description = if (playing) "Pause" else "Play")
        }
        Stack(Modifier.weight(1f), gap = 0.dp) {
            Slider(
                state, { state.value = it }, interactionSource = touch,
                thumb = { SliderDefaults.Thumb(touch, thumbSize = DpSize(4.dp, 32.dp)) },
                track = { s ->
                    LinearWavyProgressIndicator(
                        progress = { s.coercedValueAsFraction },
                        modifier = Modifier.fillMaxWidth(),
                        gapSize = 8.dp,
                        amplitude = { if (playing && !s.isDragging) 1f else 0f },
                    )
                },
            )
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                Tag(clock(state.value))
                Tag(clock(track.seconds.toFloat()))
            }
        }
    }
}

@Composable
private fun Waveform() {
    val state = rememberSliderState(0.35f)
    val touch = remember { MutableInteractionSource() }
    val bars = remember { List(44) { 0.2f + 0.8f * abs(sin(it * 0.55f) * sin(it * 0.17f + 0.6f)) } }
    val c = MaterialTheme.colorScheme
    Slider(
        state, { state.value = it }, interactionSource = touch,
        thumb = { SliderDefaults.Thumb(touch, thumbSize = DpSize(4.dp, 64.dp), colors = SliderDefaults.colors(thumbColor = c.tertiary)) },
        track = { s ->
            Canvas(Modifier.fillMaxWidth().height(56.dp)) {
                val step = size.width / bars.size
                val at = size.width * s.coercedValueAsFraction
                bars.forEachIndexed { i, bar ->
                    val x = (i + 0.5f) * step
                    if (abs(x - at) > 6.dp.toPx()) {
                        val h = size.height * bar
                        drawLine(
                            if (x < at) c.tertiary else c.tertiaryContainer,
                            Offset(x, (size.height - h) / 2), Offset(x, (size.height + h) / 2), step * 0.55f, StrokeCap.Round,
                        )
                    }
                }
            }
        },
    )
}

/** The value in a pin over the handle, which leans back as it is pulled along. */
@Composable
private fun Pin() {
    val state = rememberSliderState(62f, trackRange = 0f..100f)
    val touch = remember { MutableInteractionSource() }
    Slider(
        state, { state.value = it }, interactionSource = touch,
        thumb = { s ->
            val at = s.coercedValueAsFraction
            val behind by animateFloatAsState(at, spring(0.35f, Spring.StiffnessMediumLow), label = "lean")
            val grow by animateFloatAsState(if (s.isDragging) 1.2f else 1f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "grow")
            Box {
                SliderDefaults.Thumb(touch)
                Box(
                    Modifier.align(Alignment.TopCenter)
                        .layout { measurable, _ ->
                            val p = measurable.measure(Constraints())
                            layout(0, 0) { p.place(-p.width / 2, -p.height - 14.dp.roundToPx()) }
                        }
                        .size(44.dp)
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0.5f, 1.2f)
                            rotationZ = ((behind - at) * 160f).coerceIn(-40f, 40f)
                            scaleX = grow
                            scaleY = grow
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier.fillMaxSize().graphicsLayer { rotationZ = 45f }
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(50, 50, 8, 50)),
                    )
                    Text("${s.value.roundToInt()}", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelLargeEmphasized)
                }
            }
        },
    )
}

val SelectionElements = listOf(Checkboxes, RadioButtons, Switches, Chips, Sliders)

// Dates and times

private fun day(n: Int): LocalDate = LocalDate.now().withDayOfMonth(n)
private val MediumDate: DateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
private val ShortTime: DateTimeFormatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)

/** The calendar paints its own ground, over the months while a year is picked, so it has to match the stage. */
@Composable
private fun dateColors(ground: Color = MaterialTheme.colorScheme.surfaceContainerHigh) = DatePickerDefaults.colors(containerColor = ground)

@Composable
private fun OpenButton(text: String, icon: Int, onClick: () -> Unit) {
    val height = ButtonDefaults.MediumContainerHeight
    FilledTonalButton(
        onClick, ButtonDefaults.shapesFor(height), Modifier.heightIn(min = height),
        contentPadding = ButtonDefaults.contentPaddingFor(height, hasStartIcon = true),
    ) {
        Sym(icon, Modifier.size(ButtonDefaults.iconSizeFor(height)))
        Spacer(Modifier.width(ButtonDefaults.iconSpacingFor(height)))
        Text(text, style = ButtonDefaults.textStyleFor(height))
    }
}

@Composable
private fun Ok(enabled: Boolean = true, onClick: () -> Unit) =
    TextButton(onClick, shapes = ButtonDefaults.shapes(), enabled = enabled) { Text("OK") }

@Composable
private fun Cancel(onClick: () -> Unit) = TextButton(onClick, shapes = ButtonDefaults.shapes()) { Text(Sample.asks[0].dismiss) }

private object Workdays : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
        val date = Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneOffset.UTC).toLocalDate()
        return date.dayOfWeek < DayOfWeek.SATURDAY && !date.isBefore(LocalDate.now().withDayOfMonth(1))
    }

    override fun isSelectableYear(year: Int) = year >= LocalDate.now().year
}

/** As many years as fit under the calendar's header, so picking one never scrolls. */
private val Years = LocalDate.now().year.let { it - 8..it + 9 }

private val DatePickers = element(
    name = "Date picker",
    icon = R.drawable.sym_calendar_month,
    keywords = "calendar day month year",
    tile = {
        val state = rememberDatePickerState(initialSelectedDate = day(11))
        LaunchedEffect(beat) { state.setSelectedDate(day(listOf(11, 3, 16, 20, 8)[beat % 5])) }
        val colors = dateColors(MaterialTheme.colorScheme.surface)
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            // Four whole weeks fill the tile from top to bottom.
            Shrink(0.44f) {
                DatePicker(
                    state, Modifier.wrapContentSize(Alignment.TopCenter, unbounded = true).requiredWidth(360.dp),
                    colors = colors, title = null, headline = null, showModeToggle = false, focusRequester = null,
                )
            }
        }
    },
) {
    specimen("DatePicker", "rememberDatePickerState", bleed = true, raised = true) {
        val state = rememberDatePickerState(initialSelectedDate = LocalDate.now(), yearRange = Years)
        Fit(360.dp) { DatePicker(state, Modifier.widthIn(max = 480.dp), colors = dateColors(), focusRequester = null) }
    }
    specimen("DatePickerDialog") {
        var date by remember { mutableStateOf(LocalDate.now()) }
        var open by remember { mutableStateOf(false) }
        OpenButton(MediumDate.format(date), R.drawable.sym_event) { open = true }
        if (open) {
            val state = rememberDatePickerState(initialSelectedDate = date)
            DatePickerDialog(
                onDismissRequest = { open = false },
                confirmButton = { Ok(state.selectedDateMillis != null) { state.getSelectedDate()?.let { date = it }; open = false } },
                dismissButton = { Cancel { open = false } },
            ) { DatePicker(state, Modifier.verticalScroll(rememberScrollState())) }
        }
    }
    specimen("DisplayMode.Input", bleed = true, raised = true) {
        val state = rememberDatePickerState(initialSelectedDate = LocalDate.now(), yearRange = Years, initialDisplayMode = DisplayMode.Input)
        Fit(360.dp) { DatePicker(state, Modifier.widthIn(max = 480.dp), colors = dateColors(), focusRequester = null) }
    }
    specimen("SelectableDates", bleed = true, raised = true) {
        val state = rememberDatePickerState(initialSelectedDate = null, initialDisplayedMonth = YearMonth.now(), yearRange = Years, selectableDates = Workdays)
        Fit(360.dp) {
            DatePicker(
                state, Modifier.widthIn(max = 480.dp).padding(vertical = 12.dp), colors = dateColors(),
                title = null, headline = null, showModeToggle = false, focusRequester = null,
            )
        }
    }
    specimen("DatePickerDefaults.colors", bleed = true) {
        val c = MaterialTheme.colorScheme
        val state = rememberDatePickerState(initialSelectedDate = day(14), yearRange = Years)
        Fit(360.dp) {
            DatePicker(
                state, Modifier.fillMaxWidth(), title = null, focusRequester = null,
                colors = DatePickerDefaults.colors(
                    containerColor = c.tertiaryContainer,
                    headlineContentColor = c.onTertiaryContainer,
                    weekdayContentColor = c.onTertiaryContainer,
                    subheadContentColor = c.onTertiaryContainer,
                    navigationContentColor = c.onTertiaryContainer,
                    yearContentColor = c.onTertiaryContainer,
                    currentYearContentColor = c.onTertiaryContainer,
                    selectedYearContainerColor = c.tertiary,
                    selectedYearContentColor = c.onTertiary,
                    dayContentColor = c.onTertiaryContainer,
                    selectedDayContainerColor = c.tertiary,
                    selectedDayContentColor = c.onTertiary,
                    todayContentColor = c.onTertiaryContainer,
                    todayDateBorderColor = c.tertiary,
                    dividerColor = c.tertiary,
                ),
            )
        }
    }
}

private val DateRangePickers = element(
    name = "Date range picker",
    icon = R.drawable.sym_date_range,
    wide = true,
    keywords = "calendar from to trip stay",
    tile = {
        val state = rememberDateRangePickerState(day(4), day(9))
        LaunchedEffect(beat) {
            val (from, to) = listOf(4 to 9, 4 to 13, 6 to 17, 10 to 12)[beat % 4]
            state.setSelection(day(from), day(to))
        }
        val colors = dateColors(MaterialTheme.colorScheme.surface)
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Shrink(0.76f) {
                // Starts below the weekday letters, so whole weeks get the room.
                Box(Modifier.wrapContentSize(Alignment.TopCenter, unbounded = true).offset(y = (-58).dp)) {
                    DateRangePicker(
                        state, Modifier.requiredWidth(360.dp).requiredHeight(420.dp),
                        colors = colors, title = null, headline = null, showModeToggle = false, focusRequester = null,
                    )
                }
            }
        }
    },
) {
    screen("DateRangePicker", "rememberDateRangePickerState") {
        val state = rememberDateRangePickerState(day(8), day(17))
        Fit(360.dp) {
            DateRangePicker(
                state, Modifier.widthIn(max = 480.dp).fillMaxHeight(),
                colors = dateColors(MaterialTheme.colorScheme.surface), focusRequester = null,
            )
        }
    }
    specimen("DisplayMode.Input", bleed = true, raised = true) {
        val state = rememberDateRangePickerState(day(8), day(17), initialDisplayMode = DisplayMode.Input)
        Fit(360.dp) {
            // No way over to the calendar from here: its months scroll up and down.
            DateRangePicker(
                state, Modifier.widthIn(max = 480.dp).padding(vertical = 16.dp), colors = dateColors(), showModeToggle = false, focusRequester = null,
            )
        }
    }
    specimen("DatePickerDialog") {
        var from by remember { mutableStateOf(day(8)) }
        var to by remember { mutableStateOf(day(17)) }
        var open by remember { mutableStateOf(false) }
        val short = remember { DateTimeFormatter.ofPattern("d MMM") }
        OpenButton("${short.format(from)} to ${short.format(to)}", R.drawable.sym_flight) { open = true }
        if (open) {
            val state = rememberDateRangePickerState(from, to)
            DatePickerDialog(
                onDismissRequest = { open = false },
                confirmButton = {
                    Ok(state.selectedEndDateMillis != null) {
                        state.getSelectedStartDate()?.let { from = it }
                        state.getSelectedEndDate()?.let { to = it }
                        open = false
                    }
                },
                dismissButton = { Cancel { open = false } },
            ) { DateRangePicker(state) }
        }
    }
}

/**
 * [TimeInput] asks for focus as soon as it appears, which would open the keyboard for anyone just
 * scrolling past. In here it gets none until it is touched.
 */
@Composable
private fun Calm(content: @Composable () -> Unit) {
    var touched by remember { mutableStateOf(false) }
    Box(
        Modifier
            .pointerInput(Unit) { awaitEachGesture { awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial); touched = true } }
            .focusProperties { canFocus = touched },
    ) { content() }
}

private val TimePickers = element(
    name = "Time picker",
    icon = R.drawable.sym_schedule,
    keywords = "clock hour minute alarm am pm dial",
    tile = {
        val state = remember { TimePickerState(10, 10, true, TimePickerSelectionMode.Minute) }
        val to = listOf(10, 35, 50, 20)[beat % 4]
        val spec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
        LaunchedEffect(to) {
            animate(state.minute.toFloat(), to.toFloat(), animationSpec = spec) { v, _ -> state.minute = v.roundToInt().mod(60) }
        }
        // Only the dial: the digits above it end up outside the tile.
        Box(Modifier.fillMaxSize().padding(bottom = 6.dp), contentAlignment = Alignment.BottomCenter) {
            Shrink(0.47f) {
                TimePicker(
                    state, TimePickerDefaults.shapes(), Modifier.wrapContentSize(Alignment.BottomCenter, unbounded = true),
                    layoutType = TimePickerLayoutType.Vertical,
                )
            }
        }
    },
) {
    specimen("TimePicker", "rememberTimePickerState", raised = true) {
        val state = rememberTimePickerState(10, 10, is24Hour = false)
        Fit(288.dp) { TimePicker(state, layoutType = TimePickerLayoutType.Vertical) }
    }
    specimen("TimePickerDefaults.vibrantColors", "TimePickerDefaults.shapes", bleed = true, raised = true) {
        val state = rememberTimePickerState(7, 15, is24Hour = false)
        Box(Modifier.padding(horizontal = 12.dp, vertical = 24.dp)) {
            Fit(356.dp) { TimePicker(state, TimePickerDefaults.shapes(), layoutType = TimePickerLayoutType.Vertical) }
        }
    }
    specimen("is24Hour", raised = true) {
        val state = rememberTimePickerState(18, 45, is24Hour = true)
        Fit(288.dp) { TimePicker(state, TimePickerDefaults.shapes(), layoutType = TimePickerLayoutType.Vertical) }
    }
    specimen("TimePickerLayoutType.Horizontal", bleed = true, raised = true) {
        val state = rememberTimePickerState(10, 10, is24Hour = false)
        Box(Modifier.padding(horizontal = 12.dp, vertical = 24.dp)) {
            Fit(532.dp) { TimePicker(state, TimePickerDefaults.shapes(), layoutType = TimePickerLayoutType.Horizontal) }
        }
    }
    specimen("TimeInput", raised = true) {
        val state = rememberTimePickerState(8, 45, is24Hour = false)
        Fit(288.dp) { Calm { TimeInput(state) } }
    }
    specimen("TimeInputDefaults.vibrantColors", "TimeInput", "TimeInputDefaults.shapes", raised = true) {
        val state = rememberTimePickerState(21, 5, is24Hour = false)
        Fit(288.dp) { Calm { TimeInput(state, TimeInputDefaults.shapes()) } }
    }
    specimen("TimeScroll", raised = true) {
        val state = rememberTimePickerState(6, 30, is24Hour = false)
        Fit(288.dp) { TimeScroll(state, TimePickerDefaults.shapes()) }
    }
    specimen("TimePickerDialog", "TimePickerDialogDefaults.DisplayModeToggle") {
        var time by remember { mutableStateOf(LocalTime.of(7, 15)) }
        var open by remember { mutableStateOf(false) }
        OpenButton(ShortTime.format(time), R.drawable.sym_alarm) { open = true }
        if (open) {
            val state = rememberTimePickerState(time.hour, time.minute)
            var mode by remember { mutableStateOf(TimePickerDisplayMode.Picker) }
            TimePickerDialog(
                onDismissRequest = { open = false },
                confirmButton = { Ok { time = LocalTime.of(state.hour, state.minute); open = false } },
                title = { TimePickerDialogDefaults.Title(mode) },
                modeToggleButton = {
                    TimePickerDialogDefaults.DisplayModeToggle(
                        { mode = if (mode == TimePickerDisplayMode.Picker) TimePickerDisplayMode.Input else TimePickerDisplayMode.Picker }, mode,
                    )
                },
                dismissButton = { Cancel { open = false } },
            ) { if (mode == TimePickerDisplayMode.Picker) TimePicker(state) else TimeInput(state) }
        }
    }
    specimen("VibrantTimePickerDialog", "TimePickerDialogDefaults.ScrollDisplayModeToggle") {
        var time by remember { mutableStateOf(LocalTime.of(22, 15)) }
        var open by remember { mutableStateOf(false) }
        OpenButton(ShortTime.format(time), R.drawable.sym_bedtime) { open = true }
        if (open) {
            val state = rememberTimePickerState(time.hour, time.minute)
            var mode by remember { mutableStateOf(TimePickerDisplayMode.Scroll) }
            VibrantTimePickerDialog(
                onDismissRequest = { open = false },
                confirmButton = { Button({ time = LocalTime.of(state.hour, state.minute); open = false }, shapes = ButtonDefaults.shapes()) { Text("OK") } },
                modeToggleButton = {
                    TimePickerDialogDefaults.ScrollDisplayModeToggle(
                        { mode = if (mode == TimePickerDisplayMode.Scroll) TimePickerDisplayMode.Input else TimePickerDisplayMode.Scroll }, mode,
                    )
                },
                dismissButton = { Cancel { open = false } },
            ) {
                if (mode == TimePickerDisplayMode.Scroll) TimeScroll(state, TimePickerDefaults.shapes())
                else TimeInput(state, TimeInputDefaults.shapes())
            }
        }
    }
}

/** A wheel that rolls on past its end. Told an option by number, it would go back through all the others. */
private class Wheel(private val pager: PagerState, count: Int) {
    val state = ScrollFieldState(pager, count)

    suspend fun roll(by: Int) = pager.animateScrollToPage(pager.currentPage + by)
}

@Composable
private fun rememberWheel(count: Int, index: Int): Wheel {
    val pager = rememberPagerState(count * 10_000 + index) { Int.MAX_VALUE }
    return remember(pager) { Wheel(pager, count) }
}

private val ScrollFields = element(
    name = "Scroll field",
    icon = R.drawable.sym_swipe_vertical,
    keywords = "wheel number picker spinner timer countdown",
    tile = {
        val minutes = rememberWheel(60, 7)
        val seconds = rememberWheel(60, 24)
        LaunchedEffect(beat) {
            if (beat == 0) return@LaunchedEffect
            if (beat % 3 == 0) launch { minutes.roll(1) }
            seconds.roll(1)
        }
        Shrink(0.8f) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), Arrangement.spacedBy(8.dp)) {
                ScrollField(minutes.state, null, Modifier.weight(1f).height(ScrollFieldDefaults.ScrollFieldHeight))
                ScrollField(seconds.state, null, Modifier.weight(1f).height(ScrollFieldDefaults.ScrollFieldHeight))
            }
        }
    },
) {
    specimen("ScrollField") {
        Flow {
            ScrollField(rememberScrollFieldState(24, 9), "Hour", Modifier.size(100.dp, ScrollFieldDefaults.ScrollFieldHeight))
            ScrollField(rememberScrollFieldState(24, 9), "Hour", Modifier.size(100.dp, ScrollFieldDefaults.ScrollFieldHeight), enabled = false)
        }
    }
    specimen("rememberScrollFieldState", "ScrollField", "timer") { Countdown() }
    specimen("ScrollFieldDefaults.Item", "field") {
        val names = Sample.interests
        ScrollField(
            rememberScrollFieldState(names.size, 2), "Interest", Modifier.size(280.dp, 160.dp),
            fieldAccessibilityDescription = { names[it] },
        ) { i, selected, _ ->
            val p by animateFloatAsState(if (selected) 1f else 0f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "pick")
            val c = MaterialTheme.colorScheme
            Text(
                names[i],
                Modifier.graphicsLayer { scaleX = 0.8f + 0.2f * p; scaleY = scaleX },
                color = if (selected) c.primary else c.outline,
                style = MaterialTheme.typography.headlineSmallEmphasized, maxLines = 1,
            )
        }
    }
    specimen("ScrollFieldDefaults.colors", "ScrollFieldDefaults.flingBehavior", "overshootSelectionAnimationSpec") {
        val c = MaterialTheme.colorScheme
        val state = rememberScrollFieldState(100, 42)
        ScrollField(
            state, "Number", Modifier.size(140.dp, 200.dp),
            colors = ScrollFieldDefaults.colors(
                containerColor = c.primaryContainer, contentColor = c.onPrimaryContainer.copy(alpha = 0.5f), selectedContentColor = c.onPrimaryContainer,
            ),
            selectionAnimationSpec = ScrollFieldDefaults.overshootSelectionAnimationSpec,
            flingBehavior = ScrollFieldDefaults.flingBehavior(state, maxFlingItems = 40),
        )
    }
}

@Composable
private fun Countdown() {
    val minutes = rememberWheel(60, 1)
    val seconds = rememberWheel(60, 30)
    val scope = rememberCoroutineScope()
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        while (running) {
            delay(1000)
            val s = seconds.state.selectedOption
            if (minutes.state.selectedOption == 0 && s == 0) { running = false; break }
            // On their own: a finger on a wheel must not stop the clock, and a pause must not stop a wheel halfway.
            scope.launch { seconds.roll(-1) }
            if (s == 0) scope.launch { minutes.roll(-1) }
        }
    }
    Stack(gap = 20.dp) {
        Row(Modifier, Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
            val field = Modifier.size(108.dp, 160.dp)
            ScrollField(minutes.state, "Minutes", field)
            Text(":", style = MaterialTheme.typography.displayMediumEmphasized)
            ScrollField(seconds.state, "Seconds", field)
        }
        FilledIconToggleButton(
            running, { running = it }, shapes = IconButtonDefaults.toggleableShapes(), modifier = Modifier.size(96.dp, 56.dp),
        ) { Sym(if (running) R.drawable.sym_pause_fill else R.drawable.sym_play_arrow_fill, description = if (running) "Pause" else "Start") }
    }
}

val PickerElements = listOf(DatePickers, DateRangePickers, TimePickers, ScrollFields)

// Menus

private val MenuIcons = listOf(
    R.drawable.sym_mark_email_unread, R.drawable.sym_notifications_off, R.drawable.sym_drive_file_move, R.drawable.sym_edit,
    R.drawable.sym_content_copy, R.drawable.sym_file_export, R.drawable.sym_sort, R.drawable.sym_select_all,
    R.drawable.sym_settings, R.drawable.sym_report,
)
private val Shortcuts = mapOf(0 to "Ctrl U", 3 to "F2", 4 to "Ctrl D", 5 to "Ctrl E", 7 to "Ctrl A", 8 to "Ctrl ,")

@Composable
private fun MenuIcon(id: Int) = Sym(id, Modifier.size(MenuDefaults.LeadingIconSize))

/** A button that opens [menu] and shows what was last chosen in it. */
@Composable
private fun Opener(label: String, menu: @Composable (open: Boolean, close: () -> Unit) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        FilledTonalButton({ open = true }, shapes = ButtonDefaults.shapes()) {
            Text(label)
            Spacer(Modifier.width(8.dp))
            val turn by animateFloatAsState(if (open) 180f else 0f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "turn")
            Sym(R.drawable.sym_keyboard_arrow_down, Modifier.size(20.dp).graphicsLayer { rotationZ = turn })
        }
        menu(open) { open = false }
    }
}

/** One of several, in a menu that stays open so the choice can be seen moving. */
@Composable
private fun PickMenu(open: Boolean, close: () -> Unit, names: List<String>, at: Int, vibrant: Boolean = false, onPick: (Int) -> Unit) {
    DropdownMenuPopup(open, close) { PickGroup(names, at, vibrant, Modifier, MenuDefaults.groupShapes(), onPick) }
}

@Composable
private fun PickGroup(
    names: List<String>, at: Int, vibrant: Boolean, modifier: Modifier = Modifier,
    shapes: MenuGroupShapes = MenuDefaults.groupShapes(), onPick: (Int) -> Unit,
) {
    DropdownMenuGroup(
        shapes, modifier,
        containerColor = if (vibrant) MenuDefaults.groupVibrantContainerColor else MenuDefaults.groupStandardContainerColor,
    ) {
        names.forEachIndexed { i, name ->
            SelectableDropdownMenuItem(
                selected = i == at,
                onClick = { onPick(i) },
                text = { Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                shapes = MenuDefaults.itemShape(i, names.size),
                selectedLeadingIcon = { MenuIcon(R.drawable.sym_check) },
                colors = if (vibrant) MenuDefaults.selectableItemVibrantColors() else MenuDefaults.selectableItemColors(),
            )
        }
    }
}

/** Actions in groups with a gap between them. */
@Composable
private fun ActionGroups(open: Boolean, close: () -> Unit, vibrant: Boolean, onPick: (Int) -> Unit) {
    val groups = listOf(listOf(0, 1), listOf(3, 4, 5), listOf(7, 8))
    DropdownMenuPopup(open, close) {
        groups.forEachIndexed { g, items ->
            DropdownMenuGroup(
                MenuDefaults.groupShape(g, groups.size),
                containerColor = if (vibrant) MenuDefaults.groupVibrantContainerColor else MenuDefaults.groupStandardContainerColor,
            ) {
                items.forEachIndexed { i, m ->
                    DropdownMenuItem(
                        onClick = { onPick(m); close() },
                        text = { Text(Sample.menu[m]) },
                        shape = MenuDefaults.itemShape(i, items.size).shape,
                        leadingIcon = { MenuIcon(MenuIcons[m]) },
                        trailingContent = Shortcuts[m]?.let { { MenuDefaults.DropdownMenuItemTrailingLabel { Text(it) } } },
                        colors = if (vibrant) MenuDefaults.itemVibrantColors() else MenuDefaults.itemColors(),
                    )
                }
            }
            if (g < groups.lastIndex) Spacer(Modifier.height(MenuDefaults.GroupSpacing))
        }
    }
}

private val Menus = element(
    name = "Menu",
    icon = R.drawable.sym_more_vert,
    keywords = "dropdown context popup overflow submenu cascade",
    tile = {
        Shrink(0.8f) { PickGroup(Sample.menu.slice(listOf(1, 3, 5)), beat % 3, vibrant = false, Modifier.width(176.dp)) {} }
    },
) {
    specimen("DropdownMenu", "DropdownMenuItem", "MenuDefaults.HorizontalDividerPadding") {
        var last by remember { mutableIntStateOf(3) }
        Opener(Sample.menu[last]) { open, close ->
            DropdownMenu(open, close) {
                listOf(3, 4, 5).forEach { m ->
                    DropdownMenuItem(
                        text = { Text(Sample.menu[m]) },
                        onClick = { last = m; close() },
                        leadingIcon = { MenuIcon(MenuIcons[m]) },
                        trailingIcon = Shortcuts[m]?.let { { Text(it) } },
                    )
                }
                DropdownMenuItem(text = { Text(Sample.menu[7]) }, onClick = {}, leadingIcon = { MenuIcon(MenuIcons[7]) }, enabled = false)
                HorizontalDivider(Modifier.padding(MenuDefaults.HorizontalDividerPadding))
                DropdownMenuItem(text = { Text(Sample.menu[8]) }, onClick = { last = 8; close() }, leadingIcon = { MenuIcon(MenuIcons[8]) })
            }
        }
    }
    specimen("DropdownMenuPopup", "MenuDefaults.groupShape", "MenuDefaults.GroupSpacing", "DropdownMenuItemTrailingLabel") {
        var last by remember { mutableIntStateOf(0) }
        Opener(Sample.menu[last]) { open, close -> ActionGroups(open, close, vibrant = false) { last = it } }
    }
    specimen("MenuDefaults.itemVibrantColors", "MenuDefaults.groupVibrantContainerColor") {
        var last by remember { mutableIntStateOf(4) }
        Opener(Sample.menu[last]) { open, close -> ActionGroups(open, close, vibrant = true) { last = it } }
    }
    specimen("DropdownMenuGroup", "MenuDefaults.selectableItemColors", "MenuDefaults.selectableItemVibrantColors") {
        Flow {
            listOf(false, true).forEach { vibrant ->
                var at by remember { mutableIntStateOf(1) }
                PickGroup(Sample.tabs.take(4), at, vibrant, Modifier.width(156.dp)) { at = it }
            }
        }
    }
    specimen("SelectableDropdownMenuItem", "MenuDefaults.itemShape") {
        var at by remember { mutableIntStateOf(0) }
        Opener(Sample.interests[at]) { open, close -> PickMenu(open, close, Sample.interests.take(5), at) { at = it } }
    }
    specimen("CheckableDropdownMenuItem") {
        val on = remember { mutableStateListOf(true, false, true, false, false) }
        val names = Sample.filters.take(on.size)
        Opener(names.filterIndexed { i, _ -> on[i] }.take(2).joinToString().ifEmpty { "Filter" }) { open, close ->
            DropdownMenuPopup(open, close) {
                DropdownMenuGroup(MenuDefaults.groupShapes()) {
                    names.forEachIndexed { i, name ->
                        CheckableDropdownMenuItem(
                            checked = on[i],
                            onCheckedChange = { on[i] = it },
                            text = { Text(name) },
                            shapes = MenuDefaults.itemShape(i, names.size),
                            leadingIcon = { MenuIcon((FilterIcons + R.drawable.sym_photo_camera)[i]) },
                            checkedLeadingIcon = { MenuIcon(R.drawable.sym_check) },
                        )
                    }
                }
            }
        }
    }
    specimen("DropdownMenuItem", "supportingText", "MenuDefaults.DropdownMenuGroupLabel") { EveryItem() }
    specimen("MenuAnchorPosition", "rememberDropdownMenuPopupPositionProvider") {
        Flow {
            listOf(
                "Above" to MenuAnchorPosition.Above, "Below" to MenuAnchorPosition.Below,
                "Start" to MenuAnchorPosition.Start, "End" to MenuAnchorPosition.End,
            ).forEach { (name, position) ->
                var at by remember { mutableIntStateOf(0) }
                Opener(name) { open, close ->
                    DropdownMenuPopup(open, close, popupPositionProvider = MenuDefaults.rememberDropdownMenuPopupPositionProvider(position)) {
                        PickGroup(Sample.actions.take(3), at, vibrant = false) { at = it; close() }
                    }
                }
            }
        }
    }
    specimen("MenuAnchorPosition.End", "submenu") { Cascade() }
}

/** The remaining ways to write a menu item: with a picture and a second line, and with a state of its own. */
@Composable
private fun EveryItem() {
    var who by remember { mutableIntStateOf(0) }
    var mute by remember { mutableStateOf(true) }
    var far by remember { mutableStateOf(false) }
    Opener(Sample.people[who].name) { open, close ->
        DropdownMenuPopup(open, close) {
            DropdownMenuGroup(MenuDefaults.groupShape(0, 2)) {
                MenuDefaults.DropdownMenuGroupLabel { Text("People") }
                HorizontalDivider(Modifier.padding(MenuDefaults.HorizontalDividerPadding))
                repeat(3) { i ->
                    DropdownMenuItem(
                        onClick = { who = i; close() },
                        text = { Text(Sample.people[i].name) },
                        shape = MenuDefaults.itemShape(i, 3).shape,
                        leadingIcon = { Face(i, 32.dp) },
                        supportingText = { Text(Sample.people[i].note) },
                        trailingContent = if (i == who) { { Sym(R.drawable.sym_star_fill, Modifier.size(MenuDefaults.TrailingIconSize)) } } else null,
                    )
                }
            }
            Spacer(Modifier.height(MenuDefaults.GroupSpacing))
            DropdownMenuGroup(MenuDefaults.groupShape(1, 2)) {
                CheckableDropdownMenuItem(
                    checked = mute,
                    onCheckedChange = { mute = it },
                    text = { Text(Sample.menu[1]) },
                    shapes = MenuDefaults.itemShape(0, 3),
                    leadingIcon = { MenuIcon(R.drawable.sym_notifications) },
                    checkedLeadingIcon = { MenuIcon(R.drawable.sym_notifications_off_fill) },
                )
                SelectableDropdownMenuItem(
                    selected = far,
                    onClick = { far = !far },
                    text = { Text(Sample.filters[5]) },
                    shapes = MenuDefaults.itemShape(1, 3),
                    leadingIcon = { MenuIcon(R.drawable.sym_near_me) },
                    selectedLeadingIcon = { MenuIcon(R.drawable.sym_near_me_fill) },
                )
                CheckableDropdownMenuItem(
                    checked = true, onCheckedChange = {}, enabled = false,
                    text = { Text(Sample.menu[9]) },
                    shapes = MenuDefaults.itemShape(2, 3),
                    leadingIcon = { MenuIcon(MenuIcons[9]) },
                )
            }
        }
    }
}

@Composable
private fun Cascade() {
    var tab by remember { mutableIntStateOf(1) }
    Opener(Sample.tabs[tab]) { open, close ->
        var inner by remember { mutableStateOf(false) }
        val closeAll = { inner = false; close() }
        DropdownMenuPopup(open, closeAll) {
            DropdownMenuGroup(MenuDefaults.groupShapes()) {
                listOf(3, 2, 4).forEachIndexed { i, m ->
                    val leads = m == 2
                    Box {
                        DropdownMenuItem(
                            onClick = { if (leads) inner = true else closeAll() },
                            text = { Text(Sample.menu[m]) },
                            shape = MenuDefaults.itemShape(i, 3).shape,
                            leadingIcon = { MenuIcon(MenuIcons[m]) },
                            trailingContent = if (leads) { { Sym(R.drawable.sym_arrow_right, Modifier.size(MenuDefaults.TrailingIconSize)) } } else null,
                        )
                        if (leads) {
                            DropdownMenuPopup(
                                inner, { inner = false },
                                popupPositionProvider = MenuDefaults.rememberDropdownMenuPopupPositionProvider(MenuAnchorPosition.End),
                            ) { PickGroup(Sample.tabs.take(4), tab, vibrant = false) { tab = it; closeAll() } }
                        }
                    }
                }
            }
        }
    }
}

private val DropdownFields = element(
    name = "Dropdown field",
    icon = R.drawable.sym_arrow_drop_down_circle,
    keywords = "select combobox autocomplete exposed spinner",
    tile = {
        val names = Sample.places.take(3).map { it.name }
        val at = beat / 2 % names.size
        val state = rememberTextFieldState(names[0])
        LaunchedEffect(at) { state.setTextAndPlaceCursorAtEnd(names[at]) }
        val motion = MaterialTheme.motionScheme
        Shrink(0.75f) {
            Stack(Modifier.width(192.dp).height(160.dp), gap = 4.dp) {
                TextField(
                    state, Modifier.fillMaxWidth().focusProperties { canFocus = false }, readOnly = true,
                    label = { Text(Sample.fields[3]) }, lineLimits = TextFieldLineLimits.SingleLine,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(on) },
                    colors = ExposedDropdownMenuDefaults.textFieldColors(),
                )
                AnimatedVisibility(
                    on,
                    enter = scaleIn(motion.fastSpatialSpec(), 0.8f, TransformOrigin(0.5f, 0f)) + fadeIn(motion.fastEffectsSpec()),
                    exit = scaleOut(motion.fastSpatialSpec(), 0.8f, TransformOrigin(0.5f, 0f)) + fadeOut(motion.fastEffectsSpec()),
                ) { PickGroup(listOf(names[at], names[(at + 1) % 3]), 0, vibrant = false, Modifier.fillMaxWidth()) {} }
            }
        }
    },
) {
    specimen("ExposedDropdownMenuBox", "ExposedDropdownMenu", "ExposedDropdownMenuAnchorType.PrimaryNotEditable") {
        Stack(ColumnWidth) {
            PlaceField()
            val off = rememberTextFieldState(Sample.places[3].name)
            TextField(
                off, Modifier.fillMaxWidth(), enabled = false, readOnly = true, label = { Text(Sample.fields[3]) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(false) }, colors = ExposedDropdownMenuDefaults.textFieldColors(),
            )
        }
    }
    specimen("ExposedDropdownMenuAnchorType.PrimaryEditable", "ExposedDropdownMenuAnchorType.SecondaryEditable", "autocomplete") { FilterField() }
    specimen("ExposedDropdownMenuDefaults.outlinedTextFieldColors", "SelectableDropdownMenuItem") { PersonField() }
}

@Composable
private fun PlaceField() {
    val state = rememberTextFieldState(Sample.places[0].name)
    var open by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(open, { open = it }) {
        TextField(
            state, Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(), readOnly = true,
            label = { Text(Sample.fields[3]) }, lineLimits = TextFieldLineLimits.SingleLine,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(open) },
            colors = ExposedDropdownMenuDefaults.textFieldColors(),
        )
        ExposedDropdownMenu(open, { open = false }) {
            Sample.places.take(6).forEach { place ->
                DropdownMenuItem(
                    text = { Text(place.name) },
                    onClick = { state.setTextAndPlaceCursorAtEnd(place.name); open = false },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}

@Composable
private fun FilterField() {
    val state = rememberTextFieldState()
    var open by remember { mutableStateOf(false) }
    val typed = state.text.toString()
    val hits = remember(typed) { Sample.places.filter { it.name.contains(typed.trim(), ignoreCase = true) || it.area.contains(typed.trim(), ignoreCase = true) } }
    val shown = open && hits.isNotEmpty()
    ExposedDropdownMenuBox(shown, { open = it }, ColumnWidth) {
        OutlinedTextField(
            state, Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable).fillMaxWidth(),
            label = { Text(Sample.fields[3]) }, lineLimits = TextFieldLineLimits.SingleLine,
            leadingIcon = { Sym(R.drawable.sym_location_on) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(shown, Modifier.menuAnchor(ExposedDropdownMenuAnchorType.SecondaryEditable))
            },
            // Only typing runs this, so choosing from the menu does not open it again.
            inputTransformation = InputTransformation { open = true },
            shape = OutlinedTextFieldDefaults.roundedShape,
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
        )
        ExposedDropdownMenu(shown, { open = false }, shape = MenuDefaults.standaloneGroupShape, containerColor = MenuDefaults.groupStandardContainerColor) {
            hits.forEachIndexed { i, place ->
                DropdownMenuItem(
                    onClick = { state.setTextAndPlaceCursorAtEnd(place.name); open = false },
                    text = { Text(markMatch(place.name, typed)) },
                    shape = MenuDefaults.itemShape(i, hits.size).shape,
                    supportingText = { Text(markMatch(place.area, typed)) },
                )
            }
        }
    }
}

@Composable
private fun PersonField() {
    var who by remember { mutableIntStateOf(2) }
    val state = rememberTextFieldState(Sample.people[2].name)
    var open by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(open, { open = it }, ColumnWidth) {
        OutlinedTextField(
            state, Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(), readOnly = true,
            lineLimits = TextFieldLineLimits.SingleLine,
            leadingIcon = { Face(who, 32.dp) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(open) },
            shape = CircleShape,
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
        )
        ExposedDropdownMenu(open, { open = false }, shape = MenuDefaults.standaloneGroupShape, containerColor = MenuDefaults.groupVibrantContainerColor) {
            repeat(5) { i ->
                SelectableDropdownMenuItem(
                    selected = i == who,
                    onClick = { who = i; state.setTextAndPlaceCursorAtEnd(Sample.people[i].name); open = false },
                    text = { Text(Sample.people[i].name) },
                    shapes = MenuDefaults.itemShape(i, 5),
                    leadingIcon = { Face(i, 32.dp) },
                    colors = MenuDefaults.selectableItemVibrantColors(),
                )
            }
        }
    }
}

val MenuElements = listOf(Menus, DropdownFields)
