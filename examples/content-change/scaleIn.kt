// scaleIn, from the Content change page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.contentchange.scalein

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun ScaleInExample() {
    val motion = MaterialTheme.motionScheme
    Flow(gap = 16.dp) {
        listOf(
            Triple(R.drawable.sym_play_arrow_fill, R.drawable.sym_pause_fill, "Play"),
            Triple(R.drawable.sym_favorite, R.drawable.sym_favorite_fill, "Favorite"),
            Triple(R.drawable.sym_volume_up_fill, R.drawable.sym_volume_off_fill, "Mute"),
        ).forEach { (off, on, label) ->
            var checked by remember { mutableStateOf(false) }
            FilledIconToggleButton(checked, { checked = it }, IconButtonDefaults.toggleableShapes(), Modifier.size(72.dp)) {
                AnimatedContent(
                    checked,
                    transitionSpec = {
                        (scaleIn(motion.fastSpatialSpec(), 0.3f) + fadeIn(motion.fastEffectsSpec())) togetherWith
                            (scaleOut(motion.fastSpatialSpec(), 0.3f) + fadeOut(motion.fastEffectsSpec()))
                    },
                    label = "icon",
                ) { Sym(if (it) on else off, Modifier.size(32.dp), label) }
            }
        }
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
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)
