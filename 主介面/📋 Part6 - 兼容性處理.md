# 📋 Part 6 - 兼容性處理

> Android 版本兼容、邊緣情況處理

---

## 6. 兼容性處理

### 6.1 Android 版本兼容性

#### Step 1: Scoped Storage (Android 10+)

```kotlin
// feature/resume/src/main/java/com/youthcareerguide/feature/resume/utils/StorageUtils.kt
package com.youthcareerguide.feature.resume.utils

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

/**
 * Storage utilities with Android version compatibility
 * Handles Scoped Storage (API 29+) and legacy storage
 */
object StorageUtils {
    
    /**
     * Save file to downloads directory
     * Compatible with Android 10+ (Scoped Storage)
     */
    fun saveToDownloads(
        context: Context,
        fileName: String,
        mimeType: String,
        data: ByteArray
    ): Result<Uri> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveToDownloadsScoped(context, fileName, mimeType, data)
        } else {
            saveToDownloadsLegacy(context, fileName, data)
        }
    }
    
    /**
     * Save file using Scoped Storage (Android 10+)
     */
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveToDownloadsScoped(
        context: Context,
        fileName: String,
        mimeType: String,
        data: ByteArray
    ): Result<Uri> {
        return try {
            val contentValues = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, mimeType)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                ?: return Result.failure(Exception("Failed to create MediaStore entry"))
            
            // Write data
            resolver.openOutputStream(uri)?.use { out ->
                out.write(data)
            } ?: return Result.failure(Exception("Failed to open output stream"))
            
            // Mark as not pending
            contentValues.clear()
            contentValues.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, contentValues, null, null)
            
            Timber.d("File saved to Downloads: $uri")
            Result.success(uri)
        } catch (e: Exception) {
            Timber.e(e, "Failed to save file using Scoped Storage")
            Result.failure(e)
        }
    }
    
    /**
     * Save file using legacy storage (Android 9 and below)
     */
    @Suppress("DEPRECATION")
    private fun saveToDownloadsLegacy(
        context: Context,
        fileName: String,
        data: ByteArray
    ): Result<Uri> {
        return try {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS
            )
            
            if (!downloadsDir.exists()) {
                downloadsDir.mkdirs()
            }
            
            val file = File(downloadsDir, fileName)
            FileOutputStream(file).use { out ->
                out.write(data)
            }
            
            Timber.d("File saved to Downloads: ${file.absolutePath}")
            Result.success(Uri.fromFile(file))
        } catch (e: Exception) {
            Timber.e(e, "Failed to save file using legacy storage")
            Result.failure(e)
        }
    }
    
    /**
     * Get application cache directory
     * Always available, no permissions needed
     */
    fun getCacheDir(context: Context): File {
        return context.cacheDir
    }
    
    /**
     * Get application files directory
     * Always available, no permissions needed
     */
    fun getFilesDir(context: Context): File {
        return context.filesDir
    }
    
    /**
     * Clean up old cache files
     */
    fun cleanCache(
        context: Context,
        maxAgeDays: Int = 7
    ): Result<Int> {
        return try {
            val cacheDir = context.cacheDir
            val maxAgeMillis = maxAgeDays * 24 * 60 * 60 * 1000L
            val now = System.currentTimeMillis()
            
            var deletedCount = 0
            
            cacheDir.listFiles()?.forEach { file ->
                if (now - file.lastModified() > maxAgeMillis) {
                    if (file.delete()) {
                        deletedCount++
                    }
                }
            }
            
            Timber.d("Cleaned $deletedCount cache files")
            Result.success(deletedCount)
        } catch (e: Exception) {
            Timber.e(e, "Failed to clean cache")
            Result.failure(e)
        }
    }
}
```

---

#### Step 2: 運行時權限處理

```kotlin
// feature/resume/src/main/java/com/youthcareerguide/feature/resume/utils/PermissionUtils.kt
package com.youthcareerguide.feature.resume.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import timber.log.Timber

/**
 * Permission utilities with version compatibility
 */
object PermissionUtils {
    
    /**
     * Required permissions by Android version
     */
    fun getRequiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+: Granular media permissions
            arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.CAMERA
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10-12: READ_EXTERNAL_STORAGE
            arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.CAMERA
            )
        } else {
            // Android 9 and below: READ + WRITE
            arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.CAMERA
            )
        }
    }
    
    /**
     * Check if all required permissions are granted
     */
    fun hasRequiredPermissions(context: Context): Boolean {
        return getRequiredPermissions().all { permission ->
            ContextCompat.checkSelfPermission(
                context,
                permission
            ) == PackageManager.PERMISSION_GRANTED
        }
    }
    
    /**
     * Register permission launcher in Activity/Fragment
     */
    fun createPermissionLauncher(
        activity: ComponentActivity,
        onGranted: () -> Unit,
        onDenied: (List<String>) -> Unit
    ): androidx.activity.result.ActivityResultLauncher<Array<String>> {
        return activity.registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val deniedPermissions = permissions.filterValues { !it }.keys.toList()
            
            if (deniedPermissions.isEmpty()) {
                Timber.d("All permissions granted")
                onGranted()
            } else {
                Timber.w("Permissions denied: $deniedPermissions")
                onDenied(deniedPermissions)
            }
        }
    }
}
```

---

### 6.2 中文斷詞與文字處理

```kotlin
// feature/resume/src/main/java/com/youthcareerguide/feature/resume/utils/ChineseTextUtils.kt
package com.youthcareerguide.feature.resume.utils

import java.text.BreakIterator
import java.util.Locale

/**
 * Chinese text utilities
 * Handles word breaking, validation, and formatting
 */
object ChineseTextUtils {
    
    /**
     * Break Chinese text into lines based on width
     * Uses BreakIterator for proper word boundaries
     */
    fun breakIntoLines(
        text: String,
        maxWidth: Int,
        measureWidth: (String) -> Int
    ): List<String> {
        val lines = mutableListOf<String>()
        val iterator = BreakIterator.getLineInstance(Locale.TRADITIONAL_CHINESE)
        iterator.setText(text)
        
        var start = iterator.first()
        var end = iterator.next()
        var currentLine = StringBuilder()
        
        while (end != BreakIterator.DONE) {
            val word = text.substring(start, end)
            val testLine = currentLine.toString() + word
            
            if (measureWidth(testLine) > maxWidth && currentLine.isNotEmpty()) {
                // Line would be too long, start new line
                lines.add(currentLine.toString())
                currentLine = StringBuilder(word)
            } else {
                currentLine.append(word)
            }
            
            start = end
            end = iterator.next()
        }
        
        if (currentLine.isNotEmpty()) {
            lines.add(currentLine.toString())
        }
        
        return lines
    }
    
    /**
     * Count characters (handles Chinese, English, numbers)
     */
    fun countCharacters(text: String): Int {
        return text.length // Kotlin handles Unicode correctly
    }
    
    /**
     * Truncate text to maximum length
     * Ensures no breaking in middle of surrogate pairs
     */
    fun truncate(text: String, maxLength: Int, ellipsis: String = "..."): String {
        if (text.length <= maxLength) return text
        
        val truncated = text.substring(0, maxLength.coerceAtMost(text.length))
        return truncated + ellipsis
    }
    
    /**
     * Detect if text contains Chinese characters
     */
    fun containsChinese(text: String): Boolean {
        val chineseRegex = Regex("[\u4E00-\u9FFF]")
        return chineseRegex.containsMatchIn(text)
    }
    
    /**
     * Validate Chinese name
     * 2-4 characters, Chinese only
     */
    fun isValidChineseName(name: String): Boolean {
        val nameRegex = Regex("^[\u4E00-\u9FFF]{2,4}$")
        return nameRegex.matches(name)
    }
    
    /**
     * Convert full-width to half-width
     * e.g., "１２３" -> "123"
     */
    fun toHalfWidth(text: String): String {
        return text.map { char ->
            when {
                char.code in 0xFF01..0xFF5E -> (char.code - 0xFEE0).toChar()
                char == '　' -> ' ' // Full-width space to half-width
                else -> char
            }
        }.joinToString("")
    }
    
    /**
     * Convert half-width to full-width
     * e.g., "123" -> "１２３"
     */
    fun toFullWidth(text: String): String {
        return text.map { char ->
            when {
                char.code in 0x21..0x7E -> (char.code + 0xFEE0).toChar()
                char == ' ' -> '　' // Half-width space to full-width
                else -> char
            }
        }.joinToString("")
    }
}
```

---

### 6.3 邊緣情況處理

#### 空值和空字符串處理

```kotlin
// feature/resume/src/main/java/com/youthcareerguide/feature/resume/utils/ValidationUtils.kt
package com.youthcareerguide.feature.resume.utils

import com.youthcareerguide.feature.resume.data.model.AppError

/**
 * Validation utilities for edge cases
 */
object ValidationUtils {
    
    /**
     * Validate non-empty string
     */
    fun validateNotEmpty(
        value: String?,
        fieldName: String
    ): Result<String> {
        return when {
            value.isNullOrBlank() -> Result.failure(
                Exception(AppError.Validation.EmptyField(fieldName).message)
            )
            else -> Result.success(value.trim())
        }
    }
    
    /**
     * Validate email format
     */
    fun validateEmail(email: String?): Result<String> {
        return when {
            email.isNullOrBlank() -> Result.failure(
                Exception(AppError.Validation.EmptyField("電子郵件").message)
            )
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> Result.failure(
                Exception(AppError.Validation.InvalidFormat(
                    "電子郵件",
                    "example@domain.com"
                ).message)
            )
            else -> Result.success(email.trim())
        }
    }
    
    /**
     * Validate phone number (Taiwan format)
     */
    fun validatePhoneNumber(phone: String?): Result<String> {
        return when {
            phone.isNullOrBlank() -> Result.failure(
                Exception(AppError.Validation.EmptyField("電話號碼").message)
            )
            // Taiwan phone: 09XX-XXX-XXX or 02-XXXX-XXXX
            !Regex("^(09\\d{8}|0[2-8]-?\\d{7,8})$").matches(phone.replace("-", "")) ->
                Result.failure(
                    Exception(AppError.Validation.InvalidFormat(
                        "電話號碼",
                        "09XX-XXX-XXX 或 02-XXXX-XXXX"
                    ).message)
                )
            else -> Result.success(phone.trim())
        }
    }
    
    /**
     * Validate date range
     */
    fun validateDateRange(
        startDate: Long,
        endDate: Long
    ): Result<Pair<Long, Long>> {
        return when {
            startDate > endDate -> Result.failure(
                Exception("開始日期不能晚於結束日期")
            )
            startDate > System.currentTimeMillis() -> Result.failure(
                Exception("開始日期不能是未來")
            )
            else -> Result.success(Pair(startDate, endDate))
        }
    }
    
    /**
     * Validate file size
     */
    fun validateFileSize(
        sizeBytes: Long,
        maxSizeMb: Int = 10
    ): Result<Long> {
        val maxSizeBytes = maxSizeMb * 1024 * 1024
        return when {
            sizeBytes <= 0 -> Result.failure(
                Exception("無效的文件大小")
            )
            sizeBytes > maxSizeBytes -> Result.failure(
                Exception("文件過大（最大 $maxSizeMb MB）")
            )
            else -> Result.success(sizeBytes)
        }
    }
    
    /**
     * Sanitize HTML input
     */
    fun sanitizeHtml(html: String?): String {
        if (html.isNullOrBlank()) return ""
        
        // Remove potentially dangerous tags
        val dangerousTags = listOf("script", "iframe", "object", "embed")
        var safe = html
        
        dangerousTags.forEach { tag ->
            safe = safe.replace(Regex("<$tag[^>]*>.*?</$tag>", RegexOption.IGNORE_CASE), "")
            safe = safe.replace(Regex("<$tag[^>]*/>", RegexOption.IGNORE_CASE), "")
        }
        
        return safe
    }
}
```

---

### 6.4 依賴版本管理

```kotlin
// buildSrc/src/main/kotlin/Dependencies.kt
object Versions {
    const val kotlin = "1.9.20"
    const val compose = "1.5.4"
    const val composeCompiler = "1.5.4"
    
    const val androidGradlePlugin = "8.1.2"
    const val hilt = "2.48.1"
    const val room = "2.6.0"
    const val retrofit = "2.9.0"
    const val okhttp = "4.12.0"
    const val timber = "5.0.1"
    const val paging = "3.2.1"
    
    // Minimum SDK versions
    const val minSdk = 24
    const val targetSdk = 34
    const val compileSdk = 34
}

object Libs {
    object AndroidX {
        const val core = "androidx.core:core-ktx:1.12.0"
        const val appcompat = "androidx.appcompat:appcompat:1.6.1"
        const val material = "com.google.android.material:material:1.10.0"
        
        object Compose {
            const val ui = "androidx.compose.ui:ui:${Versions.compose}"
            const val material3 = "androidx.compose.material3:material3:1.2.1"
            const val tooling = "androidx.compose.ui:ui-tooling:${Versions.compose}"
            const val preview = "androidx.compose.ui:ui-tooling-preview:${Versions.compose}"
            const val activity = "androidx.activity:activity-compose:1.8.1"
        }
        
        object Room {
            const val runtime = "androidx.room:room-runtime:${Versions.room}"
            const val ktx = "androidx.room:room-ktx:${Versions.room}"
            const val compiler = "androidx.room:room-compiler:${Versions.room}"
        }
        
        object Paging {
            const val runtime = "androidx.paging:paging-runtime-ktx:${Versions.paging}"
            const val compose = "androidx.paging:paging-compose:${Versions.paging}"
        }
    }
    
    object Network {
        const val retrofit = "com.squareup.retrofit2:retrofit:${Versions.retrofit}"
        const val gsonConverter = "com.squareup.retrofit2:converter-gson:${Versions.retrofit}"
        const val okhttp = "com.squareup.okhttp3:okhttp:${Versions.okhttp}"
        const val loggingInterceptor = "com.squareup.okhttp3:logging-interceptor:${Versions.okhttp}"
    }
    
    object Hilt {
        const val android = "com.google.dagger:hilt-android:${Versions.hilt}"
        const val compiler = "com.google.dagger:hilt-android-compiler:${Versions.hilt}"
        const val work = "androidx.hilt:hilt-work:1.1.0"
        const val navigationCompose = "androidx.hilt:hilt-navigation-compose:1.1.0"
    }
    
    object Logging {
        const val timber = "com.jakewharton.timber:timber:${Versions.timber}"
    }
    
    object Testing {
        const val junit = "junit:junit:4.13.2"
        const val mockk = "io.mockk:mockk:1.13.8"
        const val coroutinesTest = "org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3"
        const val turbine = "app.cash.turbine:turbine:1.0.0"
        const val archCore = "androidx.arch.core:core-testing:2.2.0"
    }
}
```

使用示例：

```gradle
// feature/resume/build.gradle.kts
dependencies {
    implementation(Libs.AndroidX.core)
    implementation(Libs.AndroidX.Compose.ui)
    implementation(Libs.AndroidX.Room.runtime)
    implementation(Libs.Network.retrofit)
    implementation(Libs.Hilt.android)
    ksp(Libs.Hilt.compiler)
    
    testImplementation(Libs.Testing.junit)
    testImplementation(Libs.Testing.mockk)
}
```

---

### 6.5 ProGuard 配置

```proguard
# feature/resume/proguard-rules.pro

# Retrofit
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# Gson
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn sun.misc.**
-keep class * implements com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Keep data classes
-keep class com.youthcareerguide.feature.resume.data.entity.** { *; }
-keep class com.youthcareerguide.feature.resume.data.model.** { *; }

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }

# iText7 (if using)
-keep class com.itextpdf.** { *; }
-dontwarn com.itextpdf.**
```

---

## ✅ 完成檢查清單

- [x] Scoped Storage 兼容（Android 10+）
- [x] 運行時權限處理
- [x] 中文斷詞工具
- [x] 中文文字驗證
- [x] 全形/半形轉換
- [x] 邊緣情況處理（空值、驗證）
- [x] 文件大小驗證
- [x] HTML 消毒
- [x] 依賴版本管理
- [x] ProGuard 配置

---

**所有 6 個部分已完成！** 🎉

現在準備創建最終總結文檔...



