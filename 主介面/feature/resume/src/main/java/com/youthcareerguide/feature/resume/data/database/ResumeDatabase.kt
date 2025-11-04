package com.youthcareerguide.feature.resume.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.youthcareerguide.feature.resume.data.dao.*
import com.youthcareerguide.feature.resume.data.entity.*
import com.youthcareerguide.feature.resume.data.converter.DateConverter
import com.youthcareerguide.feature.resume.data.converter.DataTypeConverter

/**
 * ResumeBuilderAI 數據庫 - 大學履歷完整版
 * 支援文件管理、OCR 識別、AI 分析、版本控制、時間軸等功能
 */
@Database(
    entities = [
        // 原有實體
        ResumeEntity::class,
        ResumeTemplateEntity::class,
        AiChatRecordEntity::class,
        UserBasicInfoEntity::class,
        ResumeDataEntity::class,
        // 新增實體 - 大學履歷功能
        FileEntity::class,
        OCRResultEntity::class,
        AIAnalysisEntity::class,
        ResumeVersionEntity::class,
        TimelineEventEntity::class
    ],
    version = 4, // 🔥 修復 Room 數據完整性錯誤：升級版本號 3 → 4
    exportSchema = true
)
@TypeConverters(DateConverter::class, DataTypeConverter::class)
abstract class ResumeDatabase : RoomDatabase() {
    
    // ========== 原有 DAO ==========
    abstract fun resumeDao(): ResumeDao
    abstract fun resumeTemplateDao(): ResumeTemplateDao
    abstract fun aiChatRecordDao(): AiChatRecordDao
    abstract fun userBasicInfoDao(): UserBasicInfoDao
    abstract fun resumeDataDao(): ResumeDataDao
    
    // ========== 新增 DAO - 大學履歷功能 ==========
    abstract fun fileDao(): FileDao
    abstract fun ocrResultDao(): OCRResultDao
    abstract fun aiAnalysisDao(): AIAnalysisDao
    abstract fun resumeVersionDao(): ResumeVersionDao
    abstract fun timelineEventDao(): TimelineEventDao
    
    companion object {
        @Volatile
        private var INSTANCE: ResumeDatabase? = null
        
        private const val DATABASE_NAME = "resume_database"
        
        /**
         * 獲取數據庫實例（單例模式）
         */
        fun getDatabase(context: Context): ResumeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ResumeDatabase::class.java,
                    DATABASE_NAME
                )
                .fallbackToDestructiveMigration() // 開發階段使用，生產環境需要正式的遷移策略
                .build()
                INSTANCE = instance
                instance
            }
        }
        
        /**
         * 清理數據庫實例（測試用）
         */
        fun clearInstance() {
            INSTANCE?.close()
            INSTANCE = null
        }
    }
}
