package io.github.miyukiru.octonya.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** §3.1 全工程唯一允许定义圆角数值的地方。 */
val M3EShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp), small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp), large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp))

/** §4.2 "more expressive" 派生：全部半径 +20%，色板与字族保持不变。 */
val M3EExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(14.4.dp), small = RoundedCornerShape(19.2.dp),
    medium = RoundedCornerShape(28.8.dp), large = RoundedCornerShape(33.6.dp),
    extraLarge = RoundedCornerShape(38.4.dp))

val Shapes.full: Shape get() = RoundedCornerShape(percent = 50)
val Shapes.navigationTray: Shape
    get() = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 0.dp, bottomEnd = 0.dp)
