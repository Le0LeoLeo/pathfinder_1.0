package com.youthcareerguide.core.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * 大学排名本地缓存实体
 */
@Entity(tableName = "ranking_cache")
data class UniversityRankingCacheEntity(
    @PrimaryKey
    val universityName: String,
    
    // 排名数据
    val qsRanking: Int? = null,
    val theRanking: Int? = null,
    val arwuRanking: Int? = null,
    val taiwanRanking: Int? = null,
    
    // 元数据
    val lastUpdated: Long,           // 最后更新时间戳
    val clickCount: Int = 0,         // 用户点击次数（热度）
    val isPriority: Boolean = false  // 是否优先更新
)

/**
 * Room DAO
 */
@Dao
interface UniversityRankingCacheDao {
    
    /**
     * 插入或更新排名
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(ranking: UniversityRankingCacheEntity)
    
    /**
     * 批量插入
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rankings: List<UniversityRankingCacheEntity>)
    
    /**
     * 根据名称查询
     */
    @Query("SELECT * FROM ranking_cache WHERE universityName = :name")
    suspend fun getRanking(name: String): UniversityRankingCacheEntity?
    
    /**
     * 获取所有缓存
     */
    @Query("SELECT * FROM ranking_cache ORDER BY lastUpdated DESC")
    fun getAllRankings(): Flow<List<UniversityRankingCacheEntity>>
    
    /**
     * 获取需要更新的大学（超过N天未更新）
     */
    @Query("""
        SELECT * FROM ranking_cache 
        WHERE lastUpdated < :thresholdTimestamp
        ORDER BY isPriority DESC, clickCount DESC
    """)
    suspend fun getStaleRankings(thresholdTimestamp: Long): List<UniversityRankingCacheEntity>
    
    /**
     * 获取热门大学（按点击次数排序）
     */
    @Query("""
        SELECT * FROM ranking_cache 
        ORDER BY clickCount DESC 
        LIMIT :limit
    """)
    suspend fun getPopularUniversities(limit: Int = 50): List<UniversityRankingCacheEntity>
    
    /**
     * 更新点击次数
     */
    @Query("UPDATE ranking_cache SET clickCount = clickCount + 1 WHERE universityName = :name")
    suspend fun incrementClickCount(name: String)
    
    /**
     * 标记为优先更新
     */
    @Query("UPDATE ranking_cache SET isPriority = :isPriority WHERE universityName = :name")
    suspend fun setPriority(name: String, isPriority: Boolean)
    
    /**
     * 清空所有缓存
     */
    @Query("DELETE FROM ranking_cache")
    suspend fun clearAll()
}

/**
 * Room Database
 */
@Database(
    entities = [UniversityRankingCacheEntity::class],
    version = 1,
    exportSchema = false
)
abstract class UniversityRankingDatabase : RoomDatabase() {
    abstract fun rankingCacheDao(): UniversityRankingCacheDao
}

