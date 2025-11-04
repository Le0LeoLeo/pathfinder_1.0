package com.youthcareerguide.app.ai.chatbot.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context

@Database(
    entities = [
        ChatMessage::class, 
        Major::class, 
        UserProfile::class, 
        LocalQA::class,
        MajorSelection::class,
        MajorPreferenceProfile::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun majorDao(): MajorDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun localQADao(): LocalQADao
    abstract fun majorSelectionDao(): MajorSelectionDao
    abstract fun majorPreferenceProfileDao(): MajorPreferenceProfileDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ai_chatbot_database"
                )
                .fallbackToDestructiveMigration() // 临时解决方案，生产环境应该使用Migration
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

