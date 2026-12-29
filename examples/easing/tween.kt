// tween, from the Easing page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.easing.tween

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun TweenExample() {
    EasingRace()
}

@Composable
private fun EasingRace() {
    var group by remember { mutableIntStateOf(0) }
    val clock = remember { Animatable(0f) }
    var runs by remember { mutableIntStateOf(0) }
    val c = MaterialTheme.colorScheme
    LaunchedEffect(group, runs) { clock.loop(1500) }
    Stack(Modifier.widthIn(max = 560.dp).fillMaxWidth(), gap = 16.dp) {
        Choice(Curves.map { it.first }, group) { group = it }
        Column(Modifier.fillMaxWidth().quietClick { runs++ }.padding(vertical = 4.dp), Arrangement.spacedBy(2.dp)) {
            Curves[group].second.forEachIndexed { i, curve ->
                val color = listOf(c.primary, c.tertiary, c.secondary)[i % 3]
                Tag(curve.name)
                Box(
                    Modifier.fillMaxWidth().height(22.dp).drawBehind {
                        val r = 9.dp.toPx()
                        val room = size.width * 0.2f
                        val run = size.width - room * 2
                        val y = size.height / 2
                        drawLine(c.surfaceContainerHighest, Offset(room, y), Offset(room + run, y), 4.dp.toPx(), StrokeCap.Round)
                        val x = room + run * curve.easing.transform(clock.value)
                        // Where it was a moment ago, drawn fainter, shows the speed.
                        for (k in 5 downTo 1) {
                            val before = room + run * curve.easing.transform((clock.value - k * 0.012f).coerceAtLeast(0f))
                            drawCircle(color.copy(alpha = 0.16f), r * (1f - k * 0.08f), Offset(before, y))
                        }
                        drawCircle(color, r, Offset(x, y))
                    },
                )
            }
        }
    }
}

private suspend fun Animatable<Float, AnimationVector1D>.loop(millis: Int) {
    while (true) {
        snapTo(0f)
        delay(RestBefore.toLong())
        animateTo(1f, tween(millis, easing = LinearEasing))
        delay(RestAfter.toLong())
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
private fun Choice(names: List<String>, picked: Int, onPick: (Int) -> Unit) {
    Flow(gap = ButtonGroupDefaults.ConnectedSpaceBetween) {
        names.forEachIndexed { i, name ->
            ToggleButton(
                i == picked, { onPick(i) },
                shapes = when (i) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    names.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
            ) { Text(name) }
        }
    }
}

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

private class Curve(val name: String, val easing: Easing)

@Composable
fun Modifier.quietClick(onClick: () -> Unit) = clickable(interactionSource = null, indication = null, onClick = onClick)

@Composable
fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(remember(text) { text.wrappable() }, modifier, color = color, style = MaterialTheme.typography.labelMedium)

fun String.wrappable() = replace(Hump, "\u200B")

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")

private val Curves: List<Pair<String, List<Curve>>> by lazy {
    listOf(
        "Material" to listOf(
            Curve("Emphasized", CubicBezierEasing(0.2f, 0f, 0f, 1f)),
            Curve("Emphasized accelerate", CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)),
            Curve("Emphasized decelerate", CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)),
            Curve("Standard accelerate", CubicBezierEasing(0.3f, 0f, 1f, 1f)),
            Curve("Standard decelerate", CubicBezierEasing(0f, 0f, 0f, 1f)),
            Curve("FastOutSlowIn", FastOutSlowInEasing),
            Curve("LinearOutSlowIn", LinearOutSlowInEasing),
            Curve("FastOutLinearIn", FastOutLinearInEasing),
            Curve("Linear", LinearEasing),
        ),
        "In" to listOf(
            Curve("EaseIn", EaseIn), Curve("EaseInSine", EaseInSine), Curve("EaseInQuad", EaseInQuad),
            Curve("EaseInCubic", EaseInCubic), Curve("EaseInQuart", EaseInQuart), Curve("EaseInQuint", EaseInQuint),
            Curve("EaseInExpo", EaseInExpo), Curve("EaseInCirc", EaseInCirc), Curve("EaseInBack", EaseInBack),
            Curve("EaseInElastic", EaseInElastic), Curve("EaseInBounce", EaseInBounce),
        ),
        "Out" to listOf(
            Curve("EaseOut", EaseOut), Curve("EaseOutSine", EaseOutSine), Curve("EaseOutQuad", EaseOutQuad),
            Curve("EaseOutCubic", EaseOutCubic), Curve("EaseOutQuart", EaseOutQuart), Curve("EaseOutQuint", EaseOutQuint),
            Curve("EaseOutExpo", EaseOutExpo), Curve("EaseOutCirc", EaseOutCirc), Curve("EaseOutBack", EaseOutBack),
            Curve("EaseOutElastic", EaseOutElastic), Curve("EaseOutBounce", EaseOutBounce),
        ),
        "In out" to listOf(
            Curve("Ease", Ease),
            Curve("EaseInOut", EaseInOut), Curve("EaseInOutSine", EaseInOutSine), Curve("EaseInOutQuad", EaseInOutQuad),
            Curve("EaseInOutCubic", EaseInOutCubic), Curve("EaseInOutQuart", EaseInOutQuart), Curve("EaseInOutQuint", EaseInOutQuint),
            Curve("EaseInOutExpo", EaseInOutExpo), Curve("EaseInOutCirc", EaseInOutCirc), Curve("EaseInOutBack", EaseInOutBack),
            Curve("EaseInOutElastic", EaseInOutElastic), Curve("EaseInOutBounce", EaseInOutBounce),
        ),
    )
}

private const val RestBefore = 250

private const val RestAfter = 900
