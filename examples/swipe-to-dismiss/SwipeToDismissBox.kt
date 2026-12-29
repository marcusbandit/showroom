// SwipeToDismissBox, from the Swipe to dismiss page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.swipetodismiss.swipetodismissbox

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import com.marcusrosado.showroom.R
import kotlin.math.abs
import kotlinx.coroutines.delay

@Composable
fun SwipeToDismissBoxExample() {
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

data class Mail(val from: String, val subject: String, val snippet: String, val time: String)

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

private fun SwipeToDismissBoxState.travel() = if (dismissDirection == SwipeToDismissBoxValue.Settled) 0f else requireOffset()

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

private class SwipeSide(val icon: Int, val rest: Color, val armed: Color, val onArmed: Color, val shape: RoundedPolygon)

@Composable
private fun Modifier.blob(from: RoundedPolygon, to: RoundedPolygon, color: Color, progress: () -> Float): Modifier {
    val morph = remember(from, to) { Morph(from, to) }
    val path = remember { Path() }
    return drawBehind {
        morph.toPath(progress(), path)
        scale(size.width, size.height, Offset.Zero) { drawPath(path, color) }
    }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun archiveSide() = MaterialTheme.colorScheme.run {
    SwipeSide(R.drawable.sym_archive_fill, tertiaryContainer, tertiary, onTertiary, MaterialShapes.Cookie9Sided)
}

@Composable
private fun deleteSide() = MaterialTheme.colorScheme.run {
    SwipeSide(R.drawable.sym_delete_fill, errorContainer, error, onError, MaterialShapes.SoftBurst)
}

@Composable
private fun swipedShape(state: SwipeToDismissBoxState, rest: Dp = 4.dp): Shape {
    val away by remember(state) { derivedStateOf { state.dismissDirection != SwipeToDismissBoxValue.Settled } }
    val corner by animateDpAsState(if (away) 28.dp else rest, MaterialTheme.motionScheme.fastSpatialSpec(), label = "corner")
    return RoundedCornerShape(corner.coerceAtLeast(0.dp))
}

@Composable
private fun Avatar(index: Int, size: Dp = 40.dp, shape: Shape = CircleShape) =
    PersonPhoto(index, Modifier.size(size).clip(shape), zoom = 0.75f)

@Composable
fun PersonPhoto(index: Int, modifier: Modifier = Modifier, zoom: Float = 0f, contentDescription: String? = null) =
    Nobody(index, modifier, contentDescription)

@Composable
private fun Nobody(index: Int, modifier: Modifier, contentDescription: String?) {
    val c = MaterialTheme.colorScheme
    val (back, front) = when (index.mod(4)) {
        0 -> c.primaryContainer to c.onPrimaryContainer
        1 -> c.tertiaryContainer to c.onTertiaryContainer
        2 -> c.secondaryContainer to c.onSecondaryContainer
        else -> c.primaryFixedDim to c.onPrimaryFixedVariant
    }
    Box(modifier.background(back).clipToBounds(), contentAlignment = Alignment.Center) {
        Icon(
            painterResource(R.drawable.sym_person_fill), contentDescription,
            Modifier.fillMaxSize(0.6f), tint = front.copy(alpha = 0.7f),
        )
    }
}

private val Threshold = 56.dp

object Sample {
    val mails: List<Mail> = listOf(
        Mail(
            "Emma",
            "Meeting moved to 14:00",
            "We pushed the weekly call back by an hour today.",
            "16:40"
        ),
        Mail(
            "Payroll",
            "Statement for November",
            "Your monthly pay statement is ready to view in your account.",
            "14:15"
        ),
        Mail(
            "Clara",
            "Photos from Tuesday",
            "I added the pictures from the site visit to the shared folder.",
            "11:30"
        ),
        Mail(
            "IT",
            "Password changed",
            "Your account password was updated from a new browser.",
            "09:05"
        ),
        Mail(
            "Hannah",
            "Lunch tomorrow",
            "Let me know if noon works to grab lunch near the office.",
            "Yesterday"
        ),
        Mail(
            "Calendar",
            "Appointment reminder",
            "Your dentist appointment is scheduled for Thursday at 10:00.",
            "Yesterday"
        ),
        Mail(
            "Julia",
            "Office event photos",
            "Here are the photos from last week if you want to save them.",
            "Dec 21"
        ),
        Mail(
            "Billing",
            "Invoice for November",
            "Your November invoice is attached and due on the first of the month.",
            "Dec 20"
        ),
        Mail(
            "Nina",
            "Updated schedule",
            "I sent over the revised dates for next month.",
            "Dec 19"
        ),
        Mail(
            "Support",
            "Ticket closed",
            "Your request has been marked as resolved.",
            "Dec 17"
        )
    )
}
