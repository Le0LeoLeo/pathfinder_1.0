package com.youthcareerguide.feature.resume.di

import android.content.Context
import com.google.gson.Gson
import com.youthcareerguide.feature.resume.data.dao.*
import com.youthcareerguide.feature.resume.data.database.ResumeDatabase
import com.youthcareerguide.feature.resume.data.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt 依赖注入模块 - Resume 功能
 * 提供数据库、DAO 和 Repository 的依赖
 */
@Module
@InstallIn(SingletonComponent::class)
object ResumeModule {
    
    /**
     * 提供 ResumeDatabase 单例
     */
    @Provides
    @Singleton
    fun provideResumeDatabase(
        @ApplicationContext context: Context
    ): ResumeDatabase {
        return ResumeDatabase.getDatabase(context)
    }
    
    // ==================== DAO 提供者 ====================
    
    @Provides
    @Singleton
    fun provideResumeDao(database: ResumeDatabase): ResumeDao {
        return database.resumeDao()
    }
    
    @Provides
    @Singleton
    fun provideUserBasicInfoDao(database: ResumeDatabase): UserBasicInfoDao {
        return database.userBasicInfoDao()
    }
    
    @Provides
    @Singleton
    fun provideResumeTemplateDao(database: ResumeDatabase): ResumeTemplateDao {
        return database.resumeTemplateDao()
    }
    
    @Provides
    @Singleton
    fun provideResumeDataDao(database: ResumeDatabase): ResumeDataDao {
        return database.resumeDataDao()
    }
    
    @Provides
    @Singleton
    fun provideAiChatRecordDao(database: ResumeDatabase): AiChatRecordDao {
        return database.aiChatRecordDao()
    }
    
    @Provides
    @Singleton
    fun provideFileDao(database: ResumeDatabase): FileDao {
        return database.fileDao()
    }
    
    @Provides
    @Singleton
    fun provideOCRResultDao(database: ResumeDatabase): OCRResultDao {
        return database.ocrResultDao()
    }
    
    @Provides
    @Singleton
    fun provideAIAnalysisDao(database: ResumeDatabase): AIAnalysisDao {
        return database.aiAnalysisDao()
    }
    
    @Provides
    @Singleton
    fun provideResumeVersionDao(database: ResumeDatabase): ResumeVersionDao {
        return database.resumeVersionDao()
    }
    
    @Provides
    @Singleton
    fun provideTimelineEventDao(database: ResumeDatabase): TimelineEventDao {
        return database.timelineEventDao()
    }
    
    // ==================== Repository 提供者 ====================
    
    @Provides
    @Singleton
    fun provideFileRepository(
        @ApplicationContext context: Context,
        fileDao: FileDao
    ): FileRepository {
        return FileRepository(context, fileDao)
    }
    
    @Provides
    @Singleton
    fun provideOCRRepository(
        @ApplicationContext context: Context,
        ocrDao: OCRResultDao
    ): OCRRepository {
        return OCRRepository(context, ocrDao)
    }
    
    @Provides
    @Singleton
    fun provideAIAnalysisRepository(
        @ApplicationContext context: Context,
        aiAnalysisDao: AIAnalysisDao
    ): AIAnalysisRepository {
        return AIAnalysisRepository(context, aiAnalysisDao)
    }
    
    @Provides
    @Singleton
    fun provideGson(): Gson {
        return Gson()
    }
    
    @Provides
    @Singleton
    fun provideResumeTemplateRepository(
        @ApplicationContext context: Context,
        gson: Gson
    ): ResumeTemplateRepository {
        return ResumeTemplateRepository(context, gson)
    }
    
    @Provides
    @Singleton
    fun provideTimelineRepository(
        timelineEventDao: TimelineEventDao
    ): TimelineRepository {
        return TimelineRepository(timelineEventDao)
    }
    
    @Provides
    @Singleton
    fun provideResumeVersionRepository(
        resumeVersionDao: ResumeVersionDao
    ): ResumeVersionRepository {
        return ResumeVersionRepository(resumeVersionDao)
    }
}


