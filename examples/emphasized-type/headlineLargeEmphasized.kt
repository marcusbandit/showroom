// headlineLargeEmphasized, from the Emphasized type page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.emphasizedtype.headlinelargeemphasized

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

@Composable
fun HeadlineLargeEmphasizedExample() {
    val g = 1
    val group = Styles[g]
    val type = MaterialTheme.typography
    Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(24.dp)) {
        group.forEach { s ->
            var swapped by remember { mutableStateOf(false) }
            val words = if (g == 3) Sample.mails[2].snippet else example(g)
            var asked by remember { mutableStateOf(false) }
            Column(
                Modifier.fillMaxWidth().combinedClickable(null, null, onLongClick = { asked = !asked }) { swapped = !swapped },
                Arrangement.spacedBy(2.dp),
            ) {
                listOf(swapped, !swapped).forEach { strong ->
                    val style = if (strong) s.strong(type) else s.pick(type)
                    val color by animateColorAsState(
                        if (strong) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        MaterialTheme.motionScheme.defaultEffectsSpec(), label = "color",
                    )
                    Text(words, color = color, style = style)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Tag(if (strong) "${s.name}Emphasized" else s.name)
                        AnimatedVisibility(asked, enter = fadeIn() + expandHorizontally(), exit = fadeOut() + shrinkHorizontally()) {
                            Tag("${style.fontWeight?.weight ?: 400}")
                        }
                    }
                }
            }
        }
    }
}

data class Mail(val from: String, val subject: String, val snippet: String, val time: String)

private class Style(val name: String, val pick: (Typography) -> TextStyle, val strong: (Typography) -> TextStyle)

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

    val mails: List<Mail> = listOf(
        Mail(
            "Emma",
            "Meeting moved to 14:00",
            "We pushed the weekly call back by an hour today.",
            "16:40"
        ),
        Mail(
            "Payroll",
            "Statement for November",
            "Your monthly pay statement is ready to view in your account.",
            "14:15"
        ),
        Mail(
            "Clara",
            "Photos from Tuesday",
            "I added the pictures from the site visit to the shared folder.",
            "11:30"
        ),
        Mail(
            "IT",
            "Password changed",
            "Your account password was updated from a new browser.",
            "09:05"
        ),
        Mail(
            "Hannah",
            "Lunch tomorrow",
            "Let me know if noon works to grab lunch near the office.",
            "Yesterday"
        ),
        Mail(
            "Calendar",
            "Appointment reminder",
            "Your dentist appointment is scheduled for Thursday at 10:00.",
            "Yesterday"
        ),
        Mail(
            "Julia",
            "Office event photos",
            "Here are the photos from last week if you want to save them.",
            "Dec 21"
        ),
        Mail(
            "Billing",
            "Invoice for November",
            "Your November invoice is attached and due on the first of the month.",
            "Dec 20"
        ),
        Mail(
            "Nina",
            "Updated schedule",
            "I sent over the revised dates for next month.",
            "Dec 19"
        ),
        Mail(
            "Support",
            "Ticket closed",
            "Your request has been marked as resolved.",
            "Dec 17"
        )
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
