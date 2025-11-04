package com.youthcareerguide.app.interview.data

/**
 * 情緒類型枚舉
 */
enum class EmotionType(val displayName: String, val confidence: Float = 0.0f) {
    CONFIDENT("自信", 0.0f),
    NERVOUS("緊張", 0.0f),
    EXCITED("興奮", 0.0f),
    HAPPY("開心", 0.0f),
    SAD("悲傷", 0.0f),
    NEUTRAL("平靜", 0.0f),
    UNKNOWN("未知", 0.0f);
    
    companion object {
        fun fromString(emotion: String): EmotionType {
            return when (emotion.lowercase()) {
                "confident", "自信" -> CONFIDENT
                "nervous", "緊張" -> NERVOUS
                "excited", "興奮" -> EXCITED
                "happy", "開心", "高興" -> HAPPY
                "sad", "悲傷", "難過" -> SAD
                "neutral", "平靜", "中性" -> NEUTRAL
                else -> UNKNOWN
            }
        }
    }
}
