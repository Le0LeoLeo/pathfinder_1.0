package com.youthcareerguide.core.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * 應用程式色彩主題
 * 遵循 Material Design 3 指南
 */

// 主要色彩 - 淺色主題
val Primary = Color(0xFF3B82F6)
val PrimaryVariant = Color(0xFF2563EB)
val Secondary = Color(0xFF03DAC6)
val SecondaryVariant = Color(0xFF018786)

// 表面色彩
val Background = Color(0xFFFAFAFA)
val Surface = Color(0xFFFFFFFF)
val SurfaceVariant = Color(0xFFF5F5F5)

// ═══════════════════════════════════════════════════════════════════════════════
// 🎨 APEX 品牌中性色（用於 AI 聊天界面，完全禁用 Material 3 紫色渲染）
// ═══════════════════════════════════════════════════════════════════════════════

/**
 * APEX 品牌淺色背景
 * 極淺的灰白，比純白更有質感
 */
val ApexLightBackground = Color(0xFFF8F9FA)

/**
 * APEX 品牌深色背景
 * 深邃黑，非純黑
 */
val ApexDarkBackground = Color(0xFF121212)

/**
 * APEX 品牌卡片表面色
 * 淺色模式下使用純白
 */
val ApexLightSurface = Color(0xFFFFFFFF)

/**
 * APEX 品牌深色表面色
 * 深色模式下使用稍亮的深灰
 */
val ApexDarkSurface = Color(0xFF1E1E1E)

// 文字色彩
val OnPrimary = Color(0xFFFFFFFF)
val OnSecondary = Color(0xFF000000)
val OnBackground = Color(0xFF1C1B1F)
val OnSurface = Color(0xFF1C1B1F)
val OnSurfaceVariant = Color(0xFF49454F)

// 狀態色彩
val Error = Color(0xFFB3261E)
val OnError = Color(0xFFFFFFFF)
val Success = Color(0xFF2E7D32)
val Warning = Color(0xFFF57C00)
val Info = Color(0xFF1976D2)

// 功能色彩
val Interview = Color(0xFF9C27B0)
val Resume = Color(0xFF4CAF50)
val AI = Color(0xFFFF9800)
val University = Color(0xFF2196F3)
val Settings = Color(0xFF607D8B)

// 漸層色彩（用於背景）
val GradientStart = Color(0xFF61A2E7)
val GradientEnd = Color(0xFFFFFFFF)

// 半透明色彩系統
// 高透明度背景
val GlassLight90 = Color(0xE6FFFFFF)
val GlassLight80 = Color(0xCCFFFFFF)
val GlassLight70 = Color(0xB3FFFFFF)
val GlassLight60 = Color(0x99FFFFFF)
val GlassLight50 = Color(0x80FFFFFF)
val GlassLight40 = Color(0x66FFFFFF)
val GlassLight30 = Color(0x4DFFFFFF)
val GlassLight20 = Color(0x33FFFFFF)
val GlassLight10 = Color(0x1AFFFFFF)

// 彩色半透明背景
val GlassPrimary80 = Color(0xCC1976D2)
val GlassPrimary60 = Color(0x991976D2)
val GlassPrimary40 = Color(0x661976D2)
val GlassPrimary20 = Color(0x331976D2)

val GlassSecondary80 = Color(0xCC03DAC6)
val GlassSecondary60 = Color(0x9903DAC6)
val GlassSecondary40 = Color(0x6603DAC6)
val GlassSecondary20 = Color(0x3303DAC6)

// 功能色彩半透明
val GlassInterview80 = Color(0xCC9C27B0)
val GlassInterview60 = Color(0x999C27B0)
val GlassInterview40 = Color(0x669C27B0)

val GlassResume80 = Color(0xCC4CAF50)
val GlassResume60 = Color(0x994CAF50)
val GlassResume40 = Color(0x664CAF50)

val GlassAI80 = Color(0xCCFF9800)
val GlassAI60 = Color(0x99FF9800)
val GlassAI40 = Color(0x66FF9800)

val GlassUniversity80 = Color(0xCC2196F3)
val GlassUniversity60 = Color(0x992196F3)
val GlassUniversity40 = Color(0x662196F3)

// 深色半透明背景
val GlassDark80 = Color(0xCC000000)
val GlassDark60 = Color(0x99000000)
val GlassDark40 = Color(0x66000000)
val GlassDark20 = Color(0x33000000)

// 模糊效果背景
val BlurBackground = Color(0xF0FFFFFF)
val BlurBackgroundDark = Color(0xF0121212)

// 深色模式色彩
val DarkPrimary = Color(0xFF90CAF9)
val DarkPrimaryVariant = Color(0xFF1976D2)
val DarkSecondary = Color(0xFF03DAC6)
val DarkBackground = Color(0xFF121212)
val DarkSurface = Color(0xFF1E1E1E)
val DarkOnPrimary = Color(0xFF000000)
val DarkOnSecondary = Color(0xFF000000)
val DarkOnBackground = Color(0xFFE1E1E1)
val DarkOnSurface = Color(0xFFE1E1E1)

// 實心卡片色彩系統（匹配截圖設計）
val SolidCardDark = Color(0xFF2C2C2C)        // 深灰色卡片背景
val SolidCardDarkHover = Color(0xFF3A3A3A)    // 深灰色卡片懸停狀態
val SolidCardLight = Color(0xFFF5F5F5)        // 淺灰色卡片背景（導航欄）
val SolidCardBorder = Color(0xFF404040)        // 卡片邊框
val SolidCardText = Color(0xFFFFFFFF)         // 卡片內白色文字
val SolidCardTextSecondary = Color(0xFFB0B0B0) // 卡片內次要文字
val SolidCardIcon = Color(0xFFFFFFFF)         // 卡片內圖標顏色
