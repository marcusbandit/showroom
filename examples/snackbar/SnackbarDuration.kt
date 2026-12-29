// SnackbarDuration, from the Snackbar page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.snackbar.snackbarduration

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun SnackbarDurationExample() {
    MiniScreen(232.dp) {
        val host = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        Flow(Modifier.align(Alignment.TopCenter).padding(top = 32.dp, start = 16.dp, end = 16.dp), gap = 8.dp) {
            SnackbarDuration.entries.forEachIndexed { i, duration ->
                FilledTonalButton(
                    onClick = {
                        host.currentSnackbarData?.dismiss()
                        scope.launch { host.showSnackbar(notice(i).text, withDismissAction = true, duration = duration) }
                    },
                    shapes = ButtonDefaults.shapes(),
                ) { Text(duration.name) }
            }
        }
        SnackbarHost(host, Modifier.align(Alignment.BottomCenter).widthIn(max = 600.dp))
    }
}

@Composable
fun MiniScreen(height: Dp = 420.dp, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier.fillMaxWidth().height(height).clipToBounds()
            .background(MaterialTheme.colorScheme.surface)
            .consumeWindowInsets(WindowInsets(1000.dp, 1000.dp, 1000.dp, 1000.dp)),
    ) { CompositionLocalProvider(LocalNavBar provides 0.dp) { content() } }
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
