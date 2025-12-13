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
      "actionText": "了解更多",
      "detailUrl": "https://example.com/career-fact",
      "detailContent": "詳細的職業冷知識內容，可以包含更多背景信息、數據、案例等（200-300字）"
    },
    {
      "type": "SUCCESS_STORY",
      "title": "成功故事標題",
      "content": "成功轉行故事內容...",
      "actionText": "查看故事",
      "detailUrl": null,
      "detailContent": "完整的成功轉行故事，包括背景、轉行動機、學習過程、遇到的困難、解決方法、最終成果等（300-500字）"
    },
    {
      "type": "INTEREST_QUIZ",
      "title": "興趣探索標題",
      "content": "引導思考的問題...",
      "actionText": "開始探索",
      "detailUrl": null,
      "detailContent": "詳細的興趣探索指南，包括如何回答這個問題、如何分析自己的答案、相關的職業建議等（200-300字）"
    }
  ]
}
```

**注意**:
- `detailUrl`: 如果有相關的來源網站或參考鏈接，請提供完整的 URL（以 http:// 或 https:// 開頭）。如果沒有，設為 null。
- `detailContent`: 如果沒有 `detailUrl`，則必須提供 `detailContent` 作為詳細內容。如果有 `detailUrl`，`detailContent` 可以作為補充說明。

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
                    imageUrl = null,
                    detailUrl = card.detailUrl,
                    detailContent = card.detailContent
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
                actionText = "了解更多",
                detailUrl = null,
                detailContent = "專案經理（Project Manager）是現代企業中不可或缺的角色。根據最新統計，專案經理的平均年薪在台灣可達新台幣50-80萬元，在大型科技公司甚至可達100萬元以上。這個職業需要具備溝通協調、時間管理、風險控制等多項技能，適合喜歡挑戰、善於解決問題的人。隨著數位轉型加速，專案經理的需求持續增長，是值得考慮的職涯方向。"
            ),
            InspirationCard(
                type = InspirationType.SUCCESS_STORY,
                title = "成功轉行故事",
                content = "小華從文科轉到數據分析，僅用6個月成功轉行！",
                actionText = "查看故事",
                detailUrl = null,
                detailContent = "小華原本是中文系畢業，在一家出版社擔任編輯工作。雖然工作穩定，但她發現自己對數據分析很感興趣。於是，她利用下班時間自學 Python、SQL 和數據分析工具。6個月後，她成功轉職到一家電商公司擔任數據分析師，薪資提升了40%。小華的轉行秘訣是：1) 明確目標，選擇有前景的領域；2) 系統學習，參加線上課程和實作專案；3) 建立作品集，展示實際能力；4) 積極投遞履歷，不怕被拒絕。她的故事證明，只要有決心和正確的方法，轉行並非不可能。"
            ),
            InspirationCard(
                type = InspirationType.INTEREST_QUIZ,
                title = "興趣探測",
                content = "完成10個簡單問題，發現你的職業潛力",
                actionText = "開始探測",
                detailUrl = null,
                detailContent = "興趣探測是發現職業潛力的重要方法。你可以問自己：1) 如果每天有一小時做任何事且不用考慮收入，你會做什麼？2) 你最享受的工作環境是什麼？3) 你喜歡獨立工作還是團隊合作？4) 你更傾向於創造性工作還是分析性工作？5) 什麼樣的成就感最能激勵你？根據這些問題的答案，你可以發現自己的職業傾向。例如，喜歡創造和表達的人可能適合設計、寫作、行銷等領域；喜歡分析和解決問題的人可能適合工程、數據分析、研究等領域。"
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
    @Json(name = "actionText") val actionText: String,
    @Json(name = "detailUrl") val detailUrl: String? = null,
    @Json(name = "detailContent") val detailContent: String? = null
)









