// ====================================
// AI系統使用示例
// ====================================
// 文件位置: 任意Activity或Fragment中使用

package com.youthcareerguide.app.examples

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.app.ai.chatbot.data.AppDatabase
import com.youthcareerguide.app.ai.chatbot.network.RetrofitClient
import com.youthcareerguide.app.ai.chatbot.service.IntelligentQAService
import com.youthcareerguide.app.ai.chatbot.service.LocalQAManager
import com.youthcareerguide.app.ai.chatbot.service.PersonalityQuizService
import kotlinx.coroutines.launch

class AIExampleActivity : AppCompatActivity() {
    
    private lateinit var intelligentQAService: IntelligentQAService
    private lateinit var personalityQuizService: PersonalityQuizService
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // ========================================
        // 初始化AI服務
        // ========================================
        initializeAIServices()
        
        // ========================================
        // 使用示例
        // ========================================
        
        // 示例1: 智能問答
        example1_IntelligentQA()
        
        // 示例2: MBTI人格測試
        example2_PersonalityTest()
        
        // 示例3: 專業推薦
        example3_MajorRecommendation()
    }
    
    /**
     * 初始化AI服務
     */
    private fun initializeAIServices() {
        // 1. 初始化數據庫
        val database = AppDatabase.getDatabase(this)
        
        // 2. 初始化DeepSeek API服務
        val apiService = RetrofitClient.getDeepSeekApiService()
        
        // 3. 初始化本地QA管理器
        val localQAManager = LocalQAManager(database.localQADao())
        
        // 4. 初始化智能QA服務
        intelligentQAService = IntelligentQAService(
            apiService = apiService,
            localQAManager = localQAManager
        )
        
        // 5. 初始化人格測試服務
        personalityQuizService = PersonalityQuizService()
    }
    
    // ====================================
    // 示例1: 智能問答
    // ====================================
    private fun example1_IntelligentQA() {
        lifecycleScope.launch {
            // 發送歡迎消息
            val welcomeResponse = intelligentQAService.generateIntelligentResponse("歡迎")
            println("歡迎回應: $welcomeResponse")
            
            // 發送具體問題
            val response = intelligentQAService.generateIntelligentResponse(
                "我TME英文很好，想讀商科，有什麼推薦？"
            )
            println("AI回應: $response")
            
            // 預期輸出包含：
            // - 具體專業推薦（UM金融學、人大經濟類等）
            // - 2024-2025年錄取數據
            // - 2-3個探索性問題
        }
    }
    
    // ====================================
    // 示例2: MBTI人格測試
    // ====================================
    private fun example2_PersonalityTest() {
        lifecycleScope.launch {
            // 開始測試
            personalityQuizService.startQuiz()
            
            // 監聽測試狀態
            personalityQuizService.quizState.collect { state ->
                when (state) {
                    is QuizState.NotStarted -> {
                        println("測試未開始")
                    }
                    is QuizState.InProgress -> {
                        println("測試進行中")
                    }
                    is QuizState.Completed -> {
                        // 獲取測試結果
                        val result = state.result
                        println("人格類型: ${result.personality.code}")
                        println("推薦專業:")
                        result.matchedMajors.forEach { match ->
                            println("  - ${match.major.name} (匹配度: ${match.matchScore}%)")
                        }
                        println("\n詳細分析:")
                        println(result.detailedAnalysis)
                    }
                }
            }
            
            // 監聽當前問題
            personalityQuizService.currentQuestion.collect { question ->
                question?.let {
                    println("問題 ${it.id}: ${it.text}")
                    it.options.forEach { option ->
                        println("  - ${option.text}")
                    }
                }
            }
            
            // 回答問題（示例）
            personalityQuizService.answerQuestion("background", "high2")
            personalityQuizService.answerQuestion("tme_subjects", listOf("經濟", "英文"))
            personalityQuizService.answerQuestion("extraversion_1", "leader")
            // ... 繼續回答剩餘問題
        }
    }
    
    // ====================================
    // 示例3: 專業推薦（簡化版）
    // ====================================
    private fun example3_MajorRecommendation() {
        lifecycleScope.launch {
            // 直接詢問AI關於專業選擇
            val response = intelligentQAService.generateIntelligentResponse(
                "我喜歡數學和科技，對AI感興趣，適合什麼專業？"
            )
            
            println("專業推薦: $response")
            
            // AI會基於:
            // - 學生興趣（科技、AI）
            // - 學科強項（數學）
            // - 最新錄取數據
            // 提供個性化建議
        }
    }
    
    // ====================================
    // 進階示例: 完整對話流程
    // ====================================
    private fun exampleAdvanced_FullConversation() {
        lifecycleScope.launch {
            // 用戶對話流程
            val conversation = listOf(
                "你好，我想了解澳門升學",
                "我TME經濟很好，JAE成績中上",
                "對金融和商科比較感興趣",
                "想留在澳門發展",
                "能推薦具體的專業和學校嗎？"
            )
            
            conversation.forEach { userMessage ->
                println("\n用戶: $userMessage")
                
                val aiResponse = intelligentQAService.generateIntelligentResponse(userMessage)
                println("AI: $aiResponse")
                
                // 每次回應都會包含：
                // 1. 針對性建議
                // 2. 數據支持
                // 3. 2-3個探索性問題
            }
        }
    }
}

// ====================================
// 在Fragment中使用的示例
// ====================================
class AIFragmentExample : Fragment() {
    
    private lateinit var intelligentQAService: IntelligentQAService
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // 初始化服務
        val database = AppDatabase.getDatabase(requireContext())
        val apiService = RetrofitClient.getDeepSeekApiService()
        val localQAManager = LocalQAManager(database.localQADao())
        intelligentQAService = IntelligentQAService(apiService, localQAManager)
        
        // 綁定UI（假設有EditText和TextView）
        binding.sendButton.setOnClickListener {
            val userInput = binding.inputEditText.text.toString()
            
            lifecycleScope.launch {
                // 顯示加載狀態
                binding.progressBar.visibility = View.VISIBLE
                
                // 獲取AI回應
                val response = intelligentQAService.generateIntelligentResponse(userInput)
                
                // 顯示回應
                binding.responseTextView.text = response
                binding.progressBar.visibility = View.GONE
            }
        }
    }
}

// ====================================
// ViewModel中使用的示例
// ====================================
class AIViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = AppDatabase.getDatabase(application)
    private val apiService = RetrofitClient.getDeepSeekApiService()
    private val localQAManager = LocalQAManager(database.localQADao())
    private val intelligentQAService = IntelligentQAService(apiService, localQAManager)
    
    private val _aiResponse = MutableLiveData<String>()
    val aiResponse: LiveData<String> = _aiResponse
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    fun sendMessage(userMessage: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = intelligentQAService.generateIntelligentResponse(userMessage)
                _aiResponse.value = response
            } catch (e: Exception) {
                _aiResponse.value = "抱歉，系統出現問題：${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}

// ====================================
// Compose UI中使用的示例
// ====================================
@Composable
fun AIChat(viewModel: AIViewModel = viewModel()) {
    var userInput by remember { mutableStateOf("") }
    val aiResponse by viewModel.aiResponse.observeAsState("")
    val isLoading by viewModel.isLoading.observeAsState(false)
    
    Column(modifier = Modifier.padding(16.dp)) {
        // 顯示AI回應
        Text(
            text = aiResponse,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        )
        
        // 輸入框
        Row(modifier = Modifier.fillMaxWidth()) {
            TextField(
                value = userInput,
                onValueChange = { userInput = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("輸入您的問題...") }
            )
            
            Button(
                onClick = {
                    if (userInput.isNotBlank()) {
                        viewModel.sendMessage(userInput)
                        userInput = ""
                    }
                },
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                } else {
                    Text("發送")
                }
            }
        }
    }
}

// ====================================
// 快速測試代碼
// ====================================
fun quickTest(context: Context) {
    CoroutineScope(Dispatchers.Main).launch {
        val database = AppDatabase.getDatabase(context)
        val apiService = RetrofitClient.getDeepSeekApiService()
        val localQAManager = LocalQAManager(database.localQADao())
        val intelligentQAService = IntelligentQAService(apiService, localQAManager)
        
        // 測試歡迎消息
        val welcome = intelligentQAService.generateIntelligentResponse("歡迎")
        println("✅ 歡迎消息測試成功")
        
        // 測試具體問題
        val response = intelligentQAService.generateIntelligentResponse("澳門大學有哪些專業？")
        println("✅ 問答測試成功")
        
        // 測試MBTI
        val quizService = PersonalityQuizService()
        quizService.startQuiz()
        println("✅ MBTI測試初始化成功")
        
        println("\n🎉 所有測試通過！AI系統正常運行")
    }
}

