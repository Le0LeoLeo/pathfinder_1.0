package com.youthcareerguide.core.data.di

import android.content.Context
import androidx.room.Room
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.database.dao.*
import com.youthcareerguide.core.data.datasource.MockDataSource
import com.youthcareerguide.core.data.repository.UserRepository
import com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 資料模組的 Hilt 依賴注入設定
 */
@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "youth_career_guide_database"
        )
        .fallbackToDestructiveMigration()
        .build()
    }
    
    @Provides
    fun provideUserDao(database: AppDatabase): UserDao = database.userDao()
    
    @Provides
    fun provideInterviewDao(database: AppDatabase): InterviewDao = database.interviewDao()
    
    @Provides
    fun provideInterviewLogDao(database: AppDatabase): InterviewLogDao = database.interviewLogDao()
    
    // ❌ UniversityDao 已遷移至 Firebase
    // @Provides
    // fun provideUniversityDao(database: AppDatabase): UniversityDao = database.universityDao()
    
    @Provides
    fun provideResumeDao(database: AppDatabase): ResumeDao = database.resumeDao()
    
    @Provides
    @Singleton
    fun provideMockDataSource(): MockDataSource = MockDataSource()
    
    @Provides
    @Singleton
    fun provideUserRepository(userDao: UserDao): UserRepository = UserRepositoryImpl(userDao)
}
