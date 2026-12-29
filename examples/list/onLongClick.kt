// onLongClick, from the List page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.list.onlongclick

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun OnLongClickExample() {
    PickList()
}

@Composable
private fun PickList() {
    val picked = remember { mutableStateListOf<Int>() }
    val read = remember { mutableStateListOf(2, 3) }
    val feel = LocalHapticFeedback.current
    fun pick(i: Int) { if (!picked.remove(i)) picked.add(i) }
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Sample.mails.take(5).forEachIndexed { i, mail ->
            ListItem(
                selected = i in picked,
                onClick = { if (picked.isNotEmpty()) pick(i) else if (!read.remove(i)) read.add(i) },
                onLongClick = { feel.performHapticFeedback(HapticFeedbackType.LongPress); pick(i) },
                onLongClickLabel = "Select",
                leadingContent = { FlipAvatar(i, i in picked) },
                supportingContent = { Text(mail.snippet, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                trailingContent = {
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(mail.time)
                        AnimatedVisibility(i !in read, enter = scaleIn(), exit = scaleOut()) {
                            Badge(containerColor = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
            ) {
                Text(
                    mail.subject, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    style = if (i in read) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyLargeEmphasized,
                )
            }
        }
    }
}

data class Mail(val from: String, val subject: String, val snippet: String, val time: String)

@Composable
private fun FlipAvatar(index: Int, picked: Boolean, size: Dp = 48.dp) {
    val turn by animateFloatAsState(if (picked) 180f else 0f, MaterialTheme.motionScheme.defaultSpatialSpec(), label = "turn")
    val back by remember { derivedStateOf { turn > 90f } }
    Box(Modifier.size(size).graphicsLayer { rotationY = turn; cameraDistance = 12f * density }) {
        if (back) {
            Surface(Modifier.fillMaxSize().graphicsLayer { rotationY = 180f }, CircleShape, MaterialTheme.colorScheme.primary) {
                Box(contentAlignment = Alignment.Center) { Sym(R.drawable.sym_check) }
            }
        } else {
            Avatar(index, size)
        }
    }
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
}
