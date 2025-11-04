package com.example.unidb.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UniversityDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(universities: List<University>)

    @Query("DELETE FROM universities")
    suspend fun clearAll()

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

    @Query("UPDATE universities SET externalRank = :rank, externalScore = :score, rankUpdatedAt = :updatedAt, rankSourcesJson = :sources WHERE name = :name")
    suspend fun updateExternalRanking(name: String, rank: Int?, score: Double?, updatedAt: Long, sources: String?)

    @Query("UPDATE universities SET tuition = :tuition WHERE name = :name")
    suspend fun updateTuition(name: String, tuition: Int)

    @Query("SELECT COUNT(*) FROM universities")
    suspend fun count(): Int
    
    @Query("SELECT * FROM universities")
    suspend fun getAllUniversities(): List<University>
}


