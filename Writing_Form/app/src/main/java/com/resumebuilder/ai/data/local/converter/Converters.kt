package com.resumebuilder.ai.data.local.converter

import androidx.room.TypeConverter
import com.resumebuilder.ai.data.local.entity.ResumeStatus

/**
 * Room类型转换器
 */
class Converters {
    
    @TypeConverter
    fun fromResumeStatus(value: ResumeStatus): String {
        return value.name
    }
    
    @TypeConverter
    fun toResumeStatus(value: String): ResumeStatus {
        return try {
            ResumeStatus.valueOf(value)
        } catch (e: IllegalArgumentException) {
            ResumeStatus.DRAFT
        }
    }
}

