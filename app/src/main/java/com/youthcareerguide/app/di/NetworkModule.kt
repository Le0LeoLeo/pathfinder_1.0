package com.youthcareerguide.app.di

import android.content.Context
// 移除 OCR 相關導入
// import com.youthcareerguide.app.network.BaiduOCRService
import com.youthcareerguide.app.network.DeepSeekAIService
import com.youthcareerguide.app.service.SerpApiNewsService
import com.youthcareerguide.app.service.UniversityNewsService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }
    
    // 移除 OCR 服務提供方法
    // @Provides
    // @Singleton
    // fun provideBaiduOCRService(okHttpClient: OkHttpClient): BaiduOCRService {
    //     return BaiduOCRService(okHttpClient)
    // }
    
    @Provides
    @Singleton
    fun provideDeepSeekAIService(okHttpClient: OkHttpClient): DeepSeekAIService {
        return DeepSeekAIService(okHttpClient)
    }
    
    @Provides
    @Singleton
    fun provideSerpApiNewsService(okHttpClient: OkHttpClient): SerpApiNewsService {
        return SerpApiNewsService(okHttpClient)
    }
    
    @Provides
    @Singleton
    fun provideUniversityNewsService(
        serpApiNewsService: SerpApiNewsService,
        @ApplicationContext context: Context
    ): UniversityNewsService {
        return UniversityNewsService(serpApiNewsService, context)
    }
}
