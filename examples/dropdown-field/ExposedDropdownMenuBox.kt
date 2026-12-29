// ExposedDropdownMenuBox, from the Dropdown field page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.dropdownfield.exposeddropdownmenubox

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun ExposedDropdownMenuBoxExample() {
    Stack(ColumnWidth) {
        PlaceField()
        val off = rememberTextFieldState(Sample.places[3].name)
        TextField(
            off, Modifier.fillMaxWidth(), enabled = false, readOnly = true, label = { Text("City") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(false) }, colors = ExposedDropdownMenuDefaults.textFieldColors(),
        )
    }
}

data class Place(val name: String, val area: String)

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

@Composable
private fun PlaceField() {
    val state = rememberTextFieldState(Sample.places[0].name)
    var open by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(open, { open = it }) {
        TextField(
            state, Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(), readOnly = true,
            label = { Text("City") }, lineLimits = TextFieldLineLimits.SingleLine,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(open) },
            colors = ExposedDropdownMenuDefaults.textFieldColors(),
        )
        ExposedDropdownMenu(open, { open = false }) {
            Sample.places.take(6).forEach { place ->
                DropdownMenuItem(
                    text = { Text(place.name) },
                    onClick = { state.setTextAndPlaceCursorAtEnd(place.name); open = false },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}

private val ColumnWidth = Modifier.widthIn(max = 420.dp).fillMaxWidth()

object Sample {
    val places: List<Place> = listOf(
        Place("Tokyo", "Japan"),
        Place("Lisbon", "Portugal"),
        Place("Lima", "Peru"),
        Place("Reykjavik", "Iceland"),
        Place("Amman", "Jordan"),
        Place("Oslo", "Norway"),
        Place("Casablanca", "Morocco"),
        Place("Athens", "Greece"),
        Place("Mexico City", "Mexico"),
        Place("Brussels", "Belgium")
    )
}
