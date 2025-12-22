package com.youthcareerguide.core.data.database.dao

import androidx.room.*
import com.youthcareerguide.core.data.model.InterviewMessage
import kotlinx.coroutines.flow.Flow

@Dao
interface InterviewMessageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: InterviewMessage)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<InterviewMessage>)

    @Query("SELECT * FROM interview_messages WHERE logId = :logId ORDER BY timestamp ASC")
    fun getMessagesByLogIdFlow(logId: String): Flow<List<InterviewMessage>>

    @Query("DELETE FROM interview_messages WHERE logId = :logId")
    suspend fun clearByLogId(logId: String)
}



