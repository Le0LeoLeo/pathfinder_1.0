package com.youthcareerguide.app.ui.home.service

import android.content.Context
import android.content.SharedPreferences
import com.youthcareerguide.app.interview.service.InterviewRecordService
import com.youthcareerguide.app.interview.data.InterviewRecord
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.model.Resume
import com.youthcareerguide.core.data.repository.UserRepository
import com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.*

/**
 * 統計服務 - 提供各種統計數據
 */
class StatisticsService(private val context: Context) {
    
    private val interviewRecordService = InterviewRecordService(context)
    private val database = AppDatabase.getDatabase(context)
    private val userRepository: UserRepository = UserRepositoryImpl(database.userDao())
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences("user_statistics", Context.MODE_PRIVATE)
    
    companion object {
        private const val FIRST_LOGIN_DATE_KEY = "first_login_date"
        private const val LAST_LOGIN_DATE_KEY = "last_login_date"
        private const val STUDY_DAYS_KEY = "study_days"
    }
    
    /**
     * 獲取所有用戶
     */
    suspend fun getAllUsers(): List<com.youthcareerguide.core.data.model.User> {
        return try {
            val result = userRepository.getAllUsers()
            var users = emptyList<com.youthcareerguide.core.data.model.User>()
            
            // 收集Flow中的數據，添加協程取消處理
            result.collect { userResult ->
                when (userResult) {
                    is com.youthcareerguide.core.common.Result.Success -> {
                        users = userResult.data
                    }
                    is com.youthcareerguide.core.common.Result.Error -> {
                        android.util.Log.e("StatisticsService", "獲取用戶失敗: ${userResult.exception}")
                    }
                    is com.youthcareerguide.core.common.Result.Loading -> {
                        // 載入中，繼續等待
                    }
                }
            }
            users
        } catch (e: kotlinx.coroutines.CancellationException) {
            android.util.Log.w("StatisticsService", "獲取用戶被取消: ${e.message}")
            emptyList()
        } catch (e: Exception) {
            android.util.Log.e("StatisticsService", "獲取用戶異常: ${e.message}")
            emptyList()
        }
    }
    
    /**
     * 獲取面試次數（實際面試記錄數量）
     */
    suspend fun getInterviewCount(): Int = withContext(Dispatchers.IO) {
        try {
            val records = interviewRecordService.getAllRecords()
            records.size
        } catch (e: kotlinx.coroutines.CancellationException) {
            android.util.Log.w("StatisticsService", "獲取面試次數被取消: ${e.message}")
            0
        } catch (e: Exception) {
            android.util.Log.e("StatisticsService", "獲取面試次數失敗: ${e.message}")
            0
        }
    }
    
    /**
     * 獲取面試分數平均值
     */
    suspend fun getAverageInterviewScore(): Int = withContext(Dispatchers.IO) {
        try {
            val records = interviewRecordService.getAllRecords()
            if (records.isEmpty()) {
                return@withContext 0
            }
            
            val totalScore = records.sumOf { it.overallScore }
            val averageScore = totalScore / records.size
            averageScore
        } catch (e: kotlinx.coroutines.CancellationException) {
            android.util.Log.w("StatisticsService", "獲取面試分數平均值被取消: ${e.message}")
            0
        } catch (e: Exception) {
            android.util.Log.e("StatisticsService", "獲取面試分數平均值失敗: ${e.message}")
            0
        }
    }
    
    /**
     * 獲取使用天數（基於首次登入日期）
     */
    suspend fun getUsageDays(): Int = withContext(Dispatchers.IO) {
        try {
            val users = getAllUsers()
            if (users.isNotEmpty()) {
                val currentUser = users.first()
                calculateUsageDays(currentUser.id)
            } else {
                1
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            android.util.Log.w("StatisticsService", "獲取使用天數被取消: ${e.message}")
            1
        } catch (e: Exception) {
            android.util.Log.e("StatisticsService", "獲取使用天數失敗: ${e.message}")
            1
        }
    }
    
    /**
     * 計算使用天數（基於首次登入日期）
     */
    private suspend fun calculateUsageDays(userId: String): Int = withContext(Dispatchers.IO) {
        try {
            val firstLoginDate = sharedPreferences.getLong("${FIRST_LOGIN_DATE_KEY}_$userId", 0L)
            
            // 如果沒有記錄，設置為今天
            if (firstLoginDate == 0L) {
                val today = System.currentTimeMillis()
                sharedPreferences.edit()
                    .putLong("${FIRST_LOGIN_DATE_KEY}_$userId", today)
                    .apply()
                return@withContext 1
            }
            
            // 計算天數差異
            val today = System.currentTimeMillis()
            val daysDiff = (today - firstLoginDate) / (24 * 60 * 60 * 1000)
            return@withContext (daysDiff + 1).toInt() // +1 因為包含第一天
        } catch (e: kotlinx.coroutines.CancellationException) {
            android.util.Log.w("StatisticsService", "計算使用天數被取消: ${e.message}")
            1
        } catch (e: Exception) {
            android.util.Log.e("StatisticsService", "計算使用天數失敗: ${e.message}")
            1
        }
    }
    
    /**
     * 記錄用戶活動（用於學習天數計算）
     */
    suspend fun recordUserActivity(userId: String) = withContext(Dispatchers.IO) {
        try {
            val today = System.currentTimeMillis()
            val lastActivity = sharedPreferences.getLong("${LAST_LOGIN_DATE_KEY}_$userId", 0L)
            
            // 如果是新的一天，增加學習天數
            if (lastActivity != 0L) {
                val lastDate = Calendar.getInstance().apply { timeInMillis = lastActivity }
                val todayDate = Calendar.getInstance().apply { timeInMillis = today }
                
                // 檢查是否是新的一天
                if (lastDate.get(Calendar.DAY_OF_YEAR) != todayDate.get(Calendar.DAY_OF_YEAR) ||
                    lastDate.get(Calendar.YEAR) != todayDate.get(Calendar.YEAR)) {
                    
                    val currentStudyDays = sharedPreferences.getInt("${STUDY_DAYS_KEY}_$userId", 1)
                    sharedPreferences.edit()
                        .putInt("${STUDY_DAYS_KEY}_$userId", currentStudyDays + 1)
                        .apply()
                }
            }
            
            // 更新最後活動時間
            sharedPreferences.edit()
                .putLong("${LAST_LOGIN_DATE_KEY}_$userId", today)
                .apply()
                
        } catch (e: Exception) {
            android.util.Log.e("StatisticsService", "記錄用戶活動失敗: ${e.message}")
        }
    }
    
    /**
     * 獲取所有統計數據
     */
    suspend fun getAllStatistics(): StatisticsData = withContext(Dispatchers.IO) {
        try {
            val interviewCount = getInterviewCount()
            val averageScore = getAverageInterviewScore()
            val usageDays = getUsageDays()
            
            StatisticsData(
                interviewCount = interviewCount,
                averageScore = averageScore,
                usageDays = usageDays
            )
        } catch (e: kotlinx.coroutines.CancellationException) {
            android.util.Log.w("StatisticsService", "獲取統計數據被取消: ${e.message}")
            StatisticsData(0, 0, 1)
        } catch (e: Exception) {
            android.util.Log.e("StatisticsService", "獲取統計數據失敗: ${e.message}")
            StatisticsData(0, 0, 1)
        }
    }
    
    /**
     * 重置統計數據
     */
    suspend fun resetStatistics(userId: String) = withContext(Dispatchers.IO) {
        try {
            sharedPreferences.edit()
                .remove("${FIRST_LOGIN_DATE_KEY}_$userId")
                .remove("${LAST_LOGIN_DATE_KEY}_$userId")
                .remove("${STUDY_DAYS_KEY}_$userId")
                .apply()
            
            android.util.Log.d("StatisticsService", "統計數據已重置")
        } catch (e: Exception) {
            android.util.Log.e("StatisticsService", "重置統計數據失敗: ${e.message}")
        }
    }
    
    
    
}

/**
 * 統計數據數據類
 */
data class StatisticsData(
    val interviewCount: Int,
    val averageScore: Int,
    val usageDays: Int
)
