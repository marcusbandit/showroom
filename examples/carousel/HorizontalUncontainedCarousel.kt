// HorizontalUncontainedCarousel, from the Carousel page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.
// PersonPhoto stands for a picture of the app's own.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.carousel.horizontaluncontainedcarousel

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.carousel.CarouselItemScope
import androidx.compose.material3.carousel.HorizontalUncontainedCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R

@Composable
fun HorizontalUncontainedCarouselExample() {
    val state = rememberCarouselState { Sample.people.size }
    val picked = remember { mutableStateListOf(1) }
    HorizontalUncontainedCarousel(
        state, itemWidth = 208.dp, modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
        itemSpacing = 8.dp, contentPadding = CarouselPadding,
    ) { i ->
        val shape = RoundedCornerShape(28.dp)
        val line by animateDpAsState(if (i in picked) 6.dp else 0.dp, MaterialTheme.motionScheme.fastSpatialSpec(), label = "line")
        val edge = line.coerceAtLeast(0.dp)
        Slide(
            i + 4, 300.dp, shape,
            Modifier.quietClick { if (!picked.remove(i)) picked.add(i) }
                .then(if (edge > 0.5.dp) Modifier.maskBorder(BorderStroke(edge, MaterialTheme.colorScheme.primary), shape) else Modifier),
        )
    }
}

data class Person(val name: String, val note: String)

@Composable
private fun CarouselItemScope.Slide(index: Int, height: Dp, shape: Shape, modifier: Modifier = Modifier, label: Boolean = true) {
    val ink = MaterialTheme.colorScheme.scrim
    val shade = remember(ink) { Brush.verticalGradient(0.5f to Color.Transparent, 1f to ink.copy(alpha = 0.72f)) }
    Box(Modifier.fillMaxWidth().height(height).maskClip(shape).then(modifier), contentAlignment = Alignment.BottomStart) {
        PersonPhoto(index, Modifier.fillMaxSize(), zoom = 0.25f, contentDescription = name(index))
        if (label) {
            Box(Modifier.fillMaxSize().drawBehind { drawRect(shade) })
            Column(
                Modifier.padding(20.dp).graphicsLayer {
                    val info = carouselItemDrawInfo
                    translationX = info.maskRect.left
                    val room = (info.maxSize - info.minSize).coerceAtLeast(1f)
                    alpha = (((info.size - info.minSize) / room - 0.5f) * 2f).coerceIn(0f, 1f)
                },
            ) {
                Text(name(index), color = MaterialTheme.colorScheme.primaryFixed, style = MaterialTheme.typography.titleLargeEmphasized, maxLines = 1, softWrap = false)
                Text(note(index), color = MaterialTheme.colorScheme.primaryFixedDim, style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
            }
        }
    }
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

private fun name(index: Int) = Sample.people[index.mod(Sample.people.size)].name

private fun note(index: Int) = Sample.people[index.mod(Sample.people.size)].note

@Composable
fun Modifier.quietClick(onClick: () -> Unit) = clickable(interactionSource = null, indication = null, onClick = onClick)

private val CarouselPadding = PaddingValues(horizontal = 16.dp)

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
