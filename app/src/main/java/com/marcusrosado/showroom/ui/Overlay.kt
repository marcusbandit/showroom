package com.marcusrosado.showroom.ui

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch

/**
 * A page over everything in its box. It grows out of [origin] and follows a back swipe into it.
 * [LocalBack] closes it, and [onClosed] is called once it is gone.
 */
@Composable
fun Overlay(
    origin: Rect?,
    onClosed: () -> Unit,
    /** There from the first frame, with nothing behind it to go back to. */
    first: Boolean = false,
    color: Color = MaterialTheme.colorScheme.surface,
    content: @Composable () -> Unit,
) {
    val shown = remember { Animatable(if (first) 1f else 0f) }
    var drift by remember { mutableFloatStateOf(0f) }
    var closing by remember { mutableStateOf(false) }
    val motion = MaterialTheme.motionScheme
    val scope = rememberCoroutineScope()
    val closed by rememberUpdatedState(onClosed)
    LaunchedEffect(closing) {
        shown.animateTo(if (closing) 0f else 1f, if (closing) motion.fastSpatialSpec() else motion.defaultSpatialSpec())
        if (closing) closed()
    }
    PredictiveBackHandler(enabled = !closing && !first) { events ->
        try {
            events.collect { e ->
                shown.snapTo(1f - 0.14f * e.progress)
                drift = (if (e.swipeEdge == 0) 1f else -1f) * e.progress
            }
            closing = true
        } catch (e: CancellationException) {
            scope.launch { shown.animateTo(1f, motion.defaultSpatialSpec()) }
            throw e
        } finally {
            drift = 0f
        }
    }
    CompositionLocalProvider(LocalBack provides { closing = true }) {
        Surface(
            Modifier.fillMaxSize().graphicsLayer { growFrom(origin, shown.value, drift) },
            color = color,
            content = content,
        )
    }
}
