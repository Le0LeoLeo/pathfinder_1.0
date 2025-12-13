package com.youthcareerguide.app.data.model

/**
 * 履歷統計數據
 */
data class ResumeStatistics(
    val certificateCount: Int = 0,
    val volunteerHours: Int = 0,
    val awardCount: Int = 0,
    val hasGrade1Report: Boolean = false,
    val hasGrade2Report: Boolean = false,
    val hasGrade3Report: Boolean = false
)
