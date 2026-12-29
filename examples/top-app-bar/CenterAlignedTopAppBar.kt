// CenterAlignedTopAppBar, from the Top app bar page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.topappbar.centeralignedtopappbar

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.marcusrosado.showroom.R

@Composable
fun CenterAlignedTopAppBarExample() {
    val behavior = TopAppBarDefaults.pinnedScrollBehavior()
    UnderBar(behavior, {
        CenterAlignedTopAppBar(
            title = { Line("Settings") }, navigationIcon = { BackButton() }, actions = { Act(R.drawable.sym_search, "Search") }, scrollBehavior = behavior,
        )
    }) { inner ->
        Rows(inner) {
            items(Settings) { (icon, title, value) -> ListItem(leadingContent = { Sym(icon) }, supportingContent = { Text(value) }) { Line(title) } }
        }
    }
}

@Composable
private fun UnderBar(behavior: TopAppBarScrollBehavior, bar: @Composable () -> Unit, body: @Composable (PaddingValues) -> Unit) =
    Scaffold(Modifier.fillMaxSize().nestedScroll(behavior.nestedScrollConnection), topBar = bar) { body(it) }

@Composable
private fun Line(text: String, modifier: Modifier = Modifier, weight: FontWeight? = null) =
    Text(text, modifier, fontWeight = weight, maxLines = 1, overflow = TextOverflow.Ellipsis)

@Composable
fun BackButton(modifier: Modifier = Modifier) {
    val back = LocalBack.current ?: return
    IconButton(back, modifier) { Sym(R.drawable.sym_arrow_back, description = "Back") }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun Act(icon: Int, label: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit = {}) =
    IconButton(onClick, IconButtonDefaults.shapes(), modifier, enabled) { Sym(icon, description = label) }

@Composable
private fun Rows(inner: PaddingValues, content: LazyListScope.() -> Unit) =
    LazyColumn(Modifier.fillMaxSize(), contentPadding = inner, content = content)

val LocalBack = staticCompositionLocalOf<(() -> Unit)?> { null }

private val Settings = listOf(
    Triple(R.drawable.sym_wifi, "Network", "Wi-Fi on"),
    Triple(R.drawable.sym_bluetooth, "Connected devices", "Bluetooth on"),
    Triple(R.drawable.sym_apps, "Apps", "48 installed"),
    Triple(R.drawable.sym_notifications, "Notifications", "On"),
    Triple(R.drawable.sym_battery_android_full, "Battery", "82%"),
    Triple(R.drawable.sym_storage, "Storage", "66% used"),
    Triple(R.drawable.sym_volume_up, "Sound", "Volume 60%"),
    Triple(R.drawable.sym_light_mode, "Display", "Dark theme off"),
    Triple(R.drawable.sym_lock, "Security", "Screen lock on"),
    Triple(R.drawable.sym_location_on, "Location", "On"),
    Triple(R.drawable.sym_person, "Accounts", "2 accounts"),
    Triple(R.drawable.sym_language, "Language", "English"),
    Triple(R.drawable.sym_info, "About phone", "Android 17"),
)
