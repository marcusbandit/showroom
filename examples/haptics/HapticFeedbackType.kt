// HapticFeedbackType, from the Haptics page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.haptics.hapticfeedbacktype

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlinx.coroutines.launch

@Composable
fun HapticFeedbackTypeExample() {
    Flow(gap = 12.dp) { Buzzes.forEach { BuzzButton(it) } }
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

private class Buzz(val name: String, val type: HapticFeedbackType, val icon: Int, val kicks: List<Float>)

@Composable
private fun BuzzButton(buzz: Buzz) {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val shake = remember { Animatable(0f) }
    Column(Modifier.width(134.dp), Arrangement.spacedBy(6.dp), Alignment.CenterHorizontally) {
        FilledTonalIconButton(
            {
                haptics.performHapticFeedback(buzz.type)
                scope.launch {
                    shake.snapTo(0f)
                    // Each kick is a push on the same spring, as strong as the buzz feels.
                    buzz.kicks.forEach { shake.animateTo(it * 0.5f, spring(0.5f, 6000f), it * 60f) }
                    shake.animateTo(0f, spring(0.18f, 1600f))
                }
            },
            IconButtonDefaults.shapes(), Modifier.size(72.dp),
        ) { Sym(buzz.icon, Modifier.size(30.dp).graphicsLayer { rotationZ = shake.value * 36f }, buzz.name) }
        Text(
            buzz.name.wrappable(), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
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

fun String.wrappable() = replace(Hump, "\u200B")

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")

private val Buzzes = listOf(
    Buzz("Confirm", HapticFeedbackType.Confirm, R.drawable.sym_check, listOf(0.4f, 1f)),
    Buzz("Reject", HapticFeedbackType.Reject, R.drawable.sym_close, listOf(1f, -1f, 1f)),
    Buzz("LongPress", HapticFeedbackType.LongPress, R.drawable.sym_touch_long, listOf(1f)),
    Buzz("ToggleOn", HapticFeedbackType.ToggleOn, R.drawable.sym_toggle_on, listOf(0.7f)),
    Buzz("ToggleOff", HapticFeedbackType.ToggleOff, R.drawable.sym_toggle_off, listOf(-0.5f)),
    Buzz("ContextClick", HapticFeedbackType.ContextClick, R.drawable.sym_right_click, listOf(0.6f)),
    Buzz("VirtualKey", HapticFeedbackType.VirtualKey, R.drawable.sym_smart_button, listOf(0.6f)),
    Buzz("KeyboardTap", HapticFeedbackType.KeyboardTap, R.drawable.sym_keyboard, listOf(0.4f)),
    Buzz("TextHandleMove", HapticFeedbackType.TextHandleMove, R.drawable.sym_text_select_move_forward_character, listOf(0.25f)),
    Buzz("SegmentTick", HapticFeedbackType.SegmentTick, R.drawable.sym_linear_scale, listOf(0.35f)),
    Buzz("SegmentFrequentTick", HapticFeedbackType.SegmentFrequentTick, R.drawable.sym_more_horiz, listOf(0.2f)),
    Buzz("GestureThresholdActivate", HapticFeedbackType.GestureThresholdActivate, R.drawable.sym_swipe_up, listOf(0.6f)),
    Buzz("GestureEnd", HapticFeedbackType.GestureEnd, R.drawable.sym_do_not_touch, listOf(-0.4f)),
)
