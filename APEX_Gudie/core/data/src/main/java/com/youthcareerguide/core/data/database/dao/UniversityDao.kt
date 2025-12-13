package com.youthcareerguide.core.data.database.dao

import androidx.room.*
import com.youthcareerguide.core.data.model.University
import kotlinx.coroutines.flow.Flow

/**
 * 大學資料存取物件
 */
@Dao
interface UniversityDao {
    
    // 基本查詢
    @Query("SELECT * FROM universities ORDER BY ranking ASC")
    suspend fun getAllUniversities(): List<University>
    
    @Query("SELECT * FROM universities ORDER BY ranking ASC")
    fun getAllUniversitiesFlow(): Flow<List<University>>
    
    @Query("SELECT * FROM universities WHERE id = :universityId")
    suspend fun getUniversityById(universityId: Int): University?
    
    @Query("SELECT * FROM universities WHERE name LIKE :searchQuery")
    suspend fun searchUniversities(searchQuery: String): List<University>
    
    @Query("SELECT * FROM universities WHERE city = :city ORDER BY ranking ASC")
    suspend fun getUniversitiesByCity(city: String): List<University>
    
    // 新增查詢功能 - 來自大學資料庫
    @Query("SELECT * FROM universities WHERE name LIKE :q ORDER BY name ASC")
    fun searchByNameAsc(q: String): Flow<List<University>>
    
    @Query("SELECT * FROM universities WHERE name LIKE :q ORDER BY name DESC")
    fun searchByNameDesc(q: String): Flow<List<University>>
    
    @Query("SELECT * FROM universities WHERE name LIKE :q ORDER BY (externalRank IS NULL), externalRank ASC, ranking ASC, name ASC")
    fun searchByRankingAsc(q: String): Flow<List<University>>
    
    @Query("SELECT * FROM universities WHERE name LIKE :q ORDER BY (externalRank IS NULL), externalRank DESC, ranking DESC, name ASC")
    fun searchByRankingDesc(q: String): Flow<List<University>>
    
    @Query("SELECT * FROM universities WHERE name LIKE :q ORDER BY tuition ASC, name ASC")
    fun searchByTuitionAsc(q: String): Flow<List<University>>
    
    @Query("SELECT * FROM universities WHERE name LIKE :q ORDER BY tuition DESC, name ASC")
    fun searchByTuitionDesc(q: String): Flow<List<University>>
    
    @Query("SELECT * FROM universities WHERE name LIKE :q ORDER BY (externalRank IS NULL), externalRank ASC, name ASC")
    fun searchByExternalRankAsc(q: String): Flow<List<University>>
    
    @Query("SELECT * FROM universities WHERE name LIKE :q ORDER BY (externalRank IS NULL), externalRank DESC, name ASC")
    fun searchByExternalRankDesc(q: String): Flow<List<University>>
    
    @Query("SELECT * FROM universities WHERE name LIKE :q ORDER BY (externalScore IS NULL), externalScore DESC, name ASC")
    fun searchByExternalScoreDesc(q: String): Flow<List<University>>
    
    @Query("SELECT * FROM universities ORDER BY name ASC")
    fun getAll(): Flow<List<University>>
    
    @Query("SELECT COUNT(*) FROM universities")
    suspend fun count(): Int
    
    // 統計數據查詢
    suspend fun getTotalCount(): Int = count()
    
    @Query("SELECT COUNT(*) FROM universities WHERE ranking <= :topRank")
    suspend fun getTopUniversitiesCount(topRank: Int): Int
    
    @Query("SELECT * FROM universities ORDER BY ranking ASC LIMIT :limit")
    suspend fun getTopUniversities(limit: Int): List<University>
    
    // 更新功能
    @Query("UPDATE universities SET externalRank = :rank, externalScore = :score, rankUpdatedAt = :updatedAt, rankSourcesJson = :sources WHERE name = :name")
    suspend fun updateExternalRanking(name: String, rank: Int?, score: Double?, updatedAt: Long, sources: String?)
    
    @Query("UPDATE universities SET tuition = :tuition WHERE name = :name")
    suspend fun updateTuition(name: String, tuition: Int)
    
    // 更新生成資訊
    @Query("UPDATE universities SET generatedInfo = :info, infoGeneratedAt = :generatedAt WHERE id = :universityId")
    suspend fun updateGeneratedInfo(universityId: Int, info: String, generatedAt: Long)
    
    @Query("UPDATE universities SET generatedInfo = :info, infoGeneratedAt = :generatedAt WHERE name = :name")
    suspend fun updateGeneratedInfoByName(name: String, info: String, generatedAt: Long)
    
    // 更新日數相關資訊
    @Query("UPDATE universities SET foundedYear = :foundedYear, academicYears = :academicYears, semestersPerYear = :semestersPerYear, graduationCredits = :graduationCredits, courseHours = :courseHours, internshipWeeks = :internshipWeeks WHERE id = :universityId")
    suspend fun updateDayInfo(universityId: Int, foundedYear: Int?, academicYears: Int?, semestersPerYear: Int?, graduationCredits: Int?, courseHours: Int?, internshipWeeks: Int?)
    
    @Query("UPDATE universities SET foundedYear = :foundedYear, academicYears = :academicYears, semestersPerYear = :semestersPerYear, graduationCredits = :graduationCredits, courseHours = :courseHours, internshipWeeks = :internshipWeeks WHERE name = :name")
    suspend fun updateDayInfoByName(name: String, foundedYear: Int?, academicYears: Int?, semestersPerYear: Int?, graduationCredits: Int?, courseHours: Int?, internshipWeeks: Int?)
    
    @Query("UPDATE universities SET detailedInfo = :detailedInfo WHERE id = :universityId")
    suspend fun updateDetailedInfo(universityId: Int, detailedInfo: String)
    
    @Query("UPDATE universities SET detailedInfo = :detailedInfo WHERE name = :name")
    suspend fun updateDetailedInfoByName(name: String, detailedInfo: String)
    
    // 查詢日數相關資訊
    @Query("SELECT * FROM universities WHERE foundedYear IS NOT NULL ORDER BY foundedYear ASC")
    suspend fun getUniversitiesWithFoundedYear(): List<University>
    
    @Query("SELECT * FROM universities WHERE academicYears IS NOT NULL ORDER BY academicYears ASC")
    suspend fun getUniversitiesWithAcademicYears(): List<University>
    
    @Query("SELECT * FROM universities WHERE graduationCredits IS NOT NULL ORDER BY graduationCredits ASC")
    suspend fun getUniversitiesWithGraduationCredits(): List<University>
    
    // 插入功能
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUniversity(university: University)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUniversities(universities: List<University>)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(universities: List<University>)
    
    // 刪除功能
    @Query("DELETE FROM universities")
    suspend fun clearAll()
}
