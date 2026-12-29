// SingleChoiceSegmentedButtonRow, from the Segmented button page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.segmentedbutton.singlechoicesegmentedbuttonrow

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun SingleChoiceSegmentedButtonRowExample() {
    val padding = PaddingValues(horizontal = 6.dp)
    Stack {
        var picked by remember { mutableIntStateOf(0) }
        SingleChoiceSegmentedButtonRow(Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
            repeat(3) { i ->
                SegmentedButton(picked == i, { picked = i }, SegmentedButtonDefaults.itemShape(i, 3), contentPadding = padding) {
                    Text(Sample.tabs[i], maxLines = 1)
                }
            }
        }
        SingleChoiceSegmentedButtonRow(Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
            repeat(3) { i ->
                SegmentedButton(i == 1, {}, SegmentedButtonDefaults.itemShape(i, 3), enabled = false, contentPadding = padding) {
                    Text(Sample.tabs[i], maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

object Sample {
    val tabs: List<String> = listOf(
        "Home",
        "Inbox",
        "Calendar",
        "Music",
        "Saved",
        "Notes"
    )
}
