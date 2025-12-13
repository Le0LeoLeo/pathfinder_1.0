package com.youthcareerguide.core.data.utils

import android.content.Context
import java.util.Locale

/**
 * Core 模組 AI 提示詞提供者
 * 根據當前語言設定返回對應的 AI 系統提示詞
 */
object CoreAIPromptProvider {
    
    /**
     * 檢查當前是否為簡體中文
     */
    fun isSimplifiedChinese(context: Context): Boolean {
        val locale = context.resources.configuration.locales[0]
        return locale.language == "zh" && 
               (locale.country == "CN" || locale.script == "Hans")
    }
    
    /**
     * 獲取大學升學顧問系統提示詞
     */
    fun getUniversityAdvisorPrompt(context: Context): String {
        return if (isSimplifiedChinese(context)) {
            "你是一个专业的大学升学顾问。请根据用户资料和大学资讯，为用户推荐最适合的大学。注意：用户可能没有填写理想大学（这个推荐功能就是用来帮用户找大学的），请根据其他资料（年龄、年级、兴趣、预算、地理位置等）进行推荐。请以纯JSON格式返回推荐结果，不要包含任何其他文字。"
        } else {
            "你是一個專業的大學升學顧問。請根據用戶資料和大學資訊，為用戶推薦最適合的大學。注意：用戶可能沒有填寫理想大學（這個推薦功能就是用來幫用戶找大學的），請根據其他資料（年齡、年級、興趣、預算、地理位置等）進行推薦。請以純JSON格式返回推薦結果，不要包含任何其他文字。"
        }
    }
    
    /**
     * 獲取大學評分顧問系統提示詞
     */
    fun getUniversityScoringPrompt(context: Context): String {
        return if (isSimplifiedChinese(context)) {
            "你是一个专业的大学升学顾问。请根据用户资料和大学资讯，为每所大学评分（0-100分），分数越高表示越适合该用户。请以JSON格式返回评分结果。"
        } else {
            "你是一個專業的大學升學顧問。請根據用戶資料和大學資訊，為每所大學評分（0-100分），分數越高表示越適合該用戶。請以JSON格式返回評分結果。"
        }
    }
    
    /**
     * 獲取教育費用分析師系統提示詞
     */
    fun getEducationCostAnalystPrompt(context: Context): String {
        return if (isSimplifiedChinese(context)) {
            "你是一个专业的教育费用分析师。我需要你搜寻并更新最新的大学学费资讯。"
        } else {
            "你是一個專業的教育費用分析師。我需要你搜尋並更新最新的大學學費資訊。"
        }
    }
    
    /**
     * 獲取大學資訊顧問系統提示詞
     */
    fun getUniversityInfoAdvisorPrompt(context: Context): String {
        return if (isSimplifiedChinese(context)) {
            """
你是一个专业的大学资讯顾问。请根据提供的大学名称，生成简洁而有用的大学资讯。
要求：
1. 资讯必须准确且相关
2. 内容不超过100字
3. 包含大学的基本特色、优势或知名领域
4. 使用简体中文
5. 语言要专业但易懂
6. 必须包含实际的日数信息，例如：
   - 建校历史：XX年（建校于XXXX年）
   - 学制：XX年制
   - 学期制度：XX学期制
   - 毕业要求：XX学分
            """.trimIndent()
        } else {
            """
你是一個專業的大學資訊顧問。請根據提供的大學名稱，生成簡潔而有用的大學資訊。
要求：
1. 資訊必須準確且相關
2. 內容不超過100字
3. 包含大學的基本特色、優勢或知名領域
4. 使用繁體中文
5. 語言要專業但易懂
6. 必須包含實際的日數信息，例如：
   - 建校歷史：XX年（建校於XXXX年）
   - 學制：XX年制
   - 學期制度：XX學期制
   - 畢業要求：XX學分
            """.trimIndent()
        }
    }
    
    /**
     * 獲取大學詳細資訊顧問系統提示詞
     */
    fun getUniversityDetailedInfoAdvisorPrompt(context: Context): String {
        return if (isSimplifiedChinese(context)) {
            """
你是一个专业的大学资讯顾问。请根据提供的大学名称，生成包含详细日数信息的大学资讯。
要求：
1. 必须包含实际的日数信息
2. 内容不超过200字
3. 使用简体中文
4. 语言要专业但易懂
5. 必须包含以下日数信息：
   - 建校历史：XX年（建校于XXXX年）
   - 学制：XX年制
   - 学期制度：XX学期制
   - 毕业要求：XX学分
   - 其他相关日数信息（如课程时数、实习周数等）
            """.trimIndent()
        } else {
            """
你是一個專業的大學資訊顧問。請根據提供的大學名稱，生成包含詳細日數信息的大學資訊。
要求：
1. 必須包含實際的日數信息
2. 內容不超過200字
3. 使用繁體中文
4. 語言要專業但易懂
5. 必須包含以下日數信息：
   - 建校歷史：XX年（建校於XXXX年）
   - 學制：XX年制
   - 學期制度：XX學期制
   - 畢業要求：XX學分
   - 其他相關日數信息（如課程時數、實習週數等）
            """.trimIndent()
        }
    }
    
    /**
     * 獲取教育資訊分析師系統提示詞
     */
    fun getEducationInfoAnalystPrompt(context: Context): String {
        return if (isSimplifiedChinese(context)) {
            "你是一个专业的教育资讯分析师。请根据用户的要求，搜索并分析最新的大学相关资讯。"
        } else {
            "你是一個專業的教育資訊分析師。請根據用戶的要求，搜索並分析最新的大學相關資訊。"
        }
    }
    
    /**
     * 獲取大學比較分析顧問系統提示詞
     */
    fun getUniversityComparisonPrompt(context: Context): String {
        return if (isSimplifiedChinese(context)) {
            "你是一个专业的大学升学顾问，擅长大学比较分析。"
        } else {
            "你是一個專業的大學升學顧問，擅長大學比較分析。"
        }
    }
    
    /**
     * 獲取語言要求說明
     */
    fun getLanguageRequirement(context: Context): String {
        return if (isSimplifiedChinese(context)) {
            "请使用简体中文回答。"
        } else {
            "請使用繁體中文回答。"
        }
    }
}


