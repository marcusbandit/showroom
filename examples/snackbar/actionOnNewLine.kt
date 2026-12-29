// actionOnNewLine, from the Snackbar page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.snackbar.actiononnewline

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
fun ActionOnNewLineExample() {
    SnackStage(168.dp, { Snackbar(it, actionOnNewLine = true) }) {
        val ask = Sample.asks[it % Sample.asks.size]
        showSnackbar(ask.text, ask.confirm, withDismissAction = true)
    }
}

data class Ask(val title: String, val text: String, val confirm: String, val dismiss: String)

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

val LocalNavBar = compositionLocalOf { 0.dp }

object Sample {
    val asks: List<Ask> = listOf(
        Ask(
            "Delete message?",
            "This message will be permanently removed.",
            "Delete",
            "Cancel"
        ),
        Ask(
            "Sign out?",
            "You will need to sign in again to sync your account.",
            "Sign out",
            "Stay signed in"
        ),
        Ask(
            "Discard draft?",
            "Your unsent changes will be lost.",
            "Discard",
            "Keep editing"
        ),
        Ask(
            "Allow location access?",
            "Used to show local weather and nearby places.",
            "Allow",
            "Not now"
        ),
        Ask(
            "Reset settings?",
            "All settings will return to their default values.",
            "Reset",
            "Cancel"
        )
    )
}
