package com.youthcareerguide.core.data.database.dao

import androidx.room.*
import com.youthcareerguide.core.data.model.AssistantTypeDb
import com.youthcareerguide.core.data.model.ChatSessionEntity
import kotlinx.coroutines.flow.Flow

/**
 * 💬 聊天會話 DAO (Data Access Object)
 * 
 * 提供對 chat_sessions 表的所有數據庫操作
 * 支援 Flow 響應式查詢，自動更新 UI
 */
@Dao
interface ChatSessionDao {
    
    // ═══════════════════════════════════════════════════════════════
    // 📖 查詢操作
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 獲取所有會話（按更新時間降序）
     * 返回 Flow 以支援響應式 UI 更新
     */
    @Query("SELECT * FROM chat_sessions ORDER BY updatedAt DESC")
    fun getAllSessionsFlow(): Flow<List<ChatSessionEntity>>
    
    /**
     * 獲取所有會話（一次性查詢）
     */
    @Query("SELECT * FROM chat_sessions ORDER BY updatedAt DESC")
    suspend fun getAllSessions(): List<ChatSessionEntity>
    
    /**
     * 根據助手類型獲取會話
     */
    @Query("SELECT * FROM chat_sessions WHERE assistantType = :type ORDER BY updatedAt DESC")
    fun getSessionsByTypeFlow(type: AssistantTypeDb): Flow<List<ChatSessionEntity>>
    
    /**
     * 根據助手類型獲取會話（一次性查詢）
     */
    @Query("SELECT * FROM chat_sessions WHERE assistantType = :type ORDER BY updatedAt DESC")
    suspend fun getSessionsByType(type: AssistantTypeDb): List<ChatSessionEntity>
    
    /**
     * 根據 ID 獲取單個會話
     */
    @Query("SELECT * FROM chat_sessions WHERE id = :sessionId")
    suspend fun getSessionById(sessionId: String): ChatSessionEntity?
    
    /**
     * 根據 ID 獲取會話（Flow 版本）
     */
    @Query("SELECT * FROM chat_sessions WHERE id = :sessionId")
    fun getSessionByIdFlow(sessionId: String): Flow<ChatSessionEntity?>
    
    /**
     * 搜索會話（按標題模糊匹配）
     */
    @Query("SELECT * FROM chat_sessions WHERE title LIKE '%' || :query || '%' ORDER BY updatedAt DESC")
    suspend fun searchSessions(query: String): List<ChatSessionEntity>
    
    /**
     * 獲取最近的 N 個會話
     */
    @Query("SELECT * FROM chat_sessions ORDER BY updatedAt DESC LIMIT :limit")
    suspend fun getRecentSessions(limit: Int): List<ChatSessionEntity>
    
    /**
     * 獲取會話數量
     */
    @Query("SELECT COUNT(*) FROM chat_sessions")
    suspend fun getSessionCount(): Int
    
    /**
     * 根據類型獲取會話數量
     */
    @Query("SELECT COUNT(*) FROM chat_sessions WHERE assistantType = :type")
    suspend fun getSessionCountByType(type: AssistantTypeDb): Int
    
    // ═══════════════════════════════════════════════════════════════
    // ✏️ 插入/更新操作
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 插入新會話
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ChatSessionEntity)
    
    /**
     * 批量插入會話
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessions(sessions: List<ChatSessionEntity>)
    
    /**
     * 更新會話
     */
    @Update
    suspend fun updateSession(session: ChatSessionEntity)
    
    /**
     * 更新會話標題
     */
    @Query("UPDATE chat_sessions SET title = :title, updatedAt = :updatedAt WHERE id = :sessionId")
    suspend fun updateSessionTitle(sessionId: String, title: String, updatedAt: Long = System.currentTimeMillis())
    
    /**
     * 更新會話的最後訊息預覽和訊息數量
     */
    @Query("""
        UPDATE chat_sessions 
        SET lastMessagePreview = :preview, 
            messageCount = messageCount + 1, 
            updatedAt = :updatedAt 
        WHERE id = :sessionId
    """)
    suspend fun updateSessionPreview(
        sessionId: String, 
        preview: String, 
        updatedAt: Long = System.currentTimeMillis()
    )
    
    // ═══════════════════════════════════════════════════════════════
    // 🗑️ 刪除操作
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 刪除會話
     */
    @Delete
    suspend fun deleteSession(session: ChatSessionEntity)
    
    /**
     * 根據 ID 刪除會話
     */
    @Query("DELETE FROM chat_sessions WHERE id = :sessionId")
    suspend fun deleteSessionById(sessionId: String)
    
    /**
     * 刪除所有會話
     */
    @Query("DELETE FROM chat_sessions")
    suspend fun deleteAllSessions()
    
    /**
     * 刪除指定類型的所有會話
     */
    @Query("DELETE FROM chat_sessions WHERE assistantType = :type")
    suspend fun deleteSessionsByType(type: AssistantTypeDb)
    
    /**
     * 刪除舊會話（保留最近 N 個）
     */
    @Query("""
        DELETE FROM chat_sessions 
        WHERE id NOT IN (
            SELECT id FROM chat_sessions 
            ORDER BY updatedAt DESC 
            LIMIT :keepCount
        )
    """)
    suspend fun deleteOldSessions(keepCount: Int)
}

