package io.github.miyukiru.octonya.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * 参考 diff-view.html（13 主题 + 深浅两套 + 可切换样式）的 CSS 变量直译。
 * 33 个变量与 HTML 中 --xxx 一一对应，方便逐项对照；颜色均为 #RRGGBB。
 */
data class DiffPalette(
    val bgPage: Color,
    val bgContainer: Color,
    val borderContainer: Color,
    val bgThead: Color,
    val textThead: Color,
    val bgHunk: Color,
    val textHunk: Color,
    val borderRow: Color,
    val textLineNum: Color,
    val textCode: Color,
    val bgDel: Color,
    val borderDel: Color,
    val textDelNum: Color,
    val textDelSign: Color,
    val textDelCode: Color,
    val bgAdd: Color,
    val borderAdd: Color,
    val textAddNum: Color,
    val textAddSign: Color,
    val textAddCode: Color,
    val synKw: Color,
    val synDec: Color,
    val synCls: Color,
    val synFn: Color,
    val synVar: Color,
    val synType: Color,
    val synNum: Color,
    val synPunc: Color,
    val btnBg: Color,
    val btnBorder: Color,
    val btnText: Color,
    val accent: Color,
    val hunkMarker: Color
)

private fun String.c(): Color = Color(("FF" + removePrefix("#")).toLong(16).toInt())
private fun pal(vararg c: String) = DiffPalette(
    bgPage = c[0].c(),
    bgContainer = c[1].c(),
    borderContainer = c[2].c(),
    bgThead = c[3].c(),
    textThead = c[4].c(),
    bgHunk = c[5].c(),
    textHunk = c[6].c(),
    borderRow = c[7].c(),
    textLineNum = c[8].c(),
    textCode = c[9].c(),
    bgDel = c[10].c(),
    borderDel = c[11].c(),
    textDelNum = c[12].c(),
    textDelSign = c[13].c(),
    textDelCode = c[14].c(),
    bgAdd = c[15].c(),
    borderAdd = c[16].c(),
    textAddNum = c[17].c(),
    textAddSign = c[18].c(),
    textAddCode = c[19].c(),
    synKw = c[20].c(),
    synDec = c[21].c(),
    synCls = c[22].c(),
    synFn = c[23].c(),
    synVar = c[24].c(),
    synType = c[25].c(),
    synNum = c[26].c(),
    synPunc = c[27].c(),
    btnBg = c[28].c(),
    btnBorder = c[29].c(),
    btnText = c[30].c(),
    accent = c[31].c(),
    hunkMarker = c[32].c())

/** Hunk 头样式：胶囊（跟随 currentColor 的微染背景） / 纯文本。 */
enum class DiffHunkStyle(val id: String, val label: String) {
    PILL("pill", "胶囊"), PLAIN("plain", "纯文本");
    companion object { fun of(id: String) = entries.firstOrNull { it.id == id } ?: PILL }
}

/** 行内字符级差异：背景色块 / 纯文字下划线。 */
enum class DiffInlineStyle(val id: String, val label: String) {
    BG("bg", "背景"), PLAIN("plain", "纯文字");
    companion object { fun of(id: String) = entries.firstOrNull { it.id == id } ?: BG }
}

/** @@ 标记颜色来源：专用色 / 强调色 / 关键字色。 */
enum class DiffHunkColor(val id: String, val label: String) {
    SEMANTIC("semantic", "专用色"), ACCENT("accent", "强调色"), KEYWORD("keyword", "关键字色");
    companion object { fun of(id: String) = entries.firstOrNull { it.id == id } ?: SEMANTIC }
}

data class DiffStyle(
    val themeId: String = "default",
    val hunkStyle: DiffHunkStyle = DiffHunkStyle.PILL,
    val inlineStyle: DiffInlineStyle = DiffInlineStyle.BG,
    val hunkColor: DiffHunkColor = DiffHunkColor.SEMANTIC,
    /** false：@@ 行不加整行底色与胶囊阴影，纯文字显示（用户可自行开启）。 */
    val hunkShade: Boolean = false,
    val light: Boolean = false
) {
    /** "classic" 表示沿用原来的语法色板方案（LocalSyntaxPalette），不套 HTML 主题。 */
    val isClassic: Boolean get() = themeId == "classic"
}

val LocalDiffStyle = compositionLocalOf { DiffStyle() }

enum class DiffThemePreset(val id: String, val label: String) {
    DEFAULT("default", "Default（默认）"),
    CATPPUCCIN("catppuccin", "Catppuccin"),
    DRACULA("dracula", "Dracula"),
    TOKYO_NIGHT("tokyo-night", "Tokyo Night"),
    GITHUB("github", "GitHub Theme"),
    NORD("nord", "Nord"),
    MONOKAI_PRO("monokai-pro", "Monokai Pro"),
    ONE("one", "One Dark / One Light"),
    GRUVBOX("gruvbox", "Gruvbox"),
    ROSE_PINE("rose-pine", "Rosé Pine"),
    EVERFOREST("everforest", "Everforest"),
    SOLARIZED("solarized", "Solarized"),
    KANAGAWA("kanagawa", "Kanagawa");

    /** 深/浅调色板从 ColorTokens.kt 的集中色表读取，raw hex 不扩散到其他文件。 */
    fun dark(): DiffPalette = rawPalette(id, false)
    fun light(): DiffPalette = rawPalette(id, true)

    companion object {
        fun of(id: String) = entries.firstOrNull { it.id == id } ?: DEFAULT
        val all = entries.toList()
    }
}

private fun rawPalette(id: String, light: Boolean): DiffPalette {
    val raw = DIFF_HTML[id] ?: DIFF_HTML["default"]!!
    val c = if (light) raw.second else raw.first
    return pal(*c.toTypedArray())
}

/** 按当前样式取调色板；浅色跟随应用浅色模式，HTML 每套主题本身都有 light 变量。 */
fun DiffStyle.palette(): DiffPalette {
    val t = DiffThemePreset.of(themeId)
    return if (light) t.light() else t.dark()
}

/** @@ 标记的最终颜色，对应 HTML 的 [data-hunk-color] 三档。 */
fun DiffPalette.markerColor(style: DiffStyle): Color = when (style.hunkColor) {
    DiffHunkColor.ACCENT -> accent
    DiffHunkColor.KEYWORD -> synKw
    DiffHunkColor.SEMANTIC -> hunkMarker
}

/** 把 HTML 的 syn-* 八色映射成 highlightCode 使用的 SyntaxPalette，复用既有语法高亮器。 */
fun DiffPalette.toSyntaxPalette(): SyntaxPalette = SyntaxPalette(
    bg = bgContainer, fg = textCode, keyword = synKw, string = synNum,
    comment = textLineNum, number = synNum, type = synType,
    added = textAddSign, deleted = textDelSign)
