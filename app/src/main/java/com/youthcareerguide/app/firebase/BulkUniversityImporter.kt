package com.youthcareerguide.app.firebase

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.WriteBatch
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.youthcareerguide.core.data.firebase.model.*
import kotlinx.coroutines.tasks.await
import java.io.File

/**
 * 批量大學資料導入工具
 * 
 * 用於從 JSON 文件批量導入大學資料到 Firestore
 * 
 * Firebase 路徑結構：/universities/{大學名稱}
 * 
 * @author Youth Career Guide Team
 * @since 2024-10-25
 */
class BulkUniversityImporter(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val context: Context
) {
    companion object {
        private const val TAG = "BulkUniversityImporter"
        
        // Firebase 實際路徑：/universities/{大學名稱}
        private const val COLLECTION_UNIVERSITIES = "universities"  // 大學集合
        
        private const val BATCH_SIZE = 500 // Firestore 批次寫入限制
    }
    
    /**
     * 獲取大學集合的引用
     * 完整路徑：/universities/
     */
    private val universitiesCollection
        get() = firestore.collection(COLLECTION_UNIVERSITIES)
    
    /**
     * 從 JSON 文件導入大學資料
     * 
     * @param jsonFilePath JSON 文件路徑
     * @param clearExisting 是否先清空現有資料
     * @return 成功導入的大學數量
     */
    suspend fun importFromJsonFile(
        jsonFilePath: String,
        clearExisting: Boolean = true
    ): Result<Int> {
        return try {
            Log.d(TAG, "🚀 開始批量導入大學資料...")
            Log.d(TAG, "📁 讀取文件: $jsonFilePath")
            
            // 1. 讀取 JSON 文件
            val jsonFile = File(jsonFilePath)
            if (!jsonFile.exists()) {
                return Result.failure(Exception("文件不存在: $jsonFilePath"))
            }
            
            val jsonContent = jsonFile.readText()
            Log.d(TAG, "📄 文件大小: ${jsonContent.length} 字元")
            
            // 2. 解析 JSON
            val gson = Gson()
            val listType = object : TypeToken<List<UniversityJson>>() {}.type
            val universities: List<UniversityJson> = gson.fromJson(jsonContent, listType)
            Log.d(TAG, "📊 解析完成，共 ${universities.size} 所大學")
            
            // 3. 清空現有資料（如果需要）
            if (clearExisting) {
                clearAllUniversities()
            }
            
            // 4. 批量導入
            val successCount = batchImportUniversities(universities)
            
            Log.d(TAG, "🎉 批量導入完成: $successCount/${universities.size} 所大學")
            Result.success(successCount)
        } catch (e: Exception) {
            Log.e(TAG, "❌ 批量導入失敗", e)
            Result.failure(e)
        }
    }
    
    /**
     * 清空所有現有大學資料
     */
    private suspend fun clearAllUniversities() {
        try {
            Log.d(TAG, "🗑️ 開始清空現有大學資料...")
            
            val snapshot = universitiesCollection
                .get()
                .await()
            
            if (snapshot.isEmpty) {
                Log.d(TAG, "✅ 沒有現有資料需要清空")
                return
            }
            
            Log.d(TAG, "📦 找到 ${snapshot.size()} 所大學，開始刪除...")
            
            // 批次刪除
            var deletedCount = 0
            val documents = snapshot.documents
            
            for (i in documents.indices step BATCH_SIZE) {
                val batch = firestore.batch()
                val endIndex = minOf(i + BATCH_SIZE, documents.size)
                
                for (j in i until endIndex) {
                    batch.delete(documents[j].reference)
                }
                
                batch.commit().await()
                deletedCount += (endIndex - i)
                Log.d(TAG, "  🗑️ 已刪除 $deletedCount/${documents.size} 所大學")
            }
            
            Log.d(TAG, "✅ 清空完成，共刪除 $deletedCount 所大學")
        } catch (e: Exception) {
            Log.e(TAG, "❌ 清空資料失敗", e)
            throw e
        }
    }
    
    /**
     * 批量導入大學資料
     */
    private suspend fun batchImportUniversities(universities: List<UniversityJson>): Int {
        var successCount = 0
        
        try {
            // 分批處理
            for (i in universities.indices step BATCH_SIZE) {
                val batch = firestore.batch()
                val endIndex = minOf(i + BATCH_SIZE, universities.size)
                
                for (j in i until endIndex) {
                    val university = universities[j]
                    
                    // 生成文檔 ID（使用大學名稱的拼音或簡化版本）
                    val docId = generateDocumentId(university.name, j)
                    
                    // 轉換為 FirebaseUniversity
                    val firebaseUniversity = university.toFirebaseUniversity(docId)
                    
                    // 添加到批次（使用完整路徑：/universities/{id}）
                    val docRef = universitiesCollection.document(docId)
                    batch.set(docRef, firebaseUniversity)
                }
                
                // 提交批次
                batch.commit().await()
                successCount += (endIndex - i)
                
                Log.d(TAG, "  ✅ 已導入 $successCount/${universities.size} 所大學")
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ 批量導入過程中發生錯誤", e)
            throw e
        }
        
        return successCount
    }
    
    /**
     * 生成文檔 ID
     */
    private fun generateDocumentId(name: String, index: Int): String {
        // 移除空格和特殊字符，轉換為小寫
        val cleanName = name
            .replace(Regex("[\\s\\-\\(\\)（）]"), "")
            .lowercase()
        
        // 如果名稱太長，截取前20個字符
        val shortName = if (cleanName.length > 20) {
            cleanName.substring(0, 20)
        } else {
            cleanName
        }
        
        // 添加索引以確保唯一性
        return "${shortName}_${index}"
    }
    
    /**
     * JSON 資料模型（用於解析）
     */
    data class UniversityJson(
        val address: String?,
        val city: String,
        val contact: ContactJson?,
        val district: String?,
        val founded: Int?,
        val images: ImagesJson?,
        val metadata: MetadataJson?,
        val name: String,
        val nameEn: String?,
        val ranking: RankingJson?,
        val statistics: StatisticsJson?,
        val tuition: TuitionJson?,
        val type: String,
        val website: String?,
        // 🆕 允許頂層 url 欄位
        val url: String? = null
    ) {
        /**
         * 轉換為 FirebaseUniversity
         */
        fun toFirebaseUniversity(id: String): FirebaseUniversity {
            return FirebaseUniversity(
                id = id,
                name = this.name,
                nameEn = this.nameEn,
                city = this.city,
                district = this.district,
                address = this.address,
                type = this.type,
                founded = this.founded,
                website = this.website,
                url = this.url,
                ranking = this.ranking?.toRanking(),
                contact = this.contact?.toContact(),
                statistics = this.statistics?.toStatistics(),
                tuition = this.tuition?.toTuition(),
                images = this.images?.toImages(),
                metadata = this.metadata?.toMetadata()
            )
        }
    }
    
    data class ContactJson(
        val email: String?,
        val fax: String?,
        val phone: String?
    ) {
        fun toContact() = Contact(
            phone = this.phone,
            email = this.email,
            fax = this.fax
        )
    }
    
    data class RankingJson(
        val domestic: Int?,
        val lastUpdated: String?,
        val qs: Int?,
        val timesHigherEd: Int?
    ) {
        fun toRanking() = Ranking(
            domestic = this.domestic,
            qs = this.qs,
            timesHigherEd = this.timesHigherEd,
            lastUpdated = this.lastUpdated?.let { dateStr ->
                // 🔧 修復：將 String 轉換為 Date 對象
                try {
                    java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).parse(dateStr)
                } catch (e: Exception) {
                    java.util.Date() // 如果解析失敗，使用當前日期
                }
            }
        )
    }
    
    data class StatisticsJson(
        val totalStudents: Int?,
        val undergraduateStudents: Int?,
        val graduateStudents: Int?,
        val internationalStudents: Int?,
        val facultyCount: Int?
    ) {
        fun toStatistics() = Statistics(
            totalStudents = this.totalStudents,
            undergraduateStudents = this.undergraduateStudents,
            graduateStudents = this.graduateStudents,
            internationalStudents = this.internationalStudents,
            facultyCount = this.facultyCount
        )
    }
    
    data class TuitionJson(
        val undergraduate: TuitionLevelJson?,
        val graduate: TuitionLevelJson?
    ) {
        fun toTuition() = Tuition(
            undergraduate = this.undergraduate?.toTuitionLevel(),
            graduate = this.graduate?.toTuitionLevel()
        )
    }
    
    data class TuitionLevelJson(
        val perSemester: Int,
        val perYear: Int,
        val currency: String
    ) {
        fun toTuitionLevel() = TuitionLevel(
            perSemester = this.perSemester,
            perYear = this.perYear,
            currency = this.currency
        )
    }
    
    data class ImagesJson(
        val logo: String?,
        val campus: List<String>?,
        val thumbnail: String?
    ) {
        fun toImages() = Images(
            logo = this.logo,
            campus = this.campus,
            thumbnail = this.thumbnail
        )
    }
    
    data class MetadataJson(
        val createdAt: String?,
        val updatedAt: String?,
        val version: Int?,
        val verifiedBy: String?,
        val disciplines: List<String>?
    ) {
        fun toMetadata() = Metadata(
            createdAt = this.createdAt,
            updatedAt = this.updatedAt,
            version = this.version ?: 1,
            verifiedBy = this.verifiedBy
        )
    }
}

