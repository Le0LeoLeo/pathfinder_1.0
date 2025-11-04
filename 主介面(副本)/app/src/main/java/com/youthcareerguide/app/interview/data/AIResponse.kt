package com.youthcareerguide.app.interview.data

/**
 * AI回應數據類
 */
data class AIResponse(
    val message: String,
    val emotion: EmotionType,
    val nextQuestion: String,
    val feedback: String,
    val isEnding: Boolean
)
