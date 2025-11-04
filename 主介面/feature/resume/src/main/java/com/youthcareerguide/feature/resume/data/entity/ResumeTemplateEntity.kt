package com.youthcareerguide.feature.resume.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.youthcareerguide.feature.resume.data.converter.DateConverter
import java.util.Date

/**
 * 履歷模板實體類（完整專業版）
 * 儲存履歷模板的完整配置信息
 * 
 * 核心功能：
 * 1. 多樣化模板分類（經典、現代、學術、創意、簡約等）
 * 2. 完整的布局配置（單列、雙列、三列）
 * 3. 顏色和字體配置
 * 4. 模板評分和使用統計
 * 5. 適用對象（高中生、大學生、研究生）
 * 6. 預覽圖管理
 */
@Entity(tableName = "resume_templates")
@TypeConverters(DateConverter::class)
data class ResumeTemplateEntity(
    @PrimaryKey
    val id: String,
    
    // ========== 基本信息 ==========
    val name: String,                      // 模板名稱（如："經典專業版"）
    val nameEn: String?,                   // 英文名稱（如："Classic Professional"）
    val description: String,               // 模板描述
    val descriptionEn: String?,            // 英文描述
    val shortDescription: String?,         // 簡短描述（用於列表顯示）
    val version: String = "1.0",           // 模板版本號
    
    // ========== 分類和標籤 ==========
    val category: String,                  // 主分類：classic, modern, creative, academic, business, simple
    val subCategory: String?,              // 子分類
    val tags: String?,                     // 標籤（JSON數組）：["專業", "簡潔", "適合技術類"]
    val style: String?,                    // 風格：formal, casual, creative, minimalist
    
    // ========== 預覽和縮略圖 ==========
    val previewImagePath: String?,         // 預覽圖路徑（完整預覽）
    val thumbnailPath: String?,            // 縮略圖路徑（列表顯示）
    val previewUrl: String?,               // 預覽圖URL（雲端）
    val thumbnailUrl: String?,             // 縮略圖URL（雲端）
    val colorSchemePreview: String?,       // 配色方案預覽（HEX顏色列表）
    
    // ========== 模板配置（JSON格式）==========
    val templateConfig: String,            // 完整模板配置（JSON）
    val layoutConfig: String?,             // 布局配置（JSON）
    val colorScheme: String?,              // 顏色方案（JSON）
    val fontConfig: String?,               // 字體配置（JSON）
    val sectionOrder: String?,             // 章節順序（JSON數組）
    val spacing: String?,                  // 間距配置（JSON）
    val margins: String?,                  // 邊距配置（JSON）
    
    // ========== 適用性 ==========
    val suitableFor: String?,              // 適用對象（JSON數組）：["高中生", "大學生", "研究生", "職場人士"]
    val targetIndustry: String?,           // 目標行業（JSON數組）：["科技", "金融", "教育", "醫療"]
    val difficulty: Int = 1,               // 使用難度（1-5）
    val customizability: Int = 3,          // 可定制程度（1-5）
    val formality: Int = 3,                // 正式程度（1-5）
    
    // ========== 功能特性 ==========
    val supportPhotoHeader: Boolean = true,           // 支持頭部照片
    val supportMultiColumn: Boolean = false,          // 支持多列布局
    val supportTimeline: Boolean = false,             // 支持時間軸
    val supportSkillChart: Boolean = false,           // 支持技能圖表
    val supportColorCustomization: Boolean = true,    // 支持顏色自定義
    val supportFontCustomization: Boolean = false,    // 支持字體自定義
    val supportSectionReorder: Boolean = true,        // 支持章節重排
    
    // ========== 章節配置 ==========
    val requiredSections: String?,         // 必需章節（JSON數組）
    val optionalSections: String?,         // 可選章節（JSON數組）
    val defaultSections: String?,          // 默認顯示章節（JSON數組）
    val maxSections: Int = 10,             // 最多章節數
    
    // ========== 狀態和權限 ==========
    val isDefault: Boolean = false,        // 是否為默認模板
    val isActive: Boolean = true,          // 是否啟用
    val isFeatured: Boolean = false,       // 是否精選
    val isPremium: Boolean = false,        // 是否為高級模板（需付費）
    val isPublic: Boolean = true,          // 是否公開（用戶可見）
    val isOfficial: Boolean = true,        // 是否為官方模板
    
    // ========== 統計數據 ==========
    val usageCount: Int = 0,               // 使用次數
    val downloadCount: Int = 0,            // 下載次數
    val favoriteCount: Int = 0,            // 收藏次數
    val rating: Float = 0f,                // 平均評分（0-5）
    val ratingCount: Int = 0,              // 評分人數
    val successRate: Float = 0f,           // 成功率（使用該模板獲得offer的比例）
    
    // ========== 排序和顯示 ==========
    val displayOrder: Int = 0,             // 顯示順序（越小越靠前）
    val isRecommended: Boolean = false,    // 是否推薦
    val recommendScore: Float = 0f,        // 推薦分數
    val trendingScore: Float = 0f,         // 熱度分數
    
    // ========== 元數據 ==========
    val createdAt: Date,
    val updatedAt: Date,
    val lastUsedAt: Date?,                 // 最後使用時間
    val createdBy: String?,                // 創建者
    val modifiedBy: String?,               // 最後修改者
    val changeLog: String?,                // 變更日誌（JSON）
    
    // ========== 文檔和幫助 ==========
    val documentationUrl: String?,         // 文檔鏈接
    val tutorialUrl: String?,              // 教程鏈接
    val samplePdfUrl: String?,             // 樣例PDF鏈接
    val helpText: String?,                 // 幫助文字
    val tips: String?                      // 使用技巧（JSON數組）
) {
    
    /**
     * 模板分類枚舉
     */
    enum class TemplateCategory(val code: String, val displayName: String) {
        CLASSIC("classic", "經典專業"),
        MODERN("modern", "現代時尚"),
        CREATIVE("creative", "創意設計"),
        ACADEMIC("academic", "學術研究"),
        BUSINESS("business", "商務精英"),
        SIMPLE("simple", "極簡風格"),
        ELEGANT("elegant", "優雅精緻"),
        TECH("tech", "科技感"),
        TRADITIONAL("traditional", "傳統正式"),
        COLORFUL("colorful", "多彩活力")
    }
    
    /**
     * 風格枚舉
     */
    enum class TemplateStyle(val code: String, val displayName: String) {
        FORMAL("formal", "正式"),
        CASUAL("casual", "輕鬆"),
        CREATIVE("creative", "創意"),
        MINIMALIST("minimalist", "極簡"),
        ELEGANT("elegant", "優雅")
    }
    
    /**
     * 適用對象枚舉
     */
    enum class SuitableFor(val code: String, val displayName: String) {
        HIGH_SCHOOL("high_school", "高中生"),
        UNIVERSITY("university", "大學生"),
        GRADUATE("graduate", "研究生"),
        FRESH_GRAD("fresh_grad", "應屆畢業生"),
        PROFESSIONAL("professional", "職場人士"),
        SENIOR("senior", "資深專業人士")
    }
    
    // ========== 輔助方法 ==========
    
    /**
     * 獲取分類顯示名稱
     */
    fun getCategoryDisplayName(): String {
        return when (category) {
            "classic" -> "經典專業"
            "modern" -> "現代時尚"
            "creative" -> "創意設計"
            "academic" -> "學術研究"
            "business" -> "商務精英"
            "simple" -> "極簡風格"
            "elegant" -> "優雅精緻"
            "tech" -> "科技感"
            "traditional" -> "傳統正式"
            "colorful" -> "多彩活力"
            else -> category
        }
    }
    
    /**
     * 檢查是否適合特定用戶
     */
    fun isSuitableFor(userType: String): Boolean {
        if (suitableFor == null) return true
        return suitableFor.contains(userType)
    }
    
    /**
     * 檢查是否有預覽圖
     */
    fun hasPreview(): Boolean {
        return previewImagePath != null || previewUrl != null
    }
    
    /**
     * 獲取評分星級顯示
     */
    fun getRatingStars(): String {
        val fullStars = rating.toInt()
        val halfStar = (rating - fullStars) >= 0.5
        val emptyStars = 5 - fullStars - if (halfStar) 1 else 0
        
        return "⭐".repeat(fullStars) +
                (if (halfStar) "✨" else "") +
                "☆".repeat(emptyStars)
    }
    
    /**
     * 計算受歡迎程度
     */
    fun calculatePopularity(): Float {
        val usageWeight = 0.4f
        val ratingWeight = 0.3f
        val favoriteWeight = 0.2f
        val successWeight = 0.1f
        
        val normalizedUsage = (usageCount / 100f).coerceAtMost(1f)
        val normalizedRating = rating / 5f
        val normalizedFavorite = (favoriteCount / 50f).coerceAtMost(1f)
        val normalizedSuccess = successRate
        
        return (normalizedUsage * usageWeight +
                normalizedRating * ratingWeight +
                normalizedFavorite * favoriteWeight +
                normalizedSuccess * successWeight) * 100
    }
    
    /**
     * 是否可供免費用戶使用
     */
    fun isAvailableForFreeUsers(): Boolean {
        return !isPremium && isActive && isPublic
    }
    
    /**
     * 獲取完整描述（帶評分）
     */
    fun getFullDescription(): String {
        return buildString {
            append(description)
            if (ratingCount > 0) {
                append("\n\n")
                append("評分：${getRatingStars()} ($ratingCount 人評價)")
            }
            if (usageCount > 0) {
                append("\n使用次數：$usageCount")
            }
        }
    }
    
    /**
     * 獲取特性標籤列表
     */
    fun getFeatureTags(): List<String> {
        val features = mutableListOf<String>()
        
        if (supportPhotoHeader) features.add("📷 支持照片")
        if (supportMultiColumn) features.add("📑 多列布局")
        if (supportTimeline) features.add("⏱️ 時間軸")
        if (supportSkillChart) features.add("📊 技能圖表")
        if (supportColorCustomization) features.add("🎨 自定義顏色")
        if (isPremium) features.add("💎 高級模板")
        if (isFeatured) features.add("⭐ 精選推薦")
        if (formality >= 4) features.add("👔 正式")
        if (difficulty <= 2) features.add("😊 易用")
        
        return features
    }
}
