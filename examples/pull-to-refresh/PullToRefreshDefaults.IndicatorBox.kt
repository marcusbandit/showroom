// PullToRefreshDefaults.IndicatorBox, from the Pull to refresh page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.pulltorefresh.pulltorefreshdefaultsindicatorbox

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PullToRefreshDefaultsIndicatorBoxExample() {
    Mailbox { pull, busy ->
        PullToRefreshDefaults.IndicatorBox(
            state = pull,
            isRefreshing = busy,
            modifier = Modifier.align(Alignment.TopCenter).size(64.dp),
            maxDistance = 96.dp,
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.primary,
        ) {
            val color = MaterialTheme.colorScheme.onPrimary
            val track = color.copy(alpha = 0.3f)
            if (busy) CircularWavyProgressIndicator(Modifier.size(40.dp), color, track)
            else CircularWavyProgressIndicator({ pull.distanceFraction.coerceIn(0f, 1f) }, Modifier.size(40.dp), color, track)
        }
    }
}

@Composable
private fun Mailbox(
    push: Dp = 0.dp,
    indicator: @Composable BoxScope.(state: PullToRefreshState, busy: Boolean) -> Unit,
) {
    val mails = remember { Sample.mails.toMutableStateList() }
    val list = rememberLazyListState()
    val pull = rememberPullToRefreshState()
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    val refresh: () -> Unit = {
        busy = true
        scope.launch {
            delay(2200)
            list.requestScrollToItem(0)
            mails.add(0, mails.removeAt(mails.lastIndex))
            busy = false
        }
    }
    // Once by itself, so the indicator is seen before anyone pulls.
    LaunchedEffect(Unit) { delay(400); refresh() }
    PullToRefreshBox(
        isRefreshing = busy,
        onRefresh = refresh,
        modifier = Modifier.fillMaxSize(),
        state = pull,
        indicator = { if (push == 0.dp) indicator(pull, busy) },
    ) {
        // An indicator that pushes the list down is uncovered by it, so it sits underneath.
        if (push > 0.dp) indicator(pull, busy)
        LazyColumn(
            Modifier.fillMaxSize()
                .graphicsLayer { translationY = pull.distanceFraction * push.toPx() }
                .background(MaterialTheme.colorScheme.surface),
            list,
        ) {
            items(mails, key = { it.subject }) { MailRow(it, Modifier.animateItem()) }
            item { Spacer(Modifier.navigationBarsPadding()) }
        }
    }
}

data class Mail(val from: String, val subject: String, val snippet: String, val time: String)

@Composable
internal fun MailRow(mail: Mail, modifier: Modifier = Modifier, trailing: (@Composable () -> Unit)? = null) = ListItem(
    modifier,
    leadingContent = {
        val person = Sample.people.indexOfFirst { it.name == mail.from }
        if (person >= 0) {
            PersonPhoto(person, Modifier.size(48.dp).clip(CircleShape), zoom = 0.8f)
        } else {
            Surface(Modifier.size(48.dp), CircleShape, MaterialTheme.colorScheme.secondaryContainer) {
                Sym(R.drawable.sym_mail, Modifier.padding(12.dp))
            }
        }
    },
    supportingContent = { Text(mail.subject, maxLines = 1, overflow = TextOverflow.Ellipsis) },
    trailingContent = trailing,
) { Text(mail.from, maxLines = 1, overflow = TextOverflow.Ellipsis) }

data class Person(val name: String, val note: String)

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

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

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
}
