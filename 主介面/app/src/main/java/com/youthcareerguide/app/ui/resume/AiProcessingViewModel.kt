package com.youthcareerguide.app.ui.resume

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.app.data.dao.ResumeDao
import com.youthcareerguide.app.data.model.*
import com.youthcareerguide.app.di.DocumentResumeDaoQualifier
import com.youthcareerguide.app.ui.resume.utils.DeepSeekAiService
import com.youthcareerguide.core.data.session.UserSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

/**
 * AI處理 ViewModel
 * 使用Hilt依賴注入和Room數據庫保存提取的數據
 */
@HiltViewModel
class AiProcessingViewModel @Inject constructor(
    @DocumentResumeDaoQualifier private val resumeDao: ResumeDao // 注入ResumeDao用於保存數據
) : ViewModel() {

    private val aiService = DeepSeekAiService() // DeepSeek AI服務

    private val _processingResult = MutableLiveData<ProcessingResult>()
    val processingResult: LiveData<ProcessingResult> = _processingResult
    
    private val _saveResult = MutableLiveData<SaveResult>() // 保存結果的LiveData
    val saveResult: LiveData<SaveResult> = _saveResult

    private var extractedData: Map<String, Any> = emptyMap() // 存儲提取的數據
    private var currentFileType: String = "" // 當前文件類型

    // 從UserSession獲取當前用戶ID
    private val currentUserId: String
        get() = UserSession.getCurrentUserId() ?: "default_user"

    /**
     * 使用AI處理文字內容
     */
    fun processWithAi(text: String, fileType: String) {
        currentFileType = fileType // 保存文件類型
        
        viewModelScope.launch {
            try {
                _processingResult.value = ProcessingResult.Loading
                
                val result = aiService.processText(text, fileType)
                
                when (result) {
                    is DeepSeekAiService.AiResult.Success -> {
                        extractedData = result.data
                        _processingResult.value = ProcessingResult.Success(extractedData)
                    }
                    is DeepSeekAiService.AiResult.Error -> {
                        _processingResult.value = ProcessingResult.Error(result.message)
                    }
                }
            } catch (e: Exception) {
                _processingResult.value = ProcessingResult.Error(e.message ?: "AI處理失敗")
            }
        }
    }

    /**
     * 保存提取的數據到數據庫
     * 根據文件類型保存為對應的實體
     */
    fun saveToDatabase() {
        viewModelScope.launch {
            try {
                _saveResult.value = SaveResult.Loading
                
                when (currentFileType) {
                    "證書" -> saveCertificate()
                    "獎狀" -> saveAward()
                    "成績表" -> saveGradeReport()
                    else -> {
                        _saveResult.value = SaveResult.Error("不支持的文件類型: $currentFileType")
                        return@launch
                    }
                }
                
                _saveResult.value = SaveResult.Success("數據已成功保存到履歷！")
            } catch (e: Exception) {
                _saveResult.value = SaveResult.Error("保存失敗: ${e.message}")
                android.util.Log.e("AiProcessingViewModel", "保存數據失敗", e)
            }
        }
    }
    
    /**
     * 保存證書數據
     */
    private suspend fun saveCertificate() {
        // 記錄AI返回的所有字段，便於調試
        android.util.Log.d("AiProcessingViewModel", "AI返回的證書數據: $extractedData")
        
        // 提取證書名稱（按照AI提示詞中定義的字段順序）
        // AI返回字段：certificate_name, student_name, skill_name, issuing_organization, issue_date, validity_period, description
        val certificateName = extractedData["certificate_name"]?.toString()?.trim()
                             ?: extractedData["certificateName"]?.toString()?.trim()
                             ?: extractedData["title"]?.toString()?.trim()
                             ?: ""
        
        // 提取頒發機構
        val organization = extractedData["issuing_organization"]?.toString()?.trim()
                          ?: extractedData["issuingOrganization"]?.toString()?.trim()
                          ?: extractedData["organization"]?.toString()?.trim()
                          ?: ""
        
        // 提取等級/技能名稱
        val grade = extractedData["grade"]?.toString()?.trim()
                   ?: extractedData["skill_name"]?.toString()?.trim()
                   ?: extractedData["level"]?.toString()?.trim()
                   ?: ""
        
        // 提取日期
        val dateStr = extractedData["issue_date"]?.toString()?.trim()
                     ?: extractedData["issueDate"]?.toString()?.trim()
                     ?: extractedData["date"]?.toString()?.trim()
                     ?: ""
        
        // 數據驗證：如果關鍵信息缺失，拋出異常
        if (certificateName.isBlank() || certificateName == "未知證書" || certificateName == "null") {
            android.util.Log.e("AiProcessingViewModel", "證書名稱為空或無效: '$certificateName'")
            android.util.Log.e("AiProcessingViewModel", "完整數據: $extractedData")
            
            throw IllegalStateException(
                "AI無法識別證書名稱，請手動輸入。\n" +
                "已識別的其他信息：\n" +
                "- 頒發機構: ${if (organization.isNotBlank()) organization else "未識別"}\n" +
                "- 技能/等級: ${if (grade.isNotBlank()) grade else "未識別"}\n" +
                "- 日期: ${if (dateStr.isNotBlank()) dateStr else "未識別"}\n\n" +
                "建議：\n" +
                "1. 確保圖片清晰\n" +
                "2. 證書名稱文字完整可見\n" +
                "3. 或直接使用手動輸入功能"
            )
        }
        
        if (organization.isBlank() || organization == "未知機構" || organization == "null") {
            android.util.Log.e("AiProcessingViewModel", "頒發機構為空或無效: '$organization'")
            
            throw IllegalStateException(
                "AI無法識別頒發機構，請手動輸入。\n" +
                "已識別的信息：\n" +
                "- 證書名稱: $certificateName\n" +
                "- 技能/等級: ${if (grade.isNotBlank()) grade else "未識別"}\n\n" +
                "提示：請確保頒發單位信息清晰可見"
            )
        }
        
        val certificate = Certificate(
            id = "cert_${UUID.randomUUID()}", // 生成唯一ID
            userId = currentUserId,
            certificateName = certificateName,
            issuingOrganization = organization,
            issueDate = parseDate(dateStr),
            grade = if (grade.isNotBlank()) grade else "合格",
            filePath = "", // 文件路徑可選
            extractedText = extractedData.toString(),
            createdAt = Date(),
            updatedAt = Date()
        )
        
        resumeDao.insertCertificate(certificate)
        android.util.Log.d("AiProcessingViewModel", "✅ 證書保存成功: ${certificate.certificateName} - ${certificate.issuingOrganization}")
    }
    
    /**
     * 保存獎狀數據
     */
    private suspend fun saveAward() {
        // 記錄AI返回的所有字段，便於調試
        android.util.Log.d("AiProcessingViewModel", "AI返回的獎狀數據: $extractedData")
        
        // 提取獎項名稱（按照AI提示詞中定義的字段順序）
        // AI返回字段：title, student_name, achievement_type, award_level, organization, date, description
        // 優先使用 achievement_type，因為 title 可能只是 "獎狀" 這樣的文件類型
        val titleField = extractedData["title"]?.toString()?.trim() ?: ""
        val achievementField = extractedData["achievement_type"]?.toString()?.trim() ?: ""
        
        val awardName = when {
            achievementField.isNotBlank() && achievementField != "獎狀" -> achievementField
            titleField.isNotBlank() && titleField != "獎狀" -> titleField
            else -> extractedData["awardName"]?.toString()?.trim()
                   ?: extractedData["award_name"]?.toString()?.trim()
                   ?: ""
        }
        
        // 提取頒獎機構
        val organization = extractedData["organization"]?.toString()?.trim()
                          ?: extractedData["issuingOrganization"]?.toString()?.trim()
                          ?: extractedData["issuing_organization"]?.toString()?.trim()
                          ?: ""
        
        // 提取獎項等級
        val level = extractedData["award_level"]?.toString()?.trim()
                   ?: extractedData["level"]?.toString()?.trim() 
                   ?: ""
        
        // 提取日期
        val dateStr = extractedData["date"]?.toString()?.trim()
                     ?: extractedData["awardDate"]?.toString()?.trim()
                     ?: extractedData["award_date"]?.toString()?.trim()
                     ?: ""
        
        // 提取描述
        val description = extractedData["description"]?.toString()?.trim() 
                         ?: extractedData["achievement_type"]?.toString()?.trim()
                         ?: ""
        
        // 記錄提取結果
        android.util.Log.d("AiProcessingViewModel", """
            ===== 獎狀數據提取結果 =====
            獎項名稱: '$awardName'
            頒獎機構: '$organization'
            獎項等級: '$level'
            日期字符串: '$dateStr'
            描述: '$description'
            ===========================
        """.trimIndent())
        
        // 數據驗證：如果關鍵信息缺失，拋出異常
        if (awardName.isBlank() || awardName == "未知獎項" || awardName == "null") {
            // 記錄詳細的調試信息
            android.util.Log.e("AiProcessingViewModel", "獎項名稱為空或無效: '$awardName'")
            android.util.Log.e("AiProcessingViewModel", "完整數據: $extractedData")
            
            throw IllegalStateException(
                "AI無法識別獎項名稱，請手動輸入。\n" +
                "已識別的其他信息：\n" +
                "- 頒獎機構: ${if (organization.isNotBlank()) organization else "未識別"}\n" +
                "- 獎項等級: ${if (level.isNotBlank()) level else "未識別"}\n" +
                "- 日期: ${if (dateStr.isNotBlank()) dateStr else "未識別"}\n\n" +
                "建議：\n" +
                "1. 確保圖片清晰\n" +
                "2. 獎項名稱文字完整可見\n" +
                "3. 或直接使用手動輸入功能"
            )
        }
        
        if (organization.isBlank() || organization == "未知機構" || organization == "null") {
            android.util.Log.e("AiProcessingViewModel", "頒獎機構為空或無效: '$organization'")
            
            throw IllegalStateException(
                "AI無法識別頒獎機構，請手動輸入。\n" +
                "已識別的信息：\n" +
                "- 獎項名稱: $awardName\n" +
                "- 獎項等級: ${if (level.isNotBlank()) level else "未識別"}\n\n" +
                "提示：請確保頒獎單位信息清晰可見"
            )
        }
        
        val award = Award(
            id = "award_${UUID.randomUUID()}", // 生成唯一ID
            userId = currentUserId,
            awardName = awardName,
            issuingOrganization = organization,
            awardDate = parseDate(dateStr),
            level = if (level.isNotBlank()) level else "校級", // 如果沒有等級，默認校級
            description = description,
            filePath = "", // 文件路徑可選
            extractedText = extractedData.toString(),
            createdAt = Date(),
            updatedAt = Date()
        )
        
        resumeDao.insertAward(award)
        android.util.Log.d("AiProcessingViewModel", "✅ 獎狀保存成功: ${award.awardName} - ${award.issuingOrganization}")
    }
    
    /**
     * 保存成績表數據
     */
    private suspend fun saveGradeReport() {
        // 記錄AI返回的所有字段，便於調試
        android.util.Log.d("AiProcessingViewModel", "AI返回的成績表數據: $extractedData")
        
        // AI返回字段：student_name, school_name, semester, academic_year, subjects, gpa, rank, total_students
        // 注意：AI沒有直接返回gradeLevel，我們需要從academic_year或其他信息推斷
        
        // 提取學期
        val semester = extractedData["semester"]?.toString()?.trim() ?: ""
        
        // 提取學年
        val academicYear = extractedData["academicYear"]?.toString()?.trim()
                          ?: extractedData["academic_year"]?.toString()?.trim()
                          ?: ""
        
        // 提取年級（如果AI沒返回，從學年推斷或使用默認值）
        val gradeLevel = extractedData["gradeLevel"]?.toString()?.trim()
                        ?: extractedData["grade_level"]?.toString()?.trim()
                        ?: extractedData["school_name"]?.toString()?.trim() // 備用：學校名稱可能包含年級
                        ?: ""
        
        // 提取GPA
        val gpaStr = extractedData["overallGpa"]?.toString()?.trim()
                    ?: extractedData["gpa"]?.toString()?.trim()
                    ?: ""
        
        // 提取排名
        val ranking = extractedData["ranking"]?.toString()?.trim()
                     ?: extractedData["rank"]?.toString()?.trim()
                     ?: ""
        
        // 提取科目
        val subjects = extractedData["subjects"]?.toString()?.trim() ?: ""
        
        // 數據驗證：對於成績表，我們可以更寬鬆一些，因為至少需要有學期或GPA信息
        val hasSemester = semester.isNotBlank() && semester != "未知學期" && semester != "null"
        val hasGpa = gpaStr.isNotBlank() && gpaStr != "null" && gpaStr != "0" && gpaStr != "0.0"
        val hasAcademicYear = academicYear.isNotBlank() && academicYear != "未知學年" && academicYear != "null"
        
        if (!hasSemester && !hasGpa && !hasAcademicYear) {
            android.util.Log.e("AiProcessingViewModel", "成績表關鍵信息不足")
            android.util.Log.e("AiProcessingViewModel", "完整數據: $extractedData")
            
            throw IllegalStateException(
                "AI無法識別成績表關鍵信息，請手動輸入。\n" +
                "已識別的信息：\n" +
                "- 學期: ${if (hasSemester) semester else "未識別"}\n" +
                "- 學年: ${if (hasAcademicYear) academicYear else "未識別"}\n" +
                "- GPA: ${if (hasGpa) gpaStr else "未識別"}\n" +
                "- 排名: ${if (ranking.isNotBlank()) ranking else "未識別"}\n\n" +
                "建議：\n" +
                "1. 確保成績表上的學期、學年或GPA信息清晰\n" +
                "2. 或直接使用手動輸入功能"
            )
        }
        
        val gradeReport = GradeReport(
            id = "grade_${UUID.randomUUID()}", // 生成唯一ID
            userId = currentUserId,
            gradeLevel = if (gradeLevel.isNotBlank()) gradeLevel else "高中", // 默認高中
            semester = if (hasSemester) semester else "第一學期",
            academicYear = if (hasAcademicYear) academicYear 
                          else "${java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)}學年",
            subjects = subjects,
            overallGpa = parseGpa(gpaStr),
            ranking = ranking,
            filePath = "", // 文件路徑可選
            extractedText = extractedData.toString(),
            createdAt = Date(),
            updatedAt = Date()
        )
        
        resumeDao.insertGradeReport(gradeReport)
        android.util.Log.d("AiProcessingViewModel", "✅ 成績表保存成功: ${gradeReport.gradeLevel} - ${gradeReport.semester}")
    }
    
    /**
     * 解析日期字符串為Date對象
     * 支持多種日期格式
     */
    private fun parseDate(dateString: String?): Date {
        if (dateString.isNullOrBlank()) return Date()
        
        val formats = listOf(
            "yyyy-MM-dd",
            "yyyy/MM/dd",
            "yyyy年MM月dd日",
            "yyyy-MM",
            "yyyy/MM",
            "yyyy年MM月"
        )
        
        for (format in formats) {
            try {
                val sdf = SimpleDateFormat(format, Locale.getDefault())
                return sdf.parse(dateString) ?: Date()
            } catch (e: Exception) {
                // 繼續嘗試下一個格式
            }
        }
        
        // 如果所有格式都失敗，返回當前日期
        return Date()
    }
    
    /**
     * 解析GPA字符串為Float
     */
    private fun parseGpa(gpaString: String?): Float {
        if (gpaString.isNullOrBlank()) return 0.0f
        
        return try {
            gpaString.toFloat()
        } catch (e: Exception) {
            0.0f
        }
    }

    /**
     * 獲取提取的數據
     */
    fun getExtractedData(): Map<String, Any> = extractedData

    /**
     * 處理結果
     */
    sealed class ProcessingResult {
        object Loading : ProcessingResult()
        data class Success(val extractedData: Map<String, Any>) : ProcessingResult()
        data class Error(val message: String) : ProcessingResult()
    }
    
    /**
     * 保存結果
     */
    sealed class SaveResult {
        object Loading : SaveResult()
        data class Success(val message: String) : SaveResult()
        data class Error(val message: String) : SaveResult()
    }
}
