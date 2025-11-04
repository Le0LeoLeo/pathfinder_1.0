package com.resumebuilder.ai.data.remote

import com.resumebuilder.ai.data.remote.api.BaiduOcrApi
import com.resumebuilder.ai.data.remote.api.DeepSeekApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Retrofit客户端单例
 */
object RetrofitClient {
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    
    /**
     * 百度OCR Retrofit实例
     */
    private val baiduRetrofit = Retrofit.Builder()
        .baseUrl(ApiConstants.BAIDU_OCR_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    /**
     * DeepSeek Retrofit实例
     */
    private val deepSeekRetrofit = Retrofit.Builder()
        .baseUrl(ApiConstants.DEEPSEEK_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    /**
     * 百度OCR API
     */
    val baiduOcrApi: BaiduOcrApi by lazy {
        baiduRetrofit.create(BaiduOcrApi::class.java)
    }
    
    /**
     * DeepSeek API
     */
    val deepSeekApi: DeepSeekApi by lazy {
        deepSeekRetrofit.create(DeepSeekApi::class.java)
    }
}

