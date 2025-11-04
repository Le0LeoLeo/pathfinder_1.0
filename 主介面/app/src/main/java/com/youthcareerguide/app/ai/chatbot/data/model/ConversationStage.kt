package com.youthcareerguide.app.ai.chatbot.data.model

/**
 * 对话阶段枚举
 * 定义用户咨询过程中的不同阶段
 */
enum class ConversationStage(val displayName: String) {
    /**
     * 初始阶段 - 刚开始对话
     */
    INITIAL("初始咨询"),
    
    /**
     * 兴趣探索 - 了解用户的兴趣和爱好
     */
    INTEREST_EXPLORATION("兴趣探索"),
    
    /**
     * 能力评估 - 评估用户的能力和优势
     */
    ABILITY_ASSESSMENT("能力评估"),
    
    /**
     * 目标设定 - 帮助用户设定职业目标
     */
    GOAL_SETTING("目标设定"),
    
    /**
     * 路径规划 - 规划实现目标的路径
     */
    PATH_PLANNING("路径规划"),
    
    /**
     * 行动建议 - 提供具体的行动建议
     */
    ACTION_ADVICE("行动建议"),
    
    /**
     * 面试准备 - 面试相关咨询
     */
    INTERVIEW_PREP("面试准备"),
    
    /**
     * 技能提升 - 技能学习和提升建议
     */
    SKILL_DEVELOPMENT("技能提升"),
    
    /**
     * 职业咨询 - 一般职业相关问题
     */
    CAREER_CONSULTATION("职业咨询"),
    
    /**
     * 学业规划 - 学习和升学规划
     */
    ACADEMIC_PLANNING("学业规划"),
    
    /**
     * 其他 - 其他类型的咨询
     */
    OTHER("其他咨询");
    
    companion object {
        /**
         * 根据消息内容检测对话阶段
         */
        fun detectFromMessage(message: String): ConversationStage {
            val lowerMessage = message.lowercase()
            
            return when {
                // 兴趣相关
                lowerMessage.contains("兴趣") || 
                lowerMessage.contains("喜欢") || 
                lowerMessage.contains("爱好") -> INTEREST_EXPLORATION
                
                // 能力相关
                lowerMessage.contains("擅长") || 
                lowerMessage.contains("能力") || 
                lowerMessage.contains("优势") || 
                lowerMessage.contains("特长") -> ABILITY_ASSESSMENT
                
                // 目标相关
                lowerMessage.contains("目标") || 
                lowerMessage.contains("理想") || 
                lowerMessage.contains("想成为") || 
                lowerMessage.contains("未来") -> GOAL_SETTING
                
                // 规划相关
                lowerMessage.contains("如何") || 
                lowerMessage.contains("怎么") || 
                lowerMessage.contains("规划") || 
                lowerMessage.contains("路径") -> PATH_PLANNING
                
                // 行动相关
                lowerMessage.contains("建议") || 
                lowerMessage.contains("应该") || 
                lowerMessage.contains("需要做") || 
                lowerMessage.contains("下一步") -> ACTION_ADVICE
                
                // 面试相关
                lowerMessage.contains("面试") || 
                lowerMessage.contains("求职") || 
                lowerMessage.contains("简历") -> INTERVIEW_PREP
                
                // 技能相关
                lowerMessage.contains("学习") || 
                lowerMessage.contains("技能") || 
                lowerMessage.contains("培训") || 
                lowerMessage.contains("提升") -> SKILL_DEVELOPMENT
                
                // 学业相关
                lowerMessage.contains("升学") || 
                lowerMessage.contains("大学") || 
                lowerMessage.contains("专业") || 
                lowerMessage.contains("课程") -> ACADEMIC_PLANNING
                
                // 默认为职业咨询
                else -> CAREER_CONSULTATION
            }
        }
        
        /**
         * 获取阶段的引导问题
         */
        fun getGuidingQuestions(stage: ConversationStage): List<String> {
            return when (stage) {
                INITIAL -> listOf(
                    "您目前处于什么阶段？（学生/在职/待业）",
                    "您希望咨询什么方面的职业问题？",
                    "您对未来有什么初步的想法吗？"
                )
                
                INTEREST_EXPLORATION -> listOf(
                    "您平时有什么兴趣爱好？",
                    "什么类型的活动能让您感到快乐和满足？",
                    "您喜欢与人互动的工作，还是更喜欢独立工作？"
                )
                
                ABILITY_ASSESSMENT -> listOf(
                    "您认为自己最擅长什么？",
                    "您在学习或工作中取得过什么成就？",
                    "您的朋友或同学认为您的优势是什么？"
                )
                
                GOAL_SETTING -> listOf(
                    "3-5年后，您希望在哪个领域工作？",
                    "您理想的工作环境是怎样的？",
                    "您希望通过工作实现什么价值？"
                )
                
                PATH_PLANNING -> listOf(
                    "为了实现目标，您认为需要哪些准备？",
                    "您目前具备哪些条件？还缺少什么？",
                    "您对哪些发展路径感兴趣？"
                )
                
                ACTION_ADVICE -> listOf(
                    "您现在最需要解决的问题是什么？",
                    "您计划从什么时候开始行动？",
                    "您需要什么具体的帮助或资源？"
                )
                
                INTERVIEW_PREP -> listOf(
                    "您在准备什么类型的面试？",
                    "您对该职位/行业有多少了解？",
                    "您在面试方面有什么具体的担忧？"
                )
                
                SKILL_DEVELOPMENT -> listOf(
                    "您想要提升哪方面的技能？",
                    "这项技能对您的目标有什么帮助？",
                    "您计划投入多少时间学习？"
                )
                
                CAREER_CONSULTATION -> listOf(
                    "您对哪个行业或职业感兴趣？",
                    "您想了解该职业的哪些方面？",
                    "您有考虑过多个选择吗？"
                )
                
                ACADEMIC_PLANNING -> listOf(
                    "您目前的学业情况如何？",
                    "您对哪些专业方向感兴趣？",
                    "您的升学目标是什么？"
                )
                
                OTHER -> listOf(
                    "请详细描述您的问题",
                    "您希望得到什么样的帮助？"
                )
            }
        }
    }
}
