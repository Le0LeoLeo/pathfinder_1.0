package com.youthcareerguide.feature.resume.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.youthcareerguide.feature.resume.data.dao.AiChatRecordDao
import com.youthcareerguide.feature.resume.data.dao.ResumeDao
import com.youthcareerguide.feature.resume.data.dao.ResumeTemplateDao
import com.youthcareerguide.feature.resume.data.dao.UserBasicInfoDao
import com.youthcareerguide.feature.resume.data.dao.ResumeDataDao
import com.youthcareerguide.feature.resume.data.entity.AiChatRecordEntity
import com.youthcareerguide.feature.resume.data.entity.ResumeEntity
import com.youthcareerguide.feature.resume.data.entity.ResumeTemplateEntity
import com.youthcareerguide.feature.resume.data.entity.UserBasicInfoEntity
import com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity
import com.youthcareerguide.feature.resume.data.converter.DateConverter
import com.youthcareerguide.feature.resume.data.converter.DataTypeConverter

/**
 * ResumeBuilderAI 數據庫
 */
@Database(
    entities = [
        ResumeEntity::class,
        ResumeTemplateEntity::class,
        AiChatRecordEntity::class,
        UserBasicInfoEntity::class,
        ResumeDataEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(DateConverter::class, DataTypeConverter::class)
abstract class ResumeDatabase : RoomDatabase() {
    
    abstract fun resumeDao(): ResumeDao
    abstract fun resumeTemplateDao(): ResumeTemplateDao
    abstract fun aiChatRecordDao(): AiChatRecordDao
    abstract fun userBasicInfoDao(): UserBasicInfoDao
    abstract fun resumeDataDao(): ResumeDataDao
    
    companion object {
        @Volatile
        private var INSTANCE: ResumeDatabase? = null
        
        fun getDatabase(context: Context): ResumeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ResumeDatabase::class.java,
                    "resume_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
