package com.youthcareerguide.app.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlin.math.min

/**
 * 图片处理工具类
 * 用于压缩和优化图片，避免内存溢出
 */
object ImageUtils {
    
    // 最大图片宽度
    private const val MAX_WIDTH = 1920
    // 最大图片高度
    private const val MAX_HEIGHT = 1920
    // JPEG压缩质量
    private const val JPEG_QUALITY = 85
    
    /**
     * 从URI安全地加载Bitmap
     * 自动压缩大图片以避免OOM
     */
    fun loadBitmapFromUri(context: Context, uri: Uri, maxWidth: Int = MAX_WIDTH, maxHeight: Int = MAX_HEIGHT): Bitmap? {
        try {
            // 第一步：只读取图片尺寸，不加载实际图片
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BitmapFactory.decodeStream(inputStream, null, options)
            }
            
            // 计算合适的采样率
            options.inSampleSize = calculateInSampleSize(options, maxWidth, maxHeight)
            
            // 第二步：使用采样率加载图片
            options.inJustDecodeBounds = false
            options.inPreferredConfig = Bitmap.Config.RGB_565 // 使用更少内存
            
            val bitmap = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BitmapFactory.decodeStream(inputStream, null, options)
            }
            
            // 处理图片旋转问题
            return bitmap?.let { correctOrientation(context, uri, it) }
            
        } catch (e: OutOfMemoryError) {
            e.printStackTrace()
            // 如果还是OOM，尝试更激进的压缩
            return loadBitmapFromUri(context, uri, maxWidth / 2, maxHeight / 2)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
    
    /**
     * 计算图片采样率
     * 采样率越大，图片越小
     */
    private fun calculateInSampleSize(
        options: BitmapFactory.Options,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        val height = options.outHeight
        val width = options.outWidth
        var inSampleSize = 1
        
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            
            // 计算最大的inSampleSize值，确保宽高都大于等于要求的宽高
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        
        return inSampleSize
    }
    
    /**
     * 纠正图片方向
     * 某些相机拍摄的照片可能需要旋转
     */
    private fun correctOrientation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                val exif = ExifInterface(inputStream)
                val orientation = exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
                
                val matrix = Matrix()
                when (orientation) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                    ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                    ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                    ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
                    ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
                    else -> return bitmap
                }
                
                return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
        
        return bitmap
    }
    
    /**
     * 压缩Bitmap为JPEG字节数组
     */
    fun compressBitmap(bitmap: Bitmap, quality: Int = JPEG_QUALITY): ByteArray {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        return outputStream.toByteArray()
    }
    
    /**
     * 缩放Bitmap到指定大小
     */
    fun scaleBitmap(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        
        if (width <= maxWidth && height <= maxHeight) {
            return bitmap
        }
        
        val scale = min(maxWidth.toFloat() / width, maxHeight.toFloat() / height)
        val newWidth = (width * scale).toInt()
        val newHeight = (height * scale).toInt()
        
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
    
    /**
     * 计算Bitmap占用的内存大小（字节）
     */
    fun calculateBitmapSize(bitmap: Bitmap): Int {
        return bitmap.byteCount
    }
    
    /**
     * 计算Bitmap占用的内存大小（MB）
     */
    fun calculateBitmapSizeMB(bitmap: Bitmap): Double {
        return calculateBitmapSize(bitmap) / (1024.0 * 1024.0)
    }
}

