// SizeTransform, from the Content change page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.contentchange.sizetransform

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlinx.coroutines.delay

@Composable
fun SizeTransformExample() {
    Box(Modifier.height(96.dp), Alignment.Center) { SendButton() }
}

@Composable
private fun SendButton() {
    var stage by remember { mutableIntStateOf(0) }
    val progress = remember { Animatable(0f) }
    val haptics = LocalHapticFeedback.current
    val motion = MaterialTheme.motionScheme
    val c = MaterialTheme.colorScheme
    val color by animateColorAsState(listOf(c.primary, c.primaryContainer, c.tertiary)[stage], motion.defaultEffectsSpec(), label = "color")
    LaunchedEffect(stage) {
        if (stage == 1) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(1800, 200, FastOutSlowInEasing))
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            stage = 2
        }
        if (stage == 2) {
            delay(1600)
            stage = 0
        }
    }
    Surface({ if (stage == 0) stage = 1 }, shape = CircleShape, color = color) {
        AnimatedContent(
            stage, contentAlignment = Alignment.Center,
            transitionSpec = {
                (fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.fastSpatialSpec(), 0.5f)) togetherWith fadeOut(motion.fastEffectsSpec()) using
                    SizeTransform(false) { _, _ -> motion.fastSpatialSpec() }
            },
            label = "send",
        ) { s ->
            when (s) {
                0 -> Row(Modifier.height(80.dp).padding(horizontal = 36.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    Sym(R.drawable.sym_send, Modifier.size(28.dp), tint = c.onPrimary)
                    Text("Send", color = c.onPrimary, style = MaterialTheme.typography.titleLargeEmphasized)
                }
                1 -> Box(Modifier.size(80.dp), Alignment.Center) {
                    CircularWavyProgressIndicator({ progress.value }, Modifier.size(56.dp))
                }
                else -> Box(Modifier.size(120.dp, 80.dp), Alignment.Center) {
                    Sym(R.drawable.sym_check, Modifier.size(40.dp), tint = c.onTertiary)
                }
            }
        }
    }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)
