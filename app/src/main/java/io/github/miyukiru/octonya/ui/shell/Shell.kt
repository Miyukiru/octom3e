package io.github.miyukiru.octonya.ui.shell

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.theme.full
import io.github.miyukiru.octonya.ui.components.M3EIcon
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3EIconSize

/** 细描边色，所有新组件共用。 */
val Hairline: Color
    @Composable get() = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)

/**
 * 紧凑顶栏：56dp 单行，左侧圆形返回/图标按钮，中间左对齐标题 + 可选副标题，右侧操作槽。
 * 取代原先的「大标题 + 主色短条 + 副标题」页头模板。
 */
@Composable
fun ShellTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingGlyph: M3EIconGlyph? = null,
    onLeading: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        if (leadingGlyph != null) {
            ShellIconButton(leadingGlyph, onClick = onLeading ?: {})
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.W600, maxLines = 1, overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onBackground)
            subtitle?.let {
                Text(it, style = MaterialTheme.typography.labelSmall, maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
            }
        }
        actions()
    }
}

/** 圆形图标按钮，按压弹簧反馈。 */
@Composable
fun ShellIconButton(
    glyph: M3EIconGlyph,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    container: Color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.6f),
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.88f else 1f,
        PageMotion.tactile, label = "icon-btn")
    Surface(onClick = onClick, modifier = modifier.size(36.dp).scale(scale),
        shape = CircleShape, color = container, interactionSource = interaction) {
        Box(contentAlignment = Alignment.Center) {
            M3EIcon(glyph, size = M3EIconSize.LABEL, tint = tint)
        }
    }
}

/** 分组标题：小字、字距、主色圆点，替代原来的卡片标题。 */
@Composable
fun ShellSectionLabel(text: String, modifier: Modifier = Modifier, trailing: String? = null) {
    Row(modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(5.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.W600, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        trailing?.let {
            Spacer(Modifier.weight(1f))
            Text(it, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f))
        }
    }
}

/** 紧凑列表行：36dp 圆形图标容器 + 两行文字 + 尾部信息，行高固定节奏。 */
@Composable
fun ShellListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    glyph: M3EIconGlyph? = null,
    trailing: String? = null,
    onClick: (() -> Unit)? = null
) {
    Row(modifier.fillMaxWidth().padding(horizontal = 16.dp)
        .clip(MaterialTheme.shapes.small)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        if (glyph != null) {
            Box(Modifier.size(36.dp).clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center) {
                M3EIcon(glyph, size = M3EIconSize.LABEL,
                    tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.W600, maxLines = 1, overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface)
            subtitle?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
        trailing?.let {
            Spacer(Modifier.width(8.dp))
            Text(it, style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
        }
    }
}

/** 分组容器：一整块细描边面板，内部行之间只用 1px 分隔，不再每个元素一张卡。 */
@Composable
fun ShellGroup(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(modifier.fillMaxWidth().padding(horizontal = 16.dp)
        .border(1.dp, Hairline, MaterialTheme.shapes.medium),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)) {
        Column { content() }
    }
}

@Composable
fun ShellGroupDivider() = Box(Modifier.fillMaxWidth().height(1.dp)
    .padding(horizontal = 16.dp).background(Hairline))

/** 居中缩小的悬浮 Dock：248dp 宽、56dp 高，4 个等宽图标槽，选中态胶囊指示。 */
@Composable
fun ShellDock(
    count: Int,
    selected: Int,
    modifier: Modifier = Modifier,
    content: @Composable (Int) -> Unit
) {
    Surface(modifier.width(248.dp).height(56.dp)
        .border(1.dp, Hairline, MaterialTheme.shapes.full),
        shape = MaterialTheme.shapes.full,
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f),
        shadowElevation = 8.dp, tonalElevation = 0.dp) {
        Box {
            // 选中指示是唯一一个胶囊，靠 spring 平移到目标槽位，不再是每格硬切背景
            val slots = count.coerceAtLeast(1)
            val frac by animateFloatAsState(
                targetValue = selected.toFloat(),
                PageMotion.tactile, label = "dock-indicator")
            Box(Modifier.fillMaxWidth().height(56.dp)) {
                Box(Modifier.width(248.dp / slots)
                    .height(44.dp)
                    .graphicsLayer { translationX = frac * (248.dp.toPx() / slots) }
                    .clip(MaterialTheme.shapes.full)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.20f))
                    .align(Alignment.CenterStart))
            }
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly) {
                for (i in 0 until count) {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { content(i) }
                }
            }
        }
    }
}

@Composable
fun ShellDockItem(selected: Boolean, glyph: M3EIconGlyph, label: String, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (selected) 1.1f else 1f,
        PageMotion.tactile, label = "dock")
    val indicator = Color.Transparent
    Box(Modifier.size(width = 56.dp, height = 44.dp).scale(scale)
        .clip(MaterialTheme.shapes.full).background(indicator)
        .clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            M3EIcon(glyph, size = M3EIconSize.LABEL, active = selected,
                tint = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            Text(label, style = MaterialTheme.typography.labelSmall,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
        }
    }
}

/** 主按钮：固定 40dp 高，按压弹簧，支持矢量前导图标。 */
@Composable
fun ShellButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = true,
    glyph: M3EIconGlyph? = null
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.95f else 1f,
        PageMotion.tactile, label = "btn")
    val shape = MaterialTheme.shapes.full
    val m = modifier.scale(scale).height(40.dp)
    val content: @Composable () -> Unit = {
        Box(contentAlignment = Alignment.Center) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center) {
                if (glyph != null) {
                    M3EIcon(glyph, size = M3EIconSize.INLINE,
                        tint = if (filled) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.primary)
                    if (label.isNotEmpty()) Spacer(Modifier.width(6.dp))
                }
                if (label.isNotEmpty()) Text(label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (filled) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface)
            }
        }
    }
    if (filled) {
        Surface(onClick = onClick, modifier = m, shape = shape,
            color = MaterialTheme.colorScheme.primary, interactionSource = interaction) { content() }
    } else {
        Surface(onClick = onClick, modifier = m.border(1.dp, Hairline, shape),
            shape = shape, color = Color.Transparent, interactionSource = interaction) { content() }
    }
}

/** 纯图标按钮（胶囊形，矢量图标，无文字）。 */
@Composable
fun ShellIconAction(glyph: M3EIconGlyph, onClick: () -> Unit, modifier: Modifier = Modifier,
                    filled: Boolean = false) =
    ShellButton("", onClick, modifier.widthIn(min = 56.dp), filled, glyph)
