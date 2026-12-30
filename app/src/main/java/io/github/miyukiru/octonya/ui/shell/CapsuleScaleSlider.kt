package io.github.miyukiru.octonya.ui.shell

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * 胶囊刻度滑块：整条胶囊 + 一排等距圆点，当前档位由那颗点本身高亮放大表示。
 *
 * 性能要点：pointerInput 的 key 固定为 Unit，回调与 range 全部走 rememberUpdatedState。
 * 之前用 range 对象作 key，而调用方每帧重组都会新建一个 0.8f..1.3f 对象，
 * 导致手势协程在拖动过程中被反复取消重启 —— 这正是「一卡一卡」的根因。
 * 拖动只更新本地 state，松手才落盘，不会每像素写 DataStore。
 */
@Composable
fun CapsuleScaleSlider(
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onCommit: () -> Unit,
    modifier: Modifier = Modifier,
    steps: Int = 19
) {
    val primary = MaterialTheme.colorScheme.primary
    val trackTint = MaterialTheme.colorScheme.onSurface
    val height = 40.dp
    val state = remember { floatArrayOf(value) }
    state[0] = value

    val start by rememberUpdatedState(range.start)
    val end by rememberUpdatedState(range.endInclusive)
    val stepsNow by rememberUpdatedState(steps)
    val change by rememberUpdatedState(onValueChange)
    val commit by rememberUpdatedState(onCommit)

    Canvas(modifier.fillMaxWidth().height(height)
        .pointerInput(Unit) {
            fun setFromX(x: Float) {
                val pad = 20.dp.toPx()
                val w = (size.width - pad * 2).coerceAtLeast(1f)
                val f = ((x - pad) / w).coerceIn(0f, 1f)
                change(start + (end - start) * f)
            }
            detectTapGestures { p -> setFromX(p.x); commit() }
        }
        .pointerInput(Unit) {
            val pad = 20.dp.toPx()
            detectDragGestures(
                onDragEnd = { commit() },
                onDragCancel = { commit() },
                onDrag = { c, _ ->
                    val w = (size.width - pad * 2).coerceAtLeast(1f)
                    val f = ((c.position.x - pad) / w).coerceIn(0f, 1f)
                    change(start + (end - start) * f)
                })
        }) {
        val pad = 20.dp.toPx()
        val r = height.toPx() / 2
        val w = size.width
        val p = ((state[0] - start) / (end - start)).coerceIn(0f, 1f)
        val thumbX = pad + (w - pad * 2) * p
        val radius = CornerRadius(r, r)
        val dotR = 3.4f.dp.toPx()
        val dotActive = 7f.dp.toPx()
        val count = stepsNow.coerceAtLeast(2)

        // 未完成段：浅灰胶囊；已完成段：主色胶囊
        drawRoundRect(color = trackTint.copy(alpha = 0.10f),
            topLeft = Offset(0f, 0f), size = Size(w, r * 2), cornerRadius = radius)
        drawRoundRect(color = primary,
            topLeft = Offset(0f, 0f),
            size = Size(thumbX + r * 0.35f, r * 2), cornerRadius = radius)

        // 一排等距点，当前档位的那颗放大并加描边，不新增任何额外圆点
        for (i in 0 until count) {
            val x = pad + (w - pad * 2) * i / (count - 1)
            val isCurrent = abs(x - thumbX) < dotActive * 0.75f
            if (isCurrent) {
                drawCircle(color = Color.White, radius = dotActive,
                    center = Offset(x, r))
                drawCircle(color = primary, radius = dotActive - 1.5f.dp.toPx(),
                    center = Offset(x, r))
            } else {
                val done = x < thumbX
                drawCircle(
                    color = if (done) Color.White.copy(alpha = 0.92f)
                    else trackTint.copy(alpha = 0.30f),
                    radius = dotR, center = Offset(x, r))
            }
        }
    }
}
