package com.youthcareerguide.feature.resume.data.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import id.zelory.compressor.Compressor
import id.zelory.compressor.constraint.format
import id.zelory.compressor.constraint.quality
import id.zelory.compressor.constraint.resolution
import id.zelory.compressor.constraint.size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 图片管理器
 * 
 * 功能：
 * - 图片裁剪
 * - 图片压缩
 * - 图片旋转
 * - 格式转换
 * - 尺寸调整
 * 
 * @author Youth Career Guide Team
 * @since 2024-10-30
 */
@Singleton
class ImageManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val TEMP_IMAGE_DIR = "temp_images"
        private const val MAX_IMAGE_SIZE = 1024 * 1024 // 1MB
        private const val DEFAULT_QUALITY = 85
        private const val DEFAULT_MAX_WIDTH = 1080
        private const val DEFAULT_MAX_HEIGHT = 1920

        // 标准证件照尺寸（像素）
        const val PHOTO_2_INCH_WIDTH = 413
        const val PHOTO_2_INCH_HEIGHT = 626
        const val PHOTO_1_INCH_WIDTH = 295
        const val PHOTO_1_INCH_HEIGHT = 413
    }

    /**
     * 压缩图片
     * 
     * @param imageUri 原始图片URI
     * @param maxFileSize 最大文件大小（字节），默认1MB
     * @param maxWidth 最大宽度，默认1080px
     * @param maxHeight 最大高度，默认1920px
     * @param quality 压缩质量，默认85
     * @return 压缩后的文件
     */
    suspend fun compressImage(
        imageUri: Uri,
        maxFileSize: Long = MAX_IMAGE_SIZE.toLong(),
        maxWidth: Int = DEFAULT_MAX_WIDTH,
        maxHeight: Int = DEFAULT_MAX_HEIGHT,
        quality: Int = DEFAULT_QUALITY
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            // 1. 将URI转换为File
            val tempFile = uriToFile(imageUri).getOrElse {
                return@withContext Result.failure(it)
            }

            // 2. 使用Compressor压缩
            val compressedFile = Compressor.compress(context, tempFile) {
                resolution(maxWidth, maxHeight)
                quality(quality)
                format(Bitmap.CompressFormat.JPEG)
                size(maxFileSize)
            }

            Result.success(compressedFile)
        } catch (e: Exception) {
            Result.failure(IOException("Image compression failed", e))
        }
    }

    /**
     * 裁剪图片为指定比例
     * 
     * @param imageUri 原始图片URI
     * @param aspectRatio 宽高比（宽/高），例如：4f/3f
     * @return 裁剪后的文件
     */
    suspend fun cropImageToAspectRatio(
        imageUri: Uri,
        aspectRatio: Float = PHOTO_2_INCH_WIDTH.toFloat() / PHOTO_2_INCH_HEIGHT.toFloat()
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            // 1. 读取原始图片
            val originalBitmap = uriToBitmap(imageUri).getOrElse {
                return@withContext Result.failure(it)
            }

            // 2. 计算裁剪区域
            val originalWidth = originalBitmap.width
            val originalHeight = originalBitmap.height
            val originalRatio = originalWidth.toFloat() / originalHeight.toFloat()

            val (cropWidth, cropHeight) = if (originalRatio > aspectRatio) {
                // 原图更宽，以高度为基准
                val width = (originalHeight * aspectRatio).toInt()
                width to originalHeight
            } else {
                // 原图更高，以宽度为基准
                val height = (originalWidth / aspectRatio).toInt()
                originalWidth to height
            }

            // 3. 计算裁剪起点（居中裁剪）
            val startX = (originalWidth - cropWidth) / 2
            val startY = (originalHeight - cropHeight) / 2

            // 4. 裁剪图片
            val croppedBitmap = Bitmap.createBitmap(
                originalBitmap,
                startX,
                startY,
                cropWidth,
                cropHeight
            )

            // 5. 保存到临时文件
            val outputFile = createTempImageFile("cropped_${System.currentTimeMillis()}.jpg")
            saveBitmapToFile(croppedBitmap, outputFile, DEFAULT_QUALITY)

            // 6. 回收Bitmap
            originalBitmap.recycle()
            croppedBitmap.recycle()

            Result.success(outputFile)
        } catch (e: Exception) {
            Result.failure(IOException("Image cropping failed", e))
        }
    }

    /**
     * 调整图片大小为标准证件照尺寸
     * 
     * @param imageUri 原始图片URI
     * @param type 证件照类型（2寸或1寸）
     * @return 调整后的文件
     */
    suspend fun resizeToIdPhotoSize(
        imageUri: Uri,
        type: IdPhotoType = IdPhotoType.TWO_INCH
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val (targetWidth, targetHeight) = when (type) {
                IdPhotoType.TWO_INCH -> PHOTO_2_INCH_WIDTH to PHOTO_2_INCH_HEIGHT
                IdPhotoType.ONE_INCH -> PHOTO_1_INCH_WIDTH to PHOTO_1_INCH_HEIGHT
            }

            // 1. 读取原始图片
            val originalBitmap = uriToBitmap(imageUri).getOrElse {
                return@withContext Result.failure(it)
            }

            // 2. 调整大小
            val resizedBitmap = Bitmap.createScaledBitmap(
                originalBitmap,
                targetWidth,
                targetHeight,
                true
            )

            // 3. 保存到临时文件
            val outputFile = createTempImageFile("id_photo_${System.currentTimeMillis()}.jpg")
            saveBitmapToFile(resizedBitmap, outputFile, DEFAULT_QUALITY)

            // 4. 回收Bitmap
            originalBitmap.recycle()
            resizedBitmap.recycle()

            Result.success(outputFile)
        } catch (e: Exception) {
            Result.failure(IOException("Image resizing failed", e))
        }
    }

    /**
     * 旋转图片以修正方向
     * 
     * @param imageUri 原始图片URI
     * @return 修正方向后的文件
     */
    suspend fun fixImageOrientation(imageUri: Uri): Result<File> = withContext(Dispatchers.IO) {
        try {
            // 1. 读取EXIF信息
            val inputStream = context.contentResolver.openInputStream(imageUri)
                ?: return@withContext Result.failure(IOException("Cannot open image URI"))

            val exif = ExifInterface(inputStream)
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
            inputStream.close()

            // 2. 计算旋转角度
            val rotation = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }

            if (rotation == 0f) {
                // 不需要旋转，直接转换为文件
                return@withContext uriToFile(imageUri)
            }

            // 3. 旋转图片
            val originalBitmap = uriToBitmap(imageUri).getOrElse {
                return@withContext Result.failure(it)
            }

            val matrix = Matrix().apply { postRotate(rotation) }
            val rotatedBitmap = Bitmap.createBitmap(
                originalBitmap,
                0,
                0,
                originalBitmap.width,
                originalBitmap.height,
                matrix,
                true
            )

            // 4. 保存到临时文件
            val outputFile = createTempImageFile("rotated_${System.currentTimeMillis()}.jpg")
            saveBitmapToFile(rotatedBitmap, outputFile, DEFAULT_QUALITY)

            // 5. 回收Bitmap
            originalBitmap.recycle()
            rotatedBitmap.recycle()

            Result.success(outputFile)
        } catch (e: Exception) {
            Result.failure(IOException("Image rotation failed", e))
        }
    }

    /**
     * 完整的照片处理流程
     * 
     * @param imageUri 原始图片URI
     * @param photoType 证件照类型
     * @param maxFileSize 最大文件大小
     * @return 处理后的文件（已裁剪、调整大小、压缩）
     */
    suspend fun processIdPhoto(
        imageUri: Uri,
        photoType: IdPhotoType = IdPhotoType.TWO_INCH,
        maxFileSize: Long = 500 * 1024 // 500KB
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            // 1. 修正图片方向
            val orientedFile = fixImageOrientation(imageUri).getOrElse {
                return@withContext Result.failure(it)
            }

            // 2. 裁剪为证件照比例
            val croppedFile = cropImageToAspectRatio(
                Uri.fromFile(orientedFile),
                aspectRatio = when (photoType) {
                    IdPhotoType.TWO_INCH -> PHOTO_2_INCH_WIDTH.toFloat() / PHOTO_2_INCH_HEIGHT.toFloat()
                    IdPhotoType.ONE_INCH -> PHOTO_1_INCH_WIDTH.toFloat() / PHOTO_1_INCH_HEIGHT.toFloat()
                }
            ).getOrElse {
                return@withContext Result.failure(it)
            }

            // 3. 调整为标准尺寸
            val resizedFile = resizeToIdPhotoSize(
                Uri.fromFile(croppedFile),
                photoType
            ).getOrElse {
                return@withContext Result.failure(it)
            }

            // 4. 压缩到目标大小
            val compressedFile = compressImage(
                Uri.fromFile(resizedFile),
                maxFileSize = maxFileSize,
                maxWidth = when (photoType) {
                    IdPhotoType.TWO_INCH -> PHOTO_2_INCH_WIDTH
                    IdPhotoType.ONE_INCH -> PHOTO_1_INCH_WIDTH
                },
                maxHeight = when (photoType) {
                    IdPhotoType.TWO_INCH -> PHOTO_2_INCH_HEIGHT
                    IdPhotoType.ONE_INCH -> PHOTO_1_INCH_HEIGHT
                }
            ).getOrElse {
                return@withContext Result.failure(it)
            }

            // 5. 清理临时文件
            orientedFile.delete()
            croppedFile.delete()
            resizedFile.delete()

            Result.success(compressedFile)
        } catch (e: Exception) {
            Result.failure(IOException("Photo processing failed", e))
        }
    }

    // ==================== 辅助方法 ====================

    /**
     * URI转Bitmap
     */
    private fun uriToBitmap(uri: Uri): Result<Bitmap> {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return Result.failure(IOException("Cannot open image URI"))

            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()

            if (bitmap != null) {
                Result.success(bitmap)
            } else {
                Result.failure(IOException("Cannot decode image"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * URI转File
     */
    private suspend fun uriToFile(uri: Uri): Result<File> = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(IOException("Cannot open image URI"))

            val tempFile = createTempImageFile("temp_${System.currentTimeMillis()}.jpg")
            FileOutputStream(tempFile).use { output ->
                inputStream.copyTo(output)
            }
            inputStream.close()

            Result.success(tempFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 保存Bitmap到文件
     */
    private fun saveBitmapToFile(bitmap: Bitmap, file: File, quality: Int) {
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }
    }

    /**
     * 创建临时图片文件
     */
    private fun createTempImageFile(fileName: String): File {
        val tempDir = File(context.cacheDir, TEMP_IMAGE_DIR)
        if (!tempDir.exists()) {
            tempDir.mkdirs()
        }
        return File(tempDir, fileName)
    }

    /**
     * 清理临时文件
     */
    fun clearTempImages() {
        val tempDir = File(context.cacheDir, TEMP_IMAGE_DIR)
        if (tempDir.exists()) {
            tempDir.listFiles()?.forEach { it.delete() }
        }
    }

    /**
     * 获取图片信息
     */
    suspend fun getImageInfo(uri: Uri): Result<ImageInfo> = withContext(Dispatchers.IO) {
        try {
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }

            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BitmapFactory.decodeStream(inputStream, null, options)
            }

            val fileSize = context.contentResolver.openInputStream(uri)?.use { it.available() } ?: 0

            Result.success(
                ImageInfo(
                    width = options.outWidth,
                    height = options.outHeight,
                    mimeType = options.outMimeType ?: "image/jpeg",
                    fileSize = fileSize.toLong()
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ==================== 数据类 ====================

    /**
     * 证件照类型
     */
    enum class IdPhotoType {
        TWO_INCH,  // 2寸（413x626像素）
        ONE_INCH   // 1寸（295x413像素）
    }

    /**
     * 图片信息
     */
    data class ImageInfo(
        val width: Int,
        val height: Int,
        val mimeType: String,
        val fileSize: Long
    )
}


