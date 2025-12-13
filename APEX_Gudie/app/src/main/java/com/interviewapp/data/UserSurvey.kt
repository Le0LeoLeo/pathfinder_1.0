package com.interviewapp.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 用户调查数据类
 * 用于收集用户背景信息，供AI生成个性化面试问题
 */
@Parcelize
data class UserSurvey(
    val name: String = "",
    val profession: String = "",           // 专业/职业
    val experience: String = "",           // 工作经验
    val education: String = "",            // 教育背景
    val skills: String = "",               // 技能特长
    val targetPosition: String = "",       // 目标职位
    val companyType: String = "",          // 公司类型偏好
    val interviewType: String = "",        // 面试类型
    val difficulty: String = "",           // 难度偏好
    val focusAreas: String = ""            // 重点关注的领域
) : Parcelable {
    
    /**
     * 检查调查是否完整
     */
    fun isComplete(): Boolean {
        return name.isNotEmpty() && 
               profession.isNotEmpty() && 
               experience.isNotEmpty() &&
               targetPosition.isNotEmpty()
    }
    
    /**
     * 获取调查完成度百分比
     */
    fun getCompletionPercentage(): Int {
        val totalFields = 10
        var completedFields = 0
        
        if (name.isNotEmpty()) completedFields++
        if (profession.isNotEmpty()) completedFields++
        if (experience.isNotEmpty()) completedFields++
        if (education.isNotEmpty()) completedFields++
        if (skills.isNotEmpty()) completedFields++
        if (targetPosition.isNotEmpty()) completedFields++
        if (companyType.isNotEmpty()) completedFields++
        if (interviewType.isNotEmpty()) completedFields++
        if (difficulty.isNotEmpty()) completedFields++
        if (focusAreas.isNotEmpty()) completedFields++
        
        return (completedFields * 100) / totalFields
    }
    
    /**
     * 生成AI提示词
     */
    fun generateAIPrompt(language: InterviewLanguage = InterviewLanguage.MANDARIN): String {
        return if (language.isEnglish) {
            buildString {
                appendLine("Candidate background:")
                appendLine("Name: $name")
                appendLine("Major/Profession: $profession")
                appendLine("Work Experience: $experience")
                appendLine("Education: $education")
                appendLine("Key Skills: $skills")
                appendLine("Target Position: $targetPosition")
                appendLine("Preferred Company Type: $companyType")
                appendLine("Interview Type: $interviewType")
                appendLine("Difficulty Preference: $difficulty")
                appendLine("Focus Areas: $focusAreas")
                appendLine()
                appendLine("Please craft personalized interview questions that:")
                appendLine("1. Match the candidate's professional background and experience level.")
                appendLine("2. Align with the requirements of the target role.")
                appendLine("3. Balance difficulty according to the candidate's preference.")
                appendLine("4. Cover the focus areas the candidate cares about most.")
                appendLine("5. Progress gradually from foundational to in-depth topics.")
            }
        } else {
            buildString {
                appendLine("用户背景信息：")
                appendLine("姓名：$name")
                appendLine("专业/职业：$profession")
                appendLine("工作经验：$experience")
                appendLine("教育背景：$education")
                appendLine("技能特长：$skills")
                appendLine("目标职位：$targetPosition")
                appendLine("公司类型偏好：$companyType")
                appendLine("面试类型：$interviewType")
                appendLine("难度偏好：$difficulty")
                appendLine("重点关注领域：$focusAreas")
                appendLine()
                appendLine("请根据以上信息生成个性化的面试问题，问题应该：")
                appendLine("1. 针对用户的专业背景和经验水平")
                appendLine("2. 符合目标职位的要求")
                appendLine("3. 难度适中，符合用户偏好")
                appendLine("4. 涵盖用户关注的领域")
                appendLine("5. 循序渐进，从基础到深入")
            }
        }
    }
}

