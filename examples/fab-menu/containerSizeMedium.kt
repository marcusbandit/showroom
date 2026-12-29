// containerSizeMedium, from the FAB menu page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.fabmenu.containersizemedium

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun ContainerSizeMediumExample() {
    val c = MaterialTheme.colorScheme
    FabMenuScreen(1, Alignment.CenterHorizontally, Alignment.BottomCenter, c.tertiaryContainer, c.tertiary)
}

@Composable
private fun FabMenuScreen(size: Int, side: Alignment.Horizontal, place: Alignment, container: Color, strong: Color) = MiniScreen(480.dp) {
    var open by remember { mutableStateOf(false) }
    BackHandler(open) { open = false }
    People(scrolls = false)
    FabMenu(open, { open = it }, size, Modifier.align(place), side, container = container, strong = strong)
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
private fun People(state: LazyListState = rememberLazyListState(), scrolls: Boolean = true) {
    LazyColumn(Modifier.fillMaxSize(), state, contentPadding = PaddingValues(bottom = 104.dp), userScrollEnabled = scrolls) {
        items(Sample.people.size) { i ->
            ListItem(
                leadingContent = { PersonPhoto(i, Modifier.size(48.dp).clip(CircleShape), zoom = 0.8f) },
                supportingContent = { Text(Sample.people[i].note) },
            ) { Text(Sample.people[i].name) }
        }
        item { Spacer(Modifier.navigationBarsPadding()) }
    }
}

data class Person(val name: String, val note: String)

@Composable
fun PersonPhoto(index: Int, modifier: Modifier = Modifier, zoom: Float = 0f, contentDescription: String? = null) =
    Nobody(index, modifier, contentDescription)

@Composable
private fun Nobody(index: Int, modifier: Modifier, contentDescription: String?) {
    val c = MaterialTheme.colorScheme
    val (back, front) = when (index.mod(4)) {
        0 -> c.primaryContainer to c.onPrimaryContainer
        1 -> c.tertiaryContainer to c.onTertiaryContainer
        2 -> c.secondaryContainer to c.onSecondaryContainer
        else -> c.primaryFixedDim to c.onPrimaryFixedVariant
    }
    Box(modifier.background(back).clipToBounds(), contentAlignment = Alignment.Center) {
        Icon(
            painterResource(R.drawable.sym_person_fill), contentDescription,
            Modifier.fillMaxSize(0.6f), tint = front.copy(alpha = 0.7f),
        )
    }
}

@Composable
private fun FabMenu(
    open: Boolean,
    onOpen: (Boolean) -> Unit,
    size: Int,
    modifier: Modifier = Modifier,
    side: Alignment.Horizontal = Alignment.End,
    count: Int = 5,
    container: Color = MaterialTheme.colorScheme.primaryContainer,
    strong: Color = MaterialTheme.colorScheme.primary,
) {
    val fab = ToggleFloatingActionButtonDefaults
    FloatingActionButtonMenu(
        expanded = open,
        horizontalAlignment = side,
        modifier = modifier,
        button = {
            ToggleFloatingActionButton(
                checked = open,
                onCheckedChange = onOpen,
                containerColor = fab.containerColor(container, strong),
                contentAlignment = when (side) {
                    Alignment.Start -> Alignment.TopStart
                    Alignment.CenterHorizontally -> Alignment.TopCenter
                    else -> Alignment.TopEnd
                },
                containerSize = when (size) { 0 -> fab.containerSize(); 1 -> fab.containerSizeMedium(); else -> fab.containerSizeLarge() },
                containerCornerRadius = when (size) {
                    0 -> fab.containerCornerRadius(); 1 -> fab.containerCornerRadiusMedium(); else -> fab.containerCornerRadiusLarge()
                },
            ) {
                val close by remember(this) { derivedStateOf { checkedProgress > 0.5f } }
                Sym(
                    if (close) R.drawable.sym_close else R.drawable.sym_add,
                    with(fab) {
                        Modifier.animateIcon(
                            { checkedProgress }, iconColor(contentColorFor(container), contentColorFor(strong)),
                            when (size) { 0 -> iconSize(); 1 -> iconSizeMedium(); else -> iconSizeLarge() },
                        )
                    },
                    if (close) "Close" else "Add",
                )
            }
        },
    ) {
        Acts.take(count).forEach { act ->
            FloatingActionButtonMenuItem(
                { onOpen(false) }, { Text(act.label) }, { Sym(act.icon) },
                containerColor = container,
            )
        }
    }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

private class Act(val label: String, val icon: Int, val fill: Int = icon)

val LocalNavBar = compositionLocalOf { 0.dp }

private val Acts = listOf(
    Act("Save", R.drawable.sym_save, R.drawable.sym_save_fill),
    Act("Share", R.drawable.sym_share, R.drawable.sym_share_fill),
    Act("Send", R.drawable.sym_send, R.drawable.sym_send_fill),
    Act("Reply", R.drawable.sym_reply, R.drawable.sym_reply_fill),
    Act("Archive", R.drawable.sym_archive, R.drawable.sym_archive_fill),
    Act("Download", R.drawable.sym_download, R.drawable.sym_download_fill),
    Act("Edit", R.drawable.sym_edit, R.drawable.sym_edit_fill),
    Act("Copy", R.drawable.sym_content_copy, R.drawable.sym_content_copy_fill),
)

object Sample {
    val people: List<Person> = listOf(
        Person("Emma", "555 0104"),
        Person("David", "555 0112"),
        Person("Clara", "555 0119"),
        Person("Sam", "555 0123"),
        Person("Hannah", "555 0136"),
        Person("Ben", "555 0141"),
        Person("Julia", "555 0148"),
        Person("Mark", "555 0152"),
        Person("Nina", "555 0159"),
        Person("Alex", "555 0164"),
        Person("Laura", "555 0171"),
        Person("Tom", "555 0178"),
        Person("Grace", "555 0183"),
        Person("Owen", "555 0189"),
        Person("Kate", "555 0192"),
        Person("Paul", "555 0197")
    )
}
