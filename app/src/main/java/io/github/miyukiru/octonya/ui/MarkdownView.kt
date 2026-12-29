package io.github.miyukiru.octonya.ui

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import io.github.miyukiru.octonya.theme.LocalSyntaxPalette
import io.github.miyukiru.octonya.theme.full
import io.github.miyukiru.octonya.util.CodeFont
import io.github.miyukiru.octonya.util.MdBlock
import io.github.miyukiru.octonya.util.highlightCode
import io.github.miyukiru.octonya.util.inlineSpan
import io.github.miyukiru.octonya.util.parseMarkdown

/** README 渲染：按 Markdown 块分别排版，代码块独立铺底 + 等宽高亮，标题/列表/引用各有层级。 */
@Composable
fun MarkdownView(src: String, modifier: Modifier = Modifier) {
    val blocks = remember(src) { parseMarkdown(src) }
    val palette = LocalSyntaxPalette.current
    val fg = MaterialTheme.colorScheme.onSurface
    val accent = MaterialTheme.colorScheme.primary
    val codeBg = MaterialTheme.colorScheme.surfaceContainer
    val inline: @Composable (String) -> Unit = { text ->
        Text(buildAnnotatedString { inlineSpan(text, fg, accent, codeBg) },
            style = MaterialTheme.typography.bodyMedium, color = fg)
    }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        blocks.forEach { block ->
            when (block) {
                is MdBlock.Heading -> {
                    val style = when (block.level) {
                        1 -> MaterialTheme.typography.headlineMedium
                        2 -> MaterialTheme.typography.titleLarge
                        3 -> MaterialTheme.typography.titleMedium
                        else -> MaterialTheme.typography.titleSmall
                    }
                    Column {
                        if (block.level <= 2) {
                            Box(Modifier.size(width = 28.dp, height = 3.dp)
                                .background(accent, MaterialTheme.shapes.full))
                            Spacer(Modifier.height(6.dp))
                        }
                        Text(block.text, style = style, color = accent)
                    }
                }
                is MdBlock.Paragraph -> inline(block.text)
                is MdBlock.Code -> Surface(
                    shape = MaterialTheme.shapes.small, color = palette.bg,
                    modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        if (block.language.isNotBlank()) {
                            Text(block.language, style = MaterialTheme.typography.labelMedium,
                                color = accent, fontFamily = CodeFont)
                            Spacer(Modifier.height(6.dp))
                        }
                        Text(text = highlightCode(block.text, palette), fontFamily = CodeFont,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.horizontalScroll(rememberScrollState()))
                    }
                }
                is MdBlock.ListItem -> Row(verticalAlignment = Alignment.Top) {
                    Text(if (block.ordered) "${block.index}." else "•",
                        style = MaterialTheme.typography.bodyMedium, color = accent,
                        modifier = Modifier.padding(end = 8.dp))
                    Box(Modifier.weight(1f)) { inline(block.text) }
                }
                is MdBlock.Quote -> Row {
                    Box(Modifier.size(width = 3.dp, height = 40.dp)
                        .background(accent.copy(alpha = 0.6f), MaterialTheme.shapes.full))
                    Spacer(Modifier.size(10.dp))
                    Text(buildAnnotatedString { inlineSpan(block.text, fg, accent, codeBg) },
                        style = MaterialTheme.typography.bodyMedium,
                        color = fg.copy(alpha = 0.75f))
                }
                is MdBlock.Rule -> Box(Modifier.fillMaxWidth().height(1.dp)
                    .background(fg.copy(alpha = 0.15f)))
                is MdBlock.Image -> AsyncImage(model = block.url, contentDescription = block.alt,
                    modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
