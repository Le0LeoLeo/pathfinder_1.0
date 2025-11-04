package com.youthcareerguide.feature.resume.data.model

import com.google.gson.annotations.SerializedName

/**
 * AI 分析結果數據模型
 */
data class AiAnalysisResult(
    @SerializedName("name")
    val name: String?,
    @SerializedName("email")
    val email: String?,
    @SerializedName("phone")
    val phone: String?,
    @SerializedName("education")
    val education: List<Education>?,
    @SerializedName("workExperience")
    val workExperience: List<WorkExperience>?,
    @SerializedName("skills")
    val skills: List<String>?,
    @SerializedName("achievements")
    val achievements: List<String>?,
    @SerializedName("summary")
    val summary: String?,
    @SerializedName("suggestions")
    val suggestions: List<String>?,
    @SerializedName("confidence")
    val confidence: Float? // AI 分析的信心度 0-1
)

data class Education(
    @SerializedName("institution")
    val institution: String,
    @SerializedName("degree")
    val degree: String,
    @SerializedName("field")
    val field: String?,
    @SerializedName("startDate")
    val startDate: String?,
    @SerializedName("endDate")
    val endDate: String?,
    @SerializedName("gpa")
    val gpa: String?,
    @SerializedName("description")
    val description: String?
)

data class WorkExperience(
    @SerializedName("company")
    val company: String,
    @SerializedName("position")
    val position: String,
    @SerializedName("startDate")
    val startDate: String?,
    @SerializedName("endDate")
    val endDate: String?,
    @SerializedName("description")
    val description: String?,
    @SerializedName("achievements")
    val achievements: List<String>?
)
