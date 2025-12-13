package com.youthcareerguide.feature.resume.data.api.baidu

import com.google.gson.annotations.SerializedName

/**
 * 百度 OCR API 請求和響應模型
 */
data class BaiduOcrRequest(
    @SerializedName("image")
    val image: String, // Base64 編碼的圖片
    @SerializedName("detect_direction")
    val detectDirection: Boolean = true,
    @SerializedName("probability")
    val probability: Boolean = true
)

data class BaiduOcrResponse(
    @SerializedName("log_id")
    val logId: Long,
    @SerializedName("words_result")
    val wordsResult: List<WordResult>,
    @SerializedName("words_result_num")
    val wordsResultNum: Int,
    @SerializedName("language")
    val language: Int?,
    @SerializedName("direction")
    val direction: Int?
)

data class WordResult(
    @SerializedName("words")
    val words: String,
    @SerializedName("probability")
    val probability: Probability?
)

data class Probability(
    @SerializedName("average")
    val average: Double,
    @SerializedName("min")
    val min: Double,
    @SerializedName("variance")
    val variance: Double
)

data class BaiduAccessTokenResponse(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("expires_in")
    val expiresIn: Int,
    @SerializedName("error")
    val error: String?,
    @SerializedName("error_description")
    val errorDescription: String?
)
