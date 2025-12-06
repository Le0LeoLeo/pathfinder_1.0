package com.youthcareerguide.app.ai.chatbot.service

import android.content.Context
import com.youthcareerguide.app.ai.chatbot.network.QianfanApiService
import com.youthcareerguide.app.ai.chatbot.data.model.DeepSeekRequest
import com.youthcareerguide.app.ai.chatbot.data.model.Message
import com.youthcareerguide.app.ai.chatbot.data.model.AssistantType
import com.youthcareerguide.app.ai.chatbot.utils.TextCleaner
import com.youthcareerguide.app.ai.chatbot.utils.AIPromptProvider
import com.youthcareerguide.core.data.model.UserMode
import com.youthcareerguide.core.data.session.UserModeManagerObject
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.repository.GoalRepository
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first
import java.util.regex.Pattern

/**
 * 智能QA服務 - 整合百度千帆 API（文心 4.5 Turbo）與澳門升學諮詢框架
 * 提供基於AI的個性化升學諮詢回應
 * 🎭 支援人設隔離 (Persona Isolation) - 四種不同的 AI 人設
 */
class IntelligentQAService(
    private val context: Context,
    private val apiService: QianfanApiService,
    private val localQAManager: LocalQAManager
) {
    
    // 對話旅程管理器
    private val journeyManager = com.youthcareerguide.app.ai.chatbot.data.ConversationJourneyManager()
    
    // 🎭 當前助手類型（默認為升學諮詢）
    private var currentAssistantType: AssistantType = AssistantType.EDUCATION
    
    // 🎯 目標系統 Repository
    private val goalRepository: GoalRepository by lazy {
        GoalRepository(AppDatabase.getDatabase(context))
    }
    
    /**
     * 🎭 設置助手類型
     * 這會影響 AI 的人設、語氣和回應風格
     */
    fun setAssistantType(type: AssistantType) {
        currentAssistantType = type
        Log.d(TAG, "🎭 助手類型已設置為: ${type.name}")
    }
    
    companion object {
        private const val TAG = "IntelligentQAService"
        // 提示詞現在由 AIPromptProvider 根據語言動態提供
        private const val SYSTEM_PROMPT_LEGACY = """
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

        private const val FOLLOWUP_PROMPT_LEGACY = """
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
                
                // 🎯 檢測並處理目標設定和任務完成
                val goalUpdateResult = detectAndUpdateGoal(userMessage, userId)
                if (goalUpdateResult != null) {
                    Log.d(TAG, "✅ 檢測到目標更新: $goalUpdateResult")
                    return@withContext goalUpdateResult
                }
                
                // 🔧 第一優先級：使用文心 4.5 Turbo 生成個性化回應
                Log.d(TAG, "⚡ [AI優先模式] 嘗試使用千帆 API (文心 4.5 Turbo) 生成回應")
                
                // 根據階段和用戶數據調整 AI 提示詞
                val stageGuidedPrompt = buildStageGuidedPrompt(userMessage, currentStage, userContext)
                val aiResponse = generateAIResponse(stageGuidedPrompt)
                
                if (!aiResponse.isNullOrBlank()) {
                    Log.d(TAG, "✅ 千帆 API (文心 4.5 Turbo) 回應成功，使用 AI 生成的個性化回應")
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
                Log.d(TAG, "⚠️ 千帆 API 失敗或超時，嘗試查詢本地數據庫")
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
     * 使用千帆 API (文心 4.5 Turbo) 生成AI回應
     * ⚡ 优化版本：添加超时和快速回退
     * 🎭 根據當前助手類型使用不同的系統提示詞
     */
    private suspend fun generateAIResponse(userMessage: String): String? {
        return try {
            Log.d(TAG, "🎭 正在使用 ${currentAssistantType.name} 人設生成回應: $userMessage")
            
            // 🎭 根據助手類型獲取對應的系統提示詞
            // 🆕 獲取用戶模式並應用到提示詞
            val userMode = UserModeManagerObject.getUserMode(context)
            val systemPrompt = AIPromptProvider.getSystemPromptByType(context, currentAssistantType, userMode)
            
            // 根據人設類型調整 temperature（面試官更嚴肅，心理輔導更溫和）
            val temperature = when (currentAssistantType) {
                AssistantType.INTERVIEW -> 0.5  // 更嚴肅、一致
                AssistantType.PSYCHOLOGY -> 0.8 // 更溫和、多樣
                else -> 0.7
            }
            
            // ⚡ 使用 withTimeout 确保快速回退（60秒超时，千帆 API 可能需要更長時間）
            val response = kotlinx.coroutines.withTimeoutOrNull(60000L) {
                val messages = listOf(
                    Message(role = "system", content = systemPrompt),
                    Message(role = "user", content = userMessage)
                )
                
                val request = DeepSeekRequest(
                    model = "ernie-4.5-turbo-128k",  // 文心 4.5 Turbo 模型
                    messages = messages,
                    temperature = temperature,
                    max_tokens = 800
                )
                
                apiService.chatCompletion(request)
            }
            
            if (response != null && response.isSuccessful) {
                val content = response.body()?.choices?.firstOrNull()?.message?.content
                if (!content.isNullOrBlank()) {
                    Log.d(TAG, "✅ 千帆 API (${currentAssistantType.name} 人設) 回應生成成功")
                    content
                } else {
                    Log.w(TAG, "千帆 API 返回空内容")
                    null
                }
            } else if (response == null) {
                Log.w(TAG, "千帆 API 调用超时（60秒），使用本地回退")
                null
            } else {
                Log.w(TAG, "千帆 API 调用失败: ${response.code()} - ${response.message()}")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "千帆 API 调用异常: ${e.message}", e)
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
        // 使用 AIPromptProvider 根據語言設定返回對應的問題
        return AIPromptProvider.getDefaultFollowUpQuestions(context, userMessage)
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
        return AIPromptProvider.getBasicConsultationResponse(context)
    }
    
    /**
     * 錯誤回應
     */
    private fun getErrorResponse(error: Exception): String {
        return AIPromptProvider.getErrorResponse(context)
    }
    
    /**
     * 根據對話階段構建引導式提示詞
     * 🎭 使用當前助手類型的系統提示詞
     */
    private fun buildStageGuidedPrompt(
        userMessage: String, 
        stage: com.youthcareerguide.app.ai.chatbot.data.model.ConversationStage,
        userContext: com.youthcareerguide.app.ai.chatbot.data.UserContext? = null
    ): String {
        val guidingQuestions = com.youthcareerguide.app.ai.chatbot.data.model.ConversationStage.getGuidingQuestions(stage)
        
        // 構建用戶背景部分
        val userBackgroundPrompt = userContext?.buildUserBackgroundPrompt() ?: ""
        
        // 🎭 根據助手類型和用戶模式獲取對應的系統提示詞
        // 🆕 讀取當前用戶模式並傳遞給 AIPromptProvider
        val currentUserMode = UserModeManagerObject.getUserMode(context)
        val systemPrompt = AIPromptProvider.getSystemPromptByType(
            context = context,
            type = currentAssistantType,
            userMode = currentUserMode
        )
        val stageGuidedSuffix = AIPromptProvider.getStageGuidedPromptSuffix(context, userContext?.mbtiType)
        
        Log.d(TAG, "🎯 當前用戶模式: ${currentUserMode.displayName}, 助手類型: ${currentAssistantType.name}")
        
        // 根據語言設定選擇對話階段和引導問題的標籤
        val isSimplified = AIPromptProvider.isSimplifiedChinese(context)
        val stageLabel = if (isSimplified) "当前对话阶段" else "當前對話階段"
        val guidingLabel = if (isSimplified) "引导问题" else "引導問題"
        val userQuestionLabel = if (isSimplified) "用户问题" else "用戶問題"
        
        return """
$systemPrompt

$userBackgroundPrompt

$stageLabel：${stage.displayName}
$guidingLabel：${guidingQuestions.joinToString("; ")}

$userQuestionLabel：$userMessage

$stageGuidedSuffix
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
    
    /**
     * 🎯 檢測並處理目標設定和任務完成
     * 當用戶說 "我把[大學]設為目標" 或 "我完成了[任務]" 時，自動更新資料庫
     */
    private suspend fun detectAndUpdateGoal(
        userMessage: String,
        userId: String
    ): String? {
        return try {
            // 檢測目標設定模式
            val setTargetPattern = Pattern.compile("(?:我把|設定|設為|設成)(.+?)(?:設為|設成|為)(?:目標|我的目標)", Pattern.CASE_INSENSITIVE)
            val setTargetMatcher = setTargetPattern.matcher(userMessage)
            
            if (setTargetMatcher.find()) {
                val targetInfo = setTargetMatcher.group(1)?.trim()
                if (targetInfo != null) {
                    // 簡單解析：假設格式為 "大學名稱 科系名稱"
                    val parts = targetInfo.split("\\s+".toRegex())
                    if (parts.size >= 2) {
                        val universityName = parts[0]
                        val majorName = parts[1]
                        
                        // 創建目標（使用默認日期和狀態）
                        val targetId = goalRepository.createTarget(
                            userId = userId,
                            universityName = universityName,
                            majorName = majorName,
                            targetDate = java.util.Calendar.getInstance().apply {
                                add(java.util.Calendar.MONTH, 6)
                            }.time,
                            currentStatus = "通過 AI 對話設定"
                        )
                        
                        Log.d(TAG, "✅ 已為用戶設定目標: $universityName $majorName (ID: $targetId)")
                        return "已為你設定目標：$universityName $majorName。我會幫你追蹤進度，加油！"
                    }
                }
            }
            
            // 檢測任務完成模式
            val completeTaskPattern = Pattern.compile("(?:我完成了|完成了|完成)(.+?)(?:任務|事項|里程碑)?", Pattern.CASE_INSENSITIVE)
            val completeTaskMatcher = completeTaskPattern.matcher(userMessage)
            
            if (completeTaskMatcher.find()) {
                val taskName = completeTaskMatcher.group(1)?.trim()
                if (taskName != null) {
                    // 查找匹配的里程碑
                    val activeTarget = goalRepository.getActiveTarget(userId)
                        .first()
                    
                    if (activeTarget != null) {
                        val milestones = goalRepository.getMilestonesByTarget(activeTarget.id)
                            .first()
                        
                        val matchedMilestone = milestones.firstOrNull { milestone ->
                            milestone.name.contains(taskName, ignoreCase = true) ||
                            taskName.contains(milestone.name, ignoreCase = true)
                        }
                        
                        if (matchedMilestone != null && matchedMilestone.status != com.youthcareerguide.core.data.model.MilestoneStatus.DONE) {
                            goalRepository.completeMilestone(matchedMilestone.id)
                            val newProgress = goalRepository.getTargetProgress(activeTarget.id)
                            
                            Log.d(TAG, "✅ 已標記里程碑完成: ${matchedMilestone.name}，進度: $newProgress%")
                            return "已為你更新進度，離目標又近了一步！當前進度：$newProgress%"
                        }
                    }
                }
            }
            
            null // 未檢測到目標相關操作
            
        } catch (e: Exception) {
            Log.e(TAG, "❌ 處理目標更新失敗", e)
            null
        }
    }
}


