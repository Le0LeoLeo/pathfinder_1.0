package com.resumebuilder.ai.data.local.dao

import androidx.room.*
import com.resumebuilder.ai.data.local.entity.ChatMessageEntity
import kotlinx.coroutines.flow.Flow

/**
 * 聊天消息数据访问对象
 */
@Dao
interface ChatMessageDao {
    
    @Query("SELECT * FROM chat_messages WHERE resumeId = :resumeId ORDER BY timestamp ASC")
    fun getMessagesByResumeId(resumeId: Long): Flow<List<ChatMessageEntity>>
    
    @Query("SELECT * FROM chat_messages WHERE resumeId IS NULL ORDER BY timestamp ASC")
    fun getGeneralMessages(): Flow<List<ChatMessageEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long
    
    @Query("DELETE FROM chat_messages WHERE resumeId = :resumeId")
    suspend fun deleteMessagesByResumeId(resumeId: Long)
    
    @Query("DELETE FROM chat_messages")
    suspend fun deleteAllMessages()
}

