package com.youthcareerguide.core.data.cache

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.youthcareerguide.core.data.firebase.model.FirebaseUniversity
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.io.IOException

/**
 * 大學資料持久化快取管理器
 * 
 * 功能：
 * - 記憶體快取（一級快取）- 最快
 * - 磁碟快取（二級快取）- 持久化
 * - 自動過期管理
 * - 執行緒安全
 * 
 * @author Youth Career Guide Team
 * @since 2025-10-26
 */
class UniversityDataCache private constructor(private val context: Context) {
    
    companion object {
        private const val TAG = "UniversityDataCache"
        
        // 快取過期時間
        private const val CACHE_EXPIRY_MS = 30 * 60 * 1000L  // 30 分鐘
        private const val LIST_CACHE_EXPIRY_MS = 15 * 60 * 1000L  // 15 分鐘（列表更新頻率較高）
        
        // 快取文件名
        private const val CACHE_DIR = "university_cache"
        private const val SINGLE_CACHE_PREFIX = "university_"
        private const val LIST_CACHE_PREFIX = "list_"
        private const val NAMES_CACHE_FILE = "university_names.json"
        
        @Volatile
        private var instance: UniversityDataCache? = null
        
        /**
         * 獲取快取單例
         */
        fun getInstance(context: Context): UniversityDataCache {
            return instance ?: synchronized(this) {
                instance ?: UniversityDataCache(context.applicationContext).also {
                    instance = it
                }
            }
        }
    }
    
    // ==================== 資料結構 ====================
    
    /**
     * 快取項目
     */
    private data class CachedItem<T>(
        val data: T,
        val timestamp: Long
    )
    
    /**
     * 列表快取鍵
     */
    private data class ListCacheKey(
        val query: String,
        val sortBy: String,
        val ascending: Boolean,
        val limit: Int
    ) {
        fun toFileName(): String {
            return "${LIST_CACHE_PREFIX}${query}_${sortBy}_${ascending}_$limit.json"
        }
    }
    
    // ==================== 記憶體快取 ====================
    
    // 單個大學快取 (universityId -> CachedUniversity)
    private val memoryCache = mutableMapOf<String, CachedItem<FirebaseUniversity>>()
    
    // 列表快取 (ListCacheKey -> CachedList)
    private val listMemoryCache = mutableMapOf<ListCacheKey, CachedItem<List<FirebaseUniversity>>>()
    
    // 大學名稱列表快取
    private var universityNamesCache: CachedItem<List<String>>? = null
    
    // 執行緒安全鎖
    private val cacheMutex = Mutex()
    
    // Gson 實例
    private val gson = Gson()
    
    // 快取目錄
    private val cacheDir: File by lazy {
        File(context.cacheDir, CACHE_DIR).apply {
            if (!exists()) mkdirs()
        }
    }
    
    // ==================== 公開 API ====================
    
    /**
     * 獲取單個大學資料
     * @return 快取的大學資料，如果不存在或已過期則返回 null
     */
    suspend fun getUniversity(universityId: String): FirebaseUniversity? = cacheMutex.withLock {
        // 1. 先檢查記憶體快取（快速路徑）
        memoryCache[universityId]?.let { cached ->
            if (!isExpired(cached.timestamp, CACHE_EXPIRY_MS)) {
                // 記憶體快取命中，無需日誌輸出（減少日誌噪音）
                return cached.data
            } else {
                memoryCache.remove(universityId)
            }
        }
        
        // 2. 檢查磁碟快取
        val diskCache = loadFromDisk<FirebaseUniversity>("$SINGLE_CACHE_PREFIX$universityId.json")
        if (diskCache != null && !isExpired(diskCache.timestamp, CACHE_EXPIRY_MS)) {
            Log.d(TAG, "💿 磁碟快取命中: $universityId")
            // 回寫到記憶體快取
            memoryCache[universityId] = diskCache
            return diskCache.data
        }
        
        return null
    }
    
    /**
     * 保存單個大學資料
     */
    suspend fun putUniversity(universityId: String, university: FirebaseUniversity) = cacheMutex.withLock {
        Log.d(TAG, "💾 保存快取: $universityId")
        
        val cached = CachedItem(
            data = university,
            timestamp = System.currentTimeMillis()
        )
        
        // 1. 保存到記憶體
        memoryCache[universityId] = cached
        
        // 2. 保存到磁碟（異步）
        try {
            saveToDisk("$SINGLE_CACHE_PREFIX$universityId.json", cached)
            Log.d(TAG, "   ✅ 快取已保存: $universityId")
        } catch (e: Exception) {
            Log.e(TAG, "   ❌ 磁碟快取保存失敗: $universityId", e)
        }
    }
    
    /**
     * 獲取大學列表
     */
    suspend fun getUniversityList(
        query: String = "",
        sortBy: String = "ranking",
        ascending: Boolean = true,
        limit: Int = 20
    ): List<FirebaseUniversity>? = cacheMutex.withLock {
        val key = ListCacheKey(query, sortBy, ascending, limit)
        
        // 1. 先檢查記憶體快取（快速路徑）
        listMemoryCache[key]?.let { cached ->
            if (!isExpired(cached.timestamp, LIST_CACHE_EXPIRY_MS)) {
                // 記憶體快取命中，無需日誌輸出（減少日誌噪音）
                return cached.data
            } else {
                listMemoryCache.remove(key)
            }
        }
        
        // 2. 檢查磁碟快取
        val diskCache = loadFromDisk<List<FirebaseUniversity>>(key.toFileName())
        if (diskCache != null && !isExpired(diskCache.timestamp, LIST_CACHE_EXPIRY_MS)) {
            Log.d(TAG, "💿 磁碟快取命中列表: ${diskCache.data.size} 所大學")
            // 回寫到記憶體快取
            listMemoryCache[key] = diskCache
            return diskCache.data
        }
        
        return null
    }
    
    /**
     * 保存大學列表
     */
    suspend fun putUniversityList(
        universities: List<FirebaseUniversity>,
        query: String = "",
        sortBy: String = "ranking",
        ascending: Boolean = true,
        limit: Int = 20
    ) = cacheMutex.withLock {
        val key = ListCacheKey(query, sortBy, ascending, limit)
        Log.d(TAG, "💾 保存列表快取: ${universities.size} 所大學")
        
        val cached = CachedItem(
            data = universities,
            timestamp = System.currentTimeMillis()
        )
        
        // 1. 保存到記憶體
        listMemoryCache[key] = cached
        
        // 2. 保存到磁碟（異步）
        try {
            saveToDisk(key.toFileName(), cached)
            Log.d(TAG, "   ✅ 列表快取已保存")
        } catch (e: Exception) {
            Log.e(TAG, "   ❌ 磁碟快取保存失敗", e)
        }
    }
    
    /**
     * 獲取大學名稱列表
     */
    suspend fun getUniversityNames(): List<String>? = cacheMutex.withLock {
        // 1. 先檢查記憶體快取（快速路徑）
        universityNamesCache?.let { cached ->
            if (!isExpired(cached.timestamp, CACHE_EXPIRY_MS)) {
                // 記憶體快取命中，無需日誌輸出（減少日誌噪音）
                return cached.data
            } else {
                universityNamesCache = null
            }
        }
        
        // 2. 檢查磁碟快取
        val diskCache = loadFromDisk<List<String>>(NAMES_CACHE_FILE)
        if (diskCache != null && !isExpired(diskCache.timestamp, CACHE_EXPIRY_MS)) {
            Log.d(TAG, "💿 磁碟快取命中名稱列表: ${diskCache.data.size} 所大學")
            // 回寫到記憶體快取
            universityNamesCache = diskCache
            return diskCache.data
        }
        
        return null
    }
    
    /**
     * 保存大學名稱列表
     */
    suspend fun putUniversityNames(names: List<String>) = cacheMutex.withLock {
        Log.d(TAG, "💾 保存名稱列表快取: ${names.size} 所大學")
        
        val cached = CachedItem(
            data = names,
            timestamp = System.currentTimeMillis()
        )
        
        // 1. 保存到記憶體
        universityNamesCache = cached
        
        // 2. 保存到磁碟（異步）
        try {
            saveToDisk(NAMES_CACHE_FILE, cached)
            Log.d(TAG, "   ✅ 名稱列表快取已保存")
        } catch (e: Exception) {
            Log.e(TAG, "   ❌ 磁碟快取保存失敗", e)
        }
    }
    
    /**
     * 清除所有快取
     */
    suspend fun clearAll() = cacheMutex.withLock {
        Log.d(TAG, "🗑️ 清除所有快取")
        
        // 清除記憶體快取
        memoryCache.clear()
        listMemoryCache.clear()
        universityNamesCache = null
        
        // 清除磁碟快取
        try {
            cacheDir.listFiles()?.forEach { it.delete() }
            Log.d(TAG, "   ✅ 快取已清除")
        } catch (e: Exception) {
            Log.e(TAG, "   ❌ 磁碟快取清除失敗", e)
        }
    }
    
    /**
     * 清除過期快取
     */
    suspend fun clearExpired() = cacheMutex.withLock {
        Log.d(TAG, "🧹 清除過期快取")
        
        // 清除記憶體中的過期項目
        memoryCache.entries.removeAll { (id, cached) ->
            if (isExpired(cached.timestamp, CACHE_EXPIRY_MS)) {
                Log.d(TAG, "   清除過期記憶體快取: $id")
                true
            } else {
                false
            }
        }
        
        listMemoryCache.entries.removeAll { (key, cached) ->
            if (isExpired(cached.timestamp, LIST_CACHE_EXPIRY_MS)) {
                Log.d(TAG, "   清除過期列表快取: $key")
                true
            } else {
                false
            }
        }
        
        // 清除磁碟中的過期文件
        try {
            cacheDir.listFiles()?.forEach { file ->
                try {
                    val content = file.readText()
                    val jsonObject = gson.fromJson(content, Map::class.java)
                    val timestamp = (jsonObject["timestamp"] as? Number)?.toLong() ?: 0L
                    
                    if (isExpired(timestamp, CACHE_EXPIRY_MS)) {
                        file.delete()
                        Log.d(TAG, "   清除過期磁碟快取: ${file.name}")
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "   無法讀取快取文件: ${file.name}", e)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "   清除過期磁碟快取失敗", e)
        }
    }
    
    /**
     * 獲取快取統計信息
     */
    fun getCacheStats(): CacheStats {
        val memoryCount = memoryCache.size
        val listCount = listMemoryCache.size
        val diskCount = cacheDir.listFiles()?.size ?: 0
        val totalSize = cacheDir.listFiles()?.sumOf { it.length() } ?: 0L
        
        return CacheStats(
            memoryCachedUniversities = memoryCount,
            memoryCachedLists = listCount,
            diskCachedFiles = diskCount,
            totalDiskSize = totalSize
        )
    }
    
    /**
     * 快取統計信息
     */
    data class CacheStats(
        val memoryCachedUniversities: Int,
        val memoryCachedLists: Int,
        val diskCachedFiles: Int,
        val totalDiskSize: Long
    )
    
    // ==================== 私有方法 ====================
    
    /**
     * 檢查是否過期
     */
    private fun isExpired(timestamp: Long, expiryMs: Long): Boolean {
        return System.currentTimeMillis() - timestamp > expiryMs
    }
    
    /**
     * 保存到磁碟
     */
    private fun <T> saveToDisk(fileName: String, data: CachedItem<T>) {
        try {
            val file = File(cacheDir, fileName)
            val json = gson.toJson(data)
            file.writeText(json)
        } catch (e: IOException) {
            throw IOException("保存快取失敗: $fileName", e)
        }
    }
    
    /**
     * 從磁碟載入
     */
    private inline fun <reified T> loadFromDisk(fileName: String): CachedItem<T>? {
        return try {
            val file = File(cacheDir, fileName)
            if (!file.exists()) return null
            
            val json = file.readText()
            val type = object : TypeToken<CachedItem<T>>() {}.type
            gson.fromJson<CachedItem<T>>(json, type)
        } catch (e: Exception) {
            Log.w(TAG, "載入磁碟快取失敗: $fileName", e)
            null
        }
    }
}

