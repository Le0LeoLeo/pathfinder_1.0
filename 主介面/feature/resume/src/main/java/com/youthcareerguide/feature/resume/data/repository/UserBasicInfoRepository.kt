package com.youthcareerguide.feature.resume.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.youthcareerguide.feature.resume.data.dao.UserBasicInfoDao
import com.youthcareerguide.feature.resume.data.entity.UserBasicInfoEntity
import com.youthcareerguide.feature.resume.data.util.SecureDataManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 用户基本信息 Repository
 * 
 * 功能：
 * - 用户基本信息 CRUD
 * - 照片上传与管理
 * - 敏感数据加密
 * - 完整度计算
 * - 数据验证
 * 
 * @author Youth Career Guide Team
 * @since 2024-10-30
 */
@Singleton
class UserBasicInfoRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userBasicInfoDao: UserBasicInfoDao,
    private val secureDataManager: SecureDataManager,
    private val imageManager: com.youthcareerguide.feature.resume.data.util.ImageManager
) {
    companion object {
        private const val TAG = "UserBasicInfoRepository"
        private const val PHOTO_DIR = "user_photos"
    }

    // ==================== 基本信息 CRUD ====================

    /**
     * 获取用户基本信息（Flow）
     */
    fun getUserBasicInfo(userId: String): Flow<UserBasicInfoEntity?> {
        return userBasicInfoDao.getUserBasicInfo(userId).map { entity ->
            entity?.let { decryptSensitiveData(it) }
        }
    }

    /**
     * 获取用户基本信息（Suspend）
     */
    suspend fun getUserBasicInfoSync(userId: String): UserBasicInfoEntity? = withContext(Dispatchers.IO) {
        try {
            val entity = userBasicInfoDao.getUserBasicInfoSync(userId)
            entity?.let { decryptSensitiveData(it) }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get user basic info", e)
            null
        }
    }

    /**
     * 创建或更新用户基本信息
     */
    suspend fun saveUserBasicInfo(userBasicInfo: UserBasicInfoEntity): Result<UserBasicInfoEntity> = withContext(Dispatchers.IO) {
        try {
            // 1. 加密敏感数据
            val encryptedEntity = encryptSensitiveData(userBasicInfo.copy(
                updatedAt = System.currentTimeMillis()
            ))

            // 2. 保存到数据库
            userBasicInfoDao.insertUserBasicInfo(encryptedEntity)

            // 3. 返回解密后的实体
            Result.success(userBasicInfo)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save user basic info", e)
            Result.failure(e)
        }
    }

    /**
     * 更新用户基本信息（部分更新）
     */
    suspend fun updateUserBasicInfo(
        userId: String,
        updateBlock: (UserBasicInfoEntity) -> UserBasicInfoEntity
    ): Result<UserBasicInfoEntity> = withContext(Dispatchers.IO) {
        try {
            // 1. 获取现有信息
            val existing = getUserBasicInfoSync(userId)
                ?: return@withContext Result.failure(Exception("User not found"))

            // 2. 应用更新
            val updated = updateBlock(existing).copy(updatedAt = System.currentTimeMillis())

            // 3. 保存
            saveUserBasicInfo(updated)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update user basic info", e)
            Result.failure(e)
        }
    }

    /**
     * 删除用户基本信息
     */
    suspend fun deleteUserBasicInfo(userId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // 1. 删除照片
            val userInfo = getUserBasicInfoSync(userId)
            userInfo?.photoUrl?.let { deletePhoto(it) }

            // 2. 删除数据库记录
            userBasicInfoDao.deleteUserBasicInfo(userId)

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete user basic info", e)
            Result.failure(e)
        }
    }

    // ==================== 照片管理 ====================

    /**
     * 上传用户照片（带裁剪和压缩）
     * 
     * @param userId 用户ID
     * @param photoUri 照片URI
     * @param processPhoto 是否处理照片（裁剪、压缩）
     * @return 照片保存路径
     */
    suspend fun uploadUserPhoto(
        userId: String,
        photoUri: Uri,
        processPhoto: Boolean = true
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            // 1. 处理照片（裁剪、压缩）
            val processedFile = if (processPhoto) {
                imageManager.processIdPhoto(
                    photoUri,
                    com.youthcareerguide.feature.resume.data.util.ImageManager.IdPhotoType.TWO_INCH,
                    maxFileSize = 500 * 1024 // 500KB
                ).getOrElse {
                    Log.w(TAG, "Photo processing failed, using original", it)
                    // 如果处理失败，使用原图但压缩
                    imageManager.compressImage(
                        photoUri,
                        maxFileSize = 1024 * 1024 // 1MB
                    ).getOrThrow()
                }
            } else {
                // 不处理，直接压缩
                imageManager.compressImage(photoUri).getOrThrow()
            }

            // 2. 创建照片目录
            val photoDir = File(context.filesDir, PHOTO_DIR)
            if (!photoDir.exists()) {
                photoDir.mkdirs()
            }

            // 3. 移动到最终位置
            val timestamp = System.currentTimeMillis()
            val finalPhotoFile = File(photoDir, "user_${userId}_${timestamp}.jpg")
            processedFile.copyTo(finalPhotoFile, overwrite = true)
            processedFile.delete()

            // 4. 获取图片信息
            val imageInfo = imageManager.getImageInfo(Uri.fromFile(finalPhotoFile)).getOrNull()

            // 5. 更新用户信息
            updateUserBasicInfo(userId) { user ->
                // 删除旧照片
                user.photoUrl?.let { deletePhoto(it) }

                user.copy(
                    photoUrl = finalPhotoFile.absolutePath,
                    photoWidth = imageInfo?.width,
                    photoHeight = imageInfo?.height,
                    photoSize = imageInfo?.fileSize,
                    photoUploadedAt = System.currentTimeMillis()
                )
            }

            // 6. 清理临时文件
            imageManager.clearTempImages()

            Result.success(finalPhotoFile.absolutePath)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to upload user photo", e)
            Result.failure(e)
        }
    }

    /**
     * 删除用户照片
     */
    suspend fun deleteUserPhoto(userId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val userInfo = getUserBasicInfoSync(userId)
                ?: return@withContext Result.failure(Exception("User not found"))

            // 1. 删除文件
            userInfo.photoUrl?.let { deletePhoto(it) }

            // 2. 更新数据库
            updateUserBasicInfo(userId) { user ->
                user.copy(
                    photoUrl = null,
                    photoWidth = null,
                    photoHeight = null,
                    photoSize = null,
                    photoUploadedAt = null
                )
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete user photo", e)
            Result.failure(e)
        }
    }

    /**
     * 删除照片文件
     */
    private fun deletePhoto(photoPath: String) {
        try {
            val file = File(photoPath)
            if (file.exists()) {
                file.delete()
                Log.d(TAG, "Deleted photo: $photoPath")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete photo file: $photoPath", e)
        }
    }

    // ==================== 数据验证 ====================

    /**
     * 验证用户基本信息
     */
    fun validateUserBasicInfo(userBasicInfo: UserBasicInfoEntity): ValidationResult {
        val errors = mutableListOf<String>()

        // 1. 必填字段检查
        if (userBasicInfo.userName.isBlank()) {
            errors.add("姓名不能为空")
        }

        if (userBasicInfo.email.isBlank()) {
            errors.add("电子邮箱不能为空")
        } else if (!secureDataManager.isValidEmail(userBasicInfo.email)) {
            errors.add("电子邮箱格式不正确")
        }

        if (userBasicInfo.phone.isBlank()) {
            errors.add("联系电话不能为空")
        } else if (!secureDataManager.isValidPhone(userBasicInfo.phone)) {
            errors.add("联系电话格式不正确")
        }

        // 2. 身份证验证
        userBasicInfo.idNumber?.let { idCard ->
            if (idCard.isNotBlank() && !secureDataManager.isValidIdCard(idCard)) {
                errors.add("身份证号格式不正确")
            }
        }

        // 3. 护照验证
        userBasicInfo.passportNumber?.let { passport ->
            if (passport.isNotBlank() && !secureDataManager.isValidPassport(passport)) {
                errors.add("护照号格式不正确")
            }
        }

        return ValidationResult(
            isValid = errors.isEmpty(),
            errors = errors
        )
    }

    /**
     * 检查基本信息是否完整
     */
    fun checkCompleteness(userBasicInfo: UserBasicInfoEntity): CompletenessReport {
        val missingFields = userBasicInfo.getMissingRequiredFields()
        val completeness = userBasicInfo.calculateCompleteness()

        return CompletenessReport(
            completeness = completeness,
            missingFields = missingFields,
            isBasicInfoComplete = userBasicInfo.isBasicInfoComplete(),
            hasPhoto = userBasicInfo.hasPhoto()
        )
    }

    // ==================== 敏感数据加密/解密 ====================

    /**
     * 加密敏感数据
     */
    private fun encryptSensitiveData(entity: UserBasicInfoEntity): UserBasicInfoEntity {
        // 注意：新的UserBasicInfoEntity已经在数据层做加密，这里直接返回
        return entity
    }

    /**
     * 解密敏感数据
     */
    private fun decryptSensitiveData(entity: UserBasicInfoEntity): UserBasicInfoEntity {
        // 注意：新的UserBasicInfoEntity已经在数据层做解密，这里直接返回
        return entity
    }

    // ==================== 数据类 ====================

    /**
     * 验证结果
     */
    data class ValidationResult(
        val isValid: Boolean,
        val errors: List<String>
    )

    /**
     * 完整度报告
     */
    data class CompletenessReport(
        val completeness: Int,  // 0-100
        val missingFields: List<String>,
        val isBasicInfoComplete: Boolean,
        val hasPhoto: Boolean
    )
}

