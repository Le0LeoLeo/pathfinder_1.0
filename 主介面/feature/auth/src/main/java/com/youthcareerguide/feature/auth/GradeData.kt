package com.youthcareerguide.feature.auth

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver

/**
 * 教育階段
 */
enum class EducationLevel(val displayName: String) {
    ELEMENTARY("小學"),
    JUNIOR_HIGH("初中"),
    SENIOR_HIGH("高中"),
    UNIVERSITY("大學")
}

/**
 * 年級選項
 */
data class GradeOption(
    val level: EducationLevel,
    val grade: Int,
    val displayName: String
)

/**
 * GradeOption 的 Saver，用於 rememberSaveable
 */
val GradeOptionSaver: Saver<GradeOption?, Any> = listSaver(
    save = { gradeOption ->
        if (gradeOption == null) {
            listOf<Any>()
        } else {
            listOf(
                gradeOption.level.name,
                gradeOption.grade,
                gradeOption.displayName
            )
        }
    },
    restore = { saved ->
        if (saved.isEmpty()) {
            null
        } else {
            try {
                val levelName = saved[0] as String
                val grade = saved[1] as Int
                val displayName = saved[2] as String
                
                val level = EducationLevel.valueOf(levelName)
                GradeOption(level, grade, displayName)
            } catch (e: Exception) {
                null
            }
        }
    }
)

/**
 * 年級數據管理
 */
object GradeDataManager {
    
    /**
     * 獲取所有年級選項
     */
    fun getAllGradeOptions(): List<GradeOption> {
        return listOf(
            // 高中 (1-3年級)
            GradeOption(EducationLevel.SENIOR_HIGH, 1, "高中一年級"),
            GradeOption(EducationLevel.SENIOR_HIGH, 2, "高中二年級"),
            GradeOption(EducationLevel.SENIOR_HIGH, 3, "高中三年級"),
            
            // 大學 (1-4年級)
            GradeOption(EducationLevel.UNIVERSITY, 1, "大學一年級"),
            GradeOption(EducationLevel.UNIVERSITY, 2, "大學二年級"),
            GradeOption(EducationLevel.UNIVERSITY, 3, "大學三年級"),
            GradeOption(EducationLevel.UNIVERSITY, 4, "大學四年級")
        )
    }
    
    /**
     * 按教育階段分組年級選項
     */
    fun getGradeOptionsByLevel(): Map<EducationLevel, List<GradeOption>> {
        return getAllGradeOptions().groupBy { it.level }
    }
    
    /**
     * 根據年級選項獲取顯示文本
     */
    fun getDisplayText(gradeOption: GradeOption?): String {
        return gradeOption?.displayName ?: "請選擇年級"
    }
    
    /**
     * 根據教育階段和年級獲取年級選項
     */
    fun getGradeOption(level: EducationLevel, grade: Int): GradeOption? {
        return getAllGradeOptions().find { it.level == level && it.grade == grade }
    }
}
