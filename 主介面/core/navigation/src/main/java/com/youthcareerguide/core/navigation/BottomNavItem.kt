package com.youthcareerguide.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * 底部導航項目定義
 */
data class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon
)

/**
 * 底部導航項目列表
 */
object BottomNavItems {
    val items = listOf(
        BottomNavItem(
            route = NavigationDestinations.HOME_ROUTE,
            title = "首頁",
            icon = Icons.Default.Home,
            selectedIcon = Icons.Default.Home
        ),
        BottomNavItem(
            route = NavigationDestinations.INTERVIEW_ROUTE,
            title = "面試測試",
            icon = Icons.Default.List,
            selectedIcon = Icons.Default.List
        ),
        BottomNavItem(
            route = NavigationDestinations.RESUME_ROUTE,
            title = "履歷編寫",
            icon = Icons.Default.Description,
            selectedIcon = Icons.Default.Description
        ),
        BottomNavItem(
            route = NavigationDestinations.AI_ASSISTANT_ROUTE,
            title = "AI 助手",
            icon = Icons.Default.Android,
            selectedIcon = Icons.Default.Android
        ),
        BottomNavItem(
            route = NavigationDestinations.UNIVERSITY_ROUTE,
            title = "大學資料",
            icon = Icons.Default.School,
            selectedIcon = Icons.Default.School
        ),
        BottomNavItem(
            route = NavigationDestinations.SETTINGS_ROUTE,
            title = "設定",
            icon = Icons.Default.Settings,
            selectedIcon = Icons.Default.Settings
        )
    )
}
