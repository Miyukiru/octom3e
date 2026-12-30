package io.github.miyukiru.octonya.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.theme.DiffPalette
import io.github.miyukiru.octonya.theme.DiffStyle
import io.github.miyukiru.octonya.theme.palette
import io.github.miyukiru.octonya.ui.components.M3EIcon
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3EIconSize
import io.github.miyukiru.octonya.ui.shell.DiffTable
import io.github.miyukiru.octonya.ui.shell.IdeLine
import io.github.miyukiru.octonya.ui.shell.ShellIconButton
import io.github.miyukiru.octonya.util.CodeFont
import io.github.miyukiru.octonya.util.DiffKind
import io.github.miyukiru.octonya.util.parseDiffLines

/**
 * diff-view.html 的表格能力：
 * 1) 代码 diff 内嵌 Markdown/HTML 表格（.nested-table）：结构化单元格 + 1px 边框 + 表头铺底；
 * 2) CSV / 表格数据 diff（.csv-diff-table）：行级 removed/added/modified + 单元格级 modified。
 * 修掉旧版把 "|" 当普通文本染色、split("|") 产生首尾空段、列不对齐的 bug。
 */

/** `| a | b |`、`a | b`（无首尾竖线）或 `a,b,c` 形式的表格数据行。 */
fun isTableLine(raw: String, csvLike: Boolean = false): Boolean {
    val s = raw.trimStart().removePrefix("+").removePrefix("-").trim()
    if (csvLike) return s.contains(',') || s.contains('\t')
    // 不再要求首尾都有竖线：README 里大量表格写成 `名称 | 说明`，
    // 旧判定把它们当普通文本，竖线只是被染成列边界色，看起来一长一短不像表格。
    if (s.contains("||") || !s.contains('|')) return false
    return s.split('|').size >= 2
}

fun isTableSeparator(raw: String): Boolean {
    val s = raw.trimStart().removePrefix("+").removePrefix("-").trim()
    if (!s.contains('|')) return false
    val parts = s.trim('|').split('|').filter { it.isNotBlank() }
    return parts.size >= 2 && parts.all { it.trim().matches(Regex(""":?-{2,}:?""")) }
}

/** 统一按 Markdown 竖线或 CSV 逗号切列，去掉首尾空段并 trim。 */
fun splitCells(raw: String, csvLike: Boolean = false): List<String> {
    val s = raw.trimStart().removePrefix("+").removePrefix("-").trim()
    val parts = if (csvLike) {
        s.split(if (s.contains('\t')) '\t' else ',')
    } else s.trim('|').split('|')
    return parts.map { it.trim() }
}

/** 把连续表格行转成结构化 IdeLine；返回 null 表示该行不是表格（走普通文本逻辑）。 */
fun tableLine(
    dl: io.github.miyukiru.octonya.util.DiffLine, p: DiffPalette,
    rowNum: String, header: Boolean = false, csvLike: Boolean = false,
    columnWidths: List<androidx.compose.ui.unit.Dp> = emptyList()
): IdeLine? {
    if (!isTableLine(dl.text, csvLike)) return null
    val cells = splitCells(dl.text, csvLike)
    val (bg, border, numColor, signColor, fg) = when (dl.kind) {
        DiffKind.ADD -> listOf(p.bgAdd, p.borderAdd, p.textAddNum, p.textAddSign, p.textAddCode)
        DiffKind.DELETE -> listOf(p.bgDel, p.borderDel, p.textDelNum, p.textDelSign, p.textDelCode)
        else -> listOf(p.bgContainer, p.borderContainer, p.textLineNum, p.textLineNum, p.textCode)
    }
    return IdeLine(
        gutter = "", text = androidx.compose.ui.text.AnnotatedString(""),
        background = bg, color = fg,
        borderColor = p.borderRow,
        table = DiffTable(
            num = rowNum,
            sign = when (dl.kind) { DiffKind.ADD -> "+"; DiffKind.DELETE -> "−"; else -> "" },
            cells = cells, header = header,
            border = p.borderContainer, cellBorder = border,
            headerBg = p.bgThead, headerFg = p.textThead,
            textColor = fg, numColor = numColor, signColor = signColor,
            columnWidths = columnWidths))
}

/** 是否需要显示 CSV 面板：文件是表格类，或 patch 里出现 CSV 数据行。 */
fun hasCsvContent(fileName: String?, patch: String?): Boolean {
    val ext = fileName?.substringAfterLast('.', "")?.lowercase().orEmpty()
    if (ext == "csv" || ext == "tsv") return true
    val body = patch.orEmpty()
    val candidates = body.lines().filter { it.startsWith("+") || it.startsWith("-") }
        .map { it.removePrefix("+").removePrefix("-") }
    val comma = candidates.count { it.contains(',') }
    return comma >= 2 && candidates.size >= 2
}

// ─────────────────────────────────────────────────────────────
// CSV 行级 + 单元格级 Diff
// ─────────────────────────────────────────────────────────────

private data class CsvRow(
    val num: String, val sign: String, val cells: List<String>,
    val kind: Kind, val modified: Set<Int> = emptySet(),
    val oldValues: Map<Int, String> = emptyMap()
) {
    enum class Kind { HEAD, CONTEXT, REMOVED, ADDED, MODIFIED }
}

private fun parseCsvRows(patch: String): List<CsvRow> {
    val parsed = parseDiffLines(patch)
    val olds = linkedMapOf<String, List<String>>()
    val news = linkedMapOf<String, List<String>>()
    var head: List<String>? = null
    parsed.forEach { dl ->
        val body = dl.text.removePrefix("+").removePrefix("-")
        if (!isTableLine(body, true) || body.contains('|')) return@forEach
        val cells = splitCells(body, true)
        val key = cells.firstOrNull().orEmpty()
        when (dl.kind) {
            DiffKind.DELETE -> olds[key] = cells
            DiffKind.ADD -> news[key] = cells
            DiffKind.CONTEXT -> if (head == null) head = cells
            else -> Unit
        }
    }
    if (olds.isEmpty() && news.isEmpty()) return emptyList()
    val columns = head ?: (olds.values.firstOrNull() ?: news.values.firstOrNull())
        ?.indices?.map { "Col ${it + 1}" } ?: return emptyList()
    val out = mutableListOf<CsvRow>()
    out += CsvRow("", "", columns, CsvRow.Kind.HEAD)
    var n = 1
    // 先按 old 顺序输出被删/被改，再按 new 顺序补新增
    olds.forEach { (key, old) ->
        val new = news[key]
        if (new == null) out += CsvRow((n++).toString(), "−", old, CsvRow.Kind.REMOVED)
        else {
            val mod = mutableSetOf<Int>()
            val oldVals = mutableMapOf<Int, String>()
            for (i in 0 until maxOf(old.size, new.size)) {
                val a = old.getOrNull(i).orEmpty(); val b = new.getOrNull(i).orEmpty()
                if (a != b) { mod += i; oldVals[i] = a }
            }
            out += CsvRow((n++).toString(), if (mod.isEmpty()) "" else "±",
                new, if (mod.isEmpty()) CsvRow.Kind.CONTEXT else CsvRow.Kind.MODIFIED,
                mod, oldVals)
        }
    }
    news.keys.filterNot { olds.containsKey(it) }.forEach { key ->
        out += CsvRow((n++).toString(), "+", news[key]!!, CsvRow.Kind.ADDED)
    }
    return out
}

/** 全屏 CSV 面板：对应 HTML 的 tabCsv / .csv-diff-container。 */
@Composable
fun CsvDiffPanel(
    fileName: String, patch: String, style: DiffStyle,
    editorBg: Color, onBack: () -> Unit
) {
    val p = style.palette()
    val rows = parseCsvRows(patch)
    Column(Modifier.fillMaxSize().background(editorBg)) {
        Row(Modifier.fillMaxWidth().height(44.dp).background(p.btnBg)
            .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            ShellIconButton(M3EIconGlyph.ARROW_BACK, onClick = onBack,
                tint = p.btnText)
            M3EIcon(M3EIconGlyph.GRID_VIEW, size = M3EIconSize.INLINE, tint = p.accent)
            Text(fileName, fontFamily = CodeFont,
                style = MaterialTheme.typography.labelMedium,
                color = p.btnText, maxLines = 1,
                modifier = Modifier.padding(start = 8.dp))
        }
        // 图例
        Row(Modifier.fillMaxWidth().background(p.bgThead)
            .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("$fileName · 行级 + 单元格级 Diff",
                style = MaterialTheme.typography.labelSmall, color = p.textThead,
                modifier = Modifier.weight(1f))
            LegendDot("删除", p.textDelSign)
            LegendDot("新增", p.textAddSign)
            LegendDot("修改", p.synDec)
        }
        Column(Modifier.weight(1f).fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .horizontalScroll(rememberScrollState())) {
            if (rows.isEmpty()) {
                Text("此文件没有可解析的 CSV / 表格数据差异",
                    style = MaterialTheme.typography.bodySmall, color = p.textLineNum,
                    modifier = Modifier.padding(16.dp))
            } else rows.forEach { r ->
                val bg = when (r.kind) {
                    CsvRow.Kind.HEAD -> p.bgThead
                    CsvRow.Kind.REMOVED -> p.bgDel
                    CsvRow.Kind.ADDED -> p.bgAdd
                    else -> p.bgContainer
                }
                val fg = when (r.kind) {
                    CsvRow.Kind.REMOVED -> p.textDelCode
                    CsvRow.Kind.ADDED -> p.textAddCode
                    CsvRow.Kind.HEAD -> p.textThead
                    else -> p.textCode
                }
                val signColor = when (r.kind) {
                    CsvRow.Kind.REMOVED -> p.textDelSign
                    CsvRow.Kind.ADDED -> p.textAddSign
                    CsvRow.Kind.MODIFIED -> p.synDec
                    else -> p.textLineNum
                }
                Row(Modifier.height(30.dp).background(bg),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(r.num, fontFamily = CodeFont,
                        style = MaterialTheme.typography.labelSmall, color = p.textLineNum,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(48.dp).padding(end = 8.dp))
                    Text(r.sign, fontFamily = CodeFont,
                        style = MaterialTheme.typography.labelMedium, color = signColor,
                        fontWeight = FontWeight.W700, textAlign = TextAlign.Center,
                        modifier = Modifier.width(28.dp))
                    r.cells.forEachIndexed { i, cell ->
                        val changed = i in r.modified
                        Box(Modifier.widthIn(min = 92.dp).height(28.dp)
                            .background(if (changed) p.synDec.copy(alpha = 0.16f)
                                else Color.Transparent)
                            .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.CenterStart) {
                            if (changed && r.oldValues.containsKey(i)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(r.oldValues[i].orEmpty(), fontFamily = CodeFont,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = p.textDelSign,
                                        textDecoration = TextDecoration.LineThrough)
                                    Text(" → ", style = MaterialTheme.typography.labelSmall,
                                        color = p.textLineNum)
                                    Text(cell, fontFamily = CodeFont,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = p.textAddSign, fontWeight = FontWeight.W600)
                                }
                            } else Text(cell, fontFamily = CodeFont,
                                style = MaterialTheme.typography.labelMedium,
                                color = fg,
                                fontWeight = if (r.kind == CsvRow.Kind.HEAD)
                                    FontWeight.W600 else FontWeight.Normal,
                                maxLines = 1, softWrap = false)
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(p.borderRow))
            }
        }
        Row(Modifier.fillMaxWidth().height(28.dp).background(p.bgThead)
            .padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("CSV", fontFamily = CodeFont,
                style = MaterialTheme.typography.labelSmall, color = p.textThead)
            Text("   ·   ${rows.size} 行   ·   UTF-8", fontFamily = CodeFont,
                style = MaterialTheme.typography.labelSmall, color = p.textThead)
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).background(color, CircleShape))
        Text(" $label", style = MaterialTheme.typography.labelSmall, color = color)
    }
}

/** 视图切换标签：对应 HTML 的 tabCode / tabCsv。 */
@Composable
fun DiffViewTabs(current: Int, onChange: (Int) -> Unit, p: DiffPalette) {
    val tabs = listOf("代码 Diff" to M3EIconGlyph.CODE,
        "CSV 单元格级 Diff" to M3EIconGlyph.GRID_VIEW)
    Row(Modifier.fillMaxWidth().background(p.btnBg)
        .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        tabs.forEachIndexed { i, (label, glyph) ->
            val on = current == i
            Surface(onClick = { onChange(i) }, shape = MaterialTheme.shapes.small,
                color = if (on) p.accent.copy(alpha = 0.16f) else Color.Transparent,
                modifier = Modifier.height(32.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp)) {
                    M3EIcon(glyph, size = M3EIconSize.INLINE,
                        tint = if (on) p.accent else p.textLineNum)
                    Text(" $label", style = MaterialTheme.typography.labelMedium,
                        color = if (on) p.accent else p.btnText)
                }
            }
        }
    }
}
