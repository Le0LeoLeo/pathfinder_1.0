package com.resumebuilder.ai.data.remote.api

import com.resumebuilder.ai.data.remote.model.BaiduOcrResponse
import com.resumebuilder.ai.data.remote.model.BaiduTokenResponse
import retrofit2.http.*

/**
 * 百度OCR API接口
 */
interface BaiduOcrApi {
    
    /**
     * 获取Access Token
     */
    @GET("oauth/2.0/token")
    suspend fun getAccessToken(
        @Query("grant_type") grantType: String = "client_credentials",
        @Query("client_id") clientId: String,
        @Query("client_secret") clientSecret: String
    ): BaiduTokenResponse
    
    /**
     * 通用文字识别（高精度版）
     */
    @POST("rest/2.0/ocr/v1/accurate_basic")
    @FormUrlEncoded
    suspend fun recognizeText(
        @Query("access_token") accessToken: String,
        @Field("image") image: String?,
        @Field("url") url: String? = null,
        @Field("pdf_file") pdfFile: String? = null,
        @Field("pdf_file_num") pdfFileNum: String? = null,
        @Field("language_type") languageType: String = "auto_detect",
        @Field("detect_direction") detectDirection: String = "true",
        @Field("paragraph") paragraph: String = "false",
        @Field("probability") probability: String = "false"
    ): BaiduOcrResponse
}

