package com.youthcareerguide.feature.home.service

import android.content.Context
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.youthcareerguide.core.network.BaiduQianfanApi
import com.youthcareerguide.core.network.QianfanMessage
import com.youthcareerguide.core.network.QianfanRequest
import com.youthcareerguide.core.network.QianfanWebSearch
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
                        content = "你是一位嚴謹的研究助理。除非可從網路搜尋結果中獲得資訊，否則不得回答或杜撰內容。所有輸出必須附來源網址。"
                    ),
                    QianfanMessage(
                        role = "user",
                        content = prompt
                    )
                ),
                temperature = 0.2, // 嚴格依據資料來源，降低創造性
                max_tokens = 2000,
                web_search = QianfanWebSearch(enable = true)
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
請使用 Web Search 功能，從可驗證的公開網頁中蒐集資訊，生成 3 條職業探索相關內容。嚴禁憑空編造，所有內容都必須源自搜尋到的網頁，且每張卡必須提供可訪問的來源網址（detailUrl）。若搜尋不到可靠來源，請返回 {"cards": []}。

## 內容類型與要求（每類 1 條）

1. **職業冷知識** (CAREER_FACT)
   - 從最近 12 個月內的報導/資料中擷取一條有趣且實用的職涯或技能趨勢事實
   - 提供最能代表內容的來源連結（detailUrl 必填）
   - 標題 ≤ 10 字，內容 ≤ 50 字，內容為根據來源的客觀摘要

2. **成功轉行故事** (SUCCESS_STORY)
   - 來源為真實人物或具名機構的案例報導/分享
   - 標題 ≤ 10 字，內容 ≤ 100 字，簡述轉行關鍵做法與成果，必須對應來源
   - 提供來源連結（detailUrl 必填）

3. **興趣探索問題** (INTEREST_QUIZ)
   - 基於權威教育/職涯機構的建議撰寫引導問題（50 字內）
   - 提供來源連結（detailUrl 必填）

## 嚴格輸出格式（只輸出 JSON）
{
  "cards": [
    {
      "type": "CAREER_FACT",
      "title": "標題",
      "content": "依據來源的簡短摘要（含關鍵數據/結論，不杜撰）",
      "actionText": "查閱來源",
      "detailUrl": "https://...",
      "detailContent": null
    },
    {
      "type": "SUCCESS_STORY",
      "title": "標題",
      "content": "依據來源的簡短摘要（對應具體人物/機構與結果）",
      "actionText": "查看來源",
      "detailUrl": "https://...",
      "detailContent": null
    },
    {
      "type": "INTEREST_QUIZ",
      "title": "標題",
      "content": "依據來源的引導性問題或方法（精簡改寫，不杜撰）",
      "actionText": "前往來源",
      "detailUrl": "https://...",
      "detailContent": null
    }
  ]
}

## 重要規則
- 必須啟用網路搜尋，只能使用搜尋到的內容撰寫；不可輸出無來源的內容。
- 每張卡必須包含可訪問的 HTTP(S) 來源連結（detailUrl）。
- 僅輸出原生 JSON，禁止 markdown、註解或多餘文字。
        """.trimIndent()
    }
    
    /**
     * 解析 AI 回應的 JSON
     */
    private fun parseDiscoveryResponse(content: String): List<InspirationCard> {
        return try {
            // 提取 JSON（移除 markdown 代碼塊）
            val jsonContent = extractJsonFromResponse(content)

            val adapter = moshi.adapter(DiscoveryResponse::class.java)
            val response = adapter.fromJson(jsonContent)

            if (response == null || response.cards.isEmpty()) {
                emptyList()
            } else {
                // 僅保留含可訪問來源連結的卡片
                val cards = response.cards.mapNotNull { card ->
                    val url = card.detailUrl?.trim()
                    val hasValidUrl = !url.isNullOrBlank() && (url.startsWith("http://") || url.startsWith("https://"))
                    if (!hasValidUrl) return@mapNotNull null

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
                        actionText = if (card.actionText.isBlank()) "查閱來源" else card.actionText,
                        imageUrl = null,
                        detailUrl = url,
                        detailContent = null // 僅用來源，不再使用 AI 詳細內容
                    )
                }
                cards
            }
        } catch (e: Exception) {
            Log.e("DiscoveryContentGenerator", "❌ 解析 AI 回應失敗", e)
            // 嚴格模式：解析失敗返回空列表，不使用本地生成內容
            emptyList()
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









