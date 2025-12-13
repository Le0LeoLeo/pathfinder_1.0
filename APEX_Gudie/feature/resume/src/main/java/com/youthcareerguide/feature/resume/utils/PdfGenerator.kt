package com.youthcareerguide.feature.resume.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.youthcareerguide.feature.resume.data.entity.ResumeEntity
import com.youthcareerguide.feature.resume.data.entity.UserBasicInfoEntity
import com.youthcareerguide.feature.resume.data.entity.TimelineEventEntity
import com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * PDF生成器
 * 负责将履歷数据生成为PDF文件
 */
class PdfGenerator(private val context: Context) {
    
    // PDF页面设置
    private val pageWidth = 595  // A4宽度（磅）
    private val pageHeight = 842 // A4高度（磅）
    private val margin = 50      // 页边距
    private val lineHeight = 20  // 行高
    
    // 字体大小
    private val titleSize = 24f
    private val headingSize = 18f
    private val subheadingSize = 14f
    private val bodySize = 12f
    private val smallSize = 10f
    
    /**
     * 生成完整的履歷PDF
     */
    suspend fun generateResumePdf(
        resume: ResumeEntity,
        userInfo: UserBasicInfoEntity,
        timelineEvents: List<TimelineEventEntity>,
        resumeData: List<ResumeDataEntity>,
        outputDir: File
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            // 创建PDF文档
            val pdfDocument = PdfDocument()
            var currentY = margin.toFloat()
            var pageNumber = 1
            
            // 创建第一页
            var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            var page = pdfDocument.startPage(pageInfo)
            var canvas = page.canvas
            
            // 渲染标题和基本信息
            currentY = renderHeader(canvas, userInfo, currentY)
            
            // 检查是否需要新页面
            if (currentY > pageHeight - margin * 2) {
                pdfDocument.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas
                currentY = margin.toFloat()
            }
            
            // 渲染教育背景
            currentY = renderSection(canvas, "教育背景", currentY)
            // currentY = renderEducation(canvas, resumeData, currentY)
            
            // 检查并翻页
            if (currentY > pageHeight - margin * 2) {
                pdfDocument.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas
                currentY = margin.toFloat()
            }
            
            // 渲染获奖经历
            val awards = timelineEvents.filter { it.eventType == "award" }
            if (awards.isNotEmpty()) {
                currentY = renderSection(canvas, "获奖经历", currentY)
                currentY = renderTimelineEvents(canvas, awards, currentY, pdfDocument, pageNumber)
            }
            
            // 渲染活动经历
            val activities = timelineEvents.filter { it.eventType == "activity" }
            if (activities.isNotEmpty()) {
                if (currentY > pageHeight - margin * 3) {
                    pdfDocument.finishPage(page)
                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    currentY = margin.toFloat()
                }
                currentY = renderSection(canvas, "活动经历", currentY)
                currentY = renderTimelineEvents(canvas, activities, currentY, pdfDocument, pageNumber)
            }
            
            // 渲染志愿服务
            val volunteer = timelineEvents.filter { it.eventType == "volunteer" }
            if (volunteer.isNotEmpty()) {
                if (currentY > pageHeight - margin * 3) {
                    pdfDocument.finishPage(page)
                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    currentY = margin.toFloat()
                }
                currentY = renderSection(canvas, "志愿服务", currentY)
                currentY = renderTimelineEvents(canvas, volunteer, currentY, pdfDocument, pageNumber)
            }
            
            // 完成最后一页
            pdfDocument.finishPage(page)
            
            // 保存PDF文件
            val fileName = "resume_${resume.id}_${System.currentTimeMillis()}.pdf"
            val outputFile = File(outputDir, fileName)
            
            FileOutputStream(outputFile).use { outputStream ->
                pdfDocument.writeTo(outputStream)
            }
            
            pdfDocument.close()
            
            Result.success(outputFile)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
    
    /**
     * 渲染页眉（标题和基本信息）
     */
    private fun renderHeader(
        canvas: Canvas,
        userInfo: UserBasicInfoEntity,
        startY: Float
    ): Float {
        var currentY = startY
        val paint = Paint().apply {
            isAntiAlias = true
            color = Color.BLACK
        }
        
        // 渲染姓名
        paint.textSize = titleSize
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(userInfo.userName, margin.toFloat(), currentY, paint)
        currentY += titleSize + 10
        
        // 渲染联系信息
        paint.textSize = bodySize
        paint.typeface = Typeface.DEFAULT
        
        val contactInfo = buildString {
            if (userInfo.email.isNotBlank()) append("邮箱: ${userInfo.email}  ")
            if (userInfo.phone.isNotBlank()) append("电话: ${userInfo.phone}  ")
            if (userInfo.school.isNotBlank()) append("学校: ${userInfo.school}")
        }
        
        canvas.drawText(contactInfo, margin.toFloat(), currentY, paint)
        currentY += bodySize + 20
        
        // 绘制分隔线
        paint.strokeWidth = 2f
        canvas.drawLine(
            margin.toFloat(),
            currentY,
            (pageWidth - margin).toFloat(),
            currentY,
            paint
        )
        currentY += 20
        
        return currentY
    }
    
    /**
     * 渲染章节标题
     */
    private fun renderSection(
        canvas: Canvas,
        title: String,
        startY: Float
    ): Float {
        val paint = Paint().apply {
            isAntiAlias = true
            color = Color.BLACK
            textSize = headingSize
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        
        canvas.drawText(title, margin.toFloat(), startY, paint)
        return startY + headingSize + 15
    }
    
    // renderEducation方法已移除，简化PDF生成
    
    /**
     * 渲染时间线事件
     */
    private fun renderTimelineEvents(
        canvas: Canvas,
        events: List<TimelineEventEntity>,
        startY: Float,
        pdfDocument: PdfDocument,
        pageNumber: Int
    ): Float {
        var currentY = startY
        val paint = Paint().apply {
            isAntiAlias = true
            color = Color.BLACK
        }
        
        events.forEach { event ->
            // 事件标题
            paint.textSize = subheadingSize
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(event.title, margin.toFloat(), currentY, paint)
            currentY += subheadingSize + 5
            
            // 时间
            paint.textSize = smallSize
            paint.typeface = Typeface.DEFAULT
            val dateText = formatTimestamp(event.eventDate)
            canvas.drawText(dateText, margin.toFloat(), currentY, paint)
            currentY += smallSize + 5
            
            // 描述
            paint.textSize = bodySize
            if (event.description?.isNotBlank() == true) {
                currentY = drawMultilineText(
                    canvas,
                    event.description,
                    margin.toFloat(),
                    currentY,
                    (pageWidth - margin * 2).toFloat(),
                    paint
                )
            }
            
            currentY += 15
        }
        
        return currentY
    }
    
    /**
     * 绘制多行文本
     */
    private fun drawMultilineText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint
    ): Float {
        var currentY = startY
        val words = text.split(" ")
        var currentLine = ""
        
        words.forEach { word ->
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            val testWidth = paint.measureText(testLine)
            
            if (testWidth > maxWidth && currentLine.isNotEmpty()) {
                canvas.drawText(currentLine, x, currentY, paint)
                currentY += lineHeight
                currentLine = word
            } else {
                currentLine = testLine
            }
        }
        
        if (currentLine.isNotEmpty()) {
            canvas.drawText(currentLine, x, currentY, paint)
            currentY += lineHeight
        }
        
        return currentY
    }
    
    /**
     * 格式化时间戳
     */
    private fun formatTimestamp(timestamp: Long): String {
        val date = java.util.Date(timestamp)
        val format = java.text.SimpleDateFormat("yyyy年MM月", java.util.Locale.CHINA)
        return format.format(date)
    }
}







