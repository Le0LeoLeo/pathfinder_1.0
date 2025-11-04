package com.youthcareerguide.feature.resume.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * 用戶基本信息實體類（完整版）
 * 擴展支援學校、年級、科系意向、隱私數據（身份證、學生證）、照片等
 * 
 * 重要功能：
 * 1. 完整的個人信息（姓名、性別、出生日期等）
 * 2. 隱私數據支持（身份證、學生證 - 加密存儲）
 * 3. 證件照管理
 * 4. 目標院校設定
 * 5. 完整度追蹤
 */
@Entity(tableName = "user_basic_info")
data class UserBasicInfoEntity(
    @PrimaryKey
    val userId: String = UUID.randomUUID().toString(),
    
    // ========== 基本資料 ==========
    val userName: String,
    val email: String,
    val phone: String,
    
    // ========== 個人詳細信息 ==========
    val gender: String? = null,              // "male", "female", "other", "prefer_not_to_say"
    val dateOfBirth: String? = null,         // "2005-08-15" (YYYY-MM-DD)
    val age: Int? = null,                    // 年齡（自動計算或手動輸入）
    val nationality: String = "台灣",        // 國籍
    val ethnicity: String? = null,           // 民族
    val bloodType: String? = null,           // 血型（可選）
    
    // ========== 證件信息（加密存儲） ==========
    // 注意：這些字段需要使用加密工具類存取
    val idNumber: String? = null,            // 身分證字號（加密）
    val studentId: String? = null,           // 學生證號
    val passportNumber: String? = null,      // 護照號碼（可選）
    
    // ========== 地址信息 ==========
    val address: String? = null,             // 詳細地址
    val city: String,                        // 城市
    val district: String? = null,            // 區/縣
    val postalCode: String,                  // 郵遞區號
    val province: String? = null,            // 省份（大陸用戶）
    val country: String = "台灣",            // 國家
    
    // ========== 學校信息 ==========
    val school: String,                      // 學校名稱
    val schoolType: String? = null,          // "高中", "高職", "綜合高中", "大學"
    val schoolCode: String? = null,          // 學校代碼
    val grade: String,                       // "高一", "高二", "高三", "大一", "大二"
    val gradeNumber: Int? = null,            // 年級數字：1, 2, 3
    val className: String? = null,           // 班級："3班", "A班"
    val studentNumber: String? = null,       // 學號
    val advisor: String? = null,             // 導師姓名
    val advisorPhone: String? = null,        // 導師電話
    
    // ========== 科系意向 ==========
    val majorIntention: String? = null,      // 第一志願科系
    val secondMajor: String? = null,         // 第二志願科系
    val thirdMajor: String? = null,          // 第三志願科系
    val interestedFields: String? = null,    // JSON Array: ["計算機科學", "經濟學", "心理學"]
    val careerGoal: String? = null,          // 職業目標
    
    // ========== 目標院校 ==========
    val dreamUniversity: String? = null,     // 第一志願大學
    val dreamUniversity2: String? = null,    // 第二志願大學
    val dreamUniversity3: String? = null,    // 第三志願大學
    val targetCountry: String? = null,       // 目標留學國家
    val applicationDeadline: String? = null, // 申請截止日期（YYYY-MM-DD）
    
    // ========== 照片 ==========
    val photoUrl: String? = null,            // 證件照路徑（本地或雲端）
    val photoUploadedAt: Long? = null,       // 照片上傳時間
    val photoSize: Long? = null,             // 照片大小（bytes）
    val photoWidth: Int? = null,             // 照片寬度（px）
    val photoHeight: Int? = null,            // 照片高度（px）
    val avatarUrl: String? = null,           // 頭像（非證件照，用於個人資料顯示）
    
    // ========== 聯絡信息 ==========
    val emergencyContact: String? = null,    // 緊急聯絡人姓名
    val emergencyPhone: String? = null,      // 緊急聯絡人電話
    val emergencyRelation: String? = null,   // 與緊急聯絡人的關係
    val parentName: String? = null,          // 家長姓名
    val parentPhone: String? = null,         // 家長電話
    val parentEmail: String? = null,         // 家長郵箱
    
    // ========== 社交媒體 ==========
    val website: String? = null,             // 個人網站
    val linkedIn: String? = null,            // LinkedIn
    val github: String? = null,              // GitHub
    val portfolio: String? = null,           // 作品集網站
    val facebook: String? = null,            // Facebook
    val instagram: String? = null,           // Instagram
    
    // ========== 學年設定（重要：用於三年履歷累積）==========
    val enrollmentYear: Int? = null,         // 入學年份：2024
    val graduationYear: Int? = null,         // 預計畢業年份：2027
    val currentAcademicYear: String? = null, // "2024-2025"
    val semester: String? = null,            // "上學期", "下學期"
    
    // ========== 履歷模式 ==========
    val resumeMode: String = "single",       // "single": 單一履歷, "three_year": 三年累積模式
    val enableAutoYearFolder: Boolean = false, // 自動建立年度資料夾
    val defaultTemplate: String? = null,     // 默認履歷模板 ID
    
    // ========== 隱私設定 ==========
    val cloudSyncEnabled: Boolean = false,
    val dataRetentionDays: Int = 365,
    val allowAnalytics: Boolean = true,
    val allowAIAnalysis: Boolean = true,
    val showPhonePublicly: Boolean = false,  // 履歷中是否公開電話
    val showEmailPublicly: Boolean = true,   // 履歷中是否公開郵箱
    val showAddressPublicly: Boolean = false, // 履歷中是否公開地址
    
    // ========== 帳戶信息 ==========
    val accountType: String = "free",        // "free", "premium", "school"
    val registrationMethod: String? = null,  // "email", "google", "phone", "facebook"
    val isEmailVerified: Boolean = false,
    val isPhoneVerified: Boolean = false,
    val isPremiumMember: Boolean = false,
    val premiumExpireAt: Long? = null,       // Premium 到期時間
    
    // ========== 完整度追蹤 ==========
    val isProfileComplete: Boolean = false,  // 基本資料是否完整
    val completionPercentage: Int = 0,       // 完整度百分比（0-100）
    val missingFields: String? = null,       // JSON Array: 缺少的必填字段
    
    // ========== 元數據 ==========
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val lastLoginAt: Long? = null,
    val lastModifiedBy: String? = null,      // 最後修改者（用於多設備同步）
    
    // ========== 統計 ==========
    val resumeCount: Int = 0,                // 創建的履歷數量
    val fileCount: Int = 0,                  // 上傳的文件數量
    val totalStorageUsed: Long = 0,          // 總存儲使用量（bytes）
    val certificateCount: Int = 0,           // 證書數量
    val awardCount: Int = 0,                 // 獎項數量
    val volunteerHours: Int = 0              // 義工時數
) {
    
    /**
     * 計算年齡（根據出生日期）
     */
    fun calculateAge(): Int? {
        if (dateOfBirth == null) return null
        try {
            val birthYear = dateOfBirth.split("-")[0].toInt()
            val currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
            return currentYear - birthYear
        } catch (e: Exception) {
            return null
        }
    }
    
    /**
     * 檢查基本信息是否完整
     */
    fun isBasicInfoComplete(): Boolean {
        return userName.isNotBlank() &&
                email.isNotBlank() &&
                phone.isNotBlank() &&
                city.isNotBlank() &&
                postalCode.isNotBlank() &&
                school.isNotBlank() &&
                grade.isNotBlank()
    }
    
    /**
     * 檢查隱私數據是否完整（用於正式申請）
     */
    fun isPrivacyDataComplete(): Boolean {
        return idNumber != null && studentId != null
    }
    
    /**
     * 檢查是否有證件照
     */
    fun hasPhoto(): Boolean {
        return photoUrl != null && photoUrl.isNotBlank()
    }
    
    /**
     * 計算完整度百分比
     */
    fun calculateCompleteness(): Int {
        var score = 0
        val totalFields = 15 // 重要字段數量
        
        // 基本信息（每項2分，共10分）
        if (userName.isNotBlank()) score += 2
        if (email.isNotBlank()) score += 2
        if (phone.isNotBlank()) score += 2
        if (city.isNotBlank()) score += 1
        if (postalCode.isNotBlank()) score += 1
        if (school.isNotBlank()) score += 2
        
        // 個人詳細信息（每項1分，共5分）
        if (gender != null) score += 1
        if (dateOfBirth != null) score += 1
        if (address != null) score += 1
        if (className != null) score += 1
        if (studentNumber != null) score += 1
        
        // 照片（2分）
        if (hasPhoto()) score += 2
        
        // 目標院校（2分）
        if (dreamUniversity != null) score += 2
        
        // 志願科系（1分）
        if (majorIntention != null) score += 1
        
        return (score * 100) / 20 // 最高20分，轉換為百分比
    }
    
    /**
     * 獲取缺少的必填字段列表
     */
    fun getMissingRequiredFields(): List<String> {
        val missing = mutableListOf<String>()
        
        if (userName.isBlank()) missing.add("姓名")
        if (email.isBlank()) missing.add("郵箱")
        if (phone.isBlank()) missing.add("電話")
        if (city.isBlank()) missing.add("城市")
        if (postalCode.isBlank()) missing.add("郵遞區號")
        if (school.isBlank()) missing.add("學校")
        if (grade.isBlank()) missing.add("年級")
        if (photoUrl == null) missing.add("證件照")
        if (dreamUniversity == null) missing.add("目標大學")
        
        return missing
    }
}


