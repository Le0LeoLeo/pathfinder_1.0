package com.youthcareerguide.feature.resume

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.youthcareerguide.feature.resume.ui.screens.NewResumeHomeScreen
import com.youthcareerguide.feature.resume.ui.screens.BasicInfoScreen
import com.youthcareerguide.feature.resume.ui.screens.AddDataScreen
import com.youthcareerguide.feature.resume.ui.screens.GenerateResumeScreen
import com.youthcareerguide.feature.resume.ui.screens.ResumeHomeScreen
import com.youthcareerguide.feature.resume.ui.screens.TemplateSelectionScreen
import com.youthcareerguide.feature.resume.ui.screens.ResumeEditorScreen
import com.youthcareerguide.feature.resume.ui.viewmodel.ResumeBuilderViewModel
import com.youthcareerguide.feature.resume.ui.viewmodel.ResumeViewModel
import com.youthcareerguide.core.ui.theme.YouthCareerGuideTheme

/**
 * 履歷主 Activity
 */
class ResumeMainActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            YouthCareerGuideTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ResumeApp()
                }
            }
        }
    }
    
    @Composable
    private fun ResumeApp() {
        val navController = rememberNavController()
        val newViewModel = ResumeBuilderViewModel()
        val oldViewModel = ResumeViewModel()
        
        // 初始化 ViewModels
        LaunchedEffect(Unit) {
            newViewModel.initialize(this@ResumeMainActivity)
            oldViewModel.initialize(this@ResumeMainActivity)
        }
        
        NavHost(
            navController = navController,
            startDestination = "new_home"  // 使用新的主页作为默认入口
        ) {
            // 新的履历功能界面
            composable("new_home") {
                NewResumeHomeScreen(
                    onNavigateToBasicInfo = {
                        navController.navigate("basic_info")
                    },
                    onNavigateToAddData = {
                        navController.navigate("add_data")
                    },
                    onNavigateToGenerateResume = {
                        navController.navigate("generate_resume")
                    },
                    viewModel = newViewModel
                )
            }
            
            composable("basic_info") {
                BasicInfoScreen(
                    onNavigateBack = { navController.popBackStack() },
                    viewModel = newViewModel
                )
            }
            
            composable("add_data") {
                AddDataScreen(
                    onNavigateBack = { navController.popBackStack() },
                    viewModel = newViewModel
                )
            }
            
            composable("generate_resume") {
                GenerateResumeScreen(
                    onNavigateBack = { navController.popBackStack() },
                    viewModel = newViewModel
                )
            }
            
            // 保留旧的界面（向后兼容）
            composable("old_home") {
                ResumeHomeScreen(
                    onNavigateToTemplateSelection = {
                        navController.navigate("template_selection")
                    },
                    onNavigateToResumeEditor = { resumeId ->
                        navController.navigate("resume_editor/$resumeId")
                    },
                    viewModel = oldViewModel
                )
            }
            
            composable("template_selection") {
                TemplateSelectionScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onTemplateSelected = { templateId ->
                        navController.navigate("resume_editor/new") {
                            popUpTo("old_home") { inclusive = false }
                        }
                    },
                    viewModel = oldViewModel
                )
            }
            
            composable("resume_editor/{resumeId}") { backStackEntry ->
                val resumeId = backStackEntry.arguments?.getString("resumeId") ?: "new"
                ResumeEditorScreen(
                    resumeId = resumeId,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToPdfPreview = { pdfPath ->
                        // TODO: 實現 PDF 預覽
                    },
                    viewModel = oldViewModel
                )
            }
        }
    }
}
