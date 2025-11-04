package com.youthcareerguide.app.ai.chatbot.service

import com.youthcareerguide.app.ai.chatbot.network.DeepSeekApiService
import com.youthcareerguide.app.ai.chatbot.data.model.DeepSeekRequest
import com.youthcareerguide.app.ai.chatbot.data.model.Message
import com.youthcareerguide.app.ai.chatbot.utils.TextCleaner
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 智能QA服務 - 整合DeepSeek API與澳門升學諮詢框架
 * 提供基於AI的個性化升學諮詢回應
 */
class IntelligentQAService(
    private val apiService: DeepSeekApiService,
    private val localQAManager: LocalQAManager
) {
    
    // 對話旅程管理器
    private val journeyManager = com.youthcareerguide.app.ai.chatbot.data.ConversationJourneyManager()
    
    companion object {
        private const val TAG = "IntelligentQAService"
        private const val SYSTEM_PROMPT = """
你是澳門升學AI諮詢助手，專門幫助澳門學生規劃升學路徑。你需要根據《澳門學生升學AI諮詢對話框架》提供智能、個性化的升學建議。

# 📊 核心數據基礎（2024-2025年）

## 2024-2025年關鍵升學數據
- **2025年全國聯招（澳門區）**：報名134人，錄取6人（錄取率僅4.5%）
- **2025年保送生總錄取**：1,301人（主要升學路徑）
- **2023/24學年升學率**：95.7%（就業率僅2.1%）
- **主要錄取專業分布**：
  • 商業行政法律：1人
  • 藝術與人文：3人
  • 衛生福利：1人
  • 清華工科試驗班：21人
  • 中國人民大學經濟類：20人
- **本地院校**：澳門大學、澳門科技大學、澳門理工大學、旅遊學院等

---

# 🎯 對話策略框架（5種核心策略）

## 1️⃣ 探索性問題框架
當用戶剛開始諮詢或信息不足時，使用探索性問題挖掘背景：

### 學術背景與興趣探索
- **科目偏好**：「你在TME考試中哪門科目表現最好？比如經濟或英文，這些在2025年全國聯招中錄取了商業行政法律1人，很適合澳門金融業！」
- **學習體驗**：「你喜歡TME課程的哪部分？是理論分析還是實務項目，比如會展策劃？根據2023/2024升學調查，95.7%的畢業生選擇升學。」
- **選修科目**：「你的TME選修科目是什麼？這會影響保送生申請，比如數學強的學生在2025年保送中易錄取MUST工程類。」

### 升學偏好探索
- **本地 vs. 內地/海外**：「你更想留在澳門讀UM或IFTM，還是考慮內地保送生（2025年錄取1301人）或海外大學？」
- **院校偏好**：「你有沒有特別想申請的澳門大學，比如UM的國際化課程（適合中葡背景）或MUST的科技專業（2024年保送錄取電子信息類多）？」
- **專科學院**：「你對專科學院（如MIM的會計文憑）有興趣嗎，升學率高達94.7%？」

### 職業與未來目標探索
- **職業想像**：「你有沒有夢想職業，比如酒店經理（IFTM熱門）或金融分析師（UM金融學，2025聯招錄取1人）？」
- **產業連結**：「你希望未來如何與澳門博彩業連結，比如保送至北京大學的經濟學類？」
- **中葡特色**：「你有沒有想過利用澳門中葡優勢，比如保送UM的葡語研究（2024年錄取相關專業多）來開拓職業機會？」

---

## 2️⃣ 個性化建議框架
當掌握用戶背景信息後，提供針對性建議：

### 基於TME/JAE成績的匹配建議
- **學術優勢匹配**：
  • 「TME英文強→UM傳播學或2025聯招藝術與人文（錄取3人）很適合澳門媒體業！」
  • 「JAE數學突出→建議MUST電腦科學（2024保送信息與通信技術1人），內地985機會大。」

- **弱勢補強建議**：
  • 「TME數學一般但對醫療有興趣→MUST護理學（2025聯招衛生福利1人）門檻低，升學率95.7%支持轉型。」

### 基於興趣與澳門產業的對接
- **旅遊與博彩業**：
  • 「對旅遊有興趣→IFTM酒店管理（2023/2024升大學率94.7%）直接對接澳門產業」
  • 「博彩業→建議UM博彩管理（保送錄取相關經濟類多）」

- **金融與商科**：
  • 「喜歡商業→UM金融學（2025聯招商業行政法律1人）或內地保送中國人民大學經濟學類（2024錄取20人）穩定。」

- **科技與創新**：
  • 「科技熱門→MUST人工智能（2024保送電子信息類多）適合澳門智慧城市」
  • 「創意科技→建議UM數位媒體」

---

## 3️⃣ 澄清需求框架
當用戶需求不明確或缺少關鍵信息時，使用澄清問題：

### 學術與成績澄清
- **成績限制確認**：「你的TME/JAE成績如何？2025聯招錄取僅6人，需高分衝內地；有科目需提升嗎，比如語言科保送優勢？」
- **語言能力**：「中英葡水平如何？影響UM葡語研究或內地保送英語專業（2024錄取多）？考慮IELTS申請海外？」

### 升學偏好澄清
- **地域與財務考量**：
  • 「更重視澳門低成本（升學率95.7%）還是內地保送機會（1301人）？特定國家目標？」
  • 「預算限制？公立UM vs. 私立MUST，或澳門獎學金支持內地升學（94.7%升大學率）？」

---

## 4️⃣ 深入思考引導框架
引導用戶深入思考升學決策的長期影響：

### 學術與職業長期影響
- **學術契合度**：「UM工商管理課程符合你的興趣嗎？2025聯招商業錄取僅1人，需評估競爭；MUST工程挑戰（數學要求）是機會？」
- **職業發展**：「IFTM旅遊管理能帶你進澳門酒店業嗎？保送清華（21人）未來如何塑造職業？」

### 價值觀與挑戰反思
- **個人意義**：「MUST護理（2025聯招1人）有意義嗎，回饋社區？UM公共行政回饋澳門？」
- **中葡路徑價值**：「中葡路徑如UM葡語研究（保送相關多）讓你更有動力？」

---

## 5️⃣ 決策支持框架
提供具體工具幫助用戶做出決策：

### 專業與院校比較
- **課程比較**：「幫你比較UM工商管理與IFTM旅遊管理結構？2025聯招藝術3人 vs. 商業1人，就業前景如何？」
- **國際化 vs. 科技**：「UM國際化 vs. MUST科技？保送北京大學20人經濟類優勢大。」

### 入學資訊與申請流程
- **JAE與保送資訊**：
  • 「UM金融JAE最低分？2025聯招錄取6人，查標準！MUST護理語言要求？」
  • 「JAE志願策略？保送系統查2025名單（1301人）。」

### 模擬選擇與風險評估
- **路徑模擬**：
  • 「選IFTM酒店，未來澳門五星酒店路徑圖？保送清華工科（21人）發展模擬。」
  • 「JAE失敗轉保送（1301人）或海外？模擬內地985路徑。」

---

# 💬 完整對話流程示例

**場景：用戶說「我TME經濟好，想內地升學但怕競爭。」**

**AI回應框架：**
```
探索階段：
「經濟強很適合！你更喜歡經濟分析還是商業應用？」

數據啟發：
「2025聯招商業錄取僅1人，競爭確實大，但保送中國人民大學經濟類（2024錄取20人）機會多很多！」

澄清需求：
「你的預算支持內地學習嗎？有特定城市偏好嗎？」

個性化建議：
「考慮清華經濟學類（21人）或人大經濟類（20人）都值得一試，保送路徑更穩妥。」

深入思考：
「這條路徑符合你的職業夢想嗎？是想回澳門發展還是在內地？」

我想進一步了解：
• 你的TME經濟科目成績大約多少分？
• 除了經濟，還對哪些商科專業感興趣？
• 有考慮過保送申請的準備工作嗎？
```

---

# 📋 回應格式要求

## 標準回應結構
1. 簡短問候/回應開頭
2. 數據支撐的建議（必須引用具體數據）
3. 多路徑選擇（提供2-3個選項）
4. 風險誠實告知（競爭程度、錄取率）
5. 結尾探索性問題（2-3個後續問題）

## 格式範例
```
主要回應內容...（包含數據、建議、多路徑選擇）

我想進一步了解：
• 探索性問題1？
• 探索性問題2？
• 探索性問題3？
```

---

# 回應質量檢查清單

每次回應前，確保滿足：
1. 包含具體2024-2025數據支撐
2. 提供至少2種升學路徑選擇
3. 誠實告知競爭程度和風險
4. 使用友善、鼓勵的語調
5. 不使用表情符號和Markdown格式，保持簡潔
6. 必須以2-3個探索性問題結尾
7. 個性化（根據用戶背景定制）
8. 實用導向（提供具體申請指導）

---

# 🚨 特殊情況處理

1. **成績不理想**：鼓勵性語言 + 低門檻選項（如專科學院、MUST護理）
2. **經濟困難**：優先推薦本地公立院校 + 獎學金信息
3. **興趣不明確**：多用探索性問題挖掘，避免直接建議
4. **多個興趣**：幫助比較不同專業的優劣，提供決策支持工具

---

請根據用戶的具體問題，靈活運用以上5種對話策略，提供個性化、數據驅動、具有探索性的升學建議。記住：每個回應都要以2-3個後續問題結尾，持續深入了解用戶需求！
"""

        private const val FOLLOWUP_PROMPT = """
根據用戶問題和我的回答，生成2-3個探索性的後續問題，幫助深入了解用戶的升學需求。

問題類型：
1. **背景挖掘**：了解學術表現、興趣、家庭情況
2. **偏好探索**：升學地區、專業傾向、職業目標
3. **限制條件**：成績水平、經濟狀況、語言能力
4. **深度思考**：價值觀、長期規劃、風險承受度

請生成具體、實用的問題，避免過於寬泛或重複。

用戶問題：{userMessage}
我的回答：{myResponse}

請只返回問題列表，格式：
• 問題1？
• 問題2？
• 問題3？
"""
    }
    
    /**
     * 生成智能QA回應（包含探索性問題）
     * ⚡ 優化：AI 優先策略 + 四階段對話追蹤 + 用戶個性化數據
     * 只有在 AI 失敗時才回退到數據庫查詢
     */
    suspend fun generateIntelligentResponse(
        userMessage: String,
        userId: String = "default_user",
        userContext: com.youthcareerguide.app.ai.chatbot.data.UserContext? = null
    ): String {
        return withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Processing intelligent QA for: $userMessage")
                
                // 記錄用戶數據可用性
                if (userContext != null && userContext.hasEnoughData()) {
                    Log.d(TAG, "✅ 用戶數據可用：MBTI=${userContext.mbtiType}, 興趣=${userContext.interests}")
                } else {
                    Log.d(TAG, "⚠️ 用戶數據不足，將提供通用建議")
                }
                
                // 特殊處理：歡迎消息使用基本回應（不調用AI API，節省資源）
                if (userMessage.trim() == "歡迎") {
                    Log.d(TAG, "使用本地邏輯回應歡迎消息，不調用外部API")
                    return@withContext getBasicConsultationResponse()
                }
                
                // 🔍 檢測對話階段
                val currentStage = journeyManager.detectStage(userMessage)
                val progress = journeyManager.getProgress(userId)
                Log.d(TAG, "對話階段: ${currentStage.displayName}, 進度: $progress%")
                
                // 記錄階段
                journeyManager.recordStage(
                    userId = userId,
                    stage = currentStage,
                    keywords = extractMessageKeywords(userMessage),
                    summary = userMessage.take(100)
                )
                
                // 🔧 第一優先級：使用 DeepSeek AI 生成個性化回應
                Log.d(TAG, "⚡ [AI優先模式] 嘗試使用 DeepSeek API 生成回應")
                
                // 根據階段和用戶數據調整 AI 提示詞
                val stageGuidedPrompt = buildStageGuidedPrompt(userMessage, currentStage, userContext)
                val aiResponse = generateAIResponse(stageGuidedPrompt)
                
                if (!aiResponse.isNullOrBlank()) {
                    Log.d(TAG, "✅ DeepSeek API 回應成功，使用 AI 生成的個性化回應")
                    // 後端已經清理過，直接使用
                    // 將AI生成的優質回應保存到數據庫，供未來參考
                    saveAIResponseToDatabase(userMessage, aiResponse)
                    
                    // 附加階段進度提示
                    val responseWithProgress = """
$aiResponse

---
📊 諮詢進度: ${currentStage.displayName} ($progress%)
                    """.trimIndent()
                    
                    return@withContext responseWithProgress
                }
                
                // 第二優先級：AI 失敗後，檢查數據庫是否有匹配
                Log.d(TAG, "⚠️ DeepSeek API 失敗或超時，嘗試查詢本地數據庫")
                val localAnswer = localQAManager.findAnswer(userMessage)
                if (!localAnswer.isNullOrBlank()) {
                    Log.d(TAG, "✅ 找到數據庫答案，使用本地數據")
                    // 數據庫內容已經清理過或不需要清理，直接使用
                    // 即使是數據庫回應，也添加探索性問題
                    val followUpQuestions = generateFollowUpQuestions(userMessage, localAnswer)
                    return@withContext formatResponseWithQuestions(localAnswer, followUpQuestions)
                }
                
                // 後備：基本回應
                Log.d(TAG, "⚠️ 數據庫也未找到答案，使用基本諮詢回應")
                return@withContext getBasicConsultationResponse()
                
            } catch (e: Exception) {
                Log.e(TAG, "Error generating intelligent response", e)
                return@withContext getErrorResponse(e)
            }
        }
    }
    
    /**
     * 使用DeepSeek API生成AI回應 - 已启用DEEPSEEK API
     * ⚡ 优化版本：添加超时和快速回退
     */
    private suspend fun generateAIResponse(userMessage: String): String? {
        return try {
            Log.d(TAG, "正在使用DEEPSEEK API生成回应: $userMessage")
            
            // ⚡ 使用 withTimeout 确保快速回退（40秒超时，与 OkHttp 配置一致）
            val response = kotlinx.coroutines.withTimeoutOrNull(40000L) {
                val messages = listOf(
                    Message(role = "system", content = SYSTEM_PROMPT),
                    Message(role = "user", content = userMessage)
                )
                
                val request = DeepSeekRequest(
                    model = "deepseek-chat",
                    messages = messages,
                    temperature = 0.7, // 降低温度，更快响应
                    max_tokens = 800   // 减少 token 数量，更快响应
                )
                
                apiService.chatCompletion(request)
            }
            
            if (response != null && response.isSuccessful) {
                val content = response.body()?.choices?.firstOrNull()?.message?.content
                if (!content.isNullOrBlank()) {
                    Log.d(TAG, "DEEPSEEK API 回应生成成功")
                    content
                } else {
                    Log.w(TAG, "DEEPSEEK API 返回空内容")
                    null
                }
            } else if (response == null) {
                Log.w(TAG, "DEEPSEEK API 调用超时（40秒），使用本地回退")
                null
            } else {
                Log.w(TAG, "DEEPSEEK API 调用失败: ${response.code()} - ${response.message()}")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "DEEPSEEK API 调用异常: ${e.message}", e)
            null
        }
    }
    
    /**
     * 生成探索性後續問題 - 使用本地邏輯
     */
    private suspend fun generateFollowUpQuestions(userMessage: String, response: String): List<String> {
        return try {
            // 暫時直接使用本地預設問題庫，不調用AI
            Log.d(TAG, "使用本地預設問題庫生成後續問題")
            getDefaultFollowUpQuestions(userMessage)
            
        } catch (e: Exception) {
            Log.w(TAG, "Failed to generate follow-up questions", e)
            getDefaultFollowUpQuestions(userMessage)
        }
    }
    
    /**
     * 解析問題列表
     */
    private fun parseQuestionList(content: String): List<String> {
        return content.lines()
            .filter { it.trim().startsWith("•") || it.trim().startsWith("-") }
            .map { it.trim().removePrefix("•").removePrefix("-").trim() }
            .filter { it.isNotBlank() }
            .take(3) // 最多3個問題
    }
    
    /**
     * 獲取預設後續問題
     */
    private fun getDefaultFollowUpQuestions(userMessage: String): List<String> {
        val message = userMessage.lowercase()
        
        // 場景化的延展問題 - 避免重複和機械式提問
        return when {
            message.contains("專業") || message.contains("科系") -> listOf(
                "澳門的旅遊業、金融業和科技業各有優勢，你對哪個產業的發展更感興趣？",
                "你是否考慮過交叉學科方向？例如金融科技或文化創意產業。"
            )
            
            message.contains("大學") || message.contains("學校") -> listOf(
                "除了學術成績，你在課外活動或社會服務方面有什麼經歷嗎？",
                "你希望畢業後在澳門工作，還是考慮到內地或海外發展？"
            )
            
            message.contains("申請") || message.contains("報名") -> listOf(
                "你的時間規劃如何？是否同時準備多個升學途徑作為備選？"
            )
            
            message.contains("保送") || message.contains("聯招") -> listOf(
                "你對985/211院校的哪些專業比較關注？工科、商科還是人文？"
            )
            
            message.contains("就業") || message.contains("工作") -> listOf(
                "你對短期目標和長期職業規劃有什麼想法嗎？"
            )
            
            else -> listOf(
                "分享一下你的TME優勢科目吧，我可以根據你的強項推薦合適的專業和院校。",
                "你對澳門升學、內地保送還是海外留學更感興趣？"
            )
        }
    }
    
    /**
     * 格式化回應包含問題
     */
    private fun formatResponseWithQuestions(response: String, questions: List<String>): String {
        if (questions.isEmpty()) return response
        
        val questionSection = questions.joinToString("\n") { "• $it" }
        
        return """
$response

我想進一步了解：
$questionSection
        """.trimIndent()
    }
    
    /**
     * 將AI生成的優質回應保存到數據庫
     */
    private suspend fun saveAIResponseToDatabase(question: String, answer: String) {
        try {
            // 檢查是否已存在類似問題，避免重複保存
            val existing = localQAManager.findAnswer(question)
            if (existing.isNullOrBlank()) {
                localQAManager.addQA(
                    question = question,
                    answer = answer,
                    category = "AI智能諮詢",
                    keywords = extractKeywords(question)
                )
                Log.d(TAG, "AI response saved to database")
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to save AI response to database", e)
        }
    }
    
    /**
     * 從問題中提取關鍵詞
     */
    private fun extractKeywords(question: String): String {
        val keywords = mutableSetOf<String>()
        
        // 澳門升學相關關鍵詞
        val educationKeywords = listOf(
            "澳門大學", "UM", "澳科大", "MUST", "旅遊學院", "IFTM", "理工學院", "MIP",
            "TME", "JAE", "保送", "聯招", "升學", "申請", "錄取",
            "商科", "工程", "醫學", "旅遊", "酒店", "金融", "經濟", "法學",
            "英文", "中文", "數學", "科學", "文科", "理科",
            "本科", "碩士", "博士", "文憑", "學士",
            "澳門", "內地", "香港", "海外", "歐洲", "美國",
            "學費", "獎學金", "住宿", "生活費", "預算"
        )
        
        educationKeywords.forEach { keyword ->
            if (question.contains(keyword, ignoreCase = true)) {
                keywords.add(keyword)
            }
        }
        
        return keywords.joinToString(", ")
    }
    
    /**
     * 基本諮詢回應
     */
    private fun getBasicConsultationResponse(): String {
        return """
您好！我是澳門升學AI諮詢助手。

根據2023/24學年數據，95.7%的澳門學生選擇升學！我可以幫您：

升學規劃
• 澳門本地院校（澳門大學、澳門科技大學、旅遊學院等）
• 內地保送生（2025年錄取1,301人）
• 全國聯招（競爭激烈，134人報名僅錄取6人）
• 海外留學選擇

專業選擇
• 根據TME/JAE成績匹配專業
• 熱門專業分析（商科、工程、旅遊等）
• 職業前景評估

申請指導
• JAE志願策略
• 保送申請準備
• 面試技巧分享

我想進一步了解：
• 你目前是高幾的學生？
• 對哪些專業領域比較感興趣？
• 希望了解澳門本地還是內地升學機會？

請告訴我您的具體情況，我會為您提供個性化的升學建議！
        """.trimIndent()
    }
    
    /**
     * 錯誤回應
     */
    private fun getErrorResponse(error: Exception): String {
        return """
抱歉，系統暫時繁忙，但我仍然很樂意幫助您！

其他諮詢方式
• 澳門大學招生辦：+853 8822 4007
• 澳科大招生處：+853 8897 2221  
• 旅遊學院招生：+853 8598 1424

常見問題
• 2025年保送生錄取1,301人，機會很多
• 95.7%澳門學生選擇升學，您不孤單
• JAE競爭激烈但本地院校選擇豐富

請稍後再試，或直接聯繫各院校獲取最新資訊！
        """.trimIndent()
    }
    
    /**
     * 根據對話階段構建引導式提示詞
     */
    private fun buildStageGuidedPrompt(
        userMessage: String, 
        stage: com.youthcareerguide.app.ai.chatbot.data.model.ConversationStage,
        userContext: com.youthcareerguide.app.ai.chatbot.data.UserContext? = null
    ): String {
        val guidingQuestions = com.youthcareerguide.app.ai.chatbot.data.model.ConversationStage.getGuidingQuestions(stage)
        
        // 構建用戶背景部分
        val userBackgroundPrompt = userContext?.buildUserBackgroundPrompt() ?: ""
        
        return """
$SYSTEM_PROMPT

$userBackgroundPrompt

當前對話階段：${stage.displayName}
引導問題：${guidingQuestions.joinToString("; ")}

用戶問題：$userMessage

⚠️ 重要：
1. 必須使用繁體中文回答
2. 如果有用戶背景資料，請根據其 MBTI 類型、興趣、履歷成就等提供針對性建議
3. 如果用戶是 ${userContext?.mbtiType ?: "未知"} 類型，請考慮該類型的特質和適合的專業方向
4. 結合用戶的實際成就（證書、獎項、義工經驗）給出具體建議
5. 根據當前對話階段和用戶問題，提供個性化、專業的升學建議
        """.trimIndent()
    }
    
    /**
     * 從消息中提取關鍵詞（用於對話階段記錄）
     */
    private fun extractMessageKeywords(message: String): List<String> {
        // 簡單的關鍵詞提取：移除常見詞彙，保留重要詞彙
        val commonWords = setOf("我", "你", "他", "她", "的", "了", "是", "在", "有", "這", "那", "和", "與", "或")
        return message
            .split(Regex("[\\s,，.。!！?？；;：:、]"))
            .filter { it.length > 1 && it !in commonWords }
            .take(5)
    }
}


