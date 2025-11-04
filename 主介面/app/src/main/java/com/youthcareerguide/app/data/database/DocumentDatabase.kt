package com.youthcareerguide.app.data.database

import android.content.Context
import androidx.room.*
import com.youthcareerguide.app.data.dao.*
import com.youthcareerguide.app.data.entity.CachedNews
import com.youthcareerguide.app.data.model.*
import java.util.Date

/**
 * 文檔資料庫
 */
@Database(
    entities = [
        UserProfile::class,
        Certificate::class,
        Award::class,
        GradeReport::class,
        VolunteerRecord::class,
        CachedNews::class  // 添加新聞緩存實體
    ],
    version = 5,  // 🔥 修復：升級版本號以解決 schema 不匹配問題
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class DocumentDatabase : RoomDatabase() {
    
    abstract fun userProfileDao(): UserProfileDao
    abstract fun certificateDao(): CertificateDao
    abstract fun awardDao(): AwardDao
    abstract fun gradeReportDao(): GradeReportDao
    abstract fun volunteerRecordDao(): VolunteerRecordDao
    abstract fun cachedNewsDao(): CachedNewsDao  // 添加新聞緩存 DAO
    
    companion object {
        @Volatile
        private var INSTANCE: DocumentDatabase? = null
        
        fun getDatabase(context: Context): DocumentDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DocumentDatabase::class.java,
                    "document_database"
                ).fallbackToDestructiveMigration() // Allow destructive migration for schema changes
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

/**
 * 類型轉換器
 */
class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}
