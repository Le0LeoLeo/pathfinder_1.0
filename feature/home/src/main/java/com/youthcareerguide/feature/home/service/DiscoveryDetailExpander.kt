package com.youthcareerguide.feature.home.service

import android.content.Context
import android.util.Log
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.youthcareerguide.core.network.BaiduQianfanApi
import com.youthcareerguide.core.network.QianfanMessage
import com.youthcareerguide.core.network.QianfanRequest
import com.youthcareerguide.core.network.QianfanWebSearch
import com.youthcareerguide.feature.home.data.database.DiscoveryFeedDatabase
import com.youthcareerguide.feature.home.data.model.ExpandedContentEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 詳情頁 AI 擴展內容生成器
 * 嚴格依據來源網址（detailUrl）用 Web Search 擴展，並帶本地緩存（Room）。
 */
class DiscoveryDetailExpander(private val context: Context) {

    private val apiKey: String by lazy {
        val resId = context.resources.getIdentifier(
            "qianfan_api_key",
            "string",
            context.packageName
        )
        if (resId != 0) context.getString(resId) else ""
    }

    private val qianfanApi: BaiduQianfanApi by lazy { BaiduQianfanApi.create(apiKey) }
    private val moshi = Moshi.Builder().build()

    private val CACHE_TTL_MS = 7L * 24 * 60 * 60 * 1000 // 7 天

    /**
     * 取得擴展內容（優先讀取緩存，過期則更新；失敗時回退舊緩存）。
     */
    suspend fun expand(detailUrl: String, title: String, snippet: String): Result<ExpandedContent> =
        withContext(Dispatchers.IO) {
            val db = DiscoveryFeedDatabase.getDatabase(context)
            val dao = db.expandedContentDao()
            val now = System.currentTimeMillis()
            val expiredBefore = now - CACHE_TTL_MS

            // 清理過期資料（容錯）
            runCatching { dao.deleteExpired(expiredBefore) }

            // 1) 先讀取緩存
            val cached = runCatching { dao.getByUrl(detailUrl) }.getOrNull()
            if (cached != null && cached.createdAt >= expiredBefore) {
                Log.d("DetailExpander", "✅ 命中緩存: ${cached.detailUrl}")
                return@withContext Result.success(cached.toExpandedContent())
            }

            // 2) 緩存沒有或已過期 -> 請求 Web Search 擴展
            try {
                val prompt = buildPrompt(detailUrl, title, snippet)
                val req = QianfanRequest(
                    model = "ernie-4.5-turbo-128k",
                    messages = listOf(
                        QianfanMessage(
                            role = "system",
                            content = "你是一位嚴謹的研究助理，僅可基於提供的來源網址與其可驗證的相關頁面擴展內容。所有輸出必須可由來源核對，嚴禁杜撰。輸出 JSON。"
                        ),
                        QianfanMessage(role = "user", content = prompt)
                    ),
                    temperature = 0.1,
                    max_tokens = 1200,
                    web_search = QianfanWebSearch(enable = true, search_query = title.takeIf { it.isNotBlank() })
                )

                Log.d("DetailExpander", "🚀 發送擴展請求 (url=$detailUrl)")
                val resp = qianfanApi.chat(req)
                if (resp.hasError()) {
                    val msg = resp.getErrorMessage()
                    Log.e("DetailExpander", "❌ Web Search/生成失敗: $msg")
                    // 若有舊緩存，回退舊緩存
                    return@withContext cached?.let { Result.success(it.toExpandedContent()) }
                        ?: Result.failure(Exception("Web Search 生成失敗: $msg"))
                }

                val content = resp.getContent()
                val json = extractJson(content)
                val adapter = moshi.adapter(ExpandResponse::class.java)
                val parsed = adapter.fromJson(json) ?: return@withContext Result.failure(Exception("解析失敗"))
                val expanded = ExpandedContent(
                    summary = parsed.summary.orEmpty(),
                    bullets = parsed.bullets ?: emptyList(),
                    quotes = parsed.quotes ?: emptyList(),
                    references = parsed.references?.filter { it.startsWith("http://") || it.startsWith("https://") } ?: listOf(detailUrl)
                )

                // 3) 寫入緩存
                runCatching {
                    dao.upsert(ExpandedContentEntity.from(detailUrl, title, expanded, createdAt = now))
                }
                Result.success(expanded)
            } catch (e: Exception) {
                Log.e("DetailExpander", "❌ 擴展失敗", e)
                // 失敗回退舊緩存（即使過期）
                cached?.let { Result.success(it.toExpandedContent()) } ?: Result.failure(e)
            }
        }

    private fun buildPrompt(url: String, title: String, snippet: String): String = """
請基於以下來源網址生成擴展內容，嚴禁杜撰：
- 主要來源：$url
- 參考標題：$title
- 已知片段：$snippet

任務：
1) 用 60-100 字總結要點（summary）
2) 輸出 3-6 條要點（bullets），每條 ≤ 40 字，以來源事實為準
3) 擷取 1-3 句原文摘錄（quotes），每句附來源可核對
4) 附上 references（至少包含主來源），均為 http(s) 連結

輸出純 JSON：
{
  "summary": "...",
  "bullets": ["...", "..."],
  "quotes": ["..."],
  "references": ["https://..."]
}
""".trimIndent()

    private fun extractJson(s: String): String {
        var t = s.replace("```json", "").replace("```", "").trim()
        val i = t.indexOf('{'); val j = t.lastIndexOf('}')
        if (i != -1 && j != -1 && j > i) t = t.substring(i, j + 1)
        return t
    }
}

@JsonClass(generateAdapter = true)
data class ExpandResponse(
    @Json(name = "summary") val summary: String?,
    @Json(name = "bullets") val bullets: List<String>?,
    @Json(name = "quotes") val quotes: List<String>?,
    @Json(name = "references") val references: List<String>?
)

data class ExpandedContent(
    val summary: String,
    val bullets: List<String>,
    val quotes: List<String>,
    val references: List<String>
)
