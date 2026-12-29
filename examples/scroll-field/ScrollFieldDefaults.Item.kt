// ScrollFieldDefaults.Item, from the Scroll field page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.scrollfield.scrollfielddefaultsitem

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

@Composable
fun ScrollFieldDefaultsItemExample() {
    val names = Sample.interests
    ScrollField(
        rememberScrollFieldState(names.size, 2), "Interest", Modifier.size(280.dp, 160.dp),
        fieldAccessibilityDescription = { names[it] },
    ) { i, selected, _ ->
        val p by animateFloatAsState(if (selected) 1f else 0f, MaterialTheme.motionScheme.fastSpatialSpec(), label = "pick")
        val c = MaterialTheme.colorScheme
        Text(
            names[i],
            Modifier.graphicsLayer { scaleX = 0.8f + 0.2f * p; scaleY = scaleX },
            color = if (selected) c.primary else c.outline,
            style = MaterialTheme.typography.headlineSmallEmphasized, maxLines = 1,
        )
    }
}

object Sample {
    val interests: List<String> = listOf(
        "Music",
        "Sports",
        "Travel",
        "News",
        "Food",
        "Science",
        "Film",
        "Books"
    )
}
