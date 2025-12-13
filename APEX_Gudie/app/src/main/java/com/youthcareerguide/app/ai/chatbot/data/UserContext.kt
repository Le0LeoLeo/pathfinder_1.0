package com.youthcareerguide.app.ai.chatbot.data

/**
 * 用戶上下文數據
 * 用於 AI 助手提供個性化建議
 */
data class UserContext(
    val userId: String = "default_user",
    
    // MBTI 性格測試結果
    val mbtiType: String? = null,  // 例如 "INTJ"
    val mbtiScores: MBTIScores? = null,
    
    // 興趣愛好
    val interests: String? = null,  // 用戶填寫的興趣
    val idealUniversity: String? = null,  // 理想大學
    
    // 基本信息
    val name: String? = null,
    val age: Int? = null,
    val gradeLevel: String? = null,  // 年級
    
    // 履歷數據統計
    val certificateCount: Int = 0,
    val awardCount: Int = 0,
    val volunteerHours: Int = 0,
    val gradeReportCount: Int = 0,
    
    // 履歷亮點（用於 AI 分析）
    val topCertificates: List<String> = emptyList(),
    val topAwards: List<String> = emptyList(),
    val volunteerActivities: List<String> = emptyList()
) {
    /**
     * 構建用戶背景描述（用於 AI 提示詞）
     */
    fun buildUserBackgroundPrompt(): String {
        val parts = mutableListOf<String>()
        
        // 基本信息
        if (!name.isNullOrBlank() || age != null || !gradeLevel.isNullOrBlank()) {
            val basicInfo = buildString {
                if (!name.isNullOrBlank()) append("姓名：$name")
                if (age != null) append("，年齡：$age 歲")
                if (!gradeLevel.isNullOrBlank()) append("，年級：$gradeLevel")
            }
            parts.add("【基本信息】\n$basicInfo")
        }
        
        // MBTI 性格
        if (!mbtiType.isNullOrBlank()) {
            val mbtiInfo = buildString {
                appendLine("類型：$mbtiType")
                mbtiScores?.let { scores ->
                    appendLine("- 外向 (E) ${scores.eScore}% vs 內向 (I) ${scores.iScore}%")
                    appendLine("- 實感 (S) ${scores.sScore}% vs 直覺 (N) ${scores.nScore}%")
                    appendLine("- 思考 (T) ${scores.tScore}% vs 情感 (F) ${scores.fScore}%")
                    appendLine("- 判斷 (J) ${scores.jScore}% vs 知覺 (P) ${scores.pScore}%")
                }
            }
            parts.add("【MBTI 性格類型】\n$mbtiInfo")
        }
        
        // 興趣和目標
        if (!interests.isNullOrBlank() || !idealUniversity.isNullOrBlank()) {
            val interestInfo = buildString {
                if (!interests.isNullOrBlank()) appendLine("興趣愛好：$interests")
                if (!idealUniversity.isNullOrBlank()) appendLine("理想大學：$idealUniversity")
            }
            parts.add("【興趣與目標】\n$interestInfo")
        }
        
        // 履歷成就
        if (certificateCount > 0 || awardCount > 0 || volunteerHours > 0 || gradeReportCount > 0) {
            val achievementInfo = buildString {
                appendLine("證書：$certificateCount 張")
                appendLine("獎狀：$awardCount 個")
                appendLine("義工時數：$volunteerHours 小時")
                appendLine("成績記錄：$gradeReportCount 份")
                
                if (topCertificates.isNotEmpty()) {
                    appendLine("\n主要證書：")
                    topCertificates.take(3).forEach { appendLine("• $it") }
                }
                
                if (topAwards.isNotEmpty()) {
                    appendLine("\n主要獎項：")
                    topAwards.take(3).forEach { appendLine("• $it") }
                }
                
                if (volunteerActivities.isNotEmpty()) {
                    appendLine("\n義工活動：")
                    volunteerActivities.take(3).forEach { appendLine("• $it") }
                }
            }
            parts.add("【履歷成就】\n$achievementInfo")
        }
        
        return if (parts.isNotEmpty()) {
            """
=== 用戶背景資料 ===

${parts.joinToString("\n\n")}

===

⚠️ 重要：請根據以上用戶的具體情況提供個性化建議，不要泛泛而談。
            """.trimIndent()
        } else {
            ""
        }
    }
    
    /**
     * 是否有足夠的數據進行個性化分析
     */
    fun hasEnoughData(): Boolean {
        return !mbtiType.isNullOrBlank() || 
               !interests.isNullOrBlank() || 
               certificateCount > 0 || 
               awardCount > 0
    }
}

/**
 * MBTI 分數詳情
 */
data class MBTIScores(
    val eScore: Int,  // Extraversion
    val iScore: Int,  // Introversion
    val sScore: Int,  // Sensing
    val nScore: Int,  // Intuition
    val tScore: Int,  // Thinking
    val fScore: Int,  // Feeling
    val jScore: Int,  // Judging
    val pScore: Int   // Perceiving
)




