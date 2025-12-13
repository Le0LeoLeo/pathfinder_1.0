package com.youthcareerguide.feature.resume.navigation

import androidx.navigation.NavController

/**
 * 履历模块导航器
 * 提供类型安全的导航方法
 */
class ResumeNavigator(private val navController: NavController) {
    
    /**
     * 导航到履历主页
     */
    fun navigateToHome() {
        navController.navigate(ResumeDestinations.HOME) {
            popUpTo(ResumeDestinations.HOME) {
                inclusive = true
            }
        }
    }
    
    /**
     * 导航到履历编辑页面
     * @param resumeId 履历ID，"new"表示新建
     */
    fun navigateToEditor(resumeId: String = "new") {
        navController.navigate(ResumeDestinations.createEditorRoute(resumeId))
    }
    
    /**
     * 导航到履历编辑页面（带模板）
     * @param templateId 模板ID
     */
    fun navigateToEditorWithTemplate(templateId: String) {
        navController.navigate(ResumeDestinations.createEditorRouteWithTemplate(templateId))
    }
    
    /**
     * 导航到模板选择页面
     */
    fun navigateToTemplateSelection() {
        navController.navigate(ResumeDestinations.TEMPLATE_SELECTION)
    }
    
    /**
     * 导航到PDF预览页面
     * @param resumeId 履历ID
     */
    fun navigateToPdfPreview(resumeId: String) {
        navController.navigate(ResumeDestinations.createPdfPreviewRoute(resumeId))
    }
    
    /**
     * 导航到个人基本信息编辑页面
     */
    fun navigateToBasicInfoEdit() {
        navController.navigate(ResumeDestinations.BASIC_INFO_EDIT)
    }
    
    /**
     * 返回上一页
     */
    fun navigateBack(): Boolean {
        return navController.popBackStack()
    }
    
    /**
     * 返回到主页
     */
    fun navigateBackToHome() {
        navController.popBackStack(ResumeDestinations.HOME, inclusive = false)
    }
}


