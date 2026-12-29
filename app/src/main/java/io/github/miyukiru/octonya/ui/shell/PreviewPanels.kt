package io.github.miyukiru.octonya.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.theme.LocalSyntaxPalette
import io.github.miyukiru.octonya.theme.SyntaxPalette
import io.github.miyukiru.octonya.ui.components.M3EIcon
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3EIconSize
import io.github.miyukiru.octonya.util.CodeFont
import io.github.miyukiru.octonya.util.highlightCode

/**
 * 主题预览：一张「拟真的小应用卡片」，直接展示当前主题下的顶栏、列表行、按钮与配色层次。
 * 不再用横排色卡，预览本身就是界面缩略版，切换主题时一眼能看出差别。
 */
@Composable
fun ThemePreviewPanel(modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Surface(modifier.fillMaxWidth().padding(horizontal = 16.dp)
        .border(1.dp, Hairline, MaterialTheme.shapes.medium),
        shape = MaterialTheme.shapes.medium,
        color = cs.background.copy(alpha = 1f)) {
        Column {
            // 迷你顶栏
            Row(Modifier.fillMaxWidth().height(38.dp)
                .background(cs.surfaceContainer.copy(alpha = 0.75f))
                .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(18.dp).clip(CircleShape)
                    .background(cs.primary.copy(alpha = 0.85f)))
                Spacer(Modifier.width(8.dp))
                Text("OctoNya", style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.W600, color = cs.onSurface)
                Spacer(Modifier.weight(1f))
                M3EIcon(M3EIconGlyph.SETTINGS, size = M3EIconSize.INLINE,
                    tint = cs.onSurface.copy(alpha = 0.6f))
            }
            Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // 一条拟真列表行
                Surface(shape = MaterialTheme.shapes.small,
                    color = cs.surface.copy(alpha = 1f)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(28.dp).clip(MaterialTheme.shapes.extraSmall)
                            .background(cs.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center) {
                            M3EIcon(M3EIconGlyph.FOLDER, size = M3EIconSize.INLINE,
                                tint = cs.primary)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Box(Modifier.width(96.dp).height(7.dp).clip(CircleShape)
                                .background(cs.onSurface.copy(alpha = 0.75f)))
                            Spacer(Modifier.height(5.dp))
                            Box(Modifier.width(140.dp).height(5.dp).clip(CircleShape)
                                .background(cs.onSurface.copy(alpha = 0.28f)))
                        }
                        M3EIcon(M3EIconGlyph.STAR, size = M3EIconSize.INLINE,
                            tint = cs.tertiary)
                    }
                }
                // 按钮与强调色
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    // 纯矢量图标按钮，不显示文字，避免预览里出现别扭的小字
                    ShellIconAction(M3EIconGlyph.CHECK, {}, filled = true)
                    Box(Modifier.size(32.dp).clip(CircleShape)
                        .background(cs.tertiary.copy(alpha = 0.85f)))
                    Box(Modifier.size(32.dp).clip(CircleShape)
                        .background(cs.secondary.copy(alpha = 0.85f)))
                    Spacer(Modifier.weight(1f))
                    Text("#" +
                        (cs.primary.red * 255).toInt().toString(16).padStart(2, '0').uppercase() +
                        (cs.primary.green * 255).toInt().toString(16).padStart(2, '0').uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = CodeFont,
                        color = cs.onSurface.copy(alpha = 0.4f))
                }
            }
        }
    }
}

private const val SAMPLE = """// 语法高亮实时预览
data class Repo(val name: String, val stars: Int = 0)
fun greet(repo: Repo): String {
    val lang = "Kotlin"
    return "${'$'}{repo.name} · ${'$'}{repo.stars} ★ · ${'$'}lang"
}"""

/** 代码语法高亮可视化预览：用当前所选预设与等宽字体渲染示例代码。 */
@Composable
fun SyntaxPreviewPanel(modifier: Modifier = Modifier,
                       palette: SyntaxPalette = LocalSyntaxPalette.current) {
    Surface(modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = MaterialTheme.shapes.medium, color = palette.bg) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                M3EIcon(M3EIconGlyph.CODE, size = M3EIconSize.INLINE,
                    tint = palette.keyword)
                Spacer(Modifier.width(6.dp))
                Text("sample.kt", fontFamily = CodeFont,
                    style = MaterialTheme.typography.labelSmall, color = palette.comment)
            }
            Spacer(Modifier.height(8.dp))
            Text(highlightCode(SAMPLE, palette), fontFamily = CodeFont,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.horizontalScroll(rememberScrollState()))
        }
    }
}
