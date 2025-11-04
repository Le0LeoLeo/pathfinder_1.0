package com.resumebuilder.ai.data.model

import com.google.gson.annotations.SerializedName

/**
 * 履历模板
 */
data class ResumeTemplate(
    val id: String,
    val name: String,
    val nameEn: String,
    val description: String,
    val style: TemplateStyle,
    val sections: List<String> // 显示的部分顺序
) {
    data class TemplateStyle(
        val primaryColor: String,      // 主题色 #RRGGBB
        val secondaryColor: String,    // 次要色
        val textColor: String,         // 文字色
        val backgroundColor: String,   // 背景色
        val fontFamily: String,        // 字体族
        val headerFontSize: Float,     // 标题字体大小
        val normalFontSize: Float,     // 正文字体大小
        val lineSpacing: Float,        // 行间距
        val sectionSpacing: Float,     // 段落间距
        val layoutType: LayoutType
    )
    
    enum class LayoutType {
        @SerializedName("single_column")
        SINGLE_COLUMN,      // 单栏
        
        @SerializedName("two_column")
        TWO_COLUMN,         // 双栏
        
        @SerializedName("header_content")
        HEADER_CONTENT,     // 头部+内容
        
        @SerializedName("creative")
        CREATIVE            // 创意布局
    }
}

