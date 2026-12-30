package io.github.miyukiru.octonya.ui.shell

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.theme.full
import io.github.miyukiru.octonya.ui.components.M3EIcon
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3EIconSize
import io.github.miyukiru.octonya.ui.shell.PageMotion

/**
 * 底部弹出面板：带把手、标题、分页标签、可滚动内容、底部操作区。
 * 取代原 AlertDialog + FilterChip 的「关于」模板；spring 升入动画。
 */
@Composable
fun AppSheet(
    title: String,
    onDismiss: () -> Unit,
    tabs: List<String> = emptyList(),
    tabGlyphs: List<M3EIconGlyph> = emptyList(),
    selectedTab: Int = 0,
    onTabSelected: ((Int) -> Unit)? = null,
    bottomBar: @Composable () -> Unit = {},
    content: @Composable () -> Unit
) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val p by animateFloatAsState(if (shown) 1f else 0f,
        PageMotion.soft, label = "sheet")
    Box(Modifier.fillMaxSize()
        .background(Color.Black.copy(alpha = 0.62f * p))
        .clickable(onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter) {
        Surface(
            // 弹层本身必须完全不透明：只做位移入场，不对整体套 alpha，
            // 否则动画期间/重组时底层页面文字会透上来重叠，声明内容看不清。
            modifier = Modifier.fillMaxWidth()
                .graphicsLayer {
                    translationY = (1f - p) * 500f
                    scaleX = 0.97f + 0.03f * p
                    scaleY = 0.97f + 0.03f * p
                }
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 1f))
                .clickable { /* 消费点击，避免穿透到遮罩导致误关 */ }
                .heightIn(max = 620.dp),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(
                topStart = 28.dp, topEnd = 28.dp, bottomStart = 0.dp, bottomEnd = 0.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 1f),
            shadowElevation = 0.dp, tonalElevation = 0.dp) {
            Column {
                // 把手
                Box(Modifier.size(width = 36.dp, height = 4.dp)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f), CircleShape)
                    .align(Alignment.CenterHorizontally)
                    .then(Modifier.padding(top = 12.dp)))
                Spacer(Modifier.height(12.dp))
                Text(title, style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.W600,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 22.dp))
                Spacer(Modifier.height(12.dp))
                if (tabs.isNotEmpty()) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        tabs.forEachIndexed { i, t ->
                            val on = i == selectedTab
                            Surface(shape = MaterialTheme.shapes.full,
                                color = if (on) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                else Color.Transparent,
                                modifier = Modifier.height(32.dp),
                                onClick = { onTabSelected?.invoke(i) }) {
                                Row(verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp)) {
                                    tabGlyphs.getOrNull(i)?.let { g ->
                                        M3EIcon(g, size = M3EIconSize.INLINE,
                                            tint = if (on) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                        Spacer(Modifier.width(6.dp))
                                    }
                                    Text(t, style = MaterialTheme.typography.labelMedium,
                                        color = if (on) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
                Column(Modifier.fillMaxWidth().weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 16.dp)) {
                    content()
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
                Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                    bottomBar()
                }
            }
        }
    }
}

/**
 * 弹层底部统一操作条：一个分组框内等宽 N 格，1px 分隔线，
 * 每格都是「矢量图标 + 文字」同一风格，无实心/描边差异、无嵌套椭圆框。
 */
@Composable
fun SheetActionRow(
    actions: List<Triple<String, M3EIconGlyph, () -> Unit>>,
    /** 按位置控制是否可点（用于高危操作的二次验证门槛），默认全部可用。 */
    enabled: (Int) -> Boolean = { true }
) {
    ShellGroup {
        Row(Modifier.fillMaxWidth().height(48.dp)) {
            actions.forEachIndexed { i, (label, glyph, onClick) ->
                if (i > 0) Box(Modifier.width(1.dp).height(48.dp).background(Hairline))
                val on = enabled(i)
                Row(Modifier.weight(1f).fillMaxHeight()
                    .clickable(enabled = on, onClick = onClick),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center) {
                    M3EIcon(glyph, size = M3EIconSize.INLINE,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = if (on) 1f else 0.38f))
                    Spacer(Modifier.width(8.dp))
                    Text(label, style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (on) 1f else 0.38f))
                }
            }
        }
    }
}
