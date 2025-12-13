package com.youthcareerguide.core.data.database

import com.youthcareerguide.core.data.database.dao.UniversityDao
import com.youthcareerguide.core.data.model.University
import com.youthcareerguide.core.data.network.RemoteRankingUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 數據庫初始化工具
 * 負責在應用首次啟動時導入初始數據
 */
class DatabaseInitializer(
    private val universityDao: UniversityDao
) {
    
    /**
     * 初始化大學數據
     * 如果數據庫中沒有大學數據，則載入本地數據
     */
    suspend fun initializeUniversities() = withContext(Dispatchers.IO) {
        try {
            val count = universityDao.count()
            if (count == 0) {
                println("首次啟動應用，載入本地大學數據...")
                // 使用本地數據而不是遠程API
                val universities = ChineseUniversitiesData.getChineseUniversities()
                universityDao.insertAll(universities)
                println("首次啟動已載入 ${universities.size} 所大學的數據")
            } else {
                println("大學數據庫中已有 $count 所大學，跳過初始化")
            }
        } catch (e: Exception) {
            println("初始化大學數據時發生錯誤: ${e.message}")
            e.printStackTrace()
        }
    }
    
    /**
     * 清空並重新導入大學數據
     * 用於開發和測試
     */
    suspend fun resetUniversities() = withContext(Dispatchers.IO) {
        try {
            universityDao.clearAll()
            val universities = ChineseUniversitiesData.getChineseUniversities()
            universityDao.insertAll(universities)
            println("已重置並導入 ${universities.size} 所大學的數據")
        } catch (e: Exception) {
            println("重置大學數據時發生錯誤: ${e.message}")
            e.printStackTrace()
        }
    }
    
    /**
     * 檢查數據庫狀態
     */
    suspend fun checkDatabaseStatus(): DatabaseStatus = withContext(Dispatchers.IO) {
        try {
            val universityCount = universityDao.count()
            val hasData = universityCount > 0
            DatabaseStatus(
                isInitialized = hasData,
                universityCount = universityCount,
                lastChecked = System.currentTimeMillis()
            )
        } catch (e: Exception) {
            DatabaseStatus(
                isInitialized = false,
                universityCount = 0,
                lastChecked = System.currentTimeMillis(),
                error = e.message
            )
        }
    }
}

/**
 * 數據庫狀態
 */
data class DatabaseStatus(
    val isInitialized: Boolean,
    val universityCount: Int,
    val lastChecked: Long,
    val error: String? = null
)
