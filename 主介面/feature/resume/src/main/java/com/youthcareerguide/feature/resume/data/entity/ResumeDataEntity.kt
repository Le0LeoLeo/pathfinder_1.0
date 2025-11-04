package com.youthcareerguide.feature.resume.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.youthcareerguide.feature.resume.data.converter.DateConverter
import java.util.Date

/**
 * 履历资料实体（增强版）
 * 用于存储证书、义工、奖项、成绩表等资料
 * 
 * 新增功能：
 * 1. AI 优化描述
 * 2. 重要性评分
 * 3. 关键词提取
 * 4. 完整度追踪
 * 5. 多文件支持
 */
@Entity(tableName = "resume_data")
@TypeConverters(DateConverter::class)
data class ResumeDataEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    
    // ========== 基本信息 ==========
    val type: DataType,                    // 资料类型：证书、义工、奖项、成绩表、技能、项目
    val category: String?,                 // 子分类（如证书类型：语言、技术、资格）
    val title: String,                     // 名称/证书名称/奖项名称
    val subtitle: String?,                 // 副标题/补充说明
    val organization: String?,             // 机构/发证单位/颁奖单位
    val description: String?,              // 详细描述
    val details: String?,                  // 成绩/等级/相关细节
    
    // ========== 日期信息 ==========
    val date: Date?,                       // 取得时间/颁发日期
    val startDate: Date?,                  // 开始日期（用于义工、项目等）
    val endDate: Date?,                    // 结束日期
    val duration: Int?,                    // 时长（小时数，用于义工）
    val validUntil: Date?,                 // 有效期至（用于证书）
    val isExpired: Boolean = false,        // 是否已过期
    
    // ========== 文件信息 ==========
    val filePath: String?,                 // 主要附件路径
    val fileType: String?,                 // 文件类型（PDF、JPG、PNG等）
    val fileSize: Long?,                   // 文件大小（bytes）
    val thumbnailPath: String?,            // 缩略图路径
    val additionalFiles: String?,          // 额外文件（JSON数组）
    
    // ========== OCR 和 AI 处理 ==========
    val extractedText: String?,            // OCR提取的原始文字
    val ocrConfidence: Float?,             // OCR识别置信度（0-1）
    val aiProcessed: Boolean = false,      // 是否已经过AI处理
    val aiOptimizedDescription: String?,   // AI优化后的描述
    val keywords: String?,                 // 关键词（JSON数组）
    val aiSuggestions: String?,            // AI建议（JSON数组）
    
    // ========== 重要性和评分 ==========
    val importance: Int = 3,               // 重要性评分（1-5）
    val relevanceScore: Float?,            // 相关性评分（0-100）
    val impactScore: Float?,               // 影响力评分（0-100）
    val uniquenessScore: Float?,           // 独特性评分（0-100）
    val overallScore: Float?,              // 综合评分（0-100）
    
    // ========== 成绩/等级信息 ==========
    val grade: String?,                    // 等级/成绩（A+、优秀、95分等）
    val gradeType: String?,                // 成绩类型（字母、百分制、等级）
    val rank: String?,                     // 排名（第1名、前10%等）
    val gpa: Float?,                       // GPA（如适用）
    val percentile: Float?,                // 百分位（0-100）
    
    // ========== 技能相关（用于技能类数据）==========
    val skillLevel: String?,               // 技能水平（初级、中级、高级、专家）
    val proficiency: Int?,                 // 熟练度（1-5）
    val yearsOfExperience: Int?,           // 经验年数
    val certifiedBy: String?,              // 认证机构
    
    // ========== 项目相关（用于项目经历）==========
    val projectRole: String?,              // 项目角色（负责人、成员）
    val teamSize: Int?,                    // 团队规模
    val technologies: String?,             // 使用的技术（JSON数组）
    val outcomes: String?,                 // 项目成果（JSON数组）
    val projectUrl: String?,               // 项目链接
    
    // ========== 义工相关 ==========
    val volunteerType: String?,            // 义工类型（环保、教育、医疗等）
    val beneficiaries: String?,            // 受益对象
    val hoursContributed: Int?,            // 贡献时数
    val impactDescription: String?,        // 影响描述
    
    // ========== 奖项相关 ==========
    val awardLevel: String?,               // 奖项级别（国家级、省级、市级、校级）
    val competitionType: String?,          // 比赛类型
    val participants: Int?,                // 参赛人数
    val winnerCount: Int?,                 // 获奖人数
    val prize: String?,                    // 奖品/奖金
    
    // ========== 完整度和验证 ==========
    val isComplete: Boolean = false,       // 数据是否完整
    val completeness: Int = 0,             // 完整度百分比（0-100）
    val isVerified: Boolean = false,       // 是否已验证（学校/机构确认）
    val verifiedBy: String?,               // 验证者
    val verifiedAt: Date?,                 // 验证时间
    val verificationCode: String?,         // 验证码
    
    // ========== 显示和排序 ==========
    val displayOrder: Int = 0,             // 显示顺序
    val isPinned: Boolean = false,         // 是否置顶
    val isHighlighted: Boolean = false,    // 是否高亮显示
    val color: String?,                    // 标签颜色
    val tags: String?,                     // 标签（JSON数组）
    
    // ========== 隐私和分享 ==========
    val isPublic: Boolean = true,          // 是否公开（用于履历）
    val shareableLink: String?,            // 可分享链接
    val accessCount: Int = 0,              // 访问次数
    
    // ========== 元数据 ==========
    val createdAt: Date,
    val updatedAt: Date,
    val lastAccessedAt: Date?,             // 最后访问时间
    val source: String?,                   // 数据来源（手动输入、OCR、导入）
    val sourceId: String?,                 // 来源ID（如文件ID）
    val notes: String?,                    // 备注
    val metadata: String?                  // 其他元数据（JSON）
) {
    
    /**
     * 数据类型枚举（扩展版）
     */
    enum class DataType {
        CERTIFICATE,   // 证书
        AWARD,         // 奖项
        VOLUNTEER,     // 义工
        TRANSCRIPT,    // 成绩表
        SKILL,         // 技能
        PROJECT,       // 项目经历
        ACTIVITY,      // 课外活动
        PUBLICATION,   // 发表文章
        COMPETITION,   // 竞赛
        INTERNSHIP,    // 实习
        RESEARCH,      // 研究
        OTHER          // 其他
    }
    
    /**
     * 成绩表等级
     */
    enum class TranscriptGrade {
        GRADE_10,  // 高一
        GRADE_11,  // 高二
        GRADE_12   // 高三
    }
    
    /**
     * 重要性级别
     */
    enum class ImportanceLevel(val score: Int, val label: String) {
        CRITICAL(5, "非常重要"),
        HIGH(4, "很重要"),
        MEDIUM(3, "一般重要"),
        LOW(2, "不太重要"),
        MINIMAL(1, "可选")
    }
    
    // ========== 辅助方法 ==========
    
    /**
     * 检查是否完整
     */
    fun checkCompleteness(): Boolean {
        return title.isNotBlank() &&
                organization != null &&
                date != null &&
                (description != null || aiOptimizedDescription != null)
    }
    
    /**
     * 计算完整度百分比
     */
    fun calculateCompleteness(): Int {
        var score = 0
        val totalFields = 10
        
        if (title.isNotBlank()) score++
        if (organization != null) score++
        if (date != null) score++
        if (description != null || aiOptimizedDescription != null) score++
        if (details != null) score++
        if (filePath != null) score++
        if (keywords != null) score++
        if (grade != null || skillLevel != null) score++
        if (isVerified) score++
        if (aiProcessed) score++
        
        return (score * 100) / totalFields
    }
    
    /**
     * 获取显示标题
     */
    fun getDisplayTitle(): String {
        return if (subtitle != null) {
            "$title - $subtitle"
        } else {
            title
        }
    }
    
    /**
     * 获取最佳描述（优先使用AI优化版本）
     */
    fun getBestDescription(): String? {
        return aiOptimizedDescription ?: description
    }
    
    /**
     * 判断是否需要AI优化
     */
    fun needsAiOptimization(): Boolean {
        return !aiProcessed && description != null && description.isNotBlank()
    }
    
    /**
     * 判断是否过期
     */
    fun checkIfExpired(): Boolean {
        if (validUntil == null) return false
        return Date().after(validUntil)
    }
    
    /**
     * 获取类型显示名称
     */
    fun getTypeDisplayName(): String {
        return when (type) {
            DataType.CERTIFICATE -> "证书"
            DataType.AWARD -> "奖项"
            DataType.VOLUNTEER -> "义工"
            DataType.TRANSCRIPT -> "成绩表"
            DataType.SKILL -> "技能"
            DataType.PROJECT -> "项目"
            DataType.ACTIVITY -> "活动"
            DataType.PUBLICATION -> "发表"
            DataType.COMPETITION -> "竞赛"
            DataType.INTERNSHIP -> "实习"
            DataType.RESEARCH -> "研究"
            DataType.OTHER -> "其他"
        }
    }
    
    /**
     * 获取重要性标签
     */
    fun getImportanceLabel(): String {
        return when (importance) {
            5 -> "⭐⭐⭐⭐⭐ 非常重要"
            4 -> "⭐⭐⭐⭐ 很重要"
            3 -> "⭐⭐⭐ 一般重要"
            2 -> "⭐⭐ 不太重要"
            1 -> "⭐ 可选"
            else -> "未评分"
        }
    }
    
    /**
     * 生成摘要（用于列表显示）
     */
    fun generateSummary(): String {
        val parts = mutableListOf<String>()
        
        parts.add(getDisplayTitle())
        if (organization != null) parts.add(organization)
        if (date != null) parts.add(android.text.format.DateFormat.format("yyyy-MM-dd", date).toString())
        if (grade != null) parts.add(grade)
        if (skillLevel != null) parts.add(skillLevel)
        
        return parts.joinToString(" • ")
    }
}


