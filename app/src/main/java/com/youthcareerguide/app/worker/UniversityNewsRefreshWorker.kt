package com.youthcareerguide.app.worker

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import androidx.work.WorkerParameters
import androidx.work.ListenableWorker
import androidx.work.ListenableWorker.Result as WorkResult
import com.youthcareerguide.app.data.database.DocumentDatabase
import com.youthcareerguide.app.service.CachedUniversityNewsService
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 大學新聞每日刷新（SerpAPI）
 * 每天 00:00 本地時間刷新緩存，避免白天首次打開才請求。
 */
class UniversityNewsRefreshWorker(
    private val ctx: Context,
    params: WorkerParameters
) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): ListenableWorker.Result = withContext(Dispatchers.IO) {
        return@withContext try {
            android.util.Log.d("UniversityNewsRefresh", "🔄 開始每日新聞刷新...")
            val db = DocumentDatabase.getDatabase(ctx)
            val service = CachedUniversityNewsService(db.cachedNewsDao(), ctx)
            val list = service.forceRefresh()
            android.util.Log.d(
                "UniversityNewsRefresh",
                "✅ 刷新完成，取得 ${list.size} 條新聞"
            )
            WorkResult.success()
        } catch (e: Exception) {
            android.util.Log.e("UniversityNewsRefresh", "❌ 刷新失敗", e)
            // 返回成功以避免無限重試；次日再嘗試
            WorkResult.success()
        }
    }

    companion object {
        private const val WORK_NAME = "university_news_refresh_work"

        /**
         * 每天 00:00 本地時間觸發
         */
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val now = Calendar.getInstance()
            val nextMidnight = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= now.timeInMillis) add(Calendar.DATE, 1)
            }
            val delay = nextMidnight.timeInMillis - now.timeInMillis

            val request = PeriodicWorkRequestBuilder<UniversityNewsRefreshWorker>(1, TimeUnit.DAYS)
                .setConstraints(constraints)
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, WorkRequest.MIN_BACKOFF_MILLIS, TimeUnit.MILLISECONDS)
                .build()

            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)

            android.util.Log.d("UniversityNewsRefresh", "✅ 已排程每日 00:00 刷新大學新聞")
        }
    }
}

