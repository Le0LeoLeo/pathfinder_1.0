package com.youthcareerguide.core.data.database.converter

import androidx.room.TypeConverter
import com.youthcareerguide.core.data.model.AssistantTypeDb
import com.youthcareerguide.core.data.model.MessageRole

/**
 * 💬 聊天相關的 Room TypeConverter
 * 
 * 用於將枚舉類型轉換為數據庫可存儲的基本類型
 */
class ChatConverters {
    
    // ═══════════════════════════════════════════════════════════════
    // 🎭 AssistantTypeDb 轉換器
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 將 AssistantTypeDb 枚舉轉換為字串（存入數據庫）
     */
    @TypeConverter
    fun fromAssistantType(type: AssistantTypeDb): String {
        return type.name
    }
    
    /**
     * 將字串轉換為 AssistantTypeDb 枚舉（從數據庫讀取）
     */
    @TypeConverter
    fun toAssistantType(value: String): AssistantTypeDb {
        return try {
            AssistantTypeDb.valueOf(value)
        } catch (e: IllegalArgumentException) {
            AssistantTypeDb.EDUCATION  // 默認值
        }
    }
    
    // ═══════════════════════════════════════════════════════════════
    // 📨 MessageRole 轉換器
    // ═══════════════════════════════════════════════════════════════
    
    /**
     * 將 MessageRole 枚舉轉換為字串（存入數據庫）
     */
    @TypeConverter
    fun fromMessageRole(role: MessageRole): String {
        return role.name
    }
    
    /**
     * 將字串轉換為 MessageRole 枚舉（從數據庫讀取）
     */
    @TypeConverter
    fun toMessageRole(value: String): MessageRole {
        return try {
            MessageRole.valueOf(value)
        } catch (e: IllegalArgumentException) {
            MessageRole.USER  // 默認值
        }
    }
}

