// expandedRatio, from the Button group page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.buttongroup.expandedratio

import androidx.annotation.DrawableRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlinx.coroutines.delay

@Composable
fun ExpandedRatioExample() {
    Stack(Modifier.widthIn(max = 480.dp)) {
        listOf(0f, 0.15f, 0.5f, 1f).forEach { ratio ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Tag("$ratio", Modifier.width(40.dp))
                SqueezeRow(ButtonDefaults.MediumContainerHeight, ratio = ratio, limit = 120.dp)
            }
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
fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(remember(text) { text.wrappable() }, modifier, color = color, style = MaterialTheme.typography.labelMedium)

fun String.wrappable() = replace(Hump, "\u200B")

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

private class Act(val label: String, val icon: Int, val fill: Int = icon)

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
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")

private val Ways = listOf(
    Act("Walk", R.drawable.sym_directions_walk),
    Act("Bike", R.drawable.sym_directions_bike),
    Act("Train", R.drawable.sym_train, R.drawable.sym_train_fill),
    Act("Car", R.drawable.sym_directions_car, R.drawable.sym_directions_car_fill),
)
