// sharedBounds, from the Container transform page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.containertransform.sharedbounds

import androidx.activity.compose.PredictiveBackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun SharedBoundsExample() {
    MiniScreen(400.dp) { ButtonGrowsHere() }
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
private fun ButtonGrowsHere() {
    var open by remember { mutableStateOf(false) }
    val motion = MaterialTheme.motionScheme
    val c = MaterialTheme.colorScheme
    PredictiveBackHandler(open) { it.collect { }; open = false }
    SharedTransitionLayout(Modifier.fillMaxSize()) {
        AnimatedContent(
            open, transitionSpec = { fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()) }, label = "fab",
        ) { big ->
            val box = Modifier.sharedBounds(
                rememberSharedContentState("box"), this,
                enter = fadeIn(motion.defaultEffectsSpec()), exit = fadeOut(motion.fastEffectsSpec()),
                boundsTransform = { _, _ -> motion.defaultSpatialSpec() },
                resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.FillWidth, Alignment.TopStart),
                clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(28.dp)),
            )
            Box(Modifier.fillMaxSize().padding(16.dp), Alignment.BottomEnd) {
                if (!big) {
                    MediumFloatingActionButton({ open = true }, box) { Sym(R.drawable.sym_edit, Modifier.size(28.dp), "Edit") }
                } else {
                    Surface(box.fillMaxSize(), RoundedCornerShape(28.dp), c.primaryContainer) {
                        Column(Modifier.padding(20.dp), Arrangement.spacedBy(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                PersonPhoto(1, Modifier.size(48.dp).clip(MaterialShapes.Cookie9Sided.toShape()), zoom = 0.8f)
                                Text(name(1), Modifier.weight(1f).padding(horizontal = 12.dp), style = MaterialTheme.typography.titleLargeEmphasized)
                                IconButton({ open = false }) { Sym(R.drawable.sym_close, description = "Close") }
                            }
                            Text(Sample.chat[1].text, style = MaterialTheme.typography.headlineSmall)
                            Spacer(Modifier.weight(1f))
                            Button({ open = false }, ButtonDefaults.shapes(), Modifier.align(Alignment.End)) { Text("Send") }
                        }
                    }
                }
            }
        }
    }
}

data class Chat(val fromMe: Boolean, val text: String)

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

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

    val chat: List<Chat> = listOf(
        Chat(false, "Are we still meeting at two?"),
        Chat(true, "Running ten minutes late."),
        Chat(false, "No problem. Same place?"),
        Chat(true, "Yes, near the main entrance."),
        Chat(false, "Can you send the address again?"),
        Chat(true, "Just sent it to your email."),
        Chat(false, "Got it, thanks. I will head over now."),
        Chat(true, "Sounds good. Let me know when you get there."),
        Chat(false, "Do you need me to print the notes?"),
        Chat(true, "No need, I have them on my laptop."),
        Chat(false, "Okay. Parking looks busy on this street."),
        Chat(true, "There is a garage one block north."),
        Chat(false, "Found a spot. Walking over now."),
        Chat(true, "See you in a few minutes.")
    )
}
