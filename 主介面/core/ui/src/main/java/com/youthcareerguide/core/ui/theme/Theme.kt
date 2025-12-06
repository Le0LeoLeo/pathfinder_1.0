package com.youthcareerguide.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * 應用程式主題設定
 * 支援淺色和深色模式
 */

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryVariant,
    onPrimaryContainer = OnPrimary,
    secondary = Secondary,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryVariant,
    onSecondaryContainer = OnSecondary,
    tertiary = AI,
    onTertiary = OnPrimary,
    tertiaryContainer = AI.copy(alpha = 0.1f),
    onTertiaryContainer = OnPrimary,
    error = Error,
    onError = OnError,
    errorContainer = Error.copy(alpha = 0.1f),
    onErrorContainer = OnError,
    background = Color.Transparent,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    outline = OnSurfaceVariant.copy(alpha = 0.5f),
    outlineVariant = OnSurfaceVariant.copy(alpha = 0.2f),
    scrim = Color.Black.copy(alpha = 0.5f)
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryVariant,
    onPrimaryContainer = DarkOnPrimary,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondary,
    onSecondaryContainer = DarkOnSecondary,
    tertiary = AI,
    onTertiary = DarkOnPrimary,
    tertiaryContainer = AI.copy(alpha = 0.3f),
    onTertiaryContainer = DarkOnPrimary,
    error = Error,
    onError = OnError,
    errorContainer = Error.copy(alpha = 0.3f),
    onErrorContainer = OnError,
    background = Color.Transparent,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurface.copy(alpha = 0.8f),
    onSurfaceVariant = DarkOnSurface.copy(alpha = 0.7f),
    outline = DarkOnSurface.copy(alpha = 0.5f),
    outlineVariant = DarkOnSurface.copy(alpha = 0.2f),
    scrim = Color.Black.copy(alpha = 0.7f)
)

// ═══════════════════════════════════════════════════════════════════════════════
// 🎨 APEX AI 聊天專用 ColorScheme（完全禁用 Material 3 紫色渲染）
// ═══════════════════════════════════════════════════════════════════════════════

/**
 * APEX 品牌淺色 ColorScheme
 * 使用品牌中性色，強制禁用 surfaceTint 以消除紫色薄霧
 */
private val ApexLightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryVariant,
    onPrimaryContainer = OnPrimary,
    secondary = Secondary,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryVariant,
    onSecondaryContainer = OnSecondary,
    tertiary = AI,
    onTertiary = OnPrimary,
    tertiaryContainer = AI.copy(alpha = 0.1f),
    onTertiaryContainer = OnPrimary,
    error = Error,
    onError = OnError,
    errorContainer = Error.copy(alpha = 0.1f),
    onErrorContainer = OnError,
    // 🎯 關鍵修正：使用 APEX 品牌背景色
    background = ApexLightBackground,
    onBackground = OnBackground,
    // 🎯 關鍵修正：使用 APEX 品牌表面色
    surface = ApexLightSurface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    outline = OnSurfaceVariant.copy(alpha = 0.5f),
    outlineVariant = OnSurfaceVariant.copy(alpha = 0.2f),
    scrim = Color.Black.copy(alpha = 0.5f)
).copy(
    // 🎯 關鍵修正：surfaceTint 設為透明，徹底消除紫色渲染
    surfaceTint = Color.Transparent
)

/**
 * APEX 品牌深色 ColorScheme
 * 使用品牌中性色，強制禁用 surfaceTint 以消除紫色薄霧
 */
private val ApexDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryVariant,
    onPrimaryContainer = DarkOnPrimary,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondary,
    onSecondaryContainer = DarkOnSecondary,
    tertiary = AI,
    onTertiary = DarkOnPrimary,
    tertiaryContainer = AI.copy(alpha = 0.3f),
    onTertiaryContainer = DarkOnPrimary,
    error = Error,
    onError = OnError,
    errorContainer = Error.copy(alpha = 0.3f),
    onErrorContainer = OnError,
    // 🎯 關鍵修正：使用 APEX 品牌深色背景
    background = ApexDarkBackground,
    onBackground = DarkOnBackground,
    // 🎯 關鍵修正：使用 APEX 品牌深色表面
    surface = ApexDarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurface.copy(alpha = 0.8f),
    onSurfaceVariant = DarkOnSurface.copy(alpha = 0.7f),
    outline = DarkOnSurface.copy(alpha = 0.5f),
    outlineVariant = DarkOnSurface.copy(alpha = 0.2f),
    scrim = Color.Black.copy(alpha = 0.7f)
).copy(
    // 🎯 關鍵修正：surfaceTint 設為透明，徹底消除紫色渲染
    surfaceTint = Color.Transparent
)

@Composable
fun YouthCareerGuideTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

/**
 * APEX AI 聊天專用主題
 * 🎯 完全禁用 Dynamic Color，使用品牌中性色，徹底消除紫色渲染
 * 
 * @param darkTheme 是否使用深色模式
 * @param content Composable 內容
 */
@Composable
fun ApexChatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        ApexDarkColorScheme
    } else {
        ApexLightColorScheme
    }

    // 🎯 關鍵：禁用 Dynamic Color，防止系統桌布顏色影響 App
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
