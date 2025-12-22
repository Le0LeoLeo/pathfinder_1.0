package com.youthcareerguide.app.service

import android.content.Context
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.session.UserSession
import com.youthcareerguide.feature.home.ActivityData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

/**
 * 首页数据服务
 * 提供首页所需的统计数据和活动记录
 */
class HomeDataService(private val context: Context) {
    
    private val database = AppDatabase.getDatabase(context)
    private val dateFormat = SimpleDateFormat("MM月dd日 HH:mm", Locale.TAIWAN)
    
    /**
     * 获取面试次数
     */
    suspend fun getInterviewCount(): Int = withContext(Dispatchers.IO) {
        val userId = UserSession.getCurrentUserId() ?: return@withContext 0
        // TODO: 实现从InterviewHistoryDao获取数据
        // 暂时返回0
        0
    }
    
    /**
     * 获取平均分数
     */
    suspend fun getAverageScore(): Int = withContext(Dispatchers.IO) {
        val userId = UserSession.getCurrentUserId() ?: return@withContext 0
        // TODO: 实现从InterviewHistoryDao计算平均分数
        // 暂时返回0
        0
    }
    
    /**
     * 获取使用天数
     */
    suspend fun getUsageDays(): Int = withContext(Dispatchers.IO) {
        val userId = UserSession.getCurrentUserId() ?: return@withContext 1
        try {
            val user = database.userDao().getUserById(userId)
            if (user != null) {
                val createdAt = user.createdAt
                val now = System.currentTimeMillis()
                val diffInDays = ((now - createdAt) / (1000 * 60 * 60 * 24)).toInt()
                return@withContext maxOf(1, diffInDays)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        1
    }
    
    /**
     * 获取最新活动记录
     */
    suspend fun getRecentActivities(): List<ActivityData> = withContext(Dispatchers.IO) {
        val userId = UserSession.getCurrentUserId() ?: return@withContext emptyList()
        val activities = mutableListOf<ActivityData>()
        
        try {
            // TODO: 从数据库获取实际的活动记录
            // 暂时返回空列表
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        activities
    }
    
    /**
     * 获取每日小贴士
     */
    suspend fun getDailyTip(): String = withContext(Dispatchers.IO) {
        val tips = listOf(
            "每天花15分鐘記錄學習心得，能幫助你更清楚自己的職涯方向！",
            "定期檢視並更新你的履歷，讓它始終保持最新狀態。",
            "練習面試時，記得保持微笑和眼神交流。",
            "探索不同的職業選項，不要限制自己的可能性。",
            "向學長姐或職場前輩請教，獲取寶貴的經驗分享。",
            "設定短期和長期目標，讓職涯規劃更有方向。",
            "參加實習或志工活動，累積實務經驗。",
            "培養軟實力，如溝通、團隊合作和問題解決能力。"
        )
        
        // 根據日期選擇提示
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        tips[dayOfYear % tips.size]
    }
}

