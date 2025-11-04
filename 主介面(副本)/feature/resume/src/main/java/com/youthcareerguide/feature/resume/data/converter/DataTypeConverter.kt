package com.youthcareerguide.feature.resume.data.converter

import androidx.room.TypeConverter
import com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity

/**
 * 数据类型转换器
 */
class DataTypeConverter {
    
    @TypeConverter
    fun fromDataType(dataType: ResumeDataEntity.DataType): String {
        return dataType.name
    }
    
    @TypeConverter
    fun toDataType(value: String): ResumeDataEntity.DataType {
        return ResumeDataEntity.DataType.valueOf(value)
    }
    
    @TypeConverter
    fun fromTranscriptGrade(grade: ResumeDataEntity.TranscriptGrade): String {
        return grade.name
    }
    
    @TypeConverter
    fun toTranscriptGrade(value: String): ResumeDataEntity.TranscriptGrade {
        return ResumeDataEntity.TranscriptGrade.valueOf(value)
    }
}


