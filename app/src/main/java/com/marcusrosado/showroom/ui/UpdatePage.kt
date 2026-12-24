package com.marcusrosado.showroom.ui

import androidx.compose.animation.animateBounds
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.data.Offer
import com.marcusrosado.showroom.data.Stage
import com.marcusrosado.showroom.data.Updates

/** A newer version: what is in it, and the way to get it. */
@Composable
fun UpdatePage(offer: Offer, updates: Updates, seam: Seam?) {
    val leave = LocalBack.current ?: {}
    val links = LocalUriHandler.current
    var skipping by rememberSaveable { mutableStateOf(false) }

    UpdateLayout(
        seam = seam,
        head = {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp)) {
                Sym(R.drawable.sym_verified, Modifier.padding(bottom = 8.dp).size(48.dp), tint = MaterialTheme.colorScheme.primary)
                Text("New version available!", style = MaterialTheme.typography.headlineLargeEmphasized)
                Text(offer.release.version, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.titleMedium)
            }
        },
        notes = {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp)) {
                val link = TextLinkStyles(SpanStyle(color = MaterialTheme.colorScheme.primary))
                Text(remember(offer.release.notes, link) { AnnotatedString.fromHtml(offer.release.notes, link) }, style = MaterialTheme.typography.bodyLarge)
                TextButton({ links.openUri(offer.release.page) }, ButtonDefaults.shapes(), Modifier.padding(top = 8.dp)) {
                    Text("Open on GitHub")
                    Sym(R.drawable.sym_open_in_new, Modifier.padding(start = 8.dp).size(18.dp))
                }
            }
        },
        actions = {
            Column(Modifier.padding(horizontal = 24.dp, vertical = 12.dp), Arrangement.spacedBy(8.dp)) {
                val height = ButtonDefaults.MediumContainerHeight
                Button(
                    onClick = { if (offer.stage == Stage.Downloaded) updates.install() else updates.download() },
                    shapes = ButtonDefaults.shapesFor(height),
                    enabled = offer.stage != Stage.Downloading,
                    modifier = Modifier.fillMaxWidth().heightIn(min = height),
                ) {
                    Text(
                        when (offer.stage) {
                            Stage.Available -> "Download"
                            Stage.Downloading -> "Downloading\u2026 (${offer.percent}%)"
                            Stage.Downloaded -> "Install"
                            Stage.Failed -> "Retry"
                        },
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(leave, ButtonDefaults.shapes(), Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Not now") }
                    OutlinedIconButton(
                        { skipping = true }, IconButtonDefaults.shapes(), Modifier.size(48.dp),
                        border = ButtonDefaults.outlinedButtonBorder(),
                    ) {
                        Sym(R.drawable.sym_update_disabled, description = "Skip this version")
                    }
                }
            }
        },
    )

    if (skipping) {
        AlertDialog(
            onDismissRequest = { skipping = false },
            title = { Text("Skip ${offer.release.version}?") },
            text = {
                Text(
                    "You won\u2019t be reminded about this version again, but you\u2019ll still be notified when a newer one is released.",
                )
            },
            dismissButton = { TextButton({ skipping = false }, ButtonDefaults.shapes()) { Text("Cancel") } },
            confirmButton = {
                TextButton({ skipping = false; updates.skip(); leave() }, ButtonDefaults.shapes()) { Text("OK") }
            },
        )
    }
}

/**
 * The same three parts at every size and bend. Upright they stand on top of each other. On a wide
 * window the notes get the right half, on a phone bent like a laptop the upper one.
 */
@Composable
private fun UpdateLayout(seam: Seam?, head: @Composable () -> Unit, notes: @Composable () -> Unit, actions: @Composable () -> Unit) {
    val insets = WindowInsets.safeDrawing
    LookaheadScope {
        Layout(
            contents = listOf(head, notes, actions).map { part ->
                { Column(Modifier.animateBounds(this@LookaheadScope)) { part() } }
            },
            modifier = Modifier.fillMaxSize(),
        ) { (headPart, notesPart, actionsPart), constraints ->
            val w = constraints.maxWidth
            val h = constraints.maxHeight
            val left = insets.getLeft(this, layoutDirection)
            val right = w - insets.getRight(this, layoutDirection)
            val top = insets.getTop(this)
            val bottom = h - insets.getBottom(this)
            val lying = seam?.takeIf { !it.vertical }?.bounds
            val beside = lying == null && (seam != null || w >= 600.dp.roundToPx())
            // The part with the buttons, then the notes.
            val end = if (beside) seam?.bounds?.left ?: (w / 2) else right
            val from = lying?.bottom ?: top
            val a = actionsPart.first().measure(Constraints(minWidth = end - left, maxWidth = end - left, maxHeight = (bottom - from).coerceAtLeast(0)))
            val b = headPart.first().measure(Constraints(minWidth = end - left, maxWidth = end - left, maxHeight = (bottom - from - a.height).coerceAtLeast(0)))
            val x = if (beside) seam?.bounds?.right ?: (w / 2) else left
            val y = if (beside || lying != null) top else top + b.height
            val under = when {
                beside -> bottom
                lying != null -> lying.top
                else -> bottom - a.height
            }
            val n = notesPart.first().measure(Constraints.fixed((right - x).coerceAtLeast(0), (under - y).coerceAtLeast(0)))
            layout(w, h) {
                b.place(left, from)
                n.place(x, y)
                a.place(left, bottom - a.height)
            }
        }
    }
}
