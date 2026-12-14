package com.aleft.app.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** 仪表数字统一使用等宽字体，避免计时/里程数字跳位（UI_DESIGN §3）。 */
val ALeftMonoFamily: FontFamily = FontFamily.Monospace

val ALeftTypography = Typography(
    displayLarge = TextStyle(ALeftMonoFamily, FontWeight.Bold, 57.sp, 64.sp),
    displayMedium = TextStyle(ALeftMonoFamily, FontWeight.Bold, 45.sp, 52.sp),
    headlineLarge = TextStyle(FontWeight.SemiBold, 40.sp, 48.sp),
    headlineMedium = TextStyle(FontWeight.SemiBold, 32.sp, 40.sp),
    headlineSmall = TextStyle(FontWeight.SemiBold, 28.sp, 36.sp),
    titleLarge = TextStyle(FontWeight.SemiBold, 22.sp, 28.sp),
    titleMedium = TextStyle(FontWeight.SemiBold, 18.sp, 24.sp),
    titleSmall = TextStyle(FontWeight.Medium, 16.sp, 20.sp),
    bodyLarge = TextStyle(FontWeight.Normal, 16.sp, 24.sp),
    bodyMedium = TextStyle(FontWeight.Normal, 14.sp, 20.sp),
    bodySmall = TextStyle(FontWeight.Normal, 12.sp, 16.sp),
    labelLarge = TextStyle(FontWeight.Medium, 14.sp, 20.sp),
    labelMedium = TextStyle(FontWeight.Medium, 12.sp, 16.sp),
    labelSmall = TextStyle(FontWeight.Medium, 11.sp, 16.sp),
)
