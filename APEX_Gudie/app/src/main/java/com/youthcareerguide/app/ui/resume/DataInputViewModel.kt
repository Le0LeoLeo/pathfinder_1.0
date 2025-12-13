package com.youthcareerguide.app.ui.resume

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appcpa.data.dao.ResumeDao
import com.example.appcpa.data.model.*
import com.youthcareerguide.app.network.BaiduOCRService
import com.youthcareerguide.app.network.DeepSeekAIService
import com.youthcareerguide.app.di.AppcpaResumeDaoQualifier
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class DataInputViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    @AppcpaResumeDaoQualifier private val resumeDao: ResumeDao,
    private val ocrService: BaiduOCRService,
    private val aiService: DeepSeekAIService
) : ViewModel() {
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _extractedData = MutableLiveData<Map<String, String>?>()
    val extractedData: LiveData<Map<String, String>?> = _extractedData
    
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error
    
    fun processDocument(uri: Uri, dataType: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null
                
                // 步驟1: OCR文字識別
                val extractedText = ocrService.extractTextFromDocument(context, uri)
                if (extractedText.isNullOrBlank()) {
                    _error.value = "無法從文檔中提取文字"
                    return@launch
                }
                
                // 步驟2: AI結構化數據提取
                val structuredData = aiService.extractStructuredData(extractedText, dataType)
                if (structuredData.isEmpty()) {
                    _error.value = "AI無法解析文檔內容"
                    return@launch
                }
                
                // 步驟3: 數據清理和驗證
                val cleanedData = cleanAndValidateData(structuredData, dataType)
                
                _extractedData.value = cleanedData
                
            } catch (e: Exception) {
                _error.value = "處理文檔時發生錯誤: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun processCameraImage(bitmap: Bitmap) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null
                
                // 從相機圖片提取文字
                val extractedText = ocrService.extractTextFromBitmap(bitmap)
                if (extractedText.isNullOrBlank()) {
                    _error.value = "無法從圖片中提取文字"
                    return@launch
                }
                
                // 由於不知道具體類型，這裡需要用戶後續選擇
                // 暫時存儲提取的文字
                _extractedData.value = mapOf("raw_text" to extractedText)
                
            } catch (e: Exception) {
                _error.value = "處理圖片時發生錯誤: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    private fun cleanAndValidateData(data: Map<String, String>, dataType: String): Map<String, String> {
        val cleanedData = mutableMapOf<String, String>()
        
        // 清理數據
        data.forEach { (key, value) ->
            val cleanedValue = value.trim().replace(Regex("\\s+"), " ")
            if (cleanedValue.isNotBlank()) {
                cleanedData[key] = cleanedValue
            }
        }
        
        // 驗證必要欄位
        val requiredFields = when (dataType) {
            "certificate" -> listOf("name", "organization", "date")
            "award" -> listOf("name", "organization", "date")
            "volunteer" -> listOf("organization", "activity", "date")
            "grade_report" -> listOf("grade_level", "semester", "gpa")
            else -> emptyList()
        }
        
        val missingFields = requiredFields.filter { field ->
            !cleanedData.containsKey(field) || cleanedData[field].isNullOrBlank()
        }
        
        if (missingFields.isNotEmpty()) {
            // 記錄缺少的欄位，但不阻止處理
            println("警告: 缺少必要欄位: $missingFields")
        }
        
        return cleanedData
    }
    
    suspend fun saveData(
        dataType: String,
        field1: String,
        field2: String,
        field3: String,
        field4: String = "",
        field5: String = "",
        fileUri: Uri? = null
    ) {
        when (dataType) {
            "certificate" -> {
                val certificate = SkillCertificate(
                    id = java.util.UUID.randomUUID().toString(),
                    resumeId = "default", // 需要從當前用戶獲取
                    skillName = field1,
                    certificateName = field1,
                    issuingOrganization = field2,
                    issueDate = java.text.SimpleDateFormat("yyyy-MM-dd").parse(field3) ?: Date(),
                    level = field4
                )
                resumeDao.insertSkillCertificate(certificate)
            }
            "award" -> {
                val award = AcademicAchievement(
                    id = java.util.UUID.randomUUID().toString(),
                    resumeId = "default", // 需要從當前用戶獲取
                    title = field1,
                    description = field4,
                    category = "獎項",
                    level = field2,
                    date = java.text.SimpleDateFormat("yyyy-MM-dd").parse(field3) ?: Date(),
                    certificate = fileUri?.toString() ?: ""
                )
                resumeDao.insertAcademicAchievement(award)
            }
            "volunteer" -> {
                val volunteer = VolunteerService(
                    id = java.util.UUID.randomUUID().toString(),
                    resumeId = "default", // 需要從當前用戶獲取
                    serviceName = field2,
                    organization = field1,
                    startDate = java.text.SimpleDateFormat("yyyy-MM-dd").parse(field3) ?: Date(),
                    hours = field4.toIntOrNull() ?: 0,
                    description = field5 ?: "",
                    certificate = fileUri?.toString() ?: ""
                )
                resumeDao.insertVolunteerService(volunteer)
            }
            "grade_report" -> {
                val gradeReport = AcademicAchievement(
                    id = java.util.UUID.randomUUID().toString(),
                    resumeId = "default", // 需要從當前用戶獲取
                    title = "成績單 - ${field1} ${field2}",
                    description = "GPA: ${field3}, 排名: ${field4}",
                    category = "成績單",
                    level = field1,
                    date = Date(),
                    score = field3,
                    certificate = fileUri?.toString() ?: ""
                )
                resumeDao.insertAcademicAchievement(gradeReport)
            }
        }
    }
}
