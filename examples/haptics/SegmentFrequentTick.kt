// SegmentFrequentTick, from the Haptics page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.haptics.segmentfrequenttick

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun SegmentFrequentTickExample() {
    TickSlider(100, HapticFeedbackType.SegmentFrequentTick)
}

@Composable
private fun TickSlider(steps: Int, type: HapticFeedbackType) {
    val haptics = LocalHapticFeedback.current
    var at by remember { mutableFloatStateOf(0f) }
    var last by remember { mutableIntStateOf(0) }
    Row(Modifier.widthIn(max = 460.dp).fillMaxWidth(), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
        Slider(
            at,
            {
                at = it
                val step = it.roundToInt()
                if (step != last) {
                    last = step
                    haptics.performHapticFeedback(type)
                }
            },
            Modifier.weight(1f), valueRange = 0f..steps.toFloat(), steps = if (steps <= 10) steps - 1 else 0,
        )
        Box(Modifier.width(56.dp), Alignment.CenterEnd) { RollingNumber(last, MaterialTheme.typography.headlineSmallEmphasized) }
    }
}

@Composable
private fun RollingNumber(value: Int, style: TextStyle, color: Color = LocalContentColor.current) {
    val motion = MaterialTheme.motionScheme
    val text = value.toString()
    Row(Modifier.clipToBounds()) {
        text.forEachIndexed { i, digit ->
            // Counted from the right, so the ones stay the ones when a digit is added.
            key(text.length - i) {
                AnimatedContent(
                    digit to value,
                    transitionSpec = {
                        val up = if (targetState.second >= initialState.second) 1 else -1
                        (slideInVertically(motion.defaultSpatialSpec()) { it * up } + fadeIn(motion.fastEffectsSpec())) togetherWith
                            (slideOutVertically(motion.defaultSpatialSpec()) { -it * up } + fadeOut(motion.fastEffectsSpec())) using SizeTransform(false)
                    },
                    contentKey = { it.first },
                    label = "digit",
                ) { (d, _) -> Text(d.toString(), color = color, style = style) }
            }
        }
    }
}
