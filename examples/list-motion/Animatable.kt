// Animatable, from the List motion page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.listmotion.animatable

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import kotlinx.coroutines.delay

@Composable
fun AnimatableExample() {
    var run by remember { mutableIntStateOf(0) }
    Stack(Modifier.widthIn(max = 480.dp).fillMaxWidth(), gap = 16.dp) {
        key(run) {
            Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                repeat(5) { i ->
                    val rise = remember { Animatable(0f) }
                    LaunchedEffect(Unit) { delay(80L + i * 70L); rise.animateTo(1f, spring(0.62f, 260f)) }
                    SegmentedListItem(
                        {}, ListItemDefaults.segmentedShapes(i, 5),
                        Modifier.graphicsLayer {
                            alpha = (rise.value * 1.6f).coerceIn(0f, 1f)
                            translationY = (1f - rise.value) * 72.dp.toPx()
                            val s = 0.9f + rise.value * 0.1f
                            scaleX = s
                            scaleY = s
                        },
                        leadingContent = { PersonPhoto(i + 4, Modifier.size(44.dp).clip(CircleShape), zoom = 0.8f) },
                        colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
                    ) { Text(name(i + 4)) }
                }
            }
        }
        PlayButton { run++ }
    }
}

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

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
private fun PlayButton(onClick: () -> Unit) =
    FilledIconButton(onClick, IconButtonDefaults.shapes()) { Sym(R.drawable.sym_play_arrow_fill, description = "Play") }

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
}
