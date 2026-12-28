package io.github.miyukiru.octom3e.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octom3e.theme.LocalM3EIconFont

/**
 * §6 Material Symbols Integration。
 * 使用 res/font 下的可变字体（子集化后仅含所需字形，保留 FILL/GRAD/opsz/wght 四轴）：
 *   - Catppuccin → ms_rounded_var.ttf (Rounded)
 *   - Dracula    → ms_outlined_var.ttf (Outlined)
 * 字体由 ThemeProvider 通过 LocalM3EIconFont 注入，组件不判断主题名（§1.3）。
 *
 * 码位来自 material-design-icons 官方 codepoints 表。
 */
enum class M3EIconGlyph(val codepoint: Int) {
    HOME(0xe9b2), SEARCH(0xef7a), SETTINGS(0xe8b8), PERSON(0xf0d3),
    STAR(0xf09a), FOLDER(0xe2c7), CODE(0xe86f), CALL_MERGE(0xe0b3),
    ARCHIVE(0xe149), PUBLIC(0xe80b), NOTIFICATIONS(0xe7f5), PALETTE(0xe40a),
    LOGIN(0xea77), LOGOUT(0xe9ba), REFRESH(0xe5d5), OPEN_IN_NEW(0xe89e),
    ARROW_BACK(0xe5c4), DARK_MODE(0xe51c), LIGHT_MODE(0xe518),
    CHECK_CIRCLE(0xf0be), MORE_VERT(0xe5d4), FAVORITE(0xe87e), PLAY_ARROW(0xe037),
    ACCOUNT_CIRCLE(0xf20b), INFO(0xe88e), CLOSE(0xe5cd), MENU(0xe5d2),
    BOOKMARKS(0xe98b), HISTORY(0xe8b3), LANGUAGE(0xea07),
    VISIBILITY(0xe8f4), VISIBILITY_OFF(0xe8f5), CONTENT_COPY(0xe14d), DOWNLOAD(0xf090)
}

/** §6.2 Size tokens: 16dp inline / 20dp label / 24dp nav-button / 32dp hero。 */
enum class M3EIconSize(val dp: Dp) {
    INLINE(16.dp), LABEL(20.dp), NAV(24.dp), HERO(32.dp)
}

@OptIn(ExperimentalTextApi::class)
@Composable
fun M3EIcon(
    glyph: M3EIconGlyph,
    modifier: Modifier = Modifier,
    size: M3EIconSize = M3EIconSize.NAV,
    active: Boolean = false,
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    // §6.2 / §8：weight 与 fill 的过渡必须用 animateFloatAsState + spring，不用 tween。
    val weight by animateFloatAsState(
        targetValue = if (active) 700f else 400f,
        animationSpec = spring(stiffness = 300f),
        label = "m3e-icon-weight"
    )
    val fill by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = spring(stiffness = 300f),
        label = "m3e-icon-fill"
    )

    val family = FontFamily(
        Font(
            resId = LocalM3EIconFont.current,
            variationSettings = FontVariation.Settings(
                FontVariation.Setting("wght", weight),
                FontVariation.Setting("FILL", fill),
                FontVariation.Setting("GRAD", 0f),
                FontVariation.Setting("opsz", 24f)
            )
        )
    )

    Text(
        text = Char(glyph.codepoint).toString(),
        modifier = modifier,
        color = tint,
        fontFamily = family,
        fontSize = with(LocalDensity.current) { size.dp.toSp() },
        textAlign = TextAlign.Center,
        maxLines = 1
    )
}
