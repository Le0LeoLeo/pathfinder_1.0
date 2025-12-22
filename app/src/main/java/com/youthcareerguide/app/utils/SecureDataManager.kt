package com.youthcareerguide.app.utils

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * 安全數據管理器
 * 用於加密存儲敏感數據（身份證、學生證等）
 * 
 * 使用 Android Security Crypto 庫提供的加密功能
 * 符合 GDPR 和個人隱私保護要求
 */
class SecureDataManager private constructor(context: Context) {
    
    private val masterKey: MasterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()
    
    private val encryptedPrefs: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "secure_resume_data",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    
    companion object {
        @Volatile
        private var INSTANCE: SecureDataManager? = null
        
        private const val TAG = "SecureDataManager"
        
        // 敏感數據鍵名
        private const val KEY_ID_NUMBER = "id_number_"
        private const val KEY_STUDENT_ID = "student_id_"
        private const val KEY_PASSPORT = "passport_number_"
        private const val KEY_PARENT_INFO = "parent_info_"
        
        fun getInstance(context: Context): SecureDataManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SecureDataManager(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
    
    // ========== 身份證號碼 ==========
    
    /**
     * 保存身份證號碼（加密）
     */
    fun saveIdNumber(userId: String, idNumber: String) {
        encryptedPrefs.edit()
            .putString(KEY_ID_NUMBER + userId, idNumber)
            .apply()
    }
    
    /**
     * 獲取身份證號碼（解密）
     */
    fun getIdNumber(userId: String): String? {
        return encryptedPrefs.getString(KEY_ID_NUMBER + userId, null)
    }
    
    /**
     * 獲取身份證號碼（遮罩顯示）
     * 例如：3205**********1234
     */
    fun getIdNumberMasked(userId: String): String? {
        val idNumber = getIdNumber(userId) ?: return null
        return if (idNumber.length >= 8) {
            "${idNumber.substring(0, 4)}${"*".repeat(idNumber.length - 8)}${idNumber.substring(idNumber.length - 4)}"
        } else {
            "*".repeat(idNumber.length)
        }
    }
    
    /**
     * 刪除身份證號碼
     */
    fun deleteIdNumber(userId: String) {
        encryptedPrefs.edit()
            .remove(KEY_ID_NUMBER + userId)
            .apply()
    }
    
    // ========== 學生證號 ==========
    
    /**
     * 保存學生證號（加密）
     */
    fun saveStudentId(userId: String, studentId: String) {
        encryptedPrefs.edit()
            .putString(KEY_STUDENT_ID + userId, studentId)
            .apply()
    }
    
    /**
     * 獲取學生證號（解密）
     */
    fun getStudentId(userId: String): String? {
        return encryptedPrefs.getString(KEY_STUDENT_ID + userId, null)
    }
    
    /**
     * 獲取學生證號（遮罩顯示）
     */
    fun getStudentIdMasked(userId: String): String? {
        val studentId = getStudentId(userId) ?: return null
        return if (studentId.length >= 4) {
            "${studentId.substring(0, 2)}${"*".repeat(studentId.length - 4)}${studentId.substring(studentId.length - 2)}"
        } else {
            "*".repeat(studentId.length)
        }
    }
    
    /**
     * 刪除學生證號
     */
    fun deleteStudentId(userId: String) {
        encryptedPrefs.edit()
            .remove(KEY_STUDENT_ID + userId)
            .apply()
    }
    
    // ========== 護照號碼 ==========
    
    /**
     * 保存護照號碼（加密）
     */
    fun savePassportNumber(userId: String, passportNumber: String) {
        encryptedPrefs.edit()
            .putString(KEY_PASSPORT + userId, passportNumber)
            .apply()
    }
    
    /**
     * 獲取護照號碼（解密）
     */
    fun getPassportNumber(userId: String): String? {
        return encryptedPrefs.getString(KEY_PASSPORT + userId, null)
    }
    
    /**
     * 獲取護照號碼（遮罩顯示）
     */
    fun getPassportNumberMasked(userId: String): String? {
        val passport = getPassportNumber(userId) ?: return null
        return if (passport.length >= 4) {
            "${passport.substring(0, 2)}${"*".repeat(passport.length - 4)}${passport.substring(passport.length - 2)}"
        } else {
            "*".repeat(passport.length)
        }
    }
    
    /**
     * 刪除護照號碼
     */
    fun deletePassportNumber(userId: String) {
        encryptedPrefs.edit()
            .remove(KEY_PASSPORT + userId)
            .apply()
    }
    
    // ========== 家長信息 ==========
    
    /**
     * 保存家長信息（JSON格式，加密）
     */
    fun saveParentInfo(userId: String, parentInfoJson: String) {
        encryptedPrefs.edit()
            .putString(KEY_PARENT_INFO + userId, parentInfoJson)
            .apply()
    }
    
    /**
     * 獲取家長信息（解密）
     */
    fun getParentInfo(userId: String): String? {
        return encryptedPrefs.getString(KEY_PARENT_INFO + userId, null)
    }
    
    /**
     * 刪除家長信息
     */
    fun deleteParentInfo(userId: String) {
        encryptedPrefs.edit()
            .remove(KEY_PARENT_INFO + userId)
            .apply()
    }
    
    // ========== 通用加密方法 ==========
    
    /**
     * 加密字符串
     */
    fun encrypt(key: String, value: String) {
        encryptedPrefs.edit()
            .putString(key, value)
            .apply()
    }
    
    /**
     * 解密字符串
     */
    fun decrypt(key: String): String? {
        return encryptedPrefs.getString(key, null)
    }
    
    /**
     * 刪除加密數據
     */
    fun delete(key: String) {
        encryptedPrefs.edit()
            .remove(key)
            .apply()
    }
    
    /**
     * 清除所有加密數據
     */
    fun clearAll() {
        encryptedPrefs.edit().clear().apply()
    }
    
    /**
     * 清除特定用戶的所有敏感數據
     */
    fun clearUserData(userId: String) {
        deleteIdNumber(userId)
        deleteStudentId(userId)
        deletePassportNumber(userId)
        deleteParentInfo(userId)
    }
    
    // ========== 驗證方法 ==========
    
    /**
     * 驗證身份證號碼格式（台灣身份證）
     * 格式：1個英文字母 + 9個數字
     */
    fun validateTaiwanIdNumber(idNumber: String): Boolean {
        if (idNumber.length != 10) return false
        val pattern = "^[A-Z][12]\\d{8}$".toRegex()
        return pattern.matches(idNumber)
    }
    
    /**
     * 驗證大陸身份證號碼格式
     * 格式：18位數字（最後一位可以是X）
     */
    fun validateChinaIdNumber(idNumber: String): Boolean {
        if (idNumber.length != 18) return false
        val pattern = "^\\d{17}[\\dX]$".toRegex()
        return pattern.matches(idNumber)
    }
    
    /**
     * 驗證護照號碼格式
     * 基本格式：8-9位字母數字組合
     */
    fun validatePassportNumber(passportNumber: String): Boolean {
        if (passportNumber.length !in 8..9) return false
        val pattern = "^[A-Z0-9]{8,9}$".toRegex()
        return pattern.matches(passportNumber)
    }
    
    // ========== 審計日誌 ==========
    
    /**
     * 記錄敏感數據訪問日誌
     */
    private fun logAccess(action: String, dataType: String, userId: String) {
        val timestamp = System.currentTimeMillis()
        android.util.Log.d(TAG, "[$timestamp] $action: $dataType for user $userId")
        
        // 實際應用中應該將日誌存儲到數據庫或文件
        // 符合 GDPR 審計要求
    }
    
    /**
     * 獲取數據訪問記錄
     */
    fun getAccessLog(userId: String): List<String> {
        // 從數據庫或文件讀取訪問記錄
        return emptyList()
    }
}

/**
 * 數據類：家長信息
 */
data class ParentInfo(
    val parentName: String,
    val parentPhone: String,
    val parentEmail: String? = null,
    val relation: String,  // "父親", "母親", "監護人"
    val occupation: String? = null,
    val workUnit: String? = null
)

