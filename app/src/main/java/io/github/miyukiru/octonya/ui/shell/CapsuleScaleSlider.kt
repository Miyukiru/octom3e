package io.github.miyukiru.octonya.ui.shell

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
 * 不再额外叠一个大白圆 thumb（点已经在那了，重复添加很难看）。
 * 拖动只更新本地 state，松手才 onCommit 落盘，避免每次像素变化都写 DataStore 引起卡顿。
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

    Canvas(modifier.fillMaxWidth().height(height)
        .pointerInput(range, steps) {
            fun setFromX(x: Float) {
                val pad = 20.dp.toPx()
                val w = (size.width - pad * 2).coerceAtLeast(1f)
                val f = ((x - pad) / w).coerceIn(0f, 1f)
                onValueChange(range.start + (range.endInclusive - range.start) * f)
            }
            detectTapGestures { p -> setFromX(p.x); onCommit() }
        }
        .pointerInput(range, steps) {
            val pad = 20.dp.toPx()
            detectDragGestures(
                onDragEnd = { onCommit() },
                onDragCancel = { onCommit() },
                onDrag = { change, _ ->
                    val w = (size.width - pad * 2).coerceAtLeast(1f)
                    val f = ((change.position.x - pad) / w).coerceIn(0f, 1f)
                    onValueChange(range.start + (range.endInclusive - range.start) * f)
                })
        }) {
        val pad = 20.dp.toPx()
        val r = height.toPx() / 2
        val w = size.width
        val p = ((state[0] - range.start) /
            (range.endInclusive - range.start)).coerceIn(0f, 1f)
        val thumbX = pad + (w - pad * 2) * p
        val radius = CornerRadius(r, r)
        val dotR = 3.4f.dp.toPx()
        val dotActive = 7f.dp.toPx()
        val count = steps.coerceAtLeast(2)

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
