package com.marcusrosado.showroom.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.element
import com.marcusrosado.showroom.ui.Flow
import com.marcusrosado.showroom.ui.Stack
import com.marcusrosado.showroom.ui.Sym
import com.marcusrosado.showroom.ui.Tag

private val Sizes: List<Pair<String, Dp>>
    @Composable get() = listOf(
        "XS" to ButtonDefaults.ExtraSmallContainerHeight,
        "S" to ButtonDefaults.MinHeight,
        "M" to ButtonDefaults.MediumContainerHeight,
        "L" to ButtonDefaults.LargeContainerHeight,
        "XL" to ButtonDefaults.ExtraLargeContainerHeight,
    )

private val Buttons = element(
    name = "Button",
    icon = R.drawable.sym_smart_button,
    keywords = "cta filled tonal outlined text elevated",
    tile = {
        val icon = if (on) R.drawable.sym_check else R.drawable.sym_favorite
        Stack(gap = 8.dp) {
            Button({}) { Sym(icon, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text(Sample.actions[0]) }
            FilledTonalButton({}) { Text(Sample.actions[1]) }
        }
    },
) {
    specimen("Button") {
        Flow {
            Button({}, shapes = ButtonDefaults.shapes()) { Text(Sample.actions[0]) }
            Button({}, shapes = ButtonDefaults.shapes()) {
                Sym(R.drawable.sym_send, Modifier.size(ButtonDefaults.IconSize))
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                Text(Sample.actions[2])
            }
            Button({}, enabled = false) { Text(Sample.actions[0]) }
        }
    }
    specimen("FilledTonalButton") {
        Flow {
            FilledTonalButton({}, shapes = ButtonDefaults.shapes()) { Text(Sample.actions[1]) }
            FilledTonalButton({}, enabled = false) { Text(Sample.actions[1]) }
        }
    }
    specimen("ElevatedButton") {
        Flow {
            ElevatedButton({}, shapes = ButtonDefaults.shapes()) { Text(Sample.actions[5]) }
            ElevatedButton({}, enabled = false) { Text(Sample.actions[5]) }
        }
    }
    specimen("OutlinedButton") {
        Flow {
            OutlinedButton({}, shapes = ButtonDefaults.shapes()) { Text(Sample.actions[6]) }
            OutlinedButton({}, enabled = false) { Text(Sample.actions[6]) }
        }
    }
    specimen("TextButton") {
        Flow {
            TextButton({}, shapes = ButtonDefaults.shapes()) { Text(Sample.actions[7]) }
            TextButton({}, enabled = false) { Text(Sample.actions[7]) }
        }
    }
    specimen("ButtonDefaults.shapesFor", "ExtraSmall", "Medium", "Large", "ExtraLarge", "size") {
        Stack {
            Sizes.forEach { (_, height) ->
                Button(
                    onClick = {},
                    shapes = ButtonDefaults.shapesFor(height),
                    modifier = Modifier.heightIn(min = height),
                    contentPadding = ButtonDefaults.contentPaddingFor(height, hasStartIcon = true),
                ) {
                    Sym(R.drawable.sym_edit, Modifier.size(ButtonDefaults.iconSizeFor(height)))
                    Spacer(Modifier.width(ButtonDefaults.iconSpacingFor(height)))
                    Text(Sample.actions[6], style = ButtonDefaults.textStyleFor(height))
                }
            }
        }
    }
    specimen("ButtonDefaults.squareShape") {
        Flow {
            Sizes.take(3).forEach { (_, height) ->
                Button(
                    onClick = {},
                    shapes = ButtonDefaults.shapes(ButtonDefaults.squareShape, ButtonDefaults.pressedShape),
                    modifier = Modifier.heightIn(min = height),
                    contentPadding = ButtonDefaults.contentPaddingFor(height),
                ) { Text(Sample.actions[1], style = ButtonDefaults.textStyleFor(height)) }
            }
        }
    }
}

private val ToggleButtons = element(
    name = "Toggle button",
    icon = R.drawable.sym_toggle_on,
    tile = {
        Stack(gap = 8.dp) {
            ToggleButton(on, {}, icon = { Sym(if (on) R.drawable.sym_bookmark_fill else R.drawable.sym_bookmark, Modifier.size(20.dp)) }) { Text(Sample.actions[10]) }
            FilledTonalToggleButton(!on, {}) { Text(Sample.actions[4]) }
        }
    },
) {
    specimen("ToggleButton") {
        Flow {
            var a by remember { mutableStateOf(true) }
            var b by remember { mutableStateOf(false) }
            ToggleButton(a, { a = it }) { Text(Sample.actions[10]) }
            ToggleButton(b, { b = it }, icon = { Sym(if (b) R.drawable.sym_star_fill else R.drawable.sym_star, Modifier.size(20.dp)) }) { Text(Sample.filters[1]) }
            ToggleButton(true, {}, enabled = false) { Text(Sample.actions[4]) }
        }
    }
    specimen("FilledTonalToggleButton") {
        Flow {
            repeat(2) { i ->
                var on by remember { mutableStateOf(i == 0) }
                FilledTonalToggleButton(on, { on = it }) { Text(Sample.filters[i]) }
            }
        }
    }
    specimen("ElevatedToggleButton") {
        Flow {
            repeat(2) { i ->
                var on by remember { mutableStateOf(i == 0) }
                ElevatedToggleButton(on, { on = it }) { Text(Sample.filters[i + 2]) }
            }
        }
    }
    specimen("OutlinedToggleButton") {
        Flow {
            repeat(2) { i ->
                var on by remember { mutableStateOf(i == 0) }
                OutlinedToggleButton(on, { on = it }) { Text(Sample.filters[i + 4]) }
            }
        }
    }
    specimen("ToggleButtonSize") {
        Stack {
            var on by remember { mutableIntStateOf(0) }
            listOf(
                ToggleButtonSize.ExtraSmall, ToggleButtonSize.Small, ToggleButtonSize.Medium,
                ToggleButtonSize.Large, ToggleButtonSize.ExtraLarge,
            ).forEachIndexed { i, size ->
                val checked = on shr i and 1 == 1
                ToggleButton(checked, { on = on xor (1 shl i) }, buttonSize = size) { Text(Sample.actions[10]) }
            }
        }
    }
}

val ButtonElements = listOf(Buttons, ToggleButtons)
