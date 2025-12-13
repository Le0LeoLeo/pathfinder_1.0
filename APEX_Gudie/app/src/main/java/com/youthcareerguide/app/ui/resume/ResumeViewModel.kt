package com.youthcareerguide.app.ui.resume

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.app.data.dao.ResumeDao
import com.youthcareerguide.app.data.model.*
import com.youthcareerguide.app.di.DocumentResumeDaoQualifier
import com.youthcareerguide.core.data.session.UserSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResumeViewModel @Inject constructor(
    @DocumentResumeDaoQualifier private val resumeDao: ResumeDao
) : ViewModel() {
    
    // 从UserSession获取当前用户ID
    private val currentUserId: String
        get() = UserSession.getCurrentUserId() ?: "default_user"
    
    val certificateCount = resumeDao.getCertificateCount(currentUserId).asLiveData()
    val awardCount = resumeDao.getAwardCount(currentUserId).asLiveData()
    val volunteerHours = resumeDao.getTotalVolunteerHours(currentUserId).asLiveData()
    val gradeReports = resumeDao.getAllGradeReports(currentUserId).asLiveData()
    
    // 合併所有資料用於顯示
    val allResumeData = combine(
        resumeDao.getAllCertificates(currentUserId),
        resumeDao.getAllAwards(currentUserId),
        resumeDao.getAllVolunteerRecords(currentUserId),
        resumeDao.getAllGradeReports(currentUserId)
    ) { certificates, awards, volunteers, grades ->
        val allData = mutableListOf<ResumeDataItem>()
        
        // 添加證書
        certificates.forEach { cert ->
            allData.add(
                ResumeDataItem(
                    id = cert.id,
                    type = "證書",
                    title = cert.certificateName,
                    subtitle = "${cert.issuingOrganization} - ${cert.grade}",
                    date = cert.issueDate
                )
            )
        }
        
        // 添加獎項
        awards.forEach { award ->
            allData.add(
                ResumeDataItem(
                    id = award.id,
                    type = "獎狀",
                    title = award.awardName,
                    subtitle = "${award.issuingOrganization} - ${award.level}",
                    date = award.awardDate
                )
            )
        }
        
        // 添加義工記錄
        volunteers.forEach { volunteer ->
            allData.add(
                ResumeDataItem(
                    id = volunteer.id,
                    type = "義工",
                    title = volunteer.activityName,
                    subtitle = "${volunteer.organizationName} - ${volunteer.hours}小時",
                    date = volunteer.startDate
                )
            )
        }
        
        // 添加成績表
        grades.forEach { grade ->
            allData.add(
                ResumeDataItem(
                    id = grade.id,
                    type = "成績",
                    title = "${grade.gradeLevel}成績表",
                    subtitle = "${grade.semester} - GPA: ${grade.overallGpa}",
                    date = grade.createdAt
                )
            )
        }
        
        // 按類型和時間排序
        allData.sortedWith(compareBy<ResumeDataItem> { 
            when (it.type) {
                "證書" -> 1
                "獎狀" -> 2
                "義工" -> 3
                "成績" -> 4
                else -> 5
            }
        }.thenByDescending { it.date })
        
    }.asLiveData()
    
    // 用戶資料 Flow
    val userProfile = resumeDao.getUserProfile(currentUserId).asLiveData()
    
    /**
     * 一次性獲取用戶資料
     */
    suspend fun getUserProfileOnce(): UserProfile? {
        return try {
            resumeDao.getUserProfile(currentUserId).asLiveData().value
        } catch (e: Exception) {
            null
        }
    }
    
    fun checkUserSetup() {
        viewModelScope.launch {
            val profile = getUserProfileOnce()
            if (profile == null || !profile.isProfileComplete) {
                // 需要設置用戶資料
            }
        }
    }
    
    fun refreshData() {
        // 資料會自動通過Flow更新
    }
    
    /**
     * 更新用戶照片
     */
    fun updateUserPhoto(photoPath: String) {
        viewModelScope.launch {
            try {
                val profile = getUserProfileOnce()
                if (profile != null) {
                    val updatedProfile = profile.copy(
                        photoUrl = photoPath,
                        updatedAt = java.util.Date()
                    )
                    resumeDao.updateUserProfile(updatedProfile)
                } else {
                    // 如果沒有 profile，創建一個新的
                    val newProfile = UserProfile(
                        userId = currentUserId,
                        photoUrl = photoPath,
                        createdAt = java.util.Date(),
                        updatedAt = java.util.Date()
                    )
                    resumeDao.insertUserProfile(newProfile)
                }
            } catch (e: Exception) {
                android.util.Log.e("ResumeViewModel", "更新照片失敗", e)
            }
        }
    }
    
    /**
     * 根據ID獲取證書
     */
    fun getCertificateById(certificateId: String, callback: (Certificate?) -> Unit) {
        viewModelScope.launch {
            try {
                val certificate = resumeDao.getCertificateById(certificateId)
                callback(certificate)
            } catch (e: Exception) {
                android.util.Log.e("ResumeViewModel", "獲取證書失敗", e)
                callback(null)
            }
        }
    }
    
    /**
     * 根據ID獲取獎項
     */
    fun getAwardById(awardId: String, callback: (Award?) -> Unit) {
        viewModelScope.launch {
            try {
                val award = resumeDao.getAwardById(awardId)
                callback(award)
            } catch (e: Exception) {
                android.util.Log.e("ResumeViewModel", "獲取獎項失敗", e)
                callback(null)
            }
        }
    }
    
    /**
     * 根據ID獲取義工記錄
     */
    fun getVolunteerRecordById(recordId: String, callback: (VolunteerRecord?) -> Unit) {
        viewModelScope.launch {
            try {
                val volunteer = resumeDao.getVolunteerRecordById(recordId)
                callback(volunteer)
            } catch (e: Exception) {
                android.util.Log.e("ResumeViewModel", "獲取義工記錄失敗", e)
                callback(null)
            }
        }
    }
    
    /**
     * 根據ID獲取成績表
     */
    fun getGradeReportById(reportId: String, callback: (GradeReport?) -> Unit) {
        viewModelScope.launch {
            try {
                val gradeReport = resumeDao.getGradeReportById(reportId)
                callback(gradeReport)
            } catch (e: Exception) {
                android.util.Log.e("ResumeViewModel", "獲取成績表失敗", e)
                callback(null)
            }
        }
    }
    
    /**
     * 更新證書
     */
    fun updateCertificate(certificateId: String, name: String, organization: String, grade: String) {
        viewModelScope.launch {
            try {
                val certificate = resumeDao.getCertificateById(certificateId)
                certificate?.let {
                    val updated = it.copy(
                        certificateName = name,
                        issuingOrganization = organization,
                        grade = grade,
                        updatedAt = java.util.Date()
                    )
                    resumeDao.updateCertificate(updated)
                    android.util.Log.d("ResumeViewModel", "證書更新成功: $certificateId")
                }
            } catch (e: Exception) {
                android.util.Log.e("ResumeViewModel", "更新證書失敗", e)
            }
        }
    }
    
    /**
     * 更新獎項
     */
    fun updateAward(awardId: String, name: String, organization: String, level: String, description: String) {
        viewModelScope.launch {
            try {
                val award = resumeDao.getAwardById(awardId)
                award?.let {
                    val updated = it.copy(
                        awardName = name,
                        issuingOrganization = organization,
                        level = level,
                        description = description,
                        updatedAt = java.util.Date()
                    )
                    resumeDao.updateAward(updated)
                    android.util.Log.d("ResumeViewModel", "獎項更新成功: $awardId")
                }
            } catch (e: Exception) {
                android.util.Log.e("ResumeViewModel", "更新獎項失敗", e)
            }
        }
    }
    
    /**
     * 更新義工記錄
     */
    fun updateVolunteerRecord(recordId: String, activity: String, organization: String, hours: Int, description: String) {
        viewModelScope.launch {
            try {
                val volunteer = resumeDao.getVolunteerRecordById(recordId)
                volunteer?.let {
                    val updated = it.copy(
                        activityName = activity,
                        organizationName = organization,
                        hours = hours,
                        description = description,
                        updatedAt = java.util.Date()
                    )
                    resumeDao.updateVolunteerRecord(updated)
                    android.util.Log.d("ResumeViewModel", "義工記錄更新成功: $recordId")
                }
            } catch (e: Exception) {
                android.util.Log.e("ResumeViewModel", "更新義工記錄失敗", e)
            }
        }
    }
    
    /**
     * 更新成績表
     */
    fun updateGradeReport(reportId: String, level: String, semester: String, gpa: Float, ranking: String) {
        viewModelScope.launch {
            try {
                val gradeReport = resumeDao.getGradeReportById(reportId)
                gradeReport?.let {
                    val updated = it.copy(
                        gradeLevel = level,
                        semester = semester,
                        overallGpa = gpa,
                        ranking = ranking,
                        updatedAt = java.util.Date()
                    )
                    resumeDao.updateGradeReport(updated)
                    android.util.Log.d("ResumeViewModel", "成績表更新成功: $reportId")
                }
            } catch (e: Exception) {
                android.util.Log.e("ResumeViewModel", "更新成績表失敗", e)
            }
        }
    }
    
    /**
     * 刪除證書
     */
    fun deleteCertificate(certificateId: String) {
        viewModelScope.launch {
            try {
                resumeDao.deleteCertificateById(certificateId)
                android.util.Log.d("ResumeViewModel", "證書刪除成功: $certificateId")
            } catch (e: Exception) {
                android.util.Log.e("ResumeViewModel", "刪除證書失敗", e)
            }
        }
    }
    
    /**
     * 刪除獎項
     */
    fun deleteAward(awardId: String) {
        viewModelScope.launch {
            try {
                resumeDao.deleteAwardById(awardId)
                android.util.Log.d("ResumeViewModel", "獎項刪除成功: $awardId")
            } catch (e: Exception) {
                android.util.Log.e("ResumeViewModel", "刪除獎項失敗", e)
            }
        }
    }
    
    /**
     * 刪除義工記錄
     */
    fun deleteVolunteerRecord(recordId: String) {
        viewModelScope.launch {
            try {
                resumeDao.deleteVolunteerRecordById(recordId)
                android.util.Log.d("ResumeViewModel", "義工記錄刪除成功: $recordId")
            } catch (e: Exception) {
                android.util.Log.e("ResumeViewModel", "刪除義工記錄失敗", e)
            }
        }
    }
    
    /**
     * 刪除成績表
     */
    fun deleteGradeReport(reportId: String) {
        viewModelScope.launch {
            try {
                resumeDao.deleteGradeReportById(reportId)
                android.util.Log.d("ResumeViewModel", "成績表刪除成功: $reportId")
            } catch (e: Exception) {
                android.util.Log.e("ResumeViewModel", "刪除成績表失敗", e)
            }
        }
    }
    
    /**
     * 添加示例數據用於演示
     */
    fun addSampleData() {
        viewModelScope.launch {
            try {
                // 添加3張證書
                resumeDao.insertCertificate(
                    Certificate(
                        id = "cert_sample_1",
                        userId = currentUserId,
                        certificateName = "英語能力證書",
                        issuingOrganization = "香港考試及評核局",
                        issueDate = java.util.Date(),
                        grade = "B級",
                        filePath = "",
                        extractedText = "",
                        createdAt = java.util.Date(),
                        updatedAt = java.util.Date()
                    )
                )
                
                resumeDao.insertCertificate(
                    Certificate(
                        id = "cert_sample_2",
                        userId = currentUserId,
                        certificateName = "數學奧林匹克證書",
                        issuingOrganization = "香港數學教育學會",
                        issueDate = java.util.Date(),
                        grade = "銀獎",
                        filePath = "",
                        extractedText = "",
                        createdAt = java.util.Date(),
                        updatedAt = java.util.Date()
                    )
                )
                
                resumeDao.insertCertificate(
                    Certificate(
                        id = "cert_sample_3",
                        userId = currentUserId,
                        certificateName = "急救證書",
                        issuingOrganization = "香港紅十字會",
                        issueDate = java.util.Date(),
                        grade = "合格",
                        filePath = "",
                        extractedText = "",
                        createdAt = java.util.Date(),
                        updatedAt = java.util.Date()
                    )
                )
                
                // 添加2個獎項
                resumeDao.insertAward(
                    Award(
                        id = "award_sample_1",
                        userId = currentUserId,
                        awardName = "優秀學生獎",
                        issuingOrganization = "學校",
                        awardDate = java.util.Date(),
                        level = "校級",
                        description = "表彰學年度優異表現",
                        filePath = "",
                        extractedText = "",
                        createdAt = java.util.Date(),
                        updatedAt = java.util.Date()
                    )
                )
                
                resumeDao.insertAward(
                    Award(
                        id = "award_sample_2",
                        userId = currentUserId,
                        awardName = "創新科技比賽冠軍",
                        issuingOrganization = "香港科技園",
                        awardDate = java.util.Date(),
                        level = "區級",
                        description = "AI應用創新項目第一名",
                        filePath = "",
                        extractedText = "",
                        createdAt = java.util.Date(),
                        updatedAt = java.util.Date()
                    )
                )
                
                // 添加義工記錄
                resumeDao.insertVolunteerRecord(
                    VolunteerRecord(
                        id = "volunteer_sample_1",
                        userId = currentUserId,
                        organizationName = "環保協會",
                        activityName = "社區清潔活動",
                        startDate = java.util.Date(),
                        endDate = java.util.Date(),
                        hours = 30,
                        description = "參與社區環境保護清潔工作",
                        filePath = "",
                        extractedText = "",
                        createdAt = java.util.Date(),
                        updatedAt = java.util.Date()
                    )
                )
                
                resumeDao.insertVolunteerRecord(
                    VolunteerRecord(
                        id = "volunteer_sample_2",
                        userId = currentUserId,
                        organizationName = "社會福利署",
                        activityName = "老人院探訪",
                        startDate = java.util.Date(),
                        endDate = java.util.Date(),
                        hours = 20,
                        description = "關懷長者，為老人提供陪伴服務",
                        filePath = "",
                        extractedText = "",
                        createdAt = java.util.Date(),
                        updatedAt = java.util.Date()
                    )
                )
                
                // 添加成績表
                resumeDao.insertGradeReport(
                    GradeReport(
                        id = "grade_sample_1",
                        userId = currentUserId,
                        gradeLevel = "高一",
                        semester = "上學期",
                        academicYear = "2023-2024",
                        subjects = "{\"數學\":85,\"英語\":90,\"物理\":88,\"化學\":87,\"生物\":89}",
                        overallGpa = 3.8f,
                        ranking = "前10%",
                        filePath = "",
                        extractedText = "",
                        createdAt = java.util.Date(),
                        updatedAt = java.util.Date()
                    )
                )
                
                resumeDao.insertGradeReport(
                    GradeReport(
                        id = "grade_sample_2",
                        userId = currentUserId,
                        gradeLevel = "高二",
                        semester = "上學期",
                        academicYear = "2024-2025",
                        subjects = "{\"數學\":95,\"英語\":95,\"物理\":94,\"化學\":93,\"生物\":95}",
                        overallGpa = 4.0f,
                        ranking = "第1名",
                        filePath = "",
                        extractedText = "",
                        createdAt = java.util.Date(),
                        updatedAt = java.util.Date()
                    )
                )
                
                android.util.Log.d("ResumeViewModel", "✅ 示例數據添加成功")
                
            } catch (e: Exception) {
                android.util.Log.e("ResumeViewModel", "添加示例數據失敗", e)
            }
        }
    }
}

/**
 * 履歷數據項
 */
data class ResumeDataItem(
    val id: String,
    val type: String,
    val title: String,
    val subtitle: String,
    val date: java.util.Date,
    val isComplete: Boolean = true
)

