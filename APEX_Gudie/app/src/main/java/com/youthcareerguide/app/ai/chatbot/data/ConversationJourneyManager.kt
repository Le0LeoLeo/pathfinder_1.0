package com.youthcareerguide.app.ai.chatbot.data

import android.util.Log
import com.youthcareerguide.app.ai.chatbot.data.model.ConversationStage

/**
 * 对话旅程管理器
 * 追踪用户对话的阶段和上下文
 */
class ConversationJourneyManager {
    
    private val TAG = "ConversationJourneyManager"
    private val userJourneys = mutableMapOf<String, MutableList<StageRecord>>()
    
    /**
     * 记录用户对话阶段
     */
    fun recordStage(
        userId: String,
        stage: ConversationStage,
        keywords: List<String>,
        summary: String
    ) {
        val record = StageRecord(
            stage = stage,
            keywords = keywords,
            summary = summary,
            timestamp = System.currentTimeMillis()
        )
        
        if (!userJourneys.containsKey(userId)) {
            userJourneys[userId] = mutableListOf()
        }
        
        userJourneys[userId]?.add(record)
        
        Log.d(TAG, "记录用户 $userId 对话阶段: ${stage.name}")
    }
    
    /**
     * 获取用户的对话历史
     */
    fun getUserJourney(userId: String): List<StageRecord> {
        return userJourneys[userId] ?: emptyList()
    }
    
    /**
     * 清除用户的对话历史
     */
    fun clearUserJourney(userId: String) {
        userJourneys.remove(userId)
        Log.d(TAG, "清除用户 $userId 的对话历史")
    }
    
    /**
     * 检测当前对话阶段
     */
    fun detectStage(message: String): ConversationStage {
        return ConversationStage.detectFromMessage(message)
    }
    
    /**
     * 获取对话进度百分比
     */
    fun getProgress(userId: String = "default"): Int {
        val journey = userJourneys[userId] ?: return 0
        // 简单计算：根据阶段数量估算进度
        val totalStages = ConversationStage.values().size
        val completedStages = journey.map { it.stage }.distinct().size
        return (completedStages * 100 / totalStages).coerceIn(0, 100)
    }
    
    /**
     * 阶段记录数据类
     */
    data class StageRecord(
        val stage: ConversationStage,
        val keywords: List<String>,
        val summary: String,
        val timestamp: Long
    )
}



