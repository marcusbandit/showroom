// PrimaryScrollableTabRow, from the Tab page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.tab.primaryscrollabletabrow

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun PrimaryScrollableTabRowExample() {
    val pager = rememberPagerState { News.size }
    val scope = rememberCoroutineScope()
    Column {
        PrimaryScrollableTabRow(pager.targetPage, edgePadding = 12.dp) {
            News.forEachIndexed { i, section ->
                Tab(
                    pager.targetPage == i, { scope.launch { pager.animateScrollToPage(i) } }, text = { Text(section.name, maxLines = 1) },
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Pages(pager, 276.dp) { page ->
            Column {
                News[page].stories.forEachIndexed { i, story ->
                    ListItem(overlineContent = { Text("${page + i * 2 + 1} h ago") }) { Text(story, maxLines = 2, overflow = TextOverflow.Ellipsis) }
                }
            }
        }
    }
}

private class Section(val name: String, vararg val stories: String)

@Composable
private fun Pages(pager: PagerState, height: Dp, page: @Composable (Int) -> Unit) =
    HorizontalPager(pager, Modifier.fillMaxWidth().height(height * LocalDensity.current.fontScale.coerceAtLeast(1f)), verticalAlignment = Alignment.Top) { page(it) }

private val News = listOf(
    Section("Top stories", "Parliament passes next year's budget", "Storm expected on the west coast", "Train fares to rise in January"),
    Section("World", "Leaders meet for climate talks", "Border crossing reopens after repairs", "Two countries sign trade agreement"),
    Section("Business", "Central bank keeps rate unchanged", "Oil price falls for third week", "Retail sales up 2 percent"),
    Section("Technology", "New chip plant to open in 2028", "Browser update fixes security flaw", "Phone sales fall for second year"),
    Section("Sports", "Home team wins 2 to 1", "Marathon route announced", "Coach to leave after the season"),
    Section("Science", "Probe enters orbit around Mars", "Study links sleep to memory", "New species of frog found"),
    Section("Health", "Flu season starts early", "Hospitals to hire 500 nurses", "Shorter wait for eye tests"),
)
