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
