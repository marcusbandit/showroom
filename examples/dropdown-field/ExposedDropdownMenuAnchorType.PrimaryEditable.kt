// ExposedDropdownMenuAnchorType.PrimaryEditable, from the Dropdown field page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.dropdownfield.exposeddropdownmenuanchortypeprimaryeditable

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun ExposedDropdownMenuAnchorTypePrimaryEditableExample() {
    FilterField()
}

@Composable
private fun FilterField() {
    val state = rememberTextFieldState()
    var open by remember { mutableStateOf(false) }
    val typed = state.text.toString()
    val hits = remember(typed) { Sample.places.filter { it.name.contains(typed.trim(), ignoreCase = true) || it.area.contains(typed.trim(), ignoreCase = true) } }
    val shown = open && hits.isNotEmpty()
    ExposedDropdownMenuBox(shown, { open = it }, ColumnWidth) {
        OutlinedTextField(
            state, Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable).fillMaxWidth(),
            label = { Text("City") }, lineLimits = TextFieldLineLimits.SingleLine,
            leadingIcon = { Sym(R.drawable.sym_location_on) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(shown, Modifier.menuAnchor(ExposedDropdownMenuAnchorType.SecondaryEditable))
            },
            // Only typing runs this, so choosing from the menu does not open it again.
            inputTransformation = InputTransformation { open = true },
            shape = OutlinedTextFieldDefaults.roundedShape,
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
        )
        ExposedDropdownMenu(shown, { open = false }, shape = MenuDefaults.standaloneGroupShape, containerColor = MenuDefaults.groupStandardContainerColor) {
            hits.forEachIndexed { i, place ->
                DropdownMenuItem(
                    onClick = { state.setTextAndPlaceCursorAtEnd(place.name); open = false },
                    text = { Text(markMatch(place.name, typed)) },
                    shape = MenuDefaults.itemShape(i, hits.size).shape,
                    supportingText = { Text(markMatch(place.area, typed)) },
                )
            }
        }
    }
}

data class Place(val name: String, val area: String)

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
internal fun markMatch(text: String, query: String): AnnotatedString {
    val q = query.trim()
    val at = if (q.isEmpty()) -1 else text.indexOf(q, ignoreCase = true)
    val color = MaterialTheme.colorScheme.primary
    return remember(text, q, color) {
        buildAnnotatedString {
            append(text)
            if (at >= 0) addStyle(SpanStyle(color = color, fontWeight = FontWeight.Bold), at, at + q.length)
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
