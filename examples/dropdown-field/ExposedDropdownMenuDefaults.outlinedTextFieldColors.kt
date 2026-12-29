// ExposedDropdownMenuDefaults.outlinedTextFieldColors, from the Dropdown field page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.dropdownfield.exposeddropdownmenudefaultsoutlinedtextfieldcolors

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun ExposedDropdownMenuDefaultsOutlinedTextFieldColorsExample() {
    PersonField()
}

@Composable
private fun PersonField() {
    var who by remember { mutableIntStateOf(2) }
    val state = rememberTextFieldState(Sample.people[2].name)
    var open by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(open, { open = it }, ColumnWidth) {
        OutlinedTextField(
            state, Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(), readOnly = true,
            lineLimits = TextFieldLineLimits.SingleLine,
            leadingIcon = { Face(who, 32.dp) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(open) },
            shape = CircleShape,
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
        )
        ExposedDropdownMenu(open, { open = false }, shape = MenuDefaults.standaloneGroupShape, containerColor = MenuDefaults.groupVibrantContainerColor) {
            repeat(5) { i ->
                SelectableDropdownMenuItem(
                    selected = i == who,
                    onClick = { who = i; state.setTextAndPlaceCursorAtEnd(Sample.people[i].name); open = false },
                    text = { Text(Sample.people[i].name) },
                    shapes = MenuDefaults.itemShape(i, 5),
                    leadingIcon = { Face(i, 32.dp) },
                    colors = MenuDefaults.selectableItemVibrantColors(),
                )
            }
        }
    }
}

data class Person(val name: String, val note: String)

@Composable
private fun Face(index: Int, size: Dp, zoom: Float = 0.8f) = PersonPhoto(index, Modifier.size(size).clip(CircleShape), zoom = zoom)

@Composable
fun PersonPhoto(index: Int, modifier: Modifier = Modifier, zoom: Float = 0f, contentDescription: String? = null) =
    Nobody(index, modifier, contentDescription)

@Composable
private fun Nobody(index: Int, modifier: Modifier, contentDescription: String?) {
    val c = MaterialTheme.colorScheme
    val (back, front) = when (index.mod(4)) {
        0 -> c.primaryContainer to c.onPrimaryContainer
        1 -> c.tertiaryContainer to c.onTertiaryContainer
        2 -> c.secondaryContainer to c.onSecondaryContainer
        else -> c.primaryFixedDim to c.onPrimaryFixedVariant
    }
    Box(modifier.background(back).clipToBounds(), contentAlignment = Alignment.Center) {
        Icon(
            painterResource(R.drawable.sym_person_fill), contentDescription,
            Modifier.fillMaxSize(0.6f), tint = front.copy(alpha = 0.7f),
        )
    }
}

private val ColumnWidth = Modifier.widthIn(max = 420.dp).fillMaxWidth()

object Sample {
    val people: List<Person> = listOf(
        Person("Emma", "555 0104"),
        Person("David", "555 0112"),
        Person("Clara", "555 0119"),
        Person("Sam", "555 0123"),
        Person("Hannah", "555 0136"),
        Person("Ben", "555 0141"),
        Person("Julia", "555 0148"),
        Person("Mark", "555 0152"),
        Person("Nina", "555 0159"),
        Person("Alex", "555 0164"),
        Person("Laura", "555 0171"),
        Person("Tom", "555 0178"),
        Person("Grace", "555 0183"),
        Person("Owen", "555 0189"),
        Person("Kate", "555 0192"),
        Person("Paul", "555 0197")
    )
}
