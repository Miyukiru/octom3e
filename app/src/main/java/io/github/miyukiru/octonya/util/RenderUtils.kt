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
    data class Image(val alt: String, val url: String) : MdBlock()
}

fun parseMarkdown(src: String): List<MdBlock> {
    val out = mutableListOf<MdBlock>()
    val paragraph = mutableListOf<String>()
    fun flush() {
        if (paragraph.isNotEmpty()) {
            out += MdBlock.Paragraph(paragraph.joinToString(" "))
            paragraph.clear()
        }
    }
    var inFence = false
    var fenceLang = ""
    val code = mutableListOf<String>()
    var listIndex = 0
    for (raw in src.lines()) {
        val line = raw.trimEnd()
        if (line.trim().startsWith("```")) {
            if (inFence) {
                out += MdBlock.Code(fenceLang, code.joinToString("\n"))
                code.clear(); fenceLang = ""; inFence = false
            } else {
                flush(); listIndex = 0
                fenceLang = line.trim().removePrefix("```").trim()
                inFence = true
            }
            continue
        }
        if (inFence) { code += raw; continue }
        if (line.isBlank()) { flush(); listIndex = 0; continue }
        if (Regex("^\\s*([-*_]\\s*){3,}$").matches(line)) { flush(); out += MdBlock.Rule; continue }
        val h = Regex("^(#{1,6})\\s+(.*)$").find(line)
        if (h != null) { flush(); listIndex = 0
            out += MdBlock.Heading(h.groupValues[1].length, h.groupValues[2].trim()); continue }
        val ul = Regex("^\\s*[-*+]\\s+(.*)$").find(line)
        if (ul != null) { flush(); out += MdBlock.ListItem(ul.groupValues[1], false, 0); continue }
        val ol = Regex("^\\s*(\\d+)[.)]\\s+(.*)$").find(line)
        if (ol != null) { flush(); listIndex = ol.groupValues[1].toIntOrNull() ?: 1
            out += MdBlock.ListItem(ol.groupValues[2], true, listIndex); continue }
        val q = Regex("^\\s*>\\s?(.*)$").find(line)
        if (q != null) { flush(); listIndex = 0; out += MdBlock.Quote(q.groupValues[1]); continue }
        val img = Regex("^!\\[([^]]*)]\\(([^)]+)\\)$").find(line.trim())
        if (img != null) { flush(); out += MdBlock.Image(img.groupValues[1], img.groupValues[2]); continue }
        paragraph += line.trim()
    }
    if (inFence && code.isNotEmpty()) out += MdBlock.Code(fenceLang, code.joinToString("\n"))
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

/** diff 渲染：+ / - / @@ / 上下文，颜色全部来自 SyntaxPalette。 */
fun renderDiff(patch: String, p: SyntaxPalette): AnnotatedString = buildAnnotatedString {
    patch.lines().forEach { line ->
        val c = when {
            line.startsWith("+++") || line.startsWith("---") -> p.type
            line.startsWith("+") -> p.added
            line.startsWith("-") -> p.deleted
            line.startsWith("@@") -> p.keyword
            else -> p.fg
        }
        withStyle(SpanStyle(color = c, fontFamily = M3ECodeFamily)) { append(line) }
        append('\n')
    }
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
