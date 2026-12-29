// IndicatorSize, from the Loading indicator page of Showroom: https://github.com/marcusbandit/showroom

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.loadingindicator.indicatorsize

import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun IndicatorSizeExample() {
    LoadingIndicator(Modifier.size(224.dp))
}
