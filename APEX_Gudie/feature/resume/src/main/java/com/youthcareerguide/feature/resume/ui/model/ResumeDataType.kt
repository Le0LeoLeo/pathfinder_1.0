package com.youthcareerguide.feature.resume.ui.model

import com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity

/**
 * 履历数据类型辅助对象
 * 提供便捷的类型访问和转换
 */
object ResumeDataType {
    val EDUCATION = TypeWrapper(ResumeDataEntity.DataType.PROJECT, "education")
    val EXPERIENCE = TypeWrapper(ResumeDataEntity.DataType.INTERNSHIP, "experience")
    val SKILL = TypeWrapper(ResumeDataEntity.DataType.SKILL, "skill")
    val CERTIFICATE = TypeWrapper(ResumeDataEntity.DataType.CERTIFICATE, "certificate")
    val AWARD = TypeWrapper(ResumeDataEntity.DataType.AWARD, "award")
    val VOLUNTEER = TypeWrapper(ResumeDataEntity.DataType.VOLUNTEER, "volunteer")
    val PROJECT = TypeWrapper(ResumeDataEntity.DataType.PROJECT, "project")
    val LANGUAGE = TypeWrapper(ResumeDataEntity.DataType.SKILL, "language")
    
    data class TypeWrapper(
        val dataType: ResumeDataEntity.DataType,
        val value: String
    )
    
    fun values(): List<TypeWrapper> = listOf(
        EDUCATION,
        EXPERIENCE,
        SKILL,
        CERTIFICATE,
        AWARD,
        VOLUNTEER,
        PROJECT,
        LANGUAGE
    )
}


