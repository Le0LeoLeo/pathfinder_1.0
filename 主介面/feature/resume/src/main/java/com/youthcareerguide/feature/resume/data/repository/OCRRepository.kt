package com.youthcareerguide.feature.resume.data.repository

import android.content.Context
import com.youthcareerguide.feature.resume.data.dao.OCRResultDao
import com.youthcareerguide.feature.resume.data.entity.OCRResultEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * OCR Repository
 * 管理 OCR 識別結果
 */
class OCRRepository(
    private val context: Context,
    private val ocrDao: OCRResultDao
) {
    
    /**
     * 獲取文件的 OCR 結果
     */
    fun getOCRResultByFileId(fileId: String): Flow<OCRResultEntity?> {
        return ocrDao.getOCRResultByFileIdFlow(fileId)
    }
    
    /**
     * 獲取用戶的所有 OCR 結果
     */
    fun getUserOCRResults(userId: String): Flow<List<OCRResultEntity>> {
        return ocrDao.getAllOCRResults(userId)
    }
    
    /**
     * 更新 OCR 結果
     */
    suspend fun updateOCRResult(ocrResult: OCRResultEntity): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            ocrDao.updateOCRResult(ocrResult)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 用戶修正 OCR 結果
     */
    suspend fun correctOCRResult(
        ocrId: String,
        correctedText: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val ocr = ocrDao.getOCRResultById(ocrId)
                ?: return@withContext Result.failure(Exception("OCR result not found"))
            
            val updated = ocr.copy(
                correctedText = correctedText,
                isCorrected = true,
                correctedAt = System.currentTimeMillis()
            )
            
            ocrDao.updateOCRResult(updated)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 獲取需要修正的 OCR 結果（低信心度）
     */
    suspend fun getLowConfidenceResults(
        userId: String,
        threshold: Double = 0.85
    ): List<OCRResultEntity> = withContext(Dispatchers.IO) {
        ocrDao.getLowConfidenceResults(userId, threshold)
    }
    
    /**
     * 搜尋 OCR 結果
     */
    fun searchOCRResults(
        userId: String,
        keyword: String
    ): Flow<List<OCRResultEntity>> {
        return ocrDao.searchOCRResults(userId, keyword)
    }
    
    /**
     * 刪除 OCR 結果
     */
    suspend fun deleteOCRResult(ocrId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val ocr = ocrDao.getOCRResultById(ocrId)
            if (ocr != null) {
                ocrDao.deleteOCRResult(ocr)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 獲取 OCR 統計
     */
    suspend fun getOCRStatistics(userId: String): OCRStatistics = withContext(Dispatchers.IO) {
        val allResults = ocrDao.getAllOCRResultsOnce(userId)
        
        OCRStatistics(
            totalResults = allResults.size,
            avgConfidence = allResults.map { it.confidence }.average().takeIf { !it.isNaN() } ?: 0.0,
            highConfidence = allResults.count { it.confidence >= 0.90 },
            mediumConfidence = allResults.count { val c = it.confidence; c >= 0.75 && c < 0.90 },
            lowConfidence = allResults.count { it.confidence < 0.75 },
            withCorrections = allResults.count { it.isCorrected },
            avgProcessingTime = allResults.map { it.processingTimeMs }.average().takeIf { !it.isNaN() } ?: 0.0
        )
    }
    
    /**
     * OCR 統計數據
     */
    data class OCRStatistics(
        val totalResults: Int,
        val avgConfidence: Double,
        val highConfidence: Int,
        val mediumConfidence: Int,
        val lowConfidence: Int,
        val withCorrections: Int,
        val avgProcessingTime: Double
    )
}

