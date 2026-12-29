package com.marcusrosado.showroom.ui

import android.widget.Toast
import androidx.compose.animation.graphics.res.animatedVectorResource
import androidx.compose.animation.graphics.res.rememberAnimatedVectorPainter
import androidx.compose.animation.graphics.vector.AnimatedImageVector
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.data.People
import com.marcusrosado.showroom.data.Updates
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch

@Composable
fun About(updates: Updates, seam: Seam?, people: People, onIntro: (Int) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val links = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    var photos by remember { mutableStateOf(people.allowed) }
    LifecycleResumeEffect(people) {
        photos = people.allowed
        onPauseOrDispose { }
    }
    val check: () -> Unit = {
        if (!checking) scope.launch {
            checking = true
            try {
                if (updates.check()) onDismiss()
                else Toast.makeText(context, "No new updates available", Toast.LENGTH_SHORT).show()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(context, e.message ?: e.toString(), Toast.LENGTH_SHORT).show()
            } finally {
                checking = false
            }
        }
    }
    BottomSheet(seam, onDismiss, whole = true) {
        Row(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 20.dp),
            Arrangement.spacedBy(16.dp), Alignment.CenterVertically,
        ) {
            Logo(Modifier.size(72.dp))
            Column {
                Text("Showroom", style = MaterialTheme.typography.headlineSmallEmphasized)
                Text(updates.version, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
            }
        }
        Column(Modifier.padding(horizontal = 16.dp), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            val colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest)
            val count = if (photos) 4 else 5
            SegmentedListItem(
                onClick = check,
                shapes = ListItemDefaults.segmentedShapes(0, count),
                colors = colors,
                leadingContent = { Sym(R.drawable.sym_update) },
                trailingContent = if (checking) ({ CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 3.dp) }) else null,
            ) { Text("Check for updates") }
            SegmentedListItem(
                onClick = { links.openUri("${Updates.Repo}/releases/tag/v${updates.version}") },
                shapes = ListItemDefaults.segmentedShapes(1, count),
                colors = colors,
                leadingContent = { Sym(R.drawable.sym_new_releases) },
            ) { Text("What\u2019s new") }
            SegmentedListItem(
                onClick = { links.openUri(Updates.Repo) },
                shapes = ListItemDefaults.segmentedShapes(2, count),
                colors = colors,
                leadingContent = { Sym(R.drawable.sym_code) },
            ) { Text("GitHub") }
            SegmentedListItem(
                onClick = { onIntro(0) },
                shapes = ListItemDefaults.segmentedShapes(3, count),
                colors = colors,
                leadingContent = { Sym(R.drawable.sym_play_arrow_fill) },
            ) { Text("Show intro") }
            if (!photos) SegmentedListItem(
                onClick = { onIntro(Photos) },
                shapes = ListItemDefaults.segmentedShapes(4, count),
                colors = colors,
                leadingContent = { Sym(R.drawable.sym_photo_library) },
            ) { Text("Use your photos") }
        }
    }
}

/** The logo putting itself together, once when it appears, and again on every tap. */
@Composable
internal fun Logo(modifier: Modifier) {
    var plays by remember { mutableIntStateOf(0) }
    val image = AnimatedImageVector.animatedVectorResource(R.drawable.logo_in)
    Box(modifier.pointerInput(Unit) { detectTapGestures { plays++ } }, Alignment.Center) {
        key(plays) {
            var end by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) { end = true }
            // A third of the drawing is margin, as in every launcher icon.
            Image(rememberAnimatedVectorPainter(image, end), null, Modifier.requiredSize(108.dp))
        }
    }
}
