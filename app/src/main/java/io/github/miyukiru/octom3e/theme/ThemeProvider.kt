package io.github.miyukiru.octom3e.theme

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.spring
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import io.github.miyukiru.octom3e.R

/**
 * §5.1 CompositionLocal Setup。
 * 组件不使用 LocalM3EColors 判断主题名，只读 MaterialTheme.colorScheme.*（§1.3）。
 * LocalM3EIconFont 是唯一由 ThemeProvider 按主题注入的「形态令牌」：
 * 让 §6.1 的 Rounded / Outlined 差异不必在组件里写 if (theme == DRACULA)。
 */
val LocalM3EColors = compositionLocalOf<M3EColorTokens> { error("No M3E colors provided") }
val LocalM3EShapes = compositionLocalOf<Shapes> { error("No M3E shapes provided") }
val LocalM3EIconFont = compositionLocalOf<Int> { error("No M3E icon font provided") }

@Composable
fun M3ETheme(
    theme: M3EThemeType = M3EThemeType.CATPPUCCIN_MOCHA,
    content: @Composable () -> Unit
) {
    // §5.2：主题切换只在此层重组，不重启 Activity。
    // spring(stiffness = 300f) 对应规范中的 300ms 量级；Compose spring 无 "damping = 25"
    // 这一参数，dampingRatio 取默认 1f（无回弹），且绝不使用 tween(linear)（§8）。
    Crossfade(
        targetState = theme,
        label = "m3e-theme-crossfade",
        animationSpec = spring(stiffness = 300f)
    ) { target ->
        val colors = when (target) {
            M3EThemeType.CATPPUCCIN_MOCHA -> CatppuccinMocha
            M3EThemeType.DRACULA -> Dracula
        }
        // §6.1：Catppuccin = Rounded，Dracula = Outlined，均为可变字体
        val iconFont = when (target) {
            M3EThemeType.CATPPUCCIN_MOCHA -> R.font.ms_rounded_var
            M3EThemeType.DRACULA -> R.font.ms_outlined_var
        }
        CompositionLocalProvider(
            LocalM3EColors provides colors,
            LocalM3EShapes provides M3EShapes,
            LocalM3EIconFont provides iconFont
        ) {
            MaterialTheme(
                colorScheme = mapToMaterialColorScheme(colors),
                shapes = M3EShapes,
                typography = M3ETypography,
                content = content
            )
        }
    }
}

enum class M3EThemeType { CATPPUCCIN_MOCHA, DRACULA }
