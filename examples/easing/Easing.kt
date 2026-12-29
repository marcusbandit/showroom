// Easing, from the Easing page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.easing.easing

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun EasingExample() {
    CurveCards()
}

@Composable
private fun CurveCards() {
    val clock = rememberInfiniteTransition(label = "curves").animateFloat(
        0f, 1f,
        infiniteRepeatable(
            keyframes {
                val end = RestBefore + 1500
                durationMillis = end + RestAfter
                0f at 0
                0f at RestBefore using LinearEasing
                1f at end
                1f at end + RestAfter
            },
        ),
        label = "curves",
    )
    val c = MaterialTheme.colorScheme
    Flow(gap = 8.dp) {
        Curves.flatMap { it.second }.forEach { curve ->
            Column(Modifier.width(88.dp), Arrangement.spacedBy(6.dp), Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(88.dp).clip(RoundedCornerShape(20.dp)).background(c.surfaceContainerHighest)
                        .plot(curve.easing, c.primary, c.tertiary, 3.dp) { clock.value },
                )
                Text(
                    curve.name.replace("Ease", "Ease\u200B").replace("Emphasized", "Emphasized\u200B").replace("Slow", "\u200BSlow").replace("Linear", "\u200BLinear"),
                    Modifier.heightIn(min = 32.dp), c.onSurfaceVariant, style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                )
            }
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

private fun Modifier.plot(easing: Easing, line: Color, dot: Color, width: Dp, at: () -> Float): Modifier = drawWithCache {
    val left = 8.dp.toPx()
    val run = size.width - left * 2
    val low = size.height * 0.83f
    val rise = size.height * 0.66f
    val curve = Path().apply {
        for (i in 0..90) {
            val x = i / 90f
            val y = low - rise * easing.transform(x)
            if (i == 0) moveTo(left, y) else lineTo(left + run * x, y)
        }
    }
    val stroke = Stroke(width.toPx(), cap = StrokeCap.Round)
    onDrawBehind {
        drawPath(curve, line, style = stroke)
        val t = at()
        drawCircle(dot, width.toPx() * 1.9f, Offset(left + run * t, low - rise * easing.transform(t)))
    }
}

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
