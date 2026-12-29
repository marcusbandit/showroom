// SliderDefaults.Thumb, from the Slider page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.slider.sliderdefaultsthumb

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlin.math.roundToInt

@Composable
fun SliderDefaultsThumbExample() {
    Stack(ColumnWidth, gap = 24.dp) {
        val own = rememberSliderState(0.35f)
        val touch = remember { MutableInteractionSource() }
        val tint = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.tertiary, activeTrackColor = MaterialTheme.colorScheme.tertiary)
        Slider(
            own, { own.value = it }, colors = tint, interactionSource = touch,
            thumb = { SliderDefaults.Thumb(touch, colors = tint, thumbSize = DpSize(12.dp, 56.dp)) },
        )
        Roller()
        val who = rememberSliderState(2f, steps = 6, trackRange = 0f..7f)
        Slider(
            who, { who.value = it },
            thumb = { s ->
                val grow by animateFloatAsState(if (s.isDragging) 1.2f else 1f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "grow")
                Box(Modifier.graphicsLayer { scaleX = grow; scaleY = grow }) { Face(s.value.roundToInt(), 56.dp) }
            },
            track = { SliderDefaults.Track(it, 12.dp, Modifier.height(24.dp)) },
        )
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
private fun Roller() {
    val state = rememberSliderState(40f, trackRange = 0f..100f)
    Slider(
        state, { state.value = it },
        thumb = { s ->
            val grow by animateFloatAsState(if (s.isDragging) 1.25f else 1f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "grow")
            Box(Modifier.size(56.dp).graphicsLayer { scaleX = grow; scaleY = grow }, contentAlignment = Alignment.Center) {
                Box(
                    Modifier.fillMaxSize().graphicsLayer { rotationZ = s.coercedValueAsFraction * 540f }
                        .background(MaterialTheme.colorScheme.primary, MaterialShapes.Cookie9Sided.toShape()),
                )
                Text("${s.value.roundToInt()}", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.titleMediumEmphasized)
            }
        },
    )
}

@Composable
private fun Face(index: Int, size: Dp, zoom: Float = 0.8f) = PersonPhoto(index, Modifier.size(size).clip(CircleShape), zoom = zoom)

@Composable
fun PersonPhoto(index: Int, modifier: Modifier = Modifier, zoom: Float = 0f, contentDescription: String? = null) =
    Nobody(index, modifier, contentDescription)

@Composable
private fun Nobody(index: Int, modifier: Modifier, contentDescription: String?) {
    val c = MaterialTheme.colorScheme
    val (back, front) = when (index.mod(4)) {
        0 -> c.primaryContainer to c.onPrimaryContainer
        1 -> c.tertiaryContainer to c.onTertiaryContainer
        2 -> c.secondaryContainer to c.onSecondaryContainer
        else -> c.primaryFixedDim to c.onPrimaryFixedVariant
    }
    Box(modifier.background(back).clipToBounds(), contentAlignment = Alignment.Center) {
        Icon(
            painterResource(R.drawable.sym_person_fill), contentDescription,
            Modifier.fillMaxSize(0.6f), tint = front.copy(alpha = 0.7f),
        )
    }
}

private val ColumnWidth = Modifier.widthIn(max = 420.dp).fillMaxWidth()
