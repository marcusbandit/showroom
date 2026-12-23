package com.marcusrosado.showroom.elements

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.IconButtonDefaults.IconButtonWidthOption
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.element
import com.marcusrosado.showroom.ui.Flow
import com.marcusrosado.showroom.ui.MiniScreen
import com.marcusrosado.showroom.ui.PersonPhoto
import com.marcusrosado.showroom.ui.Stack
import com.marcusrosado.showroom.ui.Sym
import com.marcusrosado.showroom.ui.Tag
import kotlinx.coroutines.delay

private class Act(val label: String, val icon: Int, val fill: Int = icon)

private val Acts = listOf(
    Act(Sample.actions[0], R.drawable.sym_save, R.drawable.sym_save_fill),
    Act(Sample.actions[1], R.drawable.sym_share, R.drawable.sym_share_fill),
    Act(Sample.actions[2], R.drawable.sym_send, R.drawable.sym_send_fill),
    Act(Sample.actions[3], R.drawable.sym_reply, R.drawable.sym_reply_fill),
    Act(Sample.actions[4], R.drawable.sym_archive, R.drawable.sym_archive_fill),
    Act(Sample.actions[5], R.drawable.sym_download, R.drawable.sym_download_fill),
    Act(Sample.actions[6], R.drawable.sym_edit, R.drawable.sym_edit_fill),
    Act(Sample.actions[7], R.drawable.sym_content_copy, R.drawable.sym_content_copy_fill),
)

private val Ways = listOf(
    Act("Walk", R.drawable.sym_directions_walk),
    Act("Bike", R.drawable.sym_directions_bike),
    Act("Train", R.drawable.sym_train, R.drawable.sym_train_fill),
    Act("Car", R.drawable.sym_directions_car, R.drawable.sym_directions_car_fill),
)

private val Marks = listOf(
    Act("Favorite", R.drawable.sym_favorite, R.drawable.sym_favorite_fill),
    Act("Bookmark", R.drawable.sym_bookmark, R.drawable.sym_bookmark_fill),
    Act("Star", R.drawable.sym_star, R.drawable.sym_star_fill),
    Act("Notifications", R.drawable.sym_notifications, R.drawable.sym_notifications_fill),
    Act("Light", R.drawable.sym_lightbulb, R.drawable.sym_lightbulb_fill),
)

private val Heights: List<Dp>
    get() = listOf(
        ButtonDefaults.ExtraSmallContainerHeight, ButtonDefaults.MinHeight, ButtonDefaults.MediumContainerHeight,
        ButtonDefaults.LargeContainerHeight, ButtonDefaults.ExtraLargeContainerHeight,
    )

/** Presses [source] for a moment on every beat that is [mine], so a preview reacts the way it does to a finger. */
@Composable
private fun Presses(source: MutableInteractionSource, beat: Int, mine: Boolean) {
    LaunchedEffect(beat) {
        if (!mine || beat == 0) return@LaunchedEffect
        val press = PressInteraction.Press(Offset(40f, 40f))
        source.emit(press)
        try {
            delay(650)
        } finally {
            source.tryEmit(PressInteraction.Release(press))
        }
    }
}

@Composable
private fun People(state: LazyListState = rememberLazyListState(), bottom: Dp = 104.dp) {
    LazyColumn(Modifier.fillMaxSize(), state, contentPadding = PaddingValues(bottom = bottom)) {
        items(Sample.people.size) { i ->
            ListItem(
                leadingContent = { PersonPhoto(i, Modifier.size(48.dp).clip(CircleShape), zoom = 0.8f) },
                supportingContent = { Text(Sample.people[i].note) },
            ) { Text(Sample.people[i].name) }
        }
    }
}

/** True at the top of the list and whenever it was last moved towards the top. */
@Composable
private fun LazyListState.showsControls(): Boolean {
    val shows by remember(this) { derivedStateOf { !canScrollBackward || !lastScrolledForward } }
    return shows
}

// Groups

/** Icon buttons of equal width that push each other aside while one is held. */
@Composable
private fun SqueezeRow(
    height: Dp,
    modifier: Modifier = Modifier,
    ratio: Float = ButtonGroupDefaults.ExpandedRatio,
    limit: Dp = 24.dp,
    beat: Int? = null,
) {
    var picked by remember { mutableIntStateOf(0) }
    val current = if (beat == null) picked else beat % Ways.size
    val sources = remember { Ways.map { MutableInteractionSource() } }
    if (beat != null) sources.forEachIndexed { i, source -> Presses(source, beat, i == current) }
    ButtonGroup(
        overflowIndicator = { ButtonGroupDefaults.OverflowIndicator(it) },
        modifier = modifier.fillMaxWidth(),
        expandedRatio = ratio,
    ) {
        Ways.forEachIndexed { i, way ->
            customItem(
                {
                    FilledTonalToggleButton(
                        checked = i == current,
                        onCheckedChange = { picked = i },
                        modifier = Modifier.weight(1f).animateWidth(sources[i], limit).height(height),
                        shapes = FilledTonalToggleButtonDefaults.shapesFor(height),
                        contentPadding = PaddingValues(0.dp),
                        interactionSource = sources[i],
                    ) {
                        Sym(if (i == current) way.fill else way.icon, Modifier.size(ButtonDefaults.iconSizeFor(height)), way.label)
                    }
                },
                { menu -> DropdownMenuItem({ Text(way.label) }, { picked = i; menu.dismiss() }) },
            )
        }
    }
}

@Composable
private fun PlayerRow() {
    var track by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    val sources = remember { List(3) { MutableInteractionSource() } }
    val height = ButtonDefaults.LargeContainerHeight
    Stack(Modifier.widthIn(max = 420.dp), gap = 20.dp) {
        AnimatedContent(track, label = "track") { i ->
            val t = Sample.tracks[i]
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(t.title, style = MaterialTheme.typography.titleLargeEmphasized, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(t.artist, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        ButtonGroup(
            overflowIndicator = { ButtonGroupDefaults.OverflowIndicator(it) },
            modifier = Modifier.fillMaxWidth(),
            expandedRatio = 0.3f,
        ) {
            val previous = { track = (track - 1).mod(Sample.tracks.size) }
            val next = { track = (track + 1) % Sample.tracks.size }
            customItem(
                {
                    FilledTonalButton(
                        previous, ButtonDefaults.shapesFor(height), Modifier.weight(1f).animateWidth(sources[0]).height(height),
                        contentPadding = PaddingValues(0.dp), interactionSource = sources[0],
                    ) { Sym(R.drawable.sym_skip_previous_fill, Modifier.size(32.dp), "Previous") }
                },
                { menu -> DropdownMenuItem({ Text("Previous") }, { previous(); menu.dismiss() }) },
            )
            customItem(
                {
                    ToggleButton(
                        playing, { playing = it }, Modifier.weight(2f).animateWidth(sources[1]).height(height),
                        shapes = ToggleButtonDefaults.shapesFor(height),
                        contentPadding = PaddingValues(0.dp), interactionSource = sources[1],
                    ) {
                        Sym(
                            if (playing) R.drawable.sym_pause_fill else R.drawable.sym_play_arrow_fill, Modifier.size(40.dp),
                            if (playing) "Pause" else "Play",
                        )
                    }
                },
                { menu -> DropdownMenuItem({ Text("Play") }, { playing = !playing; menu.dismiss() }) },
            )
            customItem(
                {
                    FilledTonalButton(
                        next, ButtonDefaults.shapesFor(height), Modifier.weight(1f).animateWidth(sources[2]).height(height),
                        contentPadding = PaddingValues(0.dp), interactionSource = sources[2],
                    ) { Sym(R.drawable.sym_skip_next_fill, Modifier.size(32.dp), "Next") }
                },
                { menu -> DropdownMenuItem({ Text("Next") }, { next(); menu.dismiss() }) },
            )
        }
    }
}

private val ButtonGroups = element(
    name = "Button group",
    icon = R.drawable.sym_view_column,
    wide = true,
    keywords = "squeeze standard overflow",
    tile = { SqueezeRow(72.dp, Modifier.padding(horizontal = 20.dp), ratio = 0.6f, beat = beat) },
) {
    specimen("ButtonGroup", "clickableItem", "OverflowIndicator") {
        ButtonGroup(overflowIndicator = { ButtonGroupDefaults.OverflowIndicator(it) }) {
            Acts.forEach { act ->
                clickableItem({}, act.label, icon = { Sym(act.icon, Modifier.size(ButtonDefaults.IconSize)) })
            }
        }
    }
    specimen("toggleableItem") {
        var on by remember { mutableIntStateOf(2) }
        ButtonGroup(overflowIndicator = { ButtonGroupDefaults.OverflowIndicator(it) }) {
            Sample.filters.forEachIndexed { i, filter ->
                toggleableItem(on shr i and 1 == 1, filter, { on = on xor (1 shl i) })
            }
        }
    }
    specimen("customItem", "Modifier.weight") { PlayerRow() }
    specimen("Modifier.animateWidth") {
        Stack(Modifier.widthIn(max = 480.dp)) { Heights.forEach { SqueezeRow(it) } }
    }
    specimen("expandedRatio") {
        Stack(Modifier.widthIn(max = 480.dp)) {
            listOf(0f, 0.15f, 0.5f, 1f).forEach { ratio ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Tag("$ratio", Modifier.width(40.dp))
                    SqueezeRow(ButtonDefaults.MediumContainerHeight, ratio = ratio, limit = 120.dp)
                }
            }
        }
    }
}

@Composable
private fun connectedShapes(i: Int, count: Int): ToggleButtonShapes = when (i) {
    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
    count - 1 -> ButtonGroupDefaults.connectedTrailingButtonShapes()
    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
}

@Composable
private fun ConnectedRow(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) = Row(
    modifier.widthIn(max = 480.dp).fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    content = content,
)

@Composable
private fun ConnectedWays(height: Dp, modifier: Modifier = Modifier, count: Int = Ways.size, beat: Int? = null) {
    var picked by remember { mutableIntStateOf(1) }
    val current = if (beat == null) picked else beat % count
    ConnectedRow(modifier) {
        Ways.take(count).forEachIndexed { i, way ->
            ToggleButton(
                checked = i == current,
                onCheckedChange = { picked = i },
                modifier = Modifier.weight(1f).height(height).semantics { role = Role.RadioButton },
                shapes = connectedShapes(i, count),
                contentPadding = PaddingValues(0.dp),
            ) { Sym(if (i == current) way.fill else way.icon, Modifier.size(ButtonDefaults.iconSizeFor(height)), way.label) }
        }
    }
}

private val ConnectedGroups = element(
    name = "Connected group",
    icon = R.drawable.sym_view_week,
    keywords = "button group single multi select segmented",
    tile = { ConnectedWays(56.dp, Modifier.padding(horizontal = 12.dp), 3, beat) },
) {
    specimen("connectedMiddleButtonShapes", "connectedLeadingButtonShapes", "connectedTrailingButtonShapes") {
        var picked by remember { mutableIntStateOf(0) }
        ConnectedRow {
            repeat(3) { i ->
                ToggleButton(
                    checked = picked == i,
                    onCheckedChange = { picked = i },
                    modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
                    shapes = connectedShapes(i, 3),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                ) { Text(Sample.tabs[i], maxLines = 1) }
            }
        }
    }
    specimen("connectedButtonCheckedShape") {
        var on by remember { mutableIntStateOf(5) }
        ConnectedRow {
            Marks.take(4).forEachIndexed { i, mark ->
                val checked = on shr i and 1 == 1
                FilledTonalToggleButton(
                    checked = checked,
                    onCheckedChange = { on = on xor (1 shl i) },
                    modifier = Modifier.weight(1f).height(ButtonDefaults.MediumContainerHeight),
                    shapes = connectedShapes(i, 4),
                    contentPadding = PaddingValues(0.dp),
                ) { Sym(if (checked) mark.fill else mark.icon, description = mark.label) }
            }
        }
    }
    specimen("connectedLeadingButtonShape", "connectedTrailingButtonShape") {
        var picked by remember { mutableIntStateOf(0) }
        ConnectedRow {
            Marks.take(2).forEachIndexed { i, mark ->
                val checked = picked == i
                ToggleButton(
                    checked = checked,
                    onCheckedChange = { picked = i },
                    modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
                    icon = { Sym(if (checked) mark.fill else mark.icon) },
                    shapes = connectedShapes(i, 2),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                ) { Text(mark.label, maxLines = 1) }
            }
        }
    }
    specimen("ConnectedSpaceBetween", "size") {
        Stack { Heights.forEach { ConnectedWays(it) } }
    }
    specimen("ToggleButtonShapes", "OutlinedToggleButton", "ElevatedToggleButton") {
        Stack {
            repeat(2) { kind ->
                var on by remember { mutableIntStateOf(2) }
                ConnectedRow {
                    repeat(3) { i ->
                        val checked = on shr i and 1 == 1
                        val change: (Boolean) -> Unit = { on = on xor (1 shl i) }
                        val label: @Composable RowScope.() -> Unit = { Text(Sample.filters[i], maxLines = 1) }
                        val padding = PaddingValues(horizontal = 8.dp)
                        if (kind == 0) {
                            OutlinedToggleButton(checked, change, Modifier.weight(1f), shapes = connectedShapes(i, 3), contentPadding = padding, content = label)
                        } else {
                            ElevatedToggleButton(checked, change, Modifier.weight(1f), shapes = connectedShapes(i, 3), contentPadding = padding, content = label)
                        }
                    }
                }
            }
        }
    }
}

private val Segmented = element(
    name = "Segmented button",
    icon = R.drawable.sym_splitscreen_left,
    keywords = "single multi choice",
    tile = {
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            Ways.take(3).forEachIndexed { i, way ->
                SegmentedButton(
                    selected = beat % 3 == i, onClick = {}, shape = SegmentedButtonDefaults.itemShape(i, 3),
                    contentPadding = PaddingValues(0.dp), icon = {},
                ) { Sym(way.icon) }
            }
        }
    },
) {
    val padding = PaddingValues(horizontal = 6.dp)
    specimen("SingleChoiceSegmentedButtonRow", "SegmentedButton") {
        Stack {
            var picked by remember { mutableIntStateOf(0) }
            SingleChoiceSegmentedButtonRow(Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
                repeat(3) { i ->
                    SegmentedButton(picked == i, { picked = i }, SegmentedButtonDefaults.itemShape(i, 3), contentPadding = padding) {
                        Text(Sample.tabs[i], maxLines = 1)
                    }
                }
            }
            SingleChoiceSegmentedButtonRow(Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
                repeat(3) { i ->
                    SegmentedButton(i == 1, {}, SegmentedButtonDefaults.itemShape(i, 3), enabled = false, contentPadding = padding) {
                        Text(Sample.tabs[i], maxLines = 1)
                    }
                }
            }
        }
    }
    specimen("MultiChoiceSegmentedButtonRow") {
        var on by remember { mutableIntStateOf(3) }
        MultiChoiceSegmentedButtonRow(Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
            repeat(3) { i ->
                SegmentedButton(
                    on shr i and 1 == 1, { on = on xor (1 shl i) }, SegmentedButtonDefaults.itemShape(i, 3), contentPadding = padding,
                ) { Text(Sample.filters[i], maxLines = 1) }
            }
        }
    }
    specimen("SegmentedButtonDefaults.Icon", "ActiveIcon") {
        var on by remember { mutableIntStateOf(4) }
        MultiChoiceSegmentedButtonRow(Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
            Marks.take(4).forEachIndexed { i, mark ->
                val checked = on shr i and 1 == 1
                SegmentedButton(
                    checked, { on = on xor (1 shl i) }, SegmentedButtonDefaults.itemShape(i, 4),
                    contentPadding = PaddingValues(0.dp),
                    icon = {},
                ) {
                    SegmentedButtonDefaults.Icon(checked, { Sym(mark.fill, description = mark.label) }) {
                        Sym(mark.icon, description = mark.label)
                    }
                }
            }
        }
    }
    specimen("SegmentedButtonDefaults.colors", "itemShape") {
        val c = MaterialTheme.colorScheme
        var picked by remember { mutableIntStateOf(2) }
        SingleChoiceSegmentedButtonRow(Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
            Ways.forEachIndexed { i, way ->
                SegmentedButton(
                    selected = picked == i,
                    onClick = { picked = i },
                    shape = SegmentedButtonDefaults.itemShape(i, Ways.size, RoundedCornerShape(12.dp)),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = c.primary, activeContentColor = c.onPrimary, activeBorderColor = c.primary,
                        inactiveBorderColor = c.primary, inactiveContentColor = c.primary,
                    ),
                    contentPadding = PaddingValues(0.dp),
                    icon = {},
                ) { Sym(if (picked == i) way.fill else way.icon, description = way.label) }
            }
        }
    }
}

private enum class Kind { Filled, Tonal, Elevated, Outlined }

/** A split button whose menu decides what its leading part does. */
@Composable
private fun Split(
    kind: Kind,
    height: Dp = SplitButtonDefaults.SmallContainerHeight,
    first: Int = 0,
    label: Boolean = true,
    enabled: Boolean = true,
    checked: Boolean? = null,
) {
    var open by remember { mutableStateOf(false) }
    var picked by remember { mutableIntStateOf(first) }
    val turned = checked ?: open
    val turn = animateFloatAsState(if (turned) 180f else 0f, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "turn")
    val act = Acts[picked]
    val change: (Boolean) -> Unit = { open = it }
    val leading: @Composable RowScope.() -> Unit = {
        Sym(act.fill, Modifier.size(SplitButtonDefaults.leadingButtonIconSizeFor(height)), act.label.takeIf { !label })
        if (label) {
            Spacer(Modifier.width(ButtonDefaults.iconSpacingFor(height)))
            Text(act.label, style = ButtonDefaults.textStyleFor(height), maxLines = 1)
        }
    }
    val trailing: @Composable RowScope.() -> Unit = {
        Sym(
            R.drawable.sym_keyboard_arrow_down,
            Modifier.size(SplitButtonDefaults.trailingButtonIconSizeFor(height)).graphicsLayer { rotationZ = turn.value },
            "More",
        )
    }
    val tall = Modifier.height(height)
    val start = SplitButtonDefaults.leadingButtonShapesFor(height)
    val end = SplitButtonDefaults.trailingButtonShapesFor(height)
    val startPadding = SplitButtonDefaults.leadingButtonContentPaddingFor(height)
    val endPadding = SplitButtonDefaults.trailingButtonContentPaddingFor(height)
    Box {
        SplitButtonLayout(
            leadingButton = {
                when (kind) {
                    Kind.Filled -> SplitButtonDefaults.LeadingButton({}, tall, enabled, start, contentPadding = startPadding, content = leading)
                    Kind.Tonal -> SplitButtonDefaults.TonalLeadingButton({}, tall, enabled, start, contentPadding = startPadding, content = leading)
                    Kind.Elevated -> SplitButtonDefaults.ElevatedLeadingButton({}, tall, enabled, start, contentPadding = startPadding, content = leading)
                    Kind.Outlined -> SplitButtonDefaults.OutlinedLeadingButton({}, tall, enabled, start, contentPadding = startPadding, content = leading)
                }
            },
            trailingButton = {
                when (kind) {
                    Kind.Filled -> SplitButtonDefaults.TrailingButton(turned, change, tall, enabled, end, contentPadding = endPadding, content = trailing)
                    Kind.Tonal -> SplitButtonDefaults.TonalTrailingButton(turned, change, tall, enabled, end, contentPadding = endPadding, content = trailing)
                    Kind.Elevated -> SplitButtonDefaults.ElevatedTrailingButton(turned, change, tall, enabled, end, contentPadding = endPadding, content = trailing)
                    Kind.Outlined -> SplitButtonDefaults.OutlinedTrailingButton(turned, change, tall, enabled, end, contentPadding = endPadding, content = trailing)
                }
            },
        )
        DropdownMenuPopup(open, { open = false }) {
            DropdownMenuGroup(MenuDefaults.groupShapes()) {
                Acts.take(4).forEachIndexed { i, choice ->
                    SelectableDropdownMenuItem(
                        selected = i == picked,
                        onClick = { picked = i; open = false },
                        text = { Text(choice.label) },
                        shapes = MenuDefaults.itemShape(i, 4),
                        leadingIcon = { Sym(choice.icon) },
                        selectedLeadingIcon = { Sym(choice.fill) },
                    )
                }
            }
        }
    }
}

private val SplitButtons = element(
    name = "Split button",
    icon = R.drawable.sym_arrow_drop_down_circle,
    keywords = "menu dropdown",
    tile = { Split(Kind.Filled, SplitButtonDefaults.MediumContainerHeight, first = 2, label = false, checked = on) },
) {
    specimen("SplitButtonLayout", "SplitButtonDefaults.LeadingButton", "SplitButtonDefaults.TrailingButton") {
        Flow { Split(Kind.Filled); Split(Kind.Filled, enabled = false) }
    }
    specimen("SplitButtonDefaults.TonalLeadingButton", "TonalTrailingButton") { Split(Kind.Tonal, first = 1) }
    specimen("SplitButtonDefaults.ElevatedLeadingButton", "ElevatedTrailingButton") { Split(Kind.Elevated, first = 2) }
    specimen("SplitButtonDefaults.OutlinedLeadingButton", "OutlinedTrailingButton") { Split(Kind.Outlined, first = 3) }
    specimen("SplitButtonDefaults.leadingButtonShapesFor", "trailingButtonShapesFor", "ExtraSmall", "Medium", "Large", "ExtraLarge") {
        Stack {
            Split(Kind.Filled, SplitButtonDefaults.ExtraSmallContainerHeight, first = 1)
            Split(Kind.Tonal, SplitButtonDefaults.SmallContainerHeight, first = 1)
            Split(Kind.Filled, SplitButtonDefaults.MediumContainerHeight, first = 1)
            // The two largest are wider than a narrow page.
            Box(Modifier.horizontalScroll(rememberScrollState())) { Split(Kind.Tonal, SplitButtonDefaults.LargeContainerHeight, first = 2) }
            Box(Modifier.horizontalScroll(rememberScrollState())) {
                Split(Kind.Filled, SplitButtonDefaults.ExtraLargeContainerHeight, first = 2, label = false)
            }
        }
    }
}

val GroupElements = listOf(ButtonGroups, ConnectedGroups, Segmented, SplitButtons)

// Icon buttons

private class IconSize(
    val box: (IconButtonWidthOption) -> DpSize,
    val icon: Dp,
    val round: Shape,
    val square: Shape,
    val pressed: Shape,
    val checkedRound: Shape,
    val checkedSquare: Shape,
)

private val IconSizes: List<IconSize>
    @Composable get() = with(IconButtonDefaults) {
        listOf(
            IconSize(
                { extraSmallContainerSize(it) }, extraSmallIconSize, extraSmallRoundShape, extraSmallSquareShape,
                extraSmallPressedShape, extraSmallSelectedRoundShape, extraSmallSelectedSquareShape,
            ),
            IconSize(
                { smallContainerSize(it) }, smallIconSize, smallRoundShape, smallSquareShape,
                smallPressedShape, smallSelectedRoundShape, smallSelectedSquareShape,
            ),
            IconSize(
                { mediumContainerSize(it) }, mediumIconSize, mediumRoundShape, mediumSquareShape,
                mediumPressedShape, mediumSelectedRoundShape, mediumSelectedSquareShape,
            ),
            IconSize(
                { largeContainerSize(it) }, largeIconSize, largeRoundShape, largeSquareShape,
                largePressedShape, largeSelectedRoundShape, largeSelectedSquareShape,
            ),
            IconSize(
                { extraLargeContainerSize(it) }, extraLargeIconSize, extraLargeRoundShape, extraLargeSquareShape,
                extraLargePressedShape, extraLargeSelectedRoundShape, extraLargeSelectedSquareShape,
            ),
        )
    }

private val Widths = listOf(IconButtonWidthOption.Narrow, IconButtonWidthOption.Uniform, IconButtonWidthOption.Wide)

/** Every width of one size, round and filled above, square and tonal below. */
@Composable
private fun SizeStage(size: IconSize) = Stack {
    Flow {
        Widths.forEach { width ->
            FilledIconButton(
                {}, IconButtonDefaults.shapes(size.round, size.pressed),
                Modifier.minimumInteractiveComponentSize().size(size.box(width)),
            ) { Sym(R.drawable.sym_edit, Modifier.size(size.icon), "Edit") }
        }
    }
    Flow {
        Widths.forEach { width ->
            FilledTonalIconButton(
                {}, IconButtonDefaults.shapes(size.square, size.pressed),
                Modifier.minimumInteractiveComponentSize().size(size.box(width)),
            ) { Sym(R.drawable.sym_photo_camera, Modifier.size(size.icon), "Camera") }
        }
    }
}

@Composable
private fun squareShapes() = IconButtonDefaults.shapes(IconButtonDefaults.smallSquareShape, IconButtonDefaults.smallPressedShape)

private val IconButtons = element(
    name = "Icon button",
    icon = R.drawable.sym_radio_button_checked,
    keywords = "standard filled tonal outlined narrow wide",
    tile = {
        val sources = remember { List(2) { MutableInteractionSource() } }
        sources.forEachIndexed { i, source -> Presses(source, beat, beat % 2 == i) }
        val size = IconSizes[2]
        val shapes = IconButtonDefaults.shapes(size.round, size.pressed)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledIconButton({}, shapes, Modifier.size(size.box(IconButtonWidthOption.Uniform)), interactionSource = sources[0]) {
                Sym(R.drawable.sym_edit, Modifier.size(size.icon))
            }
            FilledTonalIconButton({}, shapes, Modifier.size(size.box(IconButtonWidthOption.Uniform)), interactionSource = sources[1]) {
                Sym(R.drawable.sym_photo_camera, Modifier.size(size.icon))
            }
        }
    },
) {
    specimen("IconButton", "iconButtonVibrantColors") {
        Flow {
            IconButton({}, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_search, description = "Search") }
            IconButton({}, IconButtonDefaults.shapes(), colors = IconButtonDefaults.iconButtonVibrantColors()) { Sym(R.drawable.sym_mic, description = "Voice") }
            IconButton({}, IconButtonDefaults.shapes(), enabled = false) { Sym(R.drawable.sym_search, description = "Search") }
        }
    }
    specimen("FilledIconButton") {
        Flow {
            FilledIconButton({}, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_edit, description = "Edit") }
            FilledIconButton({}, squareShapes()) { Sym(R.drawable.sym_edit, description = "Edit") }
            FilledIconButton({}, IconButtonDefaults.shapes(), enabled = false) { Sym(R.drawable.sym_edit, description = "Edit") }
        }
    }
    specimen("FilledTonalIconButton") {
        Flow {
            FilledTonalIconButton({}, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_photo_camera, description = "Camera") }
            FilledTonalIconButton({}, squareShapes()) { Sym(R.drawable.sym_photo_camera, description = "Camera") }
            FilledTonalIconButton({}, IconButtonDefaults.shapes(), enabled = false) { Sym(R.drawable.sym_photo_camera, description = "Camera") }
        }
    }
    specimen("OutlinedIconButton", "outlinedIconButtonVibrantColors") {
        Flow {
            OutlinedIconButton({}, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_share, description = "Share") }
            OutlinedIconButton(
                {}, squareShapes(),
                colors = IconButtonDefaults.outlinedIconButtonVibrantColors(), border = IconButtonDefaults.outlinedIconButtonVibrantBorder(true),
            ) { Sym(R.drawable.sym_share, description = "Share") }
            OutlinedIconButton({}, IconButtonDefaults.shapes(), enabled = false) { Sym(R.drawable.sym_share, description = "Share") }
        }
    }
    specimen("extraSmallContainerSize", "IconButtonWidthOption", "Narrow", "Uniform", "Wide") { SizeStage(IconSizes[0]) }
    specimen("smallContainerSize", "IconButtonWidthOption") { SizeStage(IconSizes[1]) }
    specimen("mediumContainerSize", "IconButtonWidthOption") { SizeStage(IconSizes[2]) }
    specimen("largeContainerSize", "IconButtonWidthOption") { SizeStage(IconSizes[3]) }
    specimen("extraLargeContainerSize", "IconButtonWidthOption") { SizeStage(IconSizes[4]) }
    specimen("IconButtonDefaults.shapes", "IconButtonShapes") {
        val round = CornerSize(50)
        val tight = CornerSize(8.dp)
        val leaf = RoundedCornerShape(round, tight, round, tight)
        val otherLeaf = RoundedCornerShape(tight, round, tight, round)
        val drop = RoundedCornerShape(round, round, tight, round)
        val otherDrop = RoundedCornerShape(tight, round, round, round)
        val size = Modifier.size(80.dp)
        Flow {
            FilledIconButton({}, IconButtonDefaults.shapes(leaf, otherLeaf), size) { Sym(R.drawable.sym_potted_plant, Modifier.size(32.dp), "Plant") }
            FilledTonalIconButton({}, IconButtonDefaults.shapes(drop, otherDrop), size) { Sym(R.drawable.sym_location_on, Modifier.size(32.dp), "Place") }
            OutlinedIconButton({}, IconButtonDefaults.shapes(RoundedCornerShape(12.dp), CircleShape), size) { Sym(R.drawable.sym_mic, Modifier.size(32.dp), "Voice") }
        }
    }
}

@Composable
private fun squareToggleShapes() = with(IconButtonDefaults) {
    toggleableShapes(smallSquareShape, smallPressedShape, smallSelectedSquareShape)
}

/** The three states of one kind of toggle: round, square and disabled. */
@Composable
private fun ToggleTrio(toggle: @Composable (Boolean, (Boolean) -> Unit, IconToggleButtonShapes, Boolean, Act) -> Unit) = Flow {
    repeat(4) { i ->
        var on by remember { mutableStateOf(i % 2 == 0) }
        toggle(on, { on = it }, if (i == 1 || i == 2) squareToggleShapes() else IconButtonDefaults.toggleableShapes(), i < 3, Marks[i])
    }
}

private val IconToggles = element(
    name = "Icon toggle button",
    icon = R.drawable.sym_favorite,
    keywords = "like bookmark checked",
    tile = {
        val size = IconSizes[2]
        val shapes = IconButtonDefaults.toggleableShapes(size.round, size.pressed, size.checkedRound)
        val box = Modifier.size(size.box(IconButtonWidthOption.Uniform))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledIconToggleButton(on, {}, shapes, box) { Sym(if (on) Marks[0].fill else Marks[0].icon, Modifier.size(size.icon)) }
            FilledTonalIconToggleButton(!on, {}, shapes, box) { Sym(if (!on) Marks[2].fill else Marks[2].icon, Modifier.size(size.icon)) }
        }
    },
) {
    specimen("IconToggleButton", "iconToggleButtonVibrantColors") {
        ToggleTrio { on, change, shapes, enabled, mark ->
            IconToggleButton(on, change, shapes, enabled = enabled) { Sym(if (on) mark.fill else mark.icon, description = mark.label) }
        }
    }
    specimen("FilledIconToggleButton") {
        ToggleTrio { on, change, shapes, enabled, mark ->
            FilledIconToggleButton(on, change, shapes, enabled = enabled) { Sym(if (on) mark.fill else mark.icon, description = mark.label) }
        }
    }
    specimen("FilledTonalIconToggleButton") {
        ToggleTrio { on, change, shapes, enabled, mark ->
            FilledTonalIconToggleButton(on, change, shapes, enabled = enabled) { Sym(if (on) mark.fill else mark.icon, description = mark.label) }
        }
    }
    specimen("OutlinedIconToggleButton", "outlinedIconToggleButtonVibrantColors") {
        ToggleTrio { on, change, shapes, enabled, mark ->
            OutlinedIconToggleButton(on, change, shapes, enabled = enabled) { Sym(if (on) mark.fill else mark.icon, description = mark.label) }
        }
    }
    specimen("IconButtonDefaults.toggleableShapes", "IconToggleButtonShapes", "size") {
        Stack {
            IconSizes.forEachIndexed { i, size ->
                Flow {
                    var round by remember { mutableStateOf(i % 2 == 0) }
                    var square by remember { mutableStateOf(i % 2 == 1) }
                    val box = Modifier.minimumInteractiveComponentSize().size(size.box(IconButtonWidthOption.Narrow))
                    val mark = Marks[i]
                    FilledIconToggleButton(
                        round, { round = it }, IconButtonDefaults.toggleableShapes(size.round, size.pressed, size.checkedRound), box,
                    ) { Sym(if (round) mark.fill else mark.icon, Modifier.size(size.icon), mark.label) }
                    FilledTonalIconToggleButton(
                        square, { square = it }, IconButtonDefaults.toggleableShapes(size.square, size.pressed, size.checkedSquare), box,
                    ) { Sym(if (square) mark.fill else mark.icon, Modifier.size(size.icon), mark.label) }
                }
            }
        }
    }
}

val IconButtonElements = listOf(IconButtons, IconToggles)

// Floating action buttons

private val Fabs = element(
    name = "FAB",
    icon = R.drawable.sym_add_box,
    keywords = "floating action button small medium large",
    tile = {
        val c = MaterialTheme.colorScheme
        val color by animateColorAsState(if (on) c.tertiaryContainer else c.primaryContainer, MaterialTheme.motionScheme.slowEffectsSpec(), label = "color")
        val content by animateColorAsState(if (on) c.onTertiaryContainer else c.onPrimaryContainer, MaterialTheme.motionScheme.slowEffectsSpec(), label = "content")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom) {
            MediumFloatingActionButton({}, containerColor = color, contentColor = content) {
                Sym(R.drawable.sym_edit, Modifier.size(FloatingActionButtonDefaults.MediumIconSize))
            }
            SmallFloatingActionButton({}, Modifier.animateFloatingActionButton(on, Alignment.BottomStart), containerColor = c.secondaryContainer) {
                Sym(R.drawable.sym_photo_camera)
            }
        }
    },
) {
    specimen("FloatingActionButton") { FloatingActionButton({}) { Sym(R.drawable.sym_edit, description = "Edit") } }
    specimen("SmallFloatingActionButton") { SmallFloatingActionButton({}) { Sym(R.drawable.sym_edit, description = "Edit") } }
    specimen("MediumFloatingActionButton") {
        MediumFloatingActionButton({}) { Sym(R.drawable.sym_edit, Modifier.size(FloatingActionButtonDefaults.MediumIconSize), "Edit") }
    }
    specimen("LargeFloatingActionButton") {
        LargeFloatingActionButton({}) { Sym(R.drawable.sym_edit, Modifier.size(FloatingActionButtonDefaults.LargeIconSize), "Edit") }
    }
    specimen("FloatingActionButtonDefaults.containerColor", "primaryContainer", "secondaryContainer", "tertiaryContainer", "primary", "secondary", "tertiary") {
        val c = MaterialTheme.colorScheme
        Flow(gap = 16.dp) {
            listOf(c.primaryContainer, c.secondaryContainer, c.tertiaryContainer, c.primary, c.secondary, c.tertiary).forEach {
                FloatingActionButton({}, containerColor = it) { Sym(R.drawable.sym_add, description = "Add") }
            }
            FloatingActionButton({}, containerColor = c.surfaceContainerHigh, contentColor = c.primary) { Sym(R.drawable.sym_add, description = "Add") }
        }
    }
    specimen("FloatingActionButtonDefaults.shape", "toShape") {
        val c = MaterialTheme.colorScheme
        Flow(gap = 16.dp) {
            FloatingActionButton({}, shape = CircleShape) { Sym(R.drawable.sym_add, description = "Add") }
            MediumFloatingActionButton({}, shape = MaterialShapes.Cookie9Sided.toShape(), containerColor = c.tertiaryContainer) {
                Sym(R.drawable.sym_photo_camera, Modifier.size(28.dp), "Camera")
            }
            MediumFloatingActionButton({}, shape = MaterialShapes.Clover4Leaf.toShape(), containerColor = c.secondaryContainer) {
                Sym(R.drawable.sym_music_note, Modifier.size(28.dp), "Music")
            }
        }
    }
    specimen("FloatingActionButtonDefaults.elevation", "loweredElevation", "bottomAppBarFabElevation") {
        Flow(gap = 24.dp) {
            listOf(
                FloatingActionButtonDefaults.elevation(), FloatingActionButtonDefaults.loweredElevation(),
                FloatingActionButtonDefaults.bottomAppBarFabElevation(),
            ).forEach { FloatingActionButton({}, elevation = it) { Sym(R.drawable.sym_add, description = "Add") } }
        }
    }
    specimen("animateFloatingActionButton") {
        var shown by remember { mutableStateOf(true) }
        Stack(gap = 24.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                FloatingActionButton({}, Modifier.animateFloatingActionButton(shown, Alignment.Center)) { Sym(R.drawable.sym_add, description = "Add") }
                MediumFloatingActionButton({}, Modifier.animateFloatingActionButton(shown, Alignment.BottomEnd)) {
                    Sym(R.drawable.sym_edit, Modifier.size(FloatingActionButtonDefaults.MediumIconSize), "Edit")
                }
            }
            Switch(shown, { shown = it })
        }
    }
    specimen("Modifier.animateFloatingActionButton", bleed = true) {
        MiniScreen {
            val list = rememberLazyListState()
            People(list)
            MediumFloatingActionButton(
                {},
                Modifier.align(Alignment.BottomEnd).padding(16.dp).animateFloatingActionButton(list.showsControls(), Alignment.BottomEnd),
            ) { Sym(R.drawable.sym_person_add, Modifier.size(FloatingActionButtonDefaults.MediumIconSize), "Add") }
        }
    }
}

private val ExtendedFabs = element(
    name = "Extended FAB",
    icon = R.drawable.sym_add_notes,
    keywords = "floating action button collapse expand",
    tile = {
        MediumExtendedFloatingActionButton(
            text = { Text(Sample.actions[6]) },
            icon = { Sym(R.drawable.sym_edit, Modifier.size(FloatingActionButtonDefaults.MediumIconSize)) },
            onClick = {},
            expanded = !on,
        )
    },
) {
    specimen("SmallExtendedFloatingActionButton") {
        var open by remember { mutableStateOf(true) }
        SmallExtendedFloatingActionButton(
            { Text(Sample.actions[11]) }, { Sym(R.drawable.sym_add, description = Sample.actions[11]) }, { open = !open }, expanded = open,
        )
    }
    specimen("MediumExtendedFloatingActionButton") {
        var open by remember { mutableStateOf(true) }
        MediumExtendedFloatingActionButton(
            { Text(Sample.actions[3]) },
            { Sym(R.drawable.sym_reply, Modifier.size(FloatingActionButtonDefaults.MediumIconSize), Sample.actions[3]) },
            { open = !open }, expanded = open, containerColor = MaterialTheme.colorScheme.secondaryContainer,
        )
    }
    specimen("LargeExtendedFloatingActionButton") {
        var open by remember { mutableStateOf(true) }
        LargeExtendedFloatingActionButton(
            { Text(Sample.actions[6]) },
            { Sym(R.drawable.sym_edit, Modifier.size(FloatingActionButtonDefaults.LargeIconSize), Sample.actions[6]) },
            { open = !open }, expanded = open, containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        )
    }
    specimen("ExtendedFloatingActionButton") {
        var open by remember { mutableStateOf(true) }
        Flow(gap = 16.dp) {
            ExtendedFloatingActionButton(
                { Text(Sample.actions[1]) }, { Sym(R.drawable.sym_share, description = Sample.actions[1]) }, { open = !open }, expanded = open,
                containerColor = MaterialTheme.colorScheme.primary,
            )
            ExtendedFloatingActionButton({}) { Text(Sample.actions[2]) }
        }
    }
    specimen("expanded", "lastScrolledForward", bleed = true) {
        MiniScreen {
            val list = rememberLazyListState()
            People(list)
            SmallExtendedFloatingActionButton(
                text = { Text(Sample.actions[11]) },
                icon = { Sym(R.drawable.sym_add_notes, description = Sample.actions[11]) },
                onClick = {},
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                expanded = list.showsControls(),
            )
        }
    }
}

/** A FAB with its menu. [open] and [onOpen] belong to the caller so a preview can drive it. */
@Composable
private fun FabMenu(
    open: Boolean,
    onOpen: (Boolean) -> Unit,
    size: Int,
    modifier: Modifier = Modifier,
    side: Alignment.Horizontal = Alignment.End,
    count: Int = 5,
    container: Color = MaterialTheme.colorScheme.primaryContainer,
    strong: Color = MaterialTheme.colorScheme.primary,
) {
    val fab = ToggleFloatingActionButtonDefaults
    FloatingActionButtonMenu(
        expanded = open,
        horizontalAlignment = side,
        modifier = modifier,
        button = {
            ToggleFloatingActionButton(
                checked = open,
                onCheckedChange = onOpen,
                containerColor = fab.containerColor(container, strong),
                contentAlignment = when (side) {
                    Alignment.Start -> Alignment.TopStart
                    Alignment.CenterHorizontally -> Alignment.TopCenter
                    else -> Alignment.TopEnd
                },
                containerSize = when (size) { 0 -> fab.containerSize(); 1 -> fab.containerSizeMedium(); else -> fab.containerSizeLarge() },
                containerCornerRadius = when (size) {
                    0 -> fab.containerCornerRadius(); 1 -> fab.containerCornerRadiusMedium(); else -> fab.containerCornerRadiusLarge()
                },
            ) {
                val close by remember(this) { derivedStateOf { checkedProgress > 0.5f } }
                Sym(
                    if (close) R.drawable.sym_close else R.drawable.sym_add,
                    with(fab) {
                        Modifier.animateIcon(
                            { checkedProgress }, iconColor(contentColorFor(container), contentColorFor(strong)),
                            when (size) { 0 -> iconSize(); 1 -> iconSizeMedium(); else -> iconSizeLarge() },
                        )
                    },
                    if (close) "Close" else "Add",
                )
            }
        },
    ) {
        Acts.take(count).forEach { act ->
            FloatingActionButtonMenuItem(
                { onOpen(false) }, { Text(act.label) }, { Sym(act.icon) },
                containerColor = container,
            )
        }
    }
}

@Composable
private fun FabMenuScreen(size: Int, side: Alignment.Horizontal, place: Alignment, container: Color, strong: Color) = MiniScreen(480.dp) {
    var open by remember { mutableStateOf(false) }
    BackHandler(open) { open = false }
    People()
    FabMenu(open, { open = it }, size, Modifier.align(place), side, container = container, strong = strong)
}

private val FabMenus = element(
    name = "FAB menu",
    icon = R.drawable.sym_menu_open,
    keywords = "floating action button speed dial",
    tile = {
        // Small enough for the whole menu to fit, unfolded.
        Box(
            Modifier.graphicsLayer { scaleX = 0.44f; scaleY = 0.44f }.requiredSize(280.dp, 288.dp),
            contentAlignment = Alignment.BottomEnd,
        ) { FabMenu(on, {}, 0, count = 3) }
    },
) {
    specimen("FloatingActionButtonMenu", "FloatingActionButtonMenuItem", "ToggleFloatingActionButton", bleed = true) {
        val c = MaterialTheme.colorScheme
        FabMenuScreen(0, Alignment.End, Alignment.BottomEnd, c.primaryContainer, c.primary)
    }
    specimen("containerSizeMedium", "iconSizeMedium", "containerCornerRadiusMedium", bleed = true) {
        val c = MaterialTheme.colorScheme
        FabMenuScreen(1, Alignment.CenterHorizontally, Alignment.BottomCenter, c.tertiaryContainer, c.tertiary)
    }
    specimen("containerSizeLarge", "iconSizeLarge", "containerCornerRadiusLarge", bleed = true) {
        val c = MaterialTheme.colorScheme
        FabMenuScreen(2, Alignment.Start, Alignment.BottomStart, c.secondaryContainer, c.secondary)
    }
}

// Floating toolbars

/** A toggle for a toolbar, quiet until it is on. */
@Composable
private fun BarToggle(act: Act, on: Boolean, vibrant: Boolean, onChange: (Boolean) -> Unit) {
    val c = MaterialTheme.colorScheme
    FilledIconToggleButton(
        checked = on,
        onCheckedChange = onChange,
        shapes = IconButtonDefaults.toggleableShapes(),
        colors = IconButtonDefaults.filledIconToggleButtonColors(
            containerColor = Color.Transparent,
            contentColor = LocalContentColor.current,
            checkedContainerColor = if (vibrant) c.surfaceContainer else c.secondaryContainer,
            checkedContentColor = if (vibrant) c.onSurface else c.onSecondaryContainer,
        ),
    ) { Sym(if (on) act.fill else act.icon, description = act.label) }
}

@Composable
private fun BarMarks(vibrant: Boolean, count: Int = 3) {
    var on by remember { mutableIntStateOf(1) }
    repeat(count) { i -> BarToggle(Marks[i], on shr i and 1 == 1, vibrant) { on = on xor (1 shl i) } }
}

@Composable
private fun BarMark(i: Int, vibrant: Boolean) {
    var on by remember { mutableStateOf(false) }
    BarToggle(Marks[i], on, vibrant) { on = it }
}

@Composable
private fun barColors(vibrant: Boolean) =
    if (vibrant) FloatingToolbarDefaults.vibrantFloatingToolbarColors() else FloatingToolbarDefaults.standardFloatingToolbarColors()

@Composable
private fun BarFab(vibrant: Boolean, icon: Int, description: String, onClick: () -> Unit) {
    if (vibrant) FloatingToolbarDefaults.VibrantFloatingActionButton(onClick) { Sym(icon, description = description) }
    else FloatingToolbarDefaults.StandardFloatingActionButton(onClick) { Sym(icon, description = description) }
}

/** The button in the middle of a bar that folds its ends in and out. */
@Composable
private fun Unfolder(open: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val turn = animateFloatAsState(if (open) 45f else 0f, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "turn")
    FilledIconButton(onClick, IconButtonDefaults.shapes(), modifier) {
        Sym(R.drawable.sym_add, Modifier.graphicsLayer { rotationZ = turn.value }, if (open) "Collapse" else "Expand")
    }
}

/** A line of text and the toolbar that styles it. */
@Composable
private fun BoxScope.Writing() {
    var bold by remember { mutableStateOf(true) }
    var italic by remember { mutableStateOf(false) }
    var underline by remember { mutableStateOf(false) }
    var line by remember { mutableIntStateOf(0) }
    Text(
        Sample.pangrams[line],
        Modifier.align(Alignment.TopCenter).padding(horizontal = 24.dp).padding(top = 40.dp),
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
        textDecoration = if (underline) TextDecoration.Underline else null,
        textAlign = TextAlign.Center,
    )
    HorizontalFloatingToolbar(
        expanded = true,
        floatingActionButton = { BarFab(true, R.drawable.sym_refresh, "Next") { line = (line + 1) % Sample.pangrams.size } },
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
        colors = barColors(true),
    ) {
        BarToggle(Act("Bold", R.drawable.sym_format_bold), bold, true) { bold = it }
        BarToggle(Act("Italic", R.drawable.sym_format_italic), italic, true) { italic = it }
        BarToggle(Act("Underline", R.drawable.sym_format_underlined), underline, true) { underline = it }
    }
}

private val Toolbars = element(
    name = "Floating toolbar",
    icon = R.drawable.sym_toolbar,
    wide = true,
    keywords = "horizontal vertical vibrant dock",
    tile = {
        HorizontalFloatingToolbar(
            expanded = beat % 4 != 3,
            floatingActionButton = { BarFab(true, R.drawable.sym_add, "Add") {} },
            colors = barColors(true),
        ) { repeat(4) { i -> BarToggle(Marks[i], beat % 4 == i, true) {} } }
    },
) {
    specimen("HorizontalFloatingToolbar", bleed = true) { MiniScreen(260.dp) { Writing() } }
    specimen("leadingContent", "trailingContent", "standardFloatingToolbarColors", "vibrantFloatingToolbarColors") {
        Stack {
            listOf(false, true).forEach { vibrant ->
                var open by remember { mutableStateOf(true) }
                HorizontalFloatingToolbar(
                    expanded = open,
                    colors = barColors(vibrant),
                    leadingContent = { BarMark(0, vibrant) },
                    trailingContent = { BarMark(1, vibrant); BarMark(2, vibrant) },
                    expandedShadowElevation = 3.dp,
                    collapsedShadowElevation = 3.dp,
                ) { Unfolder(open, Modifier.width(64.dp)) { open = !open } }
            }
        }
    }
    specimen("StandardFloatingActionButton", "VibrantFloatingActionButton", "FloatingToolbarHorizontalFabPosition") {
        Stack {
            listOf(false, true).forEach { vibrant ->
                var open by remember { mutableStateOf(true) }
                HorizontalFloatingToolbar(
                    expanded = open,
                    floatingActionButton = { BarFab(vibrant, if (open) R.drawable.sym_close else R.drawable.sym_edit, if (open) "Collapse" else "Expand") { open = !open } },
                    colors = barColors(vibrant),
                    floatingActionButtonPosition = if (vibrant) FloatingToolbarHorizontalFabPosition.Start else FloatingToolbarHorizontalFabPosition.End,
                ) { BarMarks(vibrant) }
            }
        }
    }
    specimen("VerticalFloatingToolbar", "FloatingToolbarVerticalFabPosition") {
        Row(
            Modifier.height(272.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            var plain by remember { mutableStateOf(true) }
            VerticalFloatingToolbar(
                expanded = plain,
                leadingContent = { BarMark(0, false) },
                trailingContent = { BarMark(1, false); BarMark(2, false) },
                expandedShadowElevation = 3.dp,
                collapsedShadowElevation = 3.dp,
            ) { Unfolder(plain, Modifier.height(64.dp)) { plain = !plain } }
            listOf(false, true).forEach { vibrant ->
                var open by remember { mutableStateOf(true) }
                VerticalFloatingToolbar(
                    expanded = open,
                    floatingActionButton = { BarFab(vibrant, if (open) R.drawable.sym_close else R.drawable.sym_edit, if (open) "Collapse" else "Expand") { open = !open } },
                    colors = barColors(vibrant),
                    floatingActionButtonPosition = if (vibrant) FloatingToolbarVerticalFabPosition.Top else FloatingToolbarVerticalFabPosition.Bottom,
                ) { BarMarks(vibrant) }
            }
        }
    }
    specimen("FloatingToolbarDefaults.exitAlwaysScrollBehavior", "FloatingToolbarExitDirection", "ScreenOffset", bleed = true) {
        val behavior = FloatingToolbarDefaults.exitAlwaysScrollBehavior(FloatingToolbarExitDirection.Bottom)
        MiniScreen(modifier = Modifier.nestedScroll(behavior)) {
            People()
            HorizontalFloatingToolbar(
                expanded = true,
                modifier = Modifier.align(Alignment.BottomCenter).offset(y = -FloatingToolbarDefaults.ScreenOffset),
                colors = barColors(true),
                scrollBehavior = behavior,
                expandedShadowElevation = 3.dp,
            ) { BarMarks(true, 4) }
        }
    }
    specimen("Modifier.floatingToolbarVerticalNestedScroll", bleed = true) {
        var open by remember { mutableStateOf(true) }
        val follow = with(FloatingToolbarDefaults) {
            Modifier.floatingToolbarVerticalNestedScroll(open, onExpand = { open = true }, onCollapse = { open = false })
        }
        MiniScreen(modifier = follow) {
            People()
            VerticalFloatingToolbar(
                expanded = open,
                floatingActionButton = { BarFab(false, if (open) R.drawable.sym_close else R.drawable.sym_edit, if (open) "Collapse" else "Expand") { open = !open } },
                modifier = Modifier.align(Alignment.BottomEnd).padding(FloatingToolbarDefaults.ScreenOffset),
            ) { BarMarks(false) }
        }
    }
}

val FabElements = listOf(Fabs, ExtendedFabs, FabMenus, Toolbars)
