package com.youthcareerguide.core.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.model.InterviewQuestion
import com.youthcareerguide.core.data.model.InterviewResult
// import com.youthcareerguide.core.data.model.University  // 已遷移至 Firebase
// import com.youthcareerguide.core.data.model.UniversityFavorite  // 已遷移至 Firebase
// import com.youthcareerguide.core.data.model.UniversityNews  // 已遷移至 Firebase
import com.youthcareerguide.core.data.model.Resume
import com.youthcareerguide.core.data.database.dao.UserDao
import com.youthcareerguide.core.data.database.dao.InterviewDao
// import com.youthcareerguide.core.data.database.dao.UniversityDao  // 已遷移至 Firebase
// import com.youthcareerguide.core.data.database.dao.UniversityFavoriteDao  // 已遷移至 Firebase
// import com.youthcareerguide.core.data.database.dao.UniversityNewsDao  // 已遷移至 Firebase
import com.youthcareerguide.core.data.database.dao.ResumeDao

/**
 * 應用程式資料庫
 * 使用 Room 進行本地資料存儲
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
        // ❌ University::class,  // 已遷移至 Firebase
        // ❌ UniversityFavorite::class,  // 已遷移至 Firebase
        // ❌ UniversityNews::class,  // 已遷移至 Firebase
        Resume::class
    ],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    
    // DAO 介面
    abstract fun userDao(): UserDao
    abstract fun interviewDao(): InterviewDao
    // ❌ abstract fun universityDao(): UniversityDao  // 已遷移至 Firebase
    // ❌ abstract fun universityFavoriteDao(): UniversityFavoriteDao  // 已遷移至 Firebase
    // ❌ abstract fun universityNewsDao(): UniversityNewsDao  // 已遷移至 Firebase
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
