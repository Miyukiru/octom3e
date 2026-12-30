package io.github.miyukiru.octonya.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.core.net.toUri
import io.github.miyukiru.octonya.data.AppSettings
import io.github.miyukiru.octonya.theme.M3ECodeFamily
import io.github.miyukiru.octonya.theme.SyntaxPalette

/** Markdown 解析成块，由 MarkdownView 按块排版，避免把整篇 README 塞进一个 Text 导致的行距/背景错乱。 */
sealed class MdBlock {
    data class Heading(val level: Int, val text: String) : MdBlock()
    data class Paragraph(val text: String) : MdBlock()
    data class Code(val language: String, val text: String) : MdBlock()
    data class ListItem(val text: String, val ordered: Boolean, val index: Int) : MdBlock()
    data class Quote(val text: String) : MdBlock()
    data object Rule : MdBlock()
    data class Image(val alt: String, val url: String, val badge: Boolean = false) : MdBlock()
    /** 一行里的多个徽章图片（README 常见 <img src="...badge..."> 或 ![alt](badge)）。 */
    data class BadgeRow(val items: List<Pair<String, String>>) : MdBlock()
    data class Table(val header: List<String>, val rows: List<List<String>>,
                     val align: List<Int>) : MdBlock()
    /** HTML <details><summary>…</summary> 折叠块，body 是内部 Markdown 块。 */
    data class Details(val summary: String, val body: List<MdBlock>) : MdBlock()
}

/** 徽章 URL 特征：shields.io / badgen / GitHub Actions badge / codecov 等静态徽章。 */
private fun isBadgeUrl(u: String): Boolean {
    val l = u.lowercase()
    if (l.endsWith(".svg") || l.contains("shields.io") || l.contains("badgen") ||
        l.contains("badge") || l.contains("travis") || l.contains("codeclimate") ||
        l.contains("codecov") || l.contains("appveyor") || l.contains("circleci") ||
        l.contains("forthebadge")) return true
    return l.contains("github.com/") &&
        (l.contains("workflows/") || l.contains("actions/") || l.contains("badge"))
}

/** 从一行里抽出所有 <img> / <source srcset> 的 (alt, src)，用于徽章行与正文图片。 */
private fun htmlImages(line: String): List<Pair<String, String>> {
    val tags = Regex("""<img\b[^>]*>|<source\b[^>]*>""", RegexOption.IGNORE_CASE).findAll(line).toList()
    return tags.mapNotNull { tag ->
        val t = tag.value
        val src = Regex("""(?:src|srcset)\s*=\s*(?:"([^"]+)"|'([^']+)'|([^\s>]+))""",
            RegexOption.IGNORE_CASE).find(t)?.let { m ->
            (m.groupValues[1].ifBlank { m.groupValues[2] }).ifBlank { m.groupValues[3] }
        }
        val alt = Regex("""alt\s*=\s*(?:"([^"]*)"|'([^']*)')""", RegexOption.IGNORE_CASE)
            .find(t)?.let { m -> m.groupValues[1].ifBlank { m.groupValues[2] } }.orEmpty()
        src?.let { alt to decodeEntities(it.trim().substringBefore(' ').substringBefore(',')) }
    }
}

/** HTML 实体解码：&amp; &lt; &gt; &quot; &apos; &nbsp; &#39; &#x1F600; 等。 */
fun decodeEntities(s: String): String {
    val named = mapOf("amp" to "&", "lt" to "<", "gt" to ">", "quot" to "\"",
        "apos" to "'", "nbsp" to " ", "ndash" to "–", "mdash" to "—",
        "hellip" to "…", "copy" to "©", "reg" to "®", "trade" to "™",
        "lsquo" to "‘", "rsquo" to "’", "ldquo" to "“", "rdquo" to "”",
        "bull" to "•", "middot" to "·", "times" to "×", "divide" to "÷")
    return Regex("""&(#x[0-9A-Fa-f]+|#\d+|[A-Za-z][A-Za-z0-9]*);""").replace(s) { m ->
        val k = m.groupValues[1]
        when {
            k.startsWith("#x") || k.startsWith("#X") -> runCatching {
                k.drop(2).toInt(16).let { String(Character.toChars(it)) }
            }.getOrDefault(m.value)
            k.startsWith("#") -> runCatching {
                k.drop(1).toInt().let { String(Character.toChars(it)) }
            }.getOrDefault(m.value)
            else -> named[k] ?: named[k.lowercase()] ?: m.value
        }
    }
}

/** README 里常见的无语义 HTML 标签：全部剥掉，只留内容（<br> 变空格）。 */
private val HTML_DROP = Regex(
    """</?(?:p|div|span|a|center|b|i|em|strong|br|h[1-6]|details|summary|sub|sup|""" +
    """table|thead|tbody|tfoot|tr|td|th|caption|colgroup|col|ul|ol|li|dl|dt|dd|""" +
    """small|big|u|s|del|ins|mark|kbd|samp|var|abbr|cite|q|blockquote|pre|code|""" +
    """figure|figcaption|picture|source|section|article|header|footer|nav|main|aside|""" +
    """font|ruby|rt|rp|wbr|iframe|video|audio|track|hr|button|label|form|input|""" +
    """select|option|textarea|svg|path|g|defs|use|style|script|noscript|meta|link|""" +
    """bdi|bdo|time|data|output|progress|meter|dialog|template|slot)\b[^>]*/?>""",
    RegexOption.IGNORE_CASE)

private fun stripHtml(s: String): String {
    val withBreaks = Regex("""<br\s*/?>""", RegexOption.IGNORE_CASE).replace(s, " ")
    return decodeEntities(HTML_DROP.replace(withBreaks, "")).trim()
}

/** HTML 开标签名（小写），用于识别 <details> / <summary> / <table> 块。 */
private fun tagName(line: String): String? =
    Regex("""^\s*<([a-zA-Z][a-zA-Z0-9-]*)""").find(line)?.groupValues?.get(1)?.lowercase()

fun parseMarkdown(src: String): List<MdBlock> {
    val out = mutableListOf<MdBlock>()
    val paragraph = mutableListOf<String>()
    fun flush() {
        if (paragraph.isNotEmpty()) {
            out += MdBlock.Paragraph(paragraph.joinToString(" "))
            paragraph.clear()
        }
    }
    fun cells(line: String): List<String> = line.trim().trim('|').split('|').map { it.trim() }
    fun isDivider(line: String): Boolean {
        val c = cells(line)
        return c.isNotEmpty() && c.all { Regex("^:?-{3,}:?$").matches(it) }
    }
    // 跨行 <img>/<source> 标签先压成单行，否则 src 会被拆到下一行而抽不出图片
    val normalized = Regex("""<(?:img|source|picture)\b[^>]*>""", RegexOption.IGNORE_CASE)
        .replace(src) { it.value.replace(Regex("""[\r\n]+"""), " ") }
    val lines = normalized.lines()
    var idx = 0
    while (idx < lines.size) {
        val raw = lines[idx]
        val line = raw.trimEnd()
        // <details><summary>…</summary> 折叠块：收集到 </details>，内部内容递归解析成 Markdown 块
        if (tagName(line) == "details") {
            flush()
            val buf = mutableListOf<String>()
            var j = idx + 1
            while (j < lines.size && !lines[j].contains("</details", ignoreCase = true)) {
                buf += lines[j]; j++
            }
            val sumLine = buf.firstOrNull { it.contains("<summary", ignoreCase = true) }.orEmpty()
            val summary = Regex("""<summary\b[^>]*>(.*?)</summary>""", RegexOption.IGNORE_CASE)
                .find(sumLine)?.groupValues?.get(1)
                ?.let { stripHtml(it) }.orEmpty().ifBlank { "展开详情" }
            val body = buf.filterNot { it.contains("<summary", ignoreCase = true) ||
                it.contains("</summary", ignoreCase = true) || it.isBlank() }
            out += MdBlock.Details(summary, parseMarkdown(body.joinToString("\n")))
            idx = (j + 1).coerceAtMost(lines.size)
            continue
        }
        // 表格：| 表头 | 紧跟 | --- | 分隔行
        if (line.trim().startsWith("|") && idx + 1 < lines.size && isDivider(lines[idx + 1])) {
            flush()
            val header = cells(line)
            val align = cells(lines[idx + 1]).map { c ->
                when { c.startsWith(":") && c.endsWith(":") -> 1; c.endsWith(":") -> 2; else -> 0 }
            }
            idx += 2
            val rows = mutableListOf<List<String>>()
            while (idx < lines.size && lines[idx].trim().startsWith("|")) {
                rows += cells(lines[idx]); idx++
            }
            out += MdBlock.Table(header, rows, align)
            continue
        }
        if (line.trim().startsWith("```")) {
            flush()
            val lang = line.trim().removePrefix("```").trim()
            val code = mutableListOf<String>(); idx++
            while (idx < lines.size && !lines[idx].trim().startsWith("```")) { code += lines[idx]; idx++ }
            if (idx < lines.size) idx++
            out += MdBlock.Code(lang, code.joinToString("\n"))
            continue
        }
        if (line.isBlank()) { flush(); idx++; continue }
        if (Regex("^\\s*([-*_]\\s*){3,}$").matches(line)) { flush(); out += MdBlock.Rule; idx++; continue }
        val h = Regex("^(#{1,6})\\s+(.*)$").find(line)
        if (h != null) { flush(); out += MdBlock.Heading(h.groupValues[1].length,
            stripHtml(h.groupValues[2])); idx++; continue }
        val ul = Regex("^\\s*[-*+]\\s+(.*)$").find(line)
        if (ul != null) { flush(); out += MdBlock.ListItem(stripHtml(ul.groupValues[1]), false, 0); idx++; continue }
        val ol = Regex("^\\s*(\\d+)[.)]\\s+(.*)$").find(line)
        if (ol != null) { flush(); out += MdBlock.ListItem(stripHtml(ol.groupValues[2]), true,
            ol.groupValues[1].toIntOrNull() ?: 1); idx++; continue }
        val q = Regex("^\\s*>\\s?(.*)$").find(line)
        if (q != null) { flush(); out += MdBlock.Quote(stripHtml(q.groupValues[1])); idx++; continue }
        // 链接包裹图片：[![alt](badge)](link)（GitHub README 最常见写法），
        // 之前只剥掉内层图片，残留 "](LICENSE)" 之类的方括号尾巴露在正文里。
        val linkedImgs = Regex("""\[!\[([^]]*)]\(([^)]+)\)]\([^)]+\)""").findAll(line).toList()
        if (linkedImgs.isNotEmpty()) {
            val rest = Regex("""\[!\[[^]]*]\([^)]+\)]\([^)]+\)""").replace(line, "").trim()
            val items = linkedImgs.map {
                it.groupValues[1] to decodeEntities(it.groupValues[2].trim())
            }
            flush()
            val allBadge = items.all { isBadgeUrl(it.second) }
            if (items.size > 1 || allBadge) out += MdBlock.BadgeRow(items)
            else out += MdBlock.Image(items[0].first, items[0].second, false)
            if (rest.isNotBlank()) paragraph += stripHtml(rest)
            idx++; continue
        }
        // HTML <img>：单张非徽章按正文图片，徽章按 20dp 扁平行
        val htmlImgs = htmlImages(line)
        if (htmlImgs.isNotEmpty()) {
            flush()
            val badgeLike = htmlImgs.size > 1 || htmlImgs[0].second.let { u ->
                isBadgeUrl(u) || u.contains("workflows", ignoreCase = true)
            }
            if (badgeLike) out += MdBlock.BadgeRow(htmlImgs)
            else out += MdBlock.Image(htmlImgs[0].first, htmlImgs[0].second, false)
            val rest = stripHtml(Regex("""<img\b[^>]*>""", RegexOption.IGNORE_CASE).replace(line, ""))
            if (rest.isNotBlank()) paragraph += rest
            idx++; continue
        }
        val mdImgs = Regex("""!\[([^]]*)]\(([^)]+)\)""").findAll(line).toList()
        if (mdImgs.isNotEmpty()) {
            flush()
            val items = mdImgs.map {
                it.groupValues[1] to decodeEntities(
                    it.groupValues[2].trim().substringBefore(" \"").substringBefore(" '"))
            }
            val allBadge = items.all { isBadgeUrl(it.second) }
            if (items.size > 1 || allBadge) out += MdBlock.BadgeRow(items)
            else out += MdBlock.Image(items[0].first, items[0].second, false)
            val rest = Regex("""!\[[^]]*]\([^)]+\)""").replace(line, "").trim()
            if (rest.isNotBlank()) paragraph += stripHtml(rest)
            idx++; continue
        }
        paragraph += stripHtml(line.trim()).takeIf { it.isNotBlank() } ?: ""
        idx++
    }
    flush()
    return out
}

/** 行内样式：**粗体**、`行内代码`、[链接](url)；链接只显示文字，不再把 url 拼进正文。 */
fun AnnotatedString.Builder.inlineSpan(s: String, fg: Color, accent: Color, codeBg: Color) {
    var i = 0
    val tok = Regex("(\\*\\*[^*]+\\*\\*|`[^`]+`|\\[[^]]+\\]\\([^)]+\\))")
    tok.findAll(s).forEach { m ->
        append(s.substring(i, m.range.first))
        val t = m.value
        when {
            t.startsWith("**") -> withStyle(SpanStyle(fontWeight = FontWeight.W700, color = fg)) {
                append(t.drop(2).dropLast(2)) }
            t.startsWith("`") -> withStyle(SpanStyle(fontFamily = M3ECodeFamily,
                background = codeBg, color = accent)) { append(t.drop(1).dropLast(1)) }
            else -> withStyle(SpanStyle(color = accent, fontWeight = FontWeight.W600)) {
                append(t.substringAfter("[").substringBefore("]")) }
        }
        i = m.range.last + 1
    }
    append(s.substring(i))
}

/** 各语言族关键字：按扩展名选择，未收录时走通用关键字集。 */
private val KEYWORDS: Map<String, Set<String>> = mapOf(
    "kt|kts|kotlin" to "fun val var class object interface enum data sealed import package if else for while when return suspend override private public internal protected const typealias in is as throw try catch finally do break continue companion init inline reified where by lateinit vararg out actual expect annotation crossinline noinline tailrec operator infix constructor this super null true false".split(" ").toSet(),
    "java|gradle" to "public private protected static final class interface enum extends implements import package if else for while do switch case default break continue return try catch finally throw new void int long double float boolean char byte short this super null true false abstract synchronized volatile native strictfp assert instanceof record sealed var".split(" ").toSet(),
    "py|pyw|python" to "def class lambda import from as if elif else for while return yield pass break continue try except finally raise with global nonlocal del assert async await in is not and or None True False self print".split(" ").toSet(),
    "js|jsx|ts|tsx|mjs|cjs|javascript|typescript|vue|svelte" to "const let var function class extends export import default from if else for while do switch case break continue return try catch finally throw new async await of in typeof instanceof delete void this super null undefined true false interface type enum implements public private protected static get set yield".split(" ").toSet(),
    "go" to "func package import var const type struct interface map chan if else for range switch case default break continue return go defer select fallthrough nil true false".split(" ").toSet(),
    "rs|rust" to "fn let mut pub use mod crate struct enum impl trait where if else for while loop match return break continue as in ref move dyn const static unsafe async await self Self true false".split(" ").toSet(),
    "c|h|cpp|cc|cxx|hpp|cs|swift|m|mm" to "int long short char float double void bool auto const static struct enum class union typedef if else for while do switch case default break continue return goto sizeof NULL null true false nil self import public private internal let var func override extension protocol using namespace template typename inline virtual explicit operator".split(" ").toSet(),
    "sh|bash|zsh|fish|shell" to "if then else elif fi for while do done case esac function in return exit export local source alias echo cd eval exec set unset".split(" ").toSet(),
    "rb|ruby" to "def class module end if elsif else unless while until for in do return yield begin rescue ensure require require_relative attr_accessor nil true false self".split(" ").toSet(),
    "php" to "function class interface trait public private protected static const if else foreach for while do switch case break continue return echo new use namespace extends implements null true false".split(" ").toSet(),
    "sql" to "SELECT FROM WHERE INSERT INTO VALUES UPDATE SET DELETE CREATE TABLE ALTER DROP INDEX JOIN ON GROUP BY ORDER HAVING LIMIT AS AND OR NOT NULL IS IN LIKE DISTINCT UNION ALL PRIMARY KEY FOREIGN REFERENCES DEFAULT".split(" ").toSet(),
    "json|yml|yaml|toml|xml|html|htm|css|scss" to "true false null None True False".split(" ").toSet(),
    "md|markdown|txt" to emptySet()
)
private val GENERIC = KEYWORDS["kt|kts|kotlin"]!! + KEYWORDS["js|jsx|ts|tsx|mjs|cjs|javascript|typescript|vue|svelte"]!! +
    KEYWORDS["py|pyw|python"]!! + KEYWORDS["go"]!! + KEYWORDS["rs|rust"]!!
private val BUILTIN_TYPES = Regex("""\b(?:String|Int|Long|Double|Float|Boolean|Unit|Any|List|Map|Set|Array|Pair|Triple|Sequence|Iterable|Collection|MutableList|MutableMap|Result|JSONObject|JSONArray|Promise|Object|Number|Date|Error|Exception|Throwable|Context|Modifier|Color|Dp|AnnotatedString|State|Flow|Job|CoroutineScope)\b""")

private fun keywordsFor(lang: String): Set<String> {
    val l = lang.lowercase().removePrefix(".")
    return KEYWORDS.entries.firstOrNull { (k, _) -> k.split("|").any { it == l } }?.value
        ?: GENERIC
}

/** 语法高亮：5 套 SyntaxPalette 驱动，等宽字体渲染；按语言识别关键字/函数/注解/常量。 */
fun highlightCode(code: String, p: SyntaxPalette, lang: String = ""): AnnotatedString = buildAnnotatedString {
    val kw = keywordsFor(lang)
    // 顺序即优先级：字符串与注释先吃掉，其次注解/数字/常量/类型/关键字/函数名
    val re = Regex("""("(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*'|`(?:\\.|[^`\\])*`|@[A-Za-z_][A-Za-z0-9_]*|0[xXbBoO][0-9A-Fa-f_]+|\b\d+(?:\.\d+)?(?:[eE][+-]?\d+)?[fFlLuUdD]?\b|\b[A-Z][A-Z0-9_]{2,}\b|\b[A-Z][A-Za-z0-9_]*\b|\b[A-Za-z_][A-Za-z0-9_]*\b(?=\s*\())""")
    var blockComment = false
    withStyle(SpanStyle(color = p.fg, fontFamily = M3ECodeFamily)) {
        code.lines().forEach { line ->
            val trimmed = line.trimStart()
            val wholeComment = trimmed.startsWith("//") || trimmed.startsWith("#") ||
                trimmed.startsWith("/*") || trimmed.startsWith("*") ||
                trimmed.startsWith("--") || trimmed.startsWith(";") ||
                blockComment || trimmed.startsWith("<!--")
            if (wholeComment) {
                withStyle(SpanStyle(color = p.comment)) { append(line) }
                blockComment = (trimmed.startsWith("/*") || blockComment) && !trimmed.contains("*/")
            } else {
                var i = 0
                re.findAll(line).forEach { m ->
                    append(line.substring(i, m.range.first))
                    val t = m.value
                    val c = when {
                        t.startsWith("\"") || t.startsWith("'") || t.startsWith("`") -> p.string
                        t.startsWith("@") -> p.keyword
                        t.first().isDigit() -> p.number
                        t.length >= 3 && t.all { it.isUpperCase() || it.isDigit() || it == '_' } &&
                            t.any { it.isLetter() } -> p.number
                        BUILTIN_TYPES.matches(t) || (t.firstOrNull()?.isUpperCase() == true) -> p.type
                        kw.contains(t) -> p.keyword
                        else -> p.type // 函数名/方法调用
                    }
                    withStyle(SpanStyle(color = c)) { append(t) }
                    i = m.range.last + 1
                }
                append(line.substring(i))
            }
            append('\n')
        }
    }
}

val CodeFont: FontFamily = M3ECodeFamily

/** diff 逐行模型：kind 决定文字色与整行背景色块（不再是只给文字上色的 SpanStyle）。 */
enum class DiffKind { ADD, DELETE, HUNK, META, CONTEXT }
data class DiffLine(val text: String, val kind: DiffKind)

fun parseDiffLines(patch: String): List<DiffLine> = patch.lines().map { line ->
    val kind = when {
        line.startsWith("+++") || line.startsWith("---") || line.startsWith("diff --git") ||
            line.startsWith("index ") || line.startsWith("new file") || line.startsWith("deleted file") -> DiffKind.META
        line.startsWith("+") -> DiffKind.ADD
        line.startsWith("-") -> DiffKind.DELETE
        line.startsWith("@@") -> DiffKind.HUNK
        else -> DiffKind.CONTEXT
    }
    DiffLine(line, kind)
}

val MIRRORS = listOf(
    "direct" to "直连 GitHub",
    "ghproxy_net" to "ghproxy.net 镜像",
    "ghproxy_com" to "ghproxy.com 镜像",
    "custom" to "自定义镜像前缀"
)

/** 下载文件 / Release 资源的镜像加速。 */
fun mirrorUrl(raw: String, s: AppSettings): String = when (s.mirrorId) {
    "ghproxy_net" -> "https://ghproxy.net/$raw"
    "ghproxy_com" -> "https://ghproxy.com/$raw"
    "custom" -> if (s.mirrorCustom.isBlank()) raw else "${s.mirrorCustom.trimEnd('/')}/$raw"
    else -> raw
}

/** 通过系统浏览器/下载管理器打开镜像加速后的下载地址。 */
fun downloadWithMirror(ctx: android.content.Context, s: AppSettings, raw: String) {
    val url = mirrorUrl(raw, s)
    runCatching {
        ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, url.toUri()))
    }
}
