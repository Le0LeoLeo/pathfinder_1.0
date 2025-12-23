package com.youthcareerguide.feature.university.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.youthcareerguide.feature.university.UniversitySelectionScreen

/**
 * 大學模組導航圖
 */
@Composable
fun UniversityNavGraph(
    navController: NavHostController,
    startDestination: String = UniversityDestinations.SELECTION_ROUTE
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(UniversityDestinations.SELECTION_ROUTE) {
            UniversitySelectionScreen(
                // onNavigateToDetail = { universityId ->
                //     navController.navigate(UniversityDestinations.createDetailRoute(universityId))
                // }
            )
        }

        // TODO: 在這裡註冊 UniversityDetailScreen
    }
}



















