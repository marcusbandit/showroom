package com.marcusrosado.showroom.scenes

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.scene
import com.marcusrosado.showroom.ui.BackButton
import com.marcusrosado.showroom.ui.PersonPhoto
import com.marcusrosado.showroom.ui.Sym
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Stable
private class Message(val id: Int, val mine: Boolean, val text: String, val photo: Int? = null, val fresh: Boolean = false) {
    var reaction by mutableStateOf<Int?>(null)
}

private val Reactions = listOf(
    R.drawable.sym_favorite_fill to "Love", R.drawable.sym_thumb_up_fill to "Like", R.drawable.sym_sentiment_very_satisfied_fill to "Laugh",
    R.drawable.sym_celebration_fill to "Celebrate", R.drawable.sym_local_fire_department_fill to "Fire",
)

private const val Friend = 2

@Composable
private fun MessagesApp() {
    // Newest first, because the list grows from the bottom.
    val messages = remember {
        mutableStateListOf<Message>().apply {
            Sample.chat.forEachIndexed { i, c -> add(0, Message(i, c.fromMe, c.text)) }
            add(4, Message(100, false, "", photo = Friend + 3))
            this[2].reaction = 0
        }
    }
    var typing by remember { mutableStateOf(false) }
    var muted by remember { mutableStateOf(false) }
    var held by remember { mutableStateOf<Int?>(null) }
    var said by remember { mutableIntStateOf(0) }
    val turn = remember { Mutex() }
    val scope = rememberCoroutineScope()
    val list = rememberLazyListState()
    val haptics = LocalHapticFeedback.current
    BackHandler(held != null) { held = null }

    fun send(text: String, photo: Int? = null) {
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        held = null
        messages.add(0, Message(200 + said * 2, true, text, photo, fresh = true))
        val reply = Message(201 + said * 2, false, Sample.replies[said % Sample.replies.size], fresh = true)
        said++
        scope.launch {
            list.animateScrollToItem(0)
        }
        scope.launch {
            // Answers come one at a time however fast the questions do.
            turn.withLock {
                delay(700)
                typing = true
                delay(1900)
                typing = false
                messages.add(0, reply)
                if (!muted) haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PersonPhoto(Friend, Modifier.size(44.dp).shifting(if (typing) 1 else 0, HeaderShapes), zoom = 0.7f)
                        Spacer(Modifier.width(12.dp))
                        Text(Sample.people[Friend].name, style = MaterialTheme.typography.titleLargeEmphasized, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                },
                navigationIcon = { BackButton() },
                actions = {
                    FilledTonalIconToggleButton(muted, { muted = it }, IconButtonDefaults.toggleableShapes()) {
                        Sym(if (muted) R.drawable.sym_notifications_off_fill else R.drawable.sym_notifications, description = "Mute")
                    }
                    Spacer(Modifier.width(8.dp))
                },
            )
        },
        bottomBar = { Composer(onSend = { send(it) }, onPhoto = { send("", photo = Friend + 4 + said) }) },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
            val widest = (maxWidth * 0.76f).coerceAtMost(420.dp)
            LazyColumn(
                state = list,
                reverseLayout = true,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            ) {
                item(key = "typing") {
                    AnimatedVisibility(
                        typing,
                        enter = expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) + scaleIn(MaterialTheme.motionScheme.defaultSpatialSpec(), 0.4f, TransformOrigin(0f, 1f)),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        Row(Modifier.padding(top = 8.dp), Arrangement.spacedBy(8.dp), Alignment.Bottom) {
                            PersonPhoto(Friend, Modifier.size(32.dp).clip(CircleShape), zoom = 0.7f)
                            Typing()
                        }
                    }
                }
                itemsIndexed(messages, key = { _, m -> m.id }) { i, m ->
                    Bubble(
                        m, widest,
                        before = messages.getOrNull(i + 1)?.mine == m.mine,
                        after = messages.getOrNull(i - 1)?.mine == m.mine,
                        held = held == m.id,
                        onHold = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            held = if (held == m.id) null else m.id
                        },
                        onTap = { held = null },
                        onReact = { r ->
                            m.reaction = if (m.reaction == r) null else r
                            haptics.performHapticFeedback(if (m.reaction == null) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn)
                            held = null
                        },
                        modifier = Modifier.animateItem(placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec()),
                    )
                }
            }
        }
    }
}

private val HeaderShapes = listOf(MaterialShapes.Circle, MaterialShapes.Cookie9Sided)
private val DotShapes = listOf(
    MaterialShapes.Circle, MaterialShapes.Cookie4Sided, MaterialShapes.Sunny, MaterialShapes.Clover4Leaf, MaterialShapes.Pentagon,
)
private val SendShapes = listOf(MaterialShapes.Circle, MaterialShapes.Cookie9Sided)

/** Three shapes that take turns to jump and change. */
@Composable
private fun Typing() {
    var step by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { while (isActive) { delay(210); step++ } }
    Row(
        Modifier.clip(RoundedCornerShape(24.dp, 24.dp, 24.dp, 6.dp)).background(MaterialTheme.colorScheme.tertiaryContainer)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        Arrangement.spacedBy(8.dp),
    ) {
        repeat(3) { i ->
            val up by animateFloatAsState(if (step % 3 == i) 1f else 0f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "up")
            Box(
                Modifier.size(14.dp).graphicsLayer {
                    translationY = -5.dp.toPx() * up
                    scaleX = 1f + 0.25f * up
                    scaleY = 1f + 0.25f * up
                }.shifting((step + 2 - i) / 3, DotShapes).background(MaterialTheme.colorScheme.onTertiaryContainer),
            )
        }
    }
}

@Composable
private fun bubbleShape(mine: Boolean, before: Boolean, after: Boolean): Shape {
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Dp>()
    val top by animateDpAsState(if (before) 6.dp else 24.dp, spec, label = "top")
    val bottom by animateDpAsState(if (after) 6.dp else 24.dp, spec, label = "bottom")
    val a = top.coerceAtLeast(0.dp)
    val b = bottom.coerceAtLeast(0.dp)
    return if (mine) RoundedCornerShape(24.dp, a, b, 24.dp) else RoundedCornerShape(a, 24.dp, 24.dp, b)
}

@Composable
private fun Bubble(
    m: Message,
    widest: Dp,
    before: Boolean,
    after: Boolean,
    held: Boolean,
    onHold: () -> Unit,
    onTap: () -> Unit,
    onReact: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = MaterialTheme.motionScheme
    val c = MaterialTheme.colorScheme
    var shown by remember { mutableStateOf(!m.fresh) }
    LaunchedEffect(Unit) { shown = true }
    val grow by animateFloatAsState(if (shown) 1f else 0.3f, motion.defaultSpatialSpec(), label = "grow")
    val lift by animateFloatAsState(if (held) 1.04f else 1f, motion.fastSpatialSpec(), label = "lift")
    val origin = TransformOrigin(if (m.mine) 1f else 0f, 1f)
    Column(
        modifier.fillMaxWidth().padding(top = if (before) 3.dp else 12.dp)
            .graphicsLayer { val s = grow * lift; scaleX = s; scaleY = s; transformOrigin = origin },
        horizontalAlignment = if (m.mine) Alignment.End else Alignment.Start,
    ) {
        AnimatedVisibility(
            held,
            enter = expandVertically(motion.defaultSpatialSpec()) + scaleIn(motion.defaultSpatialSpec(), 0.5f, origin),
            exit = shrinkVertically() + scaleOut(targetScale = 0.6f, transformOrigin = origin) + fadeOut(),
        ) {
            HorizontalFloatingToolbar(
                true, Modifier.padding(bottom = 8.dp, start = if (m.mine) 0.dp else 40.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
            ) {
                Reactions.forEachIndexed { i, (icon, name) ->
                    val pop = remember { Animatable(0f) }
                    val spec = motion.defaultSpatialSpec<Float>()
                    LaunchedEffect(Unit) { delay(40L * i); pop.animateTo(1f, spec) }
                    IconToggleButton(
                        m.reaction == i, { onReact(i) },
                        Modifier.weight(1f, fill = false).graphicsLayer { scaleX = pop.value; scaleY = pop.value },
                        colors = IconButtonDefaults.iconToggleButtonColors(checkedContentColor = c.primary),
                    ) { Sym(icon, description = name) }
                }
            }
        }
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!m.mine) {
                if (after) Spacer(Modifier.width(32.dp))
                else PersonPhoto(Friend, Modifier.size(32.dp).clip(CircleShape), zoom = 0.7f)
            }
            Box(Modifier.padding(bottom = if (m.reaction != null) 14.dp else 0.dp)) {
                val shape = bubbleShape(m.mine, before, after)
                Surface(
                    Modifier.widthIn(max = widest).clip(shape).combinedClickable(onLongClick = onHold, onClick = onTap),
                    shape = shape,
                    color = if (m.mine) c.primary else c.surfaceContainerHighest,
                ) {
                    if (m.photo != null) {
                        PersonPhoto(m.photo, Modifier.widthIn(max = 260.dp).fillMaxWidth().aspectRatio(0.82f))
                    } else {
                        Text(m.text, Modifier.padding(horizontal = 16.dp, vertical = 11.dp), style = MaterialTheme.typography.bodyLarge)
                    }
                }
                AnimatedContent(
                    m.reaction,
                    Modifier.align(if (m.mine) Alignment.BottomStart else Alignment.BottomEnd).offset(x = if (m.mine) (-8).dp else 8.dp, y = 14.dp),
                    transitionSpec = { scaleIn(motion.defaultSpatialSpec(), 0f) togetherWith scaleOut() },
                    label = "reaction",
                ) { r ->
                    if (r != null) {
                        Box(
                            Modifier.size(32.dp).clip(MaterialShapes.Cookie9Sided.toShape()).background(c.surface).padding(2.dp)
                                .clip(MaterialShapes.Cookie9Sided.toShape()).background(c.tertiaryContainer),
                            Alignment.Center,
                        ) { Sym(Reactions[r].first, Modifier.size(16.dp), Reactions[r].second, c.onTertiaryContainer) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Composer(onSend: (String) -> Unit, onPhoto: () -> Unit) {
    val field = rememberTextFieldState()
    val written = field.text.isNotBlank()
    val motion = MaterialTheme.motionScheme
    Column(Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))) {
        AnimatedVisibility(!written, enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp), Arrangement.spacedBy(8.dp)) {
                Sample.quickReplies.forEach { q -> SuggestionChip({ onSend(q) }, { Text(q) }, shape = CircleShape) }
            }
        }
        Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 12.dp), Arrangement.spacedBy(8.dp), Alignment.Bottom) {
            TextField(
                state = field,
                modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                placeholder = { Text("Message") },
                lineLimits = TextFieldLineLimits.MultiLine(1, 4),
                shape = RoundedCornerShape(28.dp),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
            )
            val turn by animateFloatAsState(if (written) 90f else 0f, motion.defaultSpatialSpec(), label = "turn")
            Surface(
                onClick = {
                    if (written) {
                        onSend(field.text.toString().trim())
                        field.clearText()
                    } else onPhoto()
                },
                modifier = Modifier.size(56.dp).shifting(if (written) 1 else 0, SendShapes, { turn }),
                color = if (written) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
            ) {
                AnimatedContent(written, transitionSpec = { scaleIn(motion.fastSpatialSpec()) togetherWith scaleOut() }, contentAlignment = Alignment.Center, label = "send") {
                    Box(Modifier.size(56.dp), Alignment.Center) {
                        Sym(if (it) R.drawable.sym_send_fill else R.drawable.sym_add_photo_alternate, description = if (it) "Send" else "Photo")
                    }
                }
            }
        }
    }
}

internal val MessagesScene = scene(
    name = "Messages",
    icon = R.drawable.sym_chat,
    keywords = "chat conversation bubbles typing sms",
    tile = {
        val step = beat % 4
        val round = beat / 4 % 4
        val motion = MaterialTheme.motionScheme
        val question = remember(round) { Message(0, true, Sample.quickReplies[round]) }
        val answer = remember(round) { Message(1, false, Sample.replies[listOf(0, 1, 5, 6)[round]]) }
        answer.reaction = if (step == 3) round else null
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp), Arrangement.Bottom) {
            Bubble(remember { Message(2, false, Sample.replies[6]) }, 260.dp, false, false, false, {}, {}, {})
            AnimatedContent(
                round, transitionSpec = { scaleIn(motion.defaultSpatialSpec(), 0.4f, TransformOrigin(1f, 1f)) togetherWith fadeOut() }, label = "question",
            ) { Bubble(if (it == round) question else Message(0, true, Sample.quickReplies[it]), 260.dp, false, false, false, {}, {}, {}) }
            Box(Modifier.fillMaxWidth().heightIn(min = 76.dp), Alignment.TopStart) {
                AnimatedContent(
                    step.coerceAtMost(2),
                    transitionSpec = { scaleIn(motion.defaultSpatialSpec(), 0.4f, TransformOrigin(0f, 1f)) togetherWith fadeOut() },
                    label = "answer",
                ) {
                    when (it) {
                        0 -> Spacer(Modifier.fillMaxWidth())
                        1 -> Row(Modifier.fillMaxWidth().padding(top = 8.dp), Arrangement.spacedBy(8.dp), Alignment.Bottom) {
                            PersonPhoto(Friend, Modifier.size(32.dp).clip(CircleShape), zoom = 0.7f)
                            Typing()
                        }
                        else -> Bubble(answer, 260.dp, false, false, false, {}, {}, {})
                    }
                }
            }
        }
    },
) { MessagesApp() }
