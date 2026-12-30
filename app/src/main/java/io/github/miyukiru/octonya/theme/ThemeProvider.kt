package io.github.miyukiru.octonya.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import coil.compose.AsyncImage
import io.github.miyukiru.octonya.R
import io.github.miyukiru.octonya.debug.DebugLog

val LocalM3EColors = compositionLocalOf<M3EColorTokens> { error("No M3E colors provided") }
val LocalM3EIconFont = compositionLocalOf<Int> { error("No M3E icon font provided") }
val LocalSyntaxPalette = compositionLocalOf<SyntaxPalette> { error("No syntax palette provided") }

/**
 * §5.1 / §5.2：主题只在此层注入，切换只重组 ThemeProvider，不重启 Activity。
 * scale 通过重写 LocalDensity 同时缩放 dp 与 sp，实现全局界面缩放；
 * expressive 切换到 §4.2 派生 Shapes / Typography；
 * backgroundImage 为导入图片背景主题（本地文件路径），加 scrim 保证文字对比度。
 */
@Composable
fun M3ETheme(
    preset: ThemePreset = ThemePreset.CATPPUCCIN,
    custom: M3EColorTokens = CatppuccinMocha,
    syntax: SyntaxPreset = SyntaxPreset.ONE_DARK_PRO,
    expressive: Boolean = false,
    scale: Float = 1f,
    backgroundImage: String? = null,
    light: Boolean = false,
    diffStyle: DiffStyle = DiffStyle(),
    content: @Composable () -> Unit
) {
    // 主题切换绝不能替换 content 树：AnimatedContent/Crossfade 会让内部 LazyColumn
    // 重新组合并丢失滚动位置（切语法高亮直接跳回设置页顶部），缩放动画还会产生弹跳感。
    // 这里只重组 Provider 本身，颜色/形状/密度由 CompositionLocal 下发，页面状态完整保留。
    val colors = if (preset == ThemePreset.CUSTOM) custom else preset.tokens
    val iconFont = if (preset.roundedIcons) R.font.ms_rounded_static else R.font.ms_outlined_static
    val shapes = if (expressive) M3EExpressiveShapes else M3EShapes
    val typography = if (expressive) M3EExpressiveTypography else M3ETypography
    val base = LocalDensity.current
    // 这些对象用 remember 稳定住：否则任何一次无关的重组都会产生新的 Density /
    // DiffStyle / ColorScheme 实例，触发整棵内容树无效重组 —— 主题切换与滑动时的卡顿源。
    val scaled = remember(base.density, base.fontScale, scale) {
        Density(density = base.density * scale, fontScale = base.fontScale * scale)
    }
    val syntaxPalette = remember(syntax, light) {
        if (light) syntax.palette.forLight() else syntax.palette
    }
    val diffNow = remember(diffStyle, light) { diffStyle.copy(light = light) }
    val colorScheme = remember(colors, light) { mapToMaterialColorScheme(colors, light) }

    CompositionLocalProvider(
        LocalM3EColors provides colors,
        LocalM3EShapes provides shapes,
        LocalM3EIconFont provides iconFont,
        LocalSyntaxPalette provides syntaxPalette,
        LocalDiffStyle provides diffNow,
        LocalDensity provides scaled
    ) {
        MaterialTheme(colorScheme = colorScheme, shapes = shapes, typography = typography) {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                if (backgroundImage != null) {
                    AsyncImage(
                        model = java.io.File(backgroundImage), contentDescription = "自定义背景",
                        modifier = Modifier.fillMaxSize().alpha(0.35f),
                        contentScale = ContentScale.Crop)
                    Box(Modifier.fillMaxSize().alpha(0.45f)
                        .background(MaterialTheme.colorScheme.background))
                }
                content()
            }
        }
    }
}

val LocalM3EShapes = compositionLocalOf<androidx.compose.material3.Shapes> { error("No M3E shapes provided") }
