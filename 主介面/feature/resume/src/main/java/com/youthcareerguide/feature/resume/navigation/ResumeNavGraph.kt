package com.youthcareerguide.feature.resume.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.youthcareerguide.feature.resume.ui.screens.ResumeHomeScreen
import com.youthcareerguide.feature.resume.ui.screens.ResumeEditorScreen
import com.youthcareerguide.feature.resume.ui.screens.TemplateSelectionScreen
import com.youthcareerguide.feature.resume.ui.screens.PdfPreviewScreen
import com.youthcareerguide.feature.resume.ui.screens.UserBasicInfoEditScreen
import com.youthcareerguide.feature.resume.ui.screens.DocumentUploadScreen

/**
 * 履历模块导航图
 * 管理履历功能的所有页面导航
 */
@Composable
fun ResumeNavGraph(
    navController: NavHostController,
    startDestination: String = ResumeDestinations.HOME
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // 履历主页
        composable(ResumeDestinations.HOME) {
            ResumeHomeScreen(
                onNavigateToEditor = {
                    navController.navigate(ResumeDestinations.createEditorRoute("new"))
                },
                onNavigateToTemplateSelection = {
                    navController.navigate(ResumeDestinations.TEMPLATE_SELECTION)
                },
                onNavigateToUpload = {
                    navController.navigate(ResumeDestinations.DOCUMENT_UPLOAD)
                },
                onNavigateToManualInput = {
                    // 導航到編輯器進行手動輸入
                    navController.navigate(ResumeDestinations.createEditorRoute("new"))
                },
                onNavigateToDataManagement = {
                    // 导航到数据管理页面 (相当于编辑器页面)
                    navController.navigate(ResumeDestinations.createEditorRoute("new"))
                },
                onNavigateToUserProfile = {
                    navController.navigate(ResumeDestinations.BASIC_INFO_EDIT)
                },
                onNavigateToPdfExport = { resumeId ->
                    navController.navigate(ResumeDestinations.createPdfPreviewRoute(resumeId))
                }
            )
        }

        // 履历编辑页面
        composable(
            route = ResumeDestinations.EDITOR,
            arguments = listOf(
                navArgument(ResumeDestinations.ARG_RESUME_ID) {
                    type = NavType.StringType
                    defaultValue = "new"
                }
            )
        ) { backStackEntry ->
            val resumeId = backStackEntry.arguments?.getString(ResumeDestinations.ARG_RESUME_ID) ?: "new"
            ResumeEditorScreen(
                resumeId = resumeId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToPdfPreview = { id ->
                    navController.navigate(ResumeDestinations.createPdfPreviewRoute(id))
                },
                onNavigateToDataItemEdit = { dataId ->
                    // TODO: 导航到数据项编辑页面
                }
            )
        }

        // 模板选择页面
        composable(ResumeDestinations.TEMPLATE_SELECTION) {
            TemplateSelectionScreen(
                onTemplateSelected = { templateId ->
                    // 创建新履历并导航到编辑页面
                    navController.navigate(ResumeDestinations.createEditorRouteWithTemplate(templateId))
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // PDF预览页面
        composable(
            route = ResumeDestinations.PDF_PREVIEW,
            arguments = listOf(
                navArgument(ResumeDestinations.ARG_RESUME_ID) {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val resumeId = backStackEntry.arguments?.getString(ResumeDestinations.ARG_RESUME_ID) ?: return@composable
            PdfPreviewScreen(
                resumeId = resumeId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToEditor = {
                    navController.navigate(ResumeDestinations.createEditorRoute(resumeId)) {
                        popUpTo(ResumeDestinations.HOME)
                    }
                }
            )
        }

        // 个人基本信息编辑页面
        composable(ResumeDestinations.BASIC_INFO_EDIT) {
            UserBasicInfoEditScreen(
                userId = "current_user", // TODO: 从认证服务获取
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // 文档上传页面
        composable(ResumeDestinations.DOCUMENT_UPLOAD) {
            DocumentUploadScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onUploadComplete = {
                    // 上傳完成後返回到編輯器頁面
                    navController.navigate(ResumeDestinations.createEditorRoute("new")) {
                        popUpTo(ResumeDestinations.HOME)
                    }
                }
            )
        }
    }
}

/**
 * 履历模块导航目的地定义
 */
object ResumeDestinations {
    const val HOME = "resume_home"
    const val EDITOR = "resume_editor/{resumeId}?templateId={templateId}"
    const val TEMPLATE_SELECTION = "template_selection"
    const val PDF_PREVIEW = "pdf_preview/{resumeId}"
    const val BASIC_INFO_EDIT = "basic_info_edit"
    const val DOCUMENT_UPLOAD = "document_upload"
    
    // 参数名
    const val ARG_RESUME_ID = "resumeId"
    const val ARG_TEMPLATE_ID = "templateId"
    
    // 路由创建函数
    fun createEditorRoute(resumeId: String): String {
        return "resume_editor/$resumeId"
    }
    
    fun createEditorRouteWithTemplate(templateId: String): String {
        return "resume_editor/new?templateId=$templateId"
    }
    
    fun createPdfPreviewRoute(resumeId: String): String {
        return "pdf_preview/$resumeId"
    }
}


