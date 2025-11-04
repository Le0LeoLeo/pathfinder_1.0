package com.youthcareerguide.core.data.network

import com.youthcareerguide.core.data.model.University
import com.youthcareerguide.core.data.database.dao.UniversityDao
import com.youthcareerguide.core.network.DeepSeekApi
import com.youthcareerguide.core.network.DeepSeekRequest
import com.youthcareerguide.core.network.DeepSeekMessage
import kotlinx.coroutines.delay

/**
 * 大學資訊生成器
 * 使用DeepSeek API生成大學相關資訊
 */
class UniversityInfoGenerator(
    private val apiKey: String,
    private val universityDao: UniversityDao? = null
) {
    
    private val deepSeekApi = DeepSeekApi.create(apiKey)
    
    /**
     * 生成大學資訊
     * @param university 大學對象
     * @param saveToDatabase 是否保存到數據庫
     * @return 生成的大學資訊（不超過100字）
     */
    suspend fun generateUniversityInfo(university: University, saveToDatabase: Boolean = true): String {
        return try {
            val systemPrompt = """
                你是一個專業的大學資訊顧問。請根據提供的大學名稱，生成簡潔而有用的大學資訊。
                要求：
                1. 資訊必須準確且相關
                2. 內容不超過100字
                3. 包含大學的基本特色、優勢或知名領域
                4. 使用繁體中文
                5. 語言要專業但易懂
                6. 必須包含實際的日數信息，例如：
                   - 建校歷史：XX年（建校於XXXX年）
                   - 學制：XX年制
                   - 學期制度：XX學期制
                   - 畢業要求：XX學分
            """.trimIndent()
            
            val userPrompt = """
                請為「${university.name}」生成簡潔的大學資訊。
                大學位於：${university.city}
                排名：第${university.ranking}名
                學費：HK$${university.tuition}
                
                請提供這所大學的主要特色、優勢領域或知名成就，並必須包含實際的日數信息（如建校歷史、學制、學期制度等），內容要簡潔明瞭，不超過100字。
            """.trimIndent()
            
            android.util.Log.d("UniversityInfoGenerator", "開始生成 ${university.name} 的資訊...")
            
            val response = deepSeekApi.chat(
                DeepSeekRequest(
                    messages = listOf(
                        DeepSeekMessage("system", systemPrompt),
                        DeepSeekMessage("user", userPrompt)
                    ),
                    stream = false,
                    temperature = 0.7,
                    maxTokens = 200 // 限制輸出長度
                )
            )
            
            if (response.hasError()) {
                android.util.Log.e("UniversityInfoGenerator", "DeepSeek API 錯誤: ${response.getErrorMessage()}")
                "無法獲取大學資訊，請稍後再試。"
            } else {
                val content = response.getContent().trim()
                android.util.Log.d("UniversityInfoGenerator", "成功生成 ${university.name} 的資訊: $content")
                
                // 不再限制內容長度，保留完整內容供滑動顯示
                val finalContent = content
                
                // 保存到數據庫
                if (saveToDatabase && universityDao != null) {
                    try {
                        val currentTime = System.currentTimeMillis()
                        universityDao.updateGeneratedInfoByName(university.name, finalContent, currentTime)
                        android.util.Log.d("UniversityInfoGenerator", "已保存 ${university.name} 的資訊到數據庫")
                    } catch (e: Exception) {
                        android.util.Log.e("UniversityInfoGenerator", "保存到數據庫失敗: ${e.message}")
                    }
                }
                
                finalContent
            }
            
        } catch (e: Exception) {
            android.util.Log.e("UniversityInfoGenerator", "生成大學資訊時發生錯誤: ${e.message}")
            "生成大學資訊時發生錯誤，請檢查網路連接後重試。"
        }
    }
    
    /**
     * 批量生成多個大學的資訊
     * @param universities 大學列表
     * @return 大學名稱到資訊的映射
     */
    suspend fun generateMultipleUniversityInfo(universities: List<University>): Map<String, String> {
        val results = mutableMapOf<String, String>()
        
        for (university in universities) {
            try {
                val info = generateUniversityInfo(university)
                results[university.name] = info
                
                // 添加延遲避免API限制
                delay(1000)
            } catch (e: Exception) {
                android.util.Log.e("UniversityInfoGenerator", "生成 ${university.name} 資訊失敗: ${e.message}")
                results[university.name] = "無法獲取資訊"
            }
        }
        
        return results
    }
    
    /**
     * 檢查大學是否已有保存的生成資訊
     * @param university 大學對象
     * @return 如果有保存的資訊則返回，否則返回null
     */
    suspend fun getSavedUniversityInfo(university: University): String? {
        return try {
            if (universityDao != null && university.generatedInfo != null) {
                university.generatedInfo
            } else {
                null
            }
        } catch (e: Exception) {
            android.util.Log.e("UniversityInfoGenerator", "讀取保存的資訊失敗: ${e.message}")
            null
        }
    }
    
    /**
     * 強制重新生成並保存大學資訊
     * @param university 大學對象
     * @return 生成的大學資訊
     */
    suspend fun regenerateUniversityInfo(university: University): String {
        return generateUniversityInfo(university, saveToDatabase = true)
    }
    
    /**
     * 生成包含詳細日數信息的大學資訊
     * @param university 大學對象
     * @param saveToDatabase 是否保存到數據庫
     * @return 包含日數信息的詳細大學資訊
     */
    suspend fun generateDetailedUniversityInfo(university: University, saveToDatabase: Boolean = true): String {
        return try {
            val systemPrompt = """
                你是一個專業的大學資訊顧問。請根據提供的大學名稱，生成包含詳細日數信息的大學資訊。
                要求：
                1. 必須包含實際的日數信息
                2. 內容不超過200字
                3. 使用繁體中文
                4. 語言要專業但易懂
                5. 必須包含以下日數信息：
                   - 建校歷史：XX年（建校於XXXX年）
                   - 學制：XX年制
                   - 學期制度：XX學期制
                   - 畢業要求：XX學分
                   - 其他相關日數信息（如課程時數、實習週數等）
            """.trimIndent()
            
            val userPrompt = """
                請為「${university.name}」生成包含詳細日數信息的大學資訊。
                大學位於：${university.city}
                排名：第${university.ranking}名
                學費：HK$${university.tuition}
                
                請提供這所大學的詳細資訊，並必須包含實際的日數信息（如建校歷史、學制、學期制度、畢業要求等），內容要詳細且準確，不超過200字。
            """.trimIndent()
            
            android.util.Log.d("UniversityInfoGenerator", "開始生成 ${university.name} 的詳細資訊...")
            
            val response = deepSeekApi.chat(
                DeepSeekRequest(
                    messages = listOf(
                        DeepSeekMessage("system", systemPrompt),
                        DeepSeekMessage("user", userPrompt)
                    ),
                    stream = false,
                    temperature = 0.7,
                    maxTokens = 400 // 增加輸出長度限制
                )
            )
            
            if (response.hasError()) {
                android.util.Log.e("UniversityInfoGenerator", "DeepSeek API 錯誤: ${response.getErrorMessage()}")
                "無法獲取大學詳細資訊，請稍後再試。"
            } else {
                val content = response.getContent().trim()
                android.util.Log.d("UniversityInfoGenerator", "成功生成 ${university.name} 的詳細資訊: $content")
                
                // 不再限制內容長度，保留完整內容供滑動顯示
                val finalContent = content
                
                // 保存到數據庫
                if (saveToDatabase && universityDao != null) {
                    try {
                        val currentTime = System.currentTimeMillis()
                        universityDao.updateGeneratedInfoByName(university.name, finalContent, currentTime)
                        android.util.Log.d("UniversityInfoGenerator", "已保存 ${university.name} 的詳細資訊到數據庫")
                        
                        // 提取並保存日數信息
                        val dayInfoExtractor = UniversityDayInfoExtractor(universityDao)
                        dayInfoExtractor.extractDayInfo(university, finalContent)
                    } catch (e: Exception) {
                        android.util.Log.e("UniversityInfoGenerator", "保存到數據庫失敗: ${e.message}")
                    }
                }
                
                finalContent
            }
            
        } catch (e: Exception) {
            android.util.Log.e("UniversityInfoGenerator", "生成大學詳細資訊時發生錯誤: ${e.message}")
            "生成大學詳細資訊時發生錯誤，請檢查網路連接後重試。"
        }
    }
}
