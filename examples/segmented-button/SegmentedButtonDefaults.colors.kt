// SegmentedButtonDefaults.colors, from the Segmented button page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.segmentedbutton.segmentedbuttondefaultscolors

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun SegmentedButtonDefaultsColorsExample() {
    val c = MaterialTheme.colorScheme
    var picked by remember { mutableIntStateOf(2) }
    SingleChoiceSegmentedButtonRow(Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
        Ways.forEachIndexed { i, way ->
            SegmentedButton(
                selected = picked == i,
                onClick = { picked = i },
                shape = SegmentedButtonDefaults.itemShape(i, Ways.size, RoundedCornerShape(12.dp)),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = c.primary, activeContentColor = c.onPrimary, activeBorderColor = c.primary,
                    inactiveBorderColor = c.primary, inactiveContentColor = c.primary,
                ),
                contentPadding = PaddingValues(0.dp),
                icon = {},
            ) { Sym(if (picked == i) way.fill else way.icon, description = way.label) }
        }
    }
}

private class Act(val label: String, val icon: Int, val fill: Int = icon)

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

private val Ways = listOf(
    Act("Walk", R.drawable.sym_directions_walk),
    Act("Bike", R.drawable.sym_directions_bike),
    Act("Train", R.drawable.sym_train, R.drawable.sym_train_fill),
    Act("Car", R.drawable.sym_directions_car, R.drawable.sym_directions_car_fill),
)
