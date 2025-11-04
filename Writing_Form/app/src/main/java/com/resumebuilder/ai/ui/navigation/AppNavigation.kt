package com.resumebuilder.ai.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.resumebuilder.ai.ui.screen.*
import com.resumebuilder.ai.ui.viewmodel.ChatViewModel
import com.resumebuilder.ai.ui.viewmodel.MainViewModel

/**
 * 应用导航
 */
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val mainViewModel: MainViewModel = viewModel()
    val chatViewModel: ChatViewModel = viewModel()
    
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        // 主页
        composable(Screen.Home.route) {
            HomeScreen(
                navController = navController,
                viewModel = mainViewModel
            )
        }
        
        // 文件上传
        composable(Screen.FileUpload.route) {
            FileUploadScreen(
                navController = navController,
                viewModel = mainViewModel
            )
        }
        
        // 模板选择
        composable(Screen.TemplateSelection.route) {
            TemplateSelectionScreen(
                navController = navController,
                viewModel = mainViewModel
            )
        }
        
        // 履历编辑
        composable(
            route = Screen.ResumeEdit.route,
            arguments = listOf(
                navArgument("resumeId") { type = NavType.LongType },
                navArgument("templateId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val resumeId = backStackEntry.arguments?.getLong("resumeId") ?: 0L
            val templateId = backStackEntry.arguments?.getString("templateId") ?: "simple"
            
            ResumeEditScreen(
                navController = navController,
                viewModel = mainViewModel,
                resumeId = resumeId,
                templateId = templateId
            )
        }
        
        // AI聊天
        composable(
            route = Screen.Chat.route,
            arguments = listOf(navArgument("resumeId") { 
                type = NavType.LongType
                defaultValue = 0L
            })
        ) { backStackEntry ->
            val resumeId = backStackEntry.arguments?.getLong("resumeId") ?: 0L
            
            ChatScreen(
                navController = navController,
                viewModel = chatViewModel,
                resumeId = if (resumeId > 0) resumeId else null
            )
        }
        
        // 我的履历列表
        composable(Screen.MyResumes.route) {
            MyResumesScreen(
                navController = navController,
                viewModel = mainViewModel
            )
        }
    }
}

/**
 * 导航路由定义
 */
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object FileUpload : Screen("file_upload")
    object TemplateSelection : Screen("template_selection")
    object ResumeEdit : Screen("resume_edit/{resumeId}/{templateId}") {
        fun createRoute(resumeId: Long, templateId: String) = "resume_edit/$resumeId/$templateId"
    }
    object Chat : Screen("chat/{resumeId}") {
        fun createRoute(resumeId: Long = 0L) = "chat/$resumeId"
    }
    object MyResumes : Screen("my_resumes")
}

