package io.github.miyukiru.octonya.theme

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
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
import io.github.miyukiru.octonya.ui.shell.PageMotion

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
    content: @Composable () -> Unit
) {
    AnimatedContent(
        targetState = ThemeKey(preset, custom, syntax, expressive, scale, backgroundImage, light),
        label = "m3e-theme",
        transitionSpec = {
            (fadeIn(animationSpec = PageMotion.fade) +
                scaleIn(initialScale = 0.99f, animationSpec = PageMotion.soft))
                .togetherWith(fadeOut(animationSpec = PageMotion.fade) +
                    scaleOut(targetScale = 1.01f, animationSpec = PageMotion.soft))
        }) { key ->
        val p = key.preset; val c = key.custom
        val colors = if (p == ThemePreset.CUSTOM) c else p.tokens
        val syntax = key.syntax
        val expressive = key.expressive
        val scale = key.scale
        val backgroundImage = key.backgroundImage
        val light = key.light
        val iconFont = if (p.roundedIcons) R.font.ms_rounded_static else R.font.ms_outlined_static
        val shapes = if (expressive) M3EExpressiveShapes else M3EShapes
        val typography = if (expressive) M3EExpressiveTypography else M3ETypography
        val base = LocalDensity.current
        val scaled = Density(density = base.density * scale, fontScale = base.fontScale * scale)

        CompositionLocalProvider(
            LocalM3EColors provides colors,
            LocalM3EShapes provides shapes,
            LocalM3EIconFont provides iconFont,
            LocalSyntaxPalette provides (if (light) syntax.palette.forLight() else syntax.palette),
            LocalDensity provides scaled
        ) {
            MaterialTheme(colorScheme = mapToMaterialColorScheme(colors, light), shapes = shapes, typography = typography) {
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

private data class ThemeKey(
    val preset: ThemePreset, val custom: M3EColorTokens, val syntax: SyntaxPreset,
    val expressive: Boolean, val scale: Float, val backgroundImage: String?, val light: Boolean)

val LocalM3EShapes = compositionLocalOf<androidx.compose.material3.Shapes> { error("No M3E shapes provided") }
