package io.github.miyukiru.octonya.ui.shell

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay

/**
 * 全应用统一的动效规格：低刚度 + 近临界阻尼的 spring，比高刚度弹簧更「顺」不「弹跳」。
 * 页面/主题/弹层/列表共用同一套物理参数，避免各处节奏不一致显得像拼凑。
 */
object PageMotion {
    /** 位移/缩放：柔和、连续、无回弹。 */
    val soft = spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 220f)
    /** 淡入淡出稍快，避免拖影。 */
    val fade = spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 340f)
    /** 按压/选中反馈：无回弹，避免切换时出现讨厌的弹跳。 */
    val tactile = spring<Float>(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 340f)
    /** 位移用的 IntOffset spring。 */
    val offset = spring<androidx.compose.ui.unit.IntOffset>(
        dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 220f)
    /** 页面切换单程时长感（spring 无 duration，用刚度表达），列表交错步长。 */
    const val STAGGER_STEP_MS = 26
    const val STAGGER_MAX_MS = 210
}

/**
 * 列表/卡片交错入场：淡入 + 上移 + 极轻微放大，按 index 递增延迟。
 * 比整列一起出现有层次，也不会像木头一样瞬间跳出来。
 */
@Composable
fun Modifier.staggerReveal(index: Int): Modifier {
    var shown by remember(index) { mutableStateOf(false) }
    LaunchedEffect(index) {
        delay((index * PageMotion.STAGGER_STEP_MS)
            .coerceAtMost(PageMotion.STAGGER_MAX_MS).toLong())
        shown = true
    }
    val a by animateFloatAsState(if (shown) 1f else 0f,
        PageMotion.soft, label = "stagger")
    return this.graphicsLayer {
        alpha = a
        translationY = (1f - a) * 20f
        scaleX = 0.985f + 0.015f * a
        scaleY = 0.985f + 0.015f * a
    }
}
