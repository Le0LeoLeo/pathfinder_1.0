package com.interviewapp.data

/**
 * 面試語言設定
 */
enum class InterviewLanguage(val code: String) {
    MANDARIN("zh"),      // 普通話
    CANTONESE("yue"),    // 粵語
    ENGLISH("en");       // 英文

    val isEnglish: Boolean
        get() = this == ENGLISH

    val isMandarin: Boolean
        get() = this == MANDARIN
    
    val isCantonese: Boolean
        get() = this == CANTONESE

    /** 是否為中文系語言（普通話或粵語） */
    val isChinese: Boolean
        get() = this == MANDARIN || this == CANTONESE

    fun displayName(): String = when (this) {
        MANDARIN -> "普通話"
        CANTONESE -> "粵語"
        ENGLISH -> "English"
    }
    
    /** 轉換為 LanguageMode（用於 STT/TTS 參數） */
    fun toLanguageMode(): LanguageMode = when (this) {
        MANDARIN -> LanguageMode.MANDARIN
        CANTONESE -> LanguageMode.CANTONESE
        ENGLISH -> LanguageMode.MANDARIN  // 英文模式下 fallback 到普通話的 TTS
    }

    companion object {
        fun fromValue(value: String?): InterviewLanguage {
            return runCatching { value?.let { valueOf(it) } }.getOrNull() ?: MANDARIN
        }
        
        // 向後兼容：舊的 CHINESE 值映射到 MANDARIN
        fun fromLegacyValue(value: String?): InterviewLanguage {
            return when (value) {
                "CHINESE" -> MANDARIN
                else -> fromValue(value)
            }
        }
    }
}


