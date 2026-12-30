package io.github.miyukiru.octonya.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.theme.DiffHunkStyle
import io.github.miyukiru.octonya.theme.DiffInlineStyle
import io.github.miyukiru.octonya.theme.DiffPalette
import io.github.miyukiru.octonya.theme.DiffStyle
import io.github.miyukiru.octonya.theme.markerColor
import io.github.miyukiru.octonya.theme.palette
import io.github.miyukiru.octonya.util.CodeFont

/**
 * 差异视图样式预览：紧跟设置项显示，不另开页面。
 * 用当前 DiffPalette 画一小段表头 / hunk / 删除 / 新增行，
 * 胶囊、纯文本、行内背景/下划线、@@ 三档颜色都会实时体现。
 */
@Composable
fun DiffPreviewPanel(style: DiffStyle, modifier: Modifier = Modifier) {
    val p: DiffPalette = style.palette()
    val marker = p.markerColor(style)
    val hunkText = buildAnnotatedString {
        if (style.hunkStyle == DiffHunkStyle.PILL) {
            withStyle(SpanStyle(color = marker, background = marker.copy(alpha = 0.16f))) { append("@@ ") }
            withStyle(SpanStyle(color = p.textDelSign,
                background = p.textDelSign.copy(alpha = 0.14f))) { append("-4,3 ") }
            withStyle(SpanStyle(color = p.textAddSign,
                background = p.textAddSign.copy(alpha = 0.14f))) { append("+4,3 ") }
            withStyle(SpanStyle(color = marker, background = marker.copy(alpha = 0.16f))) { append("@@") }
        } else {
            withStyle(SpanStyle(color = marker)) { append("@@ ") }
            withStyle(SpanStyle(color = p.textDelSign)) { append("-4,3 ") }
            withStyle(SpanStyle(color = p.textAddSign)) { append("+4,3 ") }
            withStyle(SpanStyle(color = marker)) { append("@@") }
        }
        withStyle(SpanStyle(color = p.textHunk.copy(alpha = 0.85f))) { append("  fun subtotal()") }
    }
    val delText = buildAnnotatedString {
        append("    units = max(")
        if (style.inlineStyle == DiffInlineStyle.BG)
            withStyle(SpanStyle(color = p.textDelSign,
                background = p.textDelSign.copy(alpha = 0.32f))) { append("1") }
        else append("1")
        append(", item.quantity)")
    }
    val addText = buildAnnotatedString {
        append("    units = max(")
        if (style.inlineStyle == DiffInlineStyle.BG)
            withStyle(SpanStyle(color = p.textAddSign,
                background = p.textAddSign.copy(alpha = 0.30f))) { append("0") }
        else append("0")
        append(", item.quantity)")
    }
    Column(modifier.fillMaxWidth().background(p.bgContainer)
        .padding(vertical = 4.dp)) {
        // 表头
        Row(Modifier.fillMaxWidth().height(24.dp).background(p.bgThead),
            verticalAlignment = Alignment.CenterVertically) {
            Text("Line", fontFamily = CodeFont, style = MaterialTheme.typography.labelSmall,
                color = p.textThead, modifier = Modifier.width(48.dp).padding(start = 8.dp))
            Text("±", fontFamily = CodeFont, style = MaterialTheme.typography.labelSmall,
                color = p.textThead, modifier = Modifier.width(28.dp))
            Text("Content", fontFamily = CodeFont, style = MaterialTheme.typography.labelSmall,
                color = p.textThead)
        }
        // hunk header
        Row(Modifier.fillMaxWidth().height(24.dp).background(p.bgHunk),
            verticalAlignment = Alignment.CenterVertically) {
            Text(hunkText, fontFamily = CodeFont, style = MaterialTheme.typography.labelSmall,
                maxLines = 1, modifier = Modifier.padding(start = 12.dp))
        }
        DiffPreviewLine(p, "4", "", buildAnnotatedString { append("fun total(items):") },
            p.bgContainer, p.textCode, p.textLineNum, p.textLineNum, p.borderRow)
        DiffPreviewLine(p, "12", "−", delText, p.bgDel, p.textDelCode,
            p.textDelNum, p.textDelSign, p.borderDel)
        DiffPreviewLine(p, "12", "+", addText, p.bgAdd, p.textAddCode,
            p.textAddNum, p.textAddSign, p.borderAdd)
    }
}

@Composable
private fun DiffPreviewLine(p: DiffPalette, num: String, sign: String,
                            text: androidx.compose.ui.text.AnnotatedString,
                            bg: androidx.compose.ui.graphics.Color,
                            fg: androidx.compose.ui.graphics.Color,
                            numColor: androidx.compose.ui.graphics.Color,
                            signColor: androidx.compose.ui.graphics.Color,
                            border: androidx.compose.ui.graphics.Color) {
    Row(Modifier.fillMaxWidth().height(24.dp).background(bg),
        verticalAlignment = Alignment.CenterVertically) {
        Text(num, fontFamily = CodeFont, style = MaterialTheme.typography.labelSmall,
            color = numColor, modifier = Modifier.width(48.dp).padding(end = 8.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.End)
        Text(sign, fontFamily = CodeFont, style = MaterialTheme.typography.labelSmall,
            color = signColor, modifier = Modifier.width(28.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Text(text, fontFamily = CodeFont, style = MaterialTheme.typography.labelSmall,
            color = fg, maxLines = 1, modifier = Modifier.padding(start = 6.dp))
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(border))
}
