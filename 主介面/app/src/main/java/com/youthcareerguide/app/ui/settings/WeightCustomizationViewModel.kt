package com.youthcareerguide.app.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.youthcareerguide.app.data.model.RecommendationWeights
import com.youthcareerguide.app.data.model.WeightTemplate
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * 權重自訂 ViewModel
 * 管理大學推薦權重的設定和保存
 */
@HiltViewModel
class WeightCustomizationViewModel @Inject constructor(
    application: Application
) : AndroidViewModel(application) {
    
    private val _currentWeights = MutableLiveData<RecommendationWeights>()
    val currentWeights: LiveData<RecommendationWeights> = _currentWeights
    
    private val _templates = MutableLiveData<List<WeightTemplate>>()
    val templates: LiveData<List<WeightTemplate>> = _templates
    
    init {
        loadWeights()
        loadTemplates()
    }
    
    /**
     * 載入當前權重配置
     */
    private fun loadWeights() {
        // 從 SharedPreferences 或數據庫載入
        // 這裡使用預設權重
        _currentWeights.value = RecommendationWeights.getDefault()
    }
    
    /**
     * 載入預設模板
     */
    private fun loadTemplates() {
        val templateList = listOf(
            WeightTemplate(
                id = "default",
                name = "平衡模式",
                description = "各項因素均衡考慮",
                weights = RecommendationWeights.getDefault()
            ),
            WeightTemplate(
                id = "academic",
                name = "學術導向",
                description = "注重學校排名和科研實力",
                weights = RecommendationWeights.getAcademicFocused()
            ),
            WeightTemplate(
                id = "employment",
                name = "就業導向",
                description = "注重就業率和專業匹配",
                weights = RecommendationWeights.getEmploymentFocused()
            ),
            WeightTemplate(
                id = "economy",
                name = "經濟導向",
                description = "注重學費和生活成本",
                weights = RecommendationWeights.getEconomyFocused()
            )
        )
        _templates.value = templateList
    }
    
    /**
     * 更新權重
     */
    fun updateWeights(weights: RecommendationWeights) {
        _currentWeights.value = weights.normalize()
    }
    
    /**
     * 應用模板
     */
    fun applyTemplate(template: WeightTemplate) {
        _currentWeights.value = template.weights
    }
    
    /**
     * 保存權重配置
     */
    fun saveWeights() {
        val weights = _currentWeights.value ?: return
        // 保存到 SharedPreferences 或數據庫
        // 這裡只做日誌記錄
        android.util.Log.d("WeightCustomization", "保存權重: $weights")
    }
    
    /**
     * 重置為預設值
     */
    fun resetToDefault() {
        _currentWeights.value = RecommendationWeights.getDefault()
    }
    
    /**
     * 更新學術權重
     */
    fun updateAcademicWeight(weight: Float) {
        val current = _currentWeights.value ?: return
        _currentWeights.value = current.copy(majorMatchWeight = weight)
    }
    
    /**
     * 更新性格權重
     */
    fun updatePersonalityWeight(weight: Float) {
        val current = _currentWeights.value ?: return
        _currentWeights.value = current.copy(personalityFit = weight)
    }
    
    /**
     * 更新生活條件權重
     */
    fun updateLivingWeight(weight: Float) {
        val current = _currentWeights.value ?: return
        _currentWeights.value = current.copy(locationWeight = weight)
    }
    
    /**
     * 更新經濟因素權重
     */
    fun updateEconomicWeight(weight: Float) {
        val current = _currentWeights.value ?: return
        _currentWeights.value = current.copy(tuitionWeight = weight)
    }
    
    /**
     * 更新文化適應權重
     */
    fun updateCulturalWeight(weight: Float) {
        val current = _currentWeights.value ?: return
        _currentWeights.value = current.copy(researchWeight = weight)
    }
}



