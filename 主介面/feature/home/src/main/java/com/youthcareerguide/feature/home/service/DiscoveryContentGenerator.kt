package com.youthcareerguide.feature.home.service

import android.content.Context
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.youthcareerguide.core.network.BaiduQianfanApi
import com.youthcareerguide.core.network.QianfanMessage
import com.youthcareerguide.core.network.QianfanRequest
import com.youthcareerguide.feature.home.InspirationCard
import com.youthcareerguide.feature.home.InspirationType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.util.Log

/**
 * 探索模式內容生成器
 * 使用百度文心 4.5T API 生成職業發展相關內容
 */
class DiscoveryContentGenerator(private val context: Context) {
    
    private val apiKey: String by lazy {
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
     * 生成探索流內容
     * 每天或下拉刷新時調用
     */
    suspend fun generateDiscoveryContent(): Result<List<InspirationCard>> = 
        withContext(Dispatchers.IO) {
        try {
            val prompt = buildDiscoveryPrompt()
            
            val request = QianfanRequest(
                model = "ernie-4.5-turbo-128k",
                messages = listOf(
                    QianfanMessage(
                        role = "system",
                        content = "你是一位專業的職業發展顧問，擅長提供職業冷知識、成功轉行故事和興趣探索建議。"
                    ),
                    QianfanMessage(
                        role = "user",
                        content = prompt
                    )
                ),
                temperature = 0.8, // 更高的溫度以獲得更多樣化的內容
                max_tokens = 2000
            )
            
            Log.d("DiscoveryContentGenerator", "🚀 發送 AI 內容生成請求...")
            val response = qianfanApi.chat(request)
            
            if (response.hasError()) {
                Log.e("DiscoveryContentGenerator", "❌ API 錯誤: ${response.getErrorMessage()}")
                return@withContext Result.failure(
                    Exception("內容生成失敗: ${response.getErrorMessage()}")
                )
            }
            
            val content = response.getContent()
            Log.d("DiscoveryContentGenerator", "✅ 收到 AI 回應: ${content.take(200)}...")
            
            // 解析 JSON 回應
            val cards = parseDiscoveryResponse(content)
            
            Result.success(cards)
            
        } catch (e: Exception) {
            Log.e("DiscoveryContentGenerator", "❌ 生成內容失敗", e)
            Result.failure(e)
        }
    }
    
    /**
     * 構建探索內容生成提示詞
     */
    private fun buildDiscoveryPrompt(): String {
        return """
請生成 3 條關於職業發展的短內容，用於激發用戶的職業探索興趣。

## 內容要求

1. **職業冷知識** (CAREER_FACT)
   - 一個不為人知的職業冷知識
   - 內容有趣、實用，能引起用戶思考
   - 標題簡潔（10字內），內容簡短（50字內）

2. **成功轉行故事** (SUCCESS_STORY)
   - 一個簡短的成功轉行勵志故事
   - 真實感強，能給用戶啟發
   - 標題簡潔（10字內），內容簡短（100字內）

3. **興趣探索問題** (INTEREST_QUIZ)
   - 一個引導用戶思考興趣的問題
   - 能幫助用戶發現自己的職業潛力
   - 標題簡潔（10字內），內容為問題形式（50字內）

## 輸出格式（必須嚴格遵守 JSON 格式）
```json
{
  "cards": [
    {
      "type": "CAREER_FACT",
      "title": "職業冷知識標題",
      "content": "職業冷知識內容...",
      "actionText": "了解更多"
    },
    {
      "type": "SUCCESS_STORY",
      "title": "成功故事標題",
      "content": "成功轉行故事內容...",
      "actionText": "查看故事"
    },
    {
      "type": "INTEREST_QUIZ",
      "title": "興趣探索標題",
      "content": "引導思考的問題...",
      "actionText": "開始探索"
    }
  ]
}
```

**重要**: 
- 請確保 JSON 格式正確，可以直接解析
- 內容要簡潔、有趣、實用
- 避免使用過於專業的術語
        """.trimIndent()
    }
    
    /**
     * 解析 AI 回應的 JSON
     */
    private fun parseDiscoveryResponse(content: String): List<InspirationCard> {
        try {
            // 提取 JSON（移除 markdown 代碼塊）
            val jsonContent = extractJsonFromResponse(content)
            
            val adapter = moshi.adapter(DiscoveryResponse::class.java)
            val response = adapter.fromJson(jsonContent)
            
            if (response == null || response.cards.isEmpty()) {
                throw Exception("AI 回應格式錯誤或未生成內容")
            }
            
            return response.cards.map { card ->
                InspirationCard(
                    type = when (card.type) {
                        "CAREER_FACT" -> InspirationType.CAREER_FACT
                        "SUCCESS_STORY" -> InspirationType.SUCCESS_STORY
                        "INTEREST_QUIZ" -> InspirationType.INTEREST_QUIZ
                        "CAREER_EXPLORE" -> InspirationType.CAREER_EXPLORE
                        else -> InspirationType.CAREER_FACT
                    },
                    title = card.title,
                    content = card.content,
                    actionText = card.actionText,
                    imageUrl = null
                )
            }
            
        } catch (e: Exception) {
            Log.e("DiscoveryContentGenerator", "❌ 解析 AI 回應失敗", e)
            // 如果解析失敗，返回默認內容
            return getDefaultDiscoveryContent()
        }
    }
    
    /**
     * 從回應中提取 JSON（移除 markdown 代碼塊）
     */
    private fun extractJsonFromResponse(content: String): String {
        var json = content
            .replace("```json", "")
            .replace("```", "")
            .trim()
        
        val startIndex = json.indexOf('{')
        val endIndex = json.lastIndexOf('}')
        
        if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
            json = json.substring(startIndex, endIndex + 1)
        }
        
        return json
    }
    
    /**
     * 獲取默認探索內容（當 AI 生成失敗時使用）
     */
    private fun getDefaultDiscoveryContent(): List<InspirationCard> {
        return listOf(
            InspirationCard(
                type = InspirationType.CAREER_FACT,
                title = "你知道嗎？",
                content = "專案經理是未來最熱門的職業之一，平均年薪可達50萬以上！",
                actionText = "了解更多"
            ),
            InspirationCard(
                type = InspirationType.SUCCESS_STORY,
                title = "成功轉行故事",
                content = "小華從文科轉到數據分析，僅用6個月成功轉行！",
                actionText = "查看故事"
            ),
            InspirationCard(
                type = InspirationType.INTEREST_QUIZ,
                title = "興趣探測",
                content = "完成10個簡單問題，發現你的職業潛力",
                actionText = "開始探測"
            )
        )
    }
}

/**
 * AI 回應的 JSON 結構
 */
@JsonClass(generateAdapter = true)
data class DiscoveryResponse(
    @Json(name = "cards") val cards: List<CardResponse>
)

@JsonClass(generateAdapter = true)
data class CardResponse(
    @Json(name = "type") val type: String,
    @Json(name = "title") val title: String,
    @Json(name = "content") val content: String,
    @Json(name = "actionText") val actionText: String
)









