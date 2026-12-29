// TextFieldLabelPosition, from the Text field page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.textfield.textfieldlabelposition

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun TextFieldLabelPositionExample() {
    Fields {
        val label: @Composable TextFieldLabelScope.() -> Unit = { Text("City") }
        val wide = Modifier.fillMaxWidth()
        Position("Inside") {
            TextField(rememberTextFieldState(), wide, labelPosition = TextFieldLabelPosition.Inside(), label = label, lineLimits = One)
        }
        Position("isAlwaysMinimized") {
            TextField(
                rememberTextFieldState(), wide, labelPosition = TextFieldLabelPosition.Inside(isAlwaysMinimized = true), label = label,
                placeholder = { Text(Sample.places[0].name) }, lineLimits = One,
            )
        }
        Position("Cutout") {
            OutlinedTextField(
                rememberTextFieldState(), wide, lineLimits = One, label = label,
                labelPosition = TextFieldLabelPosition.Cutout(minimizedAlignment = Alignment.CenterHorizontally, expandedAlignment = Alignment.CenterHorizontally),
            )
        }
        Position("Above") {
            OutlinedTextField(
                rememberTextFieldState(), wide, labelPosition = TextFieldLabelPosition.Above(), label = label,
                placeholder = { Text(Sample.places[2].name) }, lineLimits = One, shape = OutlinedTextFieldDefaults.roundedShape,
            )
        }
    }
}

data class Place(val name: String, val area: String)

@Composable
private fun Fields(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    Stack(modifier.widthIn(max = 420.dp).fillMaxWidth(), content = content)

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

@Composable
private fun Position(name: String, field: @Composable () -> Unit) = Stack(gap = 6.dp, align = Alignment.Start) {
    Tag(name)
    field()
}

@Composable
fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(remember(text) { text.wrappable() }, modifier, color = color, style = MaterialTheme.typography.labelMedium)

fun String.wrappable() = replace(Hump, "\u200B")

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")

private val One = TextFieldLineLimits.SingleLine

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
