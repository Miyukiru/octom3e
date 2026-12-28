package io.github.miyukiru.octom3e.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** §3.1 — 全工程唯一允许定义圆角数值的地方（§7：禁止 4/6/10/14dp 等随意半径）。 */
val M3EShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),   // Menu items, list rows
    small = RoundedCornerShape(16.dp),        // Chips, text fields
    medium = RoundedCornerShape(24.dp),       // Cards, dialogs
    large = RoundedCornerShape(28.dp),        // Bottom sheets, expressive containers
    extraLarge = RoundedCornerShape(32.dp)    // Hero cards, featured content
)

/**
 * §3.1 的 full 令牌。
 * androidx.compose.material3.Shapes 只有 5 个字段，没有 full；
 * 用扩展属性让组件仍写 `MaterialTheme.shapes.full`，满足 §1.1 与 §3.2 映射表。
 */
val Shapes.full: Shape
    get() = RoundedCornerShape(percent = 50)

/** §3.2 NavigationBar 的 tray 形态：顶角 large、底角 0dp（映射表明确给出的唯一 0dp 例外）。 */
val Shapes.navigationTray: Shape
    get() = RoundedCornerShape(
        topStart = 28.dp, topEnd = 28.dp,
        bottomStart = 0.dp, bottomEnd = 0.dp
    )
