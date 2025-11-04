package com.youthcareerguide.feature.resume.data.util

import android.content.Context
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 安全数据管理器
 * 
 * 功能：
 * - AES256-GCM 加密/解密
 * - 敏感数据遮罩
 * - 数据格式验证
 * - 密钥管理
 * 
 * @author Youth Career Guide Team
 * @since 2024-10-30
 */
@Singleton
class SecureDataManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val KEY_ALIAS = "resume_data_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val KEY_SIZE = 256
        private const val GCM_TAG_LENGTH = 128
        private const val GCM_IV_LENGTH = 12
        
        // 正则表达式
        private val ID_CARD_REGEX = Regex("^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[0-9Xx]$")
        private val PASSPORT_REGEX = Regex("^[A-Z][0-9]{8}$|^G[0-9]{8}$|^E[0-9]{8}$")
        private val PHONE_REGEX = Regex("^1[3-9]\\d{9}$")
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }

    // 加密密钥存储
    private val encryptedPrefs by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            context,
            "secure_data_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    // ==================== 加密/解密 ====================

    /**
     * 加密数据
     * 
     * @param plainText 明文
     * @return Base64 编码的密文（包含 IV）
     */
    fun encrypt(plainText: String): String {
        try {
            // 1. 获取或生成密钥
            val secretKey = getOrCreateKey()

            // 2. 生成随机 IV
            val iv = ByteArray(GCM_IV_LENGTH)
            SecureRandom().nextBytes(iv)

            // 3. 加密
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val gcmSpec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, gcmSpec)

            val cipherText = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))

            // 4. 组合 IV 和密文
            val combined = iv + cipherText

            // 5. Base64 编码
            return Base64.encodeToString(combined, Base64.NO_WRAP)
        } catch (e: Exception) {
            throw SecurityException("Encryption failed", e)
        }
    }

    /**
     * 解密数据
     * 
     * @param encryptedText Base64 编码的密文（包含 IV）
     * @return 明文
     */
    fun decrypt(encryptedText: String): String {
        try {
            // 1. Base64 解码
            val combined = Base64.decode(encryptedText, Base64.NO_WRAP)

            // 2. 分离 IV 和密文
            val iv = combined.copyOfRange(0, GCM_IV_LENGTH)
            val cipherText = combined.copyOfRange(GCM_IV_LENGTH, combined.size)

            // 3. 获取密钥
            val secretKey = getOrCreateKey()

            // 4. 解密
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val gcmSpec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmSpec)

            val plainTextBytes = cipher.doFinal(cipherText)

            return String(plainTextBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            throw SecurityException("Decryption failed", e)
        }
    }

    // ==================== 密钥管理 ====================

    /**
     * 获取或创建加密密钥
     */
    private fun getOrCreateKey(): SecretKey {
        // 尝试从加密存储读取
        val keyString = encryptedPrefs.getString(KEY_ALIAS, null)

        return if (keyString != null) {
            // 密钥已存在，解码
            val keyBytes = Base64.decode(keyString, Base64.NO_WRAP)
            SecretKeySpec(keyBytes, "AES")
        } else {
            // 生成新密钥
            val keyGenerator = KeyGenerator.getInstance("AES")
            keyGenerator.init(KEY_SIZE, SecureRandom())
            val newKey = keyGenerator.generateKey()

            // 保存密钥
            val keyBytes = newKey.encoded
            val keyString = Base64.encodeToString(keyBytes, Base64.NO_WRAP)
            encryptedPrefs.edit().putString(KEY_ALIAS, keyString).apply()

            newKey
        }
    }

    // ==================== 数据遮罩 ====================

    /**
     * 遮罩敏感数据
     * 
     * @param data 原始数据
     * @param type 数据类型
     * @return 遮罩后的数据
     */
    fun maskSensitiveData(data: String, type: SensitiveDataType): String {
        return when (type) {
            SensitiveDataType.ID_CARD -> {
                // 身份证：显示前6位和后4位
                if (data.length == 18) {
                    "${data.substring(0, 6)}********${data.substring(14)}"
                } else {
                    data
                }
            }
            SensitiveDataType.PASSPORT -> {
                // 护照：显示前2位和后2位
                if (data.length >= 4) {
                    "${data.substring(0, 2)}****${data.substring(data.length - 2)}"
                } else {
                    data
                }
            }
            SensitiveDataType.PHONE -> {
                // 手机号：显示前3位和后4位
                if (data.length == 11) {
                    "${data.substring(0, 3)}****${data.substring(7)}"
                } else {
                    data
                }
            }
            SensitiveDataType.EMAIL -> {
                // 邮箱：显示前2位和@后面
                val atIndex = data.indexOf('@')
                if (atIndex > 2) {
                    "${data.substring(0, 2)}****${data.substring(atIndex)}"
                } else {
                    data
                }
            }
            SensitiveDataType.BANK_CARD -> {
                // 银行卡：显示后4位
                if (data.length >= 4) {
                    "**** **** **** ${data.substring(data.length - 4)}"
                } else {
                    data
                }
            }
        }
    }

    // ==================== 数据验证 ====================

    /**
     * 验证身份证号
     */
    fun isValidIdCard(idCard: String): Boolean {
        if (!ID_CARD_REGEX.matches(idCard)) {
            return false
        }

        // 校验码验证
        val weights = intArrayOf(7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2)
        val checkCodes = charArrayOf('1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2')

        var sum = 0
        for (i in 0 until 17) {
            sum += (idCard[i] - '0') * weights[i]
        }

        val checkCode = checkCodes[sum % 11]
        return idCard[17].uppercaseChar() == checkCode
    }

    /**
     * 验证护照号
     */
    fun isValidPassport(passport: String): Boolean {
        return PASSPORT_REGEX.matches(passport)
    }

    /**
     * 验证手机号
     */
    fun isValidPhone(phone: String): Boolean {
        return PHONE_REGEX.matches(phone)
    }

    /**
     * 验证邮箱
     */
    fun isValidEmail(email: String): Boolean {
        return EMAIL_REGEX.matches(email)
    }

    // ==================== 枚举类型 ====================

    /**
     * 敏感数据类型
     */
    enum class SensitiveDataType {
        ID_CARD,      // 身份证
        PASSPORT,     // 护照
        PHONE,        // 手机号
        EMAIL,        // 邮箱
        BANK_CARD     // 银行卡
    }
}


