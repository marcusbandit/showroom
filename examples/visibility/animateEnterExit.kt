// animateEnterExit, from the Visibility page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.visibility.animateenterexit

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun AnimateEnterExitExample() {
    var show by remember { mutableStateOf(true) }
    val m = MaterialTheme.motionScheme
    Stack(gap = 20.dp) {
        Box(Modifier.widthIn(max = 420.dp).fillMaxWidth().height(220.dp)) {
            androidx.compose.animation.AnimatedVisibility(show, enter = fadeIn(), exit = fadeOut()) {
                Row(Modifier.fillMaxSize(), Arrangement.spacedBy(8.dp)) {
                    repeat(4) { i ->
                        val up = if (i % 2 == 0) 1 else -1
                        PersonPhoto(
                            i + 8,
                            Modifier.weight(1f).fillMaxHeight().animateEnterExit(
                                slideInVertically(spring(0.6f, 260f - i * 45f, IntOffset(1, 1))) { it * up },
                                slideOutVertically(m.slowSpatialSpec()) { it * up },
                            ).clip(CircleShape),
                            zoom = 0.2f,
                        )
                    }
                }
            }
        }
        FilledIconToggleButton(show, { show = it }, IconButtonDefaults.toggleableShapes()) {
            Sym(if (show) R.drawable.sym_visibility_fill else R.drawable.sym_visibility_off, description = "Toggle")
        }
    }
}

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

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
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)
