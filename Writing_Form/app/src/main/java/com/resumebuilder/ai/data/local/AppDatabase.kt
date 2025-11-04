package com.resumebuilder.ai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.resumebuilder.ai.data.local.converter.Converters
import com.resumebuilder.ai.data.local.dao.ChatMessageDao
import com.resumebuilder.ai.data.local.dao.ResumeDao
import com.resumebuilder.ai.data.local.entity.ChatMessageEntity
import com.resumebuilder.ai.data.local.entity.ResumeEntity

/**
 * 应用数据库
 */
@Database(
    entities = [ResumeEntity::class, ChatMessageEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun resumeDao(): ResumeDao
    abstract fun chatMessageDao(): ChatMessageDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "resume_builder_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

