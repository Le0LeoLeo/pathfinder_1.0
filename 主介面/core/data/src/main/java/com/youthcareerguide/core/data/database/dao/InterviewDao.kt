package com.youthcareerguide.core.data.database.dao

import androidx.room.*
import com.youthcareerguide.core.data.model.InterviewQuestion
import com.youthcareerguide.core.data.model.InterviewResult
import kotlinx.coroutines.flow.Flow

/**
 * 面試相關資料存取物件
 */
@Dao
interface InterviewDao {
    
    // 面試題目相關
    @Query("SELECT * FROM interview_questions WHERE category = :category")
    suspend fun getQuestionsByCategory(category: String): List<InterviewQuestion>
    
    @Query("SELECT * FROM interview_questions WHERE difficulty = :difficulty")
    suspend fun getQuestionsByDifficulty(difficulty: String): List<InterviewQuestion>
    
    @Query("SELECT * FROM interview_questions WHERE category = :category AND difficulty = :difficulty")
    suspend fun getQuestionsByCategoryAndDifficulty(category: String, difficulty: String): List<InterviewQuestion>
    
    @Query("SELECT * FROM interview_questions")
    suspend fun getAllQuestions(): List<InterviewQuestion>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: InterviewQuestion)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<InterviewQuestion>)
    
    // 面試結果相關
    @Query("SELECT * FROM interview_results WHERE userId = :userId ORDER BY completedAt DESC")
    suspend fun getResultsByUserId(userId: String): List<InterviewResult>
    
    @Query("SELECT * FROM interview_results WHERE userId = :userId ORDER BY completedAt DESC")
    fun getResultsByUserIdFlow(userId: String): Flow<List<InterviewResult>>
    
    @Query("SELECT * FROM interview_results WHERE id = :resultId")
    suspend fun getResultById(resultId: String): InterviewResult?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResult(result: InterviewResult)
    
    @Delete
    suspend fun deleteResult(result: InterviewResult)
    
    @Query("DELETE FROM interview_results WHERE userId = :userId")
    suspend fun deleteResultsByUserId(userId: String)
}
