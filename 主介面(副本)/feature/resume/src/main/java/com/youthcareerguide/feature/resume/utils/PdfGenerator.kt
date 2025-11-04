package com.youthcareerguide.feature.resume.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Environment
import com.youthcareerguide.feature.resume.data.model.ResumeData
import com.youthcareerguide.feature.resume.data.entity.UserBasicInfoEntity
import com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

/**
 * PDF 生成器
 * 使用 Android 原生 PdfDocument API 生成履歷 PDF
 */
class PdfGenerator(private val context: Context) {

    /**
     * 生成履歷 PDF (旧方法，保持兼容性)
     */
    fun generateResumePdf(resumeData: ResumeData, fileName: String = "resume.pdf"): Result<File> {
        return try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 尺寸
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            // 繪製履歷內容
            drawResumeContent(canvas, resumeData)

            pdfDocument.finishPage(page)

            // 保存到文件
            val file = savePdfToFile(pdfDocument, fileName)
            pdfDocument.close()

            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 生成履历 PDF (新方法)
     */
    fun generateResumePdf(
        resumeContent: String,
        userBasicInfo: UserBasicInfoEntity?,
        resumeDataList: List<ResumeDataEntity>,
        fileName: String = "resume.pdf"
    ): File {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 尺寸
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        // 绘制履历内容
        drawNewResumeContent(canvas, resumeContent, userBasicInfo, resumeDataList)

        pdfDocument.finishPage(page)

        // 保存到文件
        val file = savePdfToFile(pdfDocument, fileName)
        pdfDocument.close()

        return file
    }
    
    /**
     * 绘制新的履历内容
     */
    private fun drawNewResumeContent(
        canvas: Canvas,
        content: String,
        userBasicInfo: UserBasicInfoEntity?,
        resumeDataList: List<ResumeDataEntity>
    ) {
        val paint = Paint()
        val margin = 50f
        var yPosition = margin + 50f

        // 绘制用户基本信息
        userBasicInfo?.let { info ->
            paint.apply {
                color = Color.BLACK
                textSize = 24f
                typeface = Typeface.DEFAULT_BOLD
            }
            canvas.drawText(info.userName, margin, yPosition, paint)
            yPosition += 40f

            paint.apply {
                textSize = 12f
                typeface = Typeface.DEFAULT
            }
            canvas.drawText("邮箱: ${info.email} | 电话: ${info.phone}", margin, yPosition, paint)
            yPosition += 20f
            canvas.drawText("城市: ${info.city} | 邮编: ${info.postalCode}", margin, yPosition, paint)
            yPosition += 40f
        }

        // 绘制AI生成的履历内容
        paint.apply {
            textSize = 12f
            typeface = Typeface.DEFAULT
        }
        val contentLines = content.split("\n")
        contentLines.forEach { line ->
            if (yPosition > 750f) return@forEach // 避免超出页面
            
            val wrappedLines = wrapText(line, 80)
            wrappedLines.forEach { wrappedLine ->
                if (yPosition > 750f) return@forEach
                canvas.drawText(wrappedLine, margin, yPosition, paint)
                yPosition += 18f
            }
        }
    }

    /**
     * 繪製履歷內容
     */
    private fun drawResumeContent(canvas: Canvas, resumeData: ResumeData) {
        val paint = Paint()
        val margin = 50f
        var yPosition = margin + 50f

        // 標題
        paint.apply {
            color = Color.BLACK
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
        }
        canvas.drawText(resumeData.name ?: "履歷", margin, yPosition, paint)
        yPosition += 40f

        // 聯繫信息
        paint.apply {
            textSize = 14f
            typeface = Typeface.DEFAULT
        }
        
        resumeData.email?.let { email ->
            canvas.drawText("郵箱: $email", margin, yPosition, paint)
            yPosition += 25f
        }
        
        resumeData.phone?.let { phone ->
            canvas.drawText("電話: $phone", margin, yPosition, paint)
            yPosition += 25f
        }

        yPosition += 20f

        // 個人簡介
        resumeData.summary?.let { summary ->
            paint.apply {
                textSize = 16f
                typeface = Typeface.DEFAULT_BOLD
            }
            canvas.drawText("個人簡介", margin, yPosition, paint)
            yPosition += 30f

            paint.apply {
                textSize = 12f
                typeface = Typeface.DEFAULT
            }
            val summaryLines = wrapText(summary, 80)
            summaryLines.forEach { line ->
                canvas.drawText(line, margin, yPosition, paint)
                yPosition += 20f
            }
            yPosition += 20f
        }

        // 教育背景
        if (!resumeData.education.isNullOrEmpty()) {
            paint.apply {
                textSize = 16f
                typeface = Typeface.DEFAULT_BOLD
            }
            canvas.drawText("教育背景", margin, yPosition, paint)
            yPosition += 30f

            paint.apply {
                textSize = 12f
                typeface = Typeface.DEFAULT
            }
            resumeData.education!!.forEach { education ->
                canvas.drawText("• ${education.institution} - ${education.degree}", margin, yPosition, paint)
                yPosition += 20f
                education.field?.let { field ->
                    canvas.drawText("  專業: $field", margin, yPosition, paint)
                    yPosition += 20f
                }
                education.endDate?.let { endDate ->
                    canvas.drawText("  畢業年份: $endDate", margin, yPosition, paint)
                    yPosition += 20f
                }
                yPosition += 10f
            }
        }

        // 工作經驗
        if (!resumeData.workExperience.isNullOrEmpty()) {
            paint.apply {
                textSize = 16f
                typeface = Typeface.DEFAULT_BOLD
            }
            canvas.drawText("工作經驗", margin, yPosition, paint)
            yPosition += 30f

            paint.apply {
                textSize = 12f
                typeface = Typeface.DEFAULT
            }
            resumeData.workExperience!!.forEach { work ->
                canvas.drawText("• ${work.company} - ${work.position}", margin, yPosition, paint)
                yPosition += 20f
                work.startDate?.let { start ->
                    work.endDate?.let { end ->
                        canvas.drawText("  時間: $start 至 $end", margin, yPosition, paint)
                        yPosition += 20f
                    }
                }
                work.description?.let { desc ->
                    val descLines = wrapText(desc, 80)
                    descLines.forEach { line ->
                        canvas.drawText("  $line", margin, yPosition, paint)
                        yPosition += 20f
                    }
                }
                yPosition += 10f
            }
        }

        // 技能
        if (!resumeData.skills.isNullOrEmpty()) {
            paint.apply {
                textSize = 16f
                typeface = Typeface.DEFAULT_BOLD
            }
            canvas.drawText("技能", margin, yPosition, paint)
            yPosition += 30f

            paint.apply {
                textSize = 12f
                typeface = Typeface.DEFAULT
            }
            val skillsText = resumeData.skills!!.joinToString(", ")
            val skillsLines = wrapText(skillsText, 80)
            skillsLines.forEach { line ->
                canvas.drawText(line, margin, yPosition, paint)
                yPosition += 20f
            }
        }
    }

    /**
     * 文字換行處理
     */
    private fun wrapText(text: String, maxCharsPerLine: Int): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var currentLine = ""

        words.forEach { word ->
            if ((currentLine + word).length <= maxCharsPerLine) {
                currentLine += if (currentLine.isEmpty()) word else " $word"
            } else {
                if (currentLine.isNotEmpty()) {
                    lines.add(currentLine)
                }
                currentLine = word
            }
        }
        if (currentLine.isNotEmpty()) {
            lines.add(currentLine)
        }
        return lines
    }

    /**
     * 保存 PDF 到文件
     */
    private fun savePdfToFile(pdfDocument: PdfDocument, fileName: String): File {
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val file = File(downloadsDir, fileName)
        
        FileOutputStream(file).use { outputStream ->
            pdfDocument.writeTo(outputStream)
        }
        
        return file
    }
}
