// ButtonGroup, from the Button group page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.buttongroup.buttongroup

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.marcusrosado.showroom.R

@Composable
fun ButtonGroupExample() {
    ButtonGroup(overflowIndicator = { ButtonGroupDefaults.OverflowIndicator(it) }) {
        Acts.forEach { act ->
            clickableItem({}, act.label, icon = { Sym(act.icon, Modifier.size(ButtonDefaults.IconSize)) })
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
