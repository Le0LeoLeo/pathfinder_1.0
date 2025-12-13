package com.youthcareerguide.feature.home.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.youthcareerguide.feature.home.data.dao.DiscoveryFeedDao
import com.youthcareerguide.feature.home.data.model.InspirationCardEntity

/**
 * 發現流內容數據庫
 * 用於本地持久化存儲發現流內容
 */
@Database(
    entities = [InspirationCardEntity::class],
    version = 2,  // 增加版本号以支持新字段 detailUrl 和 detailContent
    exportSchema = false
)
abstract class DiscoveryFeedDatabase : RoomDatabase() {
    
    abstract fun discoveryFeedDao(): DiscoveryFeedDao
    
    companion object {
        @Volatile
        private var INSTANCE: DiscoveryFeedDatabase? = null
        
        fun getDatabase(context: Context): DiscoveryFeedDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DiscoveryFeedDatabase::class.java,
                    "discovery_feed_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}










