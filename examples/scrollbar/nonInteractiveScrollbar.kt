// nonInteractiveScrollbar, from the Scrollbar page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.scrollbar.noninteractivescrollbar

import androidx.annotation.DrawableRes
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.marcusrosado.showroom.R
import kotlinx.coroutines.delay

@Composable
fun NonInteractiveScrollbarExample() {
    val state = rememberLazyListState()
    // It fades away while nothing moves, so it shows itself once.
    LaunchedEffect(Unit) { delay(400); state.animateScrollBy(240f) }
    LazyColumn(
        Modifier.fillMaxSize().then(state.scrollIndicatorState?.let { Modifier.nonInteractiveScrollbar(it, Orientation.Vertical) } ?: Modifier),
        state,
    ) {
        items(Sample.searches.size * 4) { i ->
            ListItem(leadingContent = { Sym(R.drawable.sym_search) }) { Text(Sample.searches[i % Sample.searches.size]) }
        }
        item { UnderBar() }
    }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun UnderBar() = Spacer(Modifier.navigationBarsPadding())

object Sample {
    val searches: List<String> = listOf(
        "Weather tomorrow",
        "Flights to Oslo",
        "Train schedule",
        "Post office hours",
        "Currency converter",
        "Grocery store nearby",
        "Passport renewal",
        "Local news",
        "Parking near station",
        "Time in Tokyo"
    )
}
