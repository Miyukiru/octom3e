package io.github.miyukiru.octom3e.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * §4.2 覆盖项。
 * 字族按 §4.1 应为 Geist/Inter（Catppuccin Display）、JetBrains Mono（Dracula Display / Code）。
 * 接入方式：把可变字体放进 res/font/ 后替换下方 FontFamily 常量；
 * 组件侧不出现任何字族判断，仍只读 MaterialTheme.typography.*。
 */
val M3EDisplayFamily: FontFamily = FontFamily.Default      // → Geist / Inter / JetBrains Mono
val M3EBodyFamily: FontFamily = FontFamily.Default         // → Inter / Roboto

private val displayStyle = TextStyle(fontFamily = M3EDisplayFamily)

val M3ETypography = Typography(
    headlineLarge = displayStyle.copy(
        fontSize = 36.sp,
        lineHeight = 39.6.sp,          // 1.1
        fontWeight = FontWeight.W700
    ),
    headlineMedium = displayStyle.copy(
        fontSize = 30.sp,
        lineHeight = 34.5.sp,          // 1.15
        fontWeight = FontWeight.W600
    ),
    titleLarge = displayStyle.copy(
        fontSize = 24.sp,
        fontWeight = FontWeight.W600
    ),
    bodyMedium = TextStyle(
        fontFamily = M3EBodyFamily,
        fontSize = 14.sp,
        fontWeight = FontWeight.W500   // 深色背景可读性增强
    ),
    labelMedium = TextStyle(
        fontFamily = M3EBodyFamily,
        fontSize = 12.sp,
        fontWeight = FontWeight.W500,
        letterSpacing = 0.5.sp
        // uppercase 由组件对文案调用 uppercase() 实现，非 TextStyle 能力
    )
)

/**
 * §4.2 "more expressive" 规则：headline 放大 10%、圆角放大 20%，
 * 色板与字族保持不变。圆角放大需新增一组派生 Shapes，不要在组件里直接写 dp。
 */
