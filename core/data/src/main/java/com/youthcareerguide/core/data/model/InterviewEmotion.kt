package com.youthcareerguide.core.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 面試表情記錄
 * 用於記錄面試過程中的表情變化
 */
@Entity(tableName = "interview_emotions")
data class InterviewEmotion(
    @PrimaryKey
    val id: String,
    
    /** 面試記錄 ID */
    val logId: String,
    
    /** 表情類型（中文） */
    val emotion: String,
    
    /** 表情類型（英文） */
    val emotionEn: String,
    
    /** 置信度 (0-1) */
    val confidence: Float,
    
    /** 記錄時間戳 */
    val timestamp: Long,
    
    /** 面試階段（可選） */
    val stage: String? = null,
    
    /** 當前問題（可選） */
    val currentQuestion: String? = null
)









