// SnackbarDefaults.color, from the Snackbar page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.snackbar.snackbardefaultscolor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun SnackbarDefaultsColorExample() {
    val c = MaterialTheme.colorScheme
    SnackStage(
        snackbar = {
            Snackbar(
                it, shape = RoundedCornerShape(24.dp), containerColor = c.tertiaryContainer, contentColor = c.onTertiaryContainer,
                actionColor = c.tertiary, dismissActionContentColor = c.onTertiaryContainer,
            )
        },
    ) { showSnackbar(notice(it).text, notice(it).action, withDismissAction = true) }
}

@Composable
private fun SnackStage(
    height: Dp = 104.dp,
    snackbar: @Composable (SnackbarData) -> Unit = { Snackbar(it) },
    show: suspend SnackbarHostState.(Int) -> Unit,
) = MiniScreen(height) {
    val host = remember { SnackbarHostState() }
    LaunchedEffect(host) {
        var turn = 0
        while (true) {
            host.show(turn++)
            delay(500)
        }
    }
    SnackbarHost(host, Modifier.align(Alignment.Center).widthIn(max = 600.dp), snackbar)
}

@Composable
fun MiniScreen(height: Dp = 420.dp, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier.fillMaxWidth().height(height).clipToBounds()
            .background(MaterialTheme.colorScheme.surface)
            .consumeWindowInsets(WindowInsets(1000.dp, 1000.dp, 1000.dp, 1000.dp)),
    ) { CompositionLocalProvider(LocalNavBar provides 0.dp) { content() } }
}

private fun notice(i: Int) = Sample.notices[i % Sample.notices.size]

data class Notice(val text: String, val action: String)

val LocalNavBar = compositionLocalOf { 0.dp }

object Sample {
    val notices: List<Notice> = listOf(
        Notice("Message archived", "Undo"),
        Notice("Moved to trash", "Undo"),
        Notice("Link copied", "Share"),
        Notice("No internet connection", "Retry"),
        Notice("Alarm set for 07:15", "Change"),
        Notice("Saved to downloads", "View")
    )
}
