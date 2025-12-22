package com.youthcareerguide.app.ai.chatbot.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<ChatMessage>>
    
    @Insert
    suspend fun insertMessage(message: ChatMessage)
    
    @Delete
    suspend fun deleteMessage(message: ChatMessage)
    
    @Query("DELETE FROM chat_messages")
    suspend fun deleteAllMessages()
    
    @Query("SELECT * FROM chat_messages WHERE content = :content AND isFromUser = 1 ORDER BY timestamp DESC LIMIT 1")
    suspend fun getRecentUserMessage(content: String): ChatMessage?
    
    @Query("SELECT * FROM chat_messages WHERE isFromUser = 0 ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastBotMessage(): ChatMessage?
    
    @Query("SELECT * FROM chat_messages WHERE content = :content AND isFromUser = 0 ORDER BY timestamp DESC LIMIT 1")
    suspend fun getRecentBotMessage(content: String): ChatMessage?
}

