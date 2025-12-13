package com.youthcareerguide.app.ai.chatbot.service

import android.util.Log
import com.youthcareerguide.app.ai.chatbot.data.model.Message
import com.youthcareerguide.core.data.model.ChatMessageEntity
import com.youthcareerguide.core.data.model.MessageRole
import org.json.JSONArray
import org.json.JSONObject

/**
 * 💬 聊天歷史上下文構建器
 * 
 * 負責將數據庫中的歷史訊息轉換為 API 請求格式
 * 支援 Token 限制控制和智能截斷
 */
object ChatHistoryContextBuilder {
    
    private const val TAG = "ChatHistoryContextBuilder"
    
    /**
     * 預估每個中文字符的 Token 數量
     * 中文通常 1 字 ≈ 1.5-2 Token
     */
    private const val CHARS_PER_TOKEN = 1.5
    
    /**
     * 默認最大歷史訊息數量
     */
    const val DEFAULT_MAX_HISTORY = 10
    
    /**
     * 默認最大 Token 數量（用於歷史上下文）
     */
    const val DEFAULT_MAX_TOKENS = 2000
    
    // ═══════════════════════════════════════════════════════════════
    // 🔧 核心構建方法
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 將歷史訊息轉換為 API Message 列表
     * 
     * @param history 數據庫中的歷史訊息列表（按時間升序）
     * @param systemPrompt 系統提示詞
     * @param currentMessage 當前用戶訊息
     * @param maxHistory 最大歷史訊息數量
     * @param maxTokens 最大 Token 數量
     * @return 用於 API 請求的 Message 列表
     */
    fun buildApiMessages(
        history: List<ChatMessageEntity>,
        systemPrompt: String,
        currentMessage: String,
        maxHistory: Int = DEFAULT_MAX_HISTORY,
        maxTokens: Int = DEFAULT_MAX_TOKENS
    ): List<Message> {
        val messages = mutableListOf<Message>()
        
        // 1. 添加系統提示詞
        messages.add(Message(role = "system", content = systemPrompt))
        
        // 2. 添加歷史訊息（智能截斷）
        val truncatedHistory = truncateHistory(history, maxHistory, maxTokens)
        truncatedHistory.forEach { entity ->
            val role = MessageRole.toApiRole(entity.role)
            // 只添加用戶和助手的訊息，跳過系統訊息和錯誤訊息
            if (entity.role != MessageRole.SYSTEM && !entity.isError) {
                messages.add(Message(role = role, content = entity.content))
            }
        }
        
        // 3. 添加當前用戶訊息
        messages.add(Message(role = "user", content = currentMessage))
        
        Log.d(TAG, "📦 構建 API 請求：系統提示 + ${truncatedHistory.size} 條歷史 + 當前訊息")
        
        return messages
    }
    
    /**
     * 將歷史訊息轉換為 JSONArray（用於直接構建請求）
     * 
     * @param history 數據庫中的歷史訊息列表
     * @param systemPrompt 系統提示詞
     * @param currentMessage 當前用戶訊息
     * @param maxHistory 最大歷史訊息數量
     * @return JSONArray 格式的訊息列表
     */
    fun buildApiMessagesJson(
        history: List<ChatMessageEntity>,
        systemPrompt: String,
        currentMessage: String,
        maxHistory: Int = DEFAULT_MAX_HISTORY
    ): JSONArray {
        val messagesArray = JSONArray()
        
        // 1. 添加系統提示詞
        messagesArray.put(JSONObject().apply {
            put("role", "system")
            put("content", systemPrompt)
        })
        
        // 2. 添加歷史訊息
        val truncatedHistory = truncateHistory(history, maxHistory, DEFAULT_MAX_TOKENS)
        truncatedHistory.forEach { entity ->
            if (entity.role != MessageRole.SYSTEM && !entity.isError) {
                messagesArray.put(JSONObject().apply {
                    put("role", MessageRole.toApiRole(entity.role))
                    put("content", entity.content)
                })
            }
        }
        
        // 3. 添加當前用戶訊息
        messagesArray.put(JSONObject().apply {
            put("role", "user")
            put("content", currentMessage)
        })
        
        return messagesArray
    }
    
    // ═══════════════════════════════════════════════════════════════
    // 🔧 輔助方法
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 智能截斷歷史訊息
     * 
     * 策略：
     * 1. 首先按數量限制
     * 2. 然後按 Token 數量限制
     * 3. 保持對話的完整性（成對保留 user-assistant）
     */
    private fun truncateHistory(
        history: List<ChatMessageEntity>,
        maxHistory: Int,
        maxTokens: Int
    ): List<ChatMessageEntity> {
        if (history.isEmpty()) return emptyList()
        
        // 1. 按數量限制（取最近的 N 條）
        var truncated = if (history.size > maxHistory) {
            history.takeLast(maxHistory)
        } else {
            history
        }
        
        // 2. 按 Token 數量限制
        var totalTokens = 0
        val result = mutableListOf<ChatMessageEntity>()
        
        // 從最新的訊息開始計算
        for (message in truncated.reversed()) {
            val messageTokens = estimateTokens(message.content)
            if (totalTokens + messageTokens > maxTokens) {
                break
            }
            totalTokens += messageTokens
            result.add(0, message)  // 添加到開頭以保持順序
        }
        
        // 3. 確保對話完整性（如果第一條是 assistant，則移除）
        if (result.isNotEmpty() && result.first().role == MessageRole.ASSISTANT) {
            result.removeAt(0)
        }
        
        Log.d(TAG, "📊 歷史截斷：${history.size} → ${result.size} 條，預估 Token: $totalTokens")
        
        return result
    }
    
    /**
     * 預估訊息的 Token 數量
     */
    private fun estimateTokens(content: String): Int {
        // 簡單估算：中文字符 * 1.5，英文單詞 * 1
        val chineseCount = content.count { it.code > 127 }
        val englishCount = content.length - chineseCount
        return ((chineseCount * CHARS_PER_TOKEN) + (englishCount * 0.25)).toInt()
    }
    
    /**
     * 格式化歷史訊息為可讀文本（用於調試）
     */
    fun formatHistoryForDebug(history: List<ChatMessageEntity>): String {
        return history.joinToString("\n") { message ->
            val roleLabel = when (message.role) {
                MessageRole.USER -> "👤 用戶"
                MessageRole.ASSISTANT -> "🤖 助手"
                MessageRole.SYSTEM -> "⚙️ 系統"
            }
            "$roleLabel: ${message.content.take(50)}..."
        }
    }
    
    /**
     * 構建簡短的上下文摘要（用於日誌）
     */
    fun buildContextSummary(history: List<ChatMessageEntity>): String {
        if (history.isEmpty()) return "無歷史記錄"
        
        val userCount = history.count { it.role == MessageRole.USER }
        val assistantCount = history.count { it.role == MessageRole.ASSISTANT }
        val totalChars = history.sumOf { it.content.length }
        
        return "歷史: ${history.size} 條 (用戶: $userCount, 助手: $assistantCount), 總字數: $totalChars"
    }
}

