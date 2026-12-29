// rememberScrollFieldState, from the Scroll field page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.scrollfield.rememberscrollfieldstate

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RememberScrollFieldStateExample() {
    Countdown()
}

@Composable
private fun Countdown() {
    val minutes = rememberWheel(60, 1)
    val seconds = rememberWheel(60, 30)
    val scope = rememberCoroutineScope()
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        while (running) {
            delay(1000)
            val s = seconds.state.selectedOption
            if (minutes.state.selectedOption == 0 && s == 0) { running = false; break }
            // On their own: a finger on a wheel must not stop the clock, and a pause must not stop a wheel halfway.
            scope.launch { seconds.roll(-1) }
            if (s == 0) scope.launch { minutes.roll(-1) }
        }
    }
    Stack(gap = 20.dp) {
        Row(Modifier, Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
            val field = Modifier.size(108.dp, 160.dp)
            ScrollField(minutes.state, "Minutes", field)
            Text(":", style = MaterialTheme.typography.displayMediumEmphasized)
            ScrollField(seconds.state, "Seconds", field)
        }
        FilledIconToggleButton(
            running, { running = it }, shapes = IconButtonDefaults.toggleableShapes(), modifier = Modifier.size(96.dp, 56.dp),
        ) { Sym(if (running) R.drawable.sym_pause_fill else R.drawable.sym_play_arrow_fill, description = if (running) "Pause" else "Start") }
    }
}

@Composable
private fun rememberWheel(count: Int, index: Int): Wheel {
    val pager = rememberPagerState(count * 10_000 + index) { Int.MAX_VALUE }
    return remember(pager) { Wheel(pager, count) }
}

private class Wheel(private val pager: PagerState, count: Int) {
    val state = ScrollFieldState(pager, count)

    suspend fun roll(by: Int) = pager.animateScrollToPage(pager.currentPage + by)
}

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)
