package com.resumebuilder.ai.data.remote.model

import com.google.gson.annotations.SerializedName

/**
 * 百度OCR响应
 */
data class BaiduOcrResponse(
    @SerializedName("log_id")
    val logId: Long? = null,
    
    @SerializedName("words_result_num")
    val wordsResultNum: Int = 0,
    
    @SerializedName("words_result")
    val wordsResult: List<WordResult> = emptyList(),
    
    @SerializedName("direction")
    val direction: Int? = null,
    
    @SerializedName("pdf_file_size")
    val pdfFileSize: String? = null,
    
    // 错误信息
    @SerializedName("error_code")
    val errorCode: Int? = null,
    
    @SerializedName("error_msg")
    val errorMsg: String? = null
) {
    data class WordResult(
        @SerializedName("words")
        val words: String
    )
    
    /**
     * 获取所有文本，用换行符连接
     */
    fun getFullText(): String {
        return wordsResult.joinToString("\n") { it.words }
    }
}

