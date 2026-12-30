package io.github.miyukiru.octonya.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.ui.components.M3EIcon
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3EIconSize
import io.github.miyukiru.octonya.theme.DiffPalette
import io.github.miyukiru.octonya.util.CodeFont

/** 编辑器里的一行：行号槽文字、正文、整行底色、正文色。 */
data class IdeLine(
    val gutter: String,
    val text: AnnotatedString,
    val background: Color = Color.Transparent,
    val color: Color = Color.Transparent,
    // HTML 风格 diff 专用（diffPalette 非空时生效）：符号列、行号/符号/分隔线配色、整行跨列
    val sign: String = "",
    val signColor: Color = Color.Transparent,
    val numColor: Color = Color.Transparent,
    val borderColor: Color = Color.Transparent,
    val fullSpan: Boolean = false,
    /** HTML 参考的嵌套表格 / CSV 行：结构化单元格，不再把竖线当普通文本染色。 */
    val table: DiffTable? = null
)

/** 一整行表格：行号、± 符号与等宽单元格；表头/边框/修改态由 DiffPalette 提供。 */
data class DiffTable(
    val num: String = "",
    val sign: String = "",
    val cells: List<String>,
    val header: Boolean = false,
    val border: Color = Color.Transparent,
    val cellBorder: Color = Color.Transparent,
    val headerBg: Color = Color.Transparent,
    val headerFg: Color = Color.Transparent,
    val textColor: Color = Color.Transparent,
    val numColor: Color = Color.Transparent,
    val signColor: Color = Color.Transparent,
    /** CSV 单元格级差异：哪些列被改过，以及旧值（用于 old → new 展示） */
    val modified: Set<Int> = emptySet(),
    val oldValues: Map<Int, String> = emptyMap(),
    /** 整块表格统一列宽：同一列在所有行里宽度一致，才是一张完整的表格。 */
    val columnWidths: List<androidx.compose.ui.unit.Dp> = emptyList()
)

/**
 * IDE 风格全屏编辑器：标签栏 → 行号槽 + 代码区 → 状态栏。
 * 行号与代码行同处一个 Row，天然对齐；整体横向滚动，纵向滚动独立。
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun IdeEditor(
    fileName: String,
    lines: List<IdeLine>,
    modifier: Modifier = Modifier,
    subtitle: String = "",
    language: String = "",
    statusRight: String = "",
    editorBg: Color,
    gutterColor: Color,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    diffPalette: DiffPalette? = null,
    tabsRow: @Composable (() -> Unit)? = null,
    wordWrap: Boolean = false,
    onToggleWrap: (() -> Unit)? = null
) {
    val hScroll = rememberScrollState()
    val vScroll = rememberScrollState()
    // 文本缩放：双指捏合或顶部按钮，范围 70%~220%；状态栏实时显示比例
    var fontScale by remember { mutableStateOf(1f) }
    val baseSize = MaterialTheme.typography.labelMedium.fontSize
    val lineHeight = (22.dp * fontScale).coerceAtLeast(18.dp)
    val pinch = Modifier.pointerInput(Unit) {
        awaitEachGesture {
            var prev = 0f
            do {
                val e = awaitPointerEvent(PointerEventPass.Initial)
                val down = e.changes.filter { it.pressed }
                if (down.size >= 2) {
                    val a = down[0].position; val b = down[1].position
                    val d = kotlin.math.hypot(
                        (a.x - b.x).toDouble(), (a.y - b.y).toDouble()).toFloat()
                    if (prev > 0f && d > 0f) fontScale = (fontScale * d / prev).coerceIn(0.7f, 2.2f)
                    prev = d
                    // 只在多指时消费，单指滚动交还给 verticalScroll / horizontalScroll
                    e.changes.forEach { it.consume() }
                } else prev = 0f
            } while (down.any { it.pressed })
        }
    }
    Column(modifier.fillMaxSize().background(editorBg)) {
        // ── 标签栏 ──
        Row(Modifier.fillMaxWidth().height(44.dp)
            .background(diffPalette?.btnBg ?: MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f))
            .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            ShellIconButton(M3EIconGlyph.ARROW_BACK, onClick = onBack)
            Spacer8()
            Surface(shape = MaterialTheme.shapes.extraSmall,
                color = editorBg.copy(alpha = 0.85f),
                modifier = Modifier.height(32.dp).widthIn(max = 260.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp)) {
                    M3EIcon(M3EIconGlyph.CODE, size = M3EIconSize.INLINE,
                        tint = MaterialTheme.colorScheme.primary)
                    Spacer8()
                    Text(fileName, fontFamily = CodeFont,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1, color = MaterialTheme.colorScheme.onSurface)
                    Spacer8()
                    Box(Modifier.size(5.dp).background(MaterialTheme.colorScheme.primary,
                        androidx.compose.foundation.shape.CircleShape))
                }
            }
            Spacer(Modifier.weight(1f))
            ShellIconButton(M3EIconGlyph.TUNE,
                onClick = { fontScale = 1f },
                tint = MaterialTheme.colorScheme.onSurface)
            if (onToggleWrap != null) ShellIconButton(M3EIconGlyph.DESCRIPTION,
                onClick = onToggleWrap,
                tint = if (wordWrap) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface)
            actions()
        }
        // 副标题（路径 / 变更统计）
        if (subtitle.isNotBlank()) {
            Text(subtitle, fontFamily = CodeFont,
                style = MaterialTheme.typography.labelSmall,
                color = gutterColor, maxLines = 1,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 5.dp)
                    .background(editorBg))
        }
        tabsRow?.invoke()
        // ── 代码区 ──
        // 自动换行时不再套横向滚动，行内 Text 才有有限宽度可折行。
        val scroll = Modifier.verticalScroll(vScroll)
            .then(if (wordWrap) Modifier else Modifier.horizontalScroll(hScroll))
        Column(Modifier.weight(1f).fillMaxWidth().then(scroll).then(pinch)) {
            // 表头 Line / ± / Content 已按用户要求移除
            lines.forEach { line ->
                val flexible = wordWrap || line.table != null
                Row(Modifier.fillMaxWidth()
                    .then(if (flexible) Modifier.heightIn(min = lineHeight) else Modifier.height(lineHeight))
                    .background(line.background)
                    .drawBehind {
                        if (diffPalette != null && line.borderColor != Color.Transparent)
                            drawLine(line.borderColor,
                                androidx.compose.ui.geometry.Offset(0f, size.height - 1f),
                                androidx.compose.ui.geometry.Offset(size.width, size.height - 1f),
                                strokeWidth = 1f)
                    },
                    verticalAlignment = Alignment.CenterVertically) {
                    if (diffPalette != null && line.table != null) {
                        DiffTableRow(line.table, baseSize, fontScale, lineHeight, wordWrap)
                    } else if (diffPalette != null && line.fullSpan) {
                        // hunk header 跨三列，背景用自己的 bgHunk
                        Text(text = line.text, fontFamily = CodeFont,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = baseSize * fontScale),
                            color = if (line.color == Color.Transparent)
                                diffPalette.textHunk else line.color,
                            maxLines = if (wordWrap) Int.MAX_VALUE else 1,
                            softWrap = wordWrap,
                            modifier = Modifier.padding(start = 12.dp, end = 24.dp)
                                .then(if (wordWrap) Modifier.weight(1f) else Modifier))
                    } else {
                        Text(line.gutter, fontFamily = CodeFont,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = baseSize * 0.85f),
                            color = if (diffPalette != null && line.numColor != Color.Transparent)
                                line.numColor else gutterColor,
                            textAlign = TextAlign.End, maxLines = 1,
                            modifier = Modifier.width(if (diffPalette != null) 48.dp else 52.dp)
                                .padding(end = if (diffPalette != null) 8.dp else 10.dp))
                        if (diffPalette != null) {
                            Text(line.sign, fontFamily = CodeFont,
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = baseSize * 0.9f),
                                color = if (line.signColor != Color.Transparent) line.signColor
                                    else diffPalette.textLineNum,
                                textAlign = TextAlign.Center, maxLines = 1,
                                modifier = Modifier.width(28.dp))
                        } else Box(Modifier.width(1.dp).height(lineHeight)
                            .background(gutterColor.copy(alpha = 0.18f)))
                        Text(text = line.text, fontFamily = CodeFont,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = baseSize * fontScale),
                            color = if (line.color == Color.Transparent)
                                (diffPalette?.textCode ?: MaterialTheme.colorScheme.onSurface)
                            else line.color,
                            maxLines = if (wordWrap) Int.MAX_VALUE else 1,
                            softWrap = wordWrap,
                            modifier = Modifier.padding(start = if (diffPalette != null) 6.dp else 12.dp,
                                end = 24.dp)
                                .then(if (wordWrap) Modifier.weight(1f) else Modifier))
                    }
                }
            }
        }
        // ── 状态栏 ──
        Row(Modifier.fillMaxWidth().height(28.dp)
            .background(diffPalette?.bgThead ?: MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
            .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatusChip(language.ifBlank { "TEXT" })
            StatusChip("${lines.size} 行")
            StatusChip("UTF-8")
            StatusChip("${(fontScale * 100).toInt()}%")
            Spacer(Modifier.weight(1f))
            Text(statusRight, style = MaterialTheme.typography.labelSmall,
                fontFamily = CodeFont, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        }
    }
}

@Composable
private fun StatusChip(text: String) {
    Text(text, style = MaterialTheme.typography.labelSmall, fontFamily = CodeFont,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
}

@Composable
private fun Spacer8() = androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))


/** 结构化表格行：行号槽 + ± 槽 + 单元格（1px 边框、表头铺底、修改态高亮）。 */
@Composable
private fun DiffTableRow(t: DiffTable, baseSize: androidx.compose.ui.unit.TextUnit,
                         fontScale: Float, lineHeight: androidx.compose.ui.unit.Dp,
                         wrap: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(t.num, fontFamily = CodeFont,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = baseSize * 0.85f),
            color = t.numColor, textAlign = TextAlign.End, maxLines = 1,
            modifier = Modifier.width(48.dp).padding(end = 8.dp))
        Text(t.sign, fontFamily = CodeFont,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = baseSize * 0.9f),
            color = t.signColor, textAlign = TextAlign.Center, maxLines = 1,
            modifier = Modifier.width(28.dp))
        Row(Modifier.padding(start = 6.dp, end = 24.dp),
            verticalAlignment = Alignment.CenterVertically) {
            t.cells.forEachIndexed { i, cell ->
                val changed = i in t.modified
                val bg = when {
                    t.header -> t.headerBg
                    changed -> t.cellBorder.copy(alpha = 0.16f)
                    else -> Color.Transparent
                }
                // 同一块表格里所有行共用列宽，超长内容在单元格内换行而不是拉宽整列
                val w = t.columnWidths.getOrNull(i)
                val cellW = if (w != null) Modifier.width(w * fontScale)
                    else Modifier.widthIn(min = 76.dp)
                Box(cellW.heightIn(min = lineHeight - 4.dp)
                    .background(bg)
                    .then(if (changed) Modifier.background(
                        t.cellBorder.copy(alpha = 0.24f)) else Modifier)
                    .drawBehind {
                        val c = if (t.header) t.border else t.cellBorder
                        drawLine(c, androidx.compose.ui.geometry.Offset(0f, 0f),
                            androidx.compose.ui.geometry.Offset(size.width, 0f), 1f)
                        drawLine(c, androidx.compose.ui.geometry.Offset(0f, size.height - 1f),
                            androidx.compose.ui.geometry.Offset(size.width, size.height - 1f), 1f)
                        drawLine(c, androidx.compose.ui.geometry.Offset(size.width - 1f, 0f),
                            androidx.compose.ui.geometry.Offset(size.width - 1f, size.height), 1f)
                    }
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                    contentAlignment = Alignment.CenterStart) {
                    if (changed && t.oldValues.containsKey(i)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(t.oldValues[i].orEmpty(), fontFamily = CodeFont,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = baseSize * fontScale * 0.85f),
                                color = t.cellBorder,
                                textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough,
                                maxLines = if (wrap) Int.MAX_VALUE else 1,
                                softWrap = wrap)
                            Text(" → ", fontFamily = CodeFont,
                                style = MaterialTheme.typography.labelSmall,
                                color = t.numColor)
                            Text(cell, fontFamily = CodeFont,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = baseSize * fontScale),
                                color = t.textColor,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.W600,
                                maxLines = if (wrap) Int.MAX_VALUE else 1,
                                softWrap = wrap)
                        }
                    } else Text(cell, fontFamily = CodeFont,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = baseSize * fontScale),
                        color = if (t.header) t.headerFg else t.textColor,
                        fontWeight = if (t.header) androidx.compose.ui.text.font.FontWeight.W600
                            else androidx.compose.ui.text.font.FontWeight.Normal,
                        maxLines = if (wrap) Int.MAX_VALUE else 1, softWrap = wrap)
                }
            }
        }
    }
}
