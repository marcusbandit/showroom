// EnterTransition.plus, from the Visibility page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.visibility.entertransitionplus

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun EnterTransitionPlusExample() {
    PairGrid(combined())
}

@Composable
private fun PairGrid(list: List<Reveal>) {
    val shown = remember { mutableStateListOf<Boolean>().apply { repeat(list.size) { add(true) } } }
    val scope = rememberCoroutineScope()
    Stack(gap = 20.dp) {
        Flow(gap = 12.dp) {
            list.forEachIndexed { i, p ->
                Column(Modifier.width(134.dp), Arrangement.spacedBy(6.dp), Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(112.dp).clip(RoundedCornerShape(28.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest)
                            .clickable { shown[i] = !shown[i] },
                        Alignment.Center,
                    ) {
                        androidx.compose.animation.AnimatedVisibility(shown[i], enter = p.enter, exit = p.exit) {
                            PersonPhoto(i + 2, Modifier.size(112.dp).clip(RoundedCornerShape(28.dp)), zoom = 0.4f)
                        }
                    }
                    Tag(p.name)
                }
            }
        }
        FilledIconButton(
            {
                val to = shown.count { it } <= shown.size / 2
                scope.launch { shown.indices.forEach { shown[it] = to; delay(50) } }
            },
            IconButtonDefaults.shapes(),
        ) { Sym(R.drawable.sym_visibility_fill, description = "Toggle all") }
    }
}

private class Reveal(val name: String, val enter: EnterTransition, val exit: ExitTransition)

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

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

@Composable
fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(remember(text) { text.wrappable() }, modifier, color = color, style = MaterialTheme.typography.labelMedium)

fun String.wrappable() = replace(Hump, "\u200B")

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun combined(): List<Reveal> {
    val m = MaterialTheme.motionScheme
    return remember(m) {
        val corner = TransformOrigin(0f, 1f)
        listOf(
            Reveal("fadeIn + scaleIn", fadeIn(m.defaultEffectsSpec()) + scaleIn(m.slowSpatialSpec(), 0.4f), fadeOut(m.defaultEffectsSpec()) + scaleOut(m.defaultSpatialSpec(), 1.4f)),
            Reveal("fadeIn + slideIn", fadeIn(m.defaultEffectsSpec()) + slideInVertically(m.slowSpatialSpec()) { it / 2 }, fadeOut(m.defaultEffectsSpec()) + slideOutVertically(m.slowSpatialSpec()) { -it / 2 }),
            Reveal("scaleIn + slideIn", scaleIn(m.slowSpatialSpec(), 0f, corner) + slideInHorizontally(m.slowSpatialSpec()) { -it / 2 }, scaleOut(m.defaultSpatialSpec(), 0f, corner) + slideOutHorizontally(m.slowSpatialSpec()) { -it / 2 }),
            Reveal("expandIn + fadeIn", expandIn(m.slowSpatialSpec(), Alignment.BottomEnd) + fadeIn(m.slowEffectsSpec()), shrinkOut(m.slowSpatialSpec(), Alignment.TopStart) + fadeOut(m.slowEffectsSpec())),
        )
    }
}

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")
