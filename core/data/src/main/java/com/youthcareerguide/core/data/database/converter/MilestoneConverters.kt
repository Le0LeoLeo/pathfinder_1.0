package com.youthcareerguide.core.data.database.converter

import androidx.room.TypeConverter
import com.youthcareerguide.core.data.model.MilestoneStatus

/**
 * Room Type Converter for MilestoneStatus
 */
class MilestoneConverters {
    
    @TypeConverter
    fun fromMilestoneStatus(value: MilestoneStatus?): String? {
        return value?.name
    }
    
    @TypeConverter
    fun toMilestoneStatus(value: String?): MilestoneStatus? {
        return value?.let { 
            runCatching { MilestoneStatus.valueOf(it) }.getOrNull()
        }
    }
}









