// AppBarColumn, from the App bar row page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.appbarrow.appbarcolumn

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun AppBarColumnExample() {
    val styles = rememberStyles()
    var tall by remember { mutableIntStateOf(1) }
    val height by animateDpAsState(listOf(112.dp, 208.dp, 304.dp)[tall], MaterialTheme.motionScheme.defaultSpatialSpec(), label = "height")
    Stack {
        Row(Modifier.height(312.dp), Arrangement.spacedBy(24.dp)) {
            Surface(Modifier.width(64.dp).height(height), CircleShape, MaterialTheme.colorScheme.primaryContainer) {
                AppBarColumn(Modifier.padding(8.dp)) { styles(styles) }
            }
            Box(Modifier.padding(top = 16.dp)) { Styled(styles) }
        }
        Choices(listOf("Short", "Medium", "Tall"), tall) { tall = it }
    }
}

@Composable
private fun rememberStyles() = remember { mutableStateListOf(true, false, false, false, false) }

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

private fun AppBarScope.styles(on: MutableList<Boolean>) {
    Styles.forEachIndexed { i, (icon, label) -> toggleableItem(on[i], { on[i] = it }, { Sym(icon) }, label) }
    clickableItem({ on.indices.forEach { on[it] = false } }, { Sym(R.drawable.sym_format_clear) }, "Clear formatting", enabled = on.any { it })
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun Styled(on: List<Boolean>, style: TextStyle = MaterialTheme.typography.titleLarge) {
    val c = MaterialTheme.colorScheme
    Text(
        "Meeting at 3 pm",
        style = style.copy(
            fontWeight = if (on[0]) FontWeight.Bold else FontWeight.Normal,
            fontStyle = if (on[1]) FontStyle.Italic else FontStyle.Normal,
            textDecoration = TextDecoration.combine(listOfNotNull(TextDecoration.Underline.takeIf { on[2] }, TextDecoration.LineThrough.takeIf { on[3] })),
            background = if (on[4]) c.tertiaryContainer else Color.Unspecified,
            color = if (on[4]) c.onTertiaryContainer else c.onSurface,
        ),
        maxLines = 1,
    )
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

private val Styles = listOf(
    R.drawable.sym_format_bold to "Bold", R.drawable.sym_format_italic to "Italic", R.drawable.sym_format_underlined to "Underline",
    R.drawable.sym_strikethrough_s to "Strikethrough", R.drawable.sym_format_ink_highlighter to "Highlight",
)
