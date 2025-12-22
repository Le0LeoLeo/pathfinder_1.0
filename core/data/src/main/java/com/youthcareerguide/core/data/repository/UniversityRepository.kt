package com.youthcareerguide.core.data.repository

import android.content.Context
import com.youthcareerguide.core.data.firebase.FirebaseUniversityRepository
import com.youthcareerguide.core.data.firebase.model.FirebaseUniversity
import com.youthcareerguide.core.data.firebase.model.toUniversity
import com.youthcareerguide.core.common.Result
import com.youthcareerguide.core.data.model.SortOption
import com.youthcareerguide.core.data.model.University
import com.youthcareerguide.core.data.service.UniversityAIRecommendationService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map as flowMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 大學資料庫 Repository（Firebase 版本）
 * 
 * ✨ 新版本：使用 Firebase Firestore 進行雲端資料管理
 * - 即時同步
 * - 離線支援
 * - 多設備訪問
 * 
 * @author Youth Career Guide Team
 * @since 2024-10-25 (遷移至 Firebase)
 */
@Singleton
class UniversityRepository @Inject constructor(
    private val firebaseRepo: FirebaseUniversityRepository,
    private val context: Context,
    private val userRepository: com.youthcareerguide.core.data.repository.UserRepository
) {
    
    // AI推薦服務（懶加載）
    private val aiRecommendationService by lazy {
        UniversityAIRecommendationService(context, userRepository)
    }

    /**
     * 搜尋大學（Firebase 版本）
     * @param query 搜尋關鍵字
     * @param sort 排序選項
     * @param limit 限制數量，預設 1000（顯示所有）
     * @return Result<List<University>>
     */
    suspend fun search(query: String, sort: SortOption, limit: Int = 1000): Result<List<University>> {
        // 如果是AI推薦排序，需要特殊處理
        if (sort == SortOption.AI_RECOMMENDED) {
            return handleAIRecommendationSort(query, limit)
        }
        
        val sortField = sort.toFirebaseSortField()
        val direction = sort.toFirebaseSortDirection()
        
        return when (val result = firebaseRepo.searchUniversities(
            query = query.trim(),
            sortBy = sortField,
            ascending = direction,
            limit = limit
        )) {
            is Result.Success -> Result.success(result.data.map { it.toUniversity() })
            is Result.Error -> Result.failure(result.exception)
            is Result.Loading -> Result.success(emptyList())
        }
    }
    
    /**
     * 處理AI推薦排序
     */
    private suspend fun handleAIRecommendationSort(
        query: String,
        limit: Int
    ): Result<List<University>> {
        return try {
            // 先獲取所有符合條件的大學（使用QS排名排序作為基礎）
            val baseResult = firebaseRepo.searchUniversities(
                query = query.trim(),
                sortBy = "ranking.qs",
                ascending = true,
                limit = limit * 2 // 獲取更多大學供AI篩選
            )
            
            when (baseResult) {
                is Result.Success -> {
                    // 類型擦除後，需要手動檢查數據類型
                    @Suppress("UNCHECKED_CAST")
                    val firebaseUniversities = baseResult.data as? List<FirebaseUniversity> ?: emptyList()
                    val universities = firebaseUniversities.map { it.toUniversity() }
                    
                    // 使用AI進行推薦排序
                    val sorted = aiRecommendationService.sortByAIRecommendation(universities)
                    
                    // 限制結果數量
                    Result.success(sorted.take(limit))
                }
                is Result.Error -> {
                    Result.failure(baseResult.exception)
                }
                is Result.Loading -> {
                    Result.success(emptyList())
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 獲取所有大學（Firebase 版本）
     * @param limit 限制數量，預設 100
     * @return Result<List<University>>
     */
    suspend fun getAll(limit: Int = 100): Result<List<University>> {
        return when (val result = firebaseRepo.getAllUniversities(limit)) {
            is Result.Success -> Result.success(result.data.map { it.toUniversity() })
            is Result.Error -> Result.failure(result.exception)
            is Result.Loading -> Result.success(emptyList())
        }
    }

    /**
     * 即時監聽大學資料（Firebase Flow）
     * @return Flow<List<University>>
     */
    fun observeUniversities(): Flow<List<University>> {
        return firebaseRepo.observeUniversitiesRealtime().flowMap { firebaseUniversities ->
            firebaseUniversities.map { it.toUniversity() }
        }
    }

    /**
     * 根據 ID 獲取大學詳情
     * @param universityId 大學 ID
     * @return Result<University?>
     */
    suspend fun getById(universityId: String): Result<University?> {
        return when (val result = firebaseRepo.getUniversityById(universityId)) {
            is Result.Success -> Result.success(result.data?.toUniversity())
            is Result.Error -> Result.failure(result.exception)
            is Result.Loading -> Result.success(null)
        }
    }

    /**
     * 根據城市篩選大學
     * @param city 城市名稱
     * @return Result<List<University>>
     */
    suspend fun getByCity(city: String): Result<List<University>> {
        return when (val result = firebaseRepo.getUniversitiesByCity(city)) {
            is Result.Success -> Result.success(result.data.map { it.toUniversity() })
            is Result.Error -> Result.failure(result.exception)
            is Result.Loading -> Result.success(emptyList())
        }
    }

    /**
     * 獲取排名前 N 的大學
     * @param limit 限制數量
     * @return Result<List<University>>
     */
    suspend fun getTopUniversities(limit: Int = 10): Result<List<University>> {
        return when (val result = firebaseRepo.getTopUniversities(limit)) {
            is Result.Success -> Result.success(result.data.map { it.toUniversity() })
            is Result.Error -> Result.failure(result.exception)
            is Result.Loading -> Result.success(emptyList())
        }
    }

    // ==================== 私有輔助方法 ====================

    /**
     * 將 SortOption 轉換為 Firebase 排序欄位
     */
    private fun SortOption.toFirebaseSortField(): String {
        return when (this) {
            // 名称排序
            SortOption.NAME_ASC, SortOption.NAME_DESC -> "name"
            
            // QS排名排序
            SortOption.QS_RANKING_ASC, SortOption.QS_RANKING_DESC -> "ranking.qs"
            
            // THE排名排序
            SortOption.THE_RANKING_ASC, SortOption.THE_RANKING_DESC -> "ranking.timesHigherEd"
            
            // ARWU排名排序
            SortOption.ARWU_RANKING_ASC, SortOption.ARWU_RANKING_DESC -> "ranking.arwu"
            
            // 学费排序
            SortOption.TUITION_ASC, SortOption.TUITION_DESC -> "tuition.undergraduate.perYear"
            
            // AI推薦排序（不在此處處理，在search方法中特殊處理）
            SortOption.AI_RECOMMENDED -> "ranking.qs" // 默認使用QS排名作為基礎
            
            // 推荐值排序（不在此處處理，在ViewModel層處理）
            SortOption.RECOMMENDATION_SCORE_ASC, SortOption.RECOMMENDATION_SCORE_DESC -> "ranking.qs" // 默認使用QS排名作為基礎
            
            // 旧的排序选项（向后兼容）
            SortOption.RANKING_ASC, SortOption.RANKING_DESC -> "ranking.qs"
            SortOption.EXTERNAL_RANK_ASC, SortOption.EXTERNAL_RANK_DESC -> "ranking.domestic"
            SortOption.EXTERNAL_SCORE_DESC -> "ranking.timesHigherEd"
        }
    }

    /**
     * 將 SortOption 轉換為 Firebase 排序方向
     */
    private fun SortOption.toFirebaseSortDirection(): Boolean {
        return when (this) {
            // 名称排序
            SortOption.NAME_ASC -> true
            SortOption.NAME_DESC -> false
            
            // QS排名排序（数字小=排名高）
            SortOption.QS_RANKING_ASC -> true
            SortOption.QS_RANKING_DESC -> false
            
            // THE排名排序（数字小=排名高）
            SortOption.THE_RANKING_ASC -> true
            SortOption.THE_RANKING_DESC -> false
            
            // ARWU排名排序（数字小=排名高）
            SortOption.ARWU_RANKING_ASC -> true
            SortOption.ARWU_RANKING_DESC -> false
            
            // 学费排序
            SortOption.TUITION_ASC -> true
            SortOption.TUITION_DESC -> false
            
            // AI推薦排序（不在此處處理）
            SortOption.AI_RECOMMENDED -> true // 默認升序
            
            // 推荐值排序（不在此處處理，在ViewModel層處理）
            SortOption.RECOMMENDATION_SCORE_ASC -> true // 默認升序
            SortOption.RECOMMENDATION_SCORE_DESC -> false // 默認降序
            
            // 旧的排序选项（向后兼容）
            SortOption.RANKING_ASC -> true
            SortOption.RANKING_DESC -> false
            SortOption.EXTERNAL_RANK_ASC -> true
            SortOption.EXTERNAL_RANK_DESC -> false
            SortOption.EXTERNAL_SCORE_DESC -> false
        }
    }
}
