package com.youthcareerguide.core.data.model

/**
 * 用戶模式枚舉
 * 定義用戶的使用意向：衝刺模式 vs 探索模式
 */
enum class UserMode(val value: String, val displayName: String) {
    /**
     * 衝刺模式 - 有明確目標的用戶
     * 適合：已經知道自己想要什麼，需要數據分析和進度追蹤
     */
    SPRINT("sprint", "衝刺模式"),
    
    /**
     * 探索模式 - 還在尋找方向的用戶
     * 適合：還在探索，需要發現和引導
     */
    EXPLORE("explore", "探索模式");
    
    companion object {
        /**
         * 根據字符串值獲取 UserMode
         * 默認為 EXPLORE
         */
        fun fromValue(value: String?): UserMode {
            return values().find { it.value == value } ?: EXPLORE
        }
        
        /**
         * 獲取默認模式
         */
        fun getDefault(): UserMode = EXPLORE
    }
}

