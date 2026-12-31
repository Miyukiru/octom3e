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
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.data.AppSettings
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.ShellIconButton
import io.github.miyukiru.octonya.util.ImagePipelines
import io.github.miyukiru.octonya.util.mirrorUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 贡献图：参考 Tentako 的 contribution graph widget，用 GitHub 公开的
 * /users/{login}/contributions 片段解析 data-level，再用 Compose Canvas 原生绘制，
 * 颜色、圆角、深浅主题与现有视觉体系完全一致，不嵌入网页。
 *
 * 注意：GitHub 2026 起把日历从 <rect> SVG 换成了 <td> HTML 网格，
 * 只认 <rect> 会解析出 0 格 → 误报「加载失败」，所以这里两种标签都吃。
 */
private data class ContributionDay(val date: String, val level: Int)
private data class ContributionData(val days: List<ContributionDay>, val total: Int)

private val CELL_TAG = Regex("""<(?:rect|td)\b[^>]*>""", RegexOption.IGNORE_CASE)
private val DATE_ATTR = Regex("data-date=\"([^\"]+)\"")
private val LEVEL_ATTR = Regex("data-level=\"(\\d+)\"")
private val TOTAL_TEXT = Regex("""(\d[\d,]*)\s*contributions?\s*in the last year""",
    RegexOption.IGNORE_CASE)

private fun parseContributions(html: String): ContributionData {
    val days = CELL_TAG.findAll(html).mapNotNull { tag ->
        val t = tag.value
        val date = DATE_ATTR.find(t)?.groupValues?.get(1) ?: return@mapNotNull null
        val level = LEVEL_ATTR.find(t)?.groupValues?.get(1)?.toIntOrNull() ?: 0
        ContributionDay(date, level)
    }.toList()
    val total = TOTAL_TEXT.find(html)?.groupValues?.get(1)?.replace(",", "")?.toIntOrNull()
        ?: days.sumOf { it.level }
    return ContributionData(days, total)
}

@Composable
fun ContributionGraph(login: String, settings: AppSettings, modifier: Modifier = Modifier) {
    var data by remember(login) { mutableStateOf<ContributionData?>(null) }
    var failed by remember(login) { mutableStateOf(false) }
    var attempt by remember(login) { mutableIntStateOf(0) }
    LaunchedEffect(login, attempt) {
        if (login.isBlank()) return@LaunchedEffect
        failed = false
        withContext(Dispatchers.IO) {
            val base = "https://github.com/users/$login/contributions"
            val mirrored = mirrorUrl(base, settings)
            val candidates = listOf(base, mirrored).distinct()
            var ok: ContributionData? = null
            for (u in candidates) {
                val html = ImagePipelines.fetchText(u, browser = true) ?: continue
                val parsed = parseContributions(html)
                if (parsed.days.isNotEmpty()) { ok = parsed; break }
            }
            if (ok == null) failed = true else { data = ok; failed = false }
        }
    }
    val accent = MaterialTheme.colorScheme.primary
    val muted = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val levels = remember(accent, muted) { listOf(
        muted, accent.copy(alpha = 0.32f), accent.copy(alpha = 0.55f),
        accent.copy(alpha = 0.78f), accent) }

    Surface(shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f),
        modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("贡献图", style = MaterialTheme.typography.labelLarge,
                    color = accent)
                Row {
                    data?.let {
                        Text("${it.total} 次贡献 · 过去一年",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.padding(end = 6.dp))
                    }
                    if (failed || data != null) ShellIconButton(M3EIconGlyph.REFRESH,
                        modifier = Modifier.size(28.dp)) { attempt++ }
                }
            }
            Spacer(Modifier.height(10.dp))
            when {
                failed && data == null -> Text("贡献数据加载失败，点右上角重试或检查网络。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                data == null -> Text("正在加载贡献数据…",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                else -> BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val days = data!!.days
                    val cols = (days.size + 6) / 7
                    val gap = 2.dp
                    val density = LocalDensity.current
                    val cellPx = with(density) { ((maxWidth - gap * (cols - 1)) / cols).toPx() }
                    val gapPx = with(density) { gap.toPx() }
                    Canvas(Modifier.fillMaxWidth().height(
                        with(density) { (cellPx * 7 + gapPx * 6).toDp() })) {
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
            if (data != null) {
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
