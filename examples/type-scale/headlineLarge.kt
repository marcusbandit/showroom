// headlineLarge, from the Type scale page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.typescale.headlinelarge

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun HeadlineLargeExample() {
    val g = 1
    val group = Styles[g]
    val type = MaterialTheme.typography
    Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(20.dp)) {
        group.forEach { s ->
            var asked by remember { mutableStateOf(false) }
            Column(Modifier.fillMaxWidth().quietClick { asked = !asked }, Arrangement.spacedBy(4.dp)) {
                Text(example(g), style = s.pick(type))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Tag(s.name, color = MaterialTheme.colorScheme.primary)
                    AnimatedVisibility(asked, enter = fadeIn() + expandHorizontally(), exit = fadeOut() + shrinkHorizontally()) {
                        Tag(s.pick(type).numbers())
                    }
                }
            }
        }
    }
}

private class Style(val name: String, val pick: (Typography) -> TextStyle, val strong: (Typography) -> TextStyle)

@Composable
fun Modifier.quietClick(onClick: () -> Unit) = clickable(interactionSource = null, indication = null, onClick = onClick)

private fun example(group: Int) = when (group) {
    0 -> Sample.people[0].name
    1 -> "Early flight on Monday"
    2 -> "Open daily nine to five"
    3 -> Sample.paragraph
    else -> Sample.actions.take(4).joinToString("  ")
}

data class Person(val name: String, val note: String)

@Composable
fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) =
    Text(remember(text) { text.wrappable() }, modifier, color = color, style = MaterialTheme.typography.labelMedium)

fun String.wrappable() = replace(Hump, "\u200B")

private fun TextStyle.numbers() = "${fontSize.value.roundToInt()} / ${lineHeight.value.roundToInt()}  ${fontWeight?.weight ?: 400}"

private val Hump = Regex("(?<=[a-z0-9])(?=[A-Z])")

private val Styles: List<List<Style>> = listOf(
    listOf(
        Style("displayLarge", { it.displayLarge }, { it.displayLargeEmphasized }),
        Style("displayMedium", { it.displayMedium }, { it.displayMediumEmphasized }),
        Style("displaySmall", { it.displaySmall }, { it.displaySmallEmphasized }),
    ),
    listOf(
        Style("headlineLarge", { it.headlineLarge }, { it.headlineLargeEmphasized }),
        Style("headlineMedium", { it.headlineMedium }, { it.headlineMediumEmphasized }),
        Style("headlineSmall", { it.headlineSmall }, { it.headlineSmallEmphasized }),
    ),
    listOf(
        Style("titleLarge", { it.titleLarge }, { it.titleLargeEmphasized }),
        Style("titleMedium", { it.titleMedium }, { it.titleMediumEmphasized }),
        Style("titleSmall", { it.titleSmall }, { it.titleSmallEmphasized }),
    ),
    listOf(
        Style("bodyLarge", { it.bodyLarge }, { it.bodyLargeEmphasized }),
        Style("bodyMedium", { it.bodyMedium }, { it.bodyMediumEmphasized }),
        Style("bodySmall", { it.bodySmall }, { it.bodySmallEmphasized }),
    ),
    listOf(
        Style("labelLarge", { it.labelLarge }, { it.labelLargeEmphasized }),
        Style("labelMedium", { it.labelMedium }, { it.labelMediumEmphasized }),
        Style("labelSmall", { it.labelSmall }, { it.labelSmallEmphasized }),
    ),
)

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

    val actions: List<String> = listOf(
        "Save",
        "Share",
        "Send",
        "Reply",
        "Archive",
        "Download",
        "Edit",
        "Copy",
        "Print",
        "Schedule",
        "Pin",
        "Add note"
    )

    val paragraph: String =
        "Typography shapes how clearly text reads at different sizes. " +
            "Consistent spacing, open counters, and balanced line height help the eye move across each line without strain. " +
            "Simple proportions keep headings, labels, and longer paragraphs legible on paper and on screens."
}
