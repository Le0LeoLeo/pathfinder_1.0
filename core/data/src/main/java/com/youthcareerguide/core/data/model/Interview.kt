package com.youthcareerguide.core.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

/**
 * 面試題目模型
 */
@Entity(tableName = "interview_questions")
@Parcelize
data class InterviewQuestion(
    @PrimaryKey val id: String,
    val category: String, // 題目分類
    val question: String,
    val type: QuestionType,
    val options: String? = null, // 選擇題選項 (JSON string)
    val correctAnswer: String? = null, // 正確答案
    val explanation: String? = null, // 解釋說明
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val timeLimit: Int = 60 // 時間限制（秒）
) : Parcelable

/**
 * 題目類型
 */
enum class QuestionType {
    MULTIPLE_CHOICE, // 選擇題
    TRUE_FALSE, // 是非題
    OPEN_ENDED, // 開放式問題
    SCENARIO // 情境題
}

/**
 * 難度等級
 */
enum class Difficulty {
    EASY,
    MEDIUM,
    HARD
}

/**
 * 面試測試結果
 */
@Entity(tableName = "interview_results")
@Parcelize
data class InterviewResult(
    @PrimaryKey val id: String,
    val userId: String,
    val testId: String,
    val score: Int,
    val totalQuestions: Int,
    val correctAnswers: Int,
    val timeSpent: Long, // 花費時間（毫秒）
    val completedAt: Long = System.currentTimeMillis(),
    val answers: String = "" // JSON string
) : Parcelable

/**
 * 答案記錄
 */
@Parcelize
data class Answer(
    val questionId: String,
    val userAnswer: String,
    val isCorrect: Boolean,
    val timeSpent: Long
) : Parcelable
