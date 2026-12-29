// SecondaryScrollableTabRow, from the Tab page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.tab.secondaryscrollabletabrow

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import java.util.Locale

@Composable
fun SecondaryScrollableTabRowExample() {
    var at by remember { mutableIntStateOf(1) }
    Column {
        SecondaryScrollableTabRow(at, edgePadding = 12.dp) {
            Kinds.forEachIndexed { i, kind ->
                Tab(
                    at == i, { at = i }, enabled = kind.files.isNotEmpty(), text = { Text(kind.label, maxLines = 1) },
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Turn(at, Modifier.height(224.dp * LocalDensity.current.fontScale.coerceAtLeast(1f))) { i ->
            Column { Kinds[i].files.forEach { FileRow(Kinds[i].icon, it) } }
        }
    }
}

private class FileKind(val label: String, val icon: Int, val files: List<Doc>)

private class Doc(val name: String, val megabytes: Double) {
    val size = if (megabytes >= 1000) "%.1f GB".format(Locale.ROOT, megabytes / 1000) else "%.1f MB".format(Locale.ROOT, megabytes)
}

@Composable
private fun Turn(at: Int, modifier: Modifier = Modifier, content: @Composable (Int) -> Unit) {
    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        at, modifier.fillMaxSize(), label = "page",
        transitionSpec = {
            fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), 0.96f) togetherWith fadeOut(motion.fastEffectsSpec())
        },
    ) { content(it) }
}

@Composable
private fun FileRow(icon: Int, file: Doc, modifier: Modifier = Modifier) =
    ListItem(modifier, leadingContent = { Sym(icon) }, supportingContent = { Text(file.size) }) { Line(file.name) }

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun Line(text: String, modifier: Modifier = Modifier, weight: FontWeight? = null) =
    Text(text, modifier, fontWeight = weight, maxLines = 1, overflow = TextOverflow.Ellipsis)

private val Kinds = listOf(
    FileKind("Images", R.drawable.sym_image, listOf(Doc("IMG_2041.jpg", 3.2), Doc("IMG_2038.jpg", 2.9), Doc("Scan 14.png", 1.1))),
    FileKind("Videos", R.drawable.sym_movie, listOf(Doc("VID_0312.mp4", 1240.0), Doc("VID_0309.mp4", 310.5), Doc("Screen recording.mp4", 48.2))),
    FileKind("Audio", R.drawable.sym_music_note, listOf(Doc("Recording 7.m4a", 12.4), Doc("Recording 6.m4a", 8.1), Doc("Voicemail.m4a", 0.9))),
    FileKind("Documents", R.drawable.sym_description, listOf(Doc("Contract.pdf", 0.8), Doc("Invoice November.pdf", 0.2), Doc("Budget.xlsx", 0.4))),
    FileKind("Archives", R.drawable.sym_folder_zip, emptyList()),
    FileKind("Apps", R.drawable.sym_android, listOf(Doc("calculator.apk", 6.3), Doc("notes.apk", 14.7), Doc("camera.apk", 38.0))),
)
