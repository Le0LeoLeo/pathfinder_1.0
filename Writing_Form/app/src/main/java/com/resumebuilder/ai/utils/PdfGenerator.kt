package com.resumebuilder.ai.utils

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.resumebuilder.ai.data.model.ResumeData
import com.resumebuilder.ai.data.model.ResumeTemplate
import java.io.File
import java.io.FileOutputStream

/**
 * PDF生成器
 */
class PdfGenerator(private val context: Context) {
    
    companion object {
        private const val PAGE_WIDTH = 595  // A4: 210mm = 595pt
        private const val PAGE_HEIGHT = 842 // A4: 297mm = 842pt
        private const val MARGIN = 50f
        private const val LINE_HEIGHT = 20f
    }
    
    /**
     * 生成PDF
     */
    fun generatePdf(
        resumeData: ResumeData,
        template: ResumeTemplate,
        outputFileName: String
    ): Result<File> {
        return try {
            val pdfDocument = PdfDocument()
            var currentPage = 1
            var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, currentPage).create()
            var page = pdfDocument.startPage(pageInfo)
            var canvas = page.canvas
            var yPosition = MARGIN
            
            // 解析模板颜色
            val primaryColor = parseColor(template.style.primaryColor)
            val textColor = parseColor(template.style.textColor)
            
            // 标题画笔
            val titlePaint = Paint().apply {
                color = primaryColor
                textSize = template.style.headerFontSize
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            
            // 正文画笔
            val textPaint = Paint().apply {
                color = textColor
                textSize = template.style.normalFontSize
                isAntiAlias = true
            }
            
            // 小标题画笔
            val subtitlePaint = Paint().apply {
                color = primaryColor
                textSize = template.style.normalFontSize + 2
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            
            // 绘制姓名
            canvas.drawText(resumeData.name, MARGIN, yPosition, titlePaint)
            yPosition += LINE_HEIGHT * 1.5f
            
            // 绘制联系信息
            if (resumeData.email.isNotEmpty()) {
                canvas.drawText("邮箱: ${resumeData.email}", MARGIN, yPosition, textPaint)
                yPosition += LINE_HEIGHT
            }
            if (resumeData.phone.isNotEmpty()) {
                canvas.drawText("电话: ${resumeData.phone}", MARGIN, yPosition, textPaint)
                yPosition += LINE_HEIGHT
            }
            yPosition += LINE_HEIGHT * 0.5f
            
            // 个人简介
            if (resumeData.summary.isNotEmpty()) {
                yPosition = checkNewPage(pdfDocument, page, yPosition, currentPage)
                if (yPosition == MARGIN) {
                    currentPage++
                    pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, currentPage).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                }
                
                canvas.drawText("个人简介", MARGIN, yPosition, subtitlePaint)
                yPosition += LINE_HEIGHT
                yPosition = drawMultilineText(canvas, resumeData.summary, MARGIN, yPosition, textPaint, PAGE_WIDTH - 2 * MARGIN)
                yPosition += LINE_HEIGHT
            }
            
            // 教育背景
            if (resumeData.education.isNotEmpty()) {
                yPosition = checkNewPage(pdfDocument, page, yPosition, currentPage)
                if (yPosition == MARGIN) {
                    currentPage++
                    pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, currentPage).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                }
                
                canvas.drawText("教育背景", MARGIN, yPosition, subtitlePaint)
                yPosition += LINE_HEIGHT
                
                resumeData.education.forEach { edu ->
                    yPosition = checkNewPage(pdfDocument, page, yPosition, currentPage)
                    canvas.drawText("${edu.school} - ${edu.major}", MARGIN + 10, yPosition, textPaint)
                    yPosition += LINE_HEIGHT
                    if (edu.degree.isNotEmpty()) {
                        canvas.drawText(edu.degree, MARGIN + 20, yPosition, textPaint)
                        yPosition += LINE_HEIGHT
                    }
                    if (edu.period.isNotEmpty()) {
                        canvas.drawText(edu.period, MARGIN + 20, yPosition, textPaint)
                        yPosition += LINE_HEIGHT
                    }
                }
                yPosition += LINE_HEIGHT * 0.5f
            }
            
            // 工作经验
            if (resumeData.workExperience.isNotEmpty()) {
                yPosition = checkNewPage(pdfDocument, page, yPosition, currentPage)
                if (yPosition == MARGIN) {
                    currentPage++
                    pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, currentPage).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                }
                
                canvas.drawText("工作经验", MARGIN, yPosition, subtitlePaint)
                yPosition += LINE_HEIGHT
                
                resumeData.workExperience.forEach { work ->
                    yPosition = checkNewPage(pdfDocument, page, yPosition, currentPage)
                    canvas.drawText("${work.company} - ${work.position}", MARGIN + 10, yPosition, textPaint)
                    yPosition += LINE_HEIGHT
                    canvas.drawText(work.period, MARGIN + 20, yPosition, textPaint)
                    yPosition += LINE_HEIGHT
                    work.description.forEach { desc ->
                        yPosition = checkNewPage(pdfDocument, page, yPosition, currentPage)
                        yPosition = drawMultilineText(canvas, "• $desc", MARGIN + 20, yPosition, textPaint, PAGE_WIDTH - 2 * MARGIN - 20)
                    }
                }
                yPosition += LINE_HEIGHT * 0.5f
            }
            
            // 技能
            if (resumeData.skills.isNotEmpty()) {
                yPosition = checkNewPage(pdfDocument, page, yPosition, currentPage)
                if (yPosition == MARGIN) {
                    currentPage++
                    pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, currentPage).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                }
                
                canvas.drawText("专业技能", MARGIN, yPosition, subtitlePaint)
                yPosition += LINE_HEIGHT
                val skillsText = resumeData.skills.joinToString(" • ")
                yPosition = drawMultilineText(canvas, skillsText, MARGIN + 10, yPosition, textPaint, PAGE_WIDTH - 2 * MARGIN - 10)
                yPosition += LINE_HEIGHT
            }
            
            // 项目经验
            if (resumeData.projects.isNotEmpty()) {
                yPosition = checkNewPage(pdfDocument, page, yPosition, currentPage)
                if (yPosition == MARGIN) {
                    currentPage++
                    pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, currentPage).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                }
                
                canvas.drawText("项目经验", MARGIN, yPosition, subtitlePaint)
                yPosition += LINE_HEIGHT
                
                resumeData.projects.forEach { project ->
                    yPosition = checkNewPage(pdfDocument, page, yPosition, currentPage)
                    canvas.drawText(project.name, MARGIN + 10, yPosition, textPaint)
                    yPosition += LINE_HEIGHT
                    yPosition = drawMultilineText(canvas, project.description, MARGIN + 20, yPosition, textPaint, PAGE_WIDTH - 2 * MARGIN - 20)
                    if (project.technologies.isNotEmpty()) {
                        val techText = "技术: ${project.technologies.joinToString(", ")}"
                        yPosition = drawMultilineText(canvas, techText, MARGIN + 20, yPosition, textPaint, PAGE_WIDTH - 2 * MARGIN - 20)
                    }
                }
            }
            
            pdfDocument.finishPage(page)
            
            // 保存文件
            val outputDir = File(context.filesDir, "resumes")
            if (!outputDir.exists()) outputDir.mkdirs()
            val outputFile = File(outputDir, outputFileName)
            
            FileOutputStream(outputFile).use { outputStream ->
                pdfDocument.writeTo(outputStream)
            }
            pdfDocument.close()
            
            Result.success(outputFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun checkNewPage(pdfDocument: PdfDocument, currentPage: PdfDocument.Page, yPosition: Float, pageNumber: Int): Float {
        return if (yPosition > PAGE_HEIGHT - MARGIN) {
            pdfDocument.finishPage(currentPage)
            MARGIN
        } else {
            yPosition
        }
    }
    
    private fun drawMultilineText(canvas: android.graphics.Canvas, text: String, x: Float, y: Float, paint: Paint, maxWidth: Float): Float {
        var currentY = y
        val words = text.split(" ")
        var currentLine = ""
        
        words.forEach { word ->
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            val textWidth = paint.measureText(testLine)
            
            if (textWidth > maxWidth) {
                if (currentLine.isNotEmpty()) {
                    canvas.drawText(currentLine, x, currentY, paint)
                    currentY += LINE_HEIGHT
                }
                currentLine = word
            } else {
                currentLine = testLine
            }
        }
        
        if (currentLine.isNotEmpty()) {
            canvas.drawText(currentLine, x, currentY, paint)
            currentY += LINE_HEIGHT
        }
        
        return currentY
    }
    
    private fun parseColor(colorString: String): Int {
        return try {
            Color.parseColor(colorString)
        } catch (e: Exception) {
            Color.BLACK
        }
    }
}

