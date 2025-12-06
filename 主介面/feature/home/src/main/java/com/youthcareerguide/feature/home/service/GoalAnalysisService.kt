package com.youthcareerguide.feature.home.service

import android.content.Context
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.youthcareerguide.core.network.BaiduQianfanApi
import com.youthcareerguide.core.network.QianfanMessage
import com.youthcareerguide.core.network.QianfanRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.util.Log

/**
 * 目標分析服務
 * 使用百度文心 4.5T API 分析目標並生成里程碑
 */
class GoalAnalysisService(private val context: Context) {
    
    private val apiKey: String by lazy {
        // 從 strings.xml 或 local.properties 獲取 API Key
        context.resources.getString(
            context.resources.getIdentifier(
                "qianfan_api_key",
                "string",
                context.packageName
            )
        ) ?: ""
    }
    
    private val qianfanApi: BaiduQianfanApi by lazy {
        BaiduQianfanApi.create(apiKey)
    }
    
    private val moshi = Moshi.Builder().build()
    
    /**
     * AI 分析目標並生成里程碑
     * 
     * @param universityName 目標大學名稱
     * @param majorName 目標科系名稱
     * @param currentStatus 目前成績/強項描述
     * @return 分析結果（包含難度分析和里程碑列表）
     */
    suspend fun analyzeTarget(
        universityName: String,
        majorName: String,
        currentStatus: String
    ): Result<GoalAnalysisResult> = withContext(Dispatchers.IO) {
        try {
            val prompt = buildAnalysisPrompt(universityName, majorName, currentStatus)
            
            val request = QianfanRequest(
                model = "ernie-4.5-turbo-128k", // 文心 4.5 Turbo
                messages = listOf(
                    QianfanMessage(
                        role = "system",
                        content = "你是一位專業的升學顧問，擅長分析升學目標並制定學習計劃。請根據用戶提供的信息，分析錄取難度並生成具體的學習里程碑。"
                    ),
                    QianfanMessage(
                        role = "user",
                        content = prompt
                    )
                ),
                temperature = 0.7,
                max_tokens = 2000
            )
            
            Log.d("GoalAnalysisService", "🚀 發送 AI 分析請求...")
            val response = qianfanApi.chat(request)
            
            if (response.hasError()) {
                Log.e("GoalAnalysisService", "❌ API 錯誤: ${response.getErrorMessage()}")
                return@withContext Result.failure(
                    Exception("AI 分析失敗: ${response.getErrorMessage()}")
                )
            }
            
            val content = response.getContent()
            Log.d("GoalAnalysisService", "✅ 收到 AI 回應: ${content.take(200)}...")
            
            // 解析 JSON 回應
            val analysisResult = parseAnalysisResponse(content)
            
            Result.success(analysisResult)
            
        } catch (e: Exception) {
            Log.e("GoalAnalysisService", "❌ 分析目標失敗", e)
            Result.failure(e)
        }
    }
    
    /**
     * 構建分析提示詞
     */
    private fun buildAnalysisPrompt(
        universityName: String,
        majorName: String,
        currentStatus: String
    ): String {
        return """
請分析以下升學目標，並生成具體的學習里程碑。

## 目標信息
- **目標大學**: $universityName
- **目標科系**: $majorName
- **目前情況**: $currentStatus

## 任務要求
1. **錄取難度分析**: 請分析錄取難度（簡單/中等/困難），並提供簡短的分析理由（100字內）。

2. **生成學習里程碑**: 請生成 3-5 個具體的學習里程碑，每個里程碑需包含：
   - 名稱（簡潔明確，如"英語達標"、"數學強化"等）
   - 權重（百分比，所有里程碑的權重總和必須為 100%）
   - 簡短描述（可選）

## 輸出格式（必須嚴格遵守 JSON 格式）
```json
{
  "difficulty": "中等",
  "difficultyAnalysis": "分析理由...",
  "milestones": [
    {
      "name": "英語達標",
      "weight": 30,
      "description": "達到目標大學的英語要求"
    },
    {
      "name": "數學強化",
      "weight": 25,
      "description": "提升數學成績至目標水平"
    },
    {
      "name": "面試準備",
      "weight": 25,
      "description": "完成面試技巧訓練"
    },
    {
      "name": "履歷優化",
      "weight": 20,
      "description": "完善個人履歷和作品集"
    }
  ]
}
```

**重要**: 
- 權重總和必須為 100
- 里程碑數量建議 3-5 個
- 請確保 JSON 格式正確，可以直接解析
        """.trimIndent()
    }
    
    /**
     * 解析 AI 回應的 JSON
     */
    private fun parseAnalysisResponse(content: String): GoalAnalysisResult {
        try {
            // 嘗試提取 JSON（可能包含 markdown 代碼塊）
            val jsonContent = extractJsonFromResponse(content)
            
            val adapter = moshi.adapter(GoalAnalysisResponse::class.java)
            val response = adapter.fromJson(jsonContent)
            
            if (response == null || response.milestones.isEmpty()) {
                throw Exception("AI 回應格式錯誤或未生成里程碑")
            }
            
            // 驗證權重總和
            val totalWeight = response.milestones.sumOf { it.weight }
            if (totalWeight != 100) {
                Log.w("GoalAnalysisService", "⚠️ 權重總和為 $totalWeight，調整為 100")
                // 按比例調整權重
                response.milestones.forEach { milestone ->
                    milestone.weight = (milestone.weight * 100 / totalWeight)
                }
                // 確保總和為 100
                val adjustedTotal = response.milestones.sumOf { it.weight }
                if (adjustedTotal != 100) {
                    response.milestones[0].weight += (100 - adjustedTotal)
                }
            }
            
            return GoalAnalysisResult(
                difficulty = response.difficulty,
                difficultyAnalysis = response.difficultyAnalysis,
                milestones = response.milestones.map { 
                    Pair(it.name, it.weight) 
                }
            )
            
        } catch (e: Exception) {
            Log.e("GoalAnalysisService", "❌ 解析 AI 回應失敗", e)
            // 如果解析失敗，返回默認里程碑
            return GoalAnalysisResult(
                difficulty = "中等",
                difficultyAnalysis = "無法分析，請手動設定里程碑",
                milestones = listOf(
                    Pair("英語達標", 30),
                    Pair("數學強化", 25),
                    Pair("面試準備", 25),
                    Pair("履歷優化", 20)
                )
            )
        }
    }
    
    /**
     * 從回應中提取 JSON（移除 markdown 代碼塊）
     */
    private fun extractJsonFromResponse(content: String): String {
        // 移除 markdown 代碼塊標記
        var json = content
            .replace("```json", "")
            .replace("```", "")
            .trim()
        
        // 查找第一個 { 和最後一個 }
        val startIndex = json.indexOf('{')
        val endIndex = json.lastIndexOf('}')
        
        if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
            json = json.substring(startIndex, endIndex + 1)
        }
        
        return json
    }
}

/**
 * AI 分析結果
 */
data class GoalAnalysisResult(
    val difficulty: String,
    val difficultyAnalysis: String,
    val milestones: List<Pair<String, Int>> // (name, weight)
)

/**
 * AI 回應的 JSON 結構
 */
@JsonClass(generateAdapter = true)
data class GoalAnalysisResponse(
    @Json(name = "difficulty") val difficulty: String,
    @Json(name = "difficultyAnalysis") val difficultyAnalysis: String,
    @Json(name = "milestones") val milestones: List<MilestoneResponse>
)

@JsonClass(generateAdapter = true)
data class MilestoneResponse(
    @Json(name = "name") var name: String,
    @Json(name = "weight") var weight: Int,
    @Json(name = "description") val description: String? = null
)









