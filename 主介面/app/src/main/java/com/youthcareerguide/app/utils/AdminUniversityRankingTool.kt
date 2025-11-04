package com.youthcareerguide.app.utils

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.core.data.service.UniversityRankingRefreshService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 管理員大學排名刷新工具
 * 
 * 🎯 用途：提供簡單的接口用於管理員手動刷新大學排名
 * 
 * 📝 使用方法：
 * 
 * ## 1. 在 Activity/Fragment 中使用：
 * 
 * ```kotlin
 * @AndroidEntryPoint
 * class AdminActivity : AppCompatActivity() {
 *     private val rankingTool: AdminUniversityRankingTool by viewModels()
 *     
 *     override fun onCreate(savedInstanceState: Bundle?) {
 *         super.onCreate(savedInstanceState)
 *         
 *         // 觀察刷新狀態
 *         lifecycleScope.launch {
 *             rankingTool.refreshState.collect { state ->
 *                 when (state) {
 *                     is RefreshState.Idle -> {
 *                         // 空閒狀態
 *                     }
 *                     is RefreshState.Loading -> {
 *                         // 顯示進度：${state.current}/${state.total} - ${state.currentUniversity}
 *                     }
 *                     is RefreshState.Success -> {
 *                         // 顯示成功：${state.successCount} 成功，${state.failCount} 失敗
 *                     }
 *                     is RefreshState.Error -> {
 *                         // 顯示錯誤：${state.message}
 *                     }
 *                 }
 *             }
 *         }
 *         
 *         // 刷新單個大學
 *         findViewById<Button>(R.id.btnRefreshSingle).setOnClickListener {
 *             rankingTool.refreshSingleUniversity("國立台灣大學")
 *         }
 *         
 *         // 刷新多個大學
 *         findViewById<Button>(R.id.btnRefreshBatch).setOnClickListener {
 *             rankingTool.refreshMultipleUniversities(
 *                 listOf("國立台灣大學", "國立清華大學", "國立交通大學")
 *             )
 *         }
 *         
 *         // 刷新台灣所有大學
 *         findViewById<Button>(R.id.btnRefreshAll).setOnClickListener {
 *             rankingTool.refreshAllTaiwanUniversities()
 *         }
 *     }
 * }
 * ```
 * 
 * ## 2. 使用預設的大學列表：
 * 
 * ```kotlin
 * // 台灣頂尖大學
 * rankingTool.refreshTopUniversities()
 * 
 * // 台灣所有公立大學
 * rankingTool.refreshAllTaiwanUniversities()
 * ```
 * 
 * ⚠️ 注意事項：
 * - 需要配置 qianfan_api_key
 * - 大批量刷新會花費較長時間
 * - 請在管理員權限下使用
 * 
 * @since 2025-10-26
 */
@HiltViewModel
class AdminUniversityRankingTool @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firestore: FirebaseFirestore
) : ViewModel() {
    
    companion object {
        private const val TAG = "AdminRankingTool"
        
        /**
         * 台灣頂尖大學列表（用於快速刷新）
         */
        val TOP_TAIWAN_UNIVERSITIES = listOf(
            "國立台灣大學",
            "國立清華大學",
            "國立陽明交通大學",
            "國立成功大學",
            "國立政治大學",
            "國立台灣科技大學",
            "國立中央大學",
            "國立中山大學",
            "國立中興大學",
            "國立台灣師範大學"
        )
        
        /**
         * 台灣所有公立大學列表
         */
        val ALL_TAIWAN_PUBLIC_UNIVERSITIES = listOf(
            // 頂尖大學
            "國立台灣大學",
            "國立清華大學",
            "國立陽明交通大學",
            "國立成功大學",
            "國立政治大學",
            "國立台灣科技大學",
            
            // 研究型大學
            "國立中央大學",
            "國立中山大學",
            "國立中興大學",
            "國立台灣師範大學",
            "國立台北大學",
            "國立高雄師範大學",
            "國立彰化師範大學",
            
            // 科技大學
            "國立台北科技大學",
            "國立高雄科技大學",
            "國立台南大學",
            "國立嘉義大學",
            "國立宜蘭大學",
            "國立聯合大學",
            "國立虎尾科技大學",
            "國立屏東大學",
            "國立台東大學",
            "國立金門大學",
            "國立澎湖科技大學",
            
            // 藝術與體育
            "國立台灣藝術大學",
            "國立台北藝術大學",
            "國立台灣體育運動大學",
            
            // 海洋與農業
            "國立台灣海洋大學",
            "國立屏東科技大學",
            
            // 其他
            "國立東華大學",
            "國立暨南國際大學",
            "國立台中教育大學",
            "國立台北教育大學",
            "國立新竹教育大學",
            "國立台南藝術大學"
        )
    }
    
    // 刷新服務
    private val refreshService by lazy {
        UniversityRankingRefreshService(context, firestore)
    }
    
    // 刷新狀態
    private val _refreshState = MutableStateFlow<RefreshState>(RefreshState.Idle)
    val refreshState: StateFlow<RefreshState> = _refreshState.asStateFlow()
    
    /**
     * 刷新狀態密封類
     */
    sealed class RefreshState {
        object Idle : RefreshState()
        data class Loading(
            val current: Int,
            val total: Int,
            val currentUniversity: String
        ) : RefreshState()
        data class Success(
            val successCount: Int,
            val failCount: Int,
            val results: List<UniversityRankingRefreshService.RefreshResult>
        ) : RefreshState()
        data class Error(val message: String) : RefreshState()
    }
    
    /**
     * 刷新單個大學
     */
    fun refreshSingleUniversity(universityName: String) {
        Log.d(TAG, "========================================")
        Log.d(TAG, "🔄 管理員工具：刷新單個大學")
        Log.d(TAG, "   大學: $universityName")
        Log.d(TAG, "========================================")
        
        viewModelScope.launch {
            try {
                _refreshState.value = RefreshState.Loading(1, 1, universityName)
                
                val result = refreshService.refreshSingleUniversity(universityName)
                
                if (result.success) {
                    _refreshState.value = RefreshState.Success(1, 0, listOf(result))
                } else {
                    _refreshState.value = RefreshState.Error(
                        result.errorMessage ?: "刷新失敗"
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "刷新失敗: ${e.message}", e)
                _refreshState.value = RefreshState.Error(e.message ?: "未知錯誤")
            }
        }
    }
    
    /**
     * 刷新多個大學
     */
    fun refreshMultipleUniversities(universityNames: List<String>) {
        Log.d(TAG, "========================================")
        Log.d(TAG, "🔄 管理員工具：批量刷新")
        Log.d(TAG, "   數量: ${universityNames.size}")
        Log.d(TAG, "========================================")
        
        viewModelScope.launch {
            try {
                val results = refreshService.refreshUniversityRankings(
                    universityNames = universityNames,
                    onProgress = { current, total, universityName ->
                        _refreshState.value = RefreshState.Loading(current, total, universityName)
                    }
                )
                
                val successCount = results.count { it.success }
                val failCount = results.count { !it.success }
                
                _refreshState.value = RefreshState.Success(successCount, failCount, results)
                
            } catch (e: Exception) {
                Log.e(TAG, "批量刷新失敗: ${e.message}", e)
                _refreshState.value = RefreshState.Error(e.message ?: "未知錯誤")
            }
        }
    }
    
    /**
     * 刷新台灣頂尖大學
     */
    fun refreshTopUniversities() {
        Log.d(TAG, "🎯 刷新台灣頂尖大學")
        refreshMultipleUniversities(TOP_TAIWAN_UNIVERSITIES)
    }
    
    /**
     * 刷新台灣所有公立大學
     */
    fun refreshAllTaiwanUniversities() {
        Log.d(TAG, "🇹🇼 刷新台灣所有公立大學")
        refreshMultipleUniversities(ALL_TAIWAN_PUBLIC_UNIVERSITIES)
    }
    
    /**
     * 重置狀態
     */
    fun resetState() {
        _refreshState.value = RefreshState.Idle
    }
    
    /**
     * 獲取最後刷新結果的摘要
     */
    fun getLastResultSummary(): String? {
        val state = _refreshState.value
        return when (state) {
            is RefreshState.Success -> {
                buildString {
                    appendLine("✅ 刷新完成")
                    appendLine("成功: ${state.successCount}")
                    appendLine("失敗: ${state.failCount}")
                    appendLine()
                    appendLine("詳細結果:")
                    state.results.forEach { result ->
                        if (result.success) {
                            appendLine("✓ ${result.universityName}")
                            result.rankingData?.let { data ->
                                if (data.qs != null) appendLine("  QS: ${data.qs}")
                                if (data.the != null) appendLine("  THE: ${data.the}")
                                if (data.arwu != null) appendLine("  ARWU: ${data.arwu}")
                            }
                        } else {
                            appendLine("✗ ${result.universityName}: ${result.errorMessage}")
                        }
                    }
                }
            }
            is RefreshState.Error -> "❌ 錯誤: ${state.message}"
            else -> null
        }
    }
}

