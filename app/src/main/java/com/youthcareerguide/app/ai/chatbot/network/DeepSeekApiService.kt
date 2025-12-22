package com.youthcareerguide.app.ai.chatbot.network

import com.youthcareerguide.app.BuildConfig
import com.youthcareerguide.app.ai.chatbot.data.model.DeepSeekRequest
import com.youthcareerguide.app.ai.chatbot.data.model.DeepSeekResponse
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

// DeepSeek API 服务接口 - 使用 BuildConfig 安全配置
interface DeepSeekApiService {
    
    @POST("chat/completions")
    suspend fun chatCompletion(@Body request: DeepSeekRequest): Response<DeepSeekResponse>
    
    companion object {
        private const val BASE_URL = "https://api.deepseek.com/"
        
        fun create(): DeepSeekApiService {
            val authInterceptor = Interceptor { chain ->
                val original = chain.request()
                val request = original.newBuilder()
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer ${BuildConfig.DEEPSEEK_API_KEY}")
                    .method(original.method, original.body)
                    .build()
                chain.proceed(request)
            }
            
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            
            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(loggingInterceptor)
                .connectTimeout(40, TimeUnit.SECONDS)
                .readTimeout(40, TimeUnit.SECONDS)
                .writeTimeout(40, TimeUnit.SECONDS)
                .build()
            
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            
            return retrofit.create(DeepSeekApiService::class.java)
        }
    }
}

