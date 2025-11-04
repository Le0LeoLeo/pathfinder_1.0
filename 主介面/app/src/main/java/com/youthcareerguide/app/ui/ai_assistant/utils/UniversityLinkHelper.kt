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
     */
    suspend fun loadUniversityMap(firestore: FirebaseFirestore) {
        if (universityNameToIdMap != null) return  // 已加載
        
        try {
            android.util.Log.d(TAG, "🔄 正在加載大學名稱映射...")
            val snapshot = firestore.collection("universities").get().await()
            val map = mutableMapOf<String, String>()
            
            for (document in snapshot.documents) {
                val docId = document.id
                val isRandomId = docId.all { it.isLetterOrDigit() && it.code < 128 }
                
                if (isRandomId) {
                    val universityName = document.getString("name") ?: continue
                    map[universityName] = docId
                    android.util.Log.d(TAG, "   ✅ 映射: $universityName -> $docId")
                }
            }
            
            universityNameToIdMap = map
            android.util.Log.d(TAG, "✅ 大學名稱映射加載完成，共 ${map.size} 所大學")
        } catch (e: Exception) {
            android.util.Log.e(TAG, "❌ 加載大學名稱映射失敗", e)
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
                
                // 設置顏色（藍色，類似超鏈接）
                spannableString.setSpan(
                    ForegroundColorSpan(Color.parseColor("#1E88E5")),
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
        val nameToIdMap = universityNameToIdMap ?: return false
        return nameToIdMap.keys.any { universityName ->
            text.contains(universityName, ignoreCase = false)
        }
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




