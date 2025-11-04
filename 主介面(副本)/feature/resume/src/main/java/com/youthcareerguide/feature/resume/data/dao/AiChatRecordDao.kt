package com.youthcareerguide.feature.resume.data.dao

import androidx.room.*
import com.youthcareerguide.feature.resume.data.entity.AiChatRecordEntity
import kotlinx.coroutines.flow.Flow

/**
 * AI 聊天記錄數據訪問對象
 */
@Dao
interface AiChatRecordDao {
    
    @Query("SELECT * FROM ai_chat_records WHERE resumeId = :resumeId ORDER BY timestamp ASC")
    fun getChatRecordsByResumeId(resumeId: String): Flow<List<AiChatRecordEntity>>
    
    @Query("SELECT * FROM ai_chat_records ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentChatRecords(limit: Int = 50): Flow<List<AiChatRecordEntity>>
    
    @Query("SELECT * FROM ai_chat_records WHERE id = :id")
    suspend fun getChatRecordById(id: String): AiChatRecordEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatRecord(record: AiChatRecordEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatRecords(records: List<AiChatRecordEntity>)
    
    @Update
    suspend fun updateChatRecord(record: AiChatRecordEntity)
    
    @Delete
    suspend fun deleteChatRecord(record: AiChatRecordEntity)
    
    @Query("DELETE FROM ai_chat_records WHERE resumeId = :resumeId")
    suspend fun deleteChatRecordsByResumeId(resumeId: String)
    
    @Query("UPDATE ai_chat_records SET isProcessed = :isProcessed WHERE id = :id")
    suspend fun updateProcessedStatus(id: String, isProcessed: Boolean)
}
