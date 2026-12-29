// LinearIndeterminateWavelength, from the Wavy progress page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.wavyprogress.linearindeterminatewavelength

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun LinearIndeterminateWavelengthExample() {
    val stroke = thick(10.dp)
    Stack(gap = 28.dp) {
        LinearWavyProgressIndicator(Bar)
        LinearWavyProgressIndicator(
            Bar.height(28.dp), color = MaterialTheme.colorScheme.tertiary, trackColor = MaterialTheme.colorScheme.tertiaryContainer,
            stroke = stroke, trackStroke = stroke, wavelength = 56.dp,
        )
    }
}

@Composable
private fun thick(width: Dp): Stroke {
    val density = LocalDensity.current
    return remember(width, density) { Stroke(with(density) { width.toPx() }, cap = StrokeCap.Round) }
}

@Composable
fun Stack(
    modifier: Modifier = Modifier,
    gap: Dp = 16.dp,
    align: Alignment.Horizontal = Alignment.CenterHorizontally,
    content: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(gap), align, content)

private val Bar = Modifier.widthIn(max = 420.dp).fillMaxWidth()
