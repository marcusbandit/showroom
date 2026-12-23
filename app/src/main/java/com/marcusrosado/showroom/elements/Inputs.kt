package com.marcusrosado.showroom.elements

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.delete
import androidx.compose.foundation.text.input.insert
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marcusrosado.showroom.R
import com.marcusrosado.showroom.Sample
import com.marcusrosado.showroom.element
import com.marcusrosado.showroom.ui.MiniScreen
import com.marcusrosado.showroom.ui.PersonPhoto
import com.marcusrosado.showroom.ui.Stack
import com.marcusrosado.showroom.ui.Sym
import com.marcusrosado.showroom.ui.Tag
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** [text] with the part that matches [query] standing out. */
@Composable
internal fun markMatch(text: String, query: String): AnnotatedString {
    val q = query.trim()
    val at = if (q.isEmpty()) -1 else text.indexOf(q, ignoreCase = true)
    val color = MaterialTheme.colorScheme.primary
    return remember(text, q, color) {
        buildAnnotatedString {
            append(text)
            if (at >= 0) addStyle(SpanStyle(color = color, fontWeight = FontWeight.Bold), at, at + q.length)
        }
    }
}

/** Rubs out what is in the field and types [text] letter by letter, for tiles. */
@Composable
private fun TextFieldState.Typing(text: String) {
    LaunchedEffect(text) {
        while (this@Typing.text.isNotEmpty()) {
            edit { delete(length - 1, length) }
            delay(22)
        }
        text.forEach { c ->
            edit { append(c) }
            delay(60)
        }
    }
}

private val Unfocusable = Modifier.focusProperties { canFocus = false }

/** Fields under each other, no wider than reads well. */
@Composable
private fun Fields(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    Stack(modifier.widthIn(max = 420.dp).fillMaxWidth(), content = content)

/** A clear button that is only there while there is something to clear. */
@Composable
private fun Clear(state: TextFieldState) {
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        state.text.isNotEmpty(),
        enter = scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
        exit = scaleOut(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
    ) { IconButton({ state.clearText() }, shapes = IconButtonDefaults.shapes()) { Sym(R.drawable.sym_cancel, description = "Clear") } }
}

// Text fields

private val One = TextFieldLineLimits.SingleLine

private val TextFields = element(
    name = "Text field",
    icon = R.drawable.sym_text_fields,
    wide = true,
    keywords = "input form edit type label",
    tile = {
        val name = rememberTextFieldState()
        val city = rememberTextFieldState()
        name.Typing(if (on) Sample.people[beat / 2 % 5].name else "")
        city.Typing(if (on) "" else Sample.places[beat / 2 % 5].name)
        Stack(Unfocusable.widthIn(max = 360.dp).fillMaxWidth().padding(horizontal = 24.dp), gap = 4.dp) {
            TextField(name, Modifier.fillMaxWidth(), label = { Text(Sample.fields[0]) }, leadingIcon = { Sym(R.drawable.sym_person) }, lineLimits = One)
            OutlinedTextField(city, Modifier.fillMaxWidth(), label = { Text(Sample.fields[3]) }, leadingIcon = { Sym(R.drawable.sym_location_on) }, lineLimits = One)
        }
    },
) {
    specimen("TextField", "TextFieldState") {
        Fields {
            val name = rememberTextFieldState(Sample.people[0].name)
            val email = rememberTextFieldState()
            TextField(
                name, Modifier.fillMaxWidth(), label = { Text(Sample.fields[0]) }, lineLimits = One,
                leadingIcon = { Sym(R.drawable.sym_person) }, trailingIcon = { Clear(name) },
            )
            TextField(
                email, Modifier.fillMaxWidth(), label = { Text(Sample.fields[1]) }, placeholder = { Text("you@example.com") }, lineLimits = One,
                leadingIcon = { Sym(R.drawable.sym_mail) }, trailingIcon = { Clear(email) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            )
            TextField(rememberTextFieldState(Sample.places[1].name), Modifier.fillMaxWidth(), enabled = false, label = { Text(Sample.fields[3]) }, lineLimits = One)
        }
    }
    specimen("OutlinedTextField") {
        Fields {
            val name = rememberTextFieldState(Sample.people[4].name)
            val email = rememberTextFieldState()
            OutlinedTextField(
                name, Modifier.fillMaxWidth(), label = { Text(Sample.fields[0]) }, lineLimits = One,
                leadingIcon = { Sym(R.drawable.sym_person) }, trailingIcon = { Clear(name) },
            )
            OutlinedTextField(
                email, Modifier.fillMaxWidth(), label = { Text(Sample.fields[1]) }, placeholder = { Text("you@example.com") }, lineLimits = One,
                leadingIcon = { Sym(R.drawable.sym_mail) }, trailingIcon = { Clear(email) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            )
            OutlinedTextField(rememberTextFieldState(Sample.places[1].name), Modifier.fillMaxWidth(), enabled = false, label = { Text(Sample.fields[3]) }, lineLimits = One)
        }
    }
    specimen("TextFieldDefaults.tonalColors", "TextFieldDefaults.roundedShape", "OutlinedTextFieldDefaults.roundedShape", bleed = true) {
        // Tonal fields have the colour of the stage itself, so they get a lighter ground.
        Box(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLowest).padding(16.dp, 24.dp), Alignment.Center) {
            Fields {
                val title = rememberTextFieldState(Sample.events[1].title)
                val place = rememberTextFieldState()
                val site = rememberTextFieldState()
                val reply = rememberTextFieldState()
                TextField(
                    title, Modifier.fillMaxWidth(), label = { Text(Sample.fields[4]) }, lineLimits = One, trailingIcon = { Clear(title) },
                    shape = TextFieldDefaults.roundedShape, colors = TextFieldDefaults.tonalColors(),
                )
                TextField(
                    place, Modifier.fillMaxWidth(), label = { Text(Sample.fields[3]) }, lineLimits = One, leadingIcon = { Sym(R.drawable.sym_location_on) },
                    shape = MaterialTheme.shapes.extraLarge, colors = TextFieldDefaults.tonalColors(),
                )
                OutlinedTextField(
                    site, Modifier.fillMaxWidth(), label = { Text(Sample.fields[7]) }, lineLimits = One,
                    shape = OutlinedTextFieldDefaults.roundedShape, colors = OutlinedTextFieldDefaults.tonalColors(),
                )
                TextField(
                    reply, Modifier.fillMaxWidth(), placeholder = { Text(Sample.actions[3]) }, shape = CircleShape, colors = TextFieldDefaults.tonalColors(),
                    lineLimits = One, leadingIcon = { PersonPhoto(1, Modifier.size(32.dp).clip(CircleShape), zoom = 0.8f) },
                    trailingIcon = {
                        FilledIconButton({ reply.clearText() }, shapes = IconButtonDefaults.shapes(), enabled = reply.text.isNotEmpty()) {
                            Sym(R.drawable.sym_send_fill, description = Sample.actions[2])
                        }
                    },
                )
            }
        }
    }
    specimen("TextFieldLabelPosition", "TextFieldLabelPosition.Inside", "TextFieldLabelPosition.Cutout", "TextFieldLabelPosition.Above") {
        Fields {
            val label: @Composable TextFieldLabelScope.() -> Unit = { Text(Sample.fields[3]) }
            val wide = Modifier.fillMaxWidth()
            Position("Inside") {
                TextField(rememberTextFieldState(), wide, labelPosition = TextFieldLabelPosition.Inside(), label = label, lineLimits = One)
            }
            Position("isAlwaysMinimized") {
                TextField(
                    rememberTextFieldState(), wide, labelPosition = TextFieldLabelPosition.Inside(isAlwaysMinimized = true), label = label,
                    placeholder = { Text(Sample.places[0].name) }, lineLimits = One,
                )
            }
            Position("Cutout") {
                OutlinedTextField(
                    rememberTextFieldState(), wide, lineLimits = One, label = label,
                    labelPosition = TextFieldLabelPosition.Cutout(minimizedAlignment = Alignment.CenterHorizontally, expandedAlignment = Alignment.CenterHorizontally),
                )
            }
            Position("Above") {
                OutlinedTextField(
                    rememberTextFieldState(), wide, labelPosition = TextFieldLabelPosition.Above(), label = label,
                    placeholder = { Text(Sample.places[2].name) }, lineLimits = One, shape = OutlinedTextFieldDefaults.roundedShape,
                )
            }
        }
    }
    specimen("prefix", "suffix", "TextField") {
        Fields {
            TextField(
                rememberTextFieldState("example.com"), Modifier.fillMaxWidth(), label = { Text(Sample.fields[7]) }, prefix = { Text("https://") },
                lineLimits = One, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            )
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    rememberTextFieldState("24"), Modifier.weight(1f), label = { Text("Price") }, prefix = { Text("$") }, suffix = { Text(".00") },
                    inputTransformation = Digits.maxLength(4), lineLimits = One, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                OutlinedTextField(
                    rememberTextFieldState("350"), Modifier.weight(1f), label = { Text("Weight") }, suffix = { Text("g") },
                    inputTransformation = Digits.maxLength(4), lineLimits = One, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
            }
        }
    }
    specimen("supportingText", "InputTransformation.maxLength") {
        val state = rememberTextFieldState(Sample.pangrams[0])
        Fields {
            OutlinedTextField(
                state, Modifier.fillMaxWidth(), label = { Text(Sample.fields[4]) }, lineLimits = One, trailingIcon = { Clear(state) },
                inputTransformation = InputTransformation.maxLength(40),
                supportingText = { Text("${state.text.length} / 40", Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
            )
        }
    }
    specimen("isError") {
        Fields {
            val email = rememberTextFieldState("robin.example.com")
            val phone = rememberTextFieldState("555 01")
            Checked(email, Sample.fields[1], Sample.fieldErrors[1], KeyboardType.Email, outlined = false) { '@' in it }
            Checked(phone, Sample.fields[2], Sample.fieldErrors[2], KeyboardType.Text, outlined = true) { t -> t.all { it.isDigit() || it == ' ' } }
        }
    }
    specimen("OutputTransformation", "InputTransformation") {
        Fields {
            TextField(
                rememberTextFieldState("5550142"), Modifier.fillMaxWidth(), label = { Text(Sample.fields[2]) }, lineLimits = One,
                leadingIcon = { Sym(R.drawable.sym_call) },
                inputTransformation = Digits.maxLength(10),
                outputTransformation = OutputTransformation {
                    if (length > 6) insert(6, " ")
                    if (length > 3) insert(3, " ")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            )
        }
    }
    specimen("TextFieldLineLimits.MultiLine") {
        Fields {
            TextField(
                rememberTextFieldState(Sample.paragraph), Modifier.fillMaxWidth(), label = { Text(Sample.fields[5]) },
                lineLimits = TextFieldLineLimits.MultiLine(3, 6),
            )
            OutlinedTextField(
                rememberTextFieldState(), Modifier.fillMaxWidth(), label = { Text(Sample.fields[5]) },
                lineLimits = TextFieldLineLimits.MultiLine(2, 5), shape = OutlinedTextFieldDefaults.roundedShape,
            )
        }
    }
}

private val Digits = InputTransformation { if (!asCharSequence().all { it.isDigit() }) revertAllChanges() }

@Composable
private fun Position(name: String, field: @Composable () -> Unit) = Stack(gap = 6.dp, align = Alignment.Start) {
    Tag(name)
    field()
}

/** A field that is wrong until what is typed passes [ok]. The line under it keeps its place either way. */
@Composable
private fun Checked(state: TextFieldState, label: String, error: String, type: KeyboardType, outlined: Boolean, ok: (CharSequence) -> Boolean) {
    val wrong = state.text.isNotEmpty() && !ok(state.text)
    val name: @Composable TextFieldLabelScope.() -> Unit = { Text(label) }
    val line: @Composable () -> Unit = { Text(if (wrong) error else "") }
    val motion = MaterialTheme.motionScheme
    val mark: @Composable () -> Unit = {
        AnimatedContent(
            if (state.text.isEmpty()) 0 else if (wrong) 1 else 2,
            transitionSpec = { scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()) },
            label = "mark",
        ) {
            when (it) {
                1 -> Sym(R.drawable.sym_error_fill)
                2 -> Sym(R.drawable.sym_check_circle_fill, tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
    val keys = KeyboardOptions(keyboardType = type)
    if (outlined) {
        OutlinedTextField(state, Modifier.fillMaxWidth(), label = name, isError = wrong, supportingText = line, trailingIcon = mark, lineLimits = One, keyboardOptions = keys)
    } else {
        TextField(state, Modifier.fillMaxWidth(), label = name, isError = wrong, supportingText = line, trailingIcon = mark, lineLimits = One, keyboardOptions = keys)
    }
}

// Passwords

private const val Secret = "cedarsmoke"

@Composable
private fun Reveal(shown: Boolean, onChange: (Boolean) -> Unit) =
    IconToggleButton(shown, onChange, shapes = IconButtonDefaults.toggleableShapes(), colors = IconButtonDefaults.iconToggleButtonColors()) {
        Sym(if (shown) R.drawable.sym_visibility_off else R.drawable.sym_visibility, description = if (shown) "Hide" else "Show")
    }

private fun obfuscation(shown: Boolean) = if (shown) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped

private val PasswordFields = element(
    name = "Password field",
    icon = R.drawable.sym_password,
    keywords = "secret hidden login sign in",
    tile = {
        OutlinedSecureTextField(
            rememberTextFieldState("cedar"), Unfocusable.fillMaxWidth().padding(horizontal = 12.dp),
            textObfuscationMode = if (on) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
            trailingIcon = { Sym(if (on) R.drawable.sym_visibility_off else R.drawable.sym_visibility) },
            shape = OutlinedTextFieldDefaults.roundedShape,
        )
    },
) {
    specimen("SecureTextField") {
        val state = rememberTextFieldState(Secret)
        var shown by remember { mutableStateOf(false) }
        Fields {
            SecureTextField(
                state, Modifier.fillMaxWidth(), label = { Text(Sample.fields[6]) },
                leadingIcon = { Sym(R.drawable.sym_lock) }, trailingIcon = { Reveal(shown) { shown = it } },
                textObfuscationMode = obfuscation(shown),
            )
            SecureTextField(rememberTextFieldState(Secret), Modifier.fillMaxWidth(), enabled = false, label = { Text(Sample.fields[6]) })
        }
    }
    specimen("OutlinedSecureTextField") {
        val state = rememberTextFieldState(Secret)
        var shown by remember { mutableStateOf(false) }
        Fields {
            OutlinedSecureTextField(
                state, Modifier.fillMaxWidth(), label = { Text(Sample.fields[6]) },
                leadingIcon = { Sym(R.drawable.sym_lock) }, trailingIcon = { Reveal(shown) { shown = it } },
                textObfuscationMode = obfuscation(shown),
            )
            OutlinedSecureTextField(rememberTextFieldState(Secret), Modifier.fillMaxWidth(), enabled = false, label = { Text(Sample.fields[6]) })
        }
    }
    specimen("isError", "SecureTextField") {
        val state = rememberTextFieldState(Secret.take(5))
        var shown by remember { mutableStateOf(false) }
        val short = state.text.length in 1..7
        Fields {
            SecureTextField(
                state, Modifier.fillMaxWidth(), label = { Text(Sample.fields[6]) }, isError = short,
                trailingIcon = { Reveal(shown) { shown = it } }, textObfuscationMode = obfuscation(shown),
                supportingText = { Text(if (short) Sample.fieldErrors[0] else "") },
                shape = TextFieldDefaults.roundedShape, colors = TextFieldDefaults.tonalColors(),
            )
        }
    }
    specimen("TextObfuscationMode", "textObfuscationCharacter") {
        val state = rememberTextFieldState(Secret)
        val modes = listOf(
            "Hidden" to TextObfuscationMode.Hidden, "Last typed" to TextObfuscationMode.RevealLastTyped, "Visible" to TextObfuscationMode.Visible,
        )
        var at by remember { mutableIntStateOf(0) }
        Fields {
            OutlinedSecureTextField(
                state, Modifier.fillMaxWidth(), label = { Text(Sample.fields[6]) },
                textObfuscationMode = modes[at].second, textObfuscationCharacter = '*',
                shape = OutlinedTextFieldDefaults.roundedShape, textStyle = MaterialTheme.typography.titleLarge,
            )
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
                modes.forEachIndexed { i, (name, _) ->
                    ToggleButton(
                        checked = i == at, onCheckedChange = { at = i },
                        modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
                        shapes = when (i) {
                            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            modes.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                        },
                        contentPadding = PaddingValues(horizontal = 4.dp),
                    ) { Text(name, maxLines = 1, softWrap = false) }
                }
            }
        }
    }
}

// Search

private class SearchHit(val title: String, val note: String?, val icon: Int, val person: Int = -1)

private val Findable: List<SearchHit> =
    Sample.people.mapIndexed { i, p -> SearchHit(p.name, p.note, R.drawable.sym_person, i) } +
        Sample.searches.map { SearchHit(it, null, R.drawable.sym_search) } +
        Sample.places.map { SearchHit(it.name, it.area, R.drawable.sym_location_on) } +
        Sample.tracks.map { SearchHit(it.title, it.artist, R.drawable.sym_music_note) } +
        Sample.mails.map { SearchHit(it.subject, it.from, R.drawable.sym_mail) }

/** What was looked for lately, shown until something is typed. */
private val Recent: List<SearchHit> =
    Findable.take(3) + Sample.searches.take(4).map { SearchHit(it, null, R.drawable.sym_history) }

private fun find(query: String): List<SearchHit> {
    val q = query.trim()
    if (q.isEmpty()) return Recent
    return Findable.filter { it.title.contains(q, ignoreCase = true) || it.note?.contains(q, ignoreCase = true) == true }
        .sortedBy { !it.title.startsWith(q, ignoreCase = true) }
}

@Composable
private fun Hits(query: String, modifier: Modifier = Modifier, onPick: (SearchHit) -> Unit) {
    val hits = remember(query) { find(query) }
    if (hits.isEmpty()) {
        Box(modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
            Sym(R.drawable.sym_search_off, Modifier.size(72.dp), description = "Nothing found", tint = MaterialTheme.colorScheme.outlineVariant)
        }
        return
    }
    LazyColumn(modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
        itemsIndexed(hits) { i, hit ->
            SegmentedListItem(
                onClick = { onPick(hit) },
                shapes = ListItemDefaults.segmentedShapes(i, hits.size),
                leadingContent = {
                    if (hit.person >= 0) Portrait(hit.person, 40.dp) else Box(Modifier.size(40.dp), Alignment.Center) { Sym(hit.icon) }
                },
                supportingContent = hit.note?.let { { Text(markMatch(it, query), maxLines = 1, overflow = TextOverflow.Ellipsis) } },
            ) { Text(markMatch(hit.title, query), maxLines = 1, overflow = TextOverflow.Ellipsis) }
        }
    }
}

@Composable
private fun Portrait(index: Int, size: Dp) = PersonPhoto(index, Modifier.size(size).clip(CircleShape), zoom = 0.8f)

/** One search: a field to share between a collapsed and an expanded bar, and the results for what is in it. */
@Composable
private fun Searching(
    state: SearchBarState,
    colors: SearchBarColors = SearchBarDefaults.colors(),
    content: @Composable (field: @Composable () -> Unit, results: @Composable (Modifier) -> Unit) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val query = rememberTextFieldState()
    val pick: (SearchHit) -> Unit = { hit ->
        query.setTextAndPlaceCursorAtEnd(hit.title)
        scope.launch { state.animateToCollapsed() }
    }
    val field: @Composable () -> Unit = {
        SearchBarDefaults.InputField(
            textFieldState = query,
            searchBarState = state,
            onSearch = { find(it).firstOrNull()?.let(pick) },
            placeholder = { Text("Search") },
            leadingIcon = {
                if (state.currentValue == SearchBarValue.Expanded) {
                    IconButton({ scope.launch { state.animateToCollapsed() } }) { Sym(R.drawable.sym_arrow_back, description = "Back") }
                } else {
                    Sym(R.drawable.sym_search)
                }
            },
            trailingIcon = { Clear(query) },
            colors = colors.inputFieldColors,
        )
    }
    content(field) { modifier -> Hits(query.text.toString(), modifier, pick) }
}

/** Something to scroll under a bar. */
@Composable
private fun Inbox(modifier: Modifier = Modifier, top: Dp = 0.dp) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(top = top, bottom = 16.dp)) {
        itemsIndexed(Sample.mails + Sample.mails) { i, mail ->
            ListItem(
                leadingContent = { Portrait(i, 40.dp) },
                supportingContent = { Text(mail.subject, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
            ) { Text(mail.from, maxLines = 1) }
        }
    }
}

/** The field of the bars that take a plain expanded flag. */
@Suppress("DEPRECATION")
@Composable
private fun FlagField(query: TextFieldState, expanded: Boolean, onExpanded: (Boolean) -> Unit) = SearchBarDefaults.InputField(
    state = query,
    onSearch = { find(it).firstOrNull()?.let { hit -> query.setTextAndPlaceCursorAtEnd(hit.title) }; onExpanded(false) },
    expanded = expanded,
    onExpandedChange = onExpanded,
    placeholder = { Text("Search") },
    leadingIcon = {
        if (expanded) IconButton({ onExpanded(false) }) { Sym(R.drawable.sym_arrow_back, description = "Back") } else Sym(R.drawable.sym_search)
    },
    trailingIcon = { Clear(query) },
)

private val SearchBars = element(
    name = "Search",
    icon = R.drawable.sym_search,
    wide = true,
    keywords = "find query lookup results suggestions bar",
    tile = {
        val query = rememberTextFieldState()
        query.Typing(Sample.people[beat % 6].name.substringBefore(' '))
        val typed = query.text.toString()
        val found = if (typed.length < 2) -1 else Sample.people.indexOfFirst { it.name.startsWith(typed) }
        val state = rememberSearchBarState()
        val motion = MaterialTheme.motionScheme
        Stack(Unfocusable.widthIn(max = 392.dp).fillMaxWidth().padding(horizontal = 16.dp), gap = 8.dp) {
            SearchBar(state, {
                SearchBarDefaults.InputField(
                    query, state, {}, Modifier.fillMaxWidth(), leadingIcon = { Sym(R.drawable.sym_search) }, trailingIcon = { Sym(R.drawable.sym_mic) },
                )
            })
            AnimatedContent(
                found, Modifier.fillMaxWidth().height(56.dp),
                transitionSpec = {
                    slideInVertically(motion.fastSpatialSpec()) { it / 2 } + fadeIn(motion.fastEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec())
                },
                label = "hit",
            ) { i ->
                if (i >= 0) {
                    Row(Modifier.fillMaxSize().padding(horizontal = 12.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
                        Portrait(i, 44.dp)
                        Text(Sample.people[i].name, maxLines = 1, style = MaterialTheme.typography.titleMediumEmphasized)
                    }
                }
            }
        }
    },
) {
    specimen("SearchBar", "SearchBarDefaults.InputField", bleed = true) {
        MiniScreen(480.dp) {
            val query = rememberTextFieldState()
            var open by remember { mutableStateOf(false) }
            Inbox(top = 72.dp)
            @Suppress("DEPRECATION")
            SearchBar(
                inputField = { FlagField(query, open) { open = it } },
                expanded = open,
                onExpandedChange = { open = it },
                modifier = Modifier.align(Alignment.TopCenter),
                windowInsets = WindowInsets(0, 0, 0, 0),
            ) { Hits(query.text.toString()) { query.setTextAndPlaceCursorAtEnd(it.title); open = false } }
        }
    }
    specimen("DockedSearchBar", bleed = true) {
        MiniScreen(480.dp) {
            val query = rememberTextFieldState()
            var open by remember { mutableStateOf(false) }
            Inbox(top = 72.dp)
            DockedSearchBar(
                inputField = { FlagField(query, open) { open = it } },
                expanded = open,
                onExpandedChange = { open = it },
                modifier = Modifier.align(Alignment.TopCenter).padding(16.dp, 8.dp),
            ) { Hits(query.text.toString()) { query.setTextAndPlaceCursorAtEnd(it.title); open = false } }
        }
    }
    specimen("TopSearchBar", "enterAlwaysSearchBarScrollBehavior", bleed = true) {
        val behavior = SearchBarDefaults.enterAlwaysSearchBarScrollBehavior()
        val state = rememberSearchBarState()
        Searching(state) { field, results ->
            MiniScreen {
                Column(Modifier.nestedScroll(behavior.nestedScrollConnection)) {
                    TopSearchBar(state, field, windowInsets = WindowInsets(0, 0, 0, 0), scrollBehavior = behavior)
                    Inbox()
                }
            }
            ExpandedFullScreenSearchBar(state, field) { results(Modifier.imePadding()) }
        }
    }
    specimen("AppBarWithSearch", "appBarWithSearchColors", bleed = true) {
        val behavior = SearchBarDefaults.enterAlwaysSearchBarScrollBehavior()
        val state = rememberContainedSearchBarState()
        val colors = SearchBarDefaults.appBarWithSearchColors(searchBarColors = SearchBarDefaults.containedColors(state))
        var who by remember { mutableIntStateOf(5) }
        var starred by remember { mutableStateOf(false) }
        Searching(state, colors.searchBarColors) { field, results ->
            MiniScreen {
                Column(Modifier.nestedScroll(behavior.nestedScrollConnection)) {
                    AppBarWithSearch(
                        state, field,
                        navigationIcon = {
                            IconToggleButton(starred, { starred = it }) {
                                Sym(if (starred) R.drawable.sym_star_fill else R.drawable.sym_star, description = Sample.filters[1])
                            }
                        },
                        actions = { IconButton({ who++ }) { PersonPhoto(who, Modifier.size(32.dp).clip(CircleShape), 0.8f, "Account") } },
                        colors = colors,
                        windowInsets = WindowInsets(0, 0, 0, 0),
                        scrollBehavior = behavior,
                    )
                    Inbox()
                }
            }
            ExpandedFullScreenContainedSearchBar(state, field, colors = colors.searchBarColors) { results(Modifier.imePadding()) }
        }
    }
    specimen("ExpandedDockedSearchBar", "rememberSearchBarState") {
        val state = rememberSearchBarState()
        Searching(state) { field, results ->
            SearchBar(state, field)
            ExpandedDockedSearchBar(state, field) { results(Modifier) }
        }
    }
    specimen("ExpandedDockedSearchBarWithGap", "rememberSearchBarWithGapState") {
        val state = rememberSearchBarWithGapState()
        Searching(state) { field, results ->
            SearchBar(state, field)
            ExpandedDockedSearchBarWithGap(state, field) { results(Modifier) }
        }
    }
    specimen("ExpandedFullScreenSearchBar", "SearchBarState") {
        val state = rememberSearchBarState()
        Searching(state) { field, results ->
            SearchBar(state, field)
            ExpandedFullScreenSearchBar(state, field) { results(Modifier.imePadding()) }
        }
    }
    specimen("ExpandedFullScreenContainedSearchBar", "rememberContainedSearchBarState", "containedColors") {
        val state = rememberContainedSearchBarState()
        val colors = SearchBarDefaults.containedColors(state)
        Searching(state, colors) { field, results ->
            SearchBar(state, field, colors = colors)
            ExpandedFullScreenContainedSearchBar(state, field, colors = colors) { results(Modifier.imePadding()) }
        }
    }
}

val InputElements = listOf(TextFields, PasswordFields, SearchBars)
