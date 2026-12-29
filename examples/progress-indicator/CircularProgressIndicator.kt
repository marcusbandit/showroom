// CircularProgressIndicator, from the Progress indicator page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.progressindicator.circularprogressindicator

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun CircularProgressIndicatorExample() {
    var target by remember { mutableFloatStateOf(0.5f) }
    val value = animateFloatAsState(target, ProgressIndicatorDefaults.ProgressAnimationSpec, label = "value")
    Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
        FilledTonalIconButton({ target = (target - 0.25f).coerceAtLeast(0f) }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_remove, description = "Remove") }
        CircularProgressIndicator({ value.value }, Modifier.size(72.dp))
        FilledTonalIconButton({ target = (target + 0.25f).coerceAtMost(1f) }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_add, description = "Add") }
    }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)
