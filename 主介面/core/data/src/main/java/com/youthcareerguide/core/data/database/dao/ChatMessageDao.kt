package com.youthcareerguide.core.data.database.dao

import androidx.room.*
import com.youthcareerguide.core.data.model.ChatMessageEntity
import com.youthcareerguide.core.data.model.MessageRole
import kotlinx.coroutines.flow.Flow

/**
 * 💬 聊天訊息 DAO (Data Access Object)
 * 
 * 提供對 chat_messages 表的所有數據庫操作
 * 支援 Flow 響應式查詢，自動更新 UI
 */
@Dao
interface ChatMessageDao {
    
    // ═══════════════════════════════════════════════════════════════
    // 📖 查詢操作
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 根據會話 ID 獲取所有訊息（按時間升序）
     * 返回 Flow 以支援響應式 UI 更新
     */
    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    fun getMessagesBySessionIdFlow(sessionId: String): Flow<List<ChatMessageEntity>>
    
    /**
     * 根據會話 ID 獲取所有訊息（一次性查詢）
     */
    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    suspend fun getMessagesBySessionId(sessionId: String): List<ChatMessageEntity>
    
    /**
     * 獲取會話的最近 N 條訊息（用於 API 上下文）
     * 按時間降序獲取，然後在代碼中反轉
     */
    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentMessages(sessionId: String, limit: Int): List<ChatMessageEntity>
    
    /**
     * 獲取會話的最後一條訊息
     */
    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastMessage(sessionId: String): ChatMessageEntity?
    
    /**
     * 根據 ID 獲取單條訊息
     */
    @Query("SELECT * FROM chat_messages WHERE id = :messageId")
    suspend fun getMessageById(messageId: String): ChatMessageEntity?
    
    /**
     * 獲取會話的訊息數量
     */
    @Query("SELECT COUNT(*) FROM chat_messages WHERE sessionId = :sessionId")
    suspend fun getMessageCount(sessionId: String): Int
    
    /**
     * 搜索訊息內容
     */
    @Query("""
        SELECT * FROM chat_messages 
        WHERE sessionId = :sessionId AND content LIKE '%' || :query || '%' 
        ORDER BY timestamp ASC
    """)
    suspend fun searchMessages(sessionId: String, query: String): List<ChatMessageEntity>
    
    /**
     * 獲取指定角色的訊息
     */
    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId AND role = :role ORDER BY timestamp ASC")
    suspend fun getMessagesByRole(sessionId: String, role: MessageRole): List<ChatMessageEntity>
    
    /**
     * 獲取用戶的所有訊息（跨會話）
     */
    @Query("SELECT * FROM chat_messages WHERE role = :role ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getAllMessagesByRole(role: MessageRole, limit: Int): List<ChatMessageEntity>
    
    // ═══════════════════════════════════════════════════════════════
    // ✏️ 插入/更新操作
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 插入新訊息
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)
    
    /**
     * 批量插入訊息
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<ChatMessageEntity>)
    
    /**
     * 更新訊息
     */
    @Update
    suspend fun updateMessage(message: ChatMessageEntity)
    
    /**
     * 更新訊息內容
     */
    @Query("UPDATE chat_messages SET content = :content WHERE id = :messageId")
    suspend fun updateMessageContent(messageId: String, content: String)
    
    // ═══════════════════════════════════════════════════════════════
    // 🗑️ 刪除操作
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 刪除訊息
     */
    @Delete
    suspend fun deleteMessage(message: ChatMessageEntity)
    
    /**
     * 根據 ID 刪除訊息
     */
    @Query("DELETE FROM chat_messages WHERE id = :messageId")
    suspend fun deleteMessageById(messageId: String)
    
    /**
     * 刪除會話的所有訊息
     */
    @Query("DELETE FROM chat_messages WHERE sessionId = :sessionId")
    suspend fun deleteMessagesBySessionId(sessionId: String)
    
    /**
     * 刪除所有訊息
     */
    @Query("DELETE FROM chat_messages")
    suspend fun deleteAllMessages()
    
    /**
     * 刪除會話中的舊訊息（保留最近 N 條）
     */
    @Query("""
        DELETE FROM chat_messages 
        WHERE sessionId = :sessionId AND id NOT IN (
            SELECT id FROM chat_messages 
            WHERE sessionId = :sessionId 
            ORDER BY timestamp DESC 
            LIMIT :keepCount
        )
    """)
    suspend fun deleteOldMessages(sessionId: String, keepCount: Int)
    
    // ═══════════════════════════════════════════════════════════════
    // 🔧 輔助查詢（用於 API 上下文構建）
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 獲取會話的歷史訊息（用於 API 請求）
     * 返回最近 N 條訊息，按時間升序排列
     * 
     * @param sessionId 會話 ID
     * @param limit 最大訊息數量（建議 10-20 條，避免 Token 超限）
     */
    @Query("""
        SELECT * FROM (
            SELECT * FROM chat_messages 
            WHERE sessionId = :sessionId 
            ORDER BY timestamp DESC 
            LIMIT :limit
        ) ORDER BY timestamp ASC
    """)
    suspend fun getHistoryForApi(sessionId: String, limit: Int): List<ChatMessageEntity>
}

