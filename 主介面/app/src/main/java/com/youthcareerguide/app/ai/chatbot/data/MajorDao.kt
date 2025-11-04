package com.youthcareerguide.app.ai.chatbot.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MajorDao {
    @Query("SELECT * FROM majors")
    fun getAllMajors(): Flow<List<Major>>

    @Query("SELECT * FROM majors WHERE name = :name")
    suspend fun getMajorByName(name: String): Major?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMajor(major: Major)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMajors(majors: List<Major>)

    @Query("DELETE FROM majors")
    suspend fun deleteAllMajors()
}

