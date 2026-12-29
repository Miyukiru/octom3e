package io.github.miyukiru.octonya.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.miyukiru.octonya.R

/** §4.1 Code / Monospace = JetBrains Mono，已打包静态 Regular 供代码预览使用。 */
val M3ECodeFamily: FontFamily = FontFamily(Font(R.font.jetbrains_mono_regular))
val M3EDisplayFamily: FontFamily = FontFamily.Default
val M3EBodyFamily: FontFamily = FontFamily.Default

private val display = TextStyle(fontFamily = M3EDisplayFamily)

val M3ETypography = Typography(
    headlineLarge = display.copy(fontSize = 36.sp, lineHeight = 39.6.sp, fontWeight = FontWeight.W700),
    headlineMedium = display.copy(fontSize = 30.sp, lineHeight = 34.5.sp, fontWeight = FontWeight.W600),
    titleLarge = display.copy(fontSize = 24.sp, fontWeight = FontWeight.W600),
    bodyMedium = TextStyle(fontFamily = M3EBodyFamily, fontSize = 14.sp, fontWeight = FontWeight.W500),
    labelMedium = TextStyle(fontFamily = M3EBodyFamily, fontSize = 12.sp,
        fontWeight = FontWeight.W500, letterSpacing = 0.5.sp),
    bodySmall = TextStyle(fontFamily = M3ECodeFamily, fontSize = 12.sp))

/** §4.2 "more expressive" 派生：headline 字号 +10%，字族不变。 */
val M3EExpressiveTypography = Typography(
    headlineLarge = display.copy(fontSize = 39.6.sp, lineHeight = 43.6.sp, fontWeight = FontWeight.W700),
    headlineMedium = display.copy(fontSize = 33.sp, lineHeight = 38.sp, fontWeight = FontWeight.W600),
    titleLarge = display.copy(fontSize = 26.4.sp, fontWeight = FontWeight.W600),
    bodyMedium = M3ETypography.bodyMedium, labelMedium = M3ETypography.labelMedium,
    bodySmall = M3ETypography.bodySmall)
