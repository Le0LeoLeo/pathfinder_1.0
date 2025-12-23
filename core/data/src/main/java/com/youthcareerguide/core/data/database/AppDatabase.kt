package com.youthcareerguide.core.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.model.InterviewQuestion
import com.youthcareerguide.core.data.model.InterviewResult
import com.youthcareerguide.core.data.model.InterviewLog
import com.youthcareerguide.core.data.model.InterviewMessage
import com.youthcareerguide.core.data.model.InterviewSuggestion
import com.youthcareerguide.core.data.model.InterviewAudio
import com.youthcareerguide.core.data.model.InterviewEmotion
// import com.youthcareerguide.core.data.model.University  // 已遷移至 Firebase
// import com.youthcareerguide.core.data.model.UniversityFavorite  // 已遷移至 Firebase
// import com.youthcareerguide.core.data.model.UniversityNews  // 已遷移至 Firebase
import com.youthcareerguide.core.data.model.Resume
import com.youthcareerguide.core.data.model.UserUniversityRecommendation
import com.youthcareerguide.core.data.model.UserRecommendationSession
// 💬 聊天記錄相關
import com.youthcareerguide.core.data.model.ChatSessionEntity
import com.youthcareerguide.core.data.model.ChatMessageEntity
import com.youthcareerguide.core.data.model.TargetEntity
import com.youthcareerguide.core.data.model.MilestoneEntity
import com.youthcareerguide.core.data.database.dao.UserDao
import com.youthcareerguide.core.data.database.dao.InterviewDao
import com.youthcareerguide.core.data.dao.InterviewEmotionDao
// import com.youthcareerguide.core.data.database.dao.UniversityDao  // 已遷移至 Firebase
// import com.youthcareerguide.core.data.database.dao.UniversityFavoriteDao  // 已遷移至 Firebase
// import com.youthcareerguide.core.data.database.dao.UniversityNewsDao  // 已遷移至 Firebase
import com.youthcareerguide.core.data.database.dao.ResumeDao
import com.youthcareerguide.core.data.database.dao.UserUniversityRecommendationDao
// 💬 聊天記錄 DAO
import com.youthcareerguide.core.data.database.dao.ChatSessionDao
import com.youthcareerguide.core.data.database.dao.ChatMessageDao
// 🎯 目標系統 DAO
import com.youthcareerguide.core.data.database.dao.TargetDao
import com.youthcareerguide.core.data.database.dao.MilestoneDao
import com.youthcareerguide.core.data.database.converter.InterviewConverters
import com.youthcareerguide.core.data.database.converter.ChatConverters
import com.youthcareerguide.core.data.database.converter.DateConverter
import com.youthcareerguide.core.data.database.converter.MilestoneConverters

/**
 * 應用程式資料庫
 * 使用 Room 進行本地資料存儲
 * 
 * ⚠️ 版本 18 更新：
 * - 修復 Room 數據完整性錯誤（schema 變化）
 * - 解決 hash mismatch 問題（Expected: 0a1b5619e44cfc4b558012a95b8d8d82, Found: c11d3ee40637a9e14d84d8f6134e4fd6）
 * 
 * ⚠️ 版本 17 更新：
 * - 修復 Room 數據完整性錯誤（schema 變化）
 * - UserUniversityRecommendation.matchScore 改為 Double 類型以支持小數分數
 * 
 * ⚠️ 版本 16 更新：
 * - 新增 TargetEntity, MilestoneEntity（智能目標系統）
 * - 支援衝刺模式的目標追蹤和進度管理
 * 
 * ⚠️ 版本 15 更新：
 * - 新增 ChatSessionEntity, ChatMessageEntity（AI 對話記錄）
 * - 支援多會話記憶模式 (Multi-Session Memory)
 * 
 * ⚠️ 版本 7 更新：
 * - 移除 University, UniversityFavorite, UniversityNews（已遷移至 Firebase）
 * - 保留 User, InterviewQuestion, InterviewResult, Resume（本地資料）
 */
@Database(
    entities = [
        User::class,
        InterviewQuestion::class,
        InterviewResult::class,
        InterviewLog::class,
        InterviewMessage::class,
        InterviewSuggestion::class,
        InterviewAudio::class,
        InterviewEmotion::class,
        // ❌ University::class,  // 已遷移至 Firebase
        // ❌ UniversityFavorite::class,  // 已遷移至 Firebase
        // ❌ UniversityNews::class,  // 已遷移至 Firebase
        Resume::class,
        UserUniversityRecommendation::class,
        UserRecommendationSession::class,
        // 💬 聊天記錄（版本 15 新增）
        ChatSessionEntity::class,
        ChatMessageEntity::class,
        // 🎯 目標系統（版本 16 新增）
        TargetEntity::class,
        MilestoneEntity::class
    ],
    version = 18,  // 🔥 修復 Room 數據完整性錯誤：升級版本號 17 → 18
    exportSchema = false
)
@TypeConverters(
    InterviewConverters::class, 
    ChatConverters::class,
    DateConverter::class,
    MilestoneConverters::class
)
abstract class AppDatabase : RoomDatabase() {
    
    // DAO 介面
    abstract fun userDao(): UserDao
    abstract fun interviewDao(): InterviewDao
    abstract fun interviewLogDao(): com.youthcareerguide.core.data.database.dao.InterviewLogDao
    abstract fun interviewMessageDao(): com.youthcareerguide.core.data.database.dao.InterviewMessageDao
    abstract fun interviewSuggestionDao(): com.youthcareerguide.core.data.database.dao.InterviewSuggestionDao
    abstract fun interviewAudioDao(): com.youthcareerguide.core.data.database.dao.InterviewAudioDao
    abstract fun interviewEmotionDao(): InterviewEmotionDao
    // ❌ abstract fun universityDao(): UniversityDao  // 已遷移至 Firebase
    // ❌ abstract fun universityFavoriteDao(): UniversityFavoriteDao  // 已遷移至 Firebase
    // ❌ abstract fun universityNewsDao(): UniversityNewsDao  // 已遷移至 Firebase
    abstract fun resumeDao(): ResumeDao
    abstract fun userUniversityRecommendationDao(): UserUniversityRecommendationDao
    
    // 💬 聊天記錄 DAO（版本 15 新增）
    abstract fun chatSessionDao(): ChatSessionDao
    abstract fun chatMessageDao(): ChatMessageDao
    
    // 🎯 目標系統 DAO（版本 16 新增）
    abstract fun targetDao(): TargetDao
    abstract fun milestoneDao(): MilestoneDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "youth_career_guide_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
