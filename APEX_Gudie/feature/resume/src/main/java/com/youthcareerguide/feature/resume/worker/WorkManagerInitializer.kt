package com.youthcareerguide.feature.resume.worker

import android.content.Context
import androidx.work.*

/**
 * WorkManager 初始化器
 * 负责配置和启动定期任务
 */
object WorkManagerInitializer {
    
    private const val CLEANUP_WORK_NAME = "file_cleanup_periodic"
    
    /**
     * 初始化所有周期性任务
     */
    fun initialize(context: Context) {
        // WorkManager 初始化
        // 文件清理等后台任务可以在这里配置
    }
    
    /**
     * 清除所有任务
     */
    fun cancelAllWorks(context: Context) {
        WorkManager.getInstance(context).cancelAllWork()
    }
}



