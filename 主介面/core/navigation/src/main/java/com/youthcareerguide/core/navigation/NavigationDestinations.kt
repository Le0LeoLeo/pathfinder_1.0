package com.youthcareerguide.core.navigation

/**
 * 導航目的地定義
 * 統一管理所有頁面的路由
 */
object NavigationDestinations {
    
    // 主要功能頁面
    const val HOME_ROUTE = "home"
    const val INTERVIEW_ROUTE = "interview"
    const val RESUME_ROUTE = "resume"
    const val AI_ASSISTANT_ROUTE = "ai_assistant"
    const val UNIVERSITY_ROUTE = "university"
    const val SETTINGS_ROUTE = "settings"
    
    // 認證相關頁面
    const val LOGIN_ROUTE = "login"
    const val REGISTER_ROUTE = "register"
    const val FORGOT_PASSWORD_ROUTE = "forgot_password"
    
    // 面試相關頁面
    const val INTERVIEW_LIST_ROUTE = "interview_list"
    const val INTERVIEW_DETAIL_ROUTE = "interview_detail/{questionId}"
    const val INTERVIEW_RESULT_ROUTE = "interview_result/{resultId}"
    
    // 履歷相關頁面
    const val RESUME_LIST_ROUTE = "resume_list"
    const val RESUME_EDIT_ROUTE = "resume_edit/{resumeId}"
    const val RESUME_PREVIEW_ROUTE = "resume_preview/{resumeId}"
    const val RESUME_TEMPLATE_ROUTE = "resume_template"
    
    // AI 助手相關頁面
    const val AI_CHAT_ROUTE = "ai_chat"
    const val AI_ANALYSIS_ROUTE = "ai_analysis"
    const val AI_RECOMMENDATIONS_ROUTE = "ai_recommendations"
    
    // 大學相關頁面
    const val UNIVERSITY_LIST_ROUTE = "university_list"
    const val UNIVERSITY_DETAIL_ROUTE = "university_detail/{universityId}"
    const val DEPARTMENT_DETAIL_ROUTE = "department_detail/{departmentId}"
    const val UNIVERSITY_SEARCH_ROUTE = "university_search"
    
    // 設定相關頁面
    const val PROFILE_ROUTE = "profile"
    const val PREFERENCES_ROUTE = "preferences"
    const val ABOUT_ROUTE = "about"
    const val HELP_ROUTE = "help"
    
    // 工具函數
    fun createInterviewDetailRoute(questionId: String) = "interview_detail/$questionId"
    fun createInterviewResultRoute(resultId: String) = "interview_result/$resultId"
    fun createResumeEditRoute(resumeId: String) = "resume_edit/$resumeId"
    fun createResumePreviewRoute(resumeId: String) = "resume_preview/$resumeId"
    fun createUniversityDetailRoute(universityId: String) = "university_detail/$universityId"
    fun createDepartmentDetailRoute(departmentId: String) = "department_detail/$departmentId"
}
