package com.youthcareerguide.feature.resume.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.youthcareerguide.feature.resume.data.converter.DateConverter
import java.util.Date

/**
 * 履历资料实体
 * 用于存储证书、义工、奖项、成绩表等资料
 */
@Entity(tableName = "resume_data")
@TypeConverters(DateConverter::class)
data class ResumeDataEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val type: DataType, // 资料类型：证书、义工、奖项、成绩表
    val title: String, // 名称/证书名称/奖项名称
    val organization: String?, // 机构/发证单位
    val date: Date?, // 取得时间
    val details: String?, // 成绩/等级/相关细节
    val filePath: String?, // 附件路径
    val createdAt: Date,
    val updatedAt: Date
) {
    enum class DataType {
        CERTIFICATE,  // 证书
        VOLUNTEER,    // 义工
        AWARD,        // 奖项
        TRANSCRIPT    // 成绩表（高一、高二、高三）
    }
    
    // 成绩表等级
    enum class TranscriptGrade {
        GRADE_10,  // 高一
        GRADE_11,  // 高二
        GRADE_12   // 高三
    }
}


