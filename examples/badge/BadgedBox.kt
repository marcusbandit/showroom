// BadgedBox, from the Badge page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.badge.badgedbox

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun BadgedBoxExample() {
    var count by remember { mutableIntStateOf(997) }
    Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
        FilledTonalIconButton({ if (count > 0) count-- }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_remove, description = "Remove") }
        BadgedBox({ LiveBadge(count) }) { Sym(R.drawable.sym_mail, Modifier.size(40.dp)) }
        FilledTonalIconButton({ if (count < 1000) count++ }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_add, description = "Add") }
        FilledTonalIconButton({ count = 0 }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_done_all, description = "Mark read") }
    }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun LiveBadge(count: Int?, modifier: Modifier = Modifier, color: Color = BadgeDefaults.containerColor) {
    val motion = MaterialTheme.motionScheme
    // On its way out it keeps showing what it had.
    val last = remember { arrayOf(count) }
    if (count != 0) last[0] = count
    val shown = last[0]
    AnimatedVisibility(
        visible = count != 0,
        modifier = modifier,
        enter = scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
        exit = scaleOut(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
    ) {
        if (shown == null) {
            Badge(containerColor = color)
        } else {
            Badge(containerColor = color) {
                AnimatedContent(
                    shown,
                    transitionSpec = {
                        val up = if (targetState > initialState) 1 else -1
                        (slideInVertically(motion.fastSpatialSpec()) { it * up } + fadeIn(motion.fastEffectsSpec())) togetherWith
                            (slideOutVertically(motion.fastSpatialSpec()) { -it * up } + fadeOut(motion.fastEffectsSpec()))
                    },
                    label = "count",
                ) { Text(if (it > 999) "999+" else "$it") }
            }
        }
    }
}
