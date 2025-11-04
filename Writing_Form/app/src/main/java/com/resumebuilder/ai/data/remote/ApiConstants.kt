package com.resumebuilder.ai.data.remote

/**
 * API常量配置
 */
object ApiConstants {
    // 百度OCR配置
    const val BAIDU_API_KEY = "MzakylxwMs22DzBMokLqZvAN"
    const val BAIDU_SECRET_KEY = "FvFP2IZMErVOMyXqgQEXKDUdA9RFbG75"
    const val BAIDU_OCR_BASE_URL = "https://aip.baidubce.com/"
    const val BAIDU_TOKEN_URL = "oauth/2.0/token"
    const val BAIDU_OCR_ACCURATE_URL = "rest/2.0/ocr/v1/accurate_basic"
    
    // DeepSeek配置
    const val DEEPSEEK_API_KEY = "sk-ea13fc4a7efe4bb786a3fc0c28bae6ce"
    const val DEEPSEEK_BASE_URL = "https://api.deepseek.com/"
    const val DEEPSEEK_CHAT_ENDPOINT = "v1/chat/completions"
    
    // AI分析提示词
    val AI_ANALYSIS_PROMPT = """
        请分析以下履历内容，提取关键信息并以JSON格式返回。
        
        需要提取的字段：
        - name: 姓名
        - email: 电子邮件
        - phone: 电话
        - education: 教育背景（数组，包含学校、专业、学位、时间）
        - workExperience: 工作经验（数组，包含公司、职位、时间、职责描述）
        - skills: 技能列表（数组）
        - achievements: 成就/荣誉（数组）
        - projects: 项目经验（数组，包含项目名称、描述、技术栈）
        - summary: 个人简介/总结
        - suggestions: 改进建议（数组）
        
        请确保返回标准的JSON格式，如果某些信息缺失，使用空字符串或空数组。
        同时提供3-5条改进建议，使履历更具吸引力。
        
        履历内容：
    """.trimIndent()
}

