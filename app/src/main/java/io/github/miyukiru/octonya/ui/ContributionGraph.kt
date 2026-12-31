package io.github.miyukiru.octonya.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.util.ImagePipelines
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 贡献图：参考 Tentako 的 contribution graph widget，用 GitHub 公开的
 * /users/{login}/contributions SVG 片段解析 data-level，再用 Compose Canvas 原生绘制，
 * 因此颜色、圆角、深浅主题与现有视觉体系完全一致，不嵌入网页。
 */
private data class ContributionDay(val date: String, val level: Int)

private fun parseContributions(svg: String): List<ContributionDay> =
    Regex("""<rect\b[^>]*>""", RegexOption.IGNORE_CASE).findAll(svg).mapNotNull { tag ->
        val t = tag.value
        val date = Regex("data-date=\"([^\"]+)\"").find(t)?.groupValues?.get(1) ?: return@mapNotNull null
        val level = Regex("data-level=\"(\\d)\"").find(t)?.groupValues?.get(1)?.toIntOrNull() ?: 0
        ContributionDay(date, level)
    }.toList()

@Composable
fun ContributionGraph(login: String, modifier: Modifier = Modifier) {
    var days by remember(login) { mutableStateOf(emptyList<ContributionDay>()) }
    var failed by remember(login) { mutableStateOf(false) }
    LaunchedEffect(login) {
        if (login.isBlank()) return@LaunchedEffect
        withContext(Dispatchers.IO) {
            val svg = ImagePipelines.fetchText("https://github.com/users/$login/contributions")
            if (svg.isNullOrBlank()) { failed = true; return@withContext }
            val parsed = parseContributions(svg)
            if (parsed.isEmpty()) failed = true else days = parsed
        }
    }
    val accent = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val total = remember(days) { days.sumOf { it.level } }
    val levels = remember(accent, muted) { listOf(
        muted, accent.copy(alpha = 0.32f), accent.copy(alpha = 0.55f),
        accent.copy(alpha = 0.78f), accent) }

    Surface(shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f),
        modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("贡献图", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary)
                Text(if (days.isEmpty()) "" else "$total 次贡献 · 过去一年",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
            Spacer(Modifier.height(10.dp))
            when {
                failed && days.isEmpty() -> Text("贡献数据加载失败，请检查网络。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                days.isEmpty() -> Text("正在加载贡献数据…",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                else -> BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val cols = (days.size + 6) / 7
                    val gap = 2.dp
                    val cellPx = with(androidx.compose.ui.platform.LocalDensity.current) {
                        ((maxWidth - gap * (cols - 1)) / cols).toPx() }
                    val gapPx = with(androidx.compose.ui.platform.LocalDensity.current) { gap.toPx() }
                    Canvas(Modifier.fillMaxWidth().height(
                        with(androidx.compose.ui.platform.LocalDensity.current) {
                            (cellPx * 7 + gapPx * 6).toDp() })) {
                        days.forEachIndexed { i, d ->
                            val col = i / 7; val row = i % 7
                            drawRoundRect(
                                color = levels[d.level.coerceIn(0, 4)],
                                topLeft = Offset(col * (cellPx + gapPx), row * (cellPx + gapPx)),
                                size = Size(cellPx, cellPx),
                                cornerRadius = CornerRadius(cellPx * 0.22f))
                        }
                    }
                }
            }
            if (days.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text("少", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Spacer(Modifier.padding(horizontal = 3.dp))
                    Text("● ● ● ●", style = MaterialTheme.typography.labelSmall, color = accent)
                    Spacer(Modifier.padding(horizontal = 3.dp))
                    Text("多", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
            }
        }
    }
}
