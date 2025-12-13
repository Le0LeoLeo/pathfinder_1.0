package com.youthcareerguide.app.data.model

/**
 * OCR識別結果數據類
 */
data class OcrResult(
    val success: Boolean,           // 是否成功
    val extractedText: String,      // 提取的文字
    val confidence: Float = 0.0f,   // 識別置信度
    val error: String? = null       // 錯誤信息
)
