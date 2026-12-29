package io.github.miyukiru.octonya.util

import androidx.core.net.toUri

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import io.github.miyukiru.octonya.data.AppSettings
import androidx.compose.ui.unit.em
import io.github.miyukiru.octonya.theme.M3ECodeFamily
import io.github.miyukiru.octonya.theme.SyntaxPalette

/** 轻量 Markdown → AnnotatedString：标题、粗体、行内代码、代码围栏、列表、链接。 */
fun renderMarkdown(src: String, fg: Color, accent: Color, codeBg: Color): AnnotatedString =
    buildAnnotatedString {
        val lines = src.lines()
        var inFence = false
        val fence = StringBuilder()
        for (line in lines) {
            if (line.trim().startsWith("```")) {
                if (inFence) {
                    withStyle(SpanStyle(fontFamily = M3ECodeFamily, background = codeBg, color = fg)) {
                        append(fence.toString()); }
                    fence.clear(); inFence = false
                } else inFence = true
                append('\n'); continue
            }
            if (inFence) { fence.append(line).append('\n'); continue }
            val h = Regex("^(#{1,4})\\s+(.*)$").find(line)
            if (h != null) {
                val size = when (h.groupValues[1].length) { 1 -> 1.6f; 2 -> 1.4f; 3 -> 1.2f; else -> 1.1f }
                withStyle(SpanStyle(fontWeight = FontWeight.W700, color = accent)) {
                    withStyle(SpanStyle(fontSize = size.em)) {
                        inlineSpan(h.groupValues[2], fg, accent, codeBg) }
                }
                append('\n'); continue
            }
            val li = Regex("^\\s*[-*]\\s+(.*)$").find(line)
            if (li != null) { append("  •  "); inlineSpan(li.groupValues[1], fg, accent, codeBg); append('\n'); continue }
            if (line.startsWith("> ")) { withStyle(SpanStyle(color = fg.copy(alpha = 0.7f))) { inlineSpan(line.drop(2), fg, accent, codeBg) }; append('\n'); continue }
            inlineSpan(line, fg, accent, codeBg); append('\n')
        }
    }

private fun AnnotatedString.Builder.inlineSpan(s: String, fg: Color, accent: Color, codeBg: Color) {
    var i = 0
    val tok = Regex("(\\*\\*[^*]+\\*\\*|`[^`]+`|\\[[^]]+\\]\\([^)]+\\))")
    tok.findAll(s).forEach { m ->
        append(s.substring(i, m.range.first))
        val t = m.value
        when {
            t.startsWith("**") -> withStyle(SpanStyle(fontWeight = FontWeight.W700)) { append(t.drop(2).dropLast(2)) }
            t.startsWith("`") -> withStyle(SpanStyle(fontFamily = M3ECodeFamily, background = codeBg)) { append(t.drop(1).dropLast(1)) }
            else -> {
                val label = t.substringAfter("[").substringBefore("]")
                val url = t.substringAfter("(").substringBefore(")")
                withStyle(SpanStyle(color = accent, fontWeight = FontWeight.W600)) { append(label) }
                append(" ($url)")
            }
        }
        i = m.range.last + 1
    }
    append(s.substring(i))
}

/** 语法高亮：4 套 SyntaxPalette 驱动，代码一律用等宽字体（JetBrains Mono）渲染。 */
fun highlightCode(code: String, p: SyntaxPalette): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(color = p.fg, fontFamily = M3ECodeFamily, background = p.bg)) {
        code.lines().forEach { line ->
            val trimmed = line.trimStart()
            when {
                trimmed.startsWith("//") || trimmed.startsWith("#") || trimmed.startsWith("/*") || trimmed.startsWith("*") ->
                    withStyle(SpanStyle(color = p.comment)) { append(line) }
                else -> {
                    var i = 0
                    val re = Regex("(\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'|\\b(?:fun|val|var|class|object|interface|enum|data|sealed|import|package|if|else|for|while|when|return|suspend|override|private|public|internal|const|typealias|in|is|as|throw|try|catch|finally|do|break|continue|struct|def|let|var|function|export|import|from|class|extends|new|public|static|void|int|string|bool|true|false|null|nil|None|True|False|async|await)\\b|\\b\\d+(?:\\.\\d+)?\\b|\\b[A-Z][A-Za-z0-9_]*\\b)")
                    re.findAll(line).forEach { m ->
                        append(line.substring(i, m.range.first))
                        val t = m.value
                        val c = when {
                            t.startsWith("\"") || t.startsWith("'") -> p.string
                            t.first().isDigit() -> p.number
                            t.first().isUpperCase() -> p.type
                            else -> p.keyword
                        }
                        withStyle(SpanStyle(color = c, fontFamily = M3ECodeFamily)) { append(t) }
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
    withStyle(SpanStyle(fontFamily = M3ECodeFamily, color = p.fg, background = p.bg)) {
        patch.lines().forEach { line ->
            val c = when {
                line.startsWith("+++") || line.startsWith("---") -> p.type
                line.startsWith("+") -> p.added
                line.startsWith("-") -> p.deleted
                line.startsWith("@@") -> p.keyword
                else -> p.fg
            }
            withStyle(SpanStyle(color = c, background = if (line.startsWith("+") && !line.startsWith("+++")) p.added.copy(alpha = 0.12f)
                else if (line.startsWith("-") && !line.startsWith("---")) p.deleted.copy(alpha = 0.12f) else p.bg)) {
                append(line)
            }
            append('\n')
        }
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
        ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,
            url.toUri()))
    }
}
