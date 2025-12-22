package com.youthcareerguide.core.data.firebase

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.*
import com.youthcareerguide.core.common.Result
import com.youthcareerguide.core.data.cache.UniversityDataCache
import com.youthcareerguide.core.data.firebase.model.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject
import javax.inject.Singleton
import org.json.JSONArray
import org.json.JSONObject

/**
 * Firebase Firestore 大學資料庫 Repository
 * 
 * 功能：
 * - 大學資料 CRUD 操作
 * - 即時資料監聽
 * - 離線快取支援（Firebase + 持久化快取）
 * - 複雜查詢與篩選
 * 
 * 快取策略：
 * 1. 記憶體快取（最快）- UniversityDataCache
 * 2. 磁碟快取（持久化）- UniversityDataCache
 * 3. Firebase 本地快取（離線支援）
 * 4. Firebase 伺服器（最新資料）
 * 
 * 注意：此 Repository 直接使用 Firebase 實際路徑
 * 實際路徑結構：/universities/{大學名稱}
 * 
 * @author Youth Career Guide Team
 * @since 2024-10-25
 * @updated 2025-10-26 - 加入持久化快取
 */
@Singleton
class FirebaseUniversityRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val context: Context
) {
    // 持久化快取管理器
    private val dataCache: UniversityDataCache by lazy {
        UniversityDataCache.getInstance(context)
    }
    companion object {
        private const val TAG = "FirebaseUniversityRepository"
        
        // Firebase 實際路徑：/universities/{大學名稱}
        // 每個大學直接作為 universities 集合下的文檔
        private const val COLLECTION_UNIVERSITIES = "universities"  // 大學集合名稱
        
        // 已知的大學列表（子集合名稱）- 用於快速查詢
        // 如果為空，將嘗試動態發現所有大學
        // 更新於 2025-10-26：根據 FirebaseDataImporter 中的實際列表
        private val KNOWN_UNIVERSITIES = listOf(
            "上海交通大學",
            "中國海洋大學",
            "中國科學院大學",
            "南京大學",
            "復旦大學",
            "同濟大學",
            "東北大學",
            "浙江大學"
        )
        
        private const val COLLECTION_DEPARTMENTS = "departments"
        private const val COLLECTION_ADMISSIONS = "admissions"
        private const val COLLECTION_FACILITIES = "facilities"
        private const val COLLECTION_NEWS = "news"
        
        private const val PAGE_SIZE = 20
        private const val MAX_QUERY_RESULTS = 100
        
        // 緩存過期時間（5分鐘）
        private const val CACHE_EXPIRY_MS = 5 * 60 * 1000L
    }
    
    // ==================== 緩存機制 ====================
    
    // 單個大學資料緩存
    private data class CachedUniversity(
        val data: FirebaseUniversity,
        val timestamp: Long
    )
    
    // 大學列表緩存
    private data class CachedUniversityList(
        val data: List<FirebaseUniversity>,
        val timestamp: Long
    )
    
    // 緩存所有大學名稱列表
    private var cachedUniversityNames: List<String>? = null
    
    // 單個大學資料緩存 Map（universityId -> CachedUniversity）
    private val universityCache = mutableMapOf<String, CachedUniversity>()
    
    // 大學列表緩存 Map（查詢鍵 -> CachedUniversityList）
    private val universityListCache = mutableMapOf<String, CachedUniversityList>()
    
    /**
     * 檢查緩存是否過期
     */
    private fun isCacheExpired(timestamp: Long): Boolean {
        return System.currentTimeMillis() - timestamp > CACHE_EXPIRY_MS
    }
    
    /**
     * 生成列表查詢的緩存鍵
     */
    private fun generateListCacheKey(
        query: String = "",
        sortBy: String = "ranking",
        limit: Int = PAGE_SIZE
    ): String {
        return "list_${query}_${sortBy}_$limit"
    }
    
    /**
     * 清除所有緩存
     */
    fun clearCache() {
        Log.d(TAG, "🗑️ 清除所有緩存")
        universityCache.clear()
        universityListCache.clear()
        cachedUniversityNames = null
    }
    
    /**
     * 清除特定大學的緩存
     */
    fun clearUniversityCache(universityId: String) {
        Log.d(TAG, "🗑️ 清除大學緩存: $universityId")
        universityCache.remove(universityId)
        // 也清除列表緩存，因為可能包含此大學
        universityListCache.clear()
    }
    
    /**
     * 動態獲取所有大學名稱
     * 通過查詢 /universities/ 集合來發現所有大學
     */
    private suspend fun getAllUniversityNames(): List<String> {
        // 如果已緩存，直接返回
        cachedUniversityNames?.let { return it }
        
        return try {
            Log.d(TAG, "🔍 開始動態發現所有大學...")
            
            // 獲取 /universities 集合引用
            val universitiesCollection = firestore.collection(COLLECTION_UNIVERSITIES)
            
            // 直接查詢 universities 集合中的所有文檔
            val snapshot = universitiesCollection.get().await()
            
            val universityNames = mutableSetOf<String>()
            
            // 從查詢結果中提取大學名稱（使用文檔 ID）
            // 🔧 過濾重複數據：保留隨機 ID（正確數據），跳過大學名稱 ID（重複數據）
            for (document in snapshot.documents) {
                val docId = document.id
                
                // 判斷文檔 ID 類型：
                // - 隨機 ID（正確）：全是英文字母數字，如 "xFptKxaEijQU4JykWUKv" ✓
                // - 大學名稱 ID（重複）：包含中文字符，如 "上海交通大學" ✗
                val isRandomId = docId.all { it.isLetterOrDigit() && it.code < 128 }
                
                if (isRandomId) {
                    // 隨機 ID = 正確的完整數據，保留
                    // 需要從文檔內容中獲取實際大學名稱
                    val universityName = document.getString("name") ?: docId
                    universityNames.add(docId)  // 使用文檔 ID（隨機 ID）作為唯一標識
                    Log.d(TAG, "   ✅ 發現大學: $universityName (ID: $docId)")
                } else {
                    // 大學名稱 ID = 重複數據，跳過
                    Log.d(TAG, "   ⏭️ 跳過重複數據: $docId")
                }
            }
            
            // 如果查詢結果為空，使用已知列表作為後備
            if (universityNames.isEmpty()) {
                Log.w(TAG, "   ⚠️ 未找到任何大學，使用已知列表")
                universityNames.addAll(KNOWN_UNIVERSITIES)
            }
            
            val result = universityNames.toList()
            cachedUniversityNames = result
            
            Log.d(TAG, "✅ 共發現 ${result.size} 所大學")
            result
        } catch (e: Exception) {
            Log.e(TAG, "❌ 動態發現大學失敗，使用已知列表", e)
            KNOWN_UNIVERSITIES
        }
    }
    
    /**
     * 獲取特定大學的文檔引用
     * 完整路徑：/universities/{universityId}
     * 
     * 注意：universityId 可能是隨機 ID（如 "xFptKxaEijQU4JykWUKv"）或大學名稱
     */
    private fun getUniversityDocument(universityId: String): DocumentReference {
        return firestore.collection(COLLECTION_UNIVERSITIES)
            .document(universityId)
    }
    
    // ==================== 基本 CRUD 操作 ====================
    
    /**
     * 獲取所有大學列表（分頁）
     * @param limit 每頁數量，預設 1000（顯示所有）
     * @param forceRefresh 是否強制從服務器刷新，預設 false（優先使用緩存）
     * @return Result<List<FirebaseUniversity>>
     */
    suspend fun getAllUniversities(limit: Int = 1000, forceRefresh: Boolean = false): Result<List<FirebaseUniversity>> {
        return try {
            // 先檢查持久化快取（記憶體快取 + 磁碟快取）
            if (!forceRefresh) {
                val cachedList = dataCache.getUniversityList(
                    query = "",
                    sortBy = "ranking",
                    ascending = true,
                    limit = limit
                )
                if (cachedList != null && cachedList.isNotEmpty()) {
                    // 持久化快取命中，直接返回（無需日誌，減少噪音）
                    return Result.success(cachedList)
                }
            }
            
            // 檢查舊的記憶體快取（向後兼容）
            val cacheKey = generateListCacheKey(query = "", sortBy = "ranking", limit = limit)
            if (!forceRefresh) {
                universityListCache[cacheKey]?.let { cached ->
                    if (!isCacheExpired(cached.timestamp)) {
                        return Result.success(cached.data)
                    }
                }
            }
            
            Log.d(TAG, "🌐 從 Firebase 載入大學列表 (forceRefresh: $forceRefresh)")
            val source = if (forceRefresh) Source.SERVER else Source.DEFAULT
            
            // 獲取所有大學名稱（動態發現 + 已知列表）
            val universityNames = getAllUniversityNames()
            Log.d(TAG, "   📋 將查詢 ${universityNames.size} 所大學")
            
            // 🚀 並行查詢所有大學（9倍加速！）
            Log.d(TAG, "🚀 開始並行查詢 ${universityNames.size} 所大學...")
            val startTime = System.currentTimeMillis()
            
            val universities = kotlinx.coroutines.supervisorScope {
                universityNames
                    .chunked(20)  // 每批20所大學，避免並發過高
                    .flatMap { chunk ->
                        chunk.map { universityName ->
                            async {
                                try {
                                    // 先檢查單個大學的緩存
                                    val cachedUniversity = universityCache[universityName]
                                    if (cachedUniversity != null && 
                                        !isCacheExpired(cachedUniversity.timestamp) && 
                                        !forceRefresh) {
                                        Log.d(TAG, "   ✅ 從緩存: $universityName")
                                        return@async cachedUniversity.data
                                    }
                                    
                                    // 從Firebase查詢
                                    val snapshot = getUniversityDocument(universityName)
                                        .get(source)
                                        .await()
                                    
                                    if (snapshot.exists()) {
                                        snapshot.toFirebaseUniversity()?.also { university ->
                                            // 存入緩存
                                            universityCache[universityName] = CachedUniversity(
                                                data = university,
                                                timestamp = System.currentTimeMillis()
                                            )
                                            Log.d(TAG, "   ✅ 查詢成功: $universityName")
                                        }
                                    } else {
                                        Log.w(TAG, "   ❌ 文檔不存在: $universityName")
                                        null
                                    }
                                } catch (e: kotlinx.coroutines.CancellationException) {
                                    // 單個任務被取消時，不要取消整體；返回null並繼續
                                    Log.w(TAG, "   ⛔️ 子任務取消: $universityName")
                                    null
                                } catch (e: Exception) {
                                    Log.w(TAG, "   ⚠️ 查詢失敗: $universityName - ${e.message}")
                                    null
                                }
                            }
                        }.awaitAll().filterNotNull()
                    }
            }
            
            val elapsed = System.currentTimeMillis() - startTime
            Log.d(TAG, "✅ 並行查詢完成：${universities.size}所大學，耗時 ${elapsed}ms")
            
            Log.d(TAG, "✅ 成功載入 ${universities.size} 所大學")
            
            // 按排名排序
            val sorted = universities.sortedBy { it.ranking?.domestic ?: Int.MAX_VALUE }
            
            // 應用分頁限制
            val result = sorted.take(limit)
            
            // 存入舊的記憶體緩存（向後兼容）
            universityListCache[cacheKey] = CachedUniversityList(
                data = result,
                timestamp = System.currentTimeMillis()
            )
            
            // 🆕 存入持久化快取（記憶體 + 磁碟）
            dataCache.putUniversityList(
                universities = result,
                query = "",
                sortBy = "ranking",
                ascending = true,
                limit = limit
            )
            Log.d(TAG, "   💾 已存入持久化快取")
            
            Result.success(result)
    } catch (e: Exception) {
            Log.e(TAG, "❌ 載入大學列表失敗", e)
        Result.failure(e)
        }
    }
    
    /**
     * 根據 ID 獲取大學詳情
     * @param universityId 大學 ID（大學名稱）
     * @param forceRefresh 是否強制從服務器刷新，預設 false（優先使用緩存）
     * @return Result<FirebaseUniversity?>
     */
    suspend fun getUniversityById(universityId: String, forceRefresh: Boolean = false): Result<FirebaseUniversity?> {
        return try {
            // 先檢查持久化快取（記憶體快取 + 磁碟快取）
            if (!forceRefresh) {
                val cachedUniversity = dataCache.getUniversity(universityId)
                if (cachedUniversity != null) {
                    // 持久化快取命中，直接返回（無需日誌，減少噪音）
                    return Result.success(cachedUniversity)
                }
            }
            
            // 檢查舊的記憶體緩存（向後兼容）
            if (!forceRefresh) {
                universityCache[universityId]?.let { cached ->
                    if (!isCacheExpired(cached.timestamp)) {
                        return Result.success(cached.data)
                    }
                }
            }
            
            Log.d(TAG, "🌐 從 Firebase 載入大學: $universityId (forceRefresh: $forceRefresh)")
            
        val source = if (forceRefresh) Source.SERVER else Source.DEFAULT
            
            // universityId 就是大學名稱
            val snapshot = getUniversityDocument(universityId)
            .get(source)
            .await()
        
            if (snapshot.exists()) {
                val university = snapshot.toFirebaseUniversity()
                if (university != null) {
                    Log.d(TAG, "   ✅ 解析成功: ${university.name}")
                    // 存入舊的記憶體緩存（向後兼容）
                    universityCache[universityId] = CachedUniversity(
                        data = university,
                        timestamp = System.currentTimeMillis()
                    )
                    // 🆕 存入持久化快取（記憶體 + 磁碟）
                    dataCache.putUniversity(universityId, university)
                    Log.d(TAG, "   💾 已存入持久化快取")
                } else {
                    Log.w(TAG, "   ⚠️ 解析失敗（返回 null）")
                }
                Result.success(university)
            } else {
                Log.w(TAG, "   ❌ 文檔不存在")
                Result.success(null)
            }
    } catch (e: Exception) {
            Log.e(TAG, "❌ 獲取大學失敗: ${e.message}", e)
        Result.failure(e)
        }
    }
    
    /**
     * 新增或更新大學資料
     * @param university 大學資料
     * @return Result<Unit>
     */
    suspend fun saveUniversity(university: FirebaseUniversity): Result<Unit> = try {
        // university.id 應該是大學名稱
        getUniversityDocument(university.id)
            .set(university, SetOptions.merge())
            .await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    /**
     * 更新大學特定欄位
     * @param universityId 大學 ID（大學名稱）
     * @param fields 要更新的欄位及其值（支援嵌套欄位，如 "ranking.qs"）
     * @return Result<Unit>
     */
    suspend fun updateUniversityFields(universityId: String, fields: Map<String, Any?>): Result<Unit> = try {
        Log.d(TAG, "🔄 更新大學欄位: $universityId")
        Log.d(TAG, "   欄位: ${fields.keys.joinToString(", ")}")
        
        getUniversityDocument(universityId)
            .update(fields)
            .await()
        
        // 清除該大學的緩存
        universityCache.remove(universityId)
        
        Log.d(TAG, "   ✅ 更新成功")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(TAG, "❌ 更新大學欄位失敗: ${e.message}", e)
        Result.failure(e)
    }

    // ==================== 圖片 URL 操作（Images）====================

    /**
     * 一次性設定大學的圖片 URL（logo / thumbnail / campus list）
     */
    suspend fun setUniversityImages(
        universityId: String,
        logo: String? = null,
        thumbnail: String? = null,
        campus: List<String>? = null
    ): Result<Unit> {
        val fields = mutableMapOf<String, Any?>()
        if (logo != null) fields["images.logo"] = logo else fields["images.logo"] = null
        if (thumbnail != null) fields["images.thumbnail"] = thumbnail else fields["images.thumbnail"] = null
        if (campus != null) fields["images.campus"] = campus else fields["images.campus"] = null
        return updateUniversityFields(universityId, fields)
    }

    /**
     * 設定/清除 Logo URL
     */
    suspend fun setLogoUrl(universityId: String, logoUrl: String?): Result<Unit> {
        return updateUniversityFields(universityId, mapOf("images.logo" to logoUrl))
    }

    /**
     * 設定/清除縮圖 URL
     */
    suspend fun setThumbnailUrl(universityId: String, thumbnailUrl: String?): Result<Unit> {
        return updateUniversityFields(universityId, mapOf("images.thumbnail" to thumbnailUrl))
    }

    /**
     * 以 arrayUnion 方式新增一張校園圖片 URL（不重複）
     */
    suspend fun addCampusImage(universityId: String, imageUrl: String): Result<Unit> = try {
        Log.d(TAG, "➕ 新增校園圖片: $universityId -> $imageUrl")
        getUniversityDocument(universityId)
            .update("images.campus", FieldValue.arrayUnion(imageUrl))
            .await()
        universityCache.remove(universityId)
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(TAG, "❌ 新增校園圖片失敗: ${e.message}", e)
        Result.failure(e)
    }

    /**
     * 以 arrayRemove 方式移除一張校園圖片 URL
     */
    suspend fun removeCampusImage(universityId: String, imageUrl: String): Result<Unit> = try {
        Log.d(TAG, "➖ 移除校園圖片: $universityId -> $imageUrl")
        getUniversityDocument(universityId)
            .update("images.campus", FieldValue.arrayRemove(imageUrl))
            .await()
        universityCache.remove(universityId)
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(TAG, "❌ 移除校園圖片失敗: ${e.message}", e)
        Result.failure(e)
    }
    
    /**
     * 批次新增大學資料
     * @param universities 大學列表
     * @return Result<Unit>
     */
    suspend fun saveUniversitiesBatch(universities: List<FirebaseUniversity>): Result<Unit> = try {
        val batch = firestore.batch()
        
        universities.forEach { university ->
            val docRef = getUniversityDocument(university.id)
            batch.set(docRef, university, SetOptions.merge())
        }
        
        batch.commit().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    /**
     * 刪除大學資料
     * @param universityId 大學 ID（大學名稱）
     * @return Result<Unit>
     */
    suspend fun deleteUniversity(universityId: String): Result<Unit> = try {
        getUniversityDocument(universityId)
            .delete()
            .await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    /**
     * 從使用者提供的 JSON（含 region 與 list）批次上傳大學（忽略 region）
     * JSON 結構：
     * [ { "region": "台灣", "list": [ { "name": "大學名", "url": "圖片URL" }, ... ] }, ... ]
     * 寫入路徑：/universities/{大學名稱}
     * 寫入欄位：name, images.logo（若 URL 合法）
     * 已存在文件將以 merge 方式更新，不會覆蓋其他欄位
     * @param json 原始 JSON 字串
     * @param dryRun 若為 true 僅解析與統計，不寫入 Firestore
     */
    suspend fun importUniversitiesFromJson(json: String, dryRun: Boolean = false): Result<ImportSummary> = try {
        val root = JSONArray(json)
        var success = 0
        var skipped = 0
        val errors = mutableListOf<String>()

        fun isValidUrl(u: String?): Boolean {
            if (u.isNullOrBlank()) return false
            if (u.startsWith("x-raw-image://")) return false
            return u.startsWith("http://") || u.startsWith("https://")
        }

        // 先收集所有要寫入的資料，之後分批 batch 寫入
        val pendingWrites = mutableListOf<Pair<DocumentReference, Any>>()

        for (i in 0 until root.length()) {
            val group = root.optJSONObject(i) ?: continue
            val list = group.optJSONArray("list") ?: continue
            for (j in 0 until list.length()) {
                val item = list.optJSONObject(j) ?: continue
                val name = item.optString("name").trim()
                val url = item.optString("url").trim()

                if (name.isEmpty()) {
                    skipped++
                    continue
                }

                val images = if (isValidUrl(url)) Images(logo = url) else null
                val safeUrl = if (isValidUrl(url)) url else null

                if (dryRun) {
                    // 僅統計
                    success++
                    continue
                }

                try {
                    val uni = FirebaseUniversity(
                        id = name, // 以大學名稱作為文件 ID
                        name = name,
                        url = safeUrl, // 🆕 根文件層級 url 欄位
                        images = images
                    )
                    val docRef = getUniversityDocument(uni.id)
                    pendingWrites.add(docRef to uni)
                } catch (e: Exception) {
                    errors.add("$name -> ${e.message}")
                }
            }
        }

        if (!dryRun && pendingWrites.isNotEmpty()) {
            // Firestore 單一 batch 上限 500 個寫入，保守取 450
            val chunkSize = 450
            var written = 0
            for (chunk in pendingWrites.chunked(chunkSize)) {
                val batch = firestore.batch()
                chunk.forEach { (ref, obj) ->
                    batch.set(ref, obj, SetOptions.merge())
                }
                batch.commit().await()
                written += chunk.size
            }
            success += written
        }

        Result.success(ImportSummary(success = success, skipped = skipped, errors = errors))
    } catch (e: Exception) {
        Log.e(TAG, "❌ 解析/上傳失敗", e)
        Result.failure(e)
    }
    
    // ==================== 查詢與篩選 ====================
    
    /**
     * 搜尋大學（按名稱前綴匹配）
     * @param query 搜尋關鍵字
     * @param limit 結果數量限制
     * @return Result<List<FirebaseUniversity>>
     */
    suspend fun searchUniversities(
        query: String,
        limit: Int = 1000
    ): Result<List<FirebaseUniversity>> = try {
        // 先獲取所有大學（傳遞 Int.MAX_VALUE 以確保獲取全部）
        val allUniversities = when (val result = getAllUniversities(limit = Int.MAX_VALUE, forceRefresh = false)) {
            is Result.Success -> result.data
            else -> emptyList()
        }
        
        // 在客戶端進行搜索（名稱包含查詢字符串）
        val filtered = if (query.isBlank()) {
            allUniversities
        } else {
            allUniversities.filter { university ->
                university.name.contains(query, ignoreCase = true)
            }
        }
        
        // 🔧 去重：按大學名稱去重（解決重複大學問題）
        val deduplicated = filtered.distinctBy { it.name }
        
        Result.success(deduplicated.take(limit))
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    /**
     * 搜尋大學（支持排序）
     * @param query 搜尋關鍵字
     * @param sortBy 排序欄位（例如："ranking.domestic", "name", "tuition.undergraduate.perYear"）
     * @param ascending 是否升序排列
     * @param limit 結果數量限制，預設 1000（顯示所有）
     * @param forceRefresh 是否強制從服務器刷新，預設 false（使用緩存優先）
     * @return Result<List<FirebaseUniversity>>
     */
    suspend fun searchUniversities(
        query: String,
        sortBy: String,
        ascending: Boolean = true,
        limit: Int = 1000,
        forceRefresh: Boolean = false
    ): Result<List<FirebaseUniversity>> {
        return try {
            // 先獲取所有大學（傳遞 Int.MAX_VALUE 以確保獲取全部）
            val allUniversities = when (val result = getAllUniversities(limit = Int.MAX_VALUE, forceRefresh = forceRefresh)) {
                is Result.Success -> result.data
                else -> emptyList()
            }
            
            // 在客戶端進行搜索
            val filtered = if (query.isBlank()) {
                allUniversities
            } else {
                allUniversities.filter { university ->
                    university.name.contains(query, ignoreCase = true)
                }
            }
            
            // 🔧 去重：按大學名稱去重（解決重複大學問題）
            val deduplicated = filtered.distinctBy { it.name }
            
            // 在客戶端進行排序
            val sorted = when (sortBy) {
                "name" -> if (ascending) deduplicated.sortedBy { it.name } else deduplicated.sortedByDescending { it.name }
                "ranking.qs" -> if (ascending) deduplicated.sortedBy { it.ranking?.qs ?: Int.MAX_VALUE } 
                               else deduplicated.sortedByDescending { it.ranking?.qs ?: Int.MIN_VALUE }  // 🔧 QS排名排序
                "ranking.domestic" -> if (ascending) deduplicated.sortedBy { it.ranking?.domestic ?: Int.MAX_VALUE } 
                                     else deduplicated.sortedByDescending { it.ranking?.domestic ?: Int.MIN_VALUE }  // 🔧 國內排名排序
                "ranking.timesHigherEd" -> if (ascending) deduplicated.sortedBy { it.ranking?.timesHigherEd ?: Int.MAX_VALUE } 
                                           else deduplicated.sortedByDescending { it.ranking?.timesHigherEd ?: Int.MIN_VALUE }  // 🔧 THE排名排序
                "tuition.undergraduate.perYear" -> if (ascending) deduplicated.sortedBy { it.tuition?.undergraduate?.getPerYearInt() ?: Int.MAX_VALUE }
                                                   else deduplicated.sortedByDescending { it.tuition?.undergraduate?.getPerYearInt() ?: Int.MIN_VALUE }
                else -> deduplicated
            }
            
            Log.d(TAG, "✅ 搜尋完成：原始 ${filtered.size} 筆，去重後 ${deduplicated.size} 筆，返回 ${minOf(sorted.size, limit)} 筆")
            
            Result.success(sorted.take(limit))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 即時監聽大學資料（Real-time Flow）
     * @param limit 限制數量
     * @return Flow<List<FirebaseUniversity>>
     */
    fun observeUniversitiesRealtime(limit: Int = PAGE_SIZE): Flow<List<FirebaseUniversity>> = callbackFlow {
        val listeners = mutableListOf<ListenerRegistration>()
        val universities = mutableMapOf<String, FirebaseUniversity>()
        
        // 為每個已知大學添加監聽器
        KNOWN_UNIVERSITIES.forEach { universityName ->
            val listener = getUniversityDocument(universityName)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                
                    if (snapshot != null && snapshot.exists()) {
                        snapshot.toFirebaseUniversity()?.let { uni ->
                            universities[universityName] = uni
                        }
                    } else {
                        universities.remove(universityName)
                    }
                    
                    // 發送更新後的列表（按排名排序）
                    val sorted = universities.values
                        .sortedBy { it.ranking?.domestic ?: Int.MAX_VALUE }
                        .take(limit)
                    trySend(sorted)
                }
            listeners.add(listener)
        }
        
        awaitClose { 
            listeners.forEach { it.remove() }
        }
    }
    
    /**
     * 按城市查詢大學
     * @param city 城市名稱
     * @param forceRefresh 是否強制從服務器刷新，預設 true（確保獲取最新數據）
     * @return Result<List<FirebaseUniversity>>
     */
    suspend fun getUniversitiesByCity(city: String, forceRefresh: Boolean = true): Result<List<FirebaseUniversity>> = try {
        // 先獲取所有大學
        val allUniversities = when (val result = getAllUniversities(forceRefresh = forceRefresh)) {
            is Result.Success -> result.data
            else -> emptyList()
        }
        
        // 在客戶端進行篩選
        val filtered = allUniversities.filter { it.city == city }
            .sortedBy { it.ranking?.domestic ?: Int.MAX_VALUE }
        
        Result.success(filtered)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    /**
     * 按大學類型查詢
     * @param type 大學類型（PUBLIC, PRIVATE, TECHNICAL, VOCATIONAL）
     * @param forceRefresh 是否強制從服務器刷新，預設 true（確保獲取最新數據）
     * @return Result<List<FirebaseUniversity>>
     */
    suspend fun getUniversitiesByType(type: String, forceRefresh: Boolean = true): Result<List<FirebaseUniversity>> = try {
        // 先獲取所有大學
        val allUniversities = when (val result = getAllUniversities(forceRefresh = forceRefresh)) {
            is Result.Success -> result.data
            else -> emptyList()
        }
        
        // 在客戶端進行篩選
        val filtered = allUniversities.filter { it.type == type }
            .sortedBy { it.ranking?.domestic ?: Int.MAX_VALUE }
        
        Result.success(filtered)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    /**
     * 複雜條件篩選大學
     * @param filters 篩選條件
     * @param forceRefresh 是否強制從服務器刷新，預設 true（確保獲取最新數據）
     * @return Result<List<FirebaseUniversity>>
     */
    suspend fun filterUniversities(filters: UniversityFilters, forceRefresh: Boolean = true): Result<List<FirebaseUniversity>> = try {
        // 先獲取所有大學
        var universities = when (val result = getAllUniversities(forceRefresh = forceRefresh)) {
            is Result.Success -> result.data
            else -> emptyList()
        }
        
        // 在客戶端進行篩選
        
        // 城市篩選
        filters.city?.let { city ->
            universities = universities.filter { it.city == city }
        }
        
        // 大學類型篩選
        filters.type?.let { type ->
            universities = universities.filter { it.type == type }
        }
        
        // 學費上限篩選
        filters.maxTuition?.let { maxTuition ->
            universities = universities.filter { 
                (it.tuition?.undergraduate?.getPerYearInt() ?: Int.MAX_VALUE) <= maxTuition 
            }
        }
        
        // 排名篩選（只取前 N 名）
        filters.maxRanking?.let { maxRanking ->
            universities = universities.filter { 
                (it.ranking?.domestic ?: Int.MAX_VALUE) <= maxRanking 
            }
        }
        
        // 排序
        val sorted = when (filters.sortBy) {
            SortField.RANKING_ASC -> universities.sortedBy { it.ranking?.domestic ?: Int.MAX_VALUE }
            SortField.RANKING_DESC -> universities.sortedByDescending { it.ranking?.domestic ?: Int.MIN_VALUE }
            SortField.TUITION_ASC -> universities.sortedBy { it.tuition?.undergraduate?.getPerYearInt() ?: Int.MAX_VALUE }
            SortField.TUITION_DESC -> universities.sortedByDescending { it.tuition?.undergraduate?.getPerYearInt() ?: Int.MIN_VALUE }
            SortField.NAME_ASC -> universities.sortedBy { it.name }
            SortField.NAME_DESC -> universities.sortedByDescending { it.name }
        }
        
        // 限制結果數量
        Result.success(sorted.take(filters.limit))
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    /**
     * 獲取 Top N 排名大學
     * @param topN 前 N 名
     * @param forceRefresh 是否強制從服務器刷新，預設 true（確保獲取最新數據）
     * @return Result<List<FirebaseUniversity>>
     */
    suspend fun getTopUniversities(topN: Int = 10, forceRefresh: Boolean = true): Result<List<FirebaseUniversity>> = try {
        // 先獲取所有大學
        val allUniversities = when (val result = getAllUniversities(forceRefresh = forceRefresh)) {
            is Result.Success -> result.data
            else -> emptyList()
        }
        
        // 按排名排序並取前 N 名
        val topUniversities = allUniversities
            .sortedBy { it.ranking?.domestic ?: Int.MAX_VALUE }
            .take(topN)
        
        Result.success(topUniversities)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    // ==================== 分頁查詢 ====================
    
    /**
     * 分頁查詢結果
     */
    data class PaginatedResult(
        val universities: List<FirebaseUniversity>,
        val lastDocument: DocumentSnapshot?,
        val hasMore: Boolean
    )
    
    /**
     * 獲取下一頁資料
     * 注意：由於使用硬編碼列表，分頁功能簡化為按索引分頁
     * @param lastDocument 上一頁最後一個文檔（未使用）
     * @param pageSize 每頁數量
     * @return Result<PaginatedResult>
     */
    suspend fun getNextPage(
        lastDocument: DocumentSnapshot?,
        pageSize: Int = PAGE_SIZE
    ): Result<PaginatedResult> = try {
        // 獲取所有大學並排序
        val allUniversities = when (val result = getAllUniversities(forceRefresh = false)) {
            is Result.Success -> result.data
            else -> emptyList()
        }
        
        // 簡化的分頁：只返回第一頁
        val universities = allUniversities.take(pageSize)
        val hasMore = allUniversities.size > pageSize
        
        Result.success(PaginatedResult(universities, null, hasMore))
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    // ==================== 即時監聽 ====================
    
    /**
     * 即時監聽所有大學資料變更
     * @return Flow<List<FirebaseUniversity>>
     */
    fun observeUniversities(): Flow<List<FirebaseUniversity>> = callbackFlow {
        val listeners = mutableListOf<ListenerRegistration>()
        val universities = mutableMapOf<String, FirebaseUniversity>()
        
        // 為每個已知大學添加監聽器
        KNOWN_UNIVERSITIES.forEach { universityName ->
            val listener = getUniversityDocument(universityName)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                
                    if (snapshot != null && snapshot.exists()) {
                        snapshot.toFirebaseUniversity()?.let { uni ->
                            universities[universityName] = uni
                        }
                    } else {
                        universities.remove(universityName)
                    }
                    
                    // 發送更新後的列表（按排名排序）
                    val sorted = universities.values
                        .sortedBy { it.ranking?.domestic ?: Int.MAX_VALUE }
                    trySend(sorted)
                }
            listeners.add(listener)
        }
        
        awaitClose { 
            listeners.forEach { it.remove() }
        }
    }
    
    /**
     * 監聽特定大學的資料變更
     * @param universityId 大學 ID（大學名稱）
     * @return Flow<FirebaseUniversity?>
     */
    fun observeUniversity(universityId: String): Flow<FirebaseUniversity?> = callbackFlow {
        val listener = getUniversityDocument(universityId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                trySend(snapshot?.toFirebaseUniversity())
            }
        
        awaitClose { listener.remove() }
    }
    
    // ==================== 學科資料操作 ====================
    
    /**
     * 獲取大學的所有學科
     * @param universityId 大學 ID（大學名稱）
     * @param forceRefresh 是否強制從服務器刷新，預設 true（確保獲取最新數據）
     * @return Result<List<FirebaseDepartment>>
     */
    suspend fun getDepartments(universityId: String, forceRefresh: Boolean = true): Result<List<FirebaseDepartment>> = try {
        val source = if (forceRefresh) Source.SERVER else Source.DEFAULT
        val snapshot = getUniversityDocument(universityId)
            .collection(COLLECTION_DEPARTMENTS)
            .orderBy("name")
            .get(source)
            .await()
        
        Result.success(snapshot.documents.mapNotNull { it.toFirebaseDepartment() })
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    /**
     * 獲取特定學科詳情
     * @param universityId 大學 ID（大學名稱）
     * @param departmentId 學科 ID
     * @return Result<FirebaseDepartment?>
     */
    suspend fun getDepartment(
        universityId: String,
        departmentId: String
    ): Result<FirebaseDepartment?> = try {
        val snapshot = getUniversityDocument(universityId)
            .collection(COLLECTION_DEPARTMENTS)
            .document(departmentId)
            .get()
            .await()
        
        Result.success(snapshot.toFirebaseDepartment())
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    /**
     * 按類別查詢學科（跨大學）
     * @param category 學科類別
     * @return Result<List<FirebaseDepartment>>
     */
    suspend fun getDepartmentsByCategory(category: String): Result<List<FirebaseDepartment>> = try {
        val snapshot = firestore.collectionGroup(COLLECTION_DEPARTMENTS)
            .whereEqualTo("category", category)
            .get()
            .await()
        
        Result.success(snapshot.documents.mapNotNull { it.toFirebaseDepartment() })
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    // ==================== 入學要求操作 ====================
    
    /**
     * 獲取大學的入學要求
     * @param universityId 大學 ID（大學名稱）
     * @param year 學年度（可選）
     * @param forceRefresh 是否強制從服務器刷新，預設 true（確保獲取最新數據）
     * @return Result<List<FirebaseAdmission>>
     */
    suspend fun getAdmissions(
        universityId: String,
        year: Int? = null,
        forceRefresh: Boolean = true
    ): Result<List<FirebaseAdmission>> = try {
        val source = if (forceRefresh) Source.SERVER else Source.DEFAULT
        var query: Query = getUniversityDocument(universityId)
            .collection(COLLECTION_ADMISSIONS)
        
        year?.let {
            query = query.whereEqualTo("year", it)
        }
        
        val snapshot = query
            .orderBy("year", Query.Direction.DESCENDING)
            .get(source)
            .await()
        
        Result.success(snapshot.documents.mapNotNull { it.toFirebaseAdmission() })
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    // ==================== 校園設施操作 ====================
    
    /**
     * 獲取大學的校園設施
     * @param universityId 大學 ID（大學名稱）
     * @param forceRefresh 是否強制從服務器刷新，預設 true（確保獲取最新數據）
     * @return Result<List<FirebaseFacility>>
     */
    suspend fun getFacilities(universityId: String, forceRefresh: Boolean = true): Result<List<FirebaseFacility>> = try {
        val source = if (forceRefresh) Source.SERVER else Source.DEFAULT
        val snapshot = getUniversityDocument(universityId)
            .collection(COLLECTION_FACILITIES)
            .orderBy("name")
            .get(source)
            .await()
        
        Result.success(snapshot.documents.mapNotNull { it.toFirebaseFacility() })
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    // ==================== 大學新聞操作 ====================
    
    /**
     * 獲取大學新聞
     * @param universityId 大學 ID（大學名稱）
     * @param limit 數量限制
     * @param forceRefresh 是否強制從服務器刷新，預設 true（確保獲取最新數據）
     * @return Result<List<FirebaseUniversityNews>>
     */
    suspend fun getNews(
        universityId: String,
        limit: Int = 10,
        forceRefresh: Boolean = true
    ): Result<List<FirebaseUniversityNews>> = try {
        val source = if (forceRefresh) Source.SERVER else Source.DEFAULT
        val snapshot = getUniversityDocument(universityId)
            .collection(COLLECTION_NEWS)
            .orderBy("publishedAt", Query.Direction.DESCENDING)
            .limit(limit.toLong())
            .get(source)
            .await()
        
        Result.success(snapshot.documents.mapNotNull { it.toFirebaseUniversityNews() })
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    // ==================== 統計資料 ====================
    
    /**
     * 獲取大學總數
     * @return Result<Int>
     */
    suspend fun getUniversityCount(): Result<Int> = try {
        // 返回已知大學的數量
        Result.success(KNOWN_UNIVERSITIES.size)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    /**
     * 獲取按城市分組的統計資料
     * @return Result<Map<String, Int>>
     */
    suspend fun getUniversitiesByCity(): Result<Map<String, Int>> = try {
        // 獲取所有大學
        val allUniversities = when (val result = getAllUniversities(forceRefresh = false)) {
            is Result.Success -> result.data
            else -> emptyList()
        }
        
        // 按城市分組統計
        val cityCount = allUniversities
            .mapNotNull { it.city }
            .groupingBy { it }
            .eachCount()
        
        Result.success(cityCount)
    } catch (e: Exception) {
        Result.failure(e)
    }
}

/**
 * 篩選條件資料類
 */
data class UniversityFilters(
    val city: String? = null,
    val type: String? = null,
    val maxTuition: Int? = null,
    val maxRanking: Int? = null,
    val sortBy: SortField = SortField.RANKING_ASC,
    val limit: Int = 20
)

/**
 * 排序欄位
 */
enum class SortField {
    RANKING_ASC,
    RANKING_DESC,
    TUITION_ASC,
    TUITION_DESC,
    NAME_ASC,
    NAME_DESC
}

/**
 * 匯入摘要
 */
data class ImportSummary(
    val success: Int,
    val skipped: Int,
    val errors: List<String>
)

// ==================== 擴展函數：DocumentSnapshot 轉換 ====================

private fun DocumentSnapshot.toFirebaseUniversity(): FirebaseUniversity? {
    return try {
        android.util.Log.d("FirebaseUniversityRepository", "         📝 開始解析文檔: ${this.id}")
        android.util.Log.d("FirebaseUniversityRepository", "         📦 文檔數據: ${this.data}")
        
        val university = toObject(FirebaseUniversity::class.java)
        
        if (university != null) {
            android.util.Log.d("FirebaseUniversityRepository", "         ✅ 解析成功: ${university.name}")
            // 🆕 詳細記錄學費信息
            android.util.Log.d("FirebaseUniversityRepository", "         💰 學費資訊:")
            android.util.Log.d("FirebaseUniversityRepository", "            - tuition object: ${university.tuition}")
            android.util.Log.d("FirebaseUniversityRepository", "            - undergraduate: ${university.tuition?.undergraduate}")
            android.util.Log.d("FirebaseUniversityRepository", "            - undergraduate.perYear: ${university.tuition?.undergraduate?.perYear}")
            android.util.Log.d("FirebaseUniversityRepository", "            - undergraduate.perSemester: ${university.tuition?.undergraduate?.perSemester}")
            android.util.Log.d("FirebaseUniversityRepository", "            - getPerYearInt(): ${university.tuition?.undergraduate?.getPerYearInt()}")
        } else {
            android.util.Log.w("FirebaseUniversityRepository", "         ⚠️ toObject 返回 null")
        }
        
        university
    } catch (e: Exception) {
        android.util.Log.e("FirebaseUniversityRepository", "         ❌ 解析異常: ${e.message}", e)
        android.util.Log.e("FirebaseUniversityRepository", "         📄 文檔內容: ${this.data}")
        null
    }
}

private fun DocumentSnapshot.toFirebaseDepartment(): FirebaseDepartment? {
    return try {
        toObject(FirebaseDepartment::class.java)
    } catch (e: Exception) {
        null
    }
}

private fun DocumentSnapshot.toFirebaseAdmission(): FirebaseAdmission? {
    return try {
        toObject(FirebaseAdmission::class.java)
    } catch (e: Exception) {
        null
    }
}

private fun DocumentSnapshot.toFirebaseFacility(): FirebaseFacility? {
    return try {
        toObject(FirebaseFacility::class.java)
    } catch (e: Exception) {
        null
    }
}

private fun DocumentSnapshot.toFirebaseUniversityNews(): FirebaseUniversityNews? {
    return try {
        toObject(FirebaseUniversityNews::class.java)
    } catch (e: Exception) {
        null
    }
}

