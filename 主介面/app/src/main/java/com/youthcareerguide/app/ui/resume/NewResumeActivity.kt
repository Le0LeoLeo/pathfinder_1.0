package com.youthcareerguide.app.ui.resume

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.youthcareerguide.core.ui.theme.YouthCareerGuideTheme
import com.youthcareerguide.feature.resume.ui.screens.ResumeHomeScreen
import com.youthcareerguide.feature.resume.ui.screens.ResumeEditorScreen
import com.youthcareerguide.feature.resume.ui.screens.TemplateSelectionScreen
import com.youthcareerguide.feature.resume.ui.screens.PdfPreviewScreen
import com.youthcareerguide.feature.resume.ui.screens.UserBasicInfoEditScreen
import com.youthcareerguide.feature.resume.ui.screens.DocumentUploadScreen
import dagger.hilt.android.AndroidEntryPoint

/**
 * 新版履历功能入口
 * 使用feature/resume模块的完整实现
 */
@AndroidEntryPoint
class NewResumeActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            YouthCareerGuideTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NewResumeApp()
                }
            }
        }
    }
}

@Composable
fun NewResumeApp() {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = "resume_home"
    ) {
        // 履历主页
        composable("resume_home") {
            ResumeHomeScreen(
                onNavigateToEditor = {
                    navController.navigate("resume_editor/new")
                },
                onNavigateToTemplateSelection = {
                    navController.navigate("template_selection")
                },
                onNavigateToUpload = {
                    navController.navigate("document_upload")
                },
                onNavigateToManualInput = {
                    navController.navigate("resume_editor/new")
                },
                onNavigateToDataManagement = {
                    navController.navigate("resume_editor/new")
                },
                onNavigateToUserProfile = {
                    navController.navigate("basic_info")
                },
                onNavigateToPdfExport = { resumeId ->
                    navController.navigate("pdf_preview/$resumeId")
                }
            )
        }
        
        // 履历编辑器
        composable("resume_editor/{resumeId}") { backStackEntry ->
            val resumeId = backStackEntry.arguments?.getString("resumeId") ?: return@composable
            ResumeEditorScreen(
                resumeId = resumeId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToPdfPreview = { id ->
                    navController.navigate("pdf_preview/$id")
                },
                onNavigateToDataItemEdit = { dataId ->
                    // TODO: Navigate to data item edit screen
                }
            )
        }
        
        // 模板选择
        composable("template_selection") {
            TemplateSelectionScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onTemplateSelected = { templateId ->
                    // 创建新履历并导航到编辑器
                    navController.navigate("resume_editor/new_$templateId")
                }
            )
        }
        
        // PDF预览
        composable("pdf_preview/{resumeId}") { backStackEntry ->
            val resumeId = backStackEntry.arguments?.getString("resumeId") ?: return@composable
            PdfPreviewScreen(
                resumeId = resumeId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToEditor = {
                    navController.navigate("resume_editor/$resumeId") {
                        popUpTo("resume_home")
                    }
                }
            )
        }
        
        // 基本信息编辑
        composable("basic_info") {
            UserBasicInfoEditScreen(
                userId = "user_001", // TODO: 从UserSession获取实际用户ID
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        // 文档上传
        composable("document_upload") {
            DocumentUploadScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onUploadComplete = {
                    // 上传完成后返回
                    navController.popBackStack()
                }
            )
        }
    }
}


