// ElevatedSuggestionChip, from the Chip page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.chip.elevatedsuggestionchip

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun ElevatedSuggestionChipExample() {
    Flow(gap = 8.dp) {
        Sample.interests.take(4).forEach { SentChip(it, elevated = true) }
        ElevatedSuggestionChip({}, { Text("Science") }, enabled = false)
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

@Composable
private fun SentChip(text: String, elevated: Boolean) {
    var sent by remember { mutableStateOf(false) }
    val icon: (@Composable () -> Unit)? =
        if (sent) { { Sym(R.drawable.sym_check, Modifier.size(SuggestionChipDefaults.IconSize)) } } else null
    if (elevated) ElevatedSuggestionChip({ sent = !sent }, { Text(text) }, icon = icon)
    else SuggestionChip({ sent = !sent }, { Text(text) }, icon = icon)
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

object Sample {
    val interests: List<String> = listOf(
        "Music",
        "Sports",
        "Travel",
        "News",
        "Food",
        "Science",
        "Film",
        "Books"
    )
}
