package com.youthcareerguide.core.data.datasource

import com.youthcareerguide.core.data.model.*
// import javax.inject.Inject
// import javax.inject.Singleton

/**
 * 模擬資料來源
 * 提供假資料用於開發和測試
 * 注意：為了簡化 Room 數據庫配置，複雜類型已轉換為 JSON 字符串
 */
// @Singleton
class MockDataSource /* @Inject constructor() */ {
    
    /**
     * 獲取模擬面試題目
     */
    fun getMockInterviewQuestions(): List<InterviewQuestion> {
        return listOf(
            InterviewQuestion(
                id = "1",
                category = "基本常識",
                question = "請簡短自我介紹",
                type = QuestionType.OPEN_ENDED,
                difficulty = Difficulty.EASY,
                timeLimit = 120,
                explanation = "自我介紹應該包含姓名、背景、興趣和目標"
            ),
            InterviewQuestion(
                id = "2",
                category = "基本常識",
                question = "為什麼想要這份工作？",
                type = QuestionType.OPEN_ENDED,
                difficulty = Difficulty.MEDIUM,
                timeLimit = 90,
                explanation = "應該展現對公司和職位的了解"
            )
        )
    }
    
    /**
     * 獲取模擬面試結果
     */
    fun getMockInterviewResults(): List<InterviewResult> {
        return listOf(
            InterviewResult(
                id = "1",
                userId = "user1",
                testId = "test1",
                score = 85,
                totalQuestions = 10,
                correctAnswers = 8,
                timeSpent = 1200000,
                answers = """[{"questionId":"1","userAnswer":"我是...","isCorrect":true,"timeSpent":60000}]"""
            )
        )
    }
    
    /**
     * 獲取模擬用戶資料
     */
    fun getMockUsers(): List<User> {
        return listOf(
            User(
                id = "user1",
                name = "張三",
                age = 18,
                grade = 12,
                interests = """["程式設計","數學","科學"]""",
                dreamUniversity = """["國立台灣大學","清華大學"]""",
                phone = "0912345678"
            )
        )
    }
    
    /**
     * 獲取模擬大學資料
     */
    fun getMockUniversities(): List<University> {
        return listOf(
            University(
                name = "國立台灣大學",
                city = "台北市",
                ranking = 1,
                tuition = 50000
            ),
            University(
                name = "國立清華大學",
                city = "新竹市",
                ranking = 2,
                tuition = 48000
            )
        )
    }
    
    /**
     * 獲取模擬履歷資料
     */
    fun getMockResumes(): List<Resume> {
        return listOf(
            Resume(
                id = "1",
                userId = "user1",
                title = "軟體工程師履歷",
                personalInfo = """{"name":"張三","email":"zhang@example.com","phone":"0912345678"}""",
                education = """[{"school":"國立台灣大學","degree":"學士","major":"資訊工程"}]""",
                experience = """[{"company":"ABC公司","position":"實習生","description":"參與軟體開發"}]""",
                skills = """[{"name":"Java","level":"INTERMEDIATE"},{"name":"Python","level":"BEGINNER"}]""",
                projects = """[{"name":"個人網站","description":"使用React開發的個人作品集"}]""",
                achievements = """[{"title":"程式設計競賽第一名","date":"2024-01"}]"""
            )
        )
    }
}