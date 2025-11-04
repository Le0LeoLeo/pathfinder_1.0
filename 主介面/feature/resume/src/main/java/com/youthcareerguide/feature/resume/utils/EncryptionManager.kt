package com.youthcareerguide.feature.resume.utils

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * 加密存儲管理器
 * 使用 Android Keystore 系統進行文件加密
 * 符合 GDPR 與台灣個資法要求
 */
class EncryptionManager(private val context: Context) {
    
    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "resume_file_encryption_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_LENGTH = 128
        private const val BUFFER_SIZE = 8192
        
        // 錯誤碼
        const val ERROR_KEY_GENERATION_FAILED = "KEY_GENERATION_FAILED"
        const val ERROR_ENCRYPTION_FAILED = "ENCRYPTION_FAILED"
        const val ERROR_DECRYPTION_FAILED = "DECRYPTION_FAILED"
        const val ERROR_FILE_NOT_FOUND = "FILE_NOT_FOUND"
        const val ERROR_IO_EXCEPTION = "IO_EXCEPTION"
    }
    
    private val keyStore: KeyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply {
        load(null)
    }
    
    init {
        // 初始化時檢查並創建密鑰
        if (!keyStore.containsAlias(KEY_ALIAS)) {
            generateKey()
        }
    }
    
    /**
     * 生成加密密鑰
     * 使用 AES-256-GCM 模式
     */
    private fun generateKey() {
        try {
            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                ANDROID_KEYSTORE
            )
            
            val keyGenParameterSpec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setUserAuthenticationRequired(false) // 不需要用戶驗證，方便自動處理
                .setRandomizedEncryptionRequired(true)
                .build()
            
            keyGenerator.init(keyGenParameterSpec)
            keyGenerator.generateKey()
        } catch (e: Exception) {
            throw EncryptionException("Failed to generate encryption key", ERROR_KEY_GENERATION_FAILED, e)
        }
    }
    
    /**
     * 獲取密鑰
     */
    private fun getSecretKey(): SecretKey {
        val entry = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry
            ?: throw EncryptionException("Secret key not found", ERROR_KEY_GENERATION_FAILED)
        return entry.secretKey
    }
    
    /**
     * 加密文件
     * @param inputFile 原始文件
     * @param outputFile 加密後的輸出文件
     * @return Result<File> 成功返回加密後的文件，失敗返回異常
     */
    suspend fun encryptFile(inputFile: File, outputFile: File): Result<File> = withContext(Dispatchers.IO) {
        try {
            if (!inputFile.exists()) {
                return@withContext Result.failure(
                    EncryptionException("Input file does not exist", ERROR_FILE_NOT_FOUND)
                )
            }
            
            val secretKey = getSecretKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            
            val iv = cipher.iv
            
            FileOutputStream(outputFile).use { outputStream ->
                // 寫入 IV 長度（1 byte）和 IV
                outputStream.write(iv.size)
                outputStream.write(iv)
                
                // 加密文件內容
                FileInputStream(inputFile).use { inputStream ->
                    val buffer = ByteArray(BUFFER_SIZE)
                    var bytesRead: Int
                    
                    while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                        val encryptedBytes = cipher.update(buffer, 0, bytesRead)
                        if (encryptedBytes != null) {
                            outputStream.write(encryptedBytes)
                        }
                    }
                    
                    // 寫入最後的加密數據
                    val finalBytes = cipher.doFinal()
                    outputStream.write(finalBytes)
                }
            }
            
            Result.success(outputFile)
        } catch (e: Exception) {
            Result.failure(
                EncryptionException("File encryption failed", ERROR_ENCRYPTION_FAILED, e)
            )
        }
    }
    
    /**
     * 解密文件
     * @param inputFile 加密的文件
     * @param outputFile 解密後的輸出文件
     * @return Result<File> 成功返回解密後的文件，失敗返回異常
     */
    suspend fun decryptFile(inputFile: File, outputFile: File): Result<File> = withContext(Dispatchers.IO) {
        try {
            if (!inputFile.exists()) {
                return@withContext Result.failure(
                    EncryptionException("Input file does not exist", ERROR_FILE_NOT_FOUND)
                )
            }
            
            val secretKey = getSecretKey()
            
            FileInputStream(inputFile).use { inputStream ->
                // 讀取 IV 長度和 IV
                val ivSize = inputStream.read()
                if (ivSize <= 0) {
                    return@withContext Result.failure(
                        EncryptionException("Invalid IV size", ERROR_DECRYPTION_FAILED)
                    )
                }
                
                val iv = ByteArray(ivSize)
                val ivBytesRead = inputStream.read(iv)
                if (ivBytesRead != ivSize) {
                    return@withContext Result.failure(
                        EncryptionException("Failed to read IV", ERROR_DECRYPTION_FAILED)
                    )
                }
                
                val cipher = Cipher.getInstance(TRANSFORMATION)
                val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
                cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)
                
                // 解密文件內容
                FileOutputStream(outputFile).use { outputStream ->
                    val buffer = ByteArray(BUFFER_SIZE)
                    var bytesRead: Int
                    
                    while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                        val decryptedBytes = cipher.update(buffer, 0, bytesRead)
                        if (decryptedBytes != null) {
                            outputStream.write(decryptedBytes)
                        }
                    }
                    
                    // 寫入最後的解密數據
                    val finalBytes = cipher.doFinal()
                    outputStream.write(finalBytes)
                }
            }
            
            Result.success(outputFile)
        } catch (e: Exception) {
            Result.failure(
                EncryptionException("File decryption failed", ERROR_DECRYPTION_FAILED, e)
            )
        }
    }
    
    /**
     * 加密字符串
     * @param plainText 原始字符串
     * @return Result<ByteArray> 加密後的字節數組
     */
    suspend fun encryptString(plainText: String): Result<ByteArray> = withContext(Dispatchers.IO) {
        try {
            val secretKey = getSecretKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            
            val iv = cipher.iv
            val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            
            // 組合 IV 和加密數據
            val result = ByteArray(1 + iv.size + encryptedBytes.size)
            result[0] = iv.size.toByte()
            System.arraycopy(iv, 0, result, 1, iv.size)
            System.arraycopy(encryptedBytes, 0, result, 1 + iv.size, encryptedBytes.size)
            
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(
                EncryptionException("String encryption failed", ERROR_ENCRYPTION_FAILED, e)
            )
        }
    }
    
    /**
     * 解密字符串
     * @param encryptedData 加密的字節數組
     * @return Result<String> 解密後的字符串
     */
    suspend fun decryptString(encryptedData: ByteArray): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (encryptedData.isEmpty()) {
                return@withContext Result.failure(
                    EncryptionException("Empty encrypted data", ERROR_DECRYPTION_FAILED)
                )
            }
            
            val ivSize = encryptedData[0].toInt()
            val iv = ByteArray(ivSize)
            System.arraycopy(encryptedData, 1, iv, 0, ivSize)
            
            val encryptedBytes = ByteArray(encryptedData.size - 1 - ivSize)
            System.arraycopy(encryptedData, 1 + ivSize, encryptedBytes, 0, encryptedBytes.size)
            
            val secretKey = getSecretKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)
            
            val decryptedBytes = cipher.doFinal(encryptedBytes)
            val plainText = String(decryptedBytes, Charsets.UTF_8)
            
            Result.success(plainText)
        } catch (e: Exception) {
            Result.failure(
                EncryptionException("String decryption failed", ERROR_DECRYPTION_FAILED, e)
            )
        }
    }
    
    /**
     * 刪除加密密鑰（用於數據完全刪除）
     */
    fun deleteEncryptionKey() {
        try {
            if (keyStore.containsAlias(KEY_ALIAS)) {
                keyStore.deleteEntry(KEY_ALIAS)
            }
        } catch (e: Exception) {
            throw EncryptionException("Failed to delete encryption key", ERROR_KEY_GENERATION_FAILED, e)
        }
    }
    
    /**
     * 檢查密鑰是否存在
     */
    fun hasEncryptionKey(): Boolean {
        return keyStore.containsAlias(KEY_ALIAS)
    }
    
    /**
     * 創建加密文件的存儲目錄
     * @param subDir 子目錄名稱
     * @return 創建的目錄
     */
    fun createEncryptedStorageDir(subDir: String = "encrypted_files"): File {
        val dir = File(context.filesDir, subDir)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }
    
    /**
     * 獲取加密文件的路徑
     * @param originalFileName 原始文件名
     * @param subDir 子目錄
     * @return 加密文件的完整路徑
     */
    fun getEncryptedFilePath(originalFileName: String, subDir: String = "encrypted_files"): String {
        val dir = createEncryptedStorageDir(subDir)
        val encryptedFileName = "${System.currentTimeMillis()}_${originalFileName}.enc"
        return File(dir, encryptedFileName).absolutePath
    }
}

/**
 * 加密異常類
 */
class EncryptionException(
    message: String,
    val errorCode: String,
    cause: Throwable? = null
) : Exception(message, cause)

