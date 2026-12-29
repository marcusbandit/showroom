// onCheckedChange, from the List page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.list.oncheckedchange

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun OnCheckedChangeExample() {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Sample.interests.take(4).forEachIndexed { i, interest ->
            var on by remember { mutableStateOf(i == 1) }
            ListItem(
                checked = on,
                onCheckedChange = { on = it },
                enabled = i != 3,
                leadingContent = { Checkbox(on, null, enabled = i != 3) },
            ) { Text(interest) }
        }
    }
}

object Sample {
    val interests: List<String> = listOf(
        "Music",
        "Sports",
        "Travel",
        "News",
        "Food",
        "Science",
        "Film",
        "Books"
    )
}
