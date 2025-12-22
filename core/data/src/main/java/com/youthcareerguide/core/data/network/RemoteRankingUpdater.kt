package com.youthcareerguide.core.data.network

import android.content.Context
import com.youthcareerguide.core.data.database.dao.UniversityDao
import com.youthcareerguide.core.data.model.University
import com.youthcareerguide.core.data.utils.CoreAIPromptProvider
import com.youthcareerguide.core.network.BaiduQianfanApi
import com.youthcareerguide.core.network.QianfanMessage
import com.youthcareerguide.core.network.QianfanRequest
import com.youthcareerguide.core.network.QianfanWebSearch
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.delay
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class RemoteRankingUpdater(
    private val context: Context,
    private val dao: UniversityDao
) {
    
    suspend fun refreshAll(apiKey: String? = null): Int {
        val key = apiKey ?: "bce-v3/ALTAK-ujQFLeNrekvVqtoSjmoTC/339cc1ef4a0ee8ad295c3b2e31d66712aee57980"
        
        if (key.isEmpty()) {
            throw Exception("百度千帆 API 金鑰未設定")
        }

        return try {
            // 完全重新生成2025年前50大學排行榜
            generateComplete2025Rankings(key)
        } catch (e: Exception) {
            when (e) {
                is UnknownHostException -> throw Exception("API 服務不可用，請稍後再試")
                is SocketTimeoutException -> throw Exception("API 請求超時，請稍後再試")
                else -> throw e
            }
        }
    }
    
    suspend fun generateComplete2025Rankings(apiKey: String): Int {
        val qianfan = BaiduQianfanApi.create(apiKey)
        
        val systemPrompt = """
            你是大學排名專家。請生成2025年中國（含大陸、香港、台灣）大學排行榜前50名。
            
            要求：
            1. 使用網路搜索最新排名數據
            2. 參考QS、THE、ARWU等權威排名
            3. 涵蓋大陸、香港、台灣頂尖大學
            4. 使用繁體中文名稱
            5. 不需要提供圖片URL，應用會使用預設圖標
            
            學費標準（以港元HKD計算）：
            - 大陸：8000-15000 HKD/年
            - 香港：120000-200000 HKD/年  
            - 台灣：50000-80000 HKD/年
            
            返回JSON格式：
            [{"name":"清華大學","city":"北京市","ranking":1,"tuition":8000,"imageUrl":"","imageDescription":""}]
            
            重要規則：
            1. 只返回純淨的JSON數組，不要包含任何其他文字、廣告或無關內容
            2. 嚴禁包含任何形式的廣告、網址或無關信息
            3. 絕對禁止使用"极"字符，這會導致JSON解析錯誤
            4. imageUrl 和 imageDescription 設為空字符串即可
            5. 不要使用markdown代碼塊包圍JSON
            6. 確保所有JSON屬性名稱正確：name, city, ranking, tuition, imageUrl, imageDescription
            7. 所有字符串必須使用標準ASCII字符，避免任何特殊字符
        """.trimIndent()
        
        val userPrompt = "請生成2025年中國大學排行榜前50名。使用繁體中文，參考QS、THE排名。不需要提供圖片URL。"
        
        // 添加重試機制
        var resp: com.youthcareerguide.core.network.QianfanResponse? = null
        var lastException: Exception? = null
        
        for (attempt in 0 until 3) {
            try {
                android.util.Log.d("QianfanAPI", "嘗試第 ${attempt + 1} 次API調用...")
                
                resp = qianfan.chat(
                    QianfanRequest(
                        model = "ernie-4.5-turbo-128k", // 明確指定模型名稱
                        messages = listOf(
                            QianfanMessage("system", systemPrompt),
                            QianfanMessage("user", userPrompt)
                        ),
                        stream = false,
                        temperature = 0.1,
                        max_tokens = 4000, // 限制輸出長度
                        web_search = QianfanWebSearch(enable = true) // 啟用網路搜索
                    )
                )
                
                android.util.Log.d("QianfanAPI", "第 ${attempt + 1} 次API調用成功")
                break // 成功則跳出重試循環
                
            } catch (e: Exception) {
                lastException = e
                android.util.Log.w("QianfanAPI", "第 ${attempt + 1} 次API調用失敗: ${e.message}")
                
                if (attempt < 2) { // 還有重試機會
                    val delayMs = (attempt + 1) * 2000L // 2秒、4秒延遲
                    android.util.Log.d("QianfanAPI", "等待 ${delayMs}ms 後重試...")
                    delay(delayMs)
                }
            }
        }
        
        if (resp == null) {
            throw lastException ?: Exception("API調用失敗")
        }

        android.util.Log.d("QianfanAPI", "收到完整排行榜響應: $resp")

        if (resp.hasError()) {
            throw Exception("百度千帆 API 錯誤 (${resp.error_code}): ${resp.getErrorMessage()}")
        }

        val content = resp.getContent()
        android.util.Log.d("QianfanAPI", "完整排行榜內容: $content")
        
        if (content.isEmpty()) {
            throw Exception("百度千帆 API 返回空內容")
        }

        val json = safeExtractJsonArray(content)
        if (json.length() == 0) {
            throw Exception("無法解析百度千帆返回的完整排行榜數據")
        }
        
        // 清空現有數據，插入新的完整排行榜
        dao.clearAll()
        val now = System.currentTimeMillis()
        var insertedCount = 0
        
        val newUniversities = mutableListOf<University>()
        
        for (i in 0 until json.length()) {
            val item = json.getJSONObject(i)
            val name = item.optString("name", "")
            val city = item.optString("city", "")
            val ranking = item.optInt("ranking", 0)
            val tuition = item.optInt("tuition", 0)
            val imageUrl = item.optString("imageUrl", "")
            val imageDescription = item.optString("imageDescription", "")
            
            if (name.isNotEmpty() && ranking > 0 && city.isNotEmpty()) {
                val university = University(
                    name = name,
                    city = city,
                    ranking = ranking,
                    tuition = tuition,
                    externalRank = null, // 使用ranking作為主要排名
                    externalScore = null,
                    rankUpdatedAt = now.toString(),
                    rankSourcesJson = "AI Generated 2025",
                    imageUrl = if (imageUrl.isNotEmpty()) imageUrl else null,
                    imageDescription = if (imageDescription.isNotEmpty()) imageDescription else null,
                    imageUpdatedAt = if (imageUrl.isNotEmpty()) now else null
                )
                
                newUniversities.add(university)
                insertedCount++
                
                android.util.Log.d("QianfanAPI", "準備插入大學: $name, 排名: $ranking, 城市: $city, 圖片: $imageUrl")
            }
        }
        
        if (newUniversities.isNotEmpty()) {
            dao.insertAll(newUniversities)
            android.util.Log.d("QianfanAPI", "完整排行榜生成完成，共插入 $insertedCount 所大學")
        }
        
        return insertedCount
    }

    suspend fun refreshTuition(apiKey: String? = null): Int {
        val key = apiKey ?: "bce-v3/ALTAK-ujQFLeNrekvVqtoSjmoTC/339cc1ef4a0ee8ad295c3b2e31d66712aee57980"
        
        if (key.isEmpty()) {
            throw Exception("百度千帆 API 金鑰未設定")
        }

        val qianfan = BaiduQianfanApi.create(key)
        val universities = dao.getAll().first()
        if (universities.isEmpty()) {
            // 如果數據庫為空，先生成完整排行榜
            generateComplete2025Rankings(key)
            // 重新獲取大學列表
            val newUniversities = dao.getAll().first()
            if (newUniversities.isEmpty()) {
                throw Exception("無法生成大學資料")
            }
        }

        val universityNames = universities.joinToString(", ") { it.name }
        
        // 根據語言設定獲取對應的系統提示詞
        val isSimplified = CoreAIPromptProvider.isSimplifiedChinese(context)
        val systemPrompt = if (isSimplified) {
            """
            你是一个专业的教育费用分析师。我需要你搜寻并更新最新的大学学费资讯。
            
            请返回JSON格式的学费数据：
            [
                {
                    "name": "大学名称",
                    "tuition": 学费数字,
                    "currency": "HKD",
                    "year": 2025
                }
            ]
            
            请确保数据准确且为最新资讯。
            """.trimIndent()
        } else {
            """
            你是一個專業的教育費用分析師。我需要你搜尋並更新最新的大學學費資訊。
            
            請返回JSON格式的學費數據：
            [
                {
                    "name": "大學名稱",
                    "tuition": 學費數字,
                    "currency": "HKD",
                    "year": 2025
                }
            ]
            
            請確保數據準確且為最新資訊。
            """.trimIndent()
        }
        
        val userPrompt = "請搜尋並更新以下大學的最新學費資訊：$universityNames"
        
        val resp = qianfan.chat(
            QianfanRequest(
                model = "ernie-4.5-turbo-128k", // 明確指定模型名稱
                messages = listOf(
                    QianfanMessage("system", systemPrompt),
                    QianfanMessage("user", userPrompt)
                ),
                stream = false,
                temperature = 0.1,
                web_search = QianfanWebSearch(enable = true) // 啟用網路搜索
            )
        )

        android.util.Log.d("QianfanAPI", "收到響應: $resp")

        if (resp.hasError()) {
            throw Exception("百度千帆 API 錯誤 (${resp.error_code}): ${resp.getErrorMessage()}")
        }

        val content = resp.getContent()
        android.util.Log.d("QianfanAPI", "響應內容: $content")
        
        if (content.isEmpty()) {
            throw Exception("百度千帆 API 返回空內容")
        }

        val json = safeExtractJsonArray(content)
        if (json.length() == 0) {
            throw Exception("無法解析百度千帆返回的學費數據")
        }

        var updatedCount = 0
        for (i in 0 until json.length()) {
            val item = json.getJSONObject(i)
            val name = item.optString("name", "")
            val tuition = item.optInt("tuition", 0)
            val currency = item.optString("currency", "")
            val year = item.optInt("year", 0)
            
            if (name.isNotEmpty() && tuition > 0) {
                dao.updateTuition(name, tuition)
                updatedCount++
            }
        }

        return updatedCount
    }

    private fun safeExtractJsonArray(content: String): JSONArray {
        return try {
            // 檢查是否被 markdown 代碼塊包圍
            val markdownPattern = Regex("```json\\s*(.*?)\\s*```", RegexOption.DOT_MATCHES_ALL)
            val markdownMatch = markdownPattern.find(content)
            val jsonContent = if (markdownMatch != null) {
                android.util.Log.d("QianfanAPI", "檢測到 markdown 代碼塊，提取 JSON 內容")
                markdownMatch.groupValues[1]
            } else {
                content
            }
            
            // 強力清理內容：移除所有可能的污染內容
            val cleaned = jsonContent
                .replace("极速赛车开奖直播记录【输入网址:88jj.vip】指导安装", "") // 移除完整惡意廣告
                .replace("极速赛车开奖直播记录", "") // 移除惡意內容
                .replace("【输入网址:88jj.vip】", "") // 移除惡意網址
                .replace("指导安装", "") // 移除惡意文字
                .replace("极", "") // 移除中文字符"极"
                .replace(Regex("88jj\\.vip"), "") // 移除惡意域名
                .replace(Regex("\\u4e00{20,}"), "") // 移除大量重複中文字符
                .replace(Regex("极[^a-zA-Z]"), "") // 移除"极"字符後的非字母字符
                .replace(Regex("[^a-zA-Z]极"), "") // 移除"极"字符前的非字母字符
                .trim()
            
            android.util.Log.d("QianfanAPI", "清理後的內容長度: ${cleaned.length}")
            
            // 檢查是否包含有效的JSON結構
            if (!cleaned.contains("[") || !cleaned.contains("]")) {
                throw Exception("清理後內容不包含有效的JSON數組結構")
            }
            
            // 嘗試直接解析為 JSONArray
            JSONArray(cleaned)
        } catch (e: Exception) {
            android.util.Log.w("QianfanAPI", "直接解析失敗，嘗試從文本中提取 JSON: ${e.message}")
            
            // 如果失敗，嘗試從文本中提取 JSON
            val jsonStart = content.indexOf('[')
            val jsonEnd = content.lastIndexOf(']')
            
            if (jsonStart != -1 && jsonEnd != -1 && jsonEnd > jsonStart) {
                val jsonString = content.substring(jsonStart, jsonEnd + 1)
                    .replace("极", "") // 清理無效字符
                    .replace(Regex("极速赛车开奖直播记录.*?指导安装"), "") // 移除惡意內容
                    .replace(Regex("【输入网址:.*?】"), "") // 移除惡意網址
                    .replace(Regex("88jj\\.vip"), "") // 移除惡意域名
                    .replace(Regex("\\u4e00{20,}"), "") // 移除重複中文字符
                    .replace(Regex("极[^a-zA-Z]"), "") // 移除"极"字符後的非字母字符
                    .replace(Regex("[^a-zA-Z]极"), "") // 移除"极"字符前的非字母字符
                
                try {
                    android.util.Log.d("QianfanAPI", "嘗試解析提取的JSON部分，長度: ${jsonString.length}")
                    return JSONArray(jsonString)
                } catch (e2: Exception) {
                    android.util.Log.e("QianfanAPI", "提取JSON部分也失敗: ${e2.message}")
                    throw e2
                }
            } else {
                // 如果還是找不到，嘗試解析為單個 JSON 對象並包裝成數組
                try {
                    val jsonObject = JSONObject(content.replace("极", ""))
                    JSONArray().put(jsonObject)
                } catch (e2: Exception) {
                    android.util.Log.e("QianfanAPI", "無法解析 JSON: $content", e2)
                    JSONArray()
                }
            }
        }
    }
}
