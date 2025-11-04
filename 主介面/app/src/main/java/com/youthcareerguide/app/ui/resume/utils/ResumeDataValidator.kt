package com.youthcareerguide.app.ui.resume.utils

import android.content.Context
import com.youthcareerguide.app.data.model.UserProfile

/**
 * 履歷數據完整性驗證器
 * 檢查用戶是否已填寫必要資料才能生成履歷
 */
class ResumeDataValidator {
    
    companion object {
        /**
         * 檢查數據是否完整，可以生成履歷
         * @return Pair<Boolean, String> - (是否完整, 提示信息)
         */
        fun validateResumeData(
            context: Context,
            userProfile: UserProfile?,
            certificateCount: Int,
            awardCount: Int,
            volunteerHours: Int,
            gradeReportCount: Int
        ): ValidationResult {
            val missingItems = mutableListOf<String>()
            val warnings = mutableListOf<String>()
            
            // 1. 檢查基本個人資料（必需）
            if (userProfile == null) {
                missingItems.add("❌ 個人基本資料（姓名、聯絡方式）")
            } else {
                // 檢查姓名
                if (userProfile.name.isBlank()) {
                    missingItems.add("❌ 姓名")
                }
                
                // 檢查聯絡方式（至少有一個）
                val hasContact = userProfile.email.isNotBlank() || 
                                userProfile.phone.isNotBlank()
                if (!hasContact) {
                    missingItems.add("❌ 聯絡方式（郵箱或電話至少填一個）")
                }
                
                // 注意：UserProfile 沒有 gradeLevel 字段，該信息存儲在 GradeReport 中
            }
            
            // 2. 檢查履歷內容（至少要有一項）
            val hasSomeData = certificateCount > 0 || 
                             awardCount > 0 || 
                             volunteerHours > 0 || 
                             gradeReportCount > 0
            
            if (!hasSomeData) {
                missingItems.add("❌ 履歷內容（至少需要以下一項）：\n   • 證書/獎狀\n   • 義工記錄\n   • 成績表")
            }
            
            // 3. 檢查各項數據的完整性（建議）
            if (certificateCount == 0 && awardCount == 0) {
                warnings.add("⚠️ 證書或獎狀（建議至少添加 1-2 項以增強競爭力）")
            }
            
            if (volunteerHours == 0) {
                warnings.add("⚠️ 義工記錄（建議添加以展示社會責任感）")
            }
            
            if (gradeReportCount == 0) {
                warnings.add("⚠️ 成績表（建議添加以證明學業表現）")
            }
            
            // 4. 構建結果
            return when {
                missingItems.isNotEmpty() -> {
                    ValidationResult(
                        isValid = false,
                        canProceedWithWarning = false,
                        title = "⚠️ 資料不完整，無法生成履歷",
                        message = buildMessage(
                            "您還需要填寫以下必填項目：",
                            missingItems,
                            warnings
                        ),
                        missingItems = missingItems,
                        warnings = warnings
                    )
                }
                warnings.isNotEmpty() -> {
                    ValidationResult(
                        isValid = true,
                        canProceedWithWarning = true,
                        title = "📋 資料可以生成，但建議補充",
                        message = buildMessage(
                            "您的必填項目已完成，但建議補充以下內容以提升履歷質量：",
                            emptyList(),
                            warnings,
                            includeFooter = true
                        ),
                        missingItems = emptyList(),
                        warnings = warnings
                    )
                }
                else -> {
                    ValidationResult(
                        isValid = true,
                        canProceedWithWarning = false,
                        title = "✅ 資料完整",
                        message = "您的履歷資料已完整，可以生成專業履歷！",
                        missingItems = emptyList(),
                        warnings = emptyList()
                    )
                }
            }
        }
        
        /**
         * 構建提示信息
         */
        private fun buildMessage(
            header: String,
            missingItems: List<String>,
            warnings: List<String>,
            includeFooter: Boolean = false
        ): String {
            val sb = StringBuilder()
            sb.append(header)
            sb.append("\n\n")
            
            if (missingItems.isNotEmpty()) {
                sb.append("【必填項目】\n")
                missingItems.forEach { 
                    sb.append(it)
                    sb.append("\n")
                }
                sb.append("\n")
            }
            
            if (warnings.isNotEmpty()) {
                sb.append("【建議補充】\n")
                warnings.forEach { 
                    sb.append(it)
                    sb.append("\n")
                }
            }
            
            if (includeFooter) {
                sb.append("\n💡 提示：您可以選擇繼續生成履歷，或返回補充資料後再生成。")
            }
            
            return sb.toString().trim()
        }
        
        /**
         * 獲取填寫指引
         */
        fun getFillingGuide(): String {
            return """
                📝 履歷資料填寫指引
                
                ===== 必填項目 =====
                
                1️⃣ 個人基本資料
                   • 姓名（必填）
                   • 聯絡方式（郵箱或電話至少一個）
                   • 年級（建議填寫）
                   
                   👉 填寫方式：
                   - 進入「個人資料」頁面填寫
                   
                2️⃣ 履歷內容（至少一項）
                   • 證書/獎狀
                   • 義工記錄
                   • 成績表
                   
                   👉 填寫方式：
                   - 使用「AI 識別」上傳文件自動提取
                   - 或使用「手動輸入」逐項添加
                
                ===== 建議補充 =====
                
                📜 證書/獎狀（1-3項）
                   - 語言證書（如 TOEFL、IELTS）
                   - 競賽獎項（如數學、科技競賽）
                   - 專業證書（如編程、設計證書）
                   
                🤝 義工記錄（10-50小時）
                   - 社區服務
                   - 學校活動
                   - 公益項目
                   
                📊 成績表（1-3年）
                   - 高一成績
                   - 高二成績
                   - 高三成績（如有）
                
                ===== 快速填寫建議 =====
                
                ⏱️ 最快方式（5-10分鐘）：
                1. 填寫個人資料（姓名、郵箱）
                2. 使用 AI 識別上傳 2-3 張證書或獎狀
                3. 添加 1-2 條義工記錄
                
                ⭐ 推薦方式（15-20分鐘）：
                1. 完整填寫個人資料
                2. 上傳所有證書、獎狀、成績表
                3. 補充詳細的義工經歷
                4. 檢查並完善所有數據
                
                💡 提示：資料越完整，生成的履歷越專業！
            """.trimIndent()
        }
    }
    
    /**
     * 驗證結果
     */
    data class ValidationResult(
        val isValid: Boolean,                  // 是否通過驗證
        val canProceedWithWarning: Boolean,    // 可以繼續但有警告
        val title: String,                     // 對話框標題
        val message: String,                   // 提示信息
        val missingItems: List<String>,        // 缺失的必填項目
        val warnings: List<String>             // 警告項目
    )
}



