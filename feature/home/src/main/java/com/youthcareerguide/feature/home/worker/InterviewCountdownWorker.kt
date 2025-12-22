package com.youthcareerguide.feature.home.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.*
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.repository.GoalRepository
import com.youthcareerguide.feature.home.service.GoalAnalysisService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.util.*
import java.util.concurrent.TimeUnit

/**
 * 面試倒數通知 Worker
 * 每天早上 8:00 推送面試倒數通知
 */
class InterviewCountdownWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    private val goalRepository = GoalRepository(
        AppDatabase.getDatabase(context)
    )
    
    private val analysisService = GoalAnalysisService(context)
    
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val userId = "default_user" // TODO: 從登入狀態獲取
            
            // 獲取當前活躍目標
            val activeTarget = goalRepository.getActiveTarget(userId).first()
            
            if (activeTarget == null) {
                android.util.Log.d("InterviewCountdownWorker", "⚠️ 沒有活躍目標，跳過通知")
                return@withContext Result.success()
            }
            
            // 計算距離目標日期的天數
            val daysUntil = goalRepository.getDaysUntilTarget(activeTarget.id)
                ?: return@withContext Result.success()
            
            if (daysUntil < 0) {
                android.util.Log.d("InterviewCountdownWorker", "⚠️ 目標日期已過，跳過通知")
                return@withContext Result.success()
            }
            
            // 生成 AI 建議
            val aiSuggestion = generateAISuggestion(activeTarget, daysUntil)
            
            // 發送通知
            sendNotification(
                universityName = activeTarget.universityName,
                daysUntil = daysUntil,
                suggestion = aiSuggestion
            )
            
            android.util.Log.d("InterviewCountdownWorker", "✅ 通知已發送：距離 ${activeTarget.universityName} 面試還有 $daysUntil 天")
            
            Result.success()
            
        } catch (e: Exception) {
            android.util.Log.e("InterviewCountdownWorker", "❌ 發送通知失敗", e)
            Result.retry()
        }
    }
    
    /**
     * 生成 AI 建議
     */
    private suspend fun generateAISuggestion(
        target: com.youthcareerguide.core.data.model.TargetEntity,
        daysUntil: Int
    ): String {
        return try {
            val prompt = """
                用戶距離 ${target.universityName} ${target.majorName} 的面試還有 $daysUntil 天。
                目前進度：${target.progress}%
                目前情況：${target.currentStatus}
                
                請生成一條簡短的今日學習建議（50字內），幫助用戶準備面試。
            """.trimIndent()
            
            // 調用 AI 生成建議（簡化版本，實際應該調用 API）
            // 這裡先返回默認建議
            when {
                daysUntil > 30 -> "距離面試還有一段時間，建議先打好基礎，逐步提升各項能力。"
                daysUntil > 14 -> "面試即將到來，建議加強面試技巧訓練，多做模擬面試。"
                daysUntil > 7 -> "面試就在眼前，建議重點複習面試常見問題，保持良好狀態。"
                else -> "面試即將開始，建議放鬆心態，回顧重點內容，準備好面試材料。"
            }
            
        } catch (e: Exception) {
            android.util.Log.e("InterviewCountdownWorker", "生成 AI 建議失敗", e)
            "繼續努力，保持良好狀態！"
        }
    }
    
    /**
     * 發送通知
     */
    private fun sendNotification(
        universityName: String,
        daysUntil: Int,
        suggestion: String
    ) {
        val notificationManager = applicationContext
            .getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        // 創建通知渠道（Android 8.0+）
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "面試倒數通知",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "面試倒數提醒通知"
            }
            notificationManager.createNotificationChannel(channel)
        }
        
        // 創建點擊意圖（跳轉到主頁）
        val intent = Intent(applicationContext, 
            Class.forName("com.youthcareerguide.app.MainActivity")
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )
        
        // 構建通知
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("距離 $universityName 面試還有 $daysUntil 天")
            .setContentText(suggestion)
            .setStyle(NotificationCompat.BigTextStyle().bigText(suggestion))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        notificationManager.notify(NOTIFICATION_ID, notification)
    }
    
    companion object {
        private const val CHANNEL_ID = "interview_countdown_channel"
        private const val NOTIFICATION_ID = 1001
        const val WORK_NAME = "interview_countdown_work"
        
        /**
         * 排程每日通知（每天早上 8:00）
         */
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .setRequiresBatteryNotLow(false)
                .build()
            
            // 計算到明天早上 8:00 的延遲時間
            val now = Calendar.getInstance()
            val next8AM = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 8)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                if (before(now) || equals(now)) {
                    add(Calendar.DATE, 1)
                }
            }
            
            val delay = next8AM.timeInMillis - now.timeInMillis
            
            val request = PeriodicWorkRequestBuilder<InterviewCountdownWorker>(
                repeatInterval = 1,
                repeatIntervalTimeUnit = TimeUnit.DAYS
            )
                .setConstraints(constraints)
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    WorkRequest.MIN_BACKOFF_MILLIS,
                    TimeUnit.MILLISECONDS
                )
                .build()
            
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                    WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
            
            android.util.Log.d("InterviewCountdownWorker", "✅ 已排程每日通知（每天早上 8:00）")
        }
    }
}

