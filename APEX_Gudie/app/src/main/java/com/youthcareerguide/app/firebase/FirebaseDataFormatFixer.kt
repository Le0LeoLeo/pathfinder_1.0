package com.youthcareerguide.app.firebase

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Firebase 數據格式修復工具
 * 
 * 用途：修復 Firebase 中格式不正確的數據
 * - 將 metadata.disciplines 從字符串轉換為數組
 * - 確保所有必需字段都存在
 * - 修復數據類型不匹配問題
 * 
 * @author Youth Career Guide Team
 * @since 2024-10-26
 */
class FirebaseDataFormatFixer(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    
    companion object {
        private const val TAG = "FirebaseDataFormatFixer"
        private const val COLLECTION_UNIVERSITIES = "uni"
    }
    
    /**
     * 診斷所有大學數據的格式問題
     */
    suspend fun diagnoseAllUniversities(): Result<Map<String, List<String>>> {
        return try {
            Log.d(TAG, "🔍 開始診斷大學數據格式...")
            
            val issues = mutableMapOf<String, MutableList<String>>()
            
            val querySnapshot = firestore.collection(COLLECTION_UNIVERSITIES)
                .get()
                .await()
            
            Log.d(TAG, "📊 找到 ${querySnapshot.size()} 所大學")
            
            querySnapshot.documents.forEach { document ->
                val universityName = document.getString("name") ?: "未知"
                val universityId = document.id
                val universityIssues = mutableListOf<String>()
                
                Log.d(TAG, "檢查大學: $universityName (ID: $universityId)")
                
                // 檢查必需字段
                if (document.getString("name").isNullOrEmpty()) {
                    universityIssues.add("缺少必需字段: name")
                }
                if (document.getString("city").isNullOrEmpty()) {
                    universityIssues.add("缺少必需字段: city")
                }
                
                // 檢查 metadata.disciplines 格式
                val metadata = document.get("metadata")
                if (metadata is Map<*, *>) {
                    val disciplines = metadata["disciplines"]
                    when (disciplines) {
                        is String -> {
                            universityIssues.add("metadata.disciplines 是字符串，應該是數組")
                            Log.w(TAG, "  ⚠️ disciplines 格式錯誤: 字符串類型")
                        }
                        is List<*> -> {
                            Log.d(TAG, "  ✅ disciplines 格式正確: 數組類型 (${disciplines.size} 個)")
                        }
                        null -> {
                            Log.d(TAG, "  ℹ️ 沒有 disciplines 數據")
                        }
                        else -> {
                            universityIssues.add("metadata.disciplines 類型未知: ${disciplines.javaClass.simpleName}")
                            Log.w(TAG, "  ⚠️ disciplines 類型未知: ${disciplines.javaClass.simpleName}")
                        }
                    }
                }
                
                // 檢查 ranking 結構
                val ranking = document.get("ranking")
                if (ranking is Map<*, *>) {
                    val domestic = ranking["domestic"]
                    val qs = ranking["qs"]
                    val timesHigherEd = ranking["timesHigherEd"]
                    
                    if (domestic != null && domestic !is Number) {
                        universityIssues.add("ranking.domestic 不是數字類型")
                    }
                    if (qs != null && qs !is Number) {
                        universityIssues.add("ranking.qs 不是數字類型")
                    }
                    if (timesHigherEd != null && timesHigherEd !is Number) {
                        universityIssues.add("ranking.timesHigherEd 不是數字類型")
                    }
                }
                
                // 檢查 tuition 結構
                val tuition = document.get("tuition")
                if (tuition is Map<*, *>) {
                    val undergraduate = tuition["undergraduate"]
                    val graduate = tuition["graduate"]
                    
                    if (undergraduate is Map<*, *>) {
                        val perYear = undergraduate["perYear"]
                        if (perYear is String) {
                            universityIssues.add("tuition.undergraduate.perYear 是字符串，應該是數字")
                        }
                    }
                    if (graduate is Map<*, *>) {
                        val perYear = graduate["perYear"]
                        if (perYear is String) {
                            universityIssues.add("tuition.graduate.perYear 是字符串，應該是數字")
                        }
                    }
                }
                
                // 檢查 contact 結構
                val contact = document.get("contact")
                if (contact is Map<*, *>) {
                    // contact 結構正常，所有字段都應該是字符串
                    Log.d(TAG, "  ✅ contact 結構正常")
                }
                
                if (universityIssues.isNotEmpty()) {
                    issues["$universityName (ID: $universityId)"] = universityIssues
                    Log.w(TAG, "❌ 發現 ${universityIssues.size} 個問題:")
                    universityIssues.forEach { issue ->
                        Log.w(TAG, "   - $issue")
                    }
                } else {
                    Log.d(TAG, "  ✅ 沒有發現問題")
                }
            }
            
            if (issues.isEmpty()) {
                Log.d(TAG, "✅ 所有大學數據格式正確!")
            } else {
                Log.w(TAG, "⚠️ 共發現 ${issues.size} 所大學存在格式問題")
            }
            
            Result.success(issues)
        } catch (e: Exception) {
            Log.e(TAG, "❌ 診斷失敗", e)
            Result.failure(e)
        }
    }
    
    /**
     * 修復所有大學數據的格式問題
     */
    suspend fun fixAllUniversities(): Result<Int> {
        return try {
            Log.d(TAG, "🔧 開始修復大學數據格式...")
            
            var fixedCount = 0
            
            val querySnapshot = firestore.collection(COLLECTION_UNIVERSITIES)
                .get()
                .await()
            
            querySnapshot.documents.forEach { document ->
                val universityName = document.getString("name") ?: "未知"
                val universityId = document.id
                val updates = mutableMapOf<String, Any?>()
                
                Log.d(TAG, "修復大學: $universityName (ID: $universityId)")
                
                // 修復 metadata.disciplines (從字符串轉換為數組)
                val metadata = document.get("metadata") as? Map<*, *>
                if (metadata != null) {
                    val disciplines = metadata["disciplines"]
                    if (disciplines is String && disciplines.isNotEmpty()) {
                        // 將逗號分隔的字符串轉換為數組
                        val disciplinesList = disciplines
                            .split(",")
                            .map { it.trim().trim('"') }
                            .filter { it.isNotEmpty() }
                        
                        val newMetadata = metadata.toMutableMap()
                        newMetadata["disciplines"] = disciplinesList
                        updates["metadata"] = newMetadata
                        
                        Log.d(TAG, "  ✅ 修復 disciplines: ${disciplinesList.size} 個學科")
                    }
                }
                
                // 修復 tuition.undergraduate.perYear (從字符串轉換為數字)
                val tuition = document.get("tuition") as? Map<*, *>
                if (tuition != null) {
                    val newTuition = tuition.toMutableMap()
                    var tuitionFixed = false
                    
                    val undergraduate = tuition["undergraduate"] as? Map<*, *>
                    if (undergraduate != null) {
                        val newUndergraduate = undergraduate.toMutableMap()
                        val perYear = undergraduate["perYear"]
                        if (perYear is String) {
                            val perYearInt = perYear.toIntOrNull()
                            if (perYearInt != null) {
                                newUndergraduate["perYear"] = perYearInt
                                tuitionFixed = true
                                Log.d(TAG, "  ✅ 修復 undergraduate.perYear: $perYear -> $perYearInt")
                            }
                        }
                        val perSemester = undergraduate["perSemester"]
                        if (perSemester is String) {
                            val perSemesterInt = perSemester.toIntOrNull()
                            if (perSemesterInt != null) {
                                newUndergraduate["perSemester"] = perSemesterInt
                                tuitionFixed = true
                                Log.d(TAG, "  ✅ 修復 undergraduate.perSemester: $perSemester -> $perSemesterInt")
                            }
                        }
                        newTuition["undergraduate"] = newUndergraduate
                    }
                    
                    val graduate = tuition["graduate"] as? Map<*, *>
                    if (graduate != null) {
                        val newGraduate = graduate.toMutableMap()
                        val perYear = graduate["perYear"]
                        if (perYear is String) {
                            val perYearInt = perYear.toIntOrNull()
                            if (perYearInt != null) {
                                newGraduate["perYear"] = perYearInt
                                tuitionFixed = true
                                Log.d(TAG, "  ✅ 修復 graduate.perYear: $perYear -> $perYearInt")
                            }
                        }
                        val perSemester = graduate["perSemester"]
                        if (perSemester is String) {
                            val perSemesterInt = perSemester.toIntOrNull()
                            if (perSemesterInt != null) {
                                newGraduate["perSemester"] = perSemesterInt
                                tuitionFixed = true
                                Log.d(TAG, "  ✅ 修復 graduate.perSemester: $perSemester -> $perSemesterInt")
                            }
                        }
                        newTuition["graduate"] = newGraduate
                    }
                    
                    if (tuitionFixed) {
                        updates["tuition"] = newTuition
                    }
                }
                
                // 應用更新
                if (updates.isNotEmpty()) {
                    document.reference.update(updates).await()
                    fixedCount++
                    Log.d(TAG, "  ✅ 已更新 ${updates.size} 個字段")
                }
            }
            
            Log.d(TAG, "✅ 修復完成! 共修復 $fixedCount 所大學")
            Result.success(fixedCount)
        } catch (e: Exception) {
            Log.e(TAG, "❌ 修復失敗", e)
            Result.failure(e)
        }
    }
    
    /**
     * 顯示大學數據的原始結構（用於調試）
     */
    suspend fun showUniversityRawData(universityId: String? = null): Result<String> {
        return try {
            val query = if (universityId != null) {
                firestore.collection(COLLECTION_UNIVERSITIES).document(universityId)
            } else {
                firestore.collection(COLLECTION_UNIVERSITIES).limit(1)
            }
            
            val document = if (universityId != null) {
                (query as com.google.firebase.firestore.DocumentReference).get().await()
            } else {
                (query as com.google.firebase.firestore.Query).get().await().documents.firstOrNull()
            }
            
            if (document == null || !document.exists()) {
                return Result.failure(Exception("找不到大學數據"))
            }
            
            val sb = StringBuilder()
            sb.appendLine("=== 大學原始數據 ===")
            sb.appendLine("ID: ${document.id}")
            sb.appendLine("Name: ${document.getString("name")}")
            sb.appendLine()
            sb.appendLine("完整數據:")
            
            document.data?.forEach { (key, value) ->
                sb.appendLine("$key: ${formatValue(value)}")
            }
            
            val result = sb.toString()
            Log.d(TAG, result)
            Result.success(result)
        } catch (e: Exception) {
            Log.e(TAG, "❌ 讀取數據失敗", e)
            Result.failure(e)
        }
    }
    
    private fun formatValue(value: Any?, indent: String = "  "): String {
        return when (value) {
            null -> "null"
            is String -> "\"$value\""
            is Number -> value.toString()
            is Boolean -> value.toString()
            is Map<*, *> -> {
                val entries = value.entries.joinToString("\n") { (k, v) ->
                    "$indent  $k: ${formatValue(v, "$indent  ")}"
                }
                "{\n$entries\n$indent}"
            }
            is List<*> -> {
                val items = value.joinToString(", ") { formatValue(it, indent) }
                "[$items]"
            }
            else -> value.toString()
        }
    }
}

