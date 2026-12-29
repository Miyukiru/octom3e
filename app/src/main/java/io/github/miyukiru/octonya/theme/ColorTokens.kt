package io.github.miyukiru.octonya.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** §2.1 SINGLE SOURCE OF TRUTH — 全工程唯一允许出现 Color(0xFF...) 的文件（§1.1 / §7）。 */
data class M3EColorTokens(
    val background: Color, val surface: Color, val surfaceContainer: Color,
    val primary: Color, val secondary: Color, val tertiary: Color, val error: Color,
    val onPrimary: Color, val outline: Color, val inverseSurface: Color,
    val outlineSafe: Color = outline
)

val CatppuccinMocha = M3EColorTokens(
    Color(0xFF1e1e2e), Color(0xFF181825), Color(0xFF11111b),
    Color(0xFFcba6f7), Color(0xFFb4befe), Color(0xFF94e2d5), Color(0xFFf38ba8),
    Color(0xFF11111b), Color(0xFF6c7086), Color(0xFFcdd6f4))

val Dracula = M3EColorTokens(
    Color(0xFF282a36), Color(0xFF44475a), Color(0xFF44475a).copy(alpha = 0.6f),
    Color(0xFFbd93f9), Color(0xFFff79c6), Color(0xFF8be9fd), Color(0xFFff5555),
    Color(0xFF282a36), Color(0xFF6272a4), Color(0xFFf8f8f2),
    Color(0xFFa2aad0)) // §2.2 fallback：原始 outline 仅 1.94:1，提亮后 4.01:1

val Nord = M3EColorTokens(
    Color(0xFF2e3440), Color(0xFF3b4252), Color(0xFF434c5e),
    Color(0xFF88c0d0), Color(0xFF81a1c1), Color(0xFFa3be8c), Color(0xFFbf616a),
    Color(0xFF2e3440), Color(0xFF7b88a1), Color(0xFFeceff4), Color(0xFF9aa8bf))

val TokyoNight = M3EColorTokens(
    Color(0xFF1a1b26), Color(0xFF24283b), Color(0xFF1f2335),
    Color(0xFFbb9af7), Color(0xFF7aa2f7), Color(0xFF7dcfff), Color(0xFFf7768e),
    Color(0xFF1a1b26), Color(0xFF565f89), Color(0xFFc0caf5), Color(0xFF8a91b4))

val GitHubDark = M3EColorTokens(
    Color(0xFF0d1117), Color(0xFF161b22), Color(0xFF21262d),
    Color(0xFFa371f7), Color(0xFF58a6ff), Color(0xFF3fb950), Color(0xFFf85149),
    Color(0xFF0d1117), Color(0xFF484f58), Color(0xFFe6edf3), Color(0xFF8b949e))

val MonokaiPro = M3EColorTokens(
    Color(0xFF272822), Color(0xFF3e3d32), Color(0xFF49483e),
    Color(0xFFae81ff), Color(0xFF66d9ef), Color(0xFFa6e22e), Color(0xFFf92672),
    Color(0xFF272822), Color(0xFF75715e), Color(0xFFf8f8f2), Color(0xFFa59f85))

enum class ThemePreset(val id: String, val label: String, val tokens: M3EColorTokens, val roundedIcons: Boolean) {
    CATPPUCCIN("catppuccin", "Catppuccin Mocha", CatppuccinMocha, true),
    DRACULA("dracula", "Dracula", Dracula, false),
    NORD("nord", "Nord", Nord, true),
    TOKYO_NIGHT("tokyo_night", "Tokyo Night", TokyoNight, false),
    GITHUB_DARK("github_dark", "GitHub Dark", GitHubDark, false),
    MONOKAI_PRO("monokai_pro", "Monokai Pro", MonokaiPro, true),
    CUSTOM("custom", "自定义", CatppuccinMocha, true);

    companion object { fun of(id: String) = entries.firstOrNull { it.id == id } ?: CATPPUCCIN }
}

/** 自定义主题：把用户输入的 #RRGGBB 解析为令牌层 Color，组件仍只读 colorScheme.*。 */
fun customTokens(primary: String, background: String, surface: String, accent: String): M3EColorTokens {
    // 用 Color(color: Int) 的 ARGB 构造；Color(ULong) 是内部编码格式，
    // 直接塞 ARGB 会让 getColorSpace 解出非法索引而崩溃（ArrayIndexOutOfBounds）。
    fun parse(s: String, fb: Int): Color = runCatching {
        val rgb = s.removePrefix("#").toInt(16) and 0xFFFFFF
        Color(0xFF000000.toInt() or rgb)
    }.getOrDefault(Color(fb))
    val bg = parse(background, 0xFF1e1e2e.toInt())
    val sf = parse(surface, 0xFF181825.toInt())
    val pr = parse(primary, 0xFFcba6f7.toInt())
    val ac = parse(accent, 0xFF94e2d5.toInt())
    return M3EColorTokens(
        background = bg, surface = sf, surfaceContainer = sf.copy(alpha = 0.7f),
        primary = pr, secondary = pr.copy(alpha = 0.8f), tertiary = ac,
        error = Color(0xFFf38ba8.toInt()), onPrimary = bg, outline = sf,
        inverseSurface = Color(0xFFf8f8f2.toInt()), outlineSafe = ac)
}

/** 代码语法高亮配色：5 套预设，同样只在令牌文件中定义颜色。 */
data class SyntaxPalette(
    val bg: Color, val fg: Color, val keyword: Color, val string: Color,
    val comment: Color, val number: Color, val type: Color, val added: Color, val deleted: Color
)

enum class SyntaxPreset(val id: String, val label: String, val palette: SyntaxPalette) {
    ONE_DARK_PRO("one_dark_pro", "One Dark Pro", SyntaxPalette(
        Color(0xFF282c34.toInt()), Color(0xFFabb2bf.toInt()), Color(0xFFc678dd.toInt()), Color(0xFF98c379.toInt()),
        Color(0xFF5c6370.toInt()), Color(0xFFd19a66.toInt()), Color(0xFFe5c07b.toInt()), Color(0xFF98c379.toInt()), Color(0xFFe06c75.toInt()))),
    TOKYO_NIGHT("tokyo_night", "Tokyo Night", SyntaxPalette(
        Color(0xFF1a1b26.toInt()), Color(0xFFc0caf5.toInt()), Color(0xFFbb9af7.toInt()), Color(0xFF9ece6a.toInt()),
        Color(0xFF565f89.toInt()), Color(0xFFff9e64.toInt()), Color(0xFF7aa2f7.toInt()), Color(0xFF9ece6a.toInt()), Color(0xFFf7768e.toInt()))),
    GITHUB_THEME("github_theme", "GitHub Theme", SyntaxPalette(
        Color(0xFF0d1117.toInt()), Color(0xFFe6edf3.toInt()), Color(0xFFFF7b72.toInt()), Color(0xFFa5d6ff.toInt()),
        Color(0xFF8b949e.toInt()), Color(0xFF79c0ff.toInt()), Color(0xFFd2a8ff.toInt()), Color(0xFF3fb950.toInt()), Color(0xFFf85149.toInt()))),
    VSCODE_DARK("vscode_dark", "VSCode Dark", SyntaxPalette(
        Color(0xFF1E1E1E.toInt()), Color(0xFFD4D4D4.toInt()), Color(0xFF569CD6.toInt()), Color(0xFFCE9178.toInt()),
        Color(0xFF6A9955.toInt()), Color(0xFFB5CEA8.toInt()), Color(0xFF4EC9B0.toInt()), Color(0xFF4EC9B0.toInt()), Color(0xFFF14C4C.toInt()))),
    MONOKAI("monokai", "Monokai", SyntaxPalette(
        Color(0xFF272822.toInt()), Color(0xFFf8f8f2.toInt()), Color(0xFFf92672.toInt()), Color(0xFFe6db74.toInt()),
        Color(0xFF75715e.toInt()), Color(0xFFae81ff.toInt()), Color(0xFF66d9ef.toInt()), Color(0xFFa6e22e.toInt()), Color(0xFFf92672.toInt())));
    companion object { fun of(id: String) = entries.firstOrNull { it.id == id } ?: ONE_DARK_PRO }
}

/** 浅色模式下的语法调色板：代码/diff/语法预览都随主题一起切换，不再固定暗底。 */
fun SyntaxPalette.forLight(): SyntaxPalette {
    fun lighten(c: Color, floor: Float = 0f): Color = Color(
        red = (c.red * 0.80f + 0.10f).coerceAtMost(0.62f),
        green = (c.green * 0.80f + 0.10f).coerceAtMost(0.62f),
        blue = (c.blue * 0.80f + 0.10f).coerceAtMost(0.62f),
        alpha = 1f, colorSpace = c.colorSpace)
    return SyntaxPalette(
        bg = Color(0xFFF6F6FA.toInt()), fg = Color(0xFF24242E.toInt()),
        keyword = lighten(keyword), string = lighten(string),
        comment = Color(0xFF8A8A99.toInt()), number = lighten(number),
        type = lighten(type), added = Color(0xFF1B7F4B.toInt()),
        deleted = Color(0xFFC53B4B.toInt()))
}

/** 浅色模式：由暗色令牌派生，保持主色色相但加深以保证白底对比度，表面层换成浅灰阶。 */
fun lightTokens(d: M3EColorTokens): M3EColorTokens {
    fun deepen(c: Color): Color = Color(
        red = c.red * 0.62f, green = c.green * 0.58f, blue = c.blue * 0.62f,
        alpha = 1f, colorSpace = c.colorSpace)
    val bg = Color(0xFFFBFBFE.toInt())
    val sf = Color(0xFFFFFFFF.toInt())
    val cont = Color(0xFFF1F1F7.toInt())
    val ink = Color(0xFF1B1B23.toInt())
    return M3EColorTokens(
        background = bg, surface = sf, surfaceContainer = cont,
        primary = deepen(d.primary), secondary = deepen(d.secondary),
        tertiary = deepen(d.tertiary), error = deepen(d.error),
        onPrimary = Color(0xFFFFFFFF.toInt()), outline = Color(0xFFB9B9C6.toInt()),
        inverseSurface = ink, outlineSafe = Color(0xFF8A8A99.toInt()))
}

fun mapToMaterialColorScheme(c0: M3EColorTokens, light: Boolean = false): ColorScheme {
    val c = if (light) lightTokens(c0) else c0
    return if (light) lightColorScheme(
        primary = c.primary, onPrimary = c.onPrimary,
        primaryContainer = c.primary.copy(alpha = 0.16f), onPrimaryContainer = c.primary,
        secondary = c.secondary, onSecondary = c.background,
        secondaryContainer = c.surfaceContainer, onSecondaryContainer = c.inverseSurface,
        tertiary = c.tertiary, onTertiary = c.background,
        tertiaryContainer = c.surfaceContainer, onTertiaryContainer = c.inverseSurface,
        background = c.background, onBackground = c.inverseSurface,
        surface = c.surface, onSurface = c.inverseSurface,
        surfaceVariant = c.surfaceContainer, onSurfaceVariant = c.inverseSurface,
        surfaceContainer = c.surfaceContainer, outline = c.outlineSafe, outlineVariant = c.outlineSafe,
        inverseSurface = c.inverseSurface, inverseOnSurface = c.background,
        error = c.error, onError = c.background, errorContainer = c.error, onErrorContainer = c.background,
        scrim = c.background
    ) else darkColorScheme(
        primary = c.primary, onPrimary = c.onPrimary,
        primaryContainer = c.primary.copy(alpha = 0.16f), onPrimaryContainer = c.primary,
        secondary = c.secondary, onSecondary = c.background,
        secondaryContainer = c.surfaceContainer, onSecondaryContainer = c.inverseSurface,
        tertiary = c.tertiary, onTertiary = c.background,
        tertiaryContainer = c.surfaceContainer, onTertiaryContainer = c.inverseSurface,
        background = c.background, onBackground = c.inverseSurface,
        surface = c.surface, onSurface = c.inverseSurface,
        surfaceVariant = c.surfaceContainer, onSurfaceVariant = c.inverseSurface,
        surfaceContainer = c.surfaceContainer, outline = c.outlineSafe, outlineVariant = c.outlineSafe,
        inverseSurface = c.inverseSurface, inverseOnSurface = c.background,
        error = c.error, onError = c.background, errorContainer = c.error, onErrorContainer = c.background,
        scrim = c.background
    )
}
