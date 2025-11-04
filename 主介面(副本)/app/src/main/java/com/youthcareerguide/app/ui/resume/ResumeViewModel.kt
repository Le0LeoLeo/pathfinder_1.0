package com.youthcareerguide.app.ui.resume

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.app.data.dao.ResumeDao
import com.youthcareerguide.app.data.model.*
import com.youthcareerguide.core.data.session.UserSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResumeViewModel @Inject constructor(
    private val resumeDao: ResumeDao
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
                    type = "certificate",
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
                    type = "award",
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
                    type = "volunteer",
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
                    type = "grade",
                    title = "${grade.gradeLevel}成績表",
                    subtitle = "${grade.semester} - GPA: ${grade.overallGpa}",
                    date = grade.createdAt
                )
            )
        }
        
        // 按類型和時間排序
        allData.sortedWith(compareBy<ResumeDataItem> { 
            when (it.type) {
                "certificate" -> 1
                "award" -> 2
                "volunteer" -> 3
                "grade" -> 4
                else -> 5
            }
        }.thenByDescending { it.date })
        
    }.asLiveData()
    
    suspend fun getUserProfile(): UserProfile? {
        return resumeDao.getUserProfile(currentUserId).asLiveData().value
    }
    
    fun checkUserSetup() {
        viewModelScope.launch {
            val profile = getUserProfile()
            if (profile == null || !profile.isProfileComplete) {
                // 需要設置用戶資料
            }
        }
    }
    
    fun refreshData() {
        // 資料會自動通過Flow更新
    }
}

data class ResumeDataItem(
    val id: String,
    val type: String,
    val title: String,
    val subtitle: String,
    val date: java.util.Date
)