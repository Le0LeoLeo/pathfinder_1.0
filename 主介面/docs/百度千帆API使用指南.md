# 百度千帆 AI API 使用指南

## 📌 概述

百度千帆 AI API 已集成到項目中，提供強大的 AI 對話和 **Web Search** 功能。

**核心優勢：**
- ✅ 支持實時網絡搜索（`web_search` 功能）
- ✅ 基於 ERNIE-4.5-Turbo 模型（文心4.5Turbo）
- ✅ 高質量的中文理解能力
- ✅ 適合獲取最新的大學排名、資訊等數據

---

## 🔧 配置

### API Key 配置位置
```xml
<!-- app/src/main/res/values/strings.xml -->
<string name="qianfan_api_key">bce-v3/YOUR_API_KEY_HERE</string>
```

### 代碼位置
```
core/network/src/main/java/com/youthcareerguide/core/network/BaiduQianfanApi.kt
```

---

## 📖 使用方法

### 1. 基本使用示例

```kotlin
import com.youthcareerguide.core.network.*

// 創建 API 客戶端
val apiKey = context.getString(R.string.qianfan_api_key)
val qianfanApi = BaiduQianfanApi.create(apiKey)

// 構建請求
val request = QianfanRequest(
    model = "ERNIE-4.5-Turbo",
    messages = listOf(
        QianfanMessage(role = "system", content = "你是一位專業的高等教育數據分析師"),
        QianfanMessage(role = "user", content = "請告訴我國立台灣大學的最新 QS 排名")
    ),
    temperature = 0.1,  // 降低溫度以獲得更準確的數據
    max_tokens = 2000,
    web_search = QianfanWebSearch(enable = true)  // 🔍 啟用網絡搜索
)

// 發送請求
try {
    val response = qianfanApi.chat(request)
    
    if (response.hasError()) {
        Log.e("QianfanAPI", "錯誤: ${response.getErrorMessage()}")
    } else {
        val content = response.getContent()
        Log.d("QianfanAPI", "回應: $content")
    }
} catch (e: Exception) {
    Log.e("QianfanAPI", "請求失敗: ${e.message}", e)
}
```

---

### 2. 獲取大學排名數據示例

```kotlin
suspend fun fetchUniversityRanking(universityName: String): Result<UniversityRankingData> {
    return withContext(Dispatchers.IO) {
        try {
            val apiKey = context.getString(R.string.qianfan_api_key)
            val qianfanApi = BaiduQianfanApi.create(apiKey)
            
            val prompt = """
            請提供「$universityName」的 2024-2025 最新排名數據：
            1. QS 世界大學排名
            2. THE 世界大學排名
            3. ARWU 世界大學學術排名
            4. 台灣地區排名
            
            請以 JSON 格式返回：
            {
              "qs": 68,
              "the": 187,
              "arwu": 201,
              "taiwan": 1
            }
            
            注意：
            - 如果排名是範圍（如 401-500），使用中間值（450）
            - 如果沒有該排名，使用 null
            - 只返回 JSON，不要包含其他文字
            """.trimIndent()
            
            val request = QianfanRequest(
                model = "ERNIE-4.5-Turbo",
                messages = listOf(
                    QianfanMessage(role = "system", content = "你是專業的大學排名數據專家，請提供準確的排名數據"),
                    QianfanMessage(role = "user", content = prompt)
                ),
                temperature = 0.1,
                max_tokens = 500,
                web_search = QianfanWebSearch(enable = true)  // 🔍 啟用網絡搜索獲取最新數據
            )
            
            val response = qianfanApi.chat(request)
            
            if (response.hasError()) {
                throw Exception("API 錯誤: ${response.getErrorMessage()}")
            }
            
            // 解析 JSON 響應
            val content = response.getContent()
            val rankingData = parseRankingJson(content)
            
            Result.success(rankingData)
            
        } catch (e: Exception) {
            Log.e("UniversityRanking", "獲取排名失敗: ${e.message}", e)
            Result.failure(e)
        }
    }
}

data class UniversityRankingData(
    val qs: Int?,
    val the: Int?,
    val arwu: Int?,
    val taiwan: Int?
)
```

---

### 3. 批量處理示例

```kotlin
suspend fun batchFetchRankings(universities: List<String>): Map<String, UniversityRankingData> {
    val results = mutableMapOf<String, UniversityRankingData>()
    
    // 分批處理（每批 10-15 所大學）
    universities.chunked(15).forEachIndexed { index, batch ->
        try {
            val rankings = fetchBatchRankings(batch)
            results.putAll(rankings)
            
            // 批次間延遲，避免 API 限流
            if (index < universities.chunked(15).size - 1) {
                delay(2000)  // 2 秒延遲
            }
        } catch (e: Exception) {
            Log.e("BatchRanking", "批次 $index 失敗: ${e.message}")
        }
    }
    
    return results
}
```

---

## 🎯 推薦應用場景

### 1. **大學排名數據刷新**
- 定期更新 Firebase 中的大學排名數據
- 利用 Web Search 獲取最新排名信息

### 2. **智能問答系統**
- 為用戶提供實時的大學、專業資訊查詢
- 結合網絡搜索提供最新的就業趨勢分析

### 3. **數據驗證與補全**
- 驗證現有大學數據的準確性
- 自動補全缺失的大學資訊

### 4. **個性化推薦優化**
- 結合最新的大學動態提供推薦
- 分析大學的最新發展趨勢

---

## ⚠️ 注意事項

### API 限流
- 建議批次間延遲 2-3 秒
- 避免短時間內大量請求

### Token 消耗
- 啟用 Web Search 會增加 Token 消耗
- 建議設置合理的 `max_tokens` 限制

### 錯誤處理
```kotlin
if (response.hasError()) {
    when (response.error_code) {
        18 -> Log.e("API", "QPS 超限，請降低請求頻率")
        4 -> Log.e("API", "請求參數錯誤")
        else -> Log.e("API", "錯誤: ${response.getErrorMessage()}")
    }
}
```

### 數據解析
- AI 返回的 JSON 可能包含 markdown 代碼塊標記（```json ```）
- 需要先提取純 JSON 再解析

---

## 📚 參考資料

- [百度千帆官方文檔](https://qianfan.baidubce.com/)
- [ERNIE-4.5-Turbo 模型說明](https://cloud.baidu.com/doc/WENXINWORKSHOP/s/clntwmv7t)
- [DeepSeek V3.1 模型說明（备用）](https://platform.deepseek.com/)

---

## 🔄 未來計劃

- [ ] 實現自動化的大學排名刷新功能
- [ ] 添加管理員界面用於手動觸發數據更新
- [ ] 集成到 CI/CD 流程，定期自動更新排名數據
- [ ] 支持更多 AI 模型選擇

---

**最後更新：** 2025-10-26

