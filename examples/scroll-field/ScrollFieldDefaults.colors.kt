// ScrollFieldDefaults.colors, from the Scroll field page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.scrollfield.scrollfielddefaultscolors

import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ScrollFieldDefaultsColorsExample() {
    val c = MaterialTheme.colorScheme
    val state = rememberScrollFieldState(100, 42)
    ScrollField(
        state, "Number", Modifier.size(140.dp, 200.dp),
        colors = ScrollFieldDefaults.colors(
            containerColor = c.primaryContainer, contentColor = c.onPrimaryContainer.copy(alpha = 0.5f), selectedContentColor = c.onPrimaryContainer,
        ),
        selectionAnimationSpec = ScrollFieldDefaults.overshootSelectionAnimationSpec,
        flingBehavior = ScrollFieldDefaults.flingBehavior(state, maxFlingItems = 40),
    )
}
