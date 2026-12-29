// MediumExtendedFloatingActionButton, from the Extended FAB page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.extendedfab.mediumextendedfloatingactionbutton

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.marcusrosado.showroom.R

@Composable
fun MediumExtendedFloatingActionButtonExample() {
    var open by remember { mutableStateOf(true) }
    MediumExtendedFloatingActionButton(
        { Text("Reply") },
        { Sym(R.drawable.sym_reply, Modifier.size(FloatingActionButtonDefaults.MediumIconSize), "Reply") },
        { open = !open }, expanded = open, containerColor = MaterialTheme.colorScheme.secondaryContainer,
    )
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)
