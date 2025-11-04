package com.youthcareerguide.feature.university

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.core.data.firebase.FirebaseUniversityRepository
import com.youthcareerguide.core.data.firebase.model.*
import com.youthcareerguide.core.data.service.QianfanAIService
import com.youthcareerguide.core.data.service.AdmissionInfoResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

/**
 * 大學詳情頁緩存數據
 */
private data class UniversityDetailCache(
    val university: FirebaseUniversity?,
    val departments: List<FirebaseDepartment>,
    val admissions: List<FirebaseAdmission>,
    val facilities: List<FirebaseFacility>,
    val news: List<FirebaseUniversityNews>,
    val aiAdmissionInfo: AdmissionInfoResponse?,  // 千帆AI入學信息
    val aiDepartmentAdvantages: String?,  // DeepSeek AI學科優勢分析
    val timestamp: Long
)

/**
 * 大學詳情頁 ViewModel
 * 
 * 功能：
 * - 載入大學完整資料
 * - 載入學科列表
 * - 載入入學要求
 * - 載入校園設施
 * - 載入大學新聞
 * - 使用千帆AI獲取入學信息
 * - 使用DeepSeek AI分析學科優勢
 * - 緩存機制：緩存有效期5分鐘
 * 
 * @author Youth Career Guide Team
 * @since 2024-10-25
 */
@HiltViewModel
class UniversityDetailViewModel @Inject constructor(
    private val firebaseRepository: FirebaseUniversityRepository,
    private val qianfanService: QianfanAIService,
    private val aiCache: UniversityAICache  // 本地 AI 緩存
) : ViewModel() {
    
    // 緩存配置
    private val CACHE_DURATION_MS = 5 * 60 * 1000L // 5分鐘
    
    // 緩存存儲
    private val cache = mutableMapOf<String, UniversityDetailCache>()
    
    // UI 狀態
    private val _uiState = MutableStateFlow<UniversityDetailUiState>(UniversityDetailUiState.Loading)
    val uiState: StateFlow<UniversityDetailUiState> = _uiState.asStateFlow()
    
    // 大學資料
    private val _university = MutableStateFlow<FirebaseUniversity?>(null)
    val university: StateFlow<FirebaseUniversity?> = _university.asStateFlow()
    
    // 學科列表
    private val _departments = MutableStateFlow<List<FirebaseDepartment>>(emptyList())
    val departments: StateFlow<List<FirebaseDepartment>> = _departments.asStateFlow()
    
    // 入學要求
    private val _admissions = MutableStateFlow<List<FirebaseAdmission>>(emptyList())
    val admissions: StateFlow<List<FirebaseAdmission>> = _admissions.asStateFlow()
    
    // 校園設施
    private val _facilities = MutableStateFlow<List<FirebaseFacility>>(emptyList())
    val facilities: StateFlow<List<FirebaseFacility>> = _facilities.asStateFlow()
    
    // 大學新聞
    private val _news = MutableStateFlow<List<FirebaseUniversityNews>>(emptyList())
    val news: StateFlow<List<FirebaseUniversityNews>> = _news.asStateFlow()
    
    // 錯誤訊息
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    // AI入學信息（千帆AI）
    private val _aiAdmissionInfo = MutableStateFlow<AdmissionInfoResponse?>(null)
    val aiAdmissionInfo: StateFlow<AdmissionInfoResponse?> = _aiAdmissionInfo.asStateFlow()
    
    // AI信息加载状态
    private val _isLoadingAIInfo = MutableStateFlow(false)
    val isLoadingAIInfo: StateFlow<Boolean> = _isLoadingAIInfo.asStateFlow()
    
    // AI學科優勢分析（DeepSeek AI）
    private val _aiDepartmentAdvantages = MutableStateFlow<String?>(null)
    val aiDepartmentAdvantages: StateFlow<String?> = _aiDepartmentAdvantages.asStateFlow()
    
    // AI學科分析加载状态
    private val _isLoadingDepartmentAI = MutableStateFlow(false)
    val isLoadingDepartmentAI: StateFlow<Boolean> = _isLoadingDepartmentAI.asStateFlow()
    
    /**
     * 檢查緩存是否有效
     */
    private fun isCacheValid(universityId: String): Boolean {
        val cachedData = cache[universityId] ?: return false
        val now = System.currentTimeMillis()
        val isValid = (now - cachedData.timestamp) < CACHE_DURATION_MS
        
        if (!isValid) {
            android.util.Log.d("UniversityDetailViewModel", "⏰ 緩存已過期，將重新載入")
        }
        
        return isValid
    }
    
    /**
     * 從緩存載入數據
     */
    private fun loadFromCache(universityId: String) {
        cache[universityId]?.let { cachedData ->
            android.util.Log.d("UniversityDetailViewModel", "✨ 從內存緩存載入數據")
            _university.value = cachedData.university
            _departments.value = cachedData.departments
            _admissions.value = cachedData.admissions
            _facilities.value = cachedData.facilities
            _news.value = cachedData.news
            _aiAdmissionInfo.value = cachedData.aiAdmissionInfo
            _aiDepartmentAdvantages.value = cachedData.aiDepartmentAdvantages
            _uiState.value = UniversityDetailUiState.Success
            _errorMessage.value = null
            
            // 日誌輸出緩存的AI信息狀態
            if (cachedData.aiAdmissionInfo != null) {
                android.util.Log.d("UniversityDetailViewModel", "   ✅ 已載入千帆AI入學信息（來自內存緩存）")
            }
            if (cachedData.aiDepartmentAdvantages != null) {
                android.util.Log.d("UniversityDetailViewModel", "   ✅ 已載入DeepSeek AI學科優勢分析（來自內存緩存）")
            }
        }
        
        // 從本地存儲載入 AI 信息（持久化存儲，應用重啟後也能保留）
        viewModelScope.launch {
            val localAdmissionInfo = aiCache.getAdmissionInfo(universityId)
            val localDepartmentAdvantages = aiCache.getDepartmentAdvantages(universityId)
            
            if (localAdmissionInfo != null && _aiAdmissionInfo.value == null) {
                _aiAdmissionInfo.value = localAdmissionInfo
                android.util.Log.d("UniversityDetailViewModel", "   ✅ 已載入千帆AI入學信息（來自本地存儲）")
            }
            
            if (localDepartmentAdvantages != null && _aiDepartmentAdvantages.value == null) {
                _aiDepartmentAdvantages.value = localDepartmentAdvantages
                android.util.Log.d("UniversityDetailViewModel", "   ✅ 已載入DeepSeek AI學科優勢分析（來自本地存儲）")
            }
        }
    }
    
    /**
     * 保存數據到緩存
     */
    private fun saveToCache(universityId: String) {
        val cacheData = UniversityDetailCache(
            university = _university.value,
            departments = _departments.value,
            admissions = _admissions.value,
            facilities = _facilities.value,
            news = _news.value,
            aiAdmissionInfo = _aiAdmissionInfo.value,
            aiDepartmentAdvantages = _aiDepartmentAdvantages.value,
            timestamp = System.currentTimeMillis()
        )
        cache[universityId] = cacheData
        android.util.Log.d("UniversityDetailViewModel", "💾 數據已保存到內存緩存")
        
        // 保存 AI 信息到本地存儲（持久化）
        // 使用 NonCancellable 確保即使協程被取消，保存操作也能完成
        viewModelScope.launch(kotlinx.coroutines.NonCancellable) {
            try {
                _aiAdmissionInfo.value?.let { info ->
                    aiCache.saveAdmissionInfo(universityId, info)
                    android.util.Log.d("UniversityDetailViewModel", "   ✅ 已保存千帆AI入學信息到本地存儲")
                }
                
                _aiDepartmentAdvantages.value?.let { advantages ->
                    aiCache.saveDepartmentAdvantages(universityId, advantages)
                    android.util.Log.d("UniversityDetailViewModel", "   ✅ 已保存DeepSeek AI學科優勢分析到本地存儲")
                }
            } catch (e: Exception) {
                android.util.Log.e("UniversityDetailViewModel", "❌ 保存到本地存儲失敗: ${e.message}", e)
            }
        }
    }
    
    /**
     * 載入大學完整資料（帶緩存）
     * @param universityId 大學 ID
     * @param forceRefresh 是否強制刷新（忽略緩存）
     */
    fun loadUniversityDetail(universityId: String, forceRefresh: Boolean = false) {
        android.util.Log.d("UniversityDetailViewModel", "========================================")
        android.util.Log.d("UniversityDetailViewModel", "🔍 開始載入大學詳情")
        android.util.Log.d("UniversityDetailViewModel", "   大學 ID: $universityId")
        android.util.Log.d("UniversityDetailViewModel", "   強制刷新: $forceRefresh")
        android.util.Log.d("UniversityDetailViewModel", "========================================")
        
        // 如果不強制刷新且緩存有效，直接使用緩存
        if (!forceRefresh && isCacheValid(universityId)) {
            android.util.Log.d("UniversityDetailViewModel", "🚀 使用緩存數據（快速載入）")
            loadFromCache(universityId)
            return
        }
        
        _uiState.value = UniversityDetailUiState.Loading
        
        viewModelScope.launch {
            try {
                // 1. 載入大學基本資料
                android.util.Log.d("UniversityDetailViewModel", "📥 正在從 Firebase 載入大學基本資料...")
                val universityResult = firebaseRepository.getUniversityById(universityId)
                if (universityResult.isSuccess) {
                    val university = universityResult.getOrNull()
                    _university.value = university
                    android.util.Log.d("UniversityDetailViewModel", "✅ 大學資料載入成功: ${university?.name}")
                } else {
                    val error = universityResult.exceptionOrNull()
                    android.util.Log.e("UniversityDetailViewModel", "❌ 大學資料載入失敗: ${error?.message}", error)
                    throw Exception("無法載入大學資料: ${error?.message}")
                }
                
                // 2. 載入學科列表（並發）
                launch {
                    val departmentsResult = firebaseRepository.getDepartments(universityId)
                    if (departmentsResult.isSuccess) {
                        _departments.value = departmentsResult.getOrNull() ?: emptyList()
                        android.util.Log.d("UniversityDetailViewModel", "✅ 學科列表載入成功: ${_departments.value.size} 個學科")
                    }
                }
                
                // 3. 載入入學要求（並發）
                launch {
                    val admissionsResult = firebaseRepository.getAdmissions(universityId)
                    if (admissionsResult.isSuccess) {
                        _admissions.value = admissionsResult.getOrNull() ?: emptyList()
                        android.util.Log.d("UniversityDetailViewModel", "✅ 入學要求載入成功: ${_admissions.value.size} 筆資料")
                    }
                }
                
                // 4. 載入校園設施（並發）
                launch {
                    val facilitiesResult = firebaseRepository.getFacilities(universityId)
                    if (facilitiesResult.isSuccess) {
                        _facilities.value = facilitiesResult.getOrNull() ?: emptyList()
                        android.util.Log.d("UniversityDetailViewModel", "✅ 校園設施載入成功: ${_facilities.value.size} 個設施")
                    }
                }
                
                // 5. 載入大學新聞（並發）
                launch {
                    val newsResult = firebaseRepository.getNews(universityId, limit = 5)
                    if (newsResult.isSuccess) {
                        _news.value = newsResult.getOrNull() ?: emptyList()
                        android.util.Log.d("UniversityDetailViewModel", "✅ 大學新聞載入成功: ${_news.value.size} 則新聞")
                    }
                }
                
                // 6. 從本地存儲載入 AI 信息（如果有的話）
                android.util.Log.d("UniversityDetailViewModel", "🔍 嘗試從本地存儲載入 AI 信息...")
                val localAdmissionInfo = aiCache.getAdmissionInfo(universityId)
                val localDepartmentAdvantages = aiCache.getDepartmentAdvantages(universityId)
                
                if (localAdmissionInfo != null) {
                    _aiAdmissionInfo.value = localAdmissionInfo
                    android.util.Log.d("UniversityDetailViewModel", "   ✅ 已載入千帆AI入學信息（來自本地存儲）")
                } else {
                    android.util.Log.d("UniversityDetailViewModel", "   ℹ️ 本地存儲中沒有千帆AI入學信息")
                }
                
                if (localDepartmentAdvantages != null) {
                    _aiDepartmentAdvantages.value = localDepartmentAdvantages
                    android.util.Log.d("UniversityDetailViewModel", "   ✅ 已載入DeepSeek AI學科優勢分析（來自本地存儲）")
                } else {
                    android.util.Log.d("UniversityDetailViewModel", "   ℹ️ 本地存儲中沒有DeepSeek AI學科優勢分析")
                }
                
                // 保存到緩存
                saveToCache(universityId)
                
                _uiState.value = UniversityDetailUiState.Success
                _errorMessage.value = null
                
            } catch (e: Exception) {
                _uiState.value = UniversityDetailUiState.Error(e.message ?: "未知錯誤")
                _errorMessage.value = e.message
            }
        }
    }
    
    /**
     * 重新載入資料（強制刷新）
     */
    fun retry(universityId: String) {
        loadUniversityDetail(universityId, forceRefresh = true)
    }
    
    /**
     * 清除特定大學的緩存
     */
    fun clearCache(universityId: String) {
        cache.remove(universityId)
        android.util.Log.d("UniversityDetailViewModel", "🗑️ 已清除大學 $universityId 的緩存")
    }
    
    /**
     * 清除所有緩存
     */
    fun clearAllCache() {
        cache.clear()
        android.util.Log.d("UniversityDetailViewModel", "🗑️ 已清除所有緩存")
    }
    
    /**
     * 清除錯誤訊息
     */
    fun clearError() {
        _errorMessage.value = null
    }
    
    /**
     * 使用千帆AI获取入学信息
     * @param universityId 大学 ID（用於更新緩存）
     * @param universityName 大学名称
     * @param year 年份（可选）
     */
    fun fetchAIAdmissionInfo(universityId: String, universityName: String, year: Int? = null) {
        android.util.Log.d("UniversityDetailViewModel", "🤖 開始使用千帆AI獲取入學信息")
        android.util.Log.d("UniversityDetailViewModel", "   大學 ID: $universityId")
        android.util.Log.d("UniversityDetailViewModel", "   大學名稱: $universityName")
        android.util.Log.d("UniversityDetailViewModel", "   年份: ${year ?: "最新"}")
        
        viewModelScope.launch {
            _isLoadingAIInfo.value = true
            _aiAdmissionInfo.value = null
            
            try {
                val result = qianfanService.getAdmissionInfo(universityName, year ?: 2024)
                
                if (result.isSuccess) {
                    val admissionInfo = result.getOrNull()
                    if (admissionInfo != null) {
                        _aiAdmissionInfo.value = admissionInfo
                        android.util.Log.d("UniversityDetailViewModel", "✅ AI入學信息獲取成功")
                        
                        // 立即保存到本地存儲（在更新緩存之前，確保不會因為協程取消而丟失）
                        try {
                            withContext(NonCancellable) {
                                aiCache.saveAdmissionInfo(universityId, admissionInfo)
                                android.util.Log.d("UniversityDetailViewModel", "   ✅ 已保存千帆AI入學信息到本地存儲")
                            }
                        } catch (saveError: Exception) {
                            android.util.Log.e("UniversityDetailViewModel", "❌ 保存到本地存儲失敗: ${saveError.message}", saveError)
                        }
                        
                        // 更新內存緩存
                        saveToCache(universityId)
                        android.util.Log.d("UniversityDetailViewModel", "💾 已更新緩存（包含AI入學信息）")
                    } else {
                        _errorMessage.value = "AI返回的数据为空"
                        android.util.Log.e("UniversityDetailViewModel", "❌ AI返回的数据为空")
                    }
                } else {
                    val error = result.exceptionOrNull()
                    _errorMessage.value = "获取AI入学信息失败: ${error?.message}"
                    android.util.Log.e("UniversityDetailViewModel", "❌ 获取AI入学信息失败", error)
                }
            } catch (e: Exception) {
                _errorMessage.value = "获取AI入学信息时发生异常: ${e.message}"
                android.util.Log.e("UniversityDetailViewModel", "❌ 获取AI入学信息异常", e)
            } finally {
                _isLoadingAIInfo.value = false
            }
        }
    }
    
    /**
     * 清除AI入学信息
     */
    fun clearAIAdmissionInfo() {
        _aiAdmissionInfo.value = null
    }
    
    /**
     * 使用DeepSeek AI分析大學學科優勢
     * @param universityId 大學 ID（用於更新緩存）
     * @param universityName 大學名稱
     */
    fun fetchDepartmentAdvantages(universityId: String, universityName: String) {
        android.util.Log.d("UniversityDetailViewModel", "🤖 開始使用DeepSeek AI分析學科優勢")
        android.util.Log.d("UniversityDetailViewModel", "   大學 ID: $universityId")
        android.util.Log.d("UniversityDetailViewModel", "   大學名稱: $universityName")
        
        viewModelScope.launch {
            _isLoadingDepartmentAI.value = true
            _aiDepartmentAdvantages.value = null
            
            try {
                // 使用DeepSeek AI分析學科優勢
                val prompt = """
                    請分析 $universityName 的學科優勢和特色，包括：
                    1. 該大學的王牌學科和強勢專業
                    2. 各學科在國內外的排名情況
                    3. 學科的研究方向和特色
                    4. 與業界的合作和就業前景
                    5. 適合報考的學生類型
                    
                    ⚠️ 重要：必須使用繁體中文回答！
                    
                    請以專業、客觀的角度進行分析，並提供具體的數據和例子。
                    字數控制在300-500字之間。
                """.trimIndent()
                
                // 調用DeepSeek API
                val response = callDeepSeekAPI(prompt)
                
                if (response != null && response.isNotBlank()) {
                    _aiDepartmentAdvantages.value = response
                    android.util.Log.d("UniversityDetailViewModel", "✅ DeepSeek AI學科分析完成")
                    
                    // 立即保存到本地存儲（在更新緩存之前，確保不會因為協程取消而丟失）
                    try {
                        withContext(NonCancellable) {
                            aiCache.saveDepartmentAdvantages(universityId, response)
                            android.util.Log.d("UniversityDetailViewModel", "   ✅ 已保存DeepSeek AI學科優勢分析到本地存儲")
                        }
                    } catch (saveError: Exception) {
                        android.util.Log.e("UniversityDetailViewModel", "❌ 保存到本地存儲失敗: ${saveError.message}", saveError)
                    }
                    
                    // 更新內存緩存
                    saveToCache(universityId)
                    android.util.Log.d("UniversityDetailViewModel", "💾 已更新緩存（包含AI學科優勢分析）")
                } else {
                    _errorMessage.value = "DeepSeek AI返回的數據為空"
                    android.util.Log.e("UniversityDetailViewModel", "❌ DeepSeek AI返回的數據為空")
                }
            } catch (e: Exception) {
                _errorMessage.value = "獲取AI學科分析失敗: ${e.message}"
                android.util.Log.e("UniversityDetailViewModel", "❌ 獲取AI學科分析異常", e)
            } finally {
                _isLoadingDepartmentAI.value = false
            }
        }
    }
    
    /**
     * 調用DeepSeek API
     */
    private suspend fun callDeepSeekAPI(prompt: String): String? {
        return withContext(Dispatchers.IO) {
            try {
                android.util.Log.d("UniversityDetailViewModel", "📡 開始調用DeepSeek API...")
                
                // 配置 OkHttpClient，增加超時設置
                val client = okhttp3.OkHttpClient.Builder()
                    .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                    .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                    .build()
                
                val json = org.json.JSONObject().apply {
                    put("model", "deepseek-chat")
                    put("messages", org.json.JSONArray().apply {
                        put(org.json.JSONObject().apply {
                            put("role", "user")
                            put("content", prompt)
                        })
                    })
                    put("temperature", 0.7)
                    put("max_tokens", 1000)
                }
                
                android.util.Log.d("UniversityDetailViewModel", "📤 請求數據: ${json.toString().take(200)}...")
                
                val requestBody = json.toString().toRequestBody("application/json".toMediaType())
                val request = okhttp3.Request.Builder()
                    .url("https://api.deepseek.com/v1/chat/completions")
                    .post(requestBody)
                    .addHeader("Authorization", "Bearer sk-ea13fc4a7efe4bb786a3fc0c28bae6ce")
                    .addHeader("Content-Type", "application/json")
                    .build()
                
                android.util.Log.d("UniversityDetailViewModel", "🚀 發送請求到 DeepSeek API...")
                val response = client.newCall(request).execute()
                val responseBody = response.body?.string()
                
                android.util.Log.d("UniversityDetailViewModel", "📥 響應碼: ${response.code}")
                android.util.Log.d("UniversityDetailViewModel", "📄 響應內容: ${responseBody?.take(200)}...")
                
                if (response.isSuccessful && responseBody != null) {
                    val jsonResponse = org.json.JSONObject(responseBody)
                    
                    // 檢查是否有錯誤
                    if (jsonResponse.has("error")) {
                        val error = jsonResponse.getJSONObject("error")
                        val errorMessage = error.optString("message", "未知錯誤")
                        android.util.Log.e("UniversityDetailViewModel", "❌ DeepSeek API 錯誤: $errorMessage")
                        _errorMessage.value = "DeepSeek API 錯誤: $errorMessage"
                        return@withContext null
                    }
                    
                    val choices = jsonResponse.getJSONArray("choices")
                    if (choices.length() > 0) {
                        val choice = choices.getJSONObject(0)
                        val message = choice.getJSONObject("message")
                        val content = message.getString("content")
                        android.util.Log.d("UniversityDetailViewModel", "✅ DeepSeek API 調用成功，返回內容長度: ${content.length}")
                        return@withContext content
                    } else {
                        android.util.Log.e("UniversityDetailViewModel", "❌ DeepSeek API 返回的 choices 為空")
                        _errorMessage.value = "DeepSeek API 返回的數據格式錯誤"
                    }
                } else {
                    android.util.Log.e("UniversityDetailViewModel", "❌ DeepSeek API 請求失敗: HTTP ${response.code}")
                    android.util.Log.e("UniversityDetailViewModel", "錯誤詳情: $responseBody")
                    _errorMessage.value = "DeepSeek API 請求失敗 (HTTP ${response.code})"
                }
                
                null
            } catch (e: java.net.SocketTimeoutException) {
                android.util.Log.e("UniversityDetailViewModel", "❌ DeepSeek API 調用超時", e)
                _errorMessage.value = "網絡連接超時，請檢查網絡後重試"
                null
            } catch (e: java.net.UnknownHostException) {
                android.util.Log.e("UniversityDetailViewModel", "❌ 無法連接到 DeepSeek API", e)
                _errorMessage.value = "無法連接到服務器，請檢查網絡"
                null
            } catch (e: org.json.JSONException) {
                android.util.Log.e("UniversityDetailViewModel", "❌ JSON 解析失敗", e)
                _errorMessage.value = "數據解析失敗"
                null
            } catch (e: Exception) {
                android.util.Log.e("UniversityDetailViewModel", "❌ DeepSeek API 調用失敗", e)
                _errorMessage.value = "獲取AI分析失敗: ${e.message}"
                null
            }
        }
    }
    
    /**
     * 清除AI學科優勢分析
     */
    fun clearDepartmentAdvantages() {
        _aiDepartmentAdvantages.value = null
    }
}

/**
 * 大學詳情 UI 狀態
 */
sealed class UniversityDetailUiState {
    object Loading : UniversityDetailUiState()
    object Success : UniversityDetailUiState()
    data class Error(val message: String) : UniversityDetailUiState()
}

