package com.youthcareerguide.core.data.database.dao

import androidx.room.*
import com.youthcareerguide.core.data.model.InterviewSuggestion
import kotlinx.coroutines.flow.Flow

@Dao
interface InterviewSuggestionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(suggestion: InterviewSuggestion)

    @Query("SELECT * FROM interview_suggestions WHERE logId = :logId ORDER BY createdAt ASC")
    fun getSuggestionsByLogIdFlow(logId: String): Flow<List<InterviewSuggestion>>

    @Query("DELETE FROM interview_suggestions WHERE logId = :logId")
    suspend fun clearByLogId(logId: String)
}



