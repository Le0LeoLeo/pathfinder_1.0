package com.youthcareerguide.app.resume

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.youthcareerguide.app.resume.data.database.ResumeDatabase
import com.youthcareerguide.app.resume.data.entity.ResumeEntity
import com.youthcareerguide.app.resume.data.entity.ResumeTemplateEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.*

/**
 * ResumeBuilderAI 基本功能測試
 */
@RunWith(AndroidJUnit4::class)
class ResumeBuilderAITest {
    
    private lateinit var context: Context
    private lateinit var database: ResumeDatabase
    
    @Before
    fun setup() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        database = ResumeDatabase.getDatabase(context)
    }
    
    @After
    fun tearDown() {
        database.close()
    }
    
    @Test
    fun testDatabaseOperations() = runBlocking {
        // 測試數據庫基本操作
        val resumeDao = database.resumeDao()
        val templateDao = database.resumeTemplateDao()
        
        // 創建測試履歷
        val testResume = ResumeEntity(
            id = "test_resume_1",
            name = "測試履歷",
            originalFileName = "test.pdf",
            originalFilePath = "/test/path",
            copiedFilePath = "/test/copied/path",
            ocrText = "測試 OCR 文字",
            aiAnalysis = "{\"name\":\"張三\"}",
            templateId = "template_simple",
            templateData = "",
            pdfPath = null,
            createdAt = Date(),
            updatedAt = Date(),
            isFavorite = false
        )
        
        // 插入履歷
        resumeDao.insertResume(testResume)
        
        // 查詢履歷
        val retrievedResume = resumeDao.getResumeById("test_resume_1")
        assert(retrievedResume != null)
        assert(retrievedResume?.name == "測試履歷")
        
        // 更新履歷
        val updatedResume = testResume.copy(name = "更新的履歷")
        resumeDao.updateResume(updatedResume)
        
        // 驗證更新
        val updatedRetrievedResume = resumeDao.getResumeById("test_resume_1")
        assert(updatedRetrievedResume?.name == "更新的履歷")
        
        // 刪除履歷
        resumeDao.deleteResumeById("test_resume_1")
        
        // 驗證刪除
        val deletedResume = resumeDao.getResumeById("test_resume_1")
        assert(deletedResume == null)
    }
    
    @Test
    fun testTemplateOperations() = runBlocking {
        val templateDao = database.resumeTemplateDao()
        
        // 創建測試模板
        val testTemplate = ResumeTemplateEntity(
            id = "test_template_1",
            name = "測試模板",
            description = "測試模板描述",
            category = "測試",
            previewImagePath = null,
            templateConfig = "{\"id\":\"test_template_1\"}",
            isDefault = false,
            isActive = true,
            createdAt = Date(),
            updatedAt = Date()
        )
        
        // 插入模板
        templateDao.insertTemplate(testTemplate)
        
        // 查詢模板
        val retrievedTemplate = templateDao.getTemplateById("test_template_1")
        assert(retrievedTemplate != null)
        assert(retrievedTemplate?.name == "測試模板")
        
        // 刪除模板
        templateDao.deleteTemplate(testTemplate)
        
        // 驗證刪除
        val deletedTemplate = templateDao.getTemplateById("test_template_1")
        assert(deletedTemplate == null)
    }
}
