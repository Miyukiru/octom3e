package io.github.miyukiru.octonya.ui.shell

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.theme.LocalSyntaxPalette
import io.github.miyukiru.octonya.theme.SyntaxPalette
import io.github.miyukiru.octonya.ui.components.M3EIcon
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3EIconSize
import io.github.miyukiru.octonya.util.CodeFont
import io.github.miyukiru.octonya.util.highlightCode

/** 外观主题可视化预览：色卡 + 示例控件，随主题/浅色模式/缩放实时变化。 */
@Composable
fun ThemePreviewPanel(modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    Surface(modifier.fillMaxWidth().padding(horizontal = 16.dp)
        .background(Color.Transparent),
        shape = MaterialTheme.shapes.medium, color = cs.surfaceContainer.copy(alpha = 0.6f)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Swatch("主色", cs.primary, Modifier.weight(1f))
                Swatch("表面", cs.surface, Modifier.weight(1f))
                Swatch("容器", cs.surfaceContainer, Modifier.weight(1f))
                Swatch("点缀", cs.tertiary, Modifier.weight(1f))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(32.dp)
                    .background(cs.primary.copy(alpha = 0.2f), MaterialTheme.shapes.extraSmall),
                    contentAlignment = Alignment.Center) {
                    M3EIcon(M3EIconGlyph.PALETTE, size = M3EIconSize.LABEL,
                        tint = cs.primary)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("示例列表行", style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.W600, color = cs.onSurface)
                    Text("当前主题下的正文与辅助文字",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurface.copy(alpha = 0.6f))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ShellButton("主按钮", {}, glyph = M3EIconGlyph.CHECK)
                ShellButton("次级", {}, filled = false, glyph = M3EIconGlyph.STAR)
            }
        }
    }
}

@Composable
private fun Swatch(label: String, color: Color, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier) {
        Box(Modifier.fillMaxWidth().height(28.dp)
            .background(color, MaterialTheme.shapes.extraSmall))
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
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
