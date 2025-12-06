package com.interviewapp.data

/**
 * 語言模式枚舉
 * 用於控制 TTS/STT/LLM 的語言設定
 */
enum class LanguageMode(
    val displayName: String,
    val sttDevPid: Int,        // 百度語音識別模型ID
    val ttsPer: Int,            // 百度TTS發音人ID
    val isoCode: String         // ISO 639-1 語言代碼
) {
    MANDARIN(
        displayName = "普通話 (Mandarin)",
        sttDevPid = 1537,       // 普通話模型
        ttsPer = 4,             // 度丫丫-度小宇 (可改為 0/1/3/4)
        isoCode = "zh-CN"
    ),
    
    CANTONESE(
        displayName = "粵語 (Cantonese)",
        sttDevPid = 1637,       // 粵語模型
        ttsPer = 20100,         // 度小粵-粵語女聲
        isoCode = "yue-HK"
    );
    
    /**
     * 獲取 LLM System Prompt 的語言指令
     */
    fun getLLMLanguageInstruction(): String {
        return when (this) {
            MANDARIN -> "請使用標準的繁體中文 (正體中文，zh-Hant) 進行回應。"
            CANTONESE -> """
                請注意，面試者使用粵語 (Cantonese)。
                請你使用自然的**粵語口語**風格進行回應（使用如：係、喺、咁、嘅、啲、咩、啦...等助詞），
                但保持面試官的專業態度。
                範例：「你嘅回答幾好，不過可以再詳細啲解釋下點樣解決問題。」
            """.trimIndent()
        }
    }
}

/**
 * 錄音狀態機
 * 
 * 狀態流轉：
 * - 標準流程 (MEDIUM): IDLE → RECORDING → REVIEW → PROCESSING → IDLE
 * - 簡單模式 (EASY): IDLE → RECORDING → STT_LOADING → TEXT_REVIEW → PROCESSING → IDLE
 * - 簡單模式 STT 失敗: STT_LOADING → STT_RETRY_PENDING (用戶可手動重試)
 * - 高壓模式 (HARD/REAL): IDLE → RECORDING → PROCESSING → IDLE (跳過 REVIEW)
 */
enum class RecordingState {
    IDLE,              // 空閒狀態（未開始錄音）
    RECORDING,         // 正在錄音
    REVIEW,            // 錄音完成，等待用戶確認（試聽/重錄/提交）- MEDIUM 模式
    PLAYING,           // 正在播放錄音預覽
    STT_LOADING,       // EASY 模式：正在進行 STT 語音轉文字
    STT_RETRY_PENDING, // EASY 模式：STT 失敗，等待用戶手動重試（保留錄音檔案）
    TEXT_REVIEW,       // EASY 模式：顯示 STT 結果，等待用戶確認文字
    PROCESSING         // 已提交，正在處理（LLM 生成 AI 回應）
}

/**
 * EASY 模式的 STT 文字確認狀態
 * 用於 TEXT_REVIEW 狀態時的 UI 顯示
 */
data class TextReviewState(
    val recognizedText: String,     // STT 識別出的文字
    val audioFile: java.io.File?,   // 原始錄音檔案（用於播放）
    val isPlaying: Boolean = false  // 是否正在播放錄音
)

