package com.youthcareerguide.core.data.service

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.core.network.BaiduQianfanApi
import com.youthcareerguide.core.network.QianfanMessage
import com.youthcareerguide.core.network.QianfanRequest
import com.youthcareerguide.core.network.QianfanWebSearch
import kotlinx.coroutines.async
import retrofit2.HttpException
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 大學排名刷新服務
 * 
 * 🎯 功能：
 * - 使用百度千帆 AI（帶 Web Search）獲取最新大學排名
 * - 批量處理大學列表
 * - 自動更新 Firebase 數據庫
 * - 錯誤重試機制
 * 
 * 📝 使用方法：
 * ```kotlin
 * val service = UniversityRankingRefreshService(context, firestore)
 * 
 * // 刷新單個大學
 * service.refreshSingleUniversity("國立台灣大學")
 * 
 * // 批量刷新
 * service.refreshUniversityRankings(listOf("國立台灣大學", "國立清華大學"))
 * ```
 * 
 * ⚠️ 注意事項：
 * - 請求間隔建議 2-3 秒，避免 API 限流
 * - 大批量刷新建議分批執行
 * - 需要在 strings.xml 中配置 qianfan_api_key
 * 
 * @since 2025-10-26
 */
@Singleton
class UniversityRankingRefreshService @Inject constructor(
    private val context: Context,
    private val firestore: FirebaseFirestore
) {
    companion object {
        private const val TAG = "RankingRefreshService"
        private const val COLLECTION_UNIVERSITIES = "universities"
        
        // API 請求間隔（毫秒）
        private const val REQUEST_DELAY_MS = 2500L
        
        // 重試配置
        private const val MAX_RETRIES = 3
        private const val RETRY_DELAY_MS = 5000L
    }
    
    /**
     * 排名數據結構
     */
    data class RankingData(
        val qs: Int?,
        val the: Int?,
        val arwu: Int?,
        val lastUpdated: Long = System.currentTimeMillis()
    )
    
    /**
     * 刷新結果
     */
    data class RefreshResult(
        val universityName: String,
        val success: Boolean,
        val rankingData: RankingData? = null,
        val errorMessage: String? = null
    )
    
    /**
     * 刷新單個大學的排名數據
     * 
     * @param universityName 大學名稱（僅需提供名稱）
     * @return RefreshResult 刷新結果
     */
    suspend fun refreshSingleUniversity(universityName: String): RefreshResult {
        return try {
            Log.d(TAG, "========================================")
            Log.d(TAG, "🔄 開始刷新排名: $universityName")
            
            // 1. 使用 AI 獲取排名數據
            val rankingData = fetchRankingFromAI(universityName)
            
            if (rankingData == null) {
                Log.w(TAG, "   ⚠️ AI 未返回有效排名數據")
                return RefreshResult(
                    universityName = universityName,
                    success = false,
                    errorMessage = "AI 未返回有效排名數據"
                )
            }
            
            Log.d(TAG, "   ✅ 獲取排名數據成功:")
            Log.d(TAG, "      QS: ${rankingData.qs}")
            Log.d(TAG, "      THE: ${rankingData.the}")
            Log.d(TAG, "      ARWU: ${rankingData.arwu}")
            
            // 2. 更新到 Firebase
            val updateSuccess = updateFirebaseRanking(universityName, rankingData)
            
            if (updateSuccess) {
                Log.d(TAG, "   ✅ Firebase 更新成功")
                RefreshResult(
                    universityName = universityName,
                    success = true,
                    rankingData = rankingData
                )
            } else {
                Log.e(TAG, "   ❌ Firebase 更新失敗")
                RefreshResult(
                    universityName = universityName,
                    success = false,
                    errorMessage = "Firebase 更新失敗"
                )
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "   ❌ 刷新失敗: ${e.message}", e)
            RefreshResult(
                universityName = universityName,
                success = false,
                errorMessage = e.message
            )
        } finally {
            Log.d(TAG, "========================================")
        }
    }
    
    /**
     * 批量刷新大學排名（逐個查詢模式）
     * 
     * @param universityNames 大學名稱列表（僅需提供名稱）
     * @param onProgress 進度回調 (current, total, universityName)
     * @return List<RefreshResult> 刷新結果列表
     */
    suspend fun refreshUniversityRankings(
        universityNames: List<String>,
        onProgress: ((Int, Int, String) -> Unit)? = null
    ): List<RefreshResult> {
        Log.d(TAG, "========================================")
        Log.d(TAG, "📊 開始批量刷新排名（逐個模式）")
        Log.d(TAG, "   總計: ${universityNames.size} 所大學")
        Log.d(TAG, "========================================")
        
        val results = mutableListOf<RefreshResult>()
        
        universityNames.forEachIndexed { index, universityName ->
            val current = index + 1
            val total = universityNames.size
            
            Log.d(TAG, "📍 進度: $current/$total - $universityName")
            onProgress?.invoke(current, total, universityName)
            
            // 刷新單個大學
            val result = refreshSingleUniversity(universityName)
            results.add(result)
            
            // 請求間隔，避免 API 限流
            if (index < universityNames.size - 1) {
                Log.d(TAG, "   ⏳ 等待 ${REQUEST_DELAY_MS / 1000} 秒...")
                delay(REQUEST_DELAY_MS)
            }
        }
        
        // 統計結果
        val successCount = results.count { it.success }
        val failCount = results.count { !it.success }
        
        Log.d(TAG, "========================================")
        Log.d(TAG, "📊 批量刷新完成")
        Log.d(TAG, "   成功: $successCount")
        Log.d(TAG, "   失敗: $failCount")
        Log.d(TAG, "========================================")
        
        return results
    }
    
    /**
     * 🆕 批量刷新大學排名（AI 一次性排序模式）
     * 
     * 💡 優點：
     * - 只需調用 1 次 AI API（而不是 N 次）
     * - 更快的執行速度
     * - 更準確的排名對比
     * 
     * @param universityNames 大學名稱列表
     * @param rankingType 排名類型（QS、THE、ARWU、Taiwan）
     * @param onProgress 進度回調 (current, total, status)
     * @return List<RefreshResult> 刷新結果列表
     */
    suspend fun refreshUniversityRankingsBatch(
        universityNames: List<String>,
        onProgress: ((Int, Int, String) -> Unit)? = null
    ): List<RefreshResult> {
        Log.e(TAG, "🔴🔴🔴 ========================================")
        Log.e(TAG, "🔴🔴🔴 Service 被調用：refreshUniversityRankingsBatch()")
        Log.e(TAG, "🔴🔴🔴 總計: ${universityNames.size} 所大學")
        Log.e(TAG, "🔴🔴🔴 前5所大學: ${universityNames.take(5)}")
        Log.e(TAG, "🔴🔴🔴 ========================================")
        
        try {
            Log.e(TAG, "🔴 步驟 1: 準備調用 AI...")
            // 步驟 1: 調用 AI 一次性獲取所有大學的所有排名（QS、THE、ARWU）
            onProgress?.invoke(0, universityNames.size, "正在請求 AI 獲取所有排名...")
            Log.e(TAG, "🔴 步驟 1: onProgress 回調已觸發")
            
            Log.e(TAG, "🔴 步驟 2: 調用 fetchBatchRankingsFromAI()...")
            val allRankings = fetchBatchRankingsFromAI(universityNames)
            Log.e(TAG, "🔴 步驟 2: fetchBatchRankingsFromAI() 返回，allRankings.size = ${allRankings.size}")
            
            if (allRankings.isEmpty()) {
                Log.e(TAG, "❌ AI 未返回任何排名數據")
                return universityNames.map { universityName ->
                    RefreshResult(
                        universityName = universityName,
                        success = false,
                        errorMessage = "AI 未返回排名數據"
                    )
                }
            }
            
            Log.d(TAG, "✅ AI 返回 ${allRankings.size} 所大學的排名數據")
            
            // 步驟 2: 🚀 並行更新 Firebase（分批並發，大幅提升速度）
            Log.d(TAG, "🚀 開始並行更新 ${allRankings.size} 所大學到 Firebase...")
            val updateStartTime = System.currentTimeMillis()
            
            val results = coroutineScope {
                allRankings.entries.toList()
                    .chunked(20)  // 每批20所大學，避免Firebase限流
                    .flatMapIndexed { batchIndex, chunk ->
                        Log.d(TAG, "   📦 批次 ${batchIndex + 1}: 並行更新 ${chunk.size} 所大學...")
                        
                        chunk.mapIndexed { indexInChunk, (universityName, rankingData) ->
                            async {
                                val globalIndex = batchIndex * 20 + indexInChunk
                                val current = globalIndex + 1
                                val total = allRankings.size
                                
                                try {
                                    // 🆕 更新前顯示進度
                                    onProgress?.invoke(current, total, "正在更新 $universityName...")
                                    
                                    Log.d(TAG, "      📤 ($current/$total): $universityName")
                                    Log.d(TAG, "         排名數據: QS=${rankingData.qs}, THE=${rankingData.the}, ARWU=${rankingData.arwu}")
                                    
                                    val updateSuccess = updateFirebaseRanking(universityName, rankingData)
                                    
                                    if (updateSuccess) {
                                        Log.d(TAG, "         ✅ 成功")
                                        // 🆕 更新後再次回調
                                        onProgress?.invoke(current, total, "✓ $universityName")
                                    } else {
                                        Log.e(TAG, "         ❌ 失敗")
                                    }
                                    
                                    RefreshResult(
                                        universityName = universityName,
                                        success = updateSuccess,
                                        rankingData = if (updateSuccess) rankingData else null,
                                        errorMessage = if (updateSuccess) null else "Firebase 更新失敗"
                                    )
                                } catch (e: Exception) {
                                    Log.e(TAG, "         ❌ 異常: ${e.message}")
                                    RefreshResult(
                                        universityName = universityName,
                                        success = false,
                                        errorMessage = e.message
                                    )
                                }
                            }
                        }.awaitAll()
                    }
            }
            
            val updateElapsed = System.currentTimeMillis() - updateStartTime
            Log.d(TAG, "✅ Firebase 並行更新完成：${results.size}所大學，耗時 ${updateElapsed}ms")
            
            // 統計結果
            val successCount = results.count { it.success }
            val failCount = results.count { !it.success }
            
            Log.d(TAG, "========================================")
            Log.d(TAG, "🎉 批量刷新完成（AI 一次性排序）")
            Log.d(TAG, "   成功: $successCount")
            Log.d(TAG, "   失敗: $failCount")
            Log.d(TAG, "========================================")
            
            return results
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 批量刷新失敗: ${e.message}", e)
            return universityNames.map { universityName ->
                RefreshResult(
                    universityName = universityName,
                    success = false,
                    errorMessage = e.message
                )
            }
        }
    }
    
    /**
     * 🆕 使用 AI 一次性獲取所有大學的所有排名系統（QS、THE、ARWU）
     * 分批處理，避免響應被截斷
     */
    private suspend fun fetchBatchRankingsFromAI(
        universityNames: List<String>
    ): Map<String, RankingData> {
        return try {
            Log.e(TAG, "🔴🔴🔴 fetchBatchRankingsFromAI() 開始執行")
            Log.e(TAG, "   大學數量: ${universityNames.size}")
            
            // 🔥 分批處理：每批 20 所大學，避免 AI 響應過長被截斷
            val BATCH_SIZE = 20
            val batches = universityNames.chunked(BATCH_SIZE)
            Log.e(TAG, "🔴 分批處理: 共 ${batches.size} 批，每批最多 $BATCH_SIZE 所大學")
            
            // 獲取 API Key
            val resourceId = context.resources.getIdentifier(
                "qianfan_api_key",
                "string",
                context.packageName
            )
            
            if (resourceId == 0) {
                val errorMsg = "API Key 資源未找到：qianfan_api_key"
                Log.e(TAG, "🔴🔴🔴 CRITICAL ERROR: $errorMsg")
                throw IllegalStateException(errorMsg)
            }
            
            val apiKey = context.getString(resourceId)
            
            Log.e(TAG, "🔴 API Key: ${apiKey.take(20)}... (長度: ${apiKey.length})")
            
            if (apiKey.isEmpty() || apiKey == "bce-v3/YOUR_API_KEY_HERE" || apiKey.startsWith("YOUR_")) {
                val errorMsg = "API Key 未配置或使用默認值。請在 strings.xml 中配置 qianfan_api_key"
                Log.e(TAG, "🔴🔴🔴 CRITICAL ERROR: $errorMsg")
                throw IllegalStateException(errorMsg)
            }
            
            // 創建 API 客戶端
            Log.e(TAG, "🔴 正在創建 BaiduQianfanApi 客戶端...")
            val qianfanApi = BaiduQianfanApi.create(apiKey)
            Log.e(TAG, "🔴 BaiduQianfanApi 客戶端創建成功")
            
            // 合併所有批次的結果
            val allRankings = mutableMapOf<String, RankingData>()
            
            batches.forEachIndexed { batchIndex, batch ->
                Log.e(TAG, "")
                Log.e(TAG, "🔴🔴🔴 ========== 第 ${batchIndex + 1}/${batches.size} 批 ==========")
                Log.e(TAG, "   大學數量: ${batch.size}")
                Log.e(TAG, "   前3所: ${batch.take(3)}")
                
                // 構建批量排名提示詞（獲取所有排名系統）
                val prompt = buildBatchRankingPrompt(batch)
                
                Log.e(TAG, "   提示詞長度: ${prompt.length} 字符")
                
                // 發送請求
                val request = QianfanRequest(
                    model = "ernie-4.5-turbo-128k", // 使用文心4.5Turbo模型（正確的模型名稱格式）
                    messages = listOf(
                        QianfanMessage(
                            role = "system",
                            content = "你是專業的大學排名數據專家。請提供準確的排名數據，並嚴格以純 JSON 格式返回。"
                        ),
                        QianfanMessage(role = "user", content = prompt)
                    ),
                    temperature = 0.1,
                    max_tokens = 8000,  // 使用合理的 max_tokens 值（8000 足夠處理20所大學的排名數據）
                    web_search = QianfanWebSearch(enable = true)
                )
                
                Log.e(TAG, "   🔴 正在發送請求到千帆 API...")
                Log.e(TAG, "   模型: ${request.model}")
                Log.e(TAG, "   max_tokens: ${request.max_tokens}")
                Log.e(TAG, "   提示詞前100字符: ${prompt.take(100)}...")
                
                val response = try {
                    qianfanApi.chat(request)
                } catch (e: HttpException) {
                    val errorBody = e.response()?.errorBody()?.string()
                    Log.e(TAG, "   ❌❌❌ HTTP 異常: ${e.code()}")
                    Log.e(TAG, "   使用的模型名稱: ${request.model}")
                    Log.e(TAG, "   錯誤響應體: $errorBody")
                    Log.e(TAG, "   異常訊息: ${e.message}")
                    
                    // 解析錯誤響應，檢查是否為 invalid_model 錯誤
                    if (errorBody != null && errorBody.contains("invalid_model")) {
                        Log.e(TAG, "   ⚠️⚠️⚠️ 檢測到 invalid_model 錯誤！")
                        Log.e(TAG, "   請確認：")
                        Log.e(TAG, "   1. 模型名稱 '${request.model}' 是否正確")
                        Log.e(TAG, "   2. API Key 是否有權限訪問該模型")
                        Log.e(TAG, "   3. 在百度千帆控制台檢查模型可用性")
                    }
                    
                    // 繼續處理下一批（不中斷整個流程）
                    return@forEachIndexed
                } catch (e: Exception) {
                    Log.e(TAG, "   ❌❌❌ 請求異常: ${e.javaClass.simpleName}")
                    Log.e(TAG, "   使用的模型名稱: ${request.model}")
                    Log.e(TAG, "   異常訊息: ${e.message}")
                    e.printStackTrace()
                    // 繼續處理下一批（不中斷整個流程）
                    return@forEachIndexed
                }
                
                if (response.hasError()) {
                    Log.e(TAG, "   ❌ 第 ${batchIndex + 1} 批失敗: ${response.getErrorMessage()}")
                    Log.e(TAG, "   錯誤代碼: ${response.error_code}")
                    Log.e(TAG, "   使用的模型名稱: ${request.model}")
                    
                    // 檢查是否為 invalid_model 錯誤
                    if (response.error_code == 100) {
                        Log.e(TAG, "   ⚠️⚠️⚠️ 檢測到 invalid_model 錯誤（error_code=100）！")
                        Log.e(TAG, "   請確認：")
                        Log.e(TAG, "   1. 模型名稱 '${request.model}' 是否正確")
                        Log.e(TAG, "   2. API Key 是否有權限訪問該模型")
                        Log.e(TAG, "   3. 在百度千帆控制台檢查模型可用性")
                    }
                    
                    // 繼續處理下一批（不中斷整個流程）
                    return@forEachIndexed
                }
                
                val content = response.getContent()
                Log.e(TAG, "   🔴 AI 返回內容長度: ${content.length} 字符")
                
                // 解析 JSON（包含所有排名系統）
                val rankings = parseBatchRankingJson(content)
                Log.e(TAG, "   🔴 解析成功: ${rankings.size} 所大學")
                
                // 合併結果
                allRankings.putAll(rankings)
                Log.e(TAG, "   ✅ 累計已獲取: ${allRankings.size} 所大學")
                
                // 批次間延遲，避免 API 限流
                if (batchIndex < batches.size - 1) {
                    Log.e(TAG, "   ⏳ 等待 2 秒後處理下一批...")
                    delay(2000)
                }
            }
            
            Log.e(TAG, "")
            Log.e(TAG, "🔴🔴🔴 ========================================")
            Log.e(TAG, "🔴🔴🔴 所有批次處理完成")
            Log.e(TAG, "   共獲取: ${allRankings.size}/${universityNames.size} 所大學的排名")
            Log.e(TAG, "🔴🔴🔴 ========================================")
            allRankings
            
        } catch (e: Exception) {
            Log.e(TAG, "🔴🔴🔴 CRITICAL ERROR: AI 批量查詢失敗")
            Log.e(TAG, "   異常類型: ${e.javaClass.simpleName}")
            Log.e(TAG, "   異常訊息: ${e.message}")
            Log.e(TAG, "   堆棧追蹤:", e)
            e.printStackTrace()
            emptyMap()
        }
    }
    
    /**
     * 🆕 構建批量排名查詢的提示詞（獲取所有排名系統：QS、THE、ARWU）
     */
    private fun buildBatchRankingPrompt(universityNames: List<String>): String {
        val universitiesText = universityNames.joinToString("\n") { "- $it" }
        
        return """
請為以下大學提供最新的世界排名數據（包含所有排名系統）：

$universitiesText

請以純 JSON 格式返回所有大學的排名，格式如下：
{
  "大學名稱1": {
    "qs": 68,
    "the": 187,
    "arwu": 201
  },
  "大學名稱2": {
    "qs": 284,
    "the": 351,
    "arwu": 301
  }
}

重要規則：
1. 只返回純 JSON，不要包含任何其他文字或 markdown 標記（不要 ```json）
2. 必須包含以下三個排名系統：
   - qs: QS 世界大學排名 2024-2025
   - the: THE (Times Higher Education) 世界大學排名 2024
   - arwu: ARWU (上海軟科) 世界大學學術排名 2024
3. 如果排名是範圍（如 401-500），使用範圍的起始值（401）
4. 如果沒有該排名數據，使用 null
5. 確保所有大學名稱與輸入完全一致
6. 優先提供準確的排名數據，三個系統的排名都很重要
        """.trimIndent()
    }
    
    /**
     * 🆕 解析批量排名 JSON（包含所有排名系統）
     */
    private fun parseBatchRankingJson(content: String): Map<String, RankingData> {
        return try {
            // 提取純 JSON
            var jsonText = content.trim()
            
            // 去除 markdown 代碼塊標記
            if (jsonText.startsWith("```json")) {
                jsonText = jsonText.removePrefix("```json").removeSuffix("```").trim()
            } else if (jsonText.startsWith("```")) {
                jsonText = jsonText.removePrefix("```").removeSuffix("```").trim()
            }
            
            Log.d(TAG, "📝 解析批量 JSON...")
            Log.d(TAG, "   原始長度: ${content.length}")
            Log.d(TAG, "   處理後長度: ${jsonText.length}")
            
            // 解析 JSON
            val json = JSONObject(jsonText)
            val results = mutableMapOf<String, RankingData>()
            
            json.keys().forEach { universityName ->
                val rankingObj = json.getJSONObject(universityName)
                
                val rankingData = RankingData(
                    qs = if (rankingObj.has("qs") && !rankingObj.isNull("qs")) rankingObj.getInt("qs") else null,
                    the = if (rankingObj.has("the") && !rankingObj.isNull("the")) rankingObj.getInt("the") else null,
                    arwu = if (rankingObj.has("arwu") && !rankingObj.isNull("arwu")) rankingObj.getInt("arwu") else null
                )
                
                results[universityName] = rankingData
                
                Log.d(TAG, "   ✅ $universityName: QS=${rankingData.qs}, THE=${rankingData.the}, ARWU=${rankingData.arwu}")
            }
            
            Log.d(TAG, "✅ 成功解析 ${results.size} 所大學的排名")
            results
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ JSON 解析失敗: ${e.message}")
            Log.e(TAG, "   內容: $content")
            emptyMap()
        }
    }
    
    /**
     * 使用百度千帆 AI 獲取排名數據
     */
    private suspend fun fetchRankingFromAI(universityName: String): RankingData? {
        return try {
            // 獲取 API Key
            val apiKey = context.getString(
                context.resources.getIdentifier(
                    "qianfan_api_key",
                    "string",
                    context.packageName
                )
            )
            
            if (apiKey.isEmpty() || apiKey == "bce-v3/YOUR_API_KEY_HERE") {
                Log.e(TAG, "❌ API Key 未配置")
                return null
            }
            
            // 創建 API 客戶端
            val qianfanApi = BaiduQianfanApi.create(apiKey)
            
            // 構建提示詞
            val prompt = buildRankingPrompt(universityName)
            
            Log.d(TAG, "   🤖 調用 AI API...")
            Log.d(TAG, "      提示詞長度: ${prompt.length} 字符")
            
            // 發送請求（帶 Web Search）
            val request = QianfanRequest(
                model = "ernie-4.5-turbo-128k", // 使用文心4.5Turbo模型（正確的模型名稱格式）
                messages = listOf(
                    QianfanMessage(
                        role = "system",
                        content = "你是專業的大學排名數據專家。請提供準確的排名數據，並以純 JSON 格式返回。"
                    ),
                    QianfanMessage(role = "user", content = prompt)
                ),
                temperature = 0.1,  // 降低溫度，提高準確性
                max_tokens = 500,
                web_search = QianfanWebSearch(enable = true)  // 🔍 啟用網絡搜索
            )
            
            var lastException: Exception? = null
            
            // 重試機制
            repeat(MAX_RETRIES) { attempt ->
                try {
                    Log.d(TAG, "      嘗試 ${attempt + 1}/$MAX_RETRIES...")
                    
                    val response = qianfanApi.chat(request)
                    
                    if (response.hasError()) {
                        val errorMsg = "API 錯誤 (${response.error_code}): ${response.getErrorMessage()}"
                        Log.e(TAG, "      ❌ $errorMsg")
                        throw Exception(errorMsg)
                    }
                    
                    val content = response.getContent()
                    Log.d(TAG, "      ✅ AI 返回內容長度: ${content.length} 字符")
                    
                    // 解析 JSON 響應
                    val rankingData = parseRankingJson(content)
                    
                    if (rankingData != null) {
                        return rankingData
                    } else {
                        throw Exception("JSON 解析失敗")
                    }
                    
                } catch (e: Exception) {
                    lastException = e
                    Log.w(TAG, "      ⚠️ 嘗試 ${attempt + 1} 失敗: ${e.message}")
                    
                    if (attempt < MAX_RETRIES - 1) {
                        Log.d(TAG, "      ⏳ ${RETRY_DELAY_MS / 1000} 秒後重試...")
                        delay(RETRY_DELAY_MS)
                    }
                }
            }
            
            // 所有重試都失敗
            Log.e(TAG, "      ❌ 所有重試都失敗")
            throw lastException ?: Exception("未知錯誤")
            
        } catch (e: Exception) {
            Log.e(TAG, "   ❌ AI 查詢失敗: ${e.message}", e)
            null
        }
    }
    
    /**
     * 構建排名查詢的提示詞
     */
    private fun buildRankingPrompt(universityName: String): String {
        return """
請提供「$universityName」的 2024-2025 最新排名數據：

1. QS 世界大學排名
2. THE 世界大學排名
3. ARWU 世界大學學術排名
4. 台灣地區排名（如果是台灣的大學）

請以純 JSON 格式返回，不要包含任何其他文字或 markdown 標記：
{
  "qs": 68,
  "the": 187,
  "arwu": 201,
  "taiwan": 1
}

注意事項：
- 如果排名是範圍（如 401-500），使用中間值（450）
- 如果沒有該排名數據，使用 null
- 只返回純 JSON，不要包含 ```json 等標記
        """.trimIndent()
    }
    
    /**
     * 解析 AI 返回的 JSON 響應
     */
    private fun parseRankingJson(content: String): RankingData? {
        return try {
            // 提取純 JSON（去除可能的 markdown 標記）
            var jsonText = content.trim()
            
            // 去除 markdown 代碼塊標記
            if (jsonText.startsWith("```json")) {
                jsonText = jsonText.removePrefix("```json").removeSuffix("```").trim()
            } else if (jsonText.startsWith("```")) {
                jsonText = jsonText.removePrefix("```").removeSuffix("```").trim()
            }
            
            Log.d(TAG, "      📝 解析 JSON:")
            Log.d(TAG, "         原始長度: ${content.length}")
            Log.d(TAG, "         處理後長度: ${jsonText.length}")
            
            // 解析 JSON
            val json = JSONObject(jsonText)
            
            val rankingData = RankingData(
                qs = if (json.has("qs") && !json.isNull("qs")) json.getInt("qs") else null,
                the = if (json.has("the") && !json.isNull("the")) json.getInt("the") else null,
                arwu = if (json.has("arwu") && !json.isNull("arwu")) json.getInt("arwu") else null
            )
            
            Log.d(TAG, "      ✅ JSON 解析成功")
            rankingData
            
        } catch (e: Exception) {
            Log.e(TAG, "      ❌ JSON 解析失敗: ${e.message}")
            Log.e(TAG, "         內容: $content")
            null
        }
    }
    
    /**
     * 更新 Firebase 中的排名數據
     * 
     * 🔧 修復：使用 set(merge=true) 而不是 update()
     * - update() 要求文檔必須存在，否則會拋出 NOT_FOUND 錯誤
     * - set(merge=true) 會自動創建不存在的文檔，或更新已存在的文檔
     */
    private suspend fun updateFirebaseRanking(
        universityName: String,
        rankingData: RankingData
    ): Boolean {
        return try {
            Log.d(TAG, "   📤 更新 Firebase: $universityName")
            
            // Firebase 路徑：/universities/{大學名稱}
            val docRef = firestore.collection(COLLECTION_UNIVERSITIES)
                .document(universityName)
            
            // 構建 ranking 子對象（包含所有排名系統：QS、THE、ARWU）
            val rankingMap = mutableMapOf<String, Any?>()
            rankingData.qs?.let { rankingMap["qs"] = it }
            rankingData.the?.let { rankingMap["timesHigherEd"] = it }
            rankingData.arwu?.let { rankingMap["arwu"] = it }
            rankingMap["lastUpdated"] = com.google.firebase.Timestamp.now()
            
            // 構建完整數據（只更新 ranking 和 name）
            val data = mutableMapOf<String, Any?>(
                "name" to universityName,  // 確保有基本字段
                "ranking" to rankingMap
            )
            
            Log.d(TAG, "      更新字段: ${rankingMap.keys.joinToString()}")
            
            // 🔧 使用 set(merge=true) 而不是 update()
            // 這樣即使文檔不存在也會自動創建
            docRef.set(data, com.google.firebase.firestore.SetOptions.merge()).await()
            
            Log.d(TAG, "      ✅ Firebase 更新成功（使用 set merge）")
            true
            
        } catch (e: Exception) {
            Log.e(TAG, "      ❌ Firebase 更新失敗: ${e.message}", e)
            false
        }
    }
}

