// Scaffold, from the Scaffold page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.scaffold.scaffold

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlinx.coroutines.launch

@Composable
fun ScaffoldExample() {
    Inbox()
}

@Composable
private fun Inbox() {
    // One is left out for the button to add.
    val here = remember { Sample.mails.indices.drop(1).toMutableStateList() }
    val starred = remember { mutableStateListOf(2, 4) }
    var saved by remember { mutableStateOf(false) }
    val snackbars = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val list = rememberLazyListState()
    val behavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    fun say(text: String, action: String, undo: () -> Unit) = scope.launch {
        snackbars.currentSnackbarData?.dismiss()
        if (snackbars.showSnackbar(text, action, duration = SnackbarDuration.Short) == SnackbarResult.ActionPerformed) undo()
    }
    Scaffold(
        Modifier.nestedScroll(behavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(Sample.tabs[if (saved) 4 else 1]) },
                navigationIcon = { BackButton() },
                actions = { Box(Modifier.padding(end = 12.dp)) { Avatar(0, 32.dp) } },
                scrollBehavior = behavior,
            )
        },
        bottomBar = {
            ShortNavigationBar {
                ShortNavigationBarItem(!saved, { saved = false }, { Sym(if (saved) R.drawable.sym_inbox else R.drawable.sym_inbox_fill) }, { Text("Inbox") })
                ShortNavigationBarItem(saved, { saved = true }, { Sym(if (saved) R.drawable.sym_star_fill else R.drawable.sym_star) }, { Text("Saved") })
            }
        },
        snackbarHost = { SnackbarHost(snackbars) },
        floatingActionButton = {
            FloatingActionButton({
                // With all of them here, the last one comes back up.
                val next = Sample.mails.indices.firstOrNull { it !in here } ?: here.last()
                here.remove(next)
                saved = false
                here.add(0, next)
                scope.launch { list.animateScrollToItem(0) }
            }) { Sym(R.drawable.sym_add, description = "Add") }
        },
    ) { inner ->
        LazyColumn(Modifier.fillMaxSize(), list, contentPadding = inner) {
            items(if (saved) here.filter { it in starred } else here.toList(), key = { it }) { i ->
                val mail = Sample.mails[i]
                ListItem(
                    onClick = {
                        val at = here.indexOf(i)
                        if (here.remove(i)) say(Sample.notices[0].text, Sample.notices[0].action) { if (i !in here) here.add(at.coerceAtMost(here.size), i) }
                    },
                    modifier = Modifier.animateItem(
                        MaterialTheme.motionScheme.defaultEffectsSpec(), MaterialTheme.motionScheme.defaultSpatialSpec(), MaterialTheme.motionScheme.fastEffectsSpec(),
                    ),
                    leadingContent = { Avatar(i) },
                    supportingContent = { Text(mail.snippet, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    trailingContent = {
                        IconToggleButton(i in starred, { if (!starred.remove(i)) starred.add(i) }, shapes = IconButtonDefaults.toggleableShapes()) {
                            Sym(if (i in starred) R.drawable.sym_star_fill else R.drawable.sym_star, description = "Star")
                        }
                    },
                ) { Text(mail.subject, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            }
        }
    }
}

data class Mail(val from: String, val subject: String, val snippet: String, val time: String)

data class Notice(val text: String, val action: String)

@Composable
fun BackButton(modifier: Modifier = Modifier) {
    val back = LocalBack.current ?: return
    IconButton(back, modifier) { Sym(R.drawable.sym_arrow_back, description = "Back") }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun Avatar(index: Int, size: Dp = 40.dp, shape: Shape = CircleShape) =
    PersonPhoto(index, Modifier.size(size).clip(shape), zoom = 0.75f)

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

val LocalBack = staticCompositionLocalOf<(() -> Unit)?> { null }

object Sample {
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

    val notices: List<Notice> = listOf(
        Notice("Message archived", "Undo"),
        Notice("Moved to trash", "Undo"),
        Notice("Link copied", "Share"),
        Notice("No internet connection", "Retry"),
        Notice("Alarm set for 07:15", "Change"),
        Notice("Saved to downloads", "View")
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
