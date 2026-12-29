// FlexibleBottomAppBar, from the Bottom app bar page of Showroom: https://github.com/marcusbandit/showroom
// Written for androidx.compose.material3:material3:1.6.0-alpha03.
// The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package examples.bottomappbar.flexiblebottomappbar

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import com.marcusrosado.showroom.R

@Composable
fun FlexibleBottomAppBarExample() {
    val behavior = BottomAppBarDefaults.exitAlwaysScrollBehavior()
    var left by remember { mutableStateOf(Shopping) }
    var done by remember { mutableStateOf(setOf("Eggs", "Coffee")) }
    var removed by remember { mutableStateOf(emptyList<String>()) }
    Scaffold(
        Modifier.fillMaxSize().nestedScroll(behavior.nestedScrollConnection),
        topBar = { TopAppBar({ Line("Shopping list") }, navigationIcon = { BackButton() }) },
        bottomBar = {
            FlexibleBottomAppBar(scrollBehavior = behavior) {
                MarkButton(R.drawable.sym_push_pin, R.drawable.sym_push_pin_fill, "Pin")
                Act(R.drawable.sym_share, "Share")
                FilledIconButton(
                    { done = if (done.containsAll(left)) emptySet() else left.toSet() }, IconButtonDefaults.shapes(),
                    Modifier.size(IconButtonDefaults.smallContainerSize(IconButtonDefaults.IconButtonWidthOption.Wide)),
                ) { Sym(R.drawable.sym_done_all, description = "Check all") }
                Act(R.drawable.sym_undo, "Undo", enabled = removed.isNotEmpty()) { left = Shopping.filter { it in left || it in removed }; removed = emptyList() }
                Act(R.drawable.sym_delete_sweep, "Delete checked", enabled = left.any { it in done }) { removed = left.filter { it in done }; left = left - removed.toSet() }
            }
        },
    ) { inner ->
        Rows(inner) {
            items(left, key = { it }) { thing ->
                val checked = thing in done
                ListItem(
                    checked = checked, onCheckedChange = { done = if (it) done + thing else done - thing }, modifier = Modifier.animateItem(),
                    leadingContent = { Checkbox(checked, null) },
                ) { Text(thing, textDecoration = if (checked) TextDecoration.LineThrough else null) }
            }
        }
    }
}

@Composable
private fun Line(text: String, modifier: Modifier = Modifier, weight: FontWeight? = null) =
    Text(text, modifier, fontWeight = weight, maxLines = 1, overflow = TextOverflow.Ellipsis)

@Composable
fun BackButton(modifier: Modifier = Modifier) {
    val back = LocalBack.current ?: return
    IconButton(back, modifier) { Sym(R.drawable.sym_arrow_back, description = "Back") }
}

@Composable
fun Sym(
    @DrawableRes id: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
    tint: Color = LocalContentColor.current,
) = Icon(painterResource(id), description, modifier, tint)

@Composable
private fun MarkButton(icon: Int, fill: Int, label: String, modifier: Modifier = Modifier, first: Boolean = false) {
    var on by remember { mutableStateOf(first) }
    IconToggleButton(on, { on = it }, IconButtonDefaults.toggleableShapes(), modifier) { Sym(if (on) fill else icon, description = label) }
}

@Composable
private fun Act(icon: Int, label: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit = {}) =
    IconButton(onClick, IconButtonDefaults.shapes(), modifier, enabled) { Sym(icon, description = label) }

@Composable
private fun Rows(inner: PaddingValues, content: LazyListScope.() -> Unit) =
    LazyColumn(Modifier.fillMaxSize(), contentPadding = inner, content = content)

val LocalBack = staticCompositionLocalOf<(() -> Unit)?> { null }

private val Shopping = listOf(
    "Milk", "Eggs", "Bread", "Butter", "Cheese", "Rice", "Pasta", "Tomatoes", "Onions", "Potatoes",
    "Carrots", "Apples", "Bananas", "Coffee", "Sugar", "Flour", "Olive oil", "Soap", "Toothpaste", "Paper towels",
)
