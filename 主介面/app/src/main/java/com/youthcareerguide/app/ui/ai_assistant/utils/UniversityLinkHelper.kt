package com.youthcareerguide.app.ui.ai_assistant.utils

import android.content.Context
import android.graphics.Color
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.UnderlineSpan
import android.view.View
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * 大學鏈接助手
 * 用於識別 AI 回復中的大學名稱，並將其轉換為可點擊的鏈接
 */
object UniversityLinkHelper {
    
    private const val TAG = "UniversityLinkHelper"
    
    // 緩存的大學名稱和ID映射
    private var universityNameToIdMap: Map<String, String>? = null
    
    /**
     * 從 Firebase 加載大學名稱和ID映射
     * 
     * Firebase 路徑：/universities/{大學名稱}
     * 文檔 ID 就是大學名稱（如：澳門大學、中國傳媒大學）
     */
    suspend fun loadUniversityMap(firestore: FirebaseFirestore) {
        if (universityNameToIdMap != null) {
            android.util.Log.d(TAG, "📦 大學映射表已存在，跳過加載，大小: ${universityNameToIdMap?.size}")
            return  // 已加載
        }
        
        try {
            android.util.Log.d(TAG, "🔄 正在加載大學名稱映射...")
            val snapshot = firestore.collection("universities").get().await()
            android.util.Log.d(TAG, "📄 獲取到 ${snapshot.documents.size} 個大學文檔")
            val map = mutableMapOf<String, String>()
            
            for (document in snapshot.documents) {
                val docId = document.id
                
                // Firebase 路徑：/universities/{大學名稱}
                // 文檔 ID 本身就是大學名稱
                // 同時也檢查 name 欄位作為備用
                val universityName = document.getString("name") ?: docId
                
                // 如果文檔 ID 是中文（大學名稱），直接使用
                val containsChinese = docId.any { it.code > 0x4E00 && it.code < 0x9FFF }
                
                if (containsChinese) {
                    // 文檔 ID 是大學名稱
                    map[docId] = docId
                    android.util.Log.d(TAG, "   ✅ 映射 (ID): $docId")
                } else if (universityName.isNotBlank()) {
                    // 文檔 ID 是隨機 ID，使用 name 欄位
                    map[universityName] = docId
                    android.util.Log.d(TAG, "   ✅ 映射 (name): $universityName -> $docId")
                } else {
                    android.util.Log.w(TAG, "   ⚠️ 跳過無效文檔: $docId")
                }
            }
            
            universityNameToIdMap = map
            android.util.Log.d(TAG, "✅ 大學名稱映射加載完成，共 ${map.size} 所大學")
            android.util.Log.d(TAG, "📋 大學列表: ${map.keys.take(10).joinToString(", ")}...")
        } catch (e: Exception) {
            android.util.Log.e(TAG, "❌ 加載大學名稱映射失敗: ${e.message}", e)
            universityNameToIdMap = emptyMap()
        }
    }
    
    /**
     * 將文本中的大學名稱轉換為可點擊的鏈接
     * 
     * @param text 原始文本
     * @param onUniversityClick 點擊大學的回調 (universityId, universityName) -> Unit
     * @return 包含可點擊大學名稱的 SpannableString
     */
    fun makeUniversityNamesClickable(
        text: String,
        onUniversityClick: (String, String) -> Unit
    ): SpannableString {
        val spannableString = SpannableString(text)
        val nameToIdMap = universityNameToIdMap ?: return spannableString
        
        // 遍歷所有大學名稱，查找並標記
        for ((universityName, universityId) in nameToIdMap) {
            var startIndex = 0
            while (true) {
                val index = text.indexOf(universityName, startIndex)
                if (index == -1) break
                
                val endIndex = index + universityName.length
                
                // 創建可點擊的 Span
                val clickableSpan = object : ClickableSpan() {
                    override fun onClick(widget: View) {
                        android.util.Log.d(TAG, "🎯 用戶點擊大學: $universityName (ID: $universityId)")
                        onUniversityClick(universityId, universityName)
                    }
                    
                    override fun updateDrawState(ds: android.text.TextPaint) {
                        super.updateDrawState(ds)
                        ds.isUnderlineText = true  // 顯示下劃線
                    }
                }
                
                // 應用可點擊 Span
                spannableString.setSpan(
                    clickableSpan,
                    index,
                    endIndex,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                
                // 設置顏色（亮黃色，在深色背景上更明顯）
                spannableString.setSpan(
                    ForegroundColorSpan(Color.parseColor("#FFD54F")),  // 亮黃色
                    index,
                    endIndex,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                
                startIndex = endIndex
            }
        }
        
        return spannableString
    }
    
    /**
     * 檢查文本中是否包含大學名稱
     */
    fun containsUniversityNames(text: String): Boolean {
        val nameToIdMap = universityNameToIdMap
        android.util.Log.d(TAG, "🔍 檢查是否包含大學名稱，映射表大小: ${nameToIdMap?.size ?: 0}")
        if (nameToIdMap == null || nameToIdMap.isEmpty()) {
            android.util.Log.w(TAG, "⚠️ 大學名稱映射表為空或未加載")
            return false
        }
        val found = nameToIdMap.keys.any { universityName ->
            text.contains(universityName, ignoreCase = false)
        }
        android.util.Log.d(TAG, "🔍 檢查結果: $found")
        return found
    }
    
    /**
     * 提取文本中提到的所有大學名稱
     */
    fun extractUniversityNames(text: String): List<String> {
        val nameToIdMap = universityNameToIdMap ?: return emptyList()
        return nameToIdMap.keys.filter { universityName ->
            text.contains(universityName, ignoreCase = false)
        }
    }
    
    /**
     * 根據大學名稱獲取大學ID
     */
    fun getUniversityId(universityName: String): String? {
        return universityNameToIdMap?.get(universityName)
    }
}




