package com.resumebuilder.ai.utils

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.resumebuilder.ai.data.model.ResumeTemplate
import java.io.IOException

/**
 * 模板管理器
 */
class TemplateManager(private val context: Context) {
    
    private val gson = Gson()
    private var templates: List<ResumeTemplate>? = null
    
    /**
     * 获取所有模板
     */
    fun getAllTemplates(): List<ResumeTemplate> {
        if (templates != null) return templates!!
        
        return try {
            val jsonString = loadJsonFromAssets("templates/templates.json")
            val type = object : TypeToken<List<ResumeTemplate>>() {}.type
            templates = gson.fromJson(jsonString, type)
            templates!!
        } catch (e: Exception) {
            // 如果加载失败，返回默认模板
            getDefaultTemplates()
        }
    }
    
    /**
     * 根据ID获取模板
     */
    fun getTemplateById(id: String): ResumeTemplate? {
        return getAllTemplates().find { it.id == id }
    }
    
    /**
     * 从assets加载JSON
     */
    private fun loadJsonFromAssets(fileName: String): String {
        return try {
            context.assets.open(fileName).bufferedReader().use { it.readText() }
        } catch (e: IOException) {
            ""
        }
    }
    
    /**
     * 获取默认模板列表
     */
    private fun getDefaultTemplates(): List<ResumeTemplate> {
        return listOf(
            // 简约模板
            ResumeTemplate(
                id = "simple",
                name = "简约",
                nameEn = "Simple",
                description = "简洁明了，适合各类职位",
                style = ResumeTemplate.TemplateStyle(
                    primaryColor = "#2C3E50",
                    secondaryColor = "#7F8C8D",
                    textColor = "#2C3E50",
                    backgroundColor = "#FFFFFF",
                    fontFamily = "sans-serif",
                    headerFontSize = 24f,
                    normalFontSize = 12f,
                    lineSpacing = 1.2f,
                    sectionSpacing = 16f,
                    layoutType = ResumeTemplate.LayoutType.SINGLE_COLUMN
                ),
                sections = listOf("summary", "education", "workExperience", "skills", "projects")
            ),
            // 专业模板
            ResumeTemplate(
                id = "professional",
                name = "专业",
                nameEn = "Professional",
                description = "专业正式，适合企业应聘",
                style = ResumeTemplate.TemplateStyle(
                    primaryColor = "#1A5490",
                    secondaryColor = "#5B9BD5",
                    textColor = "#000000",
                    backgroundColor = "#FFFFFF",
                    fontFamily = "serif",
                    headerFontSize = 26f,
                    normalFontSize = 11f,
                    lineSpacing = 1.3f,
                    sectionSpacing = 18f,
                    layoutType = ResumeTemplate.LayoutType.HEADER_CONTENT
                ),
                sections = listOf("education", "workExperience", "skills", "projects", "achievements")
            ),
            // 创意模板
            ResumeTemplate(
                id = "creative",
                name = "创意",
                nameEn = "Creative",
                description = "富有创意，适合设计类职位",
                style = ResumeTemplate.TemplateStyle(
                    primaryColor = "#E74C3C",
                    secondaryColor = "#F39C12",
                    textColor = "#2C3E50",
                    backgroundColor = "#ECF0F1",
                    fontFamily = "sans-serif",
                    headerFontSize = 28f,
                    normalFontSize = 12f,
                    lineSpacing = 1.4f,
                    sectionSpacing = 20f,
                    layoutType = ResumeTemplate.LayoutType.TWO_COLUMN
                ),
                sections = listOf("summary", "skills", "workExperience", "projects", "education")
            ),
            // 现代模板
            ResumeTemplate(
                id = "modern",
                name = "现代",
                nameEn = "Modern",
                description = "现代简洁，适合技术岗位",
                style = ResumeTemplate.TemplateStyle(
                    primaryColor = "#27AE60",
                    secondaryColor = "#16A085",
                    textColor = "#2C3E50",
                    backgroundColor = "#FFFFFF",
                    fontFamily = "sans-serif",
                    headerFontSize = 25f,
                    normalFontSize = 11.5f,
                    lineSpacing = 1.25f,
                    sectionSpacing = 17f,
                    layoutType = ResumeTemplate.LayoutType.SINGLE_COLUMN
                ),
                sections = listOf("summary", "skills", "workExperience", "projects", "education", "achievements")
            )
        )
    }
}

