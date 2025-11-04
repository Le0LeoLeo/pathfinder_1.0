package com.example.unidb.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [University::class], version = 8, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun universityDao(): UniversityDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE universities ADD COLUMN externalRank INTEGER")
                db.execSQL("ALTER TABLE universities ADD COLUMN externalScore REAL")
                db.execSQL("ALTER TABLE universities ADD COLUMN rankUpdatedAt INTEGER")
                db.execSQL("ALTER TABLE universities ADD COLUMN rankSourcesJson TEXT")
            }
        }
        
        val MIGRATION_2_3 = object : androidx.room.migration.Migration(2, 3) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                // 清空舊數據並重新插入中國大學數據
                db.execSQL("DELETE FROM universities")
            }
        }
        
        val MIGRATION_3_4 = object : androidx.room.migration.Migration(3, 4) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                // 清空所有舊數據，完全依賴 AI 生成
                db.execSQL("DELETE FROM universities")
            }
        }
        
        val MIGRATION_4_5 = object : androidx.room.migration.Migration(4, 5) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                // 清空所有舊數據，然後重新插入預設資料
                db.execSQL("DELETE FROM universities")
                
                // 插入預設的大學資料
                val universities = ChineseUniversities.getChineseUniversities()
                universities.forEach { university ->
                    db.execSQL("""
                        INSERT INTO universities (name, city, ranking, tuition, externalRank, externalScore, rankUpdatedAt, rankSourcesJson)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """.trimIndent(), arrayOf(
                        university.name,
                        university.city,
                        university.ranking,
                        university.tuition,
                        university.externalRank,
                        university.externalScore,
                        university.rankUpdatedAt,
                        university.rankSourcesJson
                    ))
                }
            }
        }
        
        val MIGRATION_5_6 = object : androidx.room.migration.Migration(5, 6) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                // 清空所有外部排名數據，保留默認排名
                db.execSQL("UPDATE universities SET externalRank = NULL, externalScore = NULL, rankUpdatedAt = NULL, rankSourcesJson = NULL")
            }
        }
        
        val MIGRATION_6_7 = object : androidx.room.migration.Migration(6, 7) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                // 完全清空數據庫，等待AI生成
                db.execSQL("DELETE FROM universities")
            }
        }
        
        val MIGRATION_7_8 = object : androidx.room.migration.Migration(7, 8) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                // 添加圖片相關欄位
                db.execSQL("ALTER TABLE universities ADD COLUMN imageUrl TEXT")
                db.execSQL("ALTER TABLE universities ADD COLUMN imageDescription TEXT")
                db.execSQL("ALTER TABLE universities ADD COLUMN imageUpdatedAt INTEGER")
            }
        }

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "university_db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
                    .build().also { INSTANCE = it }
            }
    }

    private class SeedCallback(private val context: Context) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // 載入預設的大學資料
            CoroutineScope(Dispatchers.IO).launch {
                val database = getInstance(context)
                val universities = ChineseUniversities.getChineseUniversities()
                database.universityDao().insertAll(universities)
                println("數據庫已創建，載入了 ${universities.size} 筆預設大學資料")
            }
        }
    }
}


