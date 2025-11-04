# 📋 Part 5 - 代碼風格與測試

> 統一代碼風格，添加測試覆蓋

---

## 5. 代碼風格與測試

### 5.1 統一代碼風格

#### Step 1: 註釋語言統一

**問題**：中英混合註釋

**建議標準**：
- 公開 API：英文 KDoc
- 內部實現：中文或英文（保持一致）
- 用戶可見字符串：中文

**示例**：

```kotlin
/**
 * Resume Data Repository
 * Manages CRUD operations for resume data entries
 * 
 * @property resumeDataDao Data access object for resume data
 * @property encryptionManager Handles sensitive data encryption
 */
@Singleton
class ResumeDataRepository @Inject constructor(
    private val resumeDataDao: ResumeDataDao,
    private val encryptionManager: EncryptionManager
) {
    
    /**
     * Get all resume data for a user
     * 
     * @param userId User identifier
     * @return Flow of resume data list
     */
    fun getResumeDataByUserId(userId: String): Flow<List<ResumeDataEntity>> {
        return resumeDataDao.getResumeDataByUserId(userId)
    }
    
    /**
     * Insert or update resume data
     * Encrypts sensitive fields before storage
     * 
     * @param data Resume data entity
     * @return Result indicating success or failure
     */
    suspend fun saveResumeData(data: ResumeDataEntity): AppResult<Unit> {
        return try {
            // Encrypt sensitive fields
            val encrypted = encryptSensitiveFields(data)
            
            // Save to database
            resumeDataDao.insertResumeData(encrypted)
            
            AppResult.Success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Failed to save resume data")
            AppResult.Error(e.toAppError())
        }
    }
    
    // Private helper methods can use Chinese or English consistently
    private fun encryptSensitiveFields(data: ResumeDataEntity): ResumeDataEntity {
        // Implementation...
        return data
    }
}
```

---

#### Step 2: 命名規範

**問題**：變數和函數命名不一致

**規範**：

```kotlin
// ✅ 好的命名
class ResumeDataRepository
fun getResumeDataByUserId(userId: String)
val isProcessing: Boolean
private val TAG = "ResumeDataRepository"

// ❌ 避免的命名
class resume_data_repo // 使用 camelCase
fun get_resume_data(id: String) // 使用 camelCase
val is_processing: Boolean // 使用 camelCase
private val tag = "resume_data" // 常量使用 UPPER_SNAKE_CASE
```

---

#### Step 3: 移除重複代碼

**問題**：多處相似的錯誤處理代碼

**解決方案**：創建擴展函數

```kotlin
// feature/resume/src/main/java/com/youthcareerguide/feature/resume/utils/RepositoryExtensions.kt
package com.youthcareerguide.feature.resume.utils

import com.youthcareerguide.feature.resume.data.model.AppError
import com.youthcareerguide.feature.resume.data.model.AppResult
import timber.log.Timber

/**
 * Execute database operation with error handling
 */
suspend fun <T> executeDatabaseOperation(
    operation: suspend () -> T
): AppResult<T> {
    return try {
        val result = operation()
        AppResult.Success(result)
    } catch (e: Exception) {
        Timber.e(e, "Database operation failed")
        AppResult.Error(e.toAppError())
    }
}

/**
 * Execute network operation with error handling and retry
 */
suspend fun <T> executeNetworkOperation(
    maxRetries: Int = 3,
    operation: suspend () -> T
): AppResult<T> {
    var lastError: Exception? = null
    
    repeat(maxRetries) { attempt ->
        try {
            val result = operation()
            return AppResult.Success(result)
        } catch (e: Exception) {
            lastError = e
            val error = e.toAppError()
            
            if (!error.isRetryable || attempt == maxRetries - 1) {
                return AppResult.Error(error)
            }
            
            Timber.w("Network operation failed (attempt ${attempt + 1}), retrying...")
            kotlinx.coroutines.delay(1000L * (attempt + 1))
        }
    }
    
    return AppResult.Error(lastError!!.toAppError())
}

/**
 * Map Result to AppResult
 */
fun <T> Result<T>.toAppResult(): AppResult<T> {
    return fold(
        onSuccess = { AppResult.Success(it) },
        onFailure = { AppResult.Error(it.toAppError()) }
    )
}
```

**使用示例**：

```kotlin
class ResumeDataRepository @Inject constructor(
    private val resumeDataDao: ResumeDataDao
) {
    
    suspend fun saveResumeData(data: ResumeDataEntity): AppResult<Unit> {
        return executeDatabaseOperation {
            resumeDataDao.insertResumeData(data)
        }
    }
    
    suspend fun getResumeDataById(id: String): AppResult<ResumeDataEntity?> {
        return executeDatabaseOperation {
            resumeDataDao.getResumeDataById(id)
        }
    }
}
```

---

### 5.2 Hilt 依賴注入完善

#### Step 1: Worker 注入配置

```kotlin
// app/src/main/java/com/youthcareerguide/app/di/WorkerModule.kt
package com.youthcareerguide.app.di

import androidx.work.WorkManager
import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object WorkerModule {
    
    @Provides
    @Singleton
    fun provideWorkManager(
        @ApplicationContext context: Context
    ): WorkManager {
        return WorkManager.getInstance(context)
    }
}
```

#### Step 2: 確保所有 Worker 使用 @HiltWorker

```kotlin
// ✅ 正確的 Worker 定義
@HiltWorker
class OCRProcessingWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val baiduOcrService: BaiduOcrService,
    private val fileDao: FileDao
) : CoroutineWorker(context, params) {
    // ...
}

// ❌ 錯誤（缺少 @HiltWorker）
class OCRProcessingWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    private val baiduOcrService = BaiduOcrService() // 直接實例化
}
```

---

### 5.3 單元測試

#### Step 1: 添加測試依賴

```gradle
// feature/resume/build.gradle.kts
dependencies {
    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("io.mockk:mockk:1.13.8")
    testImplementation("app.cash.turbine:turbine:1.0.0")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    
    // Android Testing
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4:1.5.4")
    androidTestImplementation("com.google.dagger:hilt-android-testing:2.48.1")
    kspAndroidTest("com.google.dagger:hilt-android-compiler:2.48.1")
}
```

#### Step 2: Repository 測試

```kotlin
// feature/resume/src/test/java/com/youthcareerguide/feature/resume/data/repository/ResumeDataRepositoryTest.kt
package com.youthcareerguide.feature.resume.data.repository

import com.youthcareerguide.feature.resume.data.dao.ResumeDataDao
import com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity
import com.youthcareerguide.feature.resume.data.model.AppResult
import io.mockk.*
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ResumeDataRepositoryTest {
    
    private lateinit var repository: ResumeDataRepository
    private lateinit var mockDao: ResumeDataDao
    
    @Before
    fun setup() {
        mockDao = mockk()
        repository = ResumeDataRepository(mockDao)
    }
    
    @After
    fun teardown() {
        unmockkAll()
    }
    
    @Test
    fun `getResumeDataByUserId returns data successfully`() = runTest {
        // Given
        val userId = "user123"
        val mockData = listOf(
            ResumeDataEntity(
                id = "1",
                userId = userId,
                dataType = "CERTIFICATE",
                title = "Test Certificate",
                description = "Test Description"
            )
        )
        coEvery { mockDao.getResumeDataByUserId(userId) } returns flowOf(mockData)
        
        // When
        val result = repository.getResumeDataByUserId(userId)
        
        // Then
        result.collect { data ->
            assertEquals(1, data.size)
            assertEquals("Test Certificate", data[0].title)
        }
        coVerify { mockDao.getResumeDataByUserId(userId) }
    }
    
    @Test
    fun `saveResumeData handles success`() = runTest {
        // Given
        val data = ResumeDataEntity(
            id = "1",
            userId = "user123",
            dataType = "AWARD",
            title = "Test Award",
            description = "Description"
        )
        coEvery { mockDao.insertResumeData(data) } just Runs
        
        // When
        val result = repository.saveResumeData(data)
        
        // Then
        assertTrue(result is AppResult.Success)
        coVerify { mockDao.insertResumeData(data) }
    }
    
    @Test
    fun `saveResumeData handles database error`() = runTest {
        // Given
        val data = ResumeDataEntity(
            id = "1",
            userId = "user123",
            dataType = "AWARD",
            title = "Test",
            description = "Desc"
        )
        val exception = Exception("Database error")
        coEvery { mockDao.insertResumeData(data) } throws exception
        
        // When
        val result = repository.saveResumeData(data)
        
        // Then
        assertTrue(result is AppResult.Error)
        val error = (result as AppResult.Error).error
        assertNotNull(error.message)
    }
}
```

#### Step 3: ViewModel 測試

```kotlin
// feature/resume/src/test/java/com/youthcareerguide/feature/resume/ui/viewmodel/RichTextEditorViewModelTest.kt
package com.youthcareerguide.feature.resume.ui.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.youthcareerguide.feature.resume.ai.DeepSeekService
import com.youthcareerguide.feature.resume.data.repository.ResumeDataRepository
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class RichTextEditorViewModelTest {
    
    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()
    
    private val testDispatcher = StandardTestDispatcher()
    
    private lateinit var viewModel: RichTextEditorViewModel
    private lateinit var mockDeepSeekService: DeepSeekService
    private lateinit var mockRepository: ResumeDataRepository
    
    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        mockDeepSeekService = mockk()
        mockRepository = mockk()
        viewModel = RichTextEditorViewModel(mockDeepSeekService, mockRepository)
    }
    
    @After
    fun teardown() {
        Dispatchers.resetMain()
        unmockkAll()
    }
    
    @Test
    fun `optimizeText calls DeepSeek and returns result`() = runTest {
        // Given
        val originalText = "<p>Original text</p>"
        val optimizedText = "Optimized text"
        var callbackInvoked = false
        
        coEvery {
            mockDeepSeekService.optimizeDescription(any(), any(), any())
        } returns Result.success(optimizedText)
        
        // When
        viewModel.optimizeText(
            text = originalText,
            dataType = "CERTIFICATE",
            onResult = { result ->
                callbackInvoked = true
                assertTrue(result.contains("Optimized"))
            },
            onError = {}
        )
        
        // Advance coroutines
        advanceUntilIdle()
        
        // Then
        assertTrue(callbackInvoked)
        coVerify { mockDeepSeekService.optimizeDescription(any(), "CERTIFICATE", null) }
    }
    
    @Test
    fun `optimizeText handles empty text`() = runTest {
        // Given
        val emptyText = ""
        var errorInvoked = false
        
        // When
        viewModel.optimizeText(
            text = emptyText,
            dataType = "AWARD",
            onResult = {},
            onError = { errorInvoked = true }
        )
        
        advanceUntilIdle()
        
        // Then
        assertTrue(errorInvoked)
        coVerify(exactly = 0) { mockDeepSeekService.optimizeDescription(any(), any(), any()) }
    }
}
```

#### Step 4: UI 測試（Compose）

```kotlin
// feature/resume/src/androidTest/java/com/youthcareerguide/feature/resume/ui/RichTextEditorScreenTest.kt
package com.youthcareerguide.feature.resume.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.youthcareerguide.feature.resume.ui.screens.RichTextEditorScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RichTextEditorScreenTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun richTextEditorScreen_displaysToolbar() {
        // Given
        composeTestRule.setContent {
            RichTextEditorScreen(
                resumeDataId = "test123",
                dataType = "測試",
                initialContent = "<p>測試內容</p>",
                onSave = {},
                onCancel = {}
            )
        }
        
        // Then
        composeTestRule.onNodeWithContentDescription("粗體").assertExists()
        composeTestRule.onNodeWithContentDescription("斜體").assertExists()
        composeTestRule.onNodeWithContentDescription("底線").assertExists()
        composeTestRule.onNodeWithContentDescription("保存").assertExists()
    }
    
    @Test
    fun richTextEditorScreen_saveButtonCallsCallback() {
        // Given
        var saveCallbackInvoked = false
        
        composeTestRule.setContent {
            RichTextEditorScreen(
                resumeDataId = "test123",
                dataType = "測試",
                initialContent = "",
                onSave = { saveCallbackInvoked = true },
                onCancel = {}
            )
        }
        
        // When
        composeTestRule.onNodeWithContentDescription("保存").performClick()
        
        // Then
        assert(saveCallbackInvoked)
    }
}
```

---

### 5.4 代碼風格檢查工具

#### Step 1: 配置 ktlint

```gradle
// build.gradle.kts (project level)
plugins {
    id("org.jlleitschuh.gradle.ktlint") version "11.6.1" apply false
}

// feature/resume/build.gradle.kts
plugins {
    id("org.jlleitschuh.gradle.ktlint")
}

ktlint {
    android.set(true)
    ignoreFailures.set(false)
    reporters {
        reporter(org.jlleitschuh.gradle.ktlint.reporter.ReporterType.PLAIN)
        reporter(org.jlleitschuh.gradle.ktlint.reporter.ReporterType.CHECKSTYLE)
    }
}
```

#### Step 2: 配置 detekt

```gradle
// build.gradle.kts (project level)
plugins {
    id("io.gitlab.arturbosch.detekt") version "1.23.3" apply false
}

// feature/resume/build.gradle.kts
plugins {
    id("io.gitlab.arturbosch.detekt")
}

detekt {
    buildUponDefaultConfig = true
    allRules = false
    config.setFrom("$projectDir/config/detekt.yml")
}

dependencies {
    detektPlugins("io.gitlab.arturbosch.detekt:detekt-formatting:1.23.3")
}
```

#### detekt.yml 配置

```yaml
# config/detekt.yml
style:
  MagicNumber:
    active: true
    ignoreNumbers: [-1, 0, 1, 2, 100]
    ignoreHashCodeFunction: true
    ignorePropertyDeclaration: true
  MaxLineLength:
    active: true
    maxLineLength: 120
  FunctionNaming:
    active: true
    functionPattern: '[a-z][a-zA-Z0-9]*'

complexity:
  LongMethod:
    active: true
    threshold: 40
  ComplexMethod:
    active: true
    threshold: 15

naming:
  VariableNaming:
    active: true
    variablePattern: '[a-z][A-Za-z0-9]*'
  TopLevelPropertyNaming:
    active: true
    constantPattern: '[A-Z_]*'
```

---

## ✅ 完成檢查清單

- [x] 統一註釋語言（英文 KDoc）
- [x] 命名規範示例
- [x] 移除重複代碼（Extensions）
- [x] Hilt 依賴注入完善
- [x] Repository 單元測試
- [x] ViewModel 測試
- [x] Compose UI 測試
- [x] ktlint 配置
- [x] detekt 配置

---

**準備進入 Part 6！** 🚀



