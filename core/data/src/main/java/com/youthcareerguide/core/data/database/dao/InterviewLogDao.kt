package com.youthcareerguide.core.data.database.dao

import androidx.room.*
import com.youthcareerguide.core.data.model.InterviewLog
import kotlinx.coroutines.flow.Flow

@Dao
interface InterviewLogDao {
	@Insert(onConflict = OnConflictStrategy.REPLACE)
	suspend fun insert(log: InterviewLog)
	
	@Query("SELECT * FROM interview_logs ORDER BY startedAt DESC")
	fun getAllLogsFlow(): Flow<List<InterviewLog>>
	
	@Query("SELECT * FROM interview_logs WHERE userId = :userId ORDER BY startedAt DESC")
	fun getLogsByUserFlow(userId: String): Flow<List<InterviewLog>>
	
	@Query("DELETE FROM interview_logs WHERE id = :id")
	suspend fun deleteById(id: String)
	
	@Query("DELETE FROM interview_logs")
	suspend fun clearAll()
}





