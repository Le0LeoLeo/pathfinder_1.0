package com.youthcareerguide.app.data.cache

import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import com.youthcareerguide.app.data.dao.AICacheDao
import com.youthcareerguide.core.data.service.QianfanAIService
import kotlinx.coroutines.tasks.await
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 大學 AI 資訊兩層緩存管理器
 * 
 * 緩存層級：
 * - L1: Room Database (本地快速緩存)
 * - L2: Firebase Firestore (雲端共享緩存)
 * - L3: AI API (最終數據源)
 */
@Singleton
class UniversityAICacheManager @Inject constructor(
    private val aiCacheDao: AICacheDao,
    private val firestore: FirebaseFirestore,
    private val qianfanService: QianfanAIService,
    private val gson: Gson
) {
    companion object {
        private const val TAG = "AICacheManager"
        private const val FIREBASE_COLLECTION = "universities_ai_cache"
        
        // 緩存過期時間（毫秒）
        private const val ADMISSION_L1_EXPIRE = 7 * 24 * 60 * 60 * 1000L      // 7天
        private const val ADMISSION_L2_EXPIRE = 30 * 24 * 60 * 60 * 1000L     // 30天
        private const val DEPARTMENT_L1_EXPIRE = 30 * 24 * 60 * 60 * 1000L    // 30天
        private const val DEPARTMENT_L2_EXPIRE = 90 * 24 * 60 * 60 * 1000L    // 90天
    }
    
    /**
     * 獲取入學資訊（兩層緩存）
     * 
     * @param universityId 大學ID
     * @param year 年份
     * @return 入學資訊，如果所有層級都失敗則返回 null
     */
    suspend fun getAdmissionInfo(
        universityId: String,
        year: Int = 2025
    ): com.youthcareerguide.core.data.service.AdmissionInfoResponse? {
        val cacheKey = "${universityId}_admission_$year"
        
        try {
            // ✅ L1: 檢查本地緩存（Room）
            val localCache = aiCacheDao.getCache(cacheKey)
            if (localCache != null && !localCache.isExpired()) {
                Log.d(TAG, "✅ L1 緩存命中: $cacheKey (剩餘 ${localCache.getRemainingHours()} 小時)")
                return gson.fromJson(
                    localCache.jsonData, 
                    com.youthcareerguide.core.data.service.AdmissionInfoResponse::class.java
                )
            }
            
            Log.d(TAG, "⚠️ L1 緩存未命中或已過期: $cacheKey")
            
            // ✅ L2: 檢查 Firebase 緩存
            val firebaseData = firestore.collection(FIREBASE_COLLECTION)
                .document(cacheKey)
                .get()
                .await()
            
            if (firebaseData.exists()) {
                val expiresAt = firebaseData.getTimestamp("expiresAt")
                val isExpired = expiresAt == null || expiresAt.toDate().time < System.currentTimeMillis()
                
                if (!isExpired) {
                    Log.d(TAG, "✅ L2 緩存命中: $cacheKey")
                    val jsonData = firebaseData.getString("jsonData")
                    
                    if (jsonData != null) {
                        val info = gson.fromJson(
                            jsonData, 
                            com.youthcareerguide.core.data.service.AdmissionInfoResponse::class.java
                        )
                        
                        // 更新 L1 緩存
                        saveToLocalCache(
                            cacheKey = cacheKey,
                            data = info,
                            dataType = "admission",
                            universityId = universityId,
                            expireTime = ADMISSION_L1_EXPIRE
                        )
                        
                        return info
                    }
                }
            }
            
            Log.d(TAG, "⚠️ L2 緩存未命中或已過期: $cacheKey")
            
            // ✅ L3: 調用 AI API 生成
            Log.d(TAG, "⚡ 調用 AI API 生成入學資訊: $cacheKey")
            val result = qianfanService.getAdmissionInfo(universityId, year)
            
            return when (result) {
                is com.youthcareerguide.core.common.Result.Success -> {
                    val generatedInfo = result.data
                    // 保存到 L2 (Firebase)
                    saveToFirebase(
                        cacheKey = cacheKey,
                        data = generatedInfo,
                        dataType = "admission",
                        universityId = universityId,
                        expireTime = ADMISSION_L2_EXPIRE
                    )
                    
                    // 保存到 L1 (Room)
                    saveToLocalCache(
                        cacheKey = cacheKey,
                        data = generatedInfo,
                        dataType = "admission",
                        universityId = universityId,
                        expireTime = ADMISSION_L1_EXPIRE
                    )
                    
                    Log.d(TAG, "✅ AI 資訊已生成並緩存: $cacheKey")
                    generatedInfo
                }
                is com.youthcareerguide.core.common.Result.Error -> {
                    Log.e(TAG, "❌ AI API 生成失敗: ${result.exception.message}")
                    null
                }
                is com.youthcareerguide.core.common.Result.Loading -> {
                    Log.w(TAG, "⚠️ AI API 仍在加載中")
                    null
                }
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "獲取入學資訊失敗: $cacheKey", e)
            return null
        }
    }
    
    /**
     * 獲取學科優勢（兩層緩存）
     * 
     * @param universityId 大學ID
     * @return 學科優勢文本，如果所有層級都失敗則返回 null
     */
    suspend fun getDepartmentAdvantages(
        universityId: String
    ): String? {
        val cacheKey = "${universityId}_department"
        
        try {
            // ✅ L1: 檢查本地緩存
            val localCache = aiCacheDao.getCache(cacheKey)
            if (localCache != null && !localCache.isExpired()) {
                Log.d(TAG, "✅ L1 緩存命中: $cacheKey (剩餘 ${localCache.getRemainingHours()} 小時)")
                return localCache.jsonData
            }
            
            Log.d(TAG, "⚠️ L1 緩存未命中或已過期: $cacheKey")
            
            // ✅ L2: 檢查 Firebase 緩存
            val firebaseData = firestore.collection(FIREBASE_COLLECTION)
                .document(cacheKey)
                .get()
                .await()
            
            if (firebaseData.exists()) {
                val expiresAt = firebaseData.getTimestamp("expiresAt")
                val isExpired = expiresAt == null || expiresAt.toDate().time < System.currentTimeMillis()
                
                if (!isExpired) {
                    Log.d(TAG, "✅ L2 緩存命中: $cacheKey")
                    val data = firebaseData.getString("jsonData")
                    
                    if (data != null) {
                        // 更新 L1 緩存
                        saveToLocalCache(
                            cacheKey = cacheKey,
                            data = data,
                            dataType = "department",
                            universityId = universityId,
                            expireTime = DEPARTMENT_L1_EXPIRE
                        )
                        
                        return data
                    }
                }
            }
            
            Log.d(TAG, "⚠️ L2 緩存未命中或已過期: $cacheKey")
            
            // ✅ L3: 調用 AI API 生成（這裡需要實現 DeepSeek API）
            // 注意：這個方法需要在 UniversityDetailViewModel 中實現
            Log.d(TAG, "⚠️ 學科優勢需要通過 ViewModel 調用 DeepSeek API 生成")
            
            return null
            
        } catch (e: Exception) {
            Log.e(TAG, "獲取學科優勢失敗: $cacheKey", e)
            return null
        }
    }
    
    /**
     * 手動保存學科優勢（從 ViewModel 調用）
     */
    suspend fun saveDepartmentAdvantages(
        universityId: String,
        advantages: String
    ) {
        val cacheKey = "${universityId}_department"
        
        try {
            // 保存到 L2 (Firebase)
            saveToFirebase(
                cacheKey = cacheKey,
                data = advantages,
                dataType = "department",
                universityId = universityId,
                expireTime = DEPARTMENT_L2_EXPIRE
            )
            
            // 保存到 L1 (Room)
            saveToLocalCache(
                cacheKey = cacheKey,
                data = advantages,
                dataType = "department",
                universityId = universityId,
                expireTime = DEPARTMENT_L1_EXPIRE
            )
            
            Log.d(TAG, "✅ 學科優勢已保存到兩層緩存: $cacheKey")
        } catch (e: Exception) {
            Log.e(TAG, "保存學科優勢失敗: $cacheKey", e)
        }
    }
    
    /**
     * 保存到 Firebase (L2 緩存)
     */
    private suspend fun saveToFirebase(
        cacheKey: String,
        data: Any,
        dataType: String,
        universityId: String,
        expireTime: Long
    ) {
        try {
            val jsonData = when (data) {
                is String -> data
                else -> gson.toJson(data)
            }
            
            val cacheData = hashMapOf(
                "universityId" to universityId,
                "dataType" to dataType,
                "jsonData" to jsonData,
                "generatedAt" to Timestamp.now(),
                "expiresAt" to Timestamp(Date(System.currentTimeMillis() + expireTime)),
                "version" to 1
            )
            
            firestore.collection(FIREBASE_COLLECTION)
                .document(cacheKey)
                .set(cacheData)
                .await()
            
            Log.d(TAG, "💾 已保存到 Firebase (L2): $cacheKey")
        } catch (e: Exception) {
            Log.e(TAG, "保存到 Firebase 失敗: $cacheKey", e)
            throw e
        }
    }
    
    /**
     * 保存到本地緩存 (L1 緩存)
     */
    private suspend fun saveToLocalCache(
        cacheKey: String,
        data: Any,
        dataType: String,
        universityId: String,
        expireTime: Long
    ) {
        try {
            val jsonData = when (data) {
                is String -> data
                else -> gson.toJson(data)
            }
            
            val entity = AICacheEntity(
                cacheKey = cacheKey,
                dataType = dataType,
                universityId = universityId,
                jsonData = jsonData,
                generatedAt = System.currentTimeMillis(),
                expiresAt = System.currentTimeMillis() + expireTime,
                version = 1
            )
            
            aiCacheDao.insertCache(entity)
            Log.d(TAG, "💾 已保存到本地緩存 (L1): $cacheKey")
        } catch (e: Exception) {
            Log.e(TAG, "保存到本地緩存失敗: $cacheKey", e)
            throw e
        }
    }
    
    /**
     * 清理過期緩存（定期調用）
     */
    suspend fun cleanupExpiredCaches() {
        try {
            val count = aiCacheDao.deleteExpired()
            Log.d(TAG, "🗑️ 已清理 $count 個過期的本地緩存")
        } catch (e: Exception) {
            Log.e(TAG, "清理過期緩存失敗", e)
        }
    }
    
    /**
     * 清空特定大學的所有緩存（用於強制刷新）
     */
    suspend fun clearUniversityCache(universityId: String) {
        try {
            val count = aiCacheDao.deleteByUniversity(universityId)
            Log.d(TAG, "🗑️ 已清空大學緩存: $universityId ($count 條)")
        } catch (e: Exception) {
            Log.e(TAG, "清空大學緩存失敗: $universityId", e)
        }
    }
}





