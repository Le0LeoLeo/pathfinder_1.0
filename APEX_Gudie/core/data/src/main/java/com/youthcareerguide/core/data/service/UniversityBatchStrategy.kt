package com.youthcareerguide.core.data.service

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log

/**
 * 大学排名刷新的动态分批策略
 * 
 * 🎯 优化点：
 * - 根据网络状况动态调整批次大小
 * - Wi-Fi: 30-40所/批（减少批次数）
 * - 移动数据: 15-20所/批（避免超时）
 * - 弱网: 10所/批（提高成功率）
 */
class UniversityBatchStrategy(private val context: Context) {
    
    companion object {
        private const val TAG = "BatchStrategy"
        
        // 批次大小配置
        private const val BATCH_SIZE_WIFI = 35       // Wi-Fi环境：大批次
        private const val BATCH_SIZE_MOBILE = 20     // 移动数据：中等批次
        private const val BATCH_SIZE_WEAK = 10       // 弱网环境：小批次
        
        // 并发数配置
        private const val CONCURRENT_REQUESTS_WIFI = 3    // Wi-Fi：3个并发
        private const val CONCURRENT_REQUESTS_MOBILE = 2  // 移动数据：2个并发
        private const val CONCURRENT_REQUESTS_WEAK = 1    // 弱网：1个并发
    }
    
    /**
     * 网络类型
     */
    enum class NetworkType {
        WIFI,           // Wi-Fi
        MOBILE_FAST,    // 4G/5G
        MOBILE_SLOW,    // 2G/3G
        UNKNOWN         // 未知/无网络
    }
    
    /**
     * 批次配置
     */
    data class BatchConfig(
        val batchSize: Int,              // 每批大学数量
        val concurrentRequests: Int,     // 并发请求数
        val delayBetweenBatches: Long,   // 批次间延迟(ms)
        val networkType: NetworkType      // 网络类型
    )
    
    /**
     * 获取当前网络类型
     */
    fun getNetworkType(): NetworkType {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) 
            as? ConnectivityManager ?: return NetworkType.UNKNOWN
        
        val network = connectivityManager.activeNetwork ?: return NetworkType.UNKNOWN
        val capabilities = connectivityManager.getNetworkCapabilities(network) 
            ?: return NetworkType.UNKNOWN
        
        return when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> {
                NetworkType.WIFI
            }
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> {
                // 检测移动网络速度（基于下行带宽）
                val downBandwidth = capabilities.linkDownstreamBandwidthKbps
                if (downBandwidth > 5000) {  // > 5 Mbps
                    NetworkType.MOBILE_FAST
                } else {
                    NetworkType.MOBILE_SLOW
                }
            }
            else -> NetworkType.UNKNOWN
        }
    }
    
    /**
     * 获取最优批次配置
     */
    fun getOptimalBatchConfig(): BatchConfig {
        val networkType = getNetworkType()
        
        val config = when (networkType) {
            NetworkType.WIFI -> BatchConfig(
                batchSize = BATCH_SIZE_WIFI,
                concurrentRequests = CONCURRENT_REQUESTS_WIFI,
                delayBetweenBatches = 1000L,  // 1秒
                networkType = networkType
            )
            NetworkType.MOBILE_FAST -> BatchConfig(
                batchSize = BATCH_SIZE_MOBILE,
                concurrentRequests = CONCURRENT_REQUESTS_MOBILE,
                delayBetweenBatches = 1500L,  // 1.5秒
                networkType = networkType
            )
            NetworkType.MOBILE_SLOW -> BatchConfig(
                batchSize = BATCH_SIZE_WEAK,
                concurrentRequests = CONCURRENT_REQUESTS_WEAK,
                delayBetweenBatches = 2000L,  // 2秒
                networkType = networkType
            )
            NetworkType.UNKNOWN -> BatchConfig(
                batchSize = BATCH_SIZE_WEAK,
                concurrentRequests = CONCURRENT_REQUESTS_WEAK,
                delayBetweenBatches = 2500L,  // 2.5秒（保守策略）
                networkType = networkType
            )
        }
        
        Log.d(TAG, "📡 网络类型: ${networkType.name}")
        Log.d(TAG, "📦 批次大小: ${config.batchSize}所/批")
        Log.d(TAG, "🔀 并发数: ${config.concurrentRequests}")
        Log.d(TAG, "⏱️ 批次间延迟: ${config.delayBetweenBatches}ms")
        
        return config
    }
    
    /**
     * 动态划分批次
     */
    fun <T> createBatches(items: List<T>, config: BatchConfig): List<List<T>> {
        return items.chunked(config.batchSize)
    }
    
    /**
     * 估算总耗时（秒）
     */
    fun estimateTimeSeconds(totalUniversities: Int, config: BatchConfig): Int {
        val batchCount = (totalUniversities + config.batchSize - 1) / config.batchSize
        val parallelBatchCount = (batchCount + config.concurrentRequests - 1) / config.concurrentRequests
        
        // AI请求时间 + 批次延迟 + Firebase更新
        val aiTime = parallelBatchCount * 18  // 18秒/并发批次组
        val delayTime = (batchCount - 1) * (config.delayBetweenBatches / 1000)
        val firebaseTime = totalUniversities * 0.15  // 批量写：150ms/所（优化后）
        
        return (aiTime + delayTime + firebaseTime).toInt()
    }
}

