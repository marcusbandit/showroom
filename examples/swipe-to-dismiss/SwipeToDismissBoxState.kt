// SwipeToDismissBoxState, from the Swipe to dismiss page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.swipetodismiss.swipetodismissboxstate

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import com.marcusrosado.showroom.R
import kotlin.math.abs
import kotlinx.coroutines.launch

@Composable
fun SwipeToDismissBoxStateExample() {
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
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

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

private fun note(index: Int) = Sample.people[index.mod(Sample.people.size)].note

data class Person(val name: String, val note: String)

private fun name(index: Int) = Sample.people[index.mod(Sample.people.size)].name

@Composable
fun Flow(
    modifier: Modifier = Modifier,
    gap: Dp = 12.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable FlowRowScope.() -> Unit,
) = FlowRow(
    modifier,
    horizontalArrangement = Arrangement.spacedBy(gap, align),
    verticalArrangement = Arrangement.spacedBy(gap),
    itemVerticalAlignment = Alignment.CenterVertically,
    content = content,
)

private val Threshold = 56.dp

object Sample {
    val people: List<Person> = listOf(
        Person("Emma", "555 0104"),
        Person("David", "555 0112"),
        Person("Clara", "555 0119"),
        Person("Sam", "555 0123"),
        Person("Hannah", "555 0136"),
        Person("Ben", "555 0141"),
        Person("Julia", "555 0148"),
        Person("Mark", "555 0152"),
        Person("Nina", "555 0159"),
        Person("Alex", "555 0164"),
        Person("Laura", "555 0171"),
        Person("Tom", "555 0178"),
        Person("Grace", "555 0183"),
        Person("Owen", "555 0189"),
        Person("Kate", "555 0192"),
        Person("Paul", "555 0197")
    )
}
