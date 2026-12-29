// Icon, from the Icons page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.icons.icon

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun IconExample() {
    val filled = remember { mutableStateListOf<Boolean>().apply { repeat(IconPairs.size) { add(it % 3 == 0) } } }
    val c = MaterialTheme.colorScheme
    Flow(Modifier.widthIn(max = 420.dp), gap = 8.dp) {
        IconPairs.forEachIndexed { i, icon ->
            val on = filled[i]
            val back by animateColorAsState(if (on) c.primaryContainer else c.surfaceContainerHighest, MaterialTheme.motionScheme.defaultEffectsSpec(), label = "back")
            val corner by animateDpAsState(if (on) 32.dp else 18.dp, MaterialTheme.motionScheme.fastSpatialSpec(), label = "corner")
            Box(
                Modifier.size(64.dp).clip(RoundedCornerShape(corner.coerceAtLeast(0.dp))).background(back).clickable { filled[i] = !on },
                Alignment.Center,
            ) { FillingIcon(icon, on, 30.dp, if (on) c.onPrimaryContainer else c.onSurfaceVariant) }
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
private fun FillingIcon(icon: Triple<Int, Int, String>, filled: Boolean, size: Dp, tint: Color, wait: Long = 0) {
    val fill = remember { Animatable(if (filled) 1f else 0f) }
    val hop = remember { Animatable(1f) }
    LaunchedEffect(filled) {
        val to = if (filled) 1f else 0f
        if (fill.targetValue == to) return@LaunchedEffect
        delay(wait)
        launch { fill.animateTo(to, spring(0.7f, 420f)) }
        hop.squash(0.62f)
    }
    Box(Modifier.size(size).graphicsLayer { scaleX = hop.value; scaleY = hop.value }) {
        Sym(icon.first, Modifier.fillMaxSize(), icon.third, tint)
        Sym(
            icon.second,
            Modifier.fillMaxSize().graphicsLayer {
                scaleX = fill.value
                scaleY = fill.value
                alpha = (fill.value * 3f).coerceIn(0f, 1f)
            },
            tint = tint,
        )
    }
}

internal suspend fun Animatable<Float, *>.squash(low: Float = 0.7f) {
    animateTo(low, spring(1f, 2400f))
    animateTo(1f, spring(0.34f, 420f))
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

private val IconPairs = listOf(
    Triple(R.drawable.sym_favorite, R.drawable.sym_favorite_fill, "Favorite"),
    Triple(R.drawable.sym_star, R.drawable.sym_star_fill, "Star"),
    Triple(R.drawable.sym_bookmark, R.drawable.sym_bookmark_fill, "Bookmark"),
    Triple(R.drawable.sym_notifications, R.drawable.sym_notifications_fill, "Notifications"),
    Triple(R.drawable.sym_home, R.drawable.sym_home_fill, "Home"),
    Triple(R.drawable.sym_mail, R.drawable.sym_mail_fill, "Mail"),
    Triple(R.drawable.sym_photo_camera, R.drawable.sym_photo_camera_fill, "Camera"),
    Triple(R.drawable.sym_cloud, R.drawable.sym_cloud_fill, "Cloud"),
    Triple(R.drawable.sym_bolt, R.drawable.sym_bolt_fill, "Bolt"),
    Triple(R.drawable.sym_pets, R.drawable.sym_pets_fill, "Pets"),
    Triple(R.drawable.sym_cake, R.drawable.sym_cake_fill, "Cake"),
    Triple(R.drawable.sym_mood, R.drawable.sym_mood_fill, "Mood"),
    Triple(R.drawable.sym_headphones, R.drawable.sym_headphones_fill, "Headphones"),
    Triple(R.drawable.sym_lightbulb, R.drawable.sym_lightbulb_fill, "Light"),
    Triple(R.drawable.sym_rocket_launch, R.drawable.sym_rocket_launch_fill, "Rocket"),
    Triple(R.drawable.sym_local_cafe, R.drawable.sym_local_cafe_fill, "Coffee"),
)
