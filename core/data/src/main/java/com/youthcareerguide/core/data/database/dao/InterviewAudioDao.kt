package com.youthcareerguide.core.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.youthcareerguide.core.data.model.InterviewAudio
import kotlinx.coroutines.flow.Flow

@Dao
interface InterviewAudioDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(audio: InterviewAudio)

    @Query("SELECT * FROM interview_audio WHERE logId = :logId ORDER BY startedAt ASC")
    fun getAudioByLogIdFlow(logId: String): Flow<List<InterviewAudio>>

    @Query("DELETE FROM interview_audio WHERE logId = :logId")
    suspend fun clearByLogId(logId: String)

    @Query("UPDATE interview_audio SET messageId = :messageId WHERE logId = :logId AND startedAt = :startedAt")
    suspend fun attachMessageIdByStartTime(logId: String, startedAt: Long, messageId: String)
}


