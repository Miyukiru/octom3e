package io.github.miyukiru.octom3e.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

/**
 * M3E_DESIGN_SPEC.md §2.1 — SINGLE SOURCE OF TRUTH.
 * 全工程唯一允许出现 Color(0xFF...) 字面量的文件（§1.1 / §7）。
 * UI 组件一律通过 MaterialTheme.colorScheme.* 取色。
 */
data class M3EColorTokens(
    val background: Color,
    val surface: Color,
    val surfaceContainer: Color,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val error: Color,
    val onPrimary: Color,
    val outline: Color,
    val inverseSurface: Color,
    /** §2.2 Fallback Action 的落地：边框对比度不达标时在此提亮，组件零改动。 */
    val outlineSafe: Color = outline
)

val CatppuccinMocha = M3EColorTokens(
    background = Color(0xFF1e1e2e),       // Base
    surface = Color(0xFF181825),          // Mantle
    surfaceContainer = Color(0xFF11111b), // Crust
    primary = Color(0xFFcba6f7),          // Mauve
    secondary = Color(0xFFb4befe),        // Lavender
    tertiary = Color(0xFF94e2d5),         // Teal
    error = Color(0xFFf38ba8),            // Red
    onPrimary = Color(0xFF11111b),        // Crust
    outline = Color(0xFF6c7086),          // Overlay0
    inverseSurface = Color(0xFFcdd6f4)    // Text
)

val Dracula = M3EColorTokens(
    background = Color(0xFF282a36),
    surface = Color(0xFF44475a),
    surfaceContainer = Color(0xFF44475a).copy(alpha = 0.6f),
    primary = Color(0xFFbd93f9),          // Purple — §7：不可换成 Green
    secondary = Color(0xFFff79c6),        // Pink
    tertiary = Color(0xFF8be9fd),         // Cyan
    error = Color(0xFFff5555),            // Red
    onPrimary = Color(0xFF282a36),
    outline = Color(0xFF6272a4),          // Comment（原始值，保留供追溯）
    inverseSurface = Color(0xFFf8f8f2),   // Foreground
    // 实测 #6272a4 on #44475a = 1.94:1，低于 §2.2 要求的 3:1。
    // 提亮到 #a2aad0 = 4.01:1，满足规则且不改变组件代码。
    outlineSafe = Color(0xFFa2aad0)
)

/**
 * 语义令牌 → MaterialTheme.colorScheme。
 * 组件不接触 M3EColorTokens 本身，切换主题时零组件改动（§1.3）。
 *
 * Catppuccin 层级 Base > Mantle > Crust（surfaceContainer 比 surface 更暗），
 * 按 §7 "never reversed" 保持不反转。
 */
fun mapToMaterialColorScheme(c: M3EColorTokens): ColorScheme = darkColorScheme(
    primary = c.primary,
    onPrimary = c.onPrimary,
    primaryContainer = c.primary,
    onPrimaryContainer = c.onPrimary,
    secondary = c.secondary,
    onSecondary = c.background,
    secondaryContainer = c.surfaceContainer,
    onSecondaryContainer = c.inverseSurface,
    tertiary = c.tertiary,
    onTertiary = c.background,
    tertiaryContainer = c.surfaceContainer,
    onTertiaryContainer = c.inverseSurface,
    background = c.background,
    onBackground = c.inverseSurface,
    surface = c.surface,
    onSurface = c.inverseSurface,
    surfaceVariant = c.surfaceContainer,
    onSurfaceVariant = c.inverseSurface,
    surfaceContainer = c.surfaceContainer,
    outline = c.outlineSafe,
    outlineVariant = c.outlineSafe,
    inverseSurface = c.inverseSurface,
    inverseOnSurface = c.background,
    error = c.error,
    onError = c.background,
    errorContainer = c.error,
    onErrorContainer = c.background,
    scrim = c.background
)
