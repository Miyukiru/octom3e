package io.github.miyukiru.octonya.util

import org.commonmark.Extension
import org.commonmark.ext.autolink.AutolinkExtension
import org.commonmark.ext.gfm.strikethrough.StrikethroughExtension
import org.commonmark.ext.gfm.tables.TableBlock
import org.commonmark.ext.gfm.tables.TableBody
import org.commonmark.ext.gfm.tables.TableCell
import org.commonmark.ext.gfm.tables.TableHead
import org.commonmark.ext.gfm.tables.TableRow
import org.commonmark.ext.gfm.tables.TablesExtension
import org.commonmark.ext.task.list.items.TaskListItemsExtension
import org.commonmark.node.BlockQuote
import org.commonmark.node.BulletList
import org.commonmark.node.Code
import org.commonmark.node.Emphasis
import org.commonmark.node.FencedCodeBlock
import org.commonmark.node.HardLineBreak
import org.commonmark.node.Heading
import org.commonmark.node.HtmlBlock
import org.commonmark.node.HtmlInline
import org.commonmark.node.Image
import org.commonmark.node.IndentedCodeBlock
import org.commonmark.node.Link
import org.commonmark.node.ListItem
import org.commonmark.node.Node
import org.commonmark.node.OrderedList
import org.commonmark.node.Paragraph
import org.commonmark.node.SoftLineBreak
import org.commonmark.node.StrongEmphasis
import org.commonmark.node.Text
import org.commonmark.node.ThematicBreak
import org.commonmark.parser.Parser

/**
 * 方案 B 的解析层：commonmark-java 产出标准 CommonMark/GFM AST，
 * 再收敛成工程已有的 MdBlock 列表交给 Compose 原生渲染。
 * 渲染组件、主题令牌、图片查看器、代码块复制按钮全部复用，视觉风格零割裂。
 */
private val extensions: List<Extension> = listOf(
    TablesExtension.create(),
    StrikethroughExtension.create(),
    AutolinkExtension.create(),
    TaskListItemsExtension.create()
)

private val cmParser: Parser = Parser.builder().extensions(extensions).build()

private val detailsRe = Regex(
    """<details[^>]*>\s*<summary[^>]*>(.*?)</summary>(.*?)</details>""",
    setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))

/** 对外入口：先切出 <details> 折叠块，其余交给 CommonMark AST。 */
fun parseMarkdownCommonMark(src: String): List<MdBlock> {
    val out = mutableListOf<MdBlock>()
    var cursor = 0
    detailsRe.findAll(src).forEach { m ->
        val before = src.substring(cursor, m.range.first)
        if (before.isNotBlank()) out += parseAst(before)
        val summary = stripHtml(m.groupValues[1]).trim()
        val body = m.groupValues[2].trim()
        out += MdBlock.Details(summary,
            if (body.isBlank()) emptyList() else parseMarkdownCommonMark(body))
        cursor = m.range.last + 1
    }
    val tail = if (cursor < src.length) src.substring(cursor) else ""
    if (tail.isNotBlank()) out += parseAst(tail)
    return out
}

private fun parseAst(text: String): List<MdBlock> {
    val doc = runCatching { cmParser.parse(text) }
        .getOrElse { return parseMarkdown(text) } // 兜底回退，绝不让 README 空白
    val out = mutableListOf<MdBlock>()
    var n = doc.firstChild
    while (n != null) { emitBlock(n, out); n = n.next }
    return out
}

private fun emitBlock(n: Node, out: MutableList<MdBlock>) {
    when (n) {
        is Heading -> out += MdBlock.Heading(n.level, inlineText(n))
        is Paragraph -> emitParagraph(n, out)
        is FencedCodeBlock -> out += MdBlock.Code(
            n.info.orEmpty().trim().substringBefore(' '), n.literal.orEmpty().trimEnd('\n'))
        is IndentedCodeBlock -> out += MdBlock.Code("", n.literal.orEmpty().trimEnd('\n'))
        is BlockQuote -> {
            var c = n.firstChild
            while (c != null) {
                if (c is Paragraph) out += MdBlock.Quote(inlineText(c))
                else emitBlock(c, out)
                c = c.next
            }
        }
        is BulletList, is OrderedList -> emitList(n, out)
        is ThematicBreak -> out += MdBlock.Rule
        is TableBlock -> emitTable(n, out)
        is HtmlBlock -> emitHtmlBlock(n.literal.orEmpty(), out)
        else -> {
            // 扩展自定义块（如 GFM alerts）：仍逐子节点渲染，不整块吞掉
            var c = n.firstChild
            while (c != null) { emitBlock(c, out); c = c.next }
        }
    }
}

private fun emitParagraph(p: Paragraph, out: MutableList<MdBlock>) {
    val images = mutableListOf<Pair<String, String>>()
    val sb = StringBuilder()
    var c = p.firstChild
    while (c != null) {
        if (c is Image) {
            images += inlineText(c) to decodeEntities(c.destination.orEmpty())
        } else sb.append(inlineText(c))
        c = c.next
    }
    val text = sb.toString().trim()
    if (text.isNotBlank()) out += MdBlock.Paragraph(text)
    if (images.isNotEmpty()) emitImages(images, out)
}

private fun emitList(list: Node, out: MutableList<MdBlock>) {
    val ordered = list is OrderedList
    var index = if (list is OrderedList) list.startNumber else 1
    var item = list.firstChild
    while (item != null) {
        if (item is ListItem) {
            val parts = mutableListOf<String>()
            var c = item.firstChild
            while (c != null) {
                if (c is Paragraph) parts += inlineText(c) else emitBlock(c, out)
                c = c.next
            }
            out += MdBlock.ListItem(parts.joinToString(" ").trim(), ordered, index)
        }
        index++
        item = item.next
    }
}

private fun emitTable(block: TableBlock, out: MutableList<MdBlock>) {
    val header = mutableListOf<String>()
    val rows = mutableListOf<List<String>>()
    val aligns = mutableListOf<Int>()
    var head = false
    var c = block.firstChild
    while (c != null) {
        when (c) {
            is TableHead -> { head = true; collectRows(c) { cells, al ->
                if (header.isEmpty()) { header += cells; aligns += al } } }
            is TableBody -> collectRows(c) { cells, _ -> rows += cells }
            is TableRow -> {
                val (cells, al) = rowCells(c)
                if (head && header.isEmpty()) { header += cells; aligns += al } else rows += cells
            }
        }
        c = c.next
    }
    if (header.isNotEmpty() || rows.isNotEmpty()) {
        out += MdBlock.Table(header, rows, aligns)
    }
}

private fun collectRows(parent: Node, onRow: (List<String>, List<Int>) -> Unit) {
    var r = parent.firstChild
    while (r != null) {
        if (r is TableRow) { val (cells, al) = rowCells(r); onRow(cells, al) }
        r = r.next
    }
}

private fun rowCells(row: TableRow): Pair<List<String>, List<Int>> {
    val cells = mutableListOf<String>()
    val aligns = mutableListOf<Int>()
    var cell = row.firstChild
    while (cell != null) {
        if (cell is TableCell) {
            cells += inlineText(cell)
            aligns += when (cell.alignment) {
                TableCell.Alignment.CENTER -> 1
                TableCell.Alignment.RIGHT -> 2
                else -> 0
            }
        }
        cell = cell.next
    }
    return cells to aligns
}

/** HTML 块白名单：只放行折叠块、图片、分隔标记与纯文本，其余剥标签。 */
private fun emitHtmlBlock(literal: String, out: MutableList<MdBlock>) {
    if (Regex("""<divider\b""", RegexOption.IGNORE_CASE).containsMatchIn(literal)) {
        out += MdBlock.Rule
    }
    val imgs = htmlImages(literal)
    if (imgs.isNotEmpty()) emitImages(imgs, out)
    val text = stripHtml(literal).trim()
    if (text.isNotBlank()) out += MdBlock.Paragraph(text)
}

private fun emitImages(items: List<Pair<String, String>>, out: MutableList<MdBlock>) {
    val allBadge = items.all { isBadgeUrl(it.second) }
    if (items.size > 1 || allBadge) out += MdBlock.BadgeRow(items)
    else out += MdBlock.Image(items[0].first, items[0].second, false)
}

/** 把 CommonMark 行内节点还原成现有 inlineSpan 认识的行内语法串。 */
private fun inlineText(node: Node?): String = when (node) {
    null -> ""
    is Text -> node.literal.orEmpty()
    is Code -> "`${node.literal.orEmpty()}`"
    is Emphasis -> "*${inlineChildren(node)}*"
    is StrongEmphasis -> "**${inlineChildren(node)}**"
    is Link -> "[${inlineChildren(node)}](${node.destination.orEmpty()})"
    is Image -> inlineChildren(node)
    is HtmlInline -> stripHtml(node.literal.orEmpty())
    is SoftLineBreak, is HardLineBreak -> " "
    else -> inlineChildren(node)
}

private fun inlineChildren(node: Node): String {
    val sb = StringBuilder()
    var c = node.firstChild
    while (c != null) { sb.append(inlineText(c)); c = c.next }
    return sb.toString()
}
