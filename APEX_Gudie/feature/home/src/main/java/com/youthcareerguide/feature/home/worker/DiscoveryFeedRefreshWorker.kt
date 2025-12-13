package com.youthcareerguide.feature.home.worker

import android.content.Context
import androidx.work.*
import com.youthcareerguide.feature.home.data.database.DiscoveryFeedDatabase
import com.youthcareerguide.feature.home.service.DiscoveryContentGenerator
import com.youthcareerguide.feature.home.data.model.toEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

/**
 * 發現流每日刷新 Worker
 * 每天自動刷新發現流內容並保存到本地
 */
class DiscoveryFeedRefreshWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    private val database = DiscoveryFeedDatabase.getDatabase(context)
    private val dao = database.discoveryFeedDao()
    private val generator = DiscoveryContentGenerator(context)
    
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("DiscoveryFeedRefreshWorker", "🔄 開始每日刷新發現流...")

            // 獲取今天的日期鍵
            val dateKey = getTodayDateKey()

            // 生成新的發現流內容
            val result = generator.generateDiscoveryContent()

            result.fold(
                onSuccess = { cards ->
                    // 轉換為 Entity 並保存
                    val entities = cards.map { it.toEntity(dateKey) }
                    dao.saveDiscoveryFeedForDate(dateKey, entities)

                    // 清理過期內容（保留最近7天）
                    val expiredTimestamp = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000L)
                    dao.deleteExpired(expiredTimestamp)

                    android.util.Log.d(
                        "DiscoveryFeedRefreshWorker",
                        "✅ 成功刷新發現流: ${cards.size} 條內容，日期: $dateKey"
                    )
                    // 成功情況下返回成功
                    Result.success()
                },
                onFailure = { error ->
                    android.util.Log.e(
                        "DiscoveryFeedRefreshWorker",
                        "❌ 生成發現流內容失敗",
                        error
                    )
                    // 即使失敗也返回成功，避免重試（明天會再次嘗試）
                    Result.success()
                }
            )
        } catch (e: Exception) {
            android.util.Log.e("DiscoveryFeedRefreshWorker", "❌ 刷新發現流失敗", e)
            // 失敗時返回重試，但使用指數退避
            Result.retry()
        }
    }
    
    /**
     * 獲取今天的日期鍵（格式：yyyy-MM-dd）
     */
    private fun getTodayDateKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }
    
    companion object {
        const val WORK_NAME = "discovery_feed_refresh_work"
        
        /**
         * 排程每日刷新（每天早上 6:00）
         */
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED) // 需要網絡連接（調用 AI API）
                .setRequiresBatteryNotLow(false)
                .build()
            
            // 計算到明天早上 6:00 的延遲時間
            val now = Calendar.getInstance()
            val next6AM = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 6)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                if (before(now) || equals(now)) {
                    add(Calendar.DATE, 1)
                }
            }
            
            val delay = next6AM.timeInMillis - now.timeInMillis
            
            val request = PeriodicWorkRequestBuilder<DiscoveryFeedRefreshWorker>(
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
            
            android.util.Log.d("DiscoveryFeedRefreshWorker", "✅ 已排程每日刷新（每天早上 6:00）")
        }
    }
}

