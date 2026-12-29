// MultiChoiceSegmentedButtonRow, from the Segmented button page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.segmentedbutton.multichoicesegmentedbuttonrow

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MultiChoiceSegmentedButtonRowExample() {
    val padding = PaddingValues(horizontal = 6.dp)
    var on by remember { mutableIntStateOf(3) }
    MultiChoiceSegmentedButtonRow(Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
        repeat(3) { i ->
            SegmentedButton(
                on shr i and 1 == 1, { on = on xor (1 shl i) }, SegmentedButtonDefaults.itemShape(i, 3), contentPadding = padding,
            ) { Text(Sample.filters[i], maxLines = 1) }
        }
    }
}

object Sample {
    val filters: List<String> = listOf(
        "Unread",
        "Starred",
        "Today",
        "This week",
        "With photos",
        "Nearby",
        "Open now",
        "Free"
    )
}
