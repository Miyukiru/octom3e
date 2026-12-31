package io.github.miyukiru.octonya.ui.shell

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.IntOffset
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.theme.full
import io.github.miyukiru.octonya.ui.components.M3EIcon
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3EIconSize
import coil.compose.AsyncImage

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
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ShellListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    glyph: M3EIconGlyph? = null,
    trailing: String? = null,
    /** 标题前的小状态标签，如「公开」「私密」。 */
    badge: String? = null,
    /** 圆形用户头像；给定时替代左侧方块矢量图标。 */
    avatar: String? = null,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null
) {
    Row(modifier.fillMaxWidth().padding(horizontal = 16.dp)
        .clip(MaterialTheme.shapes.small)
        .then(when {
            onLongClick != null -> Modifier.combinedClickable(
                onClick = onClick ?: {}, onLongClick = onLongClick)
            onClick != null -> Modifier.clickable(onClick = onClick)
            else -> Modifier
        })
        .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        when {
            !avatar.isNullOrBlank() -> {
                AsyncImage(model = avatar, contentDescription = null,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.size(36.dp).clip(CircleShape))
                Spacer(Modifier.width(12.dp))
            }
            glyph != null -> {
                Box(Modifier.size(36.dp).clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center) {
                    M3EIcon(glyph, size = M3EIconSize.LABEL,
                        tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.width(12.dp))
            }
        }
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (badge != null) {
                    Surface(shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)) {
                        Text(badge, style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                }
                Text(title, style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.W600, maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f, fill = false))
            }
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

/**
 * 居中缩小的悬浮 Dock（液态玻璃版）：248dp 宽、56dp 高，4 个等宽图标槽。
 * 参考 Glasmio / MeiloX / HyperPods-X 的 iOS 27 Liquid Glass 观感，用 Compose 原生近似：
 * 半透明玻璃基底 + 顶部高光弧线 + 底部内阴影 + 随胶囊位置移动的折射光带；
 * 选中胶囊是可拖动的滑动玻璃片，拖动时轻微横向拉伸（表面张力感），松手无回弹吸附。
 * 形状、对齐、点击与拖动交互保持原状。
 */
@Composable
fun ShellDock(
    count: Int,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (Int) -> Unit
) {
    val slots = count.coerceAtLeast(1)
    // 五槽（新增「写代码」）时适度加宽，图标与文字不与玻璃胶囊挤在一起
    val dockWidth = if (slots >= 5) 300.dp else 248.dp
    val scope = rememberCoroutineScope()
    val pos = remember { Animatable(selected.toFloat()) }
    val stretch = remember { Animatable(1f) }
    var dragging by remember { mutableStateOf(false) }
    // pointerInput 的 key 只有 slots，不会因 selected/onSelect 变化重启；
    // 直接引用会让闭包永远持有首次组合时的快照（selected 恒为 0、onSelect 指向旧 lambda）。
    val currentOnSelect by rememberUpdatedState(onSelect)
    // 同步记录最后一次拖动位置。snapTo 是 suspend 且异步启动，松手时直接读 pos.value
    // 会拿到滞后值（尤其一口气滑到最左「我的」槽）；拖动累加也改用此值，不依赖异步结果。
    var lastDragPos by remember { mutableStateOf(selected.toFloat()) }
    val primary = MaterialTheme.colorScheme.primary
    val base = MaterialTheme.colorScheme.surfaceContainer
    val light = base.luminance() > 0.5f
    // 深色下大 alpha 的白色高光/折射光带会糊成一层灰雾，玻璃反而不通透；
    // 改为主色微染 + 低不透明度，浅色维持原来的明亮质感。
    val glassTop = if (light) Color.White.copy(alpha = 0.24f) else primary.copy(alpha = 0.10f)
    val glassMid = base.copy(alpha = if (light) 0.52f else 0.40f)
    val glassBottom = base.copy(alpha = if (light) 0.78f else 0.58f)
    val rimAlpha = if (light) 0.22f else 0.09f
    val highlightAlpha = if (light) 0.55f else 0.18f
    val refractAlpha = if (light) 0.20f else 0.07f
    val bottomShade = if (light) 0.14f else 0.30f
    val capsuleTop = if (light) 0.30f else 0.14f
    val capsuleRim = if (light) 0.62f else 0.24f
    val capsuleSpot = if (light) 0.34f else 0.13f

    LaunchedEffect(selected) {
        if (!dragging) pos.animateTo(selected.toFloat(), PageMotion.soft)
    }

    Surface(modifier.width(dockWidth).height(56.dp)
        .border(1.dp, Color.White.copy(alpha = rimAlpha), MaterialTheme.shapes.full),
        shape = MaterialTheme.shapes.full,
        color = Color.Transparent,
        shadowElevation = 8.dp, tonalElevation = 0.dp) {
        Box(Modifier.fillMaxSize()
            .clip(MaterialTheme.shapes.full)
            .background(Brush.verticalGradient(listOf(glassTop, glassMid, glassBottom)))
            // 顶部高光弧线 + 底部内阴影 + 跟随胶囊移动的折射光带
            .drawBehind {
                val r = CornerRadius(size.height / 2f, size.height / 2f)
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(
                        Color.White.copy(alpha = highlightAlpha), Color.Transparent)),
                    cornerRadius = r, style = Stroke(width = 1.2f.dp.toPx()))
                val slotPx = size.width / slots
                val cx = (pos.value + 0.5f) * slotPx
                drawRoundRect(
                    brush = Brush.radialGradient(
                        listOf(Color.White.copy(alpha = refractAlpha), Color.Transparent),
                        center = Offset(cx, size.height * 0.12f),
                        radius = slotPx * 1.35f),
                    cornerRadius = r)
                drawLine(
                    brush = Brush.horizontalGradient(listOf(
                        Color.Transparent, Color.Black.copy(alpha = bottomShade), Color.Transparent)),
                    start = Offset(0f, size.height - 1f),
                    end = Offset(size.width, size.height - 1f),
                    strokeWidth = 1.5f.dp.toPx())
            }
            .pointerInput(slots) {
                val slotPx = dockWidth.toPx() / slots
                fun settle() {
                    val target = lastDragPos.roundToInt().coerceIn(0, slots - 1)
                    dragging = false
                    scope.launch { stretch.animateTo(1f, PageMotion.soft) }
                    // 自己启动吸附动画，不依赖 LaunchedEffect(selected) 是否被触发；
                    // 无条件切页（onSelect 对同值幂等），彻底绕开「闭包里 selected 是旧值」
                    // 造成的 target != selected 误判——这正是滑到「我的」不跳转的根因。
                    scope.launch { pos.animateTo(target.toFloat(), PageMotion.soft) }
                    currentOnSelect(target)
                }
                detectHorizontalDragGestures(
                    onDragStart = { dragging = true; lastDragPos = pos.value },
                    onDragEnd = { settle() },
                    // 滑到最左槽时手指贴近屏幕边缘，部分 ROM 会派发 cancel 而非 end；
                    // 与 end 走同一个 settle()，按手指位置吸附并切页。
                    onDragCancel = { settle() },
                    onHorizontalDrag = { _, dx ->
                        val next = (lastDragPos + dx / slotPx)
                            .coerceIn(0f, (slots - 1).toFloat())
                        lastDragPos = next
                        scope.launch {
                            pos.snapTo(next)
                            // 表面张力：拖动越快玻璃片越被拉长一点，上限 7%
                            stretch.snapTo((1f + kotlin.math.abs(dx) / slotPx * 0.55f)
                                .coerceAtMost(1.07f))
                        }
                    })
            }) {
            // 玻璃胶囊与图标槽共用同一套「dockWidth/slots」坐标系，中心严格重合。
            Box(Modifier.width(dockWidth / slots).height(44.dp)
                .align(Alignment.CenterStart)
                .offset { IntOffset((pos.value * (dockWidth.toPx() / slots)).roundToInt(), 0) }
                .graphicsLayer { scaleX = stretch.value; scaleY = 1f }
                .clip(MaterialTheme.shapes.full)
                .background(Brush.verticalGradient(listOf(
                    Color.White.copy(alpha = capsuleTop),
                    primary.copy(alpha = 0.24f),
                    primary.copy(alpha = 0.12f))))
                .drawBehind {
                    val r = CornerRadius(size.height / 2f, size.height / 2f)
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(
                            Color.White.copy(alpha = capsuleRim), Color.Transparent)),
                        cornerRadius = r, style = Stroke(width = 1.1f.dp.toPx()))
                    // 胶囊内部折射亮斑，随槽间进度轻微视差移动
                    val frac = pos.value - kotlin.math.floor(pos.value)
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            listOf(Color.White.copy(alpha = capsuleSpot), Color.Transparent),
                            center = Offset(size.width * (0.28f + 0.44f * frac), 0f),
                            radius = size.width * 0.9f),
                        cornerRadius = r)
                })
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                for (i in 0 until slots) {
                    Box(Modifier.weight(1f).fillMaxSize(),
                        contentAlignment = Alignment.Center) { content(i) }
                }
            }
        }
    }
}

@Composable
fun ShellDockItem(selected: Boolean, glyph: M3EIconGlyph, label: String, onClick: () -> Unit) {
    val scale by animateFloatAsState(if (selected) 1.08f else 1f,
        PageMotion.tactile, label = "dock")
    Box(Modifier.fillMaxSize().clip(MaterialTheme.shapes.full)
        .clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.scale(scale)) {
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
    // 全应用按钮统一为同一套外观：无实心紫色背景，透明容器 + 细描边 +
    // 主色矢量图标 + 普通文字色。filled 参数保留以兼容既有调用点，但不再造成风格分叉。
    Surface(onClick = onClick,
        modifier = modifier.scale(scale).height(40.dp).border(1.dp, Hairline, shape),
        shape = shape, color = Color.Transparent, interactionSource = interaction) {
        Box(contentAlignment = Alignment.Center) {
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center) {
                if (glyph != null) {
                    M3EIcon(glyph, size = M3EIconSize.INLINE,
                        tint = MaterialTheme.colorScheme.primary)
                    if (label.isNotEmpty()) Spacer(Modifier.width(6.dp))
                }
                if (label.isNotEmpty()) Text(label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

/** 纯图标按钮（胶囊形，矢量图标，无文字）。 */
@Composable
fun ShellIconAction(glyph: M3EIconGlyph, onClick: () -> Unit, modifier: Modifier = Modifier,
                    filled: Boolean = false) =
    ShellButton("", onClick, modifier.widthIn(min = 56.dp), filled, glyph)

