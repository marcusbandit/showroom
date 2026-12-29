// fastEffectsSpec, from the Spring page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.spring.fasteffectsspec

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun FastEffectsSpecExample() {
    SchemeRace(start = true) { on, speed, scheme, color, modifier ->
        val at = animateFloatAsState(if (on) 1f else 0f, speed.effects(scheme), label = "effects")
        val from = MaterialTheme.colorScheme.surfaceContainerHighest
        Box(
            modifier.padding(horizontal = 6.dp).height(36.dp).clip(CircleShape)
                .drawBehind { drawRect(lerp(from, color, at.value.coerceIn(0f, 1f))) },
        )
    }
}

@Composable
private fun SchemeRace(start: Boolean = false, lane: @Composable (Boolean, Speed, MotionScheme, Color, Modifier) -> Unit) {
    var on by remember { mutableStateOf(start) }
    Stack(Modifier.widthIn(max = 560.dp).fillMaxWidth(), gap = 20.dp) {
        listOf(MotionScheme.expressive() to "Expressive", MotionScheme.standard() to "Standard").forEach { (scheme, name) ->
            val color = if (name == "Expressive") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
            Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
                Text(name, style = MaterialTheme.typography.titleMediumEmphasized, color = color)
                Speeds.forEach { speed ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Tag(speed.name, Modifier.width(60.dp))
                        lane(on, speed, scheme, color, Modifier.weight(1f))
                    }
                }
            }
        }
        PlayButton { on = !on }
    }
}

private class Speed(val name: String, val spatial: (MotionScheme) -> FiniteAnimationSpec<Float>, val effects: (MotionScheme) -> FiniteAnimationSpec<Float>)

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
private fun PlayButton(onClick: () -> Unit) =
    FilledIconButton(onClick, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_play_arrow_fill, description = "Play") }

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")

private val Speeds = listOf(
    Speed("Fast", { it.fastSpatialSpec() }, { it.fastEffectsSpec() }),
    Speed("Default", { it.defaultSpatialSpec() }, { it.defaultEffectsSpec() }),
    Speed("Slow", { it.slowSpatialSpec() }, { it.slowEffectsSpec() }),
)
