package com.youthcareerguide.feature.resume.data.model

/**
 * 履历模板
 */
data class ResumeTemplate(
    val id: String,
    val name: String,
    val description: String,
    val previewImageUrl: String?
) {
    companion object {
        // 10个预定义模板
        val TEMPLATES = listOf(
            ResumeTemplate("template_1", "经典专业版", "适合正式场合，简洁大方", null),
            ResumeTemplate("template_2", "现代简约版", "现代设计风格，清新简洁", null),
            ResumeTemplate("template_3", "创意时尚版", "个性化设计，展现创意", null),
            ResumeTemplate("template_4", "学术研究版", "适合学术申请，专业严谨", null),
            ResumeTemplate("template_5", "商务精英版", "商务风格，职业形象", null),
            ResumeTemplate("template_6", "清新文艺版", "文艺气息，温馨柔和", null),
            ResumeTemplate("template_7", "科技感版", "科技风格，现代前卫", null),
            ResumeTemplate("template_8", "传统正式版", "传统格式，正式庄重", null),
            ResumeTemplate("template_9", "彩色活力版", "色彩丰富，充满活力", null),
            ResumeTemplate("template_10", "极简主义版", "极简设计，突出重点", null)
        )
    }
}


