package com.marcusrosado.showroom.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/** A sheet that keeps to one half of a bent phone: under the crease, or on the list's side of it. */
@Composable
fun BottomSheet(
    seam: Seam?,
    onDismiss: () -> Unit,
    scrim: Color = BottomSheetDefaults.ScrimColor,
    /** Opens as tall as its content, for one short enough to fit. */
    whole: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val window = LocalWindowInfo.current.containerSize
    val density = LocalDensity.current
    val low = seam?.takeIf { !it.vertical }?.let { with(density) { (window.height - it.bounds.bottom).toDp() } - 56.dp } ?: Dp.Infinity
    val side = seam?.takeIf { it.vertical }?.bounds?.left
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.offset { IntOffset(if (side != null) (side - window.width) / 2 else 0, 0) },
        sheetMaxWidth = minOf(BottomSheetDefaults.SheetMaxWidth, side?.let { with(density) { it.toDp() } } ?: Dp.Infinity),
        sheetState = rememberBottomSheetState(
            SheetValue.Hidden,
            if (whole) setOf(SheetValue.Hidden, SheetValue.Expanded) else SheetValue.entries.toSet(),
        ),
        scrimColor = scrim,
    ) {
        Column(
            Modifier.heightIn(max = low).verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = 16.dp),
            content = content,
        )
    }
}
