package com.youthcareerguide.core.data.repository

import com.youthcareerguide.core.data.database.dao.ChatMessageDao
import com.youthcareerguide.core.data.database.dao.ChatSessionDao
import com.youthcareerguide.core.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * 💬 聊天記錄 Repository
 * 
 * 提供對聊天會話和訊息的統一數據訪問層
 * 封裝 DAO 操作，提供業務邏輯層使用的 API
 */
class ChatRepository(
    private val sessionDao: ChatSessionDao,
    private val messageDao: ChatMessageDao
) {
    
    // ═══════════════════════════════════════════════════════════════
    // 📂 會話管理
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 獲取所有會話（響應式）
     */
    fun getAllSessionsFlow(): Flow<List<ChatSessionEntity>> = sessionDao.getAllSessionsFlow()
    
    /**
     * 獲取所有會話
     */
    suspend fun getAllSessions(): List<ChatSessionEntity> = withContext(Dispatchers.IO) {
        sessionDao.getAllSessions()
    }
    
    /**
     * 根據助手類型獲取會話（響應式）
     */
    fun getSessionsByTypeFlow(type: AssistantTypeDb): Flow<List<ChatSessionEntity>> = 
        sessionDao.getSessionsByTypeFlow(type)
    
    /**
     * 根據 ID 獲取會話
     */
    suspend fun getSessionById(sessionId: String): ChatSessionEntity? = withContext(Dispatchers.IO) {
        sessionDao.getSessionById(sessionId)
    }
    
    /**
     * 創建新會話
     */
    suspend fun createSession(
        title: String = "新對話",
        assistantType: AssistantTypeDb = AssistantTypeDb.EDUCATION
    ): ChatSessionEntity = withContext(Dispatchers.IO) {
        val session = ChatSessionEntity(
            title = title,
            assistantType = assistantType
        )
        sessionDao.insertSession(session)
        session
    }
    
    /**
     * 更新會話標題
     */
    suspend fun updateSessionTitle(sessionId: String, title: String) = withContext(Dispatchers.IO) {
        sessionDao.updateSessionTitle(sessionId, title)
    }
    
    /**
     * 刪除會話（會自動刪除相關訊息，因為設置了 CASCADE）
     */
    suspend fun deleteSession(sessionId: String) = withContext(Dispatchers.IO) {
        sessionDao.deleteSessionById(sessionId)
    }
    
    /**
     * 獲取最近的會話
     */
    suspend fun getRecentSessions(limit: Int = 10): List<ChatSessionEntity> = withContext(Dispatchers.IO) {
        sessionDao.getRecentSessions(limit)
    }
    
    // ═══════════════════════════════════════════════════════════════
    // 💬 訊息管理
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 獲取會話的所有訊息（響應式）
     */
    fun getMessagesBySessionIdFlow(sessionId: String): Flow<List<ChatMessageEntity>> = 
        messageDao.getMessagesBySessionIdFlow(sessionId)
    
    /**
     * 獲取會話的所有訊息
     */
    suspend fun getMessagesBySessionId(sessionId: String): List<ChatMessageEntity> = withContext(Dispatchers.IO) {
        messageDao.getMessagesBySessionId(sessionId)
    }
    
    /**
     * 保存訊息並更新會話預覽
     */
    suspend fun saveMessage(
        sessionId: String,
        content: String,
        role: MessageRole,
        isError: Boolean = false
    ): ChatMessageEntity = withContext(Dispatchers.IO) {
        val message = ChatMessageEntity(
            sessionId = sessionId,
            content = content,
            role = role,
            isError = isError
        )
        messageDao.insertMessage(message)
        
        // 更新會話的最後訊息預覽
        val preview = if (content.length > 50) content.take(50) + "..." else content
        sessionDao.updateSessionPreview(sessionId, preview)
        
        message
    }
    
    /**
     * 獲取用於 API 請求的歷史訊息
     * 
     * @param sessionId 會話 ID
     * @param limit 最大訊息數量（建議 10-20 條）
     * @return 按時間升序排列的訊息列表
     */
    suspend fun getHistoryForApi(sessionId: String, limit: Int = 10): List<ChatMessageEntity> = 
        withContext(Dispatchers.IO) {
            messageDao.getHistoryForApi(sessionId, limit)
        }
    
    /**
     * 刪除會話的所有訊息
     */
    suspend fun deleteMessagesBySessionId(sessionId: String) = withContext(Dispatchers.IO) {
        messageDao.deleteMessagesBySessionId(sessionId)
    }
    
    // ═══════════════════════════════════════════════════════════════
    // 🔧 輔助方法
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 獲取會話及其所有訊息
     */
    suspend fun getSessionWithMessages(sessionId: String): ChatSessionWithMessages? = withContext(Dispatchers.IO) {
        val session = sessionDao.getSessionById(sessionId) ?: return@withContext null
        val messages = messageDao.getMessagesBySessionId(sessionId)
        ChatSessionWithMessages(session, messages)
    }
    
    /**
     * 根據第一條用戶訊息自動生成會話標題
     * 
     * @param sessionId 會話 ID
     * @param firstMessage 第一條用戶訊息
     */
    suspend fun generateSessionTitle(sessionId: String, firstMessage: String) = withContext(Dispatchers.IO) {
        // 簡單的標題生成：取前 20 個字符
        val title = if (firstMessage.length > 20) {
            firstMessage.take(20) + "..."
        } else {
            firstMessage
        }
        sessionDao.updateSessionTitle(sessionId, title)
    }
    
    /**
     * 清理舊會話（保留最近 N 個）
     */
    suspend fun cleanupOldSessions(keepCount: Int = 50) = withContext(Dispatchers.IO) {
        sessionDao.deleteOldSessions(keepCount)
    }
}

