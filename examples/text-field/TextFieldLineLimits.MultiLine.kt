// TextFieldLineLimits.MultiLine, from the Text field page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.textfield.textfieldlinelimitsmultiline

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun TextFieldLineLimitsMultiLineExample() {
    Fields {
        TextField(
            rememberTextFieldState(Sample.paragraph), Modifier.fillMaxWidth(), label = { Text("Notes") },
            // No upper limit: past one the field would scroll inside the page.
            lineLimits = TextFieldLineLimits.MultiLine(3),
        )
        OutlinedTextField(
            rememberTextFieldState(), Modifier.fillMaxWidth(), label = { Text("Notes") },
            lineLimits = TextFieldLineLimits.MultiLine(2), shape = OutlinedTextFieldDefaults.roundedShape,
        )
    }
}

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

object Sample {
    val paragraph: String =
        "Typography shapes how clearly text reads at different sizes. " +
            "Consistent spacing, open counters, and balanced line height help the eye move across each line without strain. " +
            "Simple proportions keep headings, labels, and longer paragraphs legible on paper and on screens."
}
