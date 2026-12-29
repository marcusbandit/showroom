// ContentTransform, from the Content change page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.contentchange.contenttransform

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

@Composable
fun ContentTransformExample() {
    var i by remember { mutableIntStateOf(0) }
    val motion = MaterialTheme.motionScheme
    Button({ i++ }, ButtonDefaults.shapesFor(ButtonDefaults.LargeContainerHeight), Modifier.heightIn(min = ButtonDefaults.LargeContainerHeight)) {
        AnimatedContent(
            i % Sample.filters.size,
            transitionSpec = {
                (slideInVertically(motion.defaultSpatialSpec()) { it } + fadeIn(motion.defaultEffectsSpec())) togetherWith
                    (slideOutVertically(motion.defaultSpatialSpec()) { -it } + fadeOut(motion.fastEffectsSpec())) using
                    SizeTransform(false) { _, _ -> motion.defaultSpatialSpec() }
            },
            label = "word",
        ) { Text(Sample.filters[it], style = MaterialTheme.typography.headlineSmallEmphasized, softWrap = false) }
    }
}

object Sample {
    val filters: List<String> = listOf(
        "Unread",
        "Starred",
        "Today",
        "This week",
        "With photos",
        "Nearby",
        "Open now",
        "Free"
    )
}
