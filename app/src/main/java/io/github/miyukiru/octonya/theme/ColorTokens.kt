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


/* =========================================================
   应用主题：每个预设都有显式的深 / 浅两套完整令牌（不再是单一算法派生）
   默认 DEFAULT 取自 diff-view.html 的 [data-theme="default"] 深/浅，
   跟随系统深浅自动切换；其余预设的浅色取各自主题在 HTML 中的 light 变量。
   ========================================================= */
val DefaultDark = M3EColorTokens(
    Color(0xFF000000.toInt()), Color(0xFF070707.toInt()), Color(0xFF3B3B3B.toInt()),
    Color(0xFF4A9EFF.toInt()), Color(0xFFE5C07B.toInt()), Color(0xFF4EC9B0.toInt()), Color(0xFFF48771.toInt()),
    Color(0xFFFFFFFF.toInt()), Color(0xFF222222.toInt()), Color(0xFFD8D8D8.toInt()),
    Color(0xFF8A8A8A.toInt()))
val DefaultLight = M3EColorTokens(
    Color(0xFFF3F4F6.toInt()), Color(0xFFFFFFFF.toInt()), Color(0xFFEAEEF2.toInt()),
    Color(0xFF0969DA.toInt()), Color(0xFF8250DF.toInt()), Color(0xFF0550AE.toInt()), Color(0xFFCF222E.toInt()),
    Color(0xFFFFFFFF.toInt()), Color(0xFFD0D7DE.toInt()), Color(0xFF24292F.toInt()),
    Color(0xFF8C959F.toInt()))

val CatppuccinLatte = M3EColorTokens(
    Color(0xFFE6E9EF.toInt()), Color(0xFFEFF1F5.toInt()), Color(0xFFDCE0E8.toInt()),
    Color(0xFF1E66F5.toInt()), Color(0xFF1E66F5.toInt()), Color(0xFF179299.toInt()), Color(0xFFD20F39.toInt()),
    Color(0xFFFFFFFF.toInt()), Color(0xFFCCD0DA.toInt()), Color(0xFF4C4F69.toInt()),
    Color(0xFF8C8FA1.toInt()))
val DraculaLight = M3EColorTokens(
    Color(0xFFF3EFE4.toInt()), Color(0xFFFFFBEB.toInt()), Color(0xFFEBE5D3.toInt()),
    Color(0xFF036A96.toInt()), Color(0xFF14710A.toInt()), Color(0xFF036A96.toInt()), Color(0xFFCB3A2A.toInt()),
    Color(0xFFFFFFFF.toInt()), Color(0xFFD8D2BF.toInt()), Color(0xFF1F1F1F.toInt()),
    Color(0xFF9A9480.toInt()))
val NordLight = M3EColorTokens(
    Color(0xFFE5E9F0.toInt()), Color(0xFFECEFF4.toInt()), Color(0xFFD8DEE9.toInt()),
    Color(0xFF5E81AC.toInt()), Color(0xFF81A1C1.toInt()), Color(0xFF5E81AC.toInt()), Color(0xFFBF616A.toInt()),
    Color(0xFFFFFFFF.toInt()), Color(0xFFD8DEE9.toInt()), Color(0xFF2E3440.toInt()),
    Color(0xFF7B88A1.toInt()))
val TokyoNightDay = M3EColorTokens(
    Color(0xFFD5D7E3.toInt()), Color(0xFFE1E2E7.toInt()), Color(0xFFD0D2DF.toInt()),
    Color(0xFF2E7DE9.toInt()), Color(0xFF2E7DE9.toInt()), Color(0xFF007197.toInt()), Color(0xFFF52A65.toInt()),
    Color(0xFFFFFFFF.toInt()), Color(0xFFB4B7CC.toInt()), Color(0xFF3760BF.toInt()),
    Color(0xFF848CB5.toInt()))
val GitHubLight = M3EColorTokens(
    Color(0xFFF6F8FA.toInt()), Color(0xFFFFFFFF.toInt()), Color(0xFFF6F8FA.toInt()),
    Color(0xFF0969DA.toInt()), Color(0xFF8250DF.toInt()), Color(0xFF0550AE.toInt()), Color(0xFFCF222E.toInt()),
    Color(0xFFFFFFFF.toInt()), Color(0xFFD0D7DE.toInt()), Color(0xFF24292F.toInt()),
    Color(0xFF8C959F.toInt()))
val MonokaiProLight = M3EColorTokens(
    Color(0xFFECECEC.toInt()), Color(0xFFFAFAFA.toInt()), Color(0xFFE4E4E4.toInt()),
    Color(0xFF1C8CA8.toInt()), Color(0xFF269D69.toInt()), Color(0xFF1C8CA8.toInt()), Color(0xFFE14775.toInt()),
    Color(0xFFFFFFFF.toInt()), Color(0xFFD8D8D8.toInt()), Color(0xFF2C2B2E.toInt()),
    Color(0xFF9A979C.toInt()))
val CustomLight = lightTokens(CatppuccinMocha)

/** 按当前暗色令牌取对应显式浅色令牌；自定义/未知回退到算法派生。 */
fun lightTokensFor(dark: M3EColorTokens): M3EColorTokens = when (dark) {
    DefaultDark -> DefaultLight
    CatppuccinMocha -> CatppuccinLatte
    Dracula -> DraculaLight
    Nord -> NordLight
    TokyoNight -> TokyoNightDay
    GitHubDark -> GitHubLight
    MonokaiPro -> MonokaiProLight
    else -> lightTokens(dark)
}

/* diff-view.html 的 13 主题 × 深/浅原始色表；顺序与 DiffTheme.kt 的 pal() 一致。 */
internal val DIFF_HTML: Map<String, Pair<List<String>, List<String>>> = mapOf(
    "default" to (listOf("#000000", "#070707", "#222222", "#3b3b3b", "#b8b8b8", "#2c2c2c", "#c8c8c8", "#141414", "#8a8a8a", "#d8d8d8", "#2f1818", "#231212", "#9e6b6b", "#f48771", "#e2d4d4", "#102418", "#16291d", "#6b9e7c", "#89d185", "#d6e4da", "#6f9ef7", "#e5c07b", "#e5c07b", "#e5c07b", "#9cdcfe", "#4ec9b0", "#b5cea8", "#d4d4d4", "#1f1f1f", "#3a3a3a", "#d4d4d4", "#4a9eff", "#c792ea") to listOf("#f3f4f6", "#ffffff", "#d0d7de", "#eaeef2", "#57606a", "#eef2f6", "#57606a", "#f0f2f4", "#8c959f", "#24292f", "#ffebe9", "#ffcecb", "#b35959", "#cf222e", "#24292f", "#e6ffec", "#abf2bc", "#3d8c5a", "#1a7f37", "#24292f", "#cf222e", "#8250df", "#8250df", "#8250df", "#24292f", "#0550ae", "#0550ae", "#24292f", "#ffffff", "#d0d7de", "#24292f", "#0969da", "#8250df")),
    "catppuccin" to (listOf("#181825", "#1e1e2e", "#313244", "#11111b", "#a6adc8", "#181825", "#a6adc8", "#282839", "#6c7086", "#cdd6f4", "#2d1f2d", "#3c2839", "#a67f8e", "#f38ba8", "#f2cdd6", "#1e2e24", "#2a4032", "#7ba08a", "#a6e3a1", "#d4f0dc", "#cba6f7", "#f9e2af", "#f9e2af", "#89b4fa", "#cdd6f4", "#94e2d5", "#fab387", "#bac2de", "#313244", "#45475a", "#cdd6f4", "#89b4fa", "#cba6f7") to listOf("#e6e9ef", "#eff1f5", "#ccd0da", "#dce0e8", "#6c6f85", "#e6e9ef", "#6c6f85", "#e6e9ef", "#8c8fa1", "#4c4f69", "#f9dfe3", "#f2c6ce", "#b55b6d", "#d20f39", "#4c4f69", "#dff2df", "#c0e2bf", "#4f8c48", "#40a02b", "#4c4f69", "#8839ef", "#df8e1d", "#df8e1d", "#1e66f5", "#4c4f69", "#179299", "#fe640b", "#5c5f77", "#ccd0da", "#bcc0cc", "#4c4f69", "#1e66f5", "#8839ef")),
    "dracula" to (listOf("#21222c", "#282a36", "#44475a", "#191a21", "#bfc7d5", "#343746", "#bfc7d5", "#2f3140", "#6272a4", "#f8f8f2", "#42252c", "#57313a", "#b87d88", "#ff5555", "#f8e0e0", "#243d2c", "#31533d", "#86b892", "#50fa7b", "#e2f5e6", "#ff79c6", "#ffb86c", "#8be9fd", "#50fa7b", "#f8f8f2", "#8be9fd", "#bd93f9", "#f8f8f2", "#44475a", "#6272a4", "#f8f8f2", "#8be9fd", "#ff79c6") to listOf("#f3efe4", "#fffbeb", "#d8d2bf", "#ebe5d3", "#6c664b", "#f3efe4", "#6c664b", "#f0ebdc", "#9a9480", "#1f1f1f", "#fae0dc", "#f1c4be", "#b5655a", "#cb3a2a", "#1f1f1f", "#d8f0d5", "#b7e1b2", "#498c43", "#14710a", "#1f1f1f", "#a3144d", "#a34d14", "#036a96", "#14710a", "#1f1f1f", "#036a96", "#644ac9", "#4a4636", "#e5dfd0", "#cfc7b2", "#1f1f1f", "#036a96", "#a3144d")),
    "tokyo-night" to (listOf("#16161e", "#1a1b26", "#292e42", "#14141b", "#a9b1d6", "#24283b", "#a9b1d6", "#1f2335", "#565f89", "#c0caf5", "#362432", "#4a2f44", "#b47f92", "#f7768e", "#f3d4db", "#1e332c", "#29473d", "#79a894", "#9ece6a", "#d7eed8", "#bb9af7", "#e0af68", "#e0af68", "#7aa2f7", "#c0caf5", "#7dcfff", "#ff9e64", "#89ddff", "#292e42", "#3b4261", "#c0caf5", "#7aa2f7", "#bb9af7") to listOf("#d5d7e3", "#e1e2e7", "#b4b7cc", "#d0d2df", "#6172b0", "#d5d7e3", "#6172b0", "#d5d7e3", "#848cb5", "#3760bf", "#f6d9df", "#ebbcc6", "#b95c74", "#f52a65", "#343b58", "#d7efd7", "#b4deb4", "#4e8c5b", "#587539", "#343b58", "#9854f1", "#8c6c3e", "#8c6c3e", "#2e7de9", "#3760bf", "#007197", "#b15c00", "#6172b0", "#d0d2df", "#b4b7cc", "#3760bf", "#2e7de9", "#9854f1")),
    "github" to (listOf("#010409", "#0d1117", "#30363d", "#161b22", "#8b949e", "#1f2733", "#8b949e", "#161b22", "#6e7681", "#c9d1d9", "#3c1618", "#5c2224", "#b47b7c", "#f85149", "#e6d3d3", "#12261e", "#1c3b2c", "#6fa885", "#3fb950", "#d3e8da", "#ff7b72", "#d2a8ff", "#d2a8ff", "#d2a8ff", "#c9d1d9", "#79c0ff", "#79c0ff", "#c9d1d9", "#21262d", "#30363d", "#c9d1d9", "#58a6ff", "#d2a8ff") to listOf("#f6f8fa", "#ffffff", "#d0d7de", "#f6f8fa", "#57606a", "#ddf4ff", "#57606a", "#f0f2f4", "#8c959f", "#24292f", "#ffebe9", "#ffcecb", "#b35959", "#cf222e", "#24292f", "#e6ffec", "#abf2bc", "#3d8c5a", "#1a7f37", "#24292f", "#cf222e", "#8250df", "#8250df", "#8250df", "#24292f", "#0550ae", "#0550ae", "#24292f", "#f6f8fa", "#d0d7de", "#24292f", "#0969da", "#8250df")),
    "nord" to (listOf("#242933", "#2e3440", "#434c5e", "#3b4252", "#d8dee9", "#3b4252", "#d8dee9", "#3b4252", "#616e88", "#e5e9f0", "#3b2f35", "#4f3e46", "#b48e94", "#bf616a", "#f0dadd", "#2f3d33", "#3f5245", "#8eab92", "#a3be8c", "#dce8dd", "#81a1c1", "#d08770", "#8fbcbb", "#88c0d0", "#e5e9f0", "#8fbcbb", "#b48ead", "#d8dee9", "#3b4252", "#4c566a", "#e5e9f0", "#88c0d0", "#b48ead") to listOf("#e5e9f0", "#eceff4", "#d8dee9", "#d8dee9", "#4c566a", "#d8dee9", "#4c566a", "#e5e9f0", "#7b88a1", "#2e3440", "#f3dedf", "#e6c4c6", "#a36268", "#bf616a", "#2e3440", "#dfece0", "#c6dec8", "#54785d", "#4c8c5a", "#2e3440", "#5e81ac", "#d08770", "#8fbcbb", "#81a1c1", "#2e3440", "#5e81ac", "#b48ead", "#4c566a", "#d8dee9", "#b8c2d1", "#2e3440", "#5e81ac", "#7b5a8f")),
    "monokai-pro" to (listOf("#221f22", "#2d2a2e", "#403e41", "#19181a", "#939293", "#383539", "#939293", "#353235", "#727072", "#fcfcfa", "#452732", "#5c3443", "#b47c8e", "#ff6188", "#f5dce4", "#2f422c", "#405a3b", "#8cb082", "#a9dc76", "#e1f2d9", "#ff6188", "#ffd866", "#ffd866", "#a9dc76", "#fcfcfa", "#78dce8", "#ab9df2", "#c1c0c0", "#403e41", "#5b595c", "#fcfcfa", "#78dce8", "#ff6188") to listOf("#ececec", "#fafafa", "#d8d8d8", "#e4e4e4", "#6c696e", "#eaeaea", "#6c696e", "#f0f0f0", "#9a979c", "#2c2b2e", "#fae1e8", "#f2c6d3", "#b05d76", "#e14775", "#2c2b2e", "#dcf1e3", "#bde3ca", "#4f8f6c", "#269d69", "#2c2b2e", "#e14775", "#cc7a0a", "#cc7a0a", "#269d69", "#2c2b2e", "#1c8ca8", "#7058be", "#555358", "#e4e4e4", "#c9c9c9", "#2c2b2e", "#1c8ca8", "#e14775")),
    "one" to (listOf("#21252b", "#282c34", "#3e4451", "#1e2227", "#9da5b4", "#2c313a", "#9da5b4", "#2c313a", "#5c6370", "#abb2bf", "#3b2428", "#523137", "#b07b82", "#e06c75", "#f0d5d8", "#23352b", "#314a3c", "#83a888", "#98c379", "#d7ecd9", "#c678dd", "#d19a66", "#e5c07b", "#61afef", "#abb2bf", "#e5c07b", "#d19a66", "#abb2bf", "#3a3f4b", "#4b5263", "#abb2bf", "#61afef", "#c678dd") to listOf("#f0f0f0", "#fafafa", "#dbdbdb", "#eaeaea", "#696c77", "#f0f0f0", "#696c77", "#f0f0f0", "#9d9d9f", "#383a42", "#ffe8eb", "#f5c6cd", "#b55b66", "#e45649", "#383a42", "#e5f9e7", "#bfe8c3", "#4d8a53", "#50a14f", "#383a42", "#a626a4", "#986801", "#c18401", "#4078f2", "#383a42", "#c18401", "#986801", "#383a42", "#e5e5e6", "#d0d0d0", "#383a42", "#4078f2", "#a626a4")),
    "gruvbox" to (listOf("#1d2021", "#282828", "#504945", "#3c3836", "#bdae93", "#32302f", "#bdae93", "#32302f", "#928374", "#ebdbb2", "#422a2b", "#5c3a3b", "#b08484", "#fb4934", "#f3d9d3", "#2b3a29", "#3d523a", "#93ad84", "#b8bb26", "#e2eccf", "#fb4934", "#fabd2f", "#fabd2f", "#8ec07c", "#ebdbb2", "#fabd2f", "#d3869b", "#ebdbb2", "#3c3836", "#504945", "#ebdbb2", "#83a598", "#fabd2f") to listOf("#f2e5bc", "#fbf1c7", "#d5c4a1", "#ebdbb2", "#665c54", "#f2e5bc", "#665c54", "#f0e4be", "#a89984", "#3c3836", "#f6dcd7", "#e7b9b1", "#a95349", "#cc241d", "#3c3836", "#e5efd8", "#c5d7b0", "#6c7a42", "#79740e", "#3c3836", "#9d0006", "#b57614", "#b57614", "#427b58", "#3c3836", "#b57614", "#8f3f71", "#3c3836", "#ebdbb2", "#d5c4a1", "#3c3836", "#076678", "#b57614")),
    "rose-pine" to (listOf("#191724", "#1f1d2e", "#403d52", "#26233a", "#908caa", "#21202e", "#908caa", "#26233a", "#6e6a86", "#e0def4", "#3b1e2b", "#532a3d", "#b87b92", "#eb6f92", "#f4d4df", "#1e342b", "#2b4a3d", "#7ca896", "#9ccfd8", "#d2ebe8", "#c4a7e7", "#f6c177", "#ebbcba", "#9ccfd8", "#e0def4", "#ebbcba", "#f6c177", "#908caa", "#26233a", "#403d52", "#e0def4", "#9ccfd8", "#c4a7e7") to listOf("#fffaf3", "#faf4ed", "#dfdad9", "#f2e9e1", "#797593", "#f4ede8", "#797593", "#f2ebe5", "#9893a5", "#575279", "#f9e4e6", "#efc6cb", "#b56679", "#b4637a", "#575279", "#e4f0ec", "#c1ded5", "#467a8a", "#286983", "#575279", "#286983", "#ea9d34", "#d7827e", "#56949f", "#575279", "#d7827e", "#907aa9", "#575279", "#f2e9e1", "#dfdad9", "#575279", "#286983", "#907aa9")),
    "everforest" to (listOf("#232a2e", "#2d353b", "#475258", "#343f44", "#9da9a0", "#3d484d", "#9da9a0", "#343f44", "#7a8478", "#d3c6aa", "#4d3537", "#694649", "#b88485", "#e67e80", "#f0d7d3", "#343f34", "#485948", "#94ad85", "#a7c080", "#dfebd0", "#e67e80", "#dbbc7f", "#dbbc7f", "#a7c080", "#d3c6aa", "#83c092", "#d699b6", "#d3c6aa", "#3d484d", "#56635a", "#d3c6aa", "#83c092", "#d699b6") to listOf("#f4f0d9", "#fdf6e3", "#d8d3ba", "#efebd4", "#69756d", "#f4f0d9", "#69756d", "#f0ecd6", "#939f91", "#5c6a72", "#f9e3e1", "#eec4c0", "#b36664", "#f85552", "#5c6a72", "#e9f2df", "#cbe0b8", "#718849", "#8da101", "#5c6a72", "#f85552", "#dfa000", "#dfa000", "#8da101", "#5c6a72", "#35a77c", "#df69ba", "#5c6a72", "#efebd4", "#d8d3ba", "#5c6a72", "#35a77c", "#df69ba")),
    "solarized" to (listOf("#073642", "#002b36", "#0a4a5c", "#073642", "#93a1a1", "#0a4454", "#93a1a1", "#083845", "#586e75", "#839496", "#362a2c", "#4f3c3f", "#9e7375", "#dc322f", "#ecd0ce", "#083b2e", "#0f5442", "#6e9475", "#859900", "#cde0c4", "#859900", "#cb4b16", "#b58900", "#268bd2", "#839496", "#b58900", "#d33682", "#839496", "#073642", "#135468", "#93a1a1", "#268bd2", "#d33682") to listOf("#eee8d5", "#fdf6e3", "#d3cbb7", "#eee8d5", "#657b83", "#e6dfc8", "#657b83", "#f0ead8", "#93a1a1", "#657b83", "#f9e2dc", "#edc3b9", "#ad6359", "#dc322f", "#586e75", "#eef2d0", "#d8dfa8", "#6e7930", "#859900", "#586e75", "#859900", "#cb4b16", "#b58900", "#268bd2", "#657b83", "#b58900", "#d33682", "#657b83", "#e6dfc8", "#d3cbb7", "#586e75", "#268bd2", "#d33682")),
    "kanagawa" to (listOf("#16161d", "#1f1f28", "#363646", "#2a2a37", "#c8c093", "#2a2a37", "#c8c093", "#282834", "#54546d", "#dcd7ba", "#382c33", "#523e49", "#b07a8b", "#e46876", "#f0d2d8", "#2b342f", "#3f4d44", "#84a38c", "#98bb6c", "#d7e6cf", "#957fb8", "#e6c384", "#7e9cd8", "#7e9cd8", "#dcd7ba", "#7aa89f", "#d27e99", "#dcd7ba", "#2a2a37", "#363646", "#dcd7ba", "#7e9cd8", "#957fb8") to listOf("#e5ddb0", "#f2ecbc", "#c9c19f", "#e7deba", "#73726c", "#e5ddb0", "#73726c", "#ebe4ba", "#8a8980", "#545464", "#f4dcd6", "#e6bdb4", "#a75c67", "#c84053", "#545464", "#e5efd9", "#c7d9b6", "#6d8550", "#6f894e", "#545464", "#624c83", "#77713f", "#4d699b", "#4d699b", "#545464", "#597b75", "#b35b79", "#545464", "#e7deba", "#c9c19f", "#545464", "#4d699b", "#624c83"))
)

enum class ThemePreset(
    val id: String, val label: String, val tokens: M3EColorTokens,
    val roundedIcons: Boolean, val light: M3EColorTokens = lightTokens(tokens)
) {
    DEFAULT("default", "默认（跟随系统）", DefaultDark, true, DefaultLight),
    CATPPUCCIN("catppuccin", "Catppuccin Mocha", CatppuccinMocha, true, CatppuccinLatte),
    DRACULA("dracula", "Dracula", Dracula, false, DraculaLight),
    NORD("nord", "Nord", Nord, true, NordLight),
    TOKYO_NIGHT("tokyo_night", "Tokyo Night", TokyoNight, false, TokyoNightDay),
    GITHUB_DARK("github_dark", "GitHub Dark", GitHubDark, false, GitHubLight),
    MONOKAI_PRO("monokai_pro", "Monokai Pro", MonokaiPro, true, MonokaiProLight),
    CUSTOM("custom", "自定义", CatppuccinMocha, true, CustomLight);

    companion object { fun of(id: String) = entries.firstOrNull { it.id == id } ?: DEFAULT }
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
    val c = if (light) lightTokensFor(c0) else c0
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
