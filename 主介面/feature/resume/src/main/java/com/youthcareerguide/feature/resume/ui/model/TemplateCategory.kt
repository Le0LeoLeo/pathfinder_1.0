package com.youthcareerguide.feature.resume.ui.model

/**
 * 履历模板分类
 */
enum class TemplateCategory(val displayName: String) {
    ALL("全部"),
    SIMPLE("簡約"),
    PROFESSIONAL("專業"),
    CREATIVE("創意"),
    MODERN("現代"),
    ACADEMIC("學術"),
    TECHNICAL("技術"),
    COLORFUL("多彩");
    
    companion object {
        fun fromString(value: String): TemplateCategory {
            return values().find { it.name.equals(value, ignoreCase = true) } ?: SIMPLE
        }
    }
}


