package com.youthcareerguide.feature.assessment.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.feature.assessment.data.AssessmentResult
import com.youthcareerguide.feature.assessment.data.MBTIResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

/**
 * MBTI 測評結果 ViewModel
 * 處理結果顯示和 AI 分析
 */
class AssessmentResultViewModel : ViewModel() {
    
    private val _uiState = MutableStateFlow<ResultUiState>(ResultUiState.Initial)
    val uiState: StateFlow<ResultUiState> = _uiState.asStateFlow()
    
    /**
     * 生成 MBTI 分析（使用 DeepSeek API）
     */
    fun generateMBTIAnalysis(mbtiResult: MBTIResult, assessmentResult: AssessmentResult) {
        viewModelScope.launch {
            _uiState.value = ResultUiState.Analyzing
            
            try {
                android.util.Log.d("AssessmentResultViewModel", "開始調用 DeepSeek API 分析 MBTI...")
                
                val analysis = callDeepSeekAPI(mbtiResult)
                
                if (analysis != null) {
                    _uiState.value = ResultUiState.Success(
                        mbtiResult = mbtiResult,
                        analysisResult = analysis
                    )
                    android.util.Log.d("AssessmentResultViewModel", "✅ AI 分析成功")
                } else {
                    _uiState.value = ResultUiState.Error("AI 分析失敗，請重試")
                    android.util.Log.e("AssessmentResultViewModel", "❌ AI 分析失敗")
                }
            } catch (e: Exception) {
                android.util.Log.e("AssessmentResultViewModel", "生成分析失敗", e)
                _uiState.value = ResultUiState.Error("生成分析失敗: ${e.message}")
            }
        }
    }
    
    /**
     * 重試分析
     */
    fun retryAnalysis(mbtiResult: MBTIResult, assessmentResult: AssessmentResult) {
        generateMBTIAnalysis(mbtiResult, assessmentResult)
    }
    
    /**
     * 調用 DeepSeek API 生成 MBTI 分析
     */
    private suspend fun callDeepSeekAPI(mbtiResult: MBTIResult): com.youthcareerguide.feature.assessment.service.AnalysisResult? {
        return withContext(Dispatchers.IO) {
            try {
                val client = OkHttpClient.Builder()
                    .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                    .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .build()
                
                val prompt = """
                    請分析以下 MBTI 測評結果，並提供詳細的性格分析和職業建議（使用繁體中文）：
                    
                    MBTI 類型：${mbtiResult.type}
                    
                    各維度分數：
                    - 外向(E) vs 內向(I)：${mbtiResult.eScore} : ${mbtiResult.iScore}
                    - 感覺(S) vs 直覺(N)：${mbtiResult.sScore} : ${mbtiResult.nScore}
                    - 思考(T) vs 情感(F)：${mbtiResult.tScore} : ${mbtiResult.fScore}
                    - 判斷(J) vs 感知(P)：${mbtiResult.jScore} : ${mbtiResult.pScore}
                    
                    請提供：
                    1. 性格特徵總結（200-300字）
                    2. 優勢與劣勢
                    3. 適合的職業方向（5-8個）
                    4. 學習建議
                    5. 人際關係建議
                    
                    ⚠️ 重要：必須使用繁體中文回答！
                """.trimIndent()
                
                val json = JSONObject().apply {
                    put("model", "deepseek-chat")
                    put("messages", org.json.JSONArray().apply {
                        put(JSONObject().apply {
                            put("role", "user")
                            put("content", prompt)
                        })
                    })
                    put("temperature", 0.7)
                    put("max_tokens", 2000)
                }
                
                val requestBody = json.toString().toRequestBody("application/json".toMediaType())
                val request = Request.Builder()
                    .url("https://api.deepseek.com/v1/chat/completions")
                    .post(requestBody)
                    .addHeader("Authorization", "Bearer sk-ea13fc4a7efe4bb786a3fc0c28bae6ce")
                    .addHeader("Content-Type", "application/json")
                    .build()
                
                val response = client.newCall(request).execute()
                val responseBody = response.body?.string()
                
                if (response.isSuccessful && responseBody != null) {
                    val jsonResponse = JSONObject(responseBody)
                    val choices = jsonResponse.getJSONArray("choices")
                    if (choices.length() > 0) {
                        val choice = choices.getJSONObject(0)
                        val message = choice.getJSONObject("message")
                        val content = message.getString("content")
                        
                        // 將 DeepSeek 返回的文本包裝為 AnalysisResult 對象
                        return@withContext com.youthcareerguide.feature.assessment.service.AnalysisResult(
                            personalityAnalysis = content,
                            recommendedMajors = emptyList(),
                            rawJson = responseBody
                        )
                    }
                }
                
                null
            } catch (e: Exception) {
                android.util.Log.e("AssessmentResultViewModel", "DeepSeek API 調用失敗", e)
                null
            }
        }
    }
}

/**
 * 結果 UI 狀態
 */
sealed class ResultUiState {
    object Initial : ResultUiState()
    object Loading : ResultUiState()
    object Analyzing : ResultUiState()
    data class Success(
        val mbtiResult: MBTIResult,
        val analysisResult: com.youthcareerguide.feature.assessment.service.AnalysisResult
    ) : ResultUiState()
    data class Error(val message: String) : ResultUiState()
}



