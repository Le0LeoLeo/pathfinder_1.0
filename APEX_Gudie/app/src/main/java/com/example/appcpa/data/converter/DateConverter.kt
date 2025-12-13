package com.example.appcpa.data.converter

import androidx.room.TypeConverter
import java.util.Date

/**
 * Date 類型轉換器
 * 用於 Room 數據庫中 Date 類型的存儲和讀取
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
