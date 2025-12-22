package com.youthcareerguide.app.interview.data

data class InterviewRecord(
    val id: String,
    val timestamp: Long,
    val overallScore: Int,
    val durationMillis: Long = 0L,
    val notes: String = "",
    val partScores: Map<String, Int> = emptyMap() // 各部分分数：part1_intro, part2_academic, etc.
)


