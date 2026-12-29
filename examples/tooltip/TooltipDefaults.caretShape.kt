// TooltipDefaults.caretShape, from the Tooltip page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.tooltip.tooltipdefaultscaretshape

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlinx.coroutines.launch

@Composable
fun TooltipDefaultsCaretShapeExample() {
    Flow {
        Hinted(R.drawable.sym_download, "Download", TooltipAnchorPosition.Above, caret = true)
        Hinted(R.drawable.sym_edit, "Edit", TooltipAnchorPosition.Above, caret = true)
        Hinted(R.drawable.sym_print, "Print", TooltipAnchorPosition.Above, caret = true)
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
private fun Hinted(icon: Int, text: String, position: TooltipAnchorPosition, caret: Boolean) {
    val state = rememberTooltipState()
    val scope = rememberCoroutineScope()
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(position),
        tooltip = {
            if (caret) PlainTooltip(caretShape = TooltipDefaults.caretShape()) { Text(text) } else PlainTooltip { Text(text) }
        },
        state = state,
    ) {
        FilledTonalIconButton({ scope.launch { state.show() } }, IconButtonDefaults.shapes()) { Sym(icon, description = text) }
    }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)
