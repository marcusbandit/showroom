package com.marcusrosado.showroom.elements

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateBounds
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollIndicatorState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.carousel.CarouselDefaults
import androidx.compose.material3.carousel.CarouselItemScope
import androidx.compose.material3.carousel.CarouselParallaxScrollEffectLayoutInfoProvider
import androidx.compose.material3.carousel.HorizontalCenteredHeroCarousel
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.HorizontalUncontainedCarousel
import androidx.compose.material3.carousel.carouselParallaxScrollEffect
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import com.marcusrosado.showroom.Ask
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.element
import com.marcusrosado.showroom.ui.BackButton
import com.marcusrosado.showroom.ui.Flow
import com.marcusrosado.showroom.ui.LocalNavBar
import com.marcusrosado.showroom.ui.MiniScreen
import com.marcusrosado.showroom.ui.PersonPhoto
import com.marcusrosado.showroom.ui.Stack
import com.marcusrosado.showroom.ui.keepsTouch
import com.marcusrosado.showroom.ui.Sym
import com.marcusrosado.showroom.ui.Tag
import com.marcusrosado.showroom.ui.quietClick
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
private fun Avatar(index: Int, size: Dp = 40.dp, shape: Shape = CircleShape) =
    PersonPhoto(index, Modifier.size(size).clip(shape), zoom = 0.75f)

private fun name(index: Int) = Sample.people[index.mod(Sample.people.size)].name
private fun note(index: Int) = Sample.people[index.mod(Sample.people.size)].note

/** Draws a whole piece of screen smaller, for tiles it would not fit in. */
@Composable
private fun Shrunk(width: Dp, height: Dp, by: Float, corner: Dp = 28.dp, content: @Composable BoxScope.() -> Unit) = Box(
    Modifier.requiredSize(width, height).graphicsLayer {
        scaleX = by
        scaleY = by
        shape = RoundedCornerShape(corner)
        clip = true
    },
    content = content,
)

/** Fills the background with [from] on its way to [to]. One path serves every frame. */
@Composable
private fun Modifier.blob(from: RoundedPolygon, to: RoundedPolygon, color: Color, progress: () -> Float): Modifier {
    val morph = remember(from, to) { Morph(from, to) }
    val path = remember { Path() }
    return drawBehind {
        morph.toPath(progress(), path)
        scale(size.width, size.height, Offset.Zero) { drawPath(path, color) }
    }
}

// Card

@Composable
private fun springyShape(touch: MutableInteractionSource, rest: Dp, pressed: Dp): Shape {
    val down by touch.collectIsPressedAsState()
    val corner by animateDpAsState(if (down) pressed else rest, MaterialTheme.motionScheme.fastSpatialSpec(), label = "corner")
    return RoundedCornerShape(corner.coerceAtLeast(0.dp))
}

@Composable
private fun Portrait(index: Int, liked: Boolean?) {
    val zoom by animateFloatAsState(if (liked == true) 0.7f else 0.3f, MaterialTheme.motionScheme.slowEffectsSpec(), label = "zoom")
    PersonPhoto(index, Modifier.fillMaxWidth().height(132.dp), zoom = zoom)
    Row(Modifier.padding(16.dp, 12.dp, 12.dp, 14.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
        Text(name(index), Modifier.weight(1f), style = MaterialTheme.typography.titleSmallEmphasized, maxLines = 2, minLines = 2, overflow = TextOverflow.Ellipsis)
        if (liked != null) Heart(liked)
    }
}

@Composable
private fun Heart(liked: Boolean) {
    val pop by animateFloatAsState(if (liked) 1.2f else 1f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "pop")
    val tint by animateColorAsState(
        if (liked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        MaterialTheme.motionScheme.fastEffectsSpec(), label = "tint",
    )
    Sym(
        if (liked) R.drawable.sym_favorite_fill else R.drawable.sym_favorite,
        Modifier.size(24.dp).graphicsLayer { scaleX = pop; scaleY = pop }, tint = tint,
    )
}

@Composable
private fun Duo(content: @Composable RowScope.() -> Unit) =
    Row(Modifier.widthIn(max = 480.dp).fillMaxWidth(), Arrangement.spacedBy(12.dp), content = content)

@Composable
private fun HeroCard(index: Int) {
    var following by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }
    val touch = remember { MutableInteractionSource() }
    var near by remember { mutableStateOf(false) }
    val zoom by animateFloatAsState(if (near) 0.6f else 0f, MaterialTheme.motionScheme.slowEffectsSpec(), label = "zoom")
    Card(
        onClick = { near = !near },
        modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
        shape = springyShape(touch, 32.dp, 56.dp),
        interactionSource = touch,
    ) {
        PersonPhoto(index, Modifier.fillMaxWidth().height(280.dp), zoom = zoom)
        Column(Modifier.padding(20.dp), Arrangement.spacedBy(4.dp)) {
            Text(name(index), style = MaterialTheme.typography.headlineSmallEmphasized)
            Text(note(index), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            Row(Modifier.padding(top = 12.dp), Arrangement.spacedBy(8.dp)) {
                ToggleButton(following, { following = it }, Modifier.weight(1f)) {
                    Sym(if (following) R.drawable.sym_check else R.drawable.sym_person_add, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (following) "Following" else "Follow", maxLines = 1)
                }
                FilledTonalIconToggleButton(saved, { saved = it }, shapes = IconButtonDefaults.toggleableShapes()) {
                    Sym(if (saved) R.drawable.sym_bookmark_fill else R.drawable.sym_bookmark, description = "Save")
                }
            }
        }
    }
}

private val Cards = element(
    name = "Card",
    icon = R.drawable.sym_cards,
    keywords = "container photo tile panel",
    tile = {
        val corner by animateDpAsState(if (on) 44.dp else 12.dp, MaterialTheme.motionScheme.slowSpatialSpec(), label = "corner")
        ElevatedCard(Modifier.size(132.dp, 108.dp), shape = RoundedCornerShape(corner.coerceAtLeast(0.dp))) {
            AnimatedContent(beat / 2, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "photo") {
                PersonPhoto(it, Modifier.fillMaxSize(), zoom = 0.4f)
            }
        }
    },
) {
    specimen("Card") { HeroCard(0) }
    extra("CardDefaults.cardColors", "Card") {
        val c = MaterialTheme.colorScheme
        Stack(gap = 12.dp) {
            listOf(c.primaryContainer, c.tertiaryContainer, c.secondaryContainer, c.surfaceContainerHighest).chunked(2).forEachIndexed { row, colors ->
                Duo {
                    colors.forEachIndexed { column, color ->
                        val i = row * 2 + column + 1
                        val touch = remember { MutableInteractionSource() }
                        var liked by remember { mutableStateOf(false) }
                        Card(
                            onClick = { liked = !liked },
                            modifier = Modifier.weight(1f),
                            shape = springyShape(touch, 20.dp, 44.dp),
                            colors = CardDefaults.cardColors(containerColor = color),
                            interactionSource = touch,
                        ) { Portrait(i, liked) }
                    }
                }
            }
        }
    }
    specimen("ElevatedCard", "CardDefaults.elevatedCardElevation") {
        Duo {
            ElevatedCard(Modifier.weight(1f)) { Portrait(5, null) }
            val touch = remember { MutableInteractionSource() }
            var liked by remember { mutableStateOf(false) }
            ElevatedCard(
                onClick = { liked = !liked },
                modifier = Modifier.weight(1f),
                shape = springyShape(touch, 12.dp, 40.dp),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp, pressedElevation = 12.dp),
                interactionSource = touch,
            ) { Portrait(6, liked) }
        }
    }
    specimen("OutlinedCard", "CardDefaults.outlinedCardBorder") {
        Duo {
            OutlinedCard(Modifier.weight(1f)) { Portrait(7, null) }
            val touch = remember { MutableInteractionSource() }
            var liked by remember { mutableStateOf(true) }
            val line by animateDpAsState(if (liked) 4.dp else 1.dp, MaterialTheme.motionScheme.fastSpatialSpec(), label = "line")
            val color by animateColorAsState(
                if (liked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                MaterialTheme.motionScheme.fastEffectsSpec(), label = "color",
            )
            OutlinedCard(
                onClick = { liked = !liked },
                modifier = Modifier.weight(1f),
                shape = springyShape(touch, 28.dp, 48.dp),
                border = BorderStroke(line.coerceAtLeast(1.dp), color),
                interactionSource = touch,
            ) { Portrait(8, liked) }
        }
    }
    extra("enabled", "Card", "ElevatedCard", "OutlinedCard") {
        Flow {
            val inside: @Composable ColumnScope.() -> Unit = { Box(Modifier.size(88.dp, 72.dp), Alignment.Center) { Sym(R.drawable.sym_lock) } }
            Card({}, enabled = false, content = inside)
            ElevatedCard({}, enabled = false, content = inside)
            OutlinedCard({}, enabled = false, content = inside)
        }
    }
}

// Carousel

/** A person as tall as the carousel. The name keeps to the visible edge and fades as the item gets narrow. */
@Composable
private fun CarouselItemScope.Slide(index: Int, height: Dp, shape: Shape, modifier: Modifier = Modifier, label: Boolean = true) {
    val ink = MaterialTheme.colorScheme.scrim
    val shade = remember(ink) { Brush.verticalGradient(0.5f to Color.Transparent, 1f to ink.copy(alpha = 0.72f)) }
    Box(Modifier.fillMaxWidth().height(height).maskClip(shape).then(modifier), contentAlignment = Alignment.BottomStart) {
        PersonPhoto(index, Modifier.fillMaxSize(), zoom = 0.25f, contentDescription = name(index))
        if (label) {
            Box(Modifier.fillMaxSize().drawBehind { drawRect(shade) })
            Column(
                Modifier.padding(20.dp).graphicsLayer {
                    val info = carouselItemDrawInfo
                    translationX = info.maskRect.left
                    val room = (info.maxSize - info.minSize).coerceAtLeast(1f)
                    alpha = (((info.size - info.minSize) / room - 0.5f) * 2f).coerceIn(0f, 1f)
                },
            ) {
                Text(name(index), color = MaterialTheme.colorScheme.primaryFixed, style = MaterialTheme.typography.titleLargeEmphasized, maxLines = 1, softWrap = false)
                Text(note(index), color = MaterialTheme.colorScheme.primaryFixedDim, style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
            }
        }
    }
}

private val CarouselPadding = PaddingValues(horizontal = 16.dp)

private val Carousels = element(
    name = "Carousel",
    icon = R.drawable.sym_view_carousel,
    wide = true,
    keywords = "gallery photos hero slider pager",
    tile = {
        val state = rememberCarouselState { 8 }
        LaunchedEffect(beat) { state.animateScrollToItem(beat % 8) }
        HorizontalMultiBrowseCarousel(
            state, preferredItemWidth = 156.dp, modifier = Modifier.fillMaxWidth(), itemSpacing = 6.dp,
            contentPadding = PaddingValues(horizontal = 14.dp),
        ) { i -> Slide(i, 120.dp, RoundedCornerShape(24.dp), label = false) }
    },
) {
    specimen("HorizontalMultiBrowseCarousel", "maskClip", bleed = true) {
        val state = rememberCarouselState { Sample.people.size }
        val scope = rememberCoroutineScope()
        HorizontalMultiBrowseCarousel(
            state, preferredItemWidth = 236.dp, modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
            itemSpacing = 8.dp, contentPadding = CarouselPadding,
        ) { i ->
            Slide(i, 340.dp, RoundedCornerShape(32.dp), Modifier.quietClick { scope.launch { state.animateScrollToItem(i) } })
        }
    }
    specimen("HorizontalCenteredHeroCarousel", bleed = true) {
        val state = rememberCarouselState(3) { Sample.people.size }
        val scope = rememberCoroutineScope()
        HorizontalCenteredHeroCarousel(
            state, modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
            itemSpacing = 8.dp, contentPadding = CarouselPadding,
        ) { i ->
            Slide(i, 420.dp, RoundedCornerShape(40.dp), Modifier.quietClick { scope.launch { state.animateScrollToItem(i) } })
        }
    }
    specimen("HorizontalUncontainedCarousel", "maskBorder", bleed = true) {
        val state = rememberCarouselState { Sample.people.size }
        val picked = remember { mutableStateListOf(1) }
        HorizontalUncontainedCarousel(
            state, itemWidth = 208.dp, modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
            itemSpacing = 8.dp, contentPadding = CarouselPadding,
        ) { i ->
            val shape = RoundedCornerShape(28.dp)
            val line by animateDpAsState(if (i in picked) 6.dp else 0.dp, MaterialTheme.motionScheme.fastSpatialSpec(), label = "line")
            val edge = line.coerceAtLeast(0.dp)
            Slide(
                i + 4, 300.dp, shape,
                Modifier.quietClick { if (!picked.remove(i)) picked.add(i) }
                    .then(if (edge > 0.5.dp) Modifier.maskBorder(BorderStroke(edge, MaterialTheme.colorScheme.primary), shape) else Modifier),
            )
        }
    }
    extra("CarouselDefaults.multiBrowseFlingBehavior", bleed = true) {
        val state = rememberCarouselState { Sample.people.size }
        HorizontalMultiBrowseCarousel(
            state, preferredItemWidth = 148.dp, modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
            itemSpacing = 6.dp, flingBehavior = CarouselDefaults.multiBrowseFlingBehavior(state),
            minSmallItemWidth = 48.dp, maxSmallItemWidth = 72.dp, contentPadding = CarouselPadding,
        ) { i -> Slide(i + 8, 200.dp, CircleShape, label = false) }
    }
    extra("carouselParallaxScrollEffect", bleed = true) {
        val state = rememberLazyListState()
        val info = remember(state) { CarouselParallaxScrollEffectLayoutInfoProvider(state) }
        LazyRow(
            Modifier.fillMaxWidth(), state,
            contentPadding = PaddingValues(16.dp, 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(Sample.people.size) { i ->
                PersonPhoto(
                    i + 2, Modifier.size(220.dp, 300.dp).carouselParallaxScrollEffect(i, info, RoundedCornerShape(28.dp)),
                    zoom = 0.2f, contentDescription = name(i + 2),
                )
            }
        }
    }
}

// List

/** A face that turns over to a check, the way a mail app shows a picked row. */
@Composable
private fun FlipAvatar(index: Int, picked: Boolean, size: Dp = 48.dp) {
    val turn by animateFloatAsState(if (picked) 180f else 0f, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "turn")
    val back by remember { derivedStateOf { turn > 90f } }
    Box(Modifier.size(size).graphicsLayer { rotationY = turn; cameraDistance = 12f * density }) {
        if (back) {
            Surface(Modifier.fillMaxSize().graphicsLayer { rotationY = 180f }, CircleShape, MaterialTheme.colorScheme.primary) {
                Box(contentAlignment = Alignment.Center) { Sym(R.drawable.sym_check) }
            }
        } else {
            Avatar(index, size)
        }
    }
}

@Composable
private fun PickList() {
    val picked = remember { mutableStateListOf<Int>() }
    val read = remember { mutableStateListOf(2, 3) }
    val feel = LocalHapticFeedback.current
    fun pick(i: Int) { if (!picked.remove(i)) picked.add(i) }
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Sample.mails.take(5).forEachIndexed { i, mail ->
            ListItem(
                selected = i in picked,
                onClick = { if (picked.isNotEmpty()) pick(i) else if (!read.remove(i)) read.add(i) },
                onLongClick = { feel.performHapticFeedback(HapticFeedbackType.LongPress); pick(i) },
                onLongClickLabel = "Select",
                leadingContent = { FlipAvatar(i, i in picked) },
                supportingContent = { Text(mail.snippet, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                trailingContent = {
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(mail.time)
                        AnimatedVisibility(i !in read, enter = scaleIn(), exit = scaleOut()) {
                            Badge(containerColor = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
            ) {
                Text(
                    mail.subject, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    style = if (i in read) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyLargeEmphasized,
                )
            }
        }
    }
}

@Composable
private fun OpeningList() {
    var open by remember { mutableIntStateOf(1) }
    Column(Modifier.widthIn(max = 520.dp), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        repeat(4) { i ->
            val isOpen = open == i
            val turn by animateFloatAsState(if (isOpen) 180f else 0f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "turn")
            SegmentedListItem(
                onClick = { open = if (isOpen) -1 else i },
                shapes = ListItemDefaults.segmentedShapes(i, 4),
                verticalAlignment = Alignment.Top,
                leadingContent = { Avatar(i + 9, 48.dp, MaterialTheme.shapes.large) },
                trailingContent = { Sym(R.drawable.sym_expand_more, Modifier.graphicsLayer { rotationZ = turn }) },
                supportingContent = {
                    Column {
                        Text(note(i + 9))
                        AnimatedVisibility(
                            isOpen,
                            enter = expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
                            exit = shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
                        ) {
                            Row(Modifier.padding(top = 12.dp), Arrangement.spacedBy(8.dp)) {
                                listOf(R.drawable.sym_call to "Call", R.drawable.sym_chat_bubble to "Message", R.drawable.sym_videocam to "Video").forEach { (icon, label) ->
                                    FilledTonalIconButton({}, shapes = IconButtonDefaults.shapes()) { Sym(icon, description = label) }
                                }
                            }
                        }
                    }
                },
            ) { Text(name(i + 9), style = MaterialTheme.typography.titleMedium) }
        }
    }
}

@Composable
private fun ReorderList(count: Int) {
    val order = remember { mutableStateListOf<Int>().apply { addAll(0 until count) } }
    var top by remember { mutableIntStateOf(-1) }
    Column(Modifier.widthIn(max = 520.dp), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        // Rows never change place in the column. Each is only drawn where its slot is, so nothing is rebuilt mid drag.
        repeat(count) { id -> ReorderRow(id, order, top == id) { top = id } }
    }
}

@Composable
private fun ReorderRow(id: Int, order: MutableList<Int>, onTop: Boolean, onGrab: () -> Unit) {
    val slot = order.indexOf(id)
    val at = remember { Animatable(id.toFloat()) }
    var held by remember { mutableStateOf(false) }
    var pitch by remember { mutableFloatStateOf(1f) }
    var done by remember { mutableStateOf(id == 1) }
    val touch = remember { MutableInteractionSource() }
    val scope = rememberCoroutineScope()
    val feel = LocalHapticFeedback.current
    val gap = with(LocalDensity.current) { ListItemDefaults.SegmentedGap.toPx() }
    val settle = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    LaunchedEffect(slot, held) { if (!held) at.animateTo(slot.toFloat(), settle) }

    fun moveTo(target: Int) {
        val from = order.indexOf(id)
        if (target == from || target !in order.indices) return
        order.add(target, order.removeAt(from))
        feel.performHapticFeedback(HapticFeedbackType.SegmentTick)
    }

    SegmentedListItem(
        checked = done,
        onCheckedChange = { done = it },
        shapes = ListItemDefaults.segmentedShapes(slot, order.size),
        modifier = Modifier.zIndex(if (onTop) 1f else 0f)
            .onSizeChanged { pitch = it.height + gap }
            .graphicsLayer { translationY = (at.value - id) * pitch },
        leadingContent = { Checkbox(done, null) },
        trailingContent = {
            Box(
                Modifier.size(48.dp)
                    .semantics {
                        contentDescription = "Reorder"
                        customActions = listOf(
                            CustomAccessibilityAction("Move up") { moveTo(order.indexOf(id) - 1); true },
                            CustomAccessibilityAction("Move down") { moveTo(order.indexOf(id) + 1); true },
                        )
                    }
                    .keepsTouch().pointerInput(id) {
                        var y = 0f
                        val drag = DragInteraction.Start()
                        fun drop() { held = false; scope.launch { touch.emit(DragInteraction.Stop(drag)) } }
                        detectVerticalDragGestures(
                            onDragStart = {
                                y = at.value
                                held = true
                                onGrab()
                                feel.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                                scope.launch { touch.emit(drag) }
                            },
                            onDragEnd = ::drop,
                            onDragCancel = ::drop,
                        ) { change, by ->
                            change.consume()
                            y = (y + by / pitch).coerceIn(-0.25f, order.size - 0.75f)
                            val now = y
                            scope.launch { at.snapTo(now) }
                            moveTo(now.roundToInt())
                        }
                    },
                Alignment.Center,
            ) { Sym(R.drawable.sym_drag_handle) }
        },
        interactionSource = touch,
    ) { Text(Sample.tasks[id], maxLines = 1, overflow = TextOverflow.Ellipsis) }
}

private val Lists = element(
    name = "List",
    icon = R.drawable.sym_list_alt,
    wide = true,
    keywords = "row reorder drag select contacts segmented",
    tile = {
        Column(Modifier.widthIn(max = 340.dp).padding(horizontal = 16.dp), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            repeat(2) { i ->
                SegmentedListItem(
                    selected = beat % 2 == i,
                    onClick = {},
                    shapes = ListItemDefaults.segmentedShapes(i, 2),
                    leadingContent = { FlipAvatar(i, beat % 2 == i, 40.dp) },
                ) { Text(name(i), maxLines = 1) }
            }
        }
    },
) {
    specimen("ListItem", bleed = true) {
        Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            ListItem(headlineContent = { Text(Sample.searches[0]) }, leadingContent = { Sym(R.drawable.sym_search) })
            ListItem(leadingContent = { Avatar(0) }, trailingContent = { Sym(R.drawable.sym_star_fill, tint = MaterialTheme.colorScheme.primary) }) { Text(name(0)) }
            ListItem(
                leadingContent = { Avatar(1, 56.dp) },
                supportingContent = { Text(note(1)) },
                trailingContent = { Text(Sample.mails[0].time) },
            ) { Text(name(1)) }
            Sample.events.take(2).forEachIndexed { i, event ->
                ListItem(
                    leadingContent = { PersonPhoto(i + 2, Modifier.size(64.dp).clip(MaterialTheme.shapes.large), zoom = 0.5f) },
                    overlineContent = { Text(event.time) },
                    supportingContent = { Text(event.place) },
                ) { Text(event.title) }
            }
        }
    }
    specimen("onLongClick", "ListItem", bleed = true) { PickList() }
    specimen("onCheckedChange", "ListItem", "ListItemDefaults.shapes", bleed = true) {
        Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Sample.interests.take(4).forEachIndexed { i, interest ->
                var on by remember { mutableStateOf(i == 1) }
                ListItem(
                    checked = on,
                    onCheckedChange = { on = it },
                    enabled = i != 3,
                    leadingContent = { Checkbox(on, null, enabled = i != 3) },
                ) { Text(interest) }
            }
        }
    }
    specimen("SegmentedListItem", "ListItemDefaults.segmentedShapes") {
        var picked by remember { mutableIntStateOf(0) }
        Column(Modifier.widthIn(max = 520.dp), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            repeat(5) { i ->
                SegmentedListItem(
                    selected = picked == i,
                    onClick = { picked = i },
                    shapes = ListItemDefaults.segmentedShapes(i, 5),
                    leadingContent = { Avatar(i + 4, 48.dp) },
                    supportingContent = { Text(note(i + 4)) },
                    trailingContent = { RadioButton(picked == i, null) },
                ) { Text(name(i + 4)) }
            }
        }
    }
    extra("ListItemDefaults.segmentedColors", "SegmentedListItem") {
        Column(Modifier.widthIn(max = 520.dp), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            val c = MaterialTheme.colorScheme
            val colors = ListItemDefaults.segmentedColors(
                selectedContainerColor = c.tertiaryContainer, selectedContentColor = c.onTertiaryContainer,
                selectedOverlineContentColor = c.onTertiaryContainer, selectedSupportingContentColor = c.onTertiaryContainer,
            )
            Sample.alarms.take(4).forEachIndexed { i, alarm ->
                var on by remember { mutableStateOf(i % 2 == 0) }
                SegmentedListItem(
                    checked = on,
                    onCheckedChange = { on = it },
                    shapes = ListItemDefaults.segmentedShapes(i, 4),
                    colors = colors,
                    overlineContent = { Text(alarm.label) },
                    supportingContent = { Text(alarm.days) },
                    trailingContent = {
                        Switch(on, null, thumbContent = { Sym(if (on) R.drawable.sym_check else R.drawable.sym_close, Modifier.size(SwitchDefaults.IconSize)) })
                    },
                ) { Text(alarm.time, style = MaterialTheme.typography.headlineMedium) }
            }
        }
    }
    extra("onClick", "SegmentedListItem") { OpeningList() }
    specimen("draggedShape", "SegmentedListItem", "ListItemDefaults.elevation") { ReorderList(6) }
}

// Divider

private val Dividers = element(
    name = "Divider",
    icon = R.drawable.sym_horizontal_rule,
    keywords = "line separator rule hairline",
    tile = {
        val inset by animateDpAsState(if (on) 48.dp else 0.dp, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "inset")
        val line by animateDpAsState(if (on) 4.dp else 1.dp, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "line")
        Column(Modifier.width(132.dp), Arrangement.spacedBy(8.dp)) {
            repeat(2) { i ->
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    Avatar(i, 36.dp)
                    Text(name(i).substringBefore(' '), maxLines = 1, style = MaterialTheme.typography.titleSmall)
                }
                if (i == 0) HorizontalDivider(
                    Modifier.padding(start = inset.coerceAtLeast(0.dp)), line.coerceAtLeast(1.dp),
                    if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                )
            }
        }
    },
) {
    specimen("HorizontalDivider") {
        Stack(Modifier.widthIn(max = 480.dp).fillMaxWidth(), gap = 20.dp) {
            listOf(1, 2, 4, 8).forEach { dp ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Tag("$dp dp", Modifier.width(56.dp))
                    HorizontalDivider(Modifier.weight(1f), dp.dp)
                }
            }
        }
    }
    extra("Modifier.padding", "HorizontalDivider", bleed = true) {
        var inset by remember { mutableFloatStateOf(72f) }
        Column(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
            repeat(4) { i ->
                Row(Modifier.fillMaxWidth().padding(16.dp, 10.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
                    Avatar(i + 3)
                    Text(name(i + 3), style = MaterialTheme.typography.bodyLarge)
                }
                if (i < 3) HorizontalDivider(Modifier.padding(start = inset.dp))
            }
            Row(Modifier.padding(16.dp, 8.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
                Slider(inset, { inset = it }, Modifier.weight(1f), valueRange = 0f..120f)
                Tag("${inset.roundToInt()} dp", Modifier.width(48.dp))
            }
        }
    }
    specimen("VerticalDivider") {
        Row(Modifier.height(IntrinsicSize.Min).widthIn(max = 480.dp), verticalAlignment = Alignment.CenterVertically) {
            Sample.alarms.take(3).forEachIndexed { i, alarm ->
                if (i > 0) VerticalDivider(Modifier.padding(vertical = 4.dp))
                Column(Modifier.weight(1f).padding(horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(alarm.time, style = MaterialTheme.typography.titleLargeEmphasized, maxLines = 1)
                    Text(alarm.label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                }
            }
        }
    }
    extra("DividerDefaults.color") {
        val c = MaterialTheme.colorScheme
        Row(Modifier.height(96.dp), Arrangement.spacedBy(24.dp)) {
            listOf(DividerDefaults.color, c.outline, c.primary, c.tertiary, c.error).forEachIndexed { i, color ->
                VerticalDivider(thickness = (i * 2).coerceAtLeast(1).dp, color = color)
            }
        }
    }
}

// Surface

private val Surfaces = element(
    name = "Surface",
    icon = R.drawable.sym_layers,
    keywords = "elevation shadow tonal container",
    tile = {
        val motion = MaterialTheme.motionScheme
        val lift by animateDpAsState(if (on) 16.dp else 0.dp, motion.slowSpatialSpec(), label = "lift")
        val corner by animateDpAsState(if (on) 44.dp else 16.dp, motion.slowSpatialSpec(), label = "corner")
        val color by animateColorAsState(
            if (on) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
            motion.slowEffectsSpec(), label = "color",
        )
        Surface(
            Modifier.size(88.dp).graphicsLayer { translationY = -lift.toPx() / 4 },
            shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)), color = color, shadowElevation = lift.coerceAtLeast(0.dp),
        ) { }
    },
) {
    specimen("Surface") {
        Flow(gap = 16.dp) {
            val size = Modifier.size(112.dp)
            Surface(size, MaterialTheme.shapes.extraLarge, MaterialTheme.colorScheme.secondaryContainer) {
                Box(contentAlignment = Alignment.Center) { Sym(R.drawable.sym_layers) }
            }
            var count by remember { mutableIntStateOf(0) }
            val touch = remember { MutableInteractionSource() }
            Surface(
                onClick = { count++ }, modifier = size, shape = springyShape(touch, 28.dp, 56.dp),
                color = MaterialTheme.colorScheme.primary, interactionSource = touch,
            ) {
                AnimatedContent(
                    count, contentAlignment = Alignment.Center, label = "count",
                    transitionSpec = { slideInVertically { it } + fadeIn() togetherWith slideOutVertically { -it } + fadeOut() },
                ) { Box(Modifier.fillMaxSize(), Alignment.Center) { Text("$it", style = MaterialTheme.typography.displaySmallEmphasized) } }
            }
            var selected by remember { mutableStateOf(true) }
            val line by animateDpAsState(if (selected) 6.dp else 0.dp, MaterialTheme.motionScheme.fastSpatialSpec(), label = "line")
            Surface(
                selected = selected, onClick = { selected = !selected }, modifier = size, shape = CircleShape,
                border = if (line > 0.5.dp) BorderStroke(line, MaterialTheme.colorScheme.primary) else null,
            ) { PersonPhoto(2, Modifier.fillMaxSize(), zoom = 0.7f, contentDescription = name(2)) }
            var checked by remember { mutableStateOf(false) }
            val corner by animateDpAsState(if (checked) 56.dp else 20.dp, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "corner")
            val color by animateColorAsState(
                if (checked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.tertiaryContainer,
                MaterialTheme.motionScheme.defaultEffectsSpec(), label = "color",
            )
            Surface(
                checked = checked, onCheckedChange = { checked = it }, modifier = size,
                shape = RoundedCornerShape(corner.coerceAtLeast(0.dp)), color = color,
                contentColor = if (checked) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onTertiaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Sym(if (checked) R.drawable.sym_wb_sunny_fill else R.drawable.sym_wb_sunny, Modifier.size(40.dp), description = "Light")
                }
            }
        }
    }
    listOf("tonalElevation", "shadowElevation").forEachIndexed { kind, name ->
        specimen(name, "Surface") {
            Flow(gap = 20.dp) {
                listOf(0, 1, 3, 6, 8, 12).forEach { dp ->
                    Surface(
                        Modifier.size(80.dp), MaterialTheme.shapes.large,
                        // Only plain surface takes the tonal tint, and a shadow in the dark needs something lighter to fall from.
                        if (kind == 0) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = if (kind == 0) dp.dp else 0.dp, shadowElevation = if (kind == 1) dp.dp else 0.dp,
                    ) { Box(contentAlignment = Alignment.Center) { Tag("$dp dp") } }
                }
            }
        }
    }
    specimen("shape", "Surface", "toShape") {
        Flow(gap = 16.dp) {
            val c = MaterialTheme.colorScheme
            listOf(
                MaterialShapes.Cookie9Sided to c.primaryContainer, MaterialShapes.Clover4Leaf to c.tertiaryContainer,
                MaterialShapes.Sunny to c.secondaryContainer, MaterialShapes.Flower to c.primaryContainer,
            ).forEachIndexed { i, (shape, color) ->
                Surface(Modifier.size(104.dp), shape.toShape(), color) {
                    PersonPhoto(i + 10, Modifier.fillMaxSize(), zoom = 0.6f)
                }
            }
        }
    }
}

// Swipe to dismiss

private class SwipeSide(val icon: Int, val rest: Color, val armed: Color, val onArmed: Color, val shape: RoundedPolygon)

private fun SwipeToDismissBoxState.travel() = if (dismissDirection == SwipeToDismissBoxValue.Settled) 0f else requireOffset()

private val Threshold = 56.dp

@Composable
private fun archiveSide() = MaterialTheme.colorScheme.run {
    SwipeSide(R.drawable.sym_archive_fill, tertiaryContainer, tertiary, onTertiary, MaterialShapes.Cookie9Sided)
}

@Composable
private fun deleteSide() = MaterialTheme.colorScheme.run {
    SwipeSide(R.drawable.sym_delete_fill, errorContainer, error, onError, MaterialShapes.SoftBurst)
}

/** What a row uncovers: a pill that grows with the finger, and an icon whose shape changes once letting go would count. */
@Composable
private fun RowScope.Behind(state: SwipeToDismissBoxState, start: SwipeSide, end: SwipeSide) {
    val threshold = with(LocalDensity.current) { Threshold.toPx() }
    val direction by remember(state) { derivedStateOf { state.dismissDirection } }
    val armed by remember(state, threshold) { derivedStateOf { abs(state.travel()) > threshold } }
    val turn by animateFloatAsState(if (armed) 1f else 0f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "turn")
    val toStart = direction == SwipeToDismissBoxValue.EndToStart
    val side = if (toStart) end else start
    Box(
        Modifier.weight(1f).fillMaxHeight().drawBehind {
            val x = state.travel()
            val w = abs(x) - 4.dp.toPx()
            if (w <= 0f) return@drawBehind
            drawRoundRect(
                side.rest, Offset(if (x > 0f) 0f else size.width - w, 0f), Size(w, size.height),
                CornerRadius(minOf(28.dp.toPx(), w / 2f, size.height / 2f)),
            )
        },
        contentAlignment = if (toStart) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        if (direction != SwipeToDismissBoxValue.Settled) {
            Box(
                Modifier.padding(horizontal = 12.dp).size(44.dp)
                    .graphicsLayer {
                        val shown = (abs(state.travel()) / threshold).coerceIn(0f, 1f)
                        val grow = 0.4f + 0.45f * shown + 0.15f * turn
                        scaleX = grow
                        scaleY = grow
                        alpha = shown
                        rotationZ = 90f * (turn - 1f) * if (toStart) -1f else 1f
                    }
                    .blob(MaterialShapes.Circle, side.shape, side.armed) { turn },
                Alignment.Center,
            ) { Sym(side.icon, Modifier.graphicsLayer { rotationZ = 90f * (1f - turn) * if (toStart) -1f else 1f }, tint = side.onArmed) }
        }
    }
}

/** Rounds a row off while it is away from its place. */
@Composable
private fun swipedShape(state: SwipeToDismissBoxState, rest: Dp = 4.dp): Shape {
    val away by remember(state) { derivedStateOf { state.dismissDirection != SwipeToDismissBoxValue.Settled } }
    val corner by animateDpAsState(if (away) 28.dp else rest, MaterialTheme.motionScheme.fastSpatialSpec(), label = "corner")
    return RoundedCornerShape(corner.coerceAtLeast(0.dp))
}

@Composable
private fun SwipeFeel(state: SwipeToDismissBoxState) {
    val feel = LocalHapticFeedback.current
    val threshold = with(LocalDensity.current) { Threshold.toPx() }
    LaunchedEffect(state) {
        var was = false
        snapshotFlow { abs(state.travel()) > threshold }.collect { now ->
            if (now && !was) feel.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
            was = now
        }
    }
}

/** Leaves when it is swiped away and comes back a moment later, so there is always something to swipe. */
@Composable
private fun SwipeRow(fromStart: Boolean, fromEnd: Boolean, content: @Composable (Shape) -> Unit) {
    var here by remember { mutableStateOf(true) }
    val state = rememberSwipeToDismissBoxState()
    val motion = MaterialTheme.motionScheme
    LaunchedEffect(here) {
        if (here) return@LaunchedEffect
        delay(1600)
        state.snapTo(SwipeToDismissBoxValue.Settled)
        here = true
    }
    SwipeFeel(state)
    AnimatedVisibility(
        here,
        enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), 0.8f),
        exit = shrinkVertically(motion.defaultSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
    ) {
        SwipeToDismissBox(
            state = state,
            backgroundContent = { Behind(state, archiveSide(), deleteSide()) },
            modifier = Modifier.padding(vertical = 1.dp),
            enableDismissFromStartToEnd = fromStart,
            enableDismissFromEndToStart = fromEnd,
            onDismiss = { here = false },
        ) { Box(Modifier.weight(1f)) { content(swipedShape(state)) } }
    }
}

private val Swipes = element(
    name = "Swipe to dismiss",
    icon = R.drawable.sym_swipe,
    keywords = "delete archive gesture row mail",
    tile = {
        val state = rememberSwipeToDismissBoxState()
        LaunchedEffect(beat) {
            when (beat % 4) {
                1 -> state.dismiss(SwipeToDismissBoxValue.StartToEnd)
                3 -> state.dismiss(SwipeToDismissBoxValue.EndToStart)
                else -> state.reset()
            }
        }
        SwipeToDismissBox(
            state, { Behind(state, archiveSide(), deleteSide()) }, Modifier.padding(horizontal = 12.dp).widthIn(max = 220.dp),
            gesturesEnabled = false,
        ) {
            ListItem(shapes = ListItemDefaults.shapes(shape = swipedShape(state, 20.dp)), leadingContent = { Avatar(beat / 4 + 1) }) {
                Text(name(beat / 4 + 1).substringBefore(' '), maxLines = 1)
            }
        }
    },
) {
    specimen("SwipeToDismissBox", bleed = true) {
        Column(Modifier.fillMaxWidth().heightIn(min = 400.dp).padding(8.dp)) {
            Sample.mails.take(5).forEachIndexed { i, mail ->
                SwipeRow(fromStart = true, fromEnd = true) { shape ->
                    ListItem(
                        shapes = ListItemDefaults.shapes(shape = shape),
                        leadingContent = { Avatar(i, 48.dp) },
                        overlineContent = { Text(mail.from) },
                        supportingContent = { Text(mail.snippet, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        trailingContent = { Text(mail.time) },
                    ) { Text(mail.subject, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                }
            }
        }
    }
    extra("enableDismissFromEndToStart", "SwipeToDismissBox", bleed = true) {
        Column(Modifier.fillMaxWidth().heightIn(min = 312.dp).padding(8.dp)) {
            Sample.tracks.take(4).forEachIndexed { i, track ->
                SwipeRow(fromStart = false, fromEnd = true) { shape ->
                    ListItem(
                        shapes = ListItemDefaults.shapes(shape = shape),
                        leadingContent = { Avatar(i + 6, 48.dp, MaterialTheme.shapes.medium) },
                        supportingContent = { Text(track.artist) },
                        trailingContent = { Text("%d:%02d".format(track.seconds / 60, track.seconds % 60)) },
                    ) { Text(track.title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                }
            }
        }
    }
    extra("SwipeToDismissBoxState", "dismiss", "reset") {
        val state = rememberSwipeToDismissBoxState()
        val scope = rememberCoroutineScope()
        SwipeFeel(state)
        Stack(Modifier.widthIn(max = 480.dp)) {
            SwipeToDismissBox(state, { Behind(state, archiveSide(), deleteSide()) }) {
                ListItem(
                    shapes = ListItemDefaults.shapes(shape = swipedShape(state, 20.dp)),
                    leadingContent = { Avatar(11, 56.dp) },
                    supportingContent = { Text(note(11)) },
                ) { Text(name(11)) }
            }
            Flow {
                val sizes = IconButtonDefaults.shapes()
                FilledTonalIconButton({ scope.launch { state.dismiss(SwipeToDismissBoxValue.EndToStart) } }, sizes) { Sym(R.drawable.sym_arrow_back, description = "Delete") }
                FilledIconButton({ scope.launch { state.reset() } }, sizes) { Sym(R.drawable.sym_undo, description = "Undo") }
                FilledTonalIconButton({ scope.launch { state.dismiss(SwipeToDismissBoxValue.StartToEnd) } }, sizes) { Sym(R.drawable.sym_arrow_forward, description = "Archive") }
            }
        }
    }
}

// Scaffold

@Composable
private fun Inbox() {
    // One is left out for the button to add.
    val here = remember { Sample.mails.indices.drop(1).toMutableStateList() }
    val starred = remember { mutableStateListOf(2, 4) }
    var saved by remember { mutableStateOf(false) }
    val snackbars = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val list = rememberLazyListState()
    val behavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    fun say(text: String, action: String, undo: () -> Unit) = scope.launch {
        snackbars.currentSnackbarData?.dismiss()
        if (snackbars.showSnackbar(text, action, duration = SnackbarDuration.Short) == SnackbarResult.ActionPerformed) undo()
    }
    Scaffold(
        Modifier.nestedScroll(behavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(Sample.tabs[if (saved) 4 else 1]) },
                navigationIcon = { BackButton() },
                actions = { Box(Modifier.padding(end = 12.dp)) { Avatar(0, 32.dp) } },
                scrollBehavior = behavior,
            )
        },
        bottomBar = {
            ShortNavigationBar {
                ShortNavigationBarItem(!saved, { saved = false }, { Sym(if (saved) R.drawable.sym_inbox else R.drawable.sym_inbox_fill) }, { Text(Sample.tabs[1]) })
                ShortNavigationBarItem(saved, { saved = true }, { Sym(if (saved) R.drawable.sym_star_fill else R.drawable.sym_star) }, { Text(Sample.tabs[4]) })
            }
        },
        snackbarHost = { SnackbarHost(snackbars) },
        floatingActionButton = {
            FloatingActionButton({
                // With all of them here, the last one comes back up.
                val next = Sample.mails.indices.firstOrNull { it !in here } ?: here.last()
                here.remove(next)
                saved = false
                here.add(0, next)
                scope.launch { list.animateScrollToItem(0) }
            }) { Sym(R.drawable.sym_add, description = "Add") }
        },
    ) { inner ->
        LazyColumn(Modifier.fillMaxSize(), list, contentPadding = inner) {
            items(if (saved) here.filter { it in starred } else here.toList(), key = { it }) { i ->
                val mail = Sample.mails[i]
                ListItem(
                    onClick = {
                        val at = here.indexOf(i)
                        if (here.remove(i)) say(Sample.notices[0].text, Sample.notices[0].action) { if (i !in here) here.add(at.coerceAtMost(here.size), i) }
                    },
                    modifier = Modifier.animateItem(
                        MaterialTheme.motionScheme.defaultEffectsSpec(), MaterialTheme.motionScheme.defaultSpatialSpec(), MaterialTheme.motionScheme.fastEffectsSpec(),
                    ),
                    leadingContent = { Avatar(i) },
                    supportingContent = { Text(mail.snippet, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    trailingContent = {
                        IconToggleButton(i in starred, { if (!starred.remove(i)) starred.add(i) }, shapes = IconButtonDefaults.toggleableShapes()) {
                            Sym(if (i in starred) R.drawable.sym_star_fill else R.drawable.sym_star, description = "Star")
                        }
                    },
                ) { Text(mail.subject, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            }
        }
    }
}

private val Scaffolds = element(
    name = "Scaffold",
    icon = R.drawable.sym_web_asset,
    keywords = "screen layout page snackbar fab app bar",
    tile = {
        Shrunk(244.dp, 196.dp, 0.62f) {
            Scaffold(
                topBar = { TopAppBar({ Text(Sample.tabs[1]) }, navigationIcon = { IconButton({}) { Sym(R.drawable.sym_menu) } }) },
                floatingActionButton = { FloatingActionButton({}) { Sym(R.drawable.sym_edit) } },
                snackbarHost = {
                    AnimatedVisibility(on, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                        Snackbar(Modifier.padding(8.dp)) { Text(Sample.notices[1].text, maxLines = 1) }
                    }
                },
            ) { inner ->
                Column(Modifier.padding(inner)) {
                    repeat(2) { ListItem(leadingContent = { Avatar(it) }) { Text(name(it), maxLines = 1) } }
                }
            }
        }
    },
) {
    screen("Scaffold", "SnackbarHost", "FloatingActionButton", ownBar = true) { Inbox() }
    extra("FabPosition", "Scaffold", bleed = true) {
        MiniScreen(320.dp) {
            var at by remember { mutableIntStateOf(1) }
            val places = listOf(FabPosition.Start, FabPosition.Center, FabPosition.End, FabPosition.EndOverlay)
            val names = listOf("Start", "Center", "End", "Overlay")
            val motion = MaterialTheme.motionScheme.defaultSpatialSpec<Rect>()
            LookaheadScope {
                Scaffold(
                    bottomBar = { BottomAppBar { Spacer(Modifier.weight(1f)) } },
                    floatingActionButton = {
                        LargeFloatingActionButton(
                            { at = (at + 1) % places.size }, Modifier.animateBounds(this@LookaheadScope, boundsTransform = { _, _ -> motion }),
                        ) { Sym(R.drawable.sym_add, Modifier.size(36.dp), description = "Add") }
                    },
                    floatingActionButtonPosition = places[at],
                ) { inner ->
                    Box(Modifier.fillMaxWidth().padding(inner).padding(top = 20.dp), Alignment.TopCenter) {
                        Choices(names, at, Modifier.padding(horizontal = 8.dp)) { at = it }
                    }
                }
            }
        }
    }
}

/** A few connected choices that share the width they get. */
@Composable
private fun Choices(names: List<String>, picked: Int, modifier: Modifier = Modifier, onPick: (Int) -> Unit) = Row(
    modifier.widthIn(max = 420.dp).fillMaxWidth(), Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
) {
    names.forEachIndexed { i, label ->
        ToggleButton(
            checked = picked == i,
            onCheckedChange = { onPick(i) },
            modifier = Modifier.weight(1f),
            shapes = when (i) {
                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                names.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            },
            contentPadding = PaddingValues(horizontal = 4.dp),
        ) { Text(label, maxLines = 1, softWrap = false) }
    }
}

// Scrollbar

/** The end of a list: as tall as what the phone's navigation bar still covers. */
@Composable
private fun UnderBar() = Spacer(Modifier.navigationBarsPadding())

/** Where the thumb is, turned into a scroll of the same size. */
private fun ScrollIndicatorState.distanceTo(fraction: Float) = fraction * (contentSize - viewportSize).coerceAtLeast(0) - scrollOffset

private val Scrollbars = element(
    name = "Scrollbar",
    icon = R.drawable.sym_swipe_vertical,
    keywords = "scroll thumb track fast",
    tile = {
        val state = rememberLazyListState()
        LaunchedEffect(beat) { state.animateScrollToItem(if (beat / 4 % 2 == 0) beat % 4 * 3 else 12 - beat % 4 * 3) }
        LazyColumn(
            Modifier.widthIn(max = 220.dp).fillMaxSize().padding(horizontal = 12.dp).then(
                state.scrollIndicatorState?.let {
                    Modifier.interactiveScrollbar(it, Orientation.Vertical, {}, {}, isFadeEnabled = false)
                } ?: Modifier,
            ),
            state, contentPadding = PaddingValues(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), userScrollEnabled = false,
        ) {
            items(16) { i ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Avatar(i, 32.dp)
                    Text(name(i).substringBefore(' '), maxLines = 1, style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    },
) {
    screen("interactiveScrollbar", "InteractiveScrollbarDefaults") {
        val state = rememberLazyListState()
        val scope = rememberCoroutineScope()
        val bar = state.scrollIndicatorState
        LazyColumn(
            Modifier.fillMaxSize().then(
                if (bar == null) Modifier else Modifier.interactiveScrollbar(
                    bar, Orientation.Vertical,
                    onThumbDrag = { state.dispatchRawDelta(bar.distanceTo(it)) },
                    onTrackPress = { scope.launch { state.animateScrollBy(bar.distanceTo(it)) } },
                    isFadeEnabled = false,
                ),
            ),
            state, contentPadding = PaddingValues(end = 12.dp),
        ) {
            items(Sample.people.size * 3) { i ->
                ListItem(leadingContent = { Avatar(i) }, supportingContent = { Text(note(i)) }) { Text(name(i)) }
            }
            item { UnderBar() }
        }
    }
    extraScreen("InteractiveScrollbarDefaults.colors", "interactiveScrollbar") {
        val state = rememberLazyGridState()
        val scope = rememberCoroutineScope()
        val bar = state.scrollIndicatorState
        val c = MaterialTheme.colorScheme
        val colors = InteractiveScrollbarDefaults.colors(
            thumbColor = c.tertiary, pressedThumbColor = c.primary, draggedThumbColor = c.primary, trackColor = c.tertiaryContainer,
        )
        LazyVerticalGrid(
            GridCells.Adaptive(96.dp),
            Modifier.fillMaxSize().then(
                if (bar == null) Modifier else Modifier.interactiveScrollbar(
                    bar, Orientation.Vertical,
                    onThumbDrag = { state.dispatchRawDelta(bar.distanceTo(it)) },
                    onTrackPress = { scope.launch { state.animateScrollBy(bar.distanceTo(it)) } },
                    thickness = 12.dp, isFadeEnabled = false, mainAxisTrackInset = 12.dp, crossAxisTrackInset = 6.dp, colors = colors,
                ),
            ),
            state, contentPadding = PaddingValues(12.dp, 12.dp, 28.dp, 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(48) { i -> PersonPhoto(i, Modifier.aspectRatio(0.8f).clip(MaterialTheme.shapes.large), zoom = 0.4f) }
            item(span = { GridItemSpan(maxLineSpan) }) { UnderBar() }
        }
    }
    screen("nonInteractiveScrollbar", "NonInteractiveScrollbarDefaults") {
        val state = rememberLazyListState()
        // It fades away while nothing moves, so it shows itself once.
        LaunchedEffect(Unit) { delay(400); state.animateScrollBy(240f) }
        LazyColumn(
            Modifier.fillMaxSize().then(state.scrollIndicatorState?.let { Modifier.nonInteractiveScrollbar(it, Orientation.Vertical) } ?: Modifier),
            state,
        ) {
            items(Sample.searches.size * 4) { i ->
                ListItem(leadingContent = { Sym(R.drawable.sym_search) }) { Text(Sample.searches[i % Sample.searches.size]) }
            }
            item { UnderBar() }
        }
    }
    extra("Orientation.Horizontal", "nonInteractiveScrollbar", bleed = true) {
        val state = rememberLazyListState()
        LazyRow(
            Modifier.fillMaxWidth().then(
                state.scrollIndicatorState?.let {
                    Modifier.nonInteractiveScrollbar(
                        it, Orientation.Horizontal, thumbColor = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer, thickness = 6.dp, isFadeEnabled = false,
                        mainAxisTrackInset = 20.dp, crossAxisTrackInset = 10.dp,
                    )
                } ?: Modifier,
            ),
            state, contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 32.dp), horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(Sample.people.size) { i -> PersonPhoto(i, Modifier.size(120.dp, 160.dp).clip(MaterialTheme.shapes.extraLarge), zoom = 0.4f) }
        }
    }
}

val ContainerElements = listOf(Cards, Carousels, Lists, Dividers, Surfaces, Swipes, Scaffolds, Scrollbars)

// Dialog

@Composable
private fun Opener(label: String, icon: Int, dialog: @Composable (close: () -> Unit) -> Unit) {
    var open by remember { mutableStateOf(false) }
    FilledTonalButton({ open = true }, shapes = ButtonDefaults.shapes()) {
        Sym(icon, Modifier.size(ButtonDefaults.IconSize))
        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
        Text(label)
    }
    if (open) dialog { open = false }
}

@Composable
private fun AskDialog(ask: Ask, close: () -> Unit, icon: (@Composable () -> Unit)? = null, danger: Boolean = false) = AlertDialog(
    onDismissRequest = close,
    confirmButton = {
        TextButton(
            close, shapes = ButtonDefaults.shapes(),
            colors = if (danger) ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error) else ButtonDefaults.textButtonColors(),
        ) { Text(ask.confirm) }
    },
    dismissButton = { TextButton(close, shapes = ButtonDefaults.shapes()) { Text(ask.dismiss) } },
    icon = icon,
    title = { Text(ask.title) },
    text = { Text(ask.text) },
)

private val FullWidth = DialogProperties(usePlatformDefaultWidth = false)

@Composable
private fun RadioDialog(picked: Int, onPick: (Int) -> Unit, close: () -> Unit) {
    var now by remember { mutableIntStateOf(picked) }
    AlertDialog(
        onDismissRequest = close,
        modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(24.dp),
        properties = FullWidth,
        title = { Text(Sample.menu[6]) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                Sample.filters.take(5).forEachIndexed { i, filter ->
                    SegmentedListItem(
                        selected = now == i,
                        onClick = { now = i },
                        shapes = ListItemDefaults.segmentedShapes(i, 5),
                        leadingContent = { RadioButton(now == i, null) },
                    ) { Text(filter) }
                }
            }
        },
        dismissButton = { TextButton(close, shapes = ButtonDefaults.shapes()) { Text("Cancel") } },
        confirmButton = { Button({ onPick(now); close() }, shapes = ButtonDefaults.shapes()) { Text(Sample.actions[0]) } },
    )
}

@Composable
private fun PeopleDialog(picked: MutableList<Int>, close: () -> Unit) {
    val now = remember { mutableStateListOf<Int>().apply { addAll(picked) } }
    BasicAlertDialog(close, Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(24.dp), FullWidth) {
        Surface(shape = AlertDialogDefaults.shape, color = AlertDialogDefaults.containerColor, tonalElevation = AlertDialogDefaults.TonalElevation) {
            Column(Modifier.padding(vertical = 24.dp)) {
                Text(Sample.actions[1], Modifier.padding(horizontal = 24.dp), style = MaterialTheme.typography.headlineSmall)
                LazyColumn(Modifier.weight(1f, fill = false).padding(vertical = 16.dp)) {
                    items(Sample.people.size) { i ->
                        ListItem(
                            checked = i in now,
                            onCheckedChange = { if (it) now.add(i) else now.remove(i) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            leadingContent = { FlipAvatar(i, i in now) },
                            supportingContent = { Text(note(i)) },
                            contentPadding = PaddingValues(24.dp, 8.dp),
                        ) { Text(name(i)) }
                    }
                }
                Row(Modifier.align(Alignment.End).padding(horizontal = 24.dp), Arrangement.spacedBy(8.dp)) {
                    TextButton(close, shapes = ButtonDefaults.shapes()) { Text("Cancel") }
                    Button({ picked.clear(); picked.addAll(now); close() }, enabled = now.isNotEmpty(), shapes = ButtonDefaults.shapes()) { Text(Sample.actions[2]) }
                }
            }
        }
    }
}

@Composable
private fun PersonDialog(index: Int, close: () -> Unit) = BasicAlertDialog(close) {
    Surface(shape = RoundedCornerShape(40.dp), color = MaterialTheme.colorScheme.primaryContainer) {
        Column(Modifier.verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            PersonPhoto(index, Modifier.padding(12.dp).fillMaxWidth().height(280.dp).clip(RoundedCornerShape(28.dp)), zoom = 0.3f)
            Text(name(index), Modifier.padding(top = 8.dp), style = MaterialTheme.typography.headlineMediumEmphasized, textAlign = TextAlign.Center)
            Text(note(index), style = MaterialTheme.typography.bodyLarge)
            Row(Modifier.padding(20.dp), Arrangement.spacedBy(12.dp)) {
                listOf(R.drawable.sym_call_fill to "Call", R.drawable.sym_chat_bubble_fill to "Message", R.drawable.sym_videocam_fill to "Video").forEach { (icon, label) ->
                    FilledIconButton(close, IconButtonDefaults.shapes(), Modifier.size(56.dp)) { Sym(icon, description = label) }
                }
            }
        }
    }
}

@Composable
private fun PageDialog(close: () -> Unit) = BasicAlertDialog(
    close, Modifier.fillMaxSize(), DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
) {
    val saved = remember { mutableStateListOf<Int>() }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(Sample.menu[1]) },
                navigationIcon = { IconButton(close) { Sym(R.drawable.sym_close, description = "Close") } },
                actions = { TextButton(close, shapes = ButtonDefaults.shapes()) { Text(Sample.actions[0]) } },
            )
        },
    ) { inner ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = inner) {
            items(Sample.people.size) { i ->
                ListItem(
                    checked = i in saved,
                    onCheckedChange = { if (it) saved.add(i) else saved.remove(i) },
                    leadingContent = { Avatar(i) },
                    trailingContent = { Switch(i in saved, null) },
                ) { Text(name(i)) }
            }
        }
    }
}

private val Dialogs = element(
    name = "Dialog",
    icon = R.drawable.sym_dialogs,
    keywords = "alert popup modal confirm",
    tile = {
        val motion = MaterialTheme.motionScheme
        AnimatedContent(
            beat / 2 % 3, contentAlignment = Alignment.Center, label = "ask",
            transitionSpec = {
                scaleIn(motion.defaultSpatialSpec(), 0.7f) + fadeIn(motion.fastEffectsSpec()) togetherWith scaleOut(motion.fastSpatialSpec(), 0.9f) + fadeOut(motion.fastEffectsSpec())
            },
        ) { i ->
            val ask = Sample.asks[listOf(0, 1, 4)[i]]
            Shrunk(248.dp, 184.dp, 0.62f, 28.dp) {
                Surface(Modifier.fillMaxSize(), AlertDialogDefaults.shape, AlertDialogDefaults.containerColor) {
                    Column(Modifier.padding(20.dp), Arrangement.spacedBy(12.dp), Alignment.CenterHorizontally) {
                        Sym(
                            listOf(R.drawable.sym_delete_fill, R.drawable.sym_logout, R.drawable.sym_restart_alt)[i],
                            Modifier.size(28.dp), tint = AlertDialogDefaults.iconContentColor,
                        )
                        Text(ask.title, color = AlertDialogDefaults.titleContentColor, style = MaterialTheme.typography.titleLarge, maxLines = 1)
                        Spacer(Modifier.weight(1f))
                        Button({}, Modifier.fillMaxWidth()) { Text(ask.confirm) }
                    }
                }
            }
        }
    },
) {
    specimen("AlertDialog", "AlertDialogDefaults") {
        Flow {
            Opener(Sample.asks[2].confirm, R.drawable.sym_edit) { AskDialog(Sample.asks[2], it) }
            Opener(Sample.asks[1].confirm, R.drawable.sym_logout) { AskDialog(Sample.asks[1], it, { Sym(R.drawable.sym_logout) }) }
            Opener(Sample.asks[0].confirm, R.drawable.sym_delete) { AskDialog(Sample.asks[0], it, { Sym(R.drawable.sym_delete_fill, tint = MaterialTheme.colorScheme.error) }, danger = true) }
        }
    }
    specimen("BasicAlertDialog") {
        Flow(gap = 16.dp) {
            var open by remember { mutableIntStateOf(-1) }
            repeat(4) { i ->
                val shape = listOf(MaterialShapes.Cookie9Sided, MaterialShapes.Clover4Leaf, MaterialShapes.Sunny, MaterialShapes.Cookie4Sided)[i].toShape()
                PersonPhoto(i, Modifier.size(88.dp).clip(shape).clickable { open = i }, zoom = 0.7f, contentDescription = name(i))
            }
            if (open >= 0) PersonDialog(open) { open = -1 }
        }
    }
    extra("DialogProperties", "usePlatformDefaultWidth", "AlertDialog", "BasicAlertDialog") {
        Flow {
            var sort by remember { mutableIntStateOf(0) }
            val sent = remember { mutableStateListOf<Int>() }
            Opener(Sample.filters[sort], R.drawable.sym_sort) { close -> RadioDialog(sort, { sort = it }, close) }
            Opener(if (sent.isEmpty()) Sample.actions[1] else "${Sample.actions[1]} ${sent.size}", R.drawable.sym_group) { close -> PeopleDialog(sent, close) }
            Opener("Full screen", R.drawable.sym_fullscreen) { PageDialog(it) }
        }
    }
    extra("AlertDialogDefaults.containerColor", "AlertDialog", "shape") {
        Flow {
            Opener(Sample.asks[3].confirm, R.drawable.sym_location_on) { close ->
                val c = MaterialTheme.colorScheme
                AlertDialog(
                    onDismissRequest = close,
                    confirmButton = { Button(close, shapes = ButtonDefaults.shapes(), colors = ButtonDefaults.buttonColors(c.tertiary, c.onTertiary)) { Text(Sample.asks[3].confirm) } },
                    dismissButton = { TextButton(close, shapes = ButtonDefaults.shapes(), colors = ButtonDefaults.textButtonColors(contentColor = c.onTertiaryContainer)) { Text(Sample.asks[3].dismiss) } },
                    icon = { Sym(R.drawable.sym_location_on_fill, Modifier.size(40.dp)) },
                    title = { Text(Sample.asks[3].title, textAlign = TextAlign.Center) },
                    text = { Text(Sample.asks[3].text, textAlign = TextAlign.Center) },
                    shape = RoundedCornerShape(topStart = 72.dp, topEnd = 24.dp, bottomEnd = 72.dp, bottomStart = 24.dp),
                    containerColor = c.tertiaryContainer,
                    iconContentColor = c.onTertiaryContainer,
                    titleContentColor = c.onTertiaryContainer,
                    textContentColor = c.onTertiaryContainer,
                )
            }
        }
    }
}

// Bottom sheet

private val ShareIcons = listOf(
    R.drawable.sym_link to "Copy", R.drawable.sym_download to "Download", R.drawable.sym_print to "Print",
    R.drawable.sym_edit to "Edit", R.drawable.sym_bookmark to "Save", R.drawable.sym_archive to "Archive",
)

@Composable
private fun ShareSheet(onPick: () -> Unit) {
    LazyRow(contentPadding = PaddingValues(16.dp, 4.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(Sample.people.size) { i ->
            Column(
                Modifier.width(80.dp).clip(MaterialTheme.shapes.large).clickable(onClick = onPick).padding(vertical = 8.dp),
                Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally,
            ) {
                Avatar(i, 64.dp)
                Text(name(i).substringBefore(' '), maxLines = 1, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
    Column(Modifier.padding(16.dp), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        ShareIcons.forEachIndexed { i, (icon, label) ->
            SegmentedListItem(onPick, ListItemDefaults.segmentedShapes(i, ShareIcons.size), leadingContent = { Sym(icon) }) { Text(label) }
        }
    }
}

@Composable
private fun SheetOpener(label: String, icon: Int, values: Set<SheetValue>, content: @Composable ColumnScope.(close: () -> Unit) -> Unit) = Opener(label, icon) { gone ->
    val state = rememberBottomSheetState(SheetValue.Hidden, values)
    val scope = rememberCoroutineScope()
    ModalBottomSheet(gone, sheetState = state) {
        content { scope.launch { state.hide() }.invokeOnCompletion { if (!state.isVisible) gone() } }
    }
}

@Composable
private fun Player() {
    var track by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(true) }
    val scaffold = rememberBottomSheetScaffoldState()
    BottomSheetScaffold(
        scaffoldState = scaffold,
        sheetPeekHeight = 128.dp + LocalNavBar.current,
        sheetContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        sheetContent = {
            ListItem(
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                leadingContent = { Avatar(track, 56.dp, MaterialTheme.shapes.large) },
                supportingContent = { Text(Sample.tracks[track].artist) },
                trailingContent = {
                    FilledIconToggleButton(playing, { playing = it }, shapes = IconButtonDefaults.toggleableShapes()) {
                        Sym(if (playing) R.drawable.sym_pause_fill else R.drawable.sym_play_arrow_fill, description = if (playing) "Pause" else "Play")
                    }
                },
            ) { Text(Sample.tracks[track].title, style = MaterialTheme.typography.titleMediumEmphasized, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            LazyColumn(Modifier.height(320.dp + LocalNavBar.current), contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 16.dp + LocalNavBar.current), verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                itemsIndexed(Sample.tracks) { i, t ->
                    SegmentedListItem(
                        selected = i == track,
                        onClick = { track = i; playing = true },
                        shapes = ListItemDefaults.segmentedShapes(i, Sample.tracks.size),
                        supportingContent = { Text(t.album) },
                        trailingContent = { Text("%d:%02d".format(t.seconds / 60, t.seconds % 60)) },
                    ) { Text(t.title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                }
            }
        },
    ) {
        LazyVerticalGrid(
            GridCells.Adaptive(132.dp), Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp, 12.dp, 12.dp, 140.dp + LocalNavBar.current),
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(Sample.tracks.size) { i ->
                val corner by animateDpAsState(if (i == track) 48.dp else 20.dp, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "corner")
                PersonPhoto(
                    i, Modifier.aspectRatio(1f).clip(RoundedCornerShape(corner.coerceAtLeast(0.dp))).clickable { track = i; playing = true },
                    zoom = 0.3f, contentDescription = Sample.tracks[i].title,
                )
            }
        }
    }
}

@Composable
private fun BoxScope.InPlaceSheet() {
    var person by remember { mutableIntStateOf(0) }
    // The sheet that is up from the start is not the back gesture's to close, only one that was asked for.
    var asked by remember { mutableStateOf(false) }
    val state = rememberBottomSheetState(SheetValue.Expanded, setOf(SheetValue.Hidden, SheetValue.Expanded))
    val scope = rememberCoroutineScope()
    val shown = state.isVisible || state.targetValue != SheetValue.Hidden
    val dim by animateFloatAsState(if (state.targetValue != SheetValue.Hidden) 1f else 0f, MaterialTheme.motionScheme.defaultEffectsSpec(), label = "dim")
    LazyVerticalGrid(
        GridCells.Adaptive(104.dp), Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(Sample.people.size) { i ->
            PersonPhoto(
                i, Modifier.aspectRatio(0.85f).clip(MaterialTheme.shapes.extraLarge).clickable { person = i; asked = true; scope.launch { state.show() } },
                zoom = 0.4f, contentDescription = name(i),
            )
        }
    }
    if (shown || dim > 0f) Scrim("Close", onClick = if (shown) ({ scope.launch { state.hide() } }) else null, alpha = { dim })
    BottomSheet(Modifier.align(Alignment.TopCenter), state, backHandlerEnabled = asked) {
        Row(Modifier.padding(horizontal = 24.dp), Arrangement.spacedBy(20.dp), Alignment.CenterVertically) {
            Avatar(person, 96.dp, MaterialShapes.Cookie9Sided.toShape())
            Column {
                Text(name(person), style = MaterialTheme.typography.headlineSmallEmphasized)
                Text(note(person), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Row(Modifier.fillMaxWidth().padding(24.dp), Arrangement.spacedBy(8.dp)) {
            val hide = { scope.launch { state.hide() }; Unit }
            Button(hide, ButtonDefaults.shapes(), Modifier.weight(1f)) { Text("Message", maxLines = 1) }
            FilledTonalButton(hide, ButtonDefaults.shapes(), Modifier.weight(1f)) { Text("Call", maxLines = 1) }
        }
    }
}

@Composable
private fun Handles() {
    var style by remember { mutableIntStateOf(0) }
    val names = listOf("Bar", "Wide", "Photo", "None")
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Choices(names, style, Modifier.padding(8.dp, 16.dp)) { style = it }
        Box(Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
            val state = rememberBottomSheetState(SheetValue.PartiallyExpanded, setOf(SheetValue.PartiallyExpanded, SheetValue.Expanded))
            BottomSheetScaffold(
                scaffoldState = rememberBottomSheetScaffoldState(state),
                sheetPeekHeight = 148.dp + LocalNavBar.current,
                sheetContainerColor = c.surfaceContainerHigh,
                sheetDragHandle = when (style) {
                    0 -> ({ BottomSheetDefaults.DragHandle() })
                    1 -> ({ BottomSheetDefaults.DragHandle(width = 96.dp, height = 8.dp, color = c.primary) })
                    2 -> ({ Box(Modifier.padding(vertical = 12.dp)) { Avatar(12, 48.dp, MaterialShapes.Cookie9Sided.toShape()) } })
                    else -> null
                },
                sheetContent = {
                    Column(Modifier.padding(top = if (style == 3) 16.dp else 0.dp, bottom = 8.dp + LocalNavBar.current)) {
                        repeat(3) { i ->
                            ListItem(colors = ListItemDefaults.colors(containerColor = Color.Transparent), leadingContent = { Avatar(i + 12) }) { Text(name(i + 12)) }
                        }
                    }
                },
            ) { PersonPhoto(12, Modifier.fillMaxSize(), zoom = 0.1f) }
        }
    }
}

private val Sheets = element(
    name = "Bottom sheet",
    icon = R.drawable.sym_bottom_sheets,
    keywords = "modal drawer panel drag handle scrim share",
    tile = {
        val state = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))
        LaunchedEffect(on) { if (on) state.expand() else state.hide() }
        val dim by animateFloatAsState(if (on) 1f else 0f, MaterialTheme.motionScheme.defaultEffectsSpec(), label = "dim")
        Box(Modifier.fillMaxSize()) {
            PersonPhoto(3, Modifier.fillMaxSize(), zoom = 0.1f)
            Scrim(null, onClick = null, alpha = { dim })
            BottomSheet(Modifier.align(Alignment.TopCenter), state, gesturesEnabled = false, backHandlerEnabled = false, dragHandle = null) {
                Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), Arrangement.spacedBy(14.dp), Alignment.CenterHorizontally) {
                    Box(Modifier.size(32.dp, 4.dp).background(MaterialTheme.colorScheme.onSurfaceVariant, CircleShape))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { repeat(3) { Avatar(it + 4, 40.dp) } }
                }
            }
        }
    },
) {
    specimen("ModalBottomSheet", "rememberBottomSheetState", "rememberModalBottomSheetState") {
        Flow {
            SheetOpener("Partial", R.drawable.sym_share, setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded)) { close ->
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    ShareSheet(close)
                    Column { repeat(6) { i -> ListItem(onClick = close, leadingContent = { Avatar(i + 5) }, supportingContent = { Text(note(i + 5)) }, colors = ListItemDefaults.colors(containerColor = Color.Transparent)) { Text(name(i + 5)) } } }
                }
            }
            SheetOpener("Full", R.drawable.sym_expand_content, setOf(SheetValue.Hidden, SheetValue.Expanded)) { close ->
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                    items(Sample.people.size) { i ->
                        SegmentedListItem(
                            onClick = close, shapes = ListItemDefaults.segmentedShapes(i, Sample.people.size),
                            leadingContent = { Avatar(i, 48.dp) }, supportingContent = { Text(note(i)) },
                        ) { Text(name(i)) }
                    }
                }
            }
        }
    }
    screen("BottomSheetScaffold", "sheetPeekHeight") { Player() }
    screen("BottomSheet", "Scrim") { InPlaceSheet() }
    extraScreen("BottomSheetDefaults.DragHandle", "sheetDragHandle") { Handles() }
    extra("Scrim", "ScrimDefaults", bleed = true) {
        var strength by remember { mutableFloatStateOf(0.6f) }
        Column {
            Box(Modifier.fillMaxWidth().height(280.dp)) {
                PersonPhoto(14, Modifier.fillMaxSize())
                val dim by animateFloatAsState(strength, MaterialTheme.motionScheme.fastEffectsSpec(), label = "dim")
                Scrim(name(14), onClick = { strength = if (strength > 0.5f) 0f else 1f }, alpha = { dim }, color = MaterialTheme.colorScheme.scrim)
            }
            Slider(strength, { strength = it }, Modifier.padding(24.dp, 12.dp))
        }
    }
}

val OverlayElements = listOf(Dialogs, Sheets)
