// BottomAppBarDefaults.FlexibleHorizontalArrangement, from the Bottom app bar page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.bottomappbar.bottomappbardefaultsflexiblehorizontalarrangement

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateBounds
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun BottomAppBarDefaultsFlexibleHorizontalArrangementExample() {
    var way by remember { mutableIntStateOf(0) }
    val ways = listOf(
        "Between" to BottomAppBarDefaults.FlexibleHorizontalArrangement, "Around" to Arrangement.SpaceAround,
        "Evenly" to Arrangement.SpaceEvenly, "Fixed" to BottomAppBarDefaults.FlexibleFixedHorizontalArrangement,
    )
    val motion = MaterialTheme.motionScheme.defaultSpatialSpec<Rect>()
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Choices(ways.map { it.first }, way) { way = it }
        LookaheadScope {
            val c = MaterialTheme.colorScheme
            val slide = Modifier.animateBounds(this, boundsTransform = { _, _ -> motion })
            FlexibleBottomAppBar(
                containerColor = c.secondaryContainer, contentColor = c.onSecondaryContainer,
                horizontalArrangement = ways[way].second, windowInsets = WindowInsets(0),
            ) {
                Act(R.drawable.sym_share, "Share", slide)
                Act(R.drawable.sym_edit, "Edit", slide)
                MarkButton(R.drawable.sym_favorite, R.drawable.sym_favorite_fill, "Favorite", slide)
                Act(R.drawable.sym_delete, "Delete", slide)
            }
        }
    }
}

@Composable
private fun Choices(labels: List<String>, picked: Int, modifier: Modifier = Modifier, perRow: Int = labels.size, onPick: (Int) -> Unit) = Column(
    modifier.widthIn(max = 520.dp).fillMaxWidth().padding(12.dp),
) {
    labels.withIndex().chunked(perRow).forEach { line ->
        Row(horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
            line.forEachIndexed { place, (i, label) ->
                ToggleButton(
                    checked = picked == i,
                    onCheckedChange = { onPick(i) },
                    modifier = Modifier.weight(1f),
                    shapes = when (place) {
                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                        line.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                    },
                    contentPadding = PaddingValues(horizontal = 4.dp),
                ) { Line(label) }
            }
        }
    }
}

@Composable
private fun Line(text: String, modifier: Modifier = Modifier, weight: FontWeight? = null) =
    Text(text, modifier, fontWeight = weight, maxLines = 1, overflow = TextOverflow.Ellipsis)

@Composable
private fun Act(icon: Int, label: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit = {}) =
    IconButton(onClick, IconButtonDefaults.shapes(), modifier, enabled) { Sym(icon, description = label) }

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun MarkButton(icon: Int, fill: Int, label: String, modifier: Modifier = Modifier, first: Boolean = false) {
    var on by remember { mutableStateOf(first) }
    IconToggleButton(on, { on = it }, IconButtonDefaults.toggleableShapes(), modifier) { Sym(if (on) fill else icon, description = label) }
}
