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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

/**
 * 胶囊刻度滑块：整条胶囊底色，等距圆点刻度，当前档位是大白圆 thumb。
 * 拖动只在本地 state 更新，松手才 onCommit 落盘，避免每次像素变化都写 DataStore 引起卡顿。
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
                onDragStart = { },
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

        // 未完成段：浅色半透明胶囊
        drawRoundRect(color = trackTint.copy(alpha = 0.10f),
            topLeft = Offset(0f, 0f), size = androidx.compose.ui.geometry.Size(w, r * 2),
            cornerRadius = radius)
        // 已完成段：主色胶囊
        drawRoundRect(color = primary,
            topLeft = Offset(0f, 0f),
            size = androidx.compose.ui.geometry.Size(thumbX + r * 0.4f, r * 2),
            cornerRadius = radius)

        // 等距刻度点
        val dotR = 3.2f.dp.toPx()
        val dotBig = 9f.dp.toPx()
        for (i in 0 until steps) {
            val x = pad + (w - pad * 2) * i / (steps - 1).coerceAtLeast(1)
            if (kotlin.math.abs(x - thumbX) < dotBig * 0.8f) continue
            val done = x < thumbX
            drawCircle(
                color = if (done) Color.White.copy(alpha = 0.9f)
                else trackTint.copy(alpha = 0.28f),
                radius = dotR, center = Offset(x, r))
        }
        // 当前档位：大白色圆点
        drawCircle(color = Color.White, radius = dotBig, center = Offset(thumbX, r))
    }
}
