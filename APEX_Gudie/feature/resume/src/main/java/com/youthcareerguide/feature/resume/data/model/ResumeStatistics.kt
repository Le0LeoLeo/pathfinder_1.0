package com.youthcareerguide.feature.resume.data.model

/**
 * 履历统计数据
 */
data class ResumeStatistics(
    val certificateCount: Int = 0,
    val volunteerHours: Int = 0,
    val awardCount: Int = 0,
    val hasGrade10Transcript: Boolean = false,
    val hasGrade11Transcript: Boolean = false,
    val hasGrade12Transcript: Boolean = false
)


