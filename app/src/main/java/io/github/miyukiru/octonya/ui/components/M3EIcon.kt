package io.github.miyukiru.octonya.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.theme.LocalM3EIconFont

enum class M3EIconGlyph(val codepoint: Int) {
    HOME(0xe9b2), SEARCH(0xef7a), SETTINGS(0xe8b8), PERSON(0xf0d3), STAR(0xf09a),
    FOLDER(0xe2c7), CODE(0xe86f), CALL_MERGE(0xe0b3), ARCHIVE(0xe149), PUBLIC(0xe80b),
    NOTIFICATIONS(0xe7f5), PALETTE(0xe40a), LOGIN(0xea77), LOGOUT(0xe9ba), REFRESH(0xe5d5),
    OPEN_IN_NEW(0xe89e), ARROW_BACK(0xe5c4), DARK_MODE(0xe51c), LIGHT_MODE(0xe518),
    CHECK_CIRCLE(0xf0be), MORE_VERT(0xe5d4), FAVORITE(0xe87e), PLAY_ARROW(0xe037),
    ACCOUNT_CIRCLE(0xf20b), INFO(0xe88e), CLOSE(0xe5cd), MENU(0xe5d2), BOOKMARKS(0xe98b),
    HISTORY(0xe8b3), LANGUAGE(0xea07), VISIBILITY(0xe8f4), VISIBILITY_OFF(0xe8f5),
    CONTENT_COPY(0xe14d), DOWNLOAD(0xf090),
    SHARE(0xe80d), UPLOAD(0xf09b), DELETE(0xe872), ATTACH_FILE(0xe226),
    CHECK(0xe5ca), ARROW_FORWARD(0xe5c8), EDIT(0xe3c9), DESCRIPTION(0xe873),
    IMAGE(0xe3f4), TUNE(0xe429), GRID_VIEW(0xe9b0), TERMINAL(0xeb8e),
    EXIT_TO_APP(0xe879), BOOKMARK(0xe866), DONE(0xe876), ADD(0xe145)
}
enum class M3EIconSize(val dp: Dp) { INLINE(16.dp), LABEL(20.dp), NAV(24.dp), HERO(32.dp) }

/**
 * Material Symbols 图标：Rounded / Outlined 两套静态实例字体（已按 wght=500, FILL=0, opsz=24 实例化）。
 * 不再走 Android 可变字体 FontVariation 路径，避免部分 ROM 的 Typeface.Builder 解析失败导致启动崩溃；
 * active 态仍用 spring 动画过渡（alpha + tint 由调用方给），不使用 tween。
 */
@Composable
fun M3EIcon(glyph: M3EIconGlyph, modifier: Modifier = Modifier,
            size: M3EIconSize = M3EIconSize.NAV, active: Boolean = false,
            tint: Color = MaterialTheme.colorScheme.onSurface) {
    val a by animateFloatAsState(if (active) 1f else 0.82f,
        spring(stiffness = 300f), label = "m3e-icon-active")
    val family = FontFamily(Font(resId = LocalM3EIconFont.current))
    Text(text = Char(glyph.codepoint).toString(), modifier = modifier.alpha(a), color = tint,
        fontFamily = family, fontSize = with(LocalDensity.current) { size.dp.toSp() },
        textAlign = TextAlign.Center, maxLines = 1)
}
