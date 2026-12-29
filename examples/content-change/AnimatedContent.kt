// AnimatedContent, from the Content change page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.contentchange.animatedcontent

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun AnimatedContentExample() {
    var n by remember { mutableIntStateOf(98) }
    Row(Modifier.widthIn(max = 420.dp).fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        FilledTonalIconButton({ if (n > 0) n-- }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_remove, description = "Remove") }
        RollingNumber(n, MaterialTheme.typography.displayLargeEmphasized, MaterialTheme.colorScheme.primary)
        FilledIconButton({ n++ }, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_add, description = "Add") }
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
private fun RollingNumber(value: Int, style: TextStyle, color: Color = LocalContentColor.current) {
    val motion = MaterialTheme.motionScheme
    val text = value.toString()
    Row(Modifier.clipToBounds()) {
        text.forEachIndexed { i, digit ->
            // Counted from the right, so the ones stay the ones when a digit is added.
            key(text.length - i) {
                AnimatedContent(
                    digit to value,
                    transitionSpec = {
                        val up = if (targetState.second >= initialState.second) 1 else -1
                        (slideInVertically(motion.defaultSpatialSpec()) { it * up } + fadeIn(motion.fastEffectsSpec())) togetherWith
                            (slideOutVertically(motion.defaultSpatialSpec()) { -it * up } + fadeOut(motion.fastEffectsSpec())) using SizeTransform(false)
                    },
                    contentKey = { it.first },
                    label = "digit",
                ) { (d, _) -> Text(d.toString(), color = color, style = style) }
            }
        }
    }
}
