package com.youthcareerguide.core.data.repository

import com.youthcareerguide.core.data.firebase.FirebaseUniversityRepository
import com.youthcareerguide.core.data.firebase.model.FirebaseUniversity
import com.youthcareerguide.core.data.firebase.model.toUniversity
import com.youthcareerguide.core.data.model.SortOption
import com.youthcareerguide.core.data.model.University
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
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
    private val firebaseRepo: FirebaseUniversityRepository
) {

    /**
     * 搜尋大學（Firebase 版本）
     * @param query 搜尋關鍵字
     * @param sort 排序選項
     * @param limit 限制數量，預設 1000（顯示所有）
     * @return Result<List<University>>
     */
    suspend fun search(query: String, sort: SortOption, limit: Int = 1000): Result<List<University>> {
        val sortField = sort.toFirebaseSortField()
        val direction = sort.toFirebaseSortDirection()
        
        return firebaseRepo.searchUniversities(
            query = query.trim(),
            sortBy = sortField,
            ascending = direction,
            limit = limit
        ).map { firebaseUniversities ->
            firebaseUniversities.map { it.toUniversity() }
        }
    }

    /**
     * 獲取所有大學（Firebase 版本）
     * @param limit 限制數量，預設 100
     * @return Result<List<University>>
     */
    suspend fun getAll(limit: Int = 100): Result<List<University>> {
        return firebaseRepo.getAllUniversities(limit).map { firebaseUniversities ->
            firebaseUniversities.map { it.toUniversity() }
        }
    }

    /**
     * 即時監聽大學資料（Firebase Flow）
     * @return Flow<List<University>>
     */
    fun observeUniversities(): Flow<List<University>> {
        return firebaseRepo.observeUniversitiesRealtime().map { firebaseUniversities ->
            firebaseUniversities.map { it.toUniversity() }
        }
    }

    /**
     * 根據 ID 獲取大學詳情
     * @param universityId 大學 ID
     * @return Result<University?>
     */
    suspend fun getById(universityId: String): Result<University?> {
        return firebaseRepo.getUniversityById(universityId).map { it?.toUniversity() }
    }

    /**
     * 根據城市篩選大學
     * @param city 城市名稱
     * @return Result<List<University>>
     */
    suspend fun getByCity(city: String): Result<List<University>> {
        return firebaseRepo.getUniversitiesByCity(city).map { firebaseUniversities ->
            firebaseUniversities.map { it.toUniversity() }
        }
    }

    /**
     * 獲取排名前 N 的大學
     * @param limit 限制數量
     * @return Result<List<University>>
     */
    suspend fun getTopUniversities(limit: Int = 10): Result<List<University>> {
        return firebaseRepo.getTopUniversities(limit).map { firebaseUniversities ->
            firebaseUniversities.map { it.toUniversity() }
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
            
            // 旧的排序选项（向后兼容）
            SortOption.RANKING_ASC -> true
            SortOption.RANKING_DESC -> false
            SortOption.EXTERNAL_RANK_ASC -> true
            SortOption.EXTERNAL_RANK_DESC -> false
            SortOption.EXTERNAL_SCORE_DESC -> false
        }
    }
}
