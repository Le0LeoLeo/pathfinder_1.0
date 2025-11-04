package com.example.appcpa.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.example.appcpa.data.dao.ResumeDao
import com.example.appcpa.data.model.*
import com.example.appcpa.data.converter.DateConverter
import com.example.appcpa.data.converter.ListConverter

/**
 * 應用數據庫
 * 包含所有履歷相關的數據表
 */
@Database(
    entities = [
        Resume::class,
        AcademicAchievement::class,
        ExtracurricularActivity::class,
        VolunteerService::class,
        SkillCertificate::class,
        PersonalProject::class,
        ResumeStatistics::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(DateConverter::class, ListConverter::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun resumeDao(): ResumeDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
