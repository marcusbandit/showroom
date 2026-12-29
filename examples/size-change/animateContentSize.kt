// animateContentSize, from the Size change page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.sizechange.animatecontentsize

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun AnimateContentSizeExample() {
    var open by remember { mutableStateOf(false) }
    Surface({ open = !open }, Modifier.widthIn(max = 480.dp).fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.tertiaryContainer) {
        Text(
            Sample.paragraph, Modifier.padding(20.dp).animateContentSize(MaterialTheme.motionScheme.defaultSpatialSpec()),
            style = MaterialTheme.typography.titleLarge, maxLines = if (open) 20 else 2, overflow = TextOverflow.Ellipsis,
        )
    }
}

object Sample {
    val paragraph: String =
        "Typography shapes how clearly text reads at different sizes. " +
            "Consistent spacing, open counters, and balanced line height help the eye move across each line without strain. " +
            "Simple proportions keep headings, labels, and longer paragraphs legible on paper and on screens."
}
