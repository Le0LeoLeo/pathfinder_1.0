package com.youthcareerguide.feature.university

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.youthcareerguide.core.data.service.AdmissionInfoResponse
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 大學 AI 信息本地緩存管理
 * 
 * 使用 SharedPreferences 持久化保存 AI 生成的信息：
 * - 千帆 AI 入學信息
 * - DeepSeek AI 學科優勢分析
 * 
 * 特點：
 * - 應用關閉後不會丟失
 * - 無需每次重新生成 AI 信息
 * - 提供清除緩存功能
 * 
 * @author Youth Career Guide Team
 * @since 2024-10-30
 */
@Singleton
class UniversityAICache @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "university_ai_cache",
        Context.MODE_PRIVATE
    )
    
    private val gson = Gson()
    
    companion object {
        private const val KEY_ADMISSION_INFO_PREFIX = "ai_admission_info_"
        private const val KEY_DEPARTMENT_ADVANTAGES_PREFIX = "ai_department_advantages_"
        private const val KEY_TIMESTAMP_PREFIX = "ai_timestamp_"
        
        // 緩存有效期：7 天（AI 信息變化不頻繁，可以保存更久）
        private const val CACHE_VALIDITY_MS = 7L * 24 * 60 * 60 * 1000  // 7 天
    }
    
    /**
     * 保存千帆 AI 入學信息
     */
    fun saveAdmissionInfo(universityId: String, admissionInfo: AdmissionInfoResponse) {
        val key = KEY_ADMISSION_INFO_PREFIX + universityId
        val json = gson.toJson(admissionInfo)
        prefs.edit().apply {
            putString(key, json)
            putLong(KEY_TIMESTAMP_PREFIX + key, System.currentTimeMillis())
            apply()
        }
        android.util.Log.d("UniversityAICache", "✅ 已保存千帆AI入學信息到本地: $universityId")
    }
    
    /**
     * 保存 DeepSeek AI 學科優勢分析
     */
    fun saveDepartmentAdvantages(universityId: String, advantages: String) {
        val key = KEY_DEPARTMENT_ADVANTAGES_PREFIX + universityId
        prefs.edit().apply {
            putString(key, advantages)
            putLong(KEY_TIMESTAMP_PREFIX + key, System.currentTimeMillis())
            apply()
        }
        android.util.Log.d("UniversityAICache", "✅ 已保存DeepSeek AI學科優勢到本地: $universityId")
    }
    
    /**
     * 獲取千帆 AI 入學信息
     */
    fun getAdmissionInfo(universityId: String): AdmissionInfoResponse? {
        val key = KEY_ADMISSION_INFO_PREFIX + universityId
        
        // 檢查緩存是否過期
        if (!isCacheValid(key)) {
            android.util.Log.d("UniversityAICache", "⏰ 千帆AI入學信息緩存已過期: $universityId")
            clearAdmissionInfo(universityId)
            return null
        }
        
        val json = prefs.getString(key, null) ?: return null
        
        return try {
            val type = object : TypeToken<AdmissionInfoResponse>() {}.type
            val result = gson.fromJson<AdmissionInfoResponse>(json, type)
            android.util.Log.d("UniversityAICache", "✅ 從本地載入千帆AI入學信息: $universityId")
            result
        } catch (e: Exception) {
            android.util.Log.e("UniversityAICache", "❌ 解析千帆AI入學信息失敗: $universityId", e)
            clearAdmissionInfo(universityId)
            null
        }
    }
    
    /**
     * 獲取 DeepSeek AI 學科優勢分析
     */
    fun getDepartmentAdvantages(universityId: String): String? {
        val key = KEY_DEPARTMENT_ADVANTAGES_PREFIX + universityId
        
        // 檢查緩存是否過期
        if (!isCacheValid(key)) {
            android.util.Log.d("UniversityAICache", "⏰ DeepSeek AI學科優勢緩存已過期: $universityId")
            clearDepartmentAdvantages(universityId)
            return null
        }
        
        val result = prefs.getString(key, null)
        if (result != null) {
            android.util.Log.d("UniversityAICache", "✅ 從本地載入DeepSeek AI學科優勢: $universityId")
        }
        return result
    }
    
    /**
     * 檢查緩存是否有效（未過期）
     */
    private fun isCacheValid(key: String): Boolean {
        val timestamp = prefs.getLong(KEY_TIMESTAMP_PREFIX + key, 0)
        if (timestamp == 0L) return false
        
        val age = System.currentTimeMillis() - timestamp
        return age < CACHE_VALIDITY_MS
    }
    
    /**
     * 清除指定大學的千帆 AI 入學信息
     */
    fun clearAdmissionInfo(universityId: String) {
        val key = KEY_ADMISSION_INFO_PREFIX + universityId
        prefs.edit().apply {
            remove(key)
            remove(KEY_TIMESTAMP_PREFIX + key)
            apply()
        }
    }
    
    /**
     * 清除指定大學的 DeepSeek AI 學科優勢分析
     */
    fun clearDepartmentAdvantages(universityId: String) {
        val key = KEY_DEPARTMENT_ADVANTAGES_PREFIX + universityId
        prefs.edit().apply {
            remove(key)
            remove(KEY_TIMESTAMP_PREFIX + key)
            apply()
        }
    }
    
    /**
     * 清除指定大學的所有 AI 信息
     */
    fun clearUniversityAICache(universityId: String) {
        clearAdmissionInfo(universityId)
        clearDepartmentAdvantages(universityId)
        android.util.Log.d("UniversityAICache", "🗑️ 已清除大學所有AI緩存: $universityId")
    }
    
    /**
     * 清除所有 AI 緩存
     */
    fun clearAllCache() {
        prefs.edit().clear().apply()
        android.util.Log.d("UniversityAICache", "🗑️ 已清除所有AI緩存")
    }
    
    /**
     * 獲取緩存大小（KB）
     */
    fun getCacheSize(): Long {
        var totalSize = 0L
        prefs.all.forEach { (key, value) ->
            if (value is String) {
                totalSize += value.length
            }
        }
        return totalSize / 1024  // 轉換為 KB
    }
}

