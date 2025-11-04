package com.youthcareerguide.core.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.model.InterviewQuestion
import com.youthcareerguide.core.data.model.InterviewResult
import com.youthcareerguide.core.data.model.University
import com.youthcareerguide.core.data.model.UniversityFavorite
import com.youthcareerguide.core.data.model.UniversityNews
import com.youthcareerguide.core.data.model.Resume
import com.youthcareerguide.core.data.database.dao.UserDao
import com.youthcareerguide.core.data.database.dao.InterviewDao
import com.youthcareerguide.core.data.database.dao.UniversityDao
import com.youthcareerguide.core.data.database.dao.UniversityFavoriteDao
import com.youthcareerguide.core.data.database.dao.UniversityNewsDao
import com.youthcareerguide.core.data.database.dao.ResumeDao

/**
 * 應用程式資料庫
 * 使用 Room 進行本地資料存儲
 */
@Database(
    entities = [
        User::class,
        InterviewQuestion::class,
        InterviewResult::class,
        University::class,
        UniversityFavorite::class,
        UniversityNews::class,
        Resume::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    
    // DAO 介面
    abstract fun userDao(): UserDao
    abstract fun interviewDao(): InterviewDao
    abstract fun universityDao(): UniversityDao
    abstract fun universityFavoriteDao(): UniversityFavoriteDao
    abstract fun universityNewsDao(): UniversityNewsDao
    abstract fun resumeDao(): ResumeDao
    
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
