// MediumFlexibleTopAppBar, from the Top app bar page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.topappbar.mediumflexibletopappbar

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.marcusrosado.showroom.R
import java.util.Locale

@Composable
fun MediumFlexibleTopAppBarExample() {
    val behavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var bySize by remember { mutableStateOf(false) }
    val files = if (bySize) Files.sortedByDescending { it.second.megabytes } else Files.sortedBy { it.second.name.lowercase() }
    UnderBar(behavior, {
        MediumFlexibleTopAppBar(
            title = { Line("Downloads") }, subtitle = { Line("${Files.size} files") }, navigationIcon = { BackButton() },
            actions = { Act(R.drawable.sym_sort, if (bySize) "Sort by name" else "Sort by size") { bySize = !bySize } },
            titleHorizontalAlignment = Alignment.CenterHorizontally, scrollBehavior = behavior,
        )
    }) { inner ->
        Rows(inner) { items(files, key = { it.second.name }) { (kind, file) -> FileRow(kind.icon, file, Modifier.animateItem()) } }
    }
}

private class FileKind(val label: String, val icon: Int, val files: List<Doc>)

private class Doc(val name: String, val megabytes: Double) {
    val size = if (megabytes >= 1000) "%.1f GB".format(Locale.ROOT, megabytes / 1000) else "%.1f MB".format(Locale.ROOT, megabytes)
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
