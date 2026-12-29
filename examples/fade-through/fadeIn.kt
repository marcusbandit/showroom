// fadeIn, from the Fade through page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.fadethrough.fadein

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun FadeInExample() {
    var tab by remember { mutableIntStateOf(0) }
    val spec = fadeThrough()
    MiniScreen(460.dp) {
        Column(Modifier.fillMaxSize()) {
            AnimatedContent(tab, Modifier.weight(1f).fillMaxWidth(), transitionSpec = { spec }, label = "tab") { i ->
                when (i) {
                    0 -> PersonPhoto(4, Modifier.fillMaxSize().padding(16.dp).clip(RoundedCornerShape(28.dp)))
                    1 -> Column(Modifier.fillMaxSize().padding(16.dp).clipToBounds(), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                        repeat(4) { k ->
                            SegmentedListItem(
                                {}, ListItemDefaults.segmentedShapes(k, 4),
                                leadingContent = { PersonPhoto(k, Modifier.size(44.dp).clip(CircleShape), zoom = 0.8f) },
                                supportingContent = { Text(Sample.mails[k].subject, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            ) { Text(name(k)) }
                        }
                    }
                    else -> Column(Modifier.fillMaxSize().padding(16.dp), Arrangement.spacedBy(8.dp)) {
                        repeat(2) { r ->
                            Row(Modifier.weight(1f), Arrangement.spacedBy(8.dp)) {
                                repeat(2) { k ->
                                    PersonPhoto(6 + r * 2 + k, Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(28.dp)), zoom = 0.2f)
                                }
                            }
                        }
                    }
                }
            }
            ShortNavigationBar {
                listOf(
                    Triple(R.drawable.sym_home, R.drawable.sym_home_fill, 0), Triple(R.drawable.sym_mail, R.drawable.sym_mail_fill, 1),
                    Triple(R.drawable.sym_bookmark, R.drawable.sym_bookmark_fill, 4),
                ).forEachIndexed { i, (line, fill, label) ->
                    ShortNavigationBarItem(i == tab, { tab = i }, { Sym(if (i == tab) fill else line) }, { Text(Sample.tabs[label]) })
                }
            }
        }
    }
}

data class Mail(val from: String, val subject: String, val snippet: String, val time: String)

@Composable
private fun fadeThrough(): ContentTransform {
    val motion = MaterialTheme.motionScheme
    return (fadeIn(tween(210, 90, LinearOutSlowInEasing)) + scaleIn(motion.defaultSpatialSpec(), 0.9f)) togetherWith
        fadeOut(tween(90, easing = FastOutLinearInEasing))
}

@Composable
fun MiniScreen(height: Dp = 420.dp, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier.fillMaxWidth().height(height).clipToBounds()
            .background(MaterialTheme.colorScheme.surface)
            .consumeWindowInsets(WindowInsets(1000.dp, 1000.dp, 1000.dp, 1000.dp)),
    ) { CompositionLocalProvider(LocalNavBar provides 0.dp) { content() } }
}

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

private fun name(i: Int) = Sample.people[i.mod(Sample.people.size)].name

data class Person(val name: String, val note: String)

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

val LocalNavBar = compositionLocalOf { 0.dp }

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

    val tabs: List<String> = listOf(
        "Home",
        "Inbox",
        "Calendar",
        "Music",
        "Saved",
        "Notes"
    )
}
