package com.youthcareerguide.core.data.database.converter

import androidx.room.TypeConverter
import java.util.Date

/**
 * Room Type Converter for Date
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









