package com.youthcareerguide.feature.university.navigation

/**
 * 大學模組導航目的地定義
 */
object UniversityDestinations {
    const val SELECTION_ROUTE = "university_selection"
    // 這裡可以繼續添加該模組的其他頁面，例如您已有的 UniversityDetailScreen
    const val DETAIL_ROUTE = "university_detail/{universityId}"

    const val ARG_UNIVERSITY_ID = "universityId"

    fun createDetailRoute(universityId: String): String {
        return "university_detail/$universityId"
    }
}



















