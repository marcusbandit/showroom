package com.marcusrosado.showroom

/** The code of one example: what it is made of, and the whole [file] an agent reads. */
class Code(val body: String, val parts: List<Part>, val file: String)

/** Something the example calls that the app has written itself. */
class Part(val name: String, val text: String)

/**
 * Cuts the code of an example out of the source of the app, with all it needs of the app's own, so
 * an agent finds everything in one short file. [files] are the sources by name, [versions] what
 * gradle/libs.versions.toml has.
 */
class Source(files: Map<String, String>, private val versions: Map<String, String>) {
    private val sources = files.map { (name, text) -> SourceFile(name, text) }
    private val sample = sources.first { it.name == "Sample.kt" }
    private val facts = sample.all.first { it.name == "Sample" }.members()
    private val elements = sources.flatMap { it.elements() }.associateBy { it.name }

    fun code(element: Element, specimen: Specimen): Code {
        val page = elements.getValue(element.name)
        val index = specimen.index
        val count = element.specimens.size
        val loop = page.sites.indexOfFirst { it.loop != null }
        // One call in a loop stands for all the examples that the others leave over.
        val turns = count - page.sites.size + 1
        val turn = if (loop in 0..index) minOf(index - loop, turns - 1) else 0
        val site = page.sites[index - turn]
        val own = (site.loop?.before(turn, site.body) ?: "") + site.body
        val body = plain(needed(site.shared, own) + own)

        val found = LinkedHashMap<Declaration, String>()
        val used = sortedSetOf<String>()
        fun follow(text: String, from: SourceFile) {
            val code = text.codeOnly()
            SampleUse.findAll(code).forEach { use ->
                if (used.add(use.groupValues[1])) follow(facts.getValue(use.groupValues[1]).text, sample)
            }
            for (part in uses(code, from)) if (part !in found) {
                val own = if (part.name == "PersonPhoto") OwnPhoto else plain(part.text)
                found[part] = own
                follow(own, part.file)
            }
        }
        follow(body, page.file)

        // A value has to stand under those it is made from. In their own files they all do.
        val values = found.keys.filter { it.isValue }.sortedWith(compareBy({ it.file == page.file }, { it.at }))
        val parts = (found.keys.filterNot { it.isValue } + values).map { Part(it.name, found.getValue(it)) }.toMutableList()
        if (used.isNotEmpty()) {
            val lines = facts.values.filter { it.name in used }.joinToString("\n\n") { it.text.prependIndent("    ") }
            parts += Part("Sample", "object Sample {\n$lines\n}")
        }

        val name = specimen.name.split(Regex("[^A-Za-z0-9]+")).joinToString("") { it.replaceFirstChar(Char::uppercase) } + "Example"
        // A few examples place themselves in the box around them.
        val outer = body.codeOnly().outermost()
        val inBox = BoxOnly.containsMatchIn(outer) || found.any { (part, text) -> "fun BoxScope.${part.name}(" in text && part.name in outer }
        val scope = if (inBox) "BoxScope." else ""
        val example = "@Composable\nfun $scope$name() {\n${body.prependIndent("    ")}\n}"
        val all = (listOf(example) + parts.map { it.text }).joinToString("\n\n")
        val imports = imports(all, listOf(page.file) + found.keys.map { it.file } + sample)
        val optIn = if (imports.any { ".adaptive." in it }) OptIn.dropLast(1) + ", ExperimentalMaterial3AdaptiveApi::class)" else OptIn
        val about = buildList {
            add("${specimen.name}, from the ${element.name} page of Showroom: https://github.com/marcusbandit/showroom")
            add("Written for androidx.compose.material3:material3:${versions.getValue("material3")}.")
            if (imports.any { "material3.adaptive." in it }) {
                add("Needs adaptive, adaptive-layout and adaptive-navigation of androidx.compose.material3.adaptive, at ${versions.getValue("adaptive")}.")
            }
            if ("R.drawable." in all) add("The icons are Material Symbols, as vector drawables in app/src/main/res/drawable there.")
            if ("R.font." in all) add("The font is Google Sans Flex, in app/src/main/res/font there.")
            if (parts.any { it.name == "PersonPhoto" }) add("PersonPhoto stands for a picture of the app's own.")
            if (imports.any { "com.materialkolor" in it }) add("Needs com.materialkolor:material-kolor:${versions.getValue("materialKolor")}.")
        }.joinToString("\n") { "// $it" }
        val home = element.file(specimen).removeSuffix(".kt").split('/').joinToString(".") { p -> p.lowercase().filter { it.isLetterOrDigit() } }
        return Code(body, parts, "$about\n\n$optIn\n\npackage $home\n\n${imports.joinToString("\n")}\n\n$all\n")
    }

    /** `Sample.actions[0]` reads better as the word it stands for. */
    private fun plain(text: String): String {
        val code = text.codeOnly()
        val out = StringBuilder()
        var at = 0
        for (use in SampleItem.findAll(code)) {
            val word = facts[use.groupValues[1]]?.text?.items()?.getOrNull(use.groupValues[2].toInt())?.takeIf { it.startsWith('"') } ?: continue
            out.append(text, at, use.range.first).append(word)
            at = use.range.last + 1
        }
        return out.append(text, at, text.length).toString()
    }

    /** Everything of the app's own that [code] calls, as seen from the file [from]. */
    private fun uses(code: String, from: SourceFile): List<Declaration> = Word.findAll(code).flatMap { word ->
        val name = word.value
        val known = from.named[name] ?: if (name in from.foreign) null else sources.firstNotNullOfOrNull { s -> s.named[name]?.filterNot { it.private }?.takeIf { it.isNotEmpty() } }
        known.orEmpty().filter { it.name != "Sample" && it.isUsedAt(code, word.range) }
    }.distinct().toList()

    private fun imports(code: String, from: List<SourceFile>): List<String> {
        val words = Word.findAll(code.codeOnly()).mapTo(HashSet()) { it.value }
        val lines = (from.flatMap { it.imports } + Always).distinct().filter { line ->
            val last = line.substringAfterLast(' ').substringAfterLast('.')
            when {
                line == "import com.marcusrosado.showroom.R" -> last in words
                "com.marcusrosado" in line -> false
                last == "*" -> true
                last == "getValue" || last == "setValue" -> "by" in words
                "Experimental" in last -> true
                else -> last in words
            }
        }
        val adaptive = lines.filter { ".adaptive." in it }.map { "import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi" }.take(1)
        return (lines + adaptive).filter { it.endsWith("*") || it.substringBeforeLast('.') + ".*" !in lines }.sorted()
    }

    companion object {
        private val SampleUse = Regex("""\bSample\.(\w+)""")
        private val SampleItem = Regex("""\bSample\.(\w+)\[(\d+)]""")
        private val BoxOnly = Regex("""\.align\(|matchParentSize""")
        private val Always = listOf(
            "import androidx.compose.foundation.layout.BoxScope",
            "import androidx.compose.material3.ExperimentalMaterial3Api",
            "import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi",
            "import androidx.compose.runtime.Composable",
        )
        private const val OptIn =
            "@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)"

        /** The app looks for people in the phone's photos. Anyone else has a picture of their own to put there. */
        private val OwnPhoto = """
            @Composable
            fun PersonPhoto(index: Int, modifier: Modifier = Modifier, zoom: Float = 0f, contentDescription: String? = null) =
                Nobody(index, modifier, contentDescription)
        """.trimIndent()
    }
}

private val Word = Regex("""[A-Za-z_]\w*""")

/** Something declared at the outermost level of a file or an object. */
private class Declaration(val file: SourceFile, val name: String, val at: Int, val text: String, head: MatchResult) {
    val private = "private" in head.groupValues[1]
    private val kind = head.groupValues[2]
    val isValue = kind == "val" || kind == "var"
    private val extends = head.groupValues[3].isNotEmpty()

    fun isUsedAt(code: String, at: IntRange): Boolean {
        val before = code.getOrNull(at.first - 1)
        val after = code.substring(at.last + 1).trimStart()
        if (before == '.' && !extends) return false
        return when (kind) {
            "fun" -> before == ':' || after.startsWith('(') || after.startsWith('{') || after.startsWith('<')
            "val", "var" -> !(after.startsWith("=") && !after.startsWith("==")) &&
                !Regex("""\b(val|var)\s+$name\b|\b$name\s*(:|->)|\b$name\s*,[\w\s,]*->""").containsMatchIn(code)
            else -> true
        }
    }

    /** What stands inside the braces of an object. */
    fun members(): Map<String, Declaration> {
        val open = text.codeOnly().indexOf('{')
        return SourceFile(file.name, text.substring(open + 1, text.lastIndexOf('}')).trimIndent()).all.associateBy { it.name }
    }
}

private class Page(val name: String, val file: SourceFile, val sites: List<Site>)

/** One call that declares an example. [shared] are the values that stand between it and the ones before. */
private class Site(val body: String, val loop: Loop?, val shared: List<String>)

private fun String.has(name: String) = Regex("""\b$name\b""").containsMatchIn(codeOnly())

/** Those of the [lines] that declare something [body] uses. */
private fun needed(lines: List<String>, body: String): String =
    lines.filter { line -> Regex("""^val (\w+)""").find(line)?.let { body.has(it.groupValues[1]) } == true }.joinToString("") { "$it\n" }

/** The start of a `forEachIndexed` around the call, which the example may lean on. */
private class Loop(private val counter: String, private val lines: String) {
    fun before(turn: Int, body: String): String {
        val text = needed(lines.lines(), body)
        return (if ((text + body).has(counter)) "val $counter = $turn\n" else "") + text
    }
}

private class SourceFile(val name: String, private val text: String) {
    private val code = text.codeOnly()

    val imports: List<String> = text.lineSequence().filter { it.startsWith("import ") }.toList()

    /** The names it takes from elsewhere, which are not the app's even where the app has one of its own. */
    val foreign: Set<String> = imports.filterNot { "com.marcusrosado" in it }.mapTo(HashSet()) { it.substringAfterLast(' ').substringAfterLast('.') }

    val all: List<Declaration> = declarations()

    val named: Map<String, List<Declaration>> = all.groupBy { it.name }

    private fun declarations(): List<Declaration> {
        val starts = ArrayList<Int>()
        var depth = 0
        var at = 0
        for (line in code.lineSequence()) {
            val first = line.firstOrNull()
            if (depth == 0 && first != null && (first.isLetter() || first == '@') && !line.startsWith("import ") && !line.startsWith("package ")) starts += at
            for (c in line) if (c in "([{") depth++ else if (c in ")]}") depth--
            at += line.length + 1
        }
        // Annotations stand on a line of their own, above what they belong to.
        val real = ArrayList<Int>()
        for (start in starts) if (real.isEmpty() || Head.matchAt(code, real.last())?.range?.contains(start) != true) real += start
        return real.mapIndexedNotNull { i, start ->
            val head = Head.matchAt(code, start) ?: return@mapIndexedNotNull null
            if (ElementCall.matchesAt(code, head.range.last + 1)) return@mapIndexedNotNull null
            val end = real.getOrElse(i + 1) { code.length }
            val last = code.substring(start, end).trimEnd().length
            Declaration(this, head.groupValues[4], start, text.substring(start, start + last), head)
        }
    }

    fun elements(): List<Page> = Regex("""(?m)^(?:private )?val \w+ = element\(""").findAll(code).map { call ->
        val open = call.range.last
        val close = code.closing(open)
        val name = text.substring(open, close).substringAfter('"').substringBefore('"')
        val begin = code.indexOf('{', close)
        Page(name, this, sites(begin + 1, code.closing(begin)))
    }.toList()

    private fun sites(from: Int, to: Int): List<Site> = buildList {
        var at = from
        val shared = ArrayList<String>()
        while (true) {
            val call = SiteCall.find(code, at)?.takeIf { it.range.first < to } ?: break
            val brace = code.indexOf('{', code.closing(call.range.last))
            val end = code.closing(brace)
            val gap = LoopStart.find(code.substring(at, call.range.first))
            if (gap == null) shared += text.substring(at, call.range.first).lines().map { it.trim() }.filter { it.startsWith("val ") }
            val loop = gap?.let { start ->
                Loop(start.groupValues[1], text.substring(at + start.range.last + 1, call.range.first).trimIndent().trim())
            }
            add(Site(text.substring(brace + 1, end).flushLeft(), loop, shared.toList()))
            at = end + 1
        }
    }

    private companion object {
        val Head = Regex(
            """((?:@\w+(?:\([^)]*\))?\s+|(?:private|internal|public|inline|data|sealed|enum|const|suspend|infix|operator|abstract|open)\s+)*)""" +
                """(fun|val|var|class|object|interface|typealias)\s+(?:<[^>]*>\s+)?((?:\w+(?:<[^>]*>)?\??\.)?)(\w+)""",
        )
        val ElementCall = Regex("""\s*=\s*element\(""")
        val SiteCall = Regex("""\b(?:specimen|screen|extra|extraScreen)\(""")
        val LoopStart = Regex("""\bforEachIndexed \{ (\w+), \w+ ->""")
    }
}

/** Where the bracket that opens at [open] closes again. */
private fun String.closing(open: Int): Int {
    var depth = 0
    for (i in open until length) {
        if (this[i] in "([{") depth++ else if (this[i] in ")]}" && --depth == 0) return i
    }
    error("Never closed: ${substring(open, minOf(open + 60, length))}")
}

/** Without what stands inside any braces. */
private fun String.outermost(): String {
    var depth = 0
    return filter { c -> if (c == '{') depth++ else if (c == '}') depth--; depth == 0 }
}

/** The inside of a pair of braces, with the room before its lines taken away. */
private fun String.flushLeft(): String {
    if (trimStart(' ').startsWith('\n')) return trimStart(' ').drop(1).trimEnd().trimIndent()
    val lines = trim().lines()
    val margin = lines.drop(1).filter { it.isNotBlank() }.minOfOrNull { l -> l.indexOfFirst { it != ' ' } } ?: 0
    return lines.mapIndexed { i, l -> if (i == 0) l else l.drop(margin) }.joinToString("\n")
}

/** The items of the first `listOf(` in a declaration. */
private fun String.items(): List<String> {
    val code = codeOnly()
    val open = code.indexOf("listOf(").takeIf { it >= 0 }?.plus(6) ?: return emptyList()
    val close = code.closing(open)
    val cuts = ArrayList<Int>()
    var depth = 0
    for (i in open until close) when (code[i]) {
        '(', '[', '{' -> depth++
        ')', ']', '}' -> depth--
        ',' -> if (depth == 1) cuts += i
    }
    return (listOf(open) + cuts).zip(cuts + close) { a, b -> substring(a + 1, b).trim() }.filter { it.isNotEmpty() }
}

/** What a character of Kotlin belongs to. */
private enum class Ink { Code, Text, Comment }

/** The same text with only quotes for its strings and no comments. The code in a string's templates stays. */
private fun String.codeOnly(): String {
    val inks = inks(this)
    return String(CharArray(length) { if (inks[it] == Ink.Code || this[it] == '\n') this[it] else if (inks[it] == Ink.Text) '"' else ' ' })
}

/** Tells the code from the strings and comments of [source], one entry for every character. */
private fun inks(source: String): Array<Ink> {
    val out = Array(source.length) { Ink.Code }
    var i = 0
    fun paint(until: Int, ink: Ink) {
        val end = until.coerceIn(i, source.length)
        out.fill(ink, i, end)
        i = end
    }
    fun find(what: String, from: Int) = source.indexOf(what, from).let { if (it < 0) source.length else it }

    fun code(inString: Boolean) {
        fun string(quote: String) {
            paint(i + quote.length, Ink.Text)
            while (i < source.length) when {
                source.startsWith(quote, i) -> return paint(i + quote.length, Ink.Text)
                source[i] == '\\' && quote.length == 1 -> paint(i + 2, Ink.Text)
                source.startsWith("\${", i) -> {
                    paint(i + 2, Ink.Text)
                    code(true)
                    paint(i + 1, Ink.Text)
                }
                source[i] == '$' && source.getOrNull(i + 1)?.isLetter() == true -> {
                    paint(i + 1, Ink.Text)
                    while (i < source.length && source[i].isLetterOrDigit()) i++
                }
                else -> paint(i + 1, Ink.Text)
            }
        }
        var depth = 0
        while (i < source.length) {
            val c = source[i]
            when {
                source.startsWith("//", i) -> paint(find("\n", i), Ink.Comment)
                source.startsWith("/*", i) -> paint(find("*/", i) + 2, Ink.Comment)
                source.startsWith("\"\"\"", i) -> string("\"\"\"")
                c == '"' -> string("\"")
                c == '\'' -> paint(find("'", if (source.getOrNull(i + 1) == '\\') i + 3 else i + 2) + 1, Ink.Text)
                c == '}' && inString && depth == 0 -> return
                else -> {
                    if (c == '{') depth++ else if (c == '}') depth--
                    i++
                }
            }
        }
    }
    code(false)
    return out
}
