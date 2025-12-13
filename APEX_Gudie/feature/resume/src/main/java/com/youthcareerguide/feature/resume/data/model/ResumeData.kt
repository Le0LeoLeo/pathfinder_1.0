package com.youthcareerguide.feature.resume.data.model

import com.google.gson.annotations.SerializedName

/**
 * 履歷數據模型
 */
data class ResumeData(
    @SerializedName("name")
    val name: String?,
    @SerializedName("email")
    val email: String?,
    @SerializedName("phone")
    val phone: String?,
    @SerializedName("summary")
    val summary: String?,
    @SerializedName("education")
    val education: List<Education>?,
    @SerializedName("workExperience")
    val workExperience: List<WorkExperience>?,
    @SerializedName("skills")
    val skills: List<String>?,
    @SerializedName("achievements")
    val achievements: List<String>?
)
