package io.github.miyukiru.octonya.ui.render

import androidx.compose.runtime.compositionLocalOf

/**
 * 富文本渲染引擎：CommonMark AST 为默认主引擎，MDR 为第二套可切换引擎，
 * LEGACY 保留原自研行扫描解析，用户可随时回退。
 * 代码预览 / diff / 字体预览永远走原生，不参与切换。
 */
enum class MarkdownEngine(val id: String, val label: String) {
    COMMONMARK("commonmark", "CommonMark"),
    MDR("mdr", "MDR 引擎"),
    LEGACY("legacy", "原渲染");

    companion object { fun of(id: String) = entries.firstOrNull { it.id == id } ?: COMMONMARK }
}

val LocalMarkdownEngine = compositionLocalOf { MarkdownEngine.COMMONMARK }

/** 图片镜像配置：只对 GitHub 域名生效，shields.io 等第三方徽章直连。 */
data class ImageMirror(val id: String = "direct", val custom: String = "")
val LocalImageMirror = compositionLocalOf { ImageMirror() }
