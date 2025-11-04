package com.resumebuilder.ai.data.model

import com.google.gson.annotations.SerializedName

/**
 * 履历数据模型（AI分析结果）
 */
data class ResumeData(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val summary: String = "",
    val education: List<Education> = emptyList(),
    
    @SerializedName("workExperience")
    val workExperience: List<WorkExperience> = emptyList(),
    
    val skills: List<String> = emptyList(),
    val achievements: List<String> = emptyList(),
    val projects: List<Project> = emptyList(),
    val suggestions: List<String> = emptyList()
) {
    data class Education(
        val school: String = "",
        val major: String = "",
        val degree: String = "",
        val period: String = "",
        val gpa: String = ""
    )
    
    data class WorkExperience(
        val company: String = "",
        val position: String = "",
        val period: String = "",
        val description: List<String> = emptyList()
    )
    
    data class Project(
        val name: String = "",
        val description: String = "",
        val technologies: List<String> = emptyList(),
        val period: String = ""
    )
}

