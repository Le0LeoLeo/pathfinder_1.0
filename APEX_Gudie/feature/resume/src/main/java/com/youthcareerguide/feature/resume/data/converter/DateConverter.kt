package com.youthcareerguide.feature.resume.data.converter

import androidx.room.TypeConverter
import java.util.Date

/**
 * Room 數據庫類型轉換器
 */
class DateConverter {
    
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }
    
    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}
