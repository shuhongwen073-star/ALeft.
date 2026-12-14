package com.aleft.app.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = ALeftBlueDark,
    onPrimary = ALeftOnPrimaryDark,
    secondary = ALeftTealDark,
    onSecondary = ALeftOnSecondaryDark,
    tertiary = ALeftAmberDark,
    onTertiary = ALeftOnTertiaryDark,
    error = ALeftErrorDark,
    background = ALeftBackgroundDark,
    onBackground = ALeftOnSurfaceDark,
    surface = ALeftSurfaceDark,
    onSurface = ALeftOnSurfaceDark,
    surfaceVariant = ALeftSurfaceContainerDark,
    onSurfaceVariant = ALeftOnSurfaceVariantDark,
    outline = ALeftOutlineDark,
)

private val LightColors = lightColorScheme(
    primary = ALeftBlueLight,
    onPrimary = ALeftOnPrimaryLight,
    secondary = ALeftTealLight,
    onSecondary = ALeftOnSecondaryLight,
    tertiary = ALeftAmberLight,
    onTertiary = ALeftOnTertiaryLight,
    error = ALeftErrorLight,
    background = ALeftBackgroundLight,
    onBackground = ALeftOnSurfaceLight,
    surface = ALeftSurfaceLight,
    onSurface = ALeftOnSurfaceLight,
    surfaceVariant = ALeftSurfaceLight,
    onSurfaceVariant = ALeftOnSurfaceVariantLight,
    outline = ALeftOutlineLight,
)

/**
 * ALeft 统一主题。默认跟随系统深色，也可由设置显式覆盖。
 * 品牌色/字体/组件统一在此下发（UI_DESIGN §2/§3）。
 */
@Composable
fun ALeftTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = ALeftTypography,
        content = content,
    )
}
