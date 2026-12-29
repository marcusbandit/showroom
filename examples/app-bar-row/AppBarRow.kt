// AppBarRow, from the App bar row page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.appbarrow.appbarrow

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun AppBarRowExample() {
    val styles = rememberStyles()
    Stack {
        Styled(styles)
        BoxWithConstraints(Modifier.fillMaxWidth(), Alignment.CenterStart) {
            val most = minOf(maxWidth - 48.dp, 320.dp)
            val density = LocalDensity.current
            var width by remember(most) { mutableStateOf(most * 0.7f) }
            val touch = remember { MutableInteractionSource() }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(Modifier.width(width), CircleShape, MaterialTheme.colorScheme.secondaryContainer) {
                    AppBarRow(Modifier.padding(8.dp)) { styles(styles) }
                }
                Box(
                    Modifier.size(48.dp, 64.dp).keepsTouch().draggable(
                        rememberDraggableState { by -> width = (width + with(density) { by.toDp() }).coerceIn(112.dp, most) },
                        Orientation.Horizontal, interactionSource = touch,
                    ),
                    Alignment.Center,
                ) { VerticalDragHandle(interactionSource = touch) }
            }
        }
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

fun Modifier.keepsTouch() = pointerInput(Unit) { awaitEachGesture { awaitFirstDown(requireUnconsumed = false).consume() } }

private val Styles = listOf(
    R.drawable.sym_format_bold to "Bold", R.drawable.sym_format_italic to "Italic", R.drawable.sym_format_underlined to "Underline",
    R.drawable.sym_strikethrough_s to "Strikethrough", R.drawable.sym_format_ink_highlighter to "Highlight",
)
