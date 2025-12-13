package com.youthcareerguide.feature.resume.data.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.youthcareerguide.feature.resume.data.dao.ResumeTemplateDao
import com.youthcareerguide.feature.resume.data.database.ResumeDatabase
import com.youthcareerguide.feature.resume.data.entity.ResumeTemplateEntity
import com.youthcareerguide.feature.resume.data.model.ResumeTemplateConfig
import com.youthcareerguide.feature.resume.data.model.LayoutConfig
import com.youthcareerguide.feature.resume.data.model.MarginConfig
import com.youthcareerguide.feature.resume.data.model.ColorConfig
import com.youthcareerguide.feature.resume.data.model.FontConfig
import com.youthcareerguide.feature.resume.data.model.FontStyle
import com.youthcareerguide.feature.resume.data.model.SectionConfig
import com.youthcareerguide.feature.resume.data.model.FieldConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.util.Date
import java.util.UUID

/**
 * 履歷模板倉庫
 */
class ResumeTemplateRepository(private val context: Context, private val gson: Gson) {
    
    private val database = ResumeDatabase.getDatabase(context)
    private val templateDao: ResumeTemplateDao = database.resumeTemplateDao()
    
    /**
     * 初始化默認模板
     */
    suspend fun initializeDefaultTemplates() {
        withContext(Dispatchers.IO) {
            try {
                val existingTemplates = templateDao.getDefaultTemplates()
                if (existingTemplates.isEmpty()) {
                    val defaultTemplates = createDefaultTemplates()
                    templateDao.insertTemplates(defaultTemplates)
                }
            } catch (e: Exception) {
                // 處理錯誤
            }
        }
    }
    
    /**
     * 創建默認模板
     */
    private fun createDefaultTemplates(): List<ResumeTemplateEntity> {
        val templates = mutableListOf<ResumeTemplateEntity>()
        
        // 簡約模板
        val simpleTemplate = ResumeTemplateConfig(
            id = "simple",
            name = "簡約",
            description = "簡潔明瞭的設計風格",
            category = "簡約",
            layout = LayoutConfig(
                orientation = "portrait",
                columns = 1,
                margins = MarginConfig(20f, 20f, 20f, 20f)
            ),
            colors = ColorConfig(
                primary = "#1976D2",
                secondary = "#424242",
                accent = "#FF4081",
                text = "#212121",
                background = "#FFFFFF"
            ),
            fonts = FontConfig(
                header = FontStyle("Roboto", 18f, "bold", "normal"),
                subheader = FontStyle("Roboto", 14f, "bold", "normal"),
                body = FontStyle("Roboto", 12f, "normal", "normal")
            ),
            sections = listOf(
                SectionConfig(
                    id = "personal_info",
                    name = "個人信息",
                    order = 1,
                    required = true,
                    fields = listOf(
                        FieldConfig("name", "姓名", "text", true, "請輸入您的姓名"),
                        FieldConfig("email", "電子郵箱", "text", true, "請輸入您的電子郵箱"),
                        FieldConfig("phone", "電話", "text", true, "請輸入您的電話號碼")
                    )
                ),
                SectionConfig(
                    id = "summary",
                    name = "個人簡介",
                    order = 2,
                    required = false,
                    fields = listOf(
                        FieldConfig("summary", "簡介", "multiline", false, "請簡述您的專業背景和職業目標")
                    )
                ),
                SectionConfig(
                    id = "education",
                    name = "教育背景",
                    order = 3,
                    required = true,
                    fields = listOf(
                        FieldConfig("institution", "學校名稱", "text", true, "請輸入學校名稱"),
                        FieldConfig("degree", "學位", "text", true, "請輸入學位"),
                        FieldConfig("field", "專業", "text", false, "請輸入專業"),
                        FieldConfig("start_date", "開始日期", "date", true, "請選擇開始日期"),
                        FieldConfig("end_date", "結束日期", "date", true, "請選擇結束日期")
                    )
                ),
                SectionConfig(
                    id = "work_experience",
                    name = "工作經驗",
                    order = 4,
                    required = true,
                    fields = listOf(
                        FieldConfig("company", "公司名稱", "text", true, "請輸入公司名稱"),
                        FieldConfig("position", "職位", "text", true, "請輸入職位"),
                        FieldConfig("start_date", "開始日期", "date", true, "請選擇開始日期"),
                        FieldConfig("end_date", "結束日期", "date", true, "請選擇結束日期"),
                        FieldConfig("description", "工作描述", "multiline", false, "請描述您的工作職責和成就")
                    )
                ),
                SectionConfig(
                    id = "skills",
                    name = "技能",
                    order = 5,
                    required = false,
                    fields = listOf(
                        FieldConfig("skills", "技能列表", "list", false, "請輸入您的技能，用逗號分隔")
                    )
                )
            )
        )
        
        templates.add(
            createDefaultTemplateEntity(
                id = "simple",
                name = "簡約",
                description = "簡潔明瞭的設計風格",
                category = "simple",
                templateConfig = gson.toJson(simpleTemplate),
                isDefault = true
            )
        )
        
        // 專業模板
        val professionalTemplate = simpleTemplate.copy(
            id = "professional",
            name = "專業",
            description = "專業商務風格",
            category = "專業",
            colors = ColorConfig(
                primary = "#1565C0",
                secondary = "#37474F",
                accent = "#FF5722",
                text = "#263238",
                background = "#FAFAFA"
            )
        )
        
        templates.add(
            createDefaultTemplateEntity(
                id = "professional",
                name = "專業",
                description = "專業商務風格",
                category = "classic",
                templateConfig = gson.toJson(professionalTemplate),
                isDefault = true
            )
        )
        
        return templates
    }
    
    /**
     * 创建默认模板实体（简化版）
     */
    private fun createDefaultTemplateEntity(
        id: String,
        name: String,
        description: String,
        category: String,
        templateConfig: String,
        isDefault: Boolean = false
    ): ResumeTemplateEntity {
        return ResumeTemplateEntity(
            id = id,
            name = name,
            nameEn = null,
            description = description,
            descriptionEn = null,
            shortDescription = description,
            version = "1.0",
            category = category,
            subCategory = null,
            tags = null,
            style = null,
            previewImagePath = null,
            thumbnailPath = null,
            previewUrl = null,
            thumbnailUrl = null,
            colorSchemePreview = null,
            templateConfig = templateConfig,
            layoutConfig = null,
            colorScheme = null,
            fontConfig = null,
            sectionOrder = null,
            spacing = null,
            margins = null,
            suitableFor = null,
            targetIndustry = null,
            requiredSections = null,
            optionalSections = null,
            defaultSections = null,
            isDefault = isDefault,
            isActive = true,
            createdAt = Date(),
            updatedAt = Date(),
            lastUsedAt = null,
            createdBy = "system",
            modifiedBy = null,
            changeLog = null,
            documentationUrl = null,
            tutorialUrl = null,
            samplePdfUrl = null,
            helpText = null,
            tips = null
        )
    }
    
    /**
     * 獲取所有模板
     */
    fun getAllTemplates(): Flow<List<ResumeTemplateEntity>> {
        return templateDao.getAllActiveTemplates()
    }
    
    /**
     * 獲取所有活躍模板
     */
    fun getAllActiveTemplates(): Flow<List<ResumeTemplateEntity>> {
        return templateDao.getAllActiveTemplates()
    }
    
    /**
     * 根據分類獲取模板
     */
    fun getTemplatesByCategory(category: String): Flow<List<ResumeTemplateEntity>> {
        return templateDao.getTemplatesByCategory(category)
    }
    
    /**
     * 根據 ID 獲取模板
     */
    suspend fun getTemplateById(id: String): ResumeTemplateEntity? {
        return templateDao.getTemplateById(id)
    }
    
    /**
     * 更新模板
     */
    suspend fun updateTemplate(template: ResumeTemplateEntity) {
        templateDao.updateTemplate(template)
    }
    
    /**
     * 獲取模板配置
     */
    suspend fun getTemplateConfig(templateId: String): ResumeTemplateConfig? {
        return try {
            val template = templateDao.getTemplateById(templateId)
            if (template != null) {
                gson.fromJson(template.templateConfig, ResumeTemplateConfig::class.java)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}
