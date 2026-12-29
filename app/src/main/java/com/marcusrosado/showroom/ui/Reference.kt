package com.marcusrosado.showroom.ui

import android.content.ClipData
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalHapticFeedback
import com.marcusrosado.showroom.Element
import com.marcusrosado.showroom.Specimen
import com.marcusrosado.showroom.reference
import kotlinx.coroutines.launch

/** What a hold on an example does, for a screen reader. */
const val CopyLabel = "copy for an agent"

/** Copies the words that stand for an example in a message. Android itself shows what was copied. */
@Composable
fun rememberCopy(version: String): (Element, Specimen) -> Unit {
    val clipboard = LocalClipboard.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    return remember(clipboard, haptics, scope, version) {
        { element, specimen ->
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            scope.launch { clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("Showroom", element.reference(specimen, version)))) }
        }
    }
}

/** Holding it still copies it, wherever nothing inside it answers the finger itself. */
@Composable
fun Modifier.holdToCopy(onCopy: () -> Unit): Modifier {
    val copy by rememberUpdatedState(onCopy)
    return pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown()
            val left = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                do {
                    val finger = awaitPointerEvent(PointerEventPass.Final).changes.singleOrNull()
                } while (
                    finger != null && finger.pressed && !finger.isConsumed &&
                    (finger.position - down.position).getDistance() <= viewConfiguration.touchSlop
                )
            }
            if (left != null) return@awaitEachGesture
            copy()
            // Letting go is not a tap on what lies under the finger.
            do {
                val event = awaitPointerEvent()
                event.changes.forEach { it.consume() }
            } while (event.changes.any { it.pressed })
        }
    }
}
