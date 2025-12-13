package com.youthcareerguide.feature.resume.data.api.baidu

import retrofit2.Response
import retrofit2.http.*

/**
 * 百度 OCR API 接口 - 通用文字识别（高精度版）
 */
interface BaiduOcrApiService {
    
    /**
     * 獲取百度 API 訪問令牌
     */
    @FormUrlEncoded
    @POST("oauth/2.0/token")
    suspend fun getAccessToken(
        @Field("grant_type") grantType: String = "client_credentials",
        @Field("client_id") clientId: String,
        @Field("client_secret") clientSecret: String
    ): Response<BaiduAccessTokenResponse>
    
    /**
     * 通用文字识别（高精度版）
     * 支持更多语种识别，字库从1w+扩展到2w+
     */
    @FormUrlEncoded
    @POST("rest/2.0/ocr/v1/accurate_basic")
    suspend fun recognizeTextAccurate(
        @Query("access_token") accessToken: String,
        @Field("image") image: String? = null,
        @Field("pdf_file") pdfFile: String? = null,
        @Field("language_type") languageType: String = "CHN_ENG",
        @Field("detect_direction") detectDirection: Boolean = true,
        @Field("paragraph") paragraph: Boolean = false,
        @Field("probability") probability: Boolean = false,
        @Field("multidirectional_recognize") multidirectionalRecognize: Boolean = false
    ): Response<BaiduOcrResponse>
}
