package com.youthcareerguide.feature.resume.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.youthcareerguide.feature.resume.data.entity.AIAnalysisEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * AI分析 Worker
 * 负责对OCR文本进行AI分析
 */
class AIAnalysisWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            // 获取输入参数
            val fileId = inputData.getString("FILE_ID") ?: return@withContext Result.failure()
            val userId = inputData.getString("USER_ID") ?: return@withContext Result.failure()
            val ocrText = inputData.getString("OCR_TEXT") ?: ""
            
            // 获取上下文信息
            val contextMap = mutableMapOf<String, String>()
            inputData.keyValueMap.forEach { (key, value) ->
                if (key.startsWith("CONTEXT_")) {
                    contextMap[key.removePrefix("CONTEXT_")] = value.toString()
                }
            }
            
            // 更新状态
            updateAnalysisStatus(fileId, "analyzing")
            
            // 执行AI分析
            val analysisResult = performAIAnalysis(ocrText, contextMap)
            
            // 保存分析结果
            saveAnalysisResult(fileId, userId, analysisResult)
            
            // 更新状态
            updateAnalysisStatus(fileId, "completed")
            
            Result.success(
                workDataOf(
                    "FILE_ID" to fileId,
                    "ANALYSIS_ID" to analysisResult.id,
                    "SCORE" to analysisResult.reasonabilityScore
                )
            )
        } catch (e: Exception) {
            e.printStackTrace()
            
            inputData.getString("FILE_ID")?.let { fileId ->
                updateAnalysisStatus(fileId, "failed")
            }
            
            if (runAttemptCount < 3) {
                Result.retry()
            } else {
                Result.failure(
                    workDataOf("ERROR" to (e.message ?: "Unknown error"))
                )
            }
        }
    }
    
    /**
     * 执行AI分析
     * TODO: 集成实际的AI服务（如DeepSeek、GPT等）
     */
    private suspend fun performAIAnalysis(
        text: String,
        contextMap: Map<String, String>
    ): AnalysisResult {
        return withContext(Dispatchers.IO) {
            // 模拟AI分析处理时间
            kotlinx.coroutines.delay(3000)
            
            // 分析文本内容
            val issues = mutableListOf<String>()
            val suggestions = mutableListOf<String>()
            
            // 简单的规则检查（实际应该调用AI API）
            if (text.length < 50) {
                issues.add("内容过短")
                suggestions.add("建议补充更多详细信息")
            }
            
            if (!text.contains("成绩") && !text.contains("奖项") && !text.contains("活动")) {
                issues.add("缺少关键信息")
                suggestions.add("建议添加学业成绩、奖项或活动经历")
            }
            
            // 计算合理性评分
            val score = calculateReasonabilityScore(text, issues)
            
            AnalysisResult(
                id = UUID.randomUUID().toString(),
                reasonabilityScore = score,
                issues = issues,
                suggestions = suggestions,
                category = determineCategory(text),
                hasLogicError = issues.contains("逻辑错误"),
                hasExaggeration = checkExaggeration(text)
            )
        }
    }
    
    /**
     * 计算合理性评分
     */
    private fun calculateReasonabilityScore(text: String, issues: List<String>): Double {
        var score = 100.0
        
        // 根据问题数量扣分
        score -= issues.size * 10
        
        // 根据文本长度调整
        when {
            text.length < 50 -> score -= 20
            text.length < 100 -> score -= 10
            text.length > 500 -> score += 10
        }
        
        return score.coerceIn(0.0, 100.0)
    }
    
    /**
     * 确定内容类别
     */
    private fun determineCategory(text: String): String {
        return when {
            text.contains("奖项") || text.contains("获奖") -> "award"
            text.contains("志愿") || text.contains("志工") -> "volunteer"
            text.contains("竞赛") || text.contains("比赛") -> "competition"
            text.contains("活动") || text.contains("社团") -> "activity"
            text.contains("成绩") || text.contains("学业") -> "academic"
            else -> "other"
        }
    }
    
    /**
     * 检查是否有夸大内容
     */
    private fun checkExaggeration(text: String): Boolean {
        val exaggerationKeywords = listOf(
            "第一名", "最佳", "完美", "史无前例", 
            "100%", "全国冠军", "世界级"
        )
        
        return exaggerationKeywords.any { text.contains(it) }
    }
    
    /**
     * 保存分析结果
     */
    private suspend fun saveAnalysisResult(
        fileId: String,
        userId: String,
        result: AnalysisResult
    ) {
        val entity = AIAnalysisEntity(
            analysisId = result.id,
            ocrId = "", // TODO: Get from OCR result
            fileId = fileId,
            userId = userId,
            reasonabilityScore = result.reasonabilityScore.toInt(),
            issues = result.issues.joinToString(";"),
            suggestions = result.suggestions.joinToString(";"),
            overallAssessment = "AI分析完成",
            assessmentCategory = result.category,
            hasLogicError = result.hasLogicError,
            hasExaggeration = result.hasExaggeration,
            aiModel = "DeepSeek"
        )
        
        // TODO: 通过依赖注入保存到数据库
        // aiAnalysisDao.insertAnalysis(entity)
    }
    
    /**
     * 更新分析状态
     */
    private suspend fun updateAnalysisStatus(fileId: String, status: String) {
        // TODO: 更新文件的AI分析状态
        // fileDao.updateAIAnalysisStatus(fileId, status)
    }
    
    /**
     * 分析结果数据类
     */
    data class AnalysisResult(
        val id: String,
        val reasonabilityScore: Double,
        val issues: List<String>,
        val suggestions: List<String>,
        val category: String,
        val hasLogicError: Boolean,
        val hasExaggeration: Boolean
    )
}







