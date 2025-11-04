package com.youthcareerguide.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "grade_reports")
data class GradeReport(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val gradeLevel: String, // 高一、高二、高三
    val semester: String, // 學期
    val subjects: String, // JSON格式存儲各科成績
    val overallGPA: Double, // 總平均
    val rank: String, // 排名
    val documentPath: String? = null, // 成績單文件路徑
    val isUploaded: Boolean = false, // 是否已上傳
    val createdAt: Date = Date()
)
