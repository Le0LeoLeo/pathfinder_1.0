package com.youthcareerguide.feature.assessment.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.feature.assessment.data.AssessmentResult
import com.youthcareerguide.feature.assessment.data.MBTIResult
import com.youthcareerguide.feature.assessment.service.AnalysisResult
import com.youthcareerguide.feature.assessment.service.AssessmentAnalysisService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 測評結果 ViewModel
 * 處理 AI 分析邏輯和狀態管理
 */
class AssessmentResultViewModel : ViewModel() {
    
    companion object {
        private const val TAG = "AssessmentResultVM"
    }
    
    private val analysisService = AssessmentAnalysisService()
    
    // UI 狀態
    private val _uiState = MutableStateFlow<ResultUiState>(ResultUiState.Loading)
    val uiState: StateFlow<ResultUiState> = _uiState.asStateFlow()
    
    /**
     * 生成 MBTI AI 分析
     */
    fun generateMBTIAnalysis(
        mbtiResult: MBTIResult,
        assessmentResult: AssessmentResult
    ) {
        viewModelScope.launch {
            _uiState.value = ResultUiState.Analyzing
            
            try {
                Log.d(TAG, "📊 開始生成 AI 分析...")
                
                // 構建提示詞
                val prompt = analysisService.buildMBTIAnalysisPrompt(
                    mbtiResult = mbtiResult,
                    assessmentResult = assessmentResult
                )
                
                Log.d(TAG, "📝 提示詞長度: ${prompt.length} 字元")
                
                // 模擬調用 DeepSeek API（實際應用中需替換為真實 API 調用）
                val aiResponse = callDeepSeekAPI(prompt)
                
                // 解析 AI 響應
                val analysisResult = analysisService.parseAnalysisResult(aiResponse)
                
                if (analysisResult != null) {
                    Log.d(TAG, "✅ AI 分析完成！推薦專業數量: ${analysisResult.recommendedMajors.size}")
                    _uiState.value = ResultUiState.Success(
                        mbtiResult = mbtiResult,
                        analysisResult = analysisResult
                    )
                } else {
                    Log.e(TAG, "❌ 解析 AI 響應失敗")
                    _uiState.value = ResultUiState.Error("解析 AI 響應失敗")
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ 生成 AI 分析失敗", e)
                _uiState.value = ResultUiState.Error(e.message ?: "未知錯誤")
            }
        }
    }
    
    /**
     * 生成綜合測評分析（MBTI + Holland + 多元智能等）
     */
    fun generateComprehensiveAnalysis(
        mbtiResult: MBTIResult,
        assessmentResult: AssessmentResult
    ) {
        viewModelScope.launch {
            _uiState.value = ResultUiState.Analyzing
            
            try {
                Log.d(TAG, "📊 開始生成綜合 AI 分析...")
                
                // 構建綜合提示詞
                val prompt = analysisService.buildComprehensiveAnalysisPrompt(
                    mbtiResult = mbtiResult,
                    assessmentResult = assessmentResult
                )
                
                Log.d(TAG, "📝 綜合提示詞長度: ${prompt.length} 字元")
                
                // 調用 DeepSeek API
                val aiResponse = callDeepSeekAPI(prompt)
                
                // 解析 AI 響應
                val analysisResult = analysisService.parseAnalysisResult(aiResponse)
                
                if (analysisResult != null) {
                    Log.d(TAG, "✅ 綜合分析完成！")
                    _uiState.value = ResultUiState.Success(
                        mbtiResult = mbtiResult,
                        analysisResult = analysisResult
                    )
                } else {
                    Log.e(TAG, "❌ 解析綜合分析響應失敗")
                    _uiState.value = ResultUiState.Error("解析 AI 響應失敗")
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ 生成綜合分析失敗", e)
                _uiState.value = ResultUiState.Error(e.message ?: "未知錯誤")
            }
        }
    }
    
    /**
     * 重試 AI 分析
     */
    fun retryAnalysis(
        mbtiResult: MBTIResult,
        assessmentResult: AssessmentResult,
        isComprehensive: Boolean = false
    ) {
        if (isComprehensive) {
            generateComprehensiveAnalysis(mbtiResult, assessmentResult)
        } else {
            generateMBTIAnalysis(mbtiResult, assessmentResult)
        }
    }
    
    /**
     * 調用 DeepSeek API
     * 
     * TODO: 實際應用中需要：
     * 1. 整合真實的 DeepSeek API
     * 2. 處理 API Key 安全性
     * 3. 實現重試機制
     * 4. 處理速率限制
     */
    private suspend fun callDeepSeekAPI(prompt: String): String {
        return withContext(Dispatchers.IO) {
            // 模擬 API 調用延遲
            delay(3000)
            
            // 模擬 AI 響應（實際應用中替換為真實 API 調用）
            // 使用 OkHttp 或 Retrofit 調用 DeepSeek API
            generateMockAIResponse()
        }
    }
    
    /**
     * 生成模擬 AI 響應（用於開發測試）
     * 
     * 實際應用中應該：
     * ```kotlin
     * val client = OkHttpClient()
     * val request = Request.Builder()
     *     .url("https://api.deepseek.com/v1/chat/completions")
     *     .addHeader("Authorization", "Bearer YOUR_API_KEY")
     *     .post(requestBody)
     *     .build()
     * val response = client.newCall(request).execute()
     * return response.body?.string() ?: ""
     * ```
     */
    private fun generateMockAIResponse(): String {
        return """
        {
            "personalityAnalysis": "根據你的 MBTI 測評結果，你展現出豐富而平衡的性格特質。在外向/內向維度上，你略傾向內向，這意味著你更傾向從獨處和深度思考中獲得能量，但也不排斥社交互動。你的直覺特質顯著，善於看到事物的潛在可能性和整體模式，而非僅關注細節。在思考/情感維度上，你明顯偏向思考型，傾向用邏輯和客觀標準做決策。最後，你的判斷型特質很強，喜歡有計劃、有組織的生活方式。\n\n這種性格組合讓你特別適合需要深度思考、戰略規劃和系統化方法的領域。你能夠在複雜問題中看到核心模式，並制定長期計劃。同時，你的邏輯思維能力使你在技術和分析性工作中表現出色。建議你選擇能夠發揮這些優勢的專業領域，例如科技、工程、研究等。",
            
            "recommendedMajors": [
                {
                    "name": "資訊工程",
                    "reason": "你的高思考分數和判斷型特質非常適合資訊工程領域。這個專業需要強大的邏輯思維、系統化的問題解決能力，以及對複雜系統的深度理解。你的直覺特質能幫助你預見技術趨勢，而內向特質讓你能夠專注於程式設計和系統架構等需要長時間專注的工作。",
                    "universities": "台大資工、清大資工、交大資工、成大資工、政大資科",
                    "career": "軟體工程師、系統架構師、AI 工程師。起薪 50-70k，3年後可達 80-120k，5年後優秀人才可達 150k+。科技業需求持續強勁，職涯發展空間大。",
                    "matchScore": 92
                },
                {
                    "name": "電機工程",
                    "reason": "電機工程結合了理論深度和實務應用，非常適合你的思考型和判斷型特質。這個領域需要紮實的數學和物理基礎，以及系統化的設計思維，這些都與你的性格優勢高度吻合。",
                    "universities": "台大電機、清大電機、交大電機、成大電機、中央電機",
                    "career": "硬體工程師、IC 設計工程師、電力系統工程師。起薪 55-75k，台積電等大廠可達 80-100k，資深工程師 120-180k。半導體產業是台灣強項，就業機會多。",
                    "matchScore": 88
                },
                {
                    "name": "數據科學",
                    "reason": "數據科學完美結合了數學、統計和程式設計，非常適合你的邏輯思維和直覺特質。你能夠從大量數據中看到模式和趨勢，並用系統化的方法解決商業問題。這是未來十年最熱門的領域之一。",
                    "universities": "台大資料科學、政大統計、交大數據科學、中央數據科學",
                    "career": "數據科學家、機器學習工程師、商業分析師。起薪 60-80k，資深職位可達 100-150k，頂尖人才可達 200k+。各產業都需要數據人才。",
                    "matchScore": 90
                },
                {
                    "name": "財務金融",
                    "reason": "金融業需要強大的分析能力和戰略思維，這與你的性格特質相符。現代金融越來越依賴量化分析和演算法交易，你的邏輯思維和系統化能力將是巨大優勢。",
                    "universities": "台大財金、政大財管、清大量化財務、成大財金",
                    "career": "金融分析師、投資顧問、量化交易員。起薪 50-70k，投資銀行可達 80-120k，資深職位 150-300k+。金融業薪資上限高。",
                    "matchScore": 82
                },
                {
                    "name": "工業工程",
                    "reason": "工業工程著重於系統優化和流程改善，需要邏輯思維和計劃能力，與你的判斷型和思考型特質完美契合。這個領域結合了技術和管理，職涯發展多元。",
                    "universities": "清大工工、交大工工、成大工工、台科大工管",
                    "career": "製程工程師、生產管理、供應鏈分析師。起薪 45-60k，資深管理職 100-150k。製造業和科技業都需要工業工程人才。",
                    "matchScore": 78
                }
            ],
            
            "careerPath": {
                "shortTerm": "在大學期間，專注於建立紮實的程式設計和數學基礎。參加 ACM 程式競賽、資訊奧林匹亞等活動來提升解題能力。嘗試加入實驗室參與研究專案，或者參加黑客松競賽。建議學習 Python、Java、C++ 等主流語言，並了解資料結構、演算法、資料庫等核心知識。",
                "midTerm": "畢業後進入科技公司或新創公司擔任軟體工程師或數據分析師，累積 3-5 年實務經驗。這個階段要深化專業技能，例如雲端架構、機器學習、系統設計等。同時培養團隊合作和溝通能力，逐步承擔更多技術領導責任。考慮考取相關證照如 AWS、GCP 等。",
                "longTerm": "5-10 年後，可以朝向技術主管、架構師或技術總監發展。如果對創業有興趣，也可以利用累積的技術和產業經驗創立科技公司。另一個選項是轉往管理職，成為產品經理或技術長（CTO）。持續學習新技術，保持競爭力。"
            },
            
            "personalAdvice": {
                "skills": ["Python 和 Java 程式設計", "資料結構與演算法", "資料庫系統（SQL/NoSQL）", "機器學習基礎", "系統設計", "團隊溝通能力"],
                "activities": ["加入程式設計社團或資訊研究社", "參加黑客松（Hackathon）和程式競賽", "貢獻開源專案（GitHub）", "參與學校實驗室研究計畫", "參加 SITCON、COSCUP 等技術研討會"],
                "strengths": "你的邏輯思維和系統化能力是你最大的優勢。善用這些特質，在技術領域深耕，建立自己的專業品牌。記得也要培養軟技能，例如溝通、簡報和團隊合作，這些在職涯發展中同樣重要。你的戰略思維能力讓你特別適合擔任技術領導角色，可以往這個方向發展。"
            }
        }
        """.trimIndent()
    }
}

/**
 * 結果畫面 UI 狀態
 */
sealed class ResultUiState {
    object Loading : ResultUiState()
    object Analyzing : ResultUiState()
    data class Success(
        val mbtiResult: MBTIResult,
        val analysisResult: AnalysisResult
    ) : ResultUiState()
    data class Error(val message: String) : ResultUiState()
}

