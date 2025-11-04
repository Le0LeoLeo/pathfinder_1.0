package com.youthcareerguide.app.interview.data

import java.util.Date

/**
 * 面試會話數據類
 */
data class InterviewSession(
    val id: String,
    val startTime: Date,
    val endTime: Date? = null,
    val questions: List<InterviewQuestion> = emptyList(),
    val overallEmotion: EmotionType = EmotionType.NEUTRAL,
    val score: Float = 0.0f,
    val feedback: String = ""
)

/**
 * 面試問題數據類
 */
data class InterviewQuestion(
    val id: String,
    val question: String,
    val userAnswer: String = "",
    val aiResponse: AIResponse? = null,
    val timestamp: Date = Date(),
    val emotion: EmotionType = EmotionType.NEUTRAL
)
