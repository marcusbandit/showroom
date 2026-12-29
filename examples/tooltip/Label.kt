// Label, from the Tooltip page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.tooltip.label

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun LabelExample() {
    val state = rememberSliderState(40f, trackRange = 0f..100f)
    val touch = remember { MutableInteractionSource() }
    Slider(
        state = state,
        onValueChange = { state.value = it },
        modifier = Modifier.widthIn(max = 420.dp),
        interactionSource = touch,
        thumb = {
            Label(
                label = { PlainTooltip(caretShape = TooltipDefaults.caretShape()) { Text("${state.value.roundToInt()}") } },
                interactionSource = touch,
            ) { SliderDefaults.Thumb(touch) }
        },
    )
}
