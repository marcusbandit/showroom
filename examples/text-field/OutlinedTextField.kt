// OutlinedTextField, from the Text field page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.textfield.outlinedtextfield

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun OutlinedTextFieldExample() {
    Fields {
        val name = rememberTextFieldState(Sample.people[4].name)
        val email = rememberTextFieldState()
        OutlinedTextField(
            name, Modifier.fillMaxWidth(), label = { Text("Name") }, lineLimits = One,
            leadingIcon = { Sym(R.drawable.sym_person) }, trailingIcon = { Clear(name) },
        )
        OutlinedTextField(
            email, Modifier.fillMaxWidth(), label = { Text("Email") }, placeholder = { Text("you@example.com") }, lineLimits = One,
            leadingIcon = { Sym(R.drawable.sym_mail) }, trailingIcon = { Clear(email) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )
        OutlinedTextField(rememberTextFieldState(Sample.places[1].name), Modifier.fillMaxWidth(), enabled = false, label = { Text("City") }, lineLimits = One)
    }
}

data class Person(val name: String, val note: String)

data class Place(val name: String, val area: String)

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
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun Clear(state: TextFieldState) {
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        state.text.isNotEmpty(),
        enter = scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
        exit = scaleOut(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
    ) { IconButton({ state.clearText() }, shapes = IconButtonDefaults.shapes()) { Sym(R.drawable.sym_cancel, description = "Clear") } }
}

private val One = TextFieldLineLimits.SingleLine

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

    val places: List<Place> = listOf(
        Place("Tokyo", "Japan"),
        Place("Lisbon", "Portugal"),
        Place("Lima", "Peru"),
        Place("Reykjavik", "Iceland"),
        Place("Amman", "Jordan"),
        Place("Oslo", "Norway"),
        Place("Casablanca", "Morocco"),
        Place("Athens", "Greece"),
        Place("Mexico City", "Mexico"),
        Place("Brussels", "Belgium")
    )
}
