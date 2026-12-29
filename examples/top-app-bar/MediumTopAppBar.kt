// MediumTopAppBar, from the Top app bar page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.topappbar.mediumtopappbar

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import java.util.Locale

@Composable
fun MediumTopAppBarExample() {
    val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    UnderBar(behavior, {
        MediumTopAppBar(
            title = { Line("Storage") }, navigationIcon = { BackButton() }, actions = { MoreButton("Refresh", "Clear cache") }, scrollBehavior = behavior,
        )
    }) { inner ->
        Rows(inner) {
            item {
                Column(Modifier.padding(16.dp, 8.dp, 16.dp, 16.dp), Arrangement.spacedBy(12.dp)) {
                    Text("84 GB of 128 GB used", style = MaterialTheme.typography.titleMedium)
                    LinearProgressIndicator({ 84f / 128f }, Modifier.fillMaxWidth())
                }
            }
            items(Usage) { (icon, title, size) -> ListItem(leadingContent = { Sym(icon) }, trailingContent = { Text(size) }) { Line(title) } }
            item { Text("Large files", Modifier.padding(16.dp, 24.dp, 16.dp, 8.dp), style = MaterialTheme.typography.titleMedium) }
            items(Files.sortedByDescending { it.second.megabytes }.take(6)) { (kind, file) -> FileRow(kind.icon, file) }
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
private fun MoreButton(vararg items: String) {
    var open by remember { mutableStateOf(false) }
    Box {
        Act(R.drawable.sym_more_vert, "More") { open = true }
        DropdownMenu(open, { open = false }) { items.forEach { DropdownMenuItem({ Text(it) }, { open = false }) } }
    }
}

@Composable
private fun Act(icon: Int, label: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit = {}) =
    IconButton(onClick, IconButtonDefaults.shapes(), modifier, enabled) { Sym(icon, description = label) }

@Composable
private fun Rows(inner: PaddingValues, content: LazyListScope.() -> Unit) =
    LazyColumn(Modifier.fillMaxSize(), contentPadding = inner, content = content)

private class FileKind(val label: String, val icon: Int, val files: List<Doc>)

private class Doc(val name: String, val megabytes: Double) {
    val size = if (megabytes >= 1000) "%.1f GB".format(Locale.ROOT, megabytes / 1000) else "%.1f MB".format(Locale.ROOT, megabytes)
}

@Composable
private fun FileRow(icon: Int, file: Doc, modifier: Modifier = Modifier) =
    ListItem(modifier, leadingContent = { Sym(icon) }, supportingContent = { Text(file.size) }) { Line(file.name) }

val LocalBack = staticCompositionLocalOf<(() -> Unit)?> { null }

private val Kinds = listOf(
    FileKind("Images", R.drawable.sym_image, listOf(Doc("IMG_2041.jpg", 3.2), Doc("IMG_2038.jpg", 2.9), Doc("Scan 14.png", 1.1))),
    FileKind("Videos", R.drawable.sym_movie, listOf(Doc("VID_0312.mp4", 1240.0), Doc("VID_0309.mp4", 310.5), Doc("Screen recording.mp4", 48.2))),
    FileKind("Audio", R.drawable.sym_music_note, listOf(Doc("Recording 7.m4a", 12.4), Doc("Recording 6.m4a", 8.1), Doc("Voicemail.m4a", 0.9))),
    FileKind("Documents", R.drawable.sym_description, listOf(Doc("Contract.pdf", 0.8), Doc("Invoice November.pdf", 0.2), Doc("Budget.xlsx", 0.4))),
    FileKind("Archives", R.drawable.sym_folder_zip, emptyList()),
    FileKind("Apps", R.drawable.sym_android, listOf(Doc("calculator.apk", 6.3), Doc("notes.apk", 14.7), Doc("camera.apk", 38.0))),
)

private val Files = Kinds.flatMap { kind -> kind.files.map { kind to it } }

private val Usage = listOf(
    Triple(R.drawable.sym_image, "Photos", "31 GB"), Triple(R.drawable.sym_apps, "Apps", "24 GB"),
    Triple(R.drawable.sym_movie, "Videos", "13 GB"), Triple(R.drawable.sym_android, "System", "11 GB"),
    Triple(R.drawable.sym_music_note, "Audio", "4 GB"), Triple(R.drawable.sym_description, "Documents", "1 GB"),
)
