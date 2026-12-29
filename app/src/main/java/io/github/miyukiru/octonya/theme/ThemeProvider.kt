package io.github.miyukiru.octonya.theme

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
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
    content: @Composable () -> Unit
) {
    DebugLog.d("M3ETheme: preset=$preset expressive=$expressive scale=$scale bg=${backgroundImage != null}")
    Crossfade(targetState = preset to custom, label = "m3e-theme", animationSpec = spring(stiffness = 300f)) { (p, c) ->
        val colors = if (p == ThemePreset.CUSTOM) c else p.tokens
        val iconFont = if (p.roundedIcons) R.font.ms_rounded_static else R.font.ms_outlined_static
        val shapes = if (expressive) M3EExpressiveShapes else M3EShapes
        val typography = if (expressive) M3EExpressiveTypography else M3ETypography
        val base = LocalDensity.current
        val scaled = Density(density = base.density * scale, fontScale = base.fontScale * scale)

        CompositionLocalProvider(
            LocalM3EColors provides colors,
            LocalM3EShapes provides shapes,
            LocalM3EIconFont provides iconFont,
            LocalSyntaxPalette provides syntax.palette,
            LocalDensity provides scaled
        ) {
            MaterialTheme(colorScheme = mapToMaterialColorScheme(colors), shapes = shapes, typography = typography) {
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
}

val LocalM3EShapes = compositionLocalOf<androidx.compose.material3.Shapes> { error("No M3E shapes provided") }
