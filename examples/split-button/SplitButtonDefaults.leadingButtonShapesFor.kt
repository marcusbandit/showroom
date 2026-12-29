// SplitButtonDefaults.leadingButtonShapesFor, from the Split button page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.splitbutton.splitbuttondefaultsleadingbuttonshapesfor

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun SplitButtonDefaultsLeadingButtonShapesForExample() {
    // The largest one is just as wide as a narrow page leaves room for without the usual margins.
    Stack(Modifier.padding(8.dp, 24.dp)) {
        Split(Kind.Filled, SplitButtonDefaults.ExtraSmallContainerHeight, first = 1)
        Split(Kind.Tonal, SplitButtonDefaults.SmallContainerHeight, first = 1)
        Split(Kind.Filled, SplitButtonDefaults.MediumContainerHeight, first = 1)
        Split(Kind.Tonal, SplitButtonDefaults.LargeContainerHeight, first = 2)
        Split(Kind.Filled, SplitButtonDefaults.ExtraLargeContainerHeight, first = 2, label = false)
    }
}

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

@Composable
private fun Split(
    kind: Kind,
    height: Dp = SplitButtonDefaults.SmallContainerHeight,
    first: Int = 0,
    label: Boolean = true,
    enabled: Boolean = true,
    checked: Boolean? = null,
) {
    var open by remember { mutableStateOf(false) }
    var picked by remember { mutableIntStateOf(first) }
    val turned = checked ?: open
    val turn = animateFloatAsState(if (turned) 180f else 0f, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "turn")
    val act = Acts[picked]
    val change: (Boolean) -> Unit = { open = it }
    val leading: @Composable RowScope.() -> Unit = {
        Sym(act.fill, Modifier.size(SplitButtonDefaults.leadingButtonIconSizeFor(height)), act.label.takeIf { !label })
        if (label) {
            Spacer(Modifier.width(ButtonDefaults.iconSpacingFor(height)))
            Text(act.label, style = ButtonDefaults.textStyleFor(height), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
    val trailing: @Composable RowScope.() -> Unit = {
        Sym(
            R.drawable.sym_keyboard_arrow_down,
            Modifier.size(SplitButtonDefaults.trailingButtonIconSizeFor(height)).graphicsLayer { rotationZ = turn.value },
            "More",
        )
    }
    val tall = Modifier.height(height)
    val start = SplitButtonDefaults.leadingButtonShapesFor(height)
    val end = SplitButtonDefaults.trailingButtonShapesFor(height)
    val startPadding = SplitButtonDefaults.leadingButtonContentPaddingFor(height)
    val endPadding = SplitButtonDefaults.trailingButtonContentPaddingFor(height)
    Box {
        SplitButtonLayout(
            leadingButton = {
                when (kind) {
                    Kind.Filled -> SplitButtonDefaults.LeadingButton({}, tall, enabled, start, contentPadding = startPadding, content = leading)
                    Kind.Tonal -> SplitButtonDefaults.TonalLeadingButton({}, tall, enabled, start, contentPadding = startPadding, content = leading)
                    Kind.Elevated -> SplitButtonDefaults.ElevatedLeadingButton({}, tall, enabled, start, contentPadding = startPadding, content = leading)
                    Kind.Outlined -> SplitButtonDefaults.OutlinedLeadingButton({}, tall, enabled, start, contentPadding = startPadding, content = leading)
                }
            },
            trailingButton = {
                when (kind) {
                    Kind.Filled -> SplitButtonDefaults.TrailingButton(turned, change, tall, enabled, end, contentPadding = endPadding, content = trailing)
                    Kind.Tonal -> SplitButtonDefaults.TonalTrailingButton(turned, change, tall, enabled, end, contentPadding = endPadding, content = trailing)
                    Kind.Elevated -> SplitButtonDefaults.ElevatedTrailingButton(turned, change, tall, enabled, end, contentPadding = endPadding, content = trailing)
                    Kind.Outlined -> SplitButtonDefaults.OutlinedTrailingButton(turned, change, tall, enabled, end, contentPadding = endPadding, content = trailing)
                }
            },
        )
        DropdownMenuPopup(open, { open = false }) {
            DropdownMenuGroup(MenuDefaults.groupShapes()) {
                Acts.take(4).forEachIndexed { i, choice ->
                    SelectableDropdownMenuItem(
                        selected = i == picked,
                        onClick = { picked = i; open = false },
                        text = { Text(choice.label) },
                        shapes = MenuDefaults.itemShape(i, 4),
                        leadingIcon = { Sym(choice.icon) },
                        selectedLeadingIcon = { Sym(choice.fill) },
                    )
                }
            }
        }
    }
}

private enum class Kind { Filled, Tonal, Elevated, Outlined }

private class Act(val label: String, val icon: Int, val fill: Int = icon)

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

private val Acts = listOf(
    Act("Save", R.drawable.sym_save, R.drawable.sym_save_fill),
    Act("Share", R.drawable.sym_share, R.drawable.sym_share_fill),
    Act("Send", R.drawable.sym_send, R.drawable.sym_send_fill),
    Act("Reply", R.drawable.sym_reply, R.drawable.sym_reply_fill),
    Act("Archive", R.drawable.sym_archive, R.drawable.sym_archive_fill),
    Act("Download", R.drawable.sym_download, R.drawable.sym_download_fill),
    Act("Edit", R.drawable.sym_edit, R.drawable.sym_edit_fill),
    Act("Copy", R.drawable.sym_content_copy, R.drawable.sym_content_copy_fill),
)
