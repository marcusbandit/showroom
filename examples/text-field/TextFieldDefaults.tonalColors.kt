// TextFieldDefaults.tonalColors, from the Text field page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.textfield.textfielddefaultstonalcolors

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun TextFieldDefaultsTonalColorsExample() {
    // Tonal fields have the colour of the stage itself, so they get a lighter ground.
    Box(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLowest).padding(16.dp, 24.dp), Alignment.Center) {
        Fields {
            val title = rememberTextFieldState(Sample.events[1].title)
            val place = rememberTextFieldState()
            val site = rememberTextFieldState()
            val reply = rememberTextFieldState()
            TextField(
                title, Modifier.fillMaxWidth(), label = { Text("Title") }, lineLimits = One, trailingIcon = { Clear(title) },
                shape = TextFieldDefaults.roundedShape, colors = TextFieldDefaults.tonalColors(),
            )
            TextField(
                place, Modifier.fillMaxWidth(), label = { Text("City") }, lineLimits = One, leadingIcon = { Sym(R.drawable.sym_location_on) },
                shape = MaterialTheme.shapes.extraLarge, colors = TextFieldDefaults.tonalColors(),
            )
            OutlinedTextField(
                site, Modifier.fillMaxWidth(), label = { Text("Website") }, lineLimits = One,
                shape = OutlinedTextFieldDefaults.roundedShape, colors = OutlinedTextFieldDefaults.tonalColors(),
            )
            TextField(
                reply, Modifier.fillMaxWidth(), placeholder = { Text("Reply") }, shape = CircleShape, colors = TextFieldDefaults.tonalColors(),
                lineLimits = One, leadingIcon = { PersonPhoto(1, Modifier.size(32.dp).clip(CircleShape), zoom = 0.8f) },
                trailingIcon = {
                    FilledIconButton({ reply.clearText() }, shapes = IconButtonDefaults.shapes(), enabled = reply.text.isNotEmpty()) {
                        Sym(R.drawable.sym_send_fill, description = "Send")
                    }
                },
            )
        }
    }
}

data class Event(val title: String, val time: String, val place: String)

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
private fun Clear(state: TextFieldState) {
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        state.text.isNotEmpty(),
        enter = scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
        exit = scaleOut(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
    ) { IconButton({ state.clearText() }, shapes = IconButtonDefaults.shapes()) { Sym(R.drawable.sym_cancel, description = "Clear") } }
}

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

private val One = TextFieldLineLimits.SingleLine

object Sample {
    val events: List<Event> = listOf(
        Event("Dentist", "Thu 10:00", "Dental clinic"),
        Event("Team meeting", "Fri 14:00", "Room 4B"),
        Event("Project review", "Mon 11:00", "Main office"),
        Event("Lunch with Hannah", "Tue 12:30", "City center"),
        Event("Gym", "Wed 18:00", "Fitness center"),
        Event("Flight to Oslo", "Sat 08:30", "Terminal 2")
    )
}
