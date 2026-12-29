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

/** 从一行里抽出所有 <img> 的 (alt, src)，用于徽章行。 */
private fun htmlImages(line: String): List<Pair<String, String>> =
    Regex("""<img\b[^>]*>""", RegexOption.IGNORE_CASE).findAll(line).mapNotNull { tag ->
        val t = tag.value
        val src = Regex("""src\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE).find(t)?.groupValues?.get(1)
        val alt = Regex("""alt\s*=\s*["']([^"']*)["']""", RegexOption.IGNORE_CASE).find(t)?.groupValues?.get(1).orEmpty()
        src?.let { alt to it }
    }.toList()

/** 去掉常见的无语义 HTML 包裹标签，避免 README 里直接显示 <p align="center"> 源码。 */
private fun stripHtml(s: String): String = s
    .replace(Regex("""</?(?:p|div|span|a|center|b|i|em|strong|br|h[1-6])\b[^>]*>""", RegexOption.IGNORE_CASE), "")
    .trim()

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
    val lines = src.lines()
    var idx = 0
    while (idx < lines.size) {
        val raw = lines[idx]
        val line = raw.trimEnd()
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
        if (h != null) { flush(); out += MdBlock.Heading(h.groupValues[1].length, h.groupValues[2].trim()); idx++; continue }
        val ul = Regex("^\\s*[-*+]\\s+(.*)$").find(line)
        if (ul != null) { flush(); out += MdBlock.ListItem(ul.groupValues[1], false, 0); idx++; continue }
        val ol = Regex("^\\s*(\\d+)[.)]\\s+(.*)$").find(line)
        if (ol != null) { flush(); out += MdBlock.ListItem(ol.groupValues[2], true,
            ol.groupValues[1].toIntOrNull() ?: 1); idx++; continue }
        val q = Regex("^\\s*>\\s?(.*)$").find(line)
        if (q != null) { flush(); out += MdBlock.Quote(q.groupValues[1]); idx++; continue }
        // 链接包裹图片：[![alt](badge)](link)（GitHub README 最常见写法），
        // 之前只剥掉内层图片，残留 "](LICENSE)" 之类的方括号尾巴露在正文里。
        val linkedImgs = Regex("""\[!\[([^]]*)]\(([^)]+)\)]\([^)]+\)""").findAll(line).toList()
        if (linkedImgs.isNotEmpty()) {
            val rest = Regex("""\[!\[[^]]*]\([^)]+\)]\([^)]+\)""").replace(line, "").trim()
            val items = linkedImgs.map { it.groupValues[1] to it.groupValues[2] }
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
            val items = mdImgs.map { it.groupValues[1] to it.groupValues[2] }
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

/** 语法高亮：4 套 SyntaxPalette 驱动，代码一律用等宽字体（JetBrains Mono）渲染。 */
fun highlightCode(code: String, p: SyntaxPalette): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(color = p.fg, fontFamily = M3ECodeFamily)) {
        code.lines().forEach { line ->
            val trimmed = line.trimStart()
            when {
                trimmed.startsWith("//") || trimmed.startsWith("#") || trimmed.startsWith("/*") || trimmed.startsWith("*") ->
                    withStyle(SpanStyle(color = p.comment)) { append(line) }
                else -> {
                    var i = 0
                    val re = Regex("(\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'|\\b(?:fun|val|var|class|object|interface|enum|data|sealed|import|package|if|else|for|while|when|return|suspend|override|private|public|internal|const|typealias|in|is|as|throw|try|catch|finally|do|break|continue|struct|def|let|function|export|from|extends|new|static|void|int|string|bool|true|false|null|nil|None|True|False|async|await)\\b|\\b\\d+(?:\\.\\d+)?\\b|\\b[A-Z][A-Za-z0-9_]*\\b)")
                    re.findAll(line).forEach { m ->
                        append(line.substring(i, m.range.first))
                        val t = m.value
                        val c = when {
                            t.startsWith("\"") || t.startsWith("'") -> p.string
                            t.first().isDigit() -> p.number
                            t.first().isUpperCase() -> p.type
                            else -> p.keyword
                        }
                        withStyle(SpanStyle(color = c)) { append(t) }
                        i = m.range.last + 1
                    }
                    append(line.substring(i))
                }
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
