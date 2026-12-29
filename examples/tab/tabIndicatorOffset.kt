// tabIndicatorOffset, from the Tab page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.tab.tabindicatoroffset

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.marcusrosado.showroom.R

@Composable
fun TabIndicatorOffsetExample() {
    var at by remember { mutableIntStateOf(0) }
    val c = MaterialTheme.colorScheme
    Stack {
        PrimaryTabRow(
            at, Modifier.widthIn(max = 440.dp).clip(CircleShape), containerColor = c.surfaceContainerHighest, divider = {},
            indicator = {
                Box(Modifier.tabIndicatorOffset(at).fillMaxHeight().padding(4.dp).zIndex(-1f).background(c.primary, CircleShape))
            },
        ) {
            Ways.forEachIndexed { i, way ->
                Tab(at == i, { at = i }, Modifier.clip(CircleShape), selectedContentColor = c.onPrimary, unselectedContentColor = c.onSurfaceVariant) {
                    Box(Modifier.height(56.dp), Alignment.Center) { Sym(if (at == i) way.fill else way.icon, description = way.label) }
                }
            }
        }
        Text(Ways[at].time, style = MaterialTheme.typography.headlineMediumEmphasized)
        Text(Ways[at].distance, color = c.onSurfaceVariant)
    }
}

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

private class Way(val label: String, val icon: Int, val fill: Int, val time: String, val distance: String)

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

private val Ways = listOf(
    Way("Drive", R.drawable.sym_directions_car, R.drawable.sym_directions_car_fill, "24 min", "18 km"),
    Way("Transit", R.drawable.sym_train, R.drawable.sym_train_fill, "31 min", "1 change"),
    Way("Bike", R.drawable.sym_directions_bike, R.drawable.sym_directions_bike, "58 min", "16 km"),
    Way("Walk", R.drawable.sym_directions_walk, R.drawable.sym_directions_walk, "3 h 10 min", "15 km"),
)
