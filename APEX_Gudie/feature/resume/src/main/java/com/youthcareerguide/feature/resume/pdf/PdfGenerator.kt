package com.youthcareerguide.feature.resume.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.youthcareerguide.feature.resume.data.entity.ResumeEntity
import com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity
import com.youthcareerguide.feature.resume.data.entity.ResumeTemplateEntity
import com.youthcareerguide.feature.resume.data.entity.UserBasicInfoEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

/**
 * PDF生成器
 * 使用Android PdfDocument API生成履历PDF
 */
class PdfGenerator(private val context: Context) {
    
    companion object {
        // A4纸张尺寸（72 DPI）
        private const val PAGE_WIDTH = 595  // 约21cm
        private const val PAGE_HEIGHT = 842  // 约29.7cm
        
        // 页边距
        private const val MARGIN_LEFT = 40
        private const val MARGIN_RIGHT = 40
        private const val MARGIN_TOP = 50
        private const val MARGIN_BOTTOM = 50
        
        // 可用内容区域
        private const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN_LEFT - MARGIN_RIGHT
        
        // 字体大小
        private const val FONT_SIZE_TITLE = 24f
        private const val FONT_SIZE_HEADER = 18f
        private const val FONT_SIZE_SUBHEADER = 14f
        private const val FONT_SIZE_BODY = 12f
        private const val FONT_SIZE_CAPTION = 10f
        
        // 行间距
        private const val LINE_SPACING = 5
        private const val SECTION_SPACING = 20
    }
    
    /**
     * 生成PDF文件
     * @param resume 履历数据
     * @param template 模板配置
     * @param basicInfo 个人基本信息
     * @param resumeData 履历项目数据列表
     * @return 生成的PDF文件
     */
    suspend fun generatePdf(
        resume: ResumeEntity,
        template: ResumeTemplateEntity,
        basicInfo: UserBasicInfoEntity?,
        resumeData: List<ResumeDataEntity>
    ): Result<File> {
        return try {
            // 创建PDF文档
            val document = PdfDocument()
            
            // 创建第一页
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas
            
            // 当前Y位置
            var currentY = MARGIN_TOP
            
            // 1. 绘制标题区域（姓名和联系信息）
            currentY = drawHeader(canvas, basicInfo, currentY)
            currentY += SECTION_SPACING
            
            // 2. 绘制个人简介（如果有的话）
            basicInfo?.careerGoal?.let { statement ->
                if (statement.isNotBlank()) {
                    currentY = drawSection(
                        canvas,
                        "个人简介",
                        statement,
                        currentY
                    )
                    currentY += SECTION_SPACING
                }
            }
            
            // 3. 绘制证书（包含教育背景）
            val certifications = resumeData.filter { it.type == ResumeDataEntity.DataType.CERTIFICATE }
            if (certifications.isNotEmpty()) {
                currentY = drawCertificationsSection(canvas, certifications, currentY)
                currentY += SECTION_SPACING
            }
            
            // 4. 绘制实习/工作经验
            val workExperience = resumeData.filter { it.type == ResumeDataEntity.DataType.INTERNSHIP }
            if (workExperience.isNotEmpty()) {
                currentY = drawWorkExperienceSection(canvas, workExperience, currentY)
                currentY += SECTION_SPACING
            }
            
            // 5. 绘制技能
            val skills = resumeData.filter { it.type == ResumeDataEntity.DataType.SKILL }
            if (skills.isNotEmpty()) {
                currentY = drawSkillsSection(canvas, skills, currentY)
                currentY += SECTION_SPACING
            }
            
            // 6. 绘制奖项
            val awards = resumeData.filter { it.type == ResumeDataEntity.DataType.AWARD }
            if (awards.isNotEmpty()) {
                currentY = drawAwardsSection(canvas, awards, currentY)
                currentY += SECTION_SPACING
            }
            
            // 7. 绘制项目
            val projects = resumeData.filter { it.type == ResumeDataEntity.DataType.PROJECT }
            if (projects.isNotEmpty()) {
                currentY = drawProjectsSection(canvas, projects, currentY)
                currentY += SECTION_SPACING
            }
            
            // 8. 绘制页脚
            drawFooter(canvas, resume.name)
            
            // 完成页面
            document.finishPage(page)
            
            // 保存PDF文件
            val outputFile = File(context.cacheDir, "resume_${System.currentTimeMillis()}.pdf")
            val outputStream = FileOutputStream(outputFile)
            document.writeTo(outputStream)
            
            // 关闭文档
            document.close()
            outputStream.close()
            
            Result.success(outputFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * 绘制标题区域（姓名和联系信息）
     */
    private fun drawHeader(
        canvas: android.graphics.Canvas,
        basicInfo: UserBasicInfoEntity?,
        startY: Int
    ): Int {
        var currentY = startY
        
        // 姓名
        val namePaint = Paint().apply {
            color = Color.BLACK
            textSize = FONT_SIZE_TITLE
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        
        val name = basicInfo?.userName ?: "姓名"
        canvas.drawText(name, MARGIN_LEFT.toFloat(), currentY.toFloat(), namePaint)
        currentY += FONT_SIZE_TITLE.toInt() + LINE_SPACING * 2
        
        // 联系信息
        val contactPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = FONT_SIZE_BODY
            isAntiAlias = true
        }
        
        val contactInfo = buildString {
            basicInfo?.email?.let { append("📧 $it  ") }
            basicInfo?.phone?.let { append("📞 $it  ") }
            basicInfo?.address?.let { append("📍 $it") }
        }
        
        if (contactInfo.isNotBlank()) {
            canvas.drawText(contactInfo, MARGIN_LEFT.toFloat(), currentY.toFloat(), contactPaint)
            currentY += FONT_SIZE_BODY.toInt() + LINE_SPACING
        }
        
        // 分隔线
        val linePaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 2f
        }
        currentY += 5
        canvas.drawLine(
            MARGIN_LEFT.toFloat(),
            currentY.toFloat(),
            (PAGE_WIDTH - MARGIN_RIGHT).toFloat(),
            currentY.toFloat(),
            linePaint
        )
        currentY += 10
        
        return currentY
    }
    
    /**
     * 绘制章节
     */
    private fun drawSection(
        canvas: android.graphics.Canvas,
        title: String,
        content: String,
        startY: Int
    ): Int {
        var currentY = startY
        
        // 章节标题
        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = FONT_SIZE_HEADER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText(title, MARGIN_LEFT.toFloat(), currentY.toFloat(), titlePaint)
        currentY += FONT_SIZE_HEADER.toInt() + LINE_SPACING
        
        // 内容
        val contentPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = FONT_SIZE_BODY
            isAntiAlias = true
        }
        
        // 分行绘制内容
        val lines = wrapText(content, CONTENT_WIDTH, contentPaint)
        lines.forEach { line ->
            canvas.drawText(line, (MARGIN_LEFT + 10).toFloat(), currentY.toFloat(), contentPaint)
            currentY += FONT_SIZE_BODY.toInt() + LINE_SPACING
        }
        
        return currentY
    }
    
    /**
     * 绘制教育背景章节
     */
    private fun drawEducationSection(
        canvas: android.graphics.Canvas,
        education: List<ResumeDataEntity>,
        startY: Int
    ): Int {
        var currentY = drawSectionTitle(canvas, "教育背景", startY)
        
        education.forEach { edu ->
            currentY = drawEducationItem(canvas, edu, currentY)
            currentY += 10
        }
        
        return currentY
    }
    
    /**
     * 绘制单个教育经历
     */
    private fun drawEducationItem(
        canvas: android.graphics.Canvas,
        edu: ResumeDataEntity,
        startY: Int
    ): Int {
        var currentY = startY
        
        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = FONT_SIZE_SUBHEADER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        
        val bodyPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = FONT_SIZE_BODY
            isAntiAlias = true
        }
        
        // 学校名称和专业
        val title = "${edu.title} - ${edu.organization ?: ""}"
        canvas.drawText(title, (MARGIN_LEFT + 10).toFloat(), currentY.toFloat(), titlePaint)
        currentY += FONT_SIZE_SUBHEADER.toInt() + LINE_SPACING
        
        // 时间段
        val dateRange = formatDateRange(edu.startDate, edu.endDate)
        canvas.drawText(dateRange, (MARGIN_LEFT + 10).toFloat(), currentY.toFloat(), bodyPaint)
        currentY += FONT_SIZE_BODY.toInt() + LINE_SPACING
        
        // 描述
        edu.description?.let { desc ->
            if (desc.isNotBlank()) {
                val lines = wrapText(desc, CONTENT_WIDTH - 20, bodyPaint)
                lines.forEach { line ->
                    canvas.drawText(line, (MARGIN_LEFT + 20).toFloat(), currentY.toFloat(), bodyPaint)
                    currentY += FONT_SIZE_BODY.toInt() + LINE_SPACING
                }
            }
        }
        
        return currentY
    }
    
    /**
     * 绘制工作经验章节
     */
    private fun drawWorkExperienceSection(
        canvas: android.graphics.Canvas,
        workExperience: List<ResumeDataEntity>,
        startY: Int
    ): Int {
        var currentY = drawSectionTitle(canvas, "工作经验", startY)
        
        workExperience.forEach { work ->
            currentY = drawWorkItem(canvas, work, currentY)
            currentY += 10
        }
        
        return currentY
    }
    
    /**
     * 绘制单个工作经历
     */
    private fun drawWorkItem(
        canvas: android.graphics.Canvas,
        work: ResumeDataEntity,
        startY: Int
    ): Int {
        var currentY = startY
        
        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = FONT_SIZE_SUBHEADER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        
        val bodyPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = FONT_SIZE_BODY
            isAntiAlias = true
        }
        
        // 职位和公司
        val title = "${work.title} - ${work.organization ?: ""}"
        canvas.drawText(title, (MARGIN_LEFT + 10).toFloat(), currentY.toFloat(), titlePaint)
        currentY += FONT_SIZE_SUBHEADER.toInt() + LINE_SPACING
        
        // 时间段
        val dateRange = formatDateRange(work.startDate, work.endDate)
        canvas.drawText(dateRange, (MARGIN_LEFT + 10).toFloat(), currentY.toFloat(), bodyPaint)
        currentY += FONT_SIZE_BODY.toInt() + LINE_SPACING
        
        // 工作描述
        work.description?.let { desc ->
            if (desc.isNotBlank()) {
                val lines = wrapText(desc, CONTENT_WIDTH - 20, bodyPaint)
                lines.forEach { line ->
                    canvas.drawText(line, (MARGIN_LEFT + 20).toFloat(), currentY.toFloat(), bodyPaint)
                    currentY += FONT_SIZE_BODY.toInt() + LINE_SPACING
                }
            }
        }
        
        return currentY
    }
    
    /**
     * 绘制技能章节
     */
    private fun drawSkillsSection(
        canvas: android.graphics.Canvas,
        skills: List<ResumeDataEntity>,
        startY: Int
    ): Int {
        var currentY = drawSectionTitle(canvas, "技能专长", startY)
        
        val bodyPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = FONT_SIZE_BODY
            isAntiAlias = true
        }
        
        skills.forEach { skill ->
            val skillText = "• ${skill.title}"
            canvas.drawText(skillText, (MARGIN_LEFT + 10).toFloat(), currentY.toFloat(), bodyPaint)
            currentY += FONT_SIZE_BODY.toInt() + LINE_SPACING
        }
        
        return currentY
    }
    
    /**
     * 绘制证书章节
     */
    private fun drawCertificationsSection(
        canvas: android.graphics.Canvas,
        certifications: List<ResumeDataEntity>,
        startY: Int
    ): Int {
        var currentY = drawSectionTitle(canvas, "证书认证", startY)
        
        certifications.forEach { cert ->
            currentY = drawCertificationItem(canvas, cert, currentY)
        }
        
        return currentY
    }
    
    /**
     * 绘制单个证书
     */
    private fun drawCertificationItem(
        canvas: android.graphics.Canvas,
        cert: ResumeDataEntity,
        startY: Int
    ): Int {
        var currentY = startY
        
        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = FONT_SIZE_BODY
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        
        val bodyPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = FONT_SIZE_CAPTION
            isAntiAlias = true
        }
        
        // 证书名称
        canvas.drawText("• ${cert.title}", (MARGIN_LEFT + 10).toFloat(), currentY.toFloat(), titlePaint)
        currentY += FONT_SIZE_BODY.toInt() + LINE_SPACING
        
        // 颁发机构和日期
        val info = "${cert.organization ?: ""} ${cert.startDate?.let { formatDate(it) } ?: ""}".trim()
        if (info.isNotBlank()) {
            canvas.drawText(info, (MARGIN_LEFT + 20).toFloat(), currentY.toFloat(), bodyPaint)
            currentY += FONT_SIZE_CAPTION.toInt() + LINE_SPACING
        }
        
        return currentY
    }
    
    /**
     * 绘制奖项章节
     */
    private fun drawAwardsSection(
        canvas: android.graphics.Canvas,
        awards: List<ResumeDataEntity>,
        startY: Int
    ): Int {
        var currentY = drawSectionTitle(canvas, "获奖经历", startY)
        
        awards.forEach { award ->
            currentY = drawAwardItem(canvas, award, currentY)
        }
        
        return currentY
    }
    
    /**
     * 绘制单个奖项
     */
    private fun drawAwardItem(
        canvas: android.graphics.Canvas,
        award: ResumeDataEntity,
        startY: Int
    ): Int {
        var currentY = startY
        
        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = FONT_SIZE_BODY
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        
        val bodyPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = FONT_SIZE_CAPTION
            isAntiAlias = true
        }
        
        // 奖项名称
        canvas.drawText("• ${award.title}", (MARGIN_LEFT + 10).toFloat(), currentY.toFloat(), titlePaint)
        currentY += FONT_SIZE_BODY.toInt() + LINE_SPACING
        
        // 颁发机构和日期
        val info = "${award.organization ?: ""} ${award.startDate?.let { formatDate(it) } ?: ""}".trim()
        if (info.isNotBlank()) {
            canvas.drawText(info, (MARGIN_LEFT + 20).toFloat(), currentY.toFloat(), bodyPaint)
            currentY += FONT_SIZE_CAPTION.toInt() + LINE_SPACING
        }
        
        return currentY
    }
    
    /**
     * 绘制项目章节
     */
    private fun drawProjectsSection(
        canvas: android.graphics.Canvas,
        projects: List<ResumeDataEntity>,
        startY: Int
    ): Int {
        var currentY = drawSectionTitle(canvas, "项目经历", startY)
        
        projects.forEach { project ->
            currentY = drawProjectItem(canvas, project, currentY)
            currentY += 10
        }
        
        return currentY
    }
    
    /**
     * 绘制单个项目
     */
    private fun drawProjectItem(
        canvas: android.graphics.Canvas,
        project: ResumeDataEntity,
        startY: Int
    ): Int {
        var currentY = startY
        
        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = FONT_SIZE_SUBHEADER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        
        val bodyPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = FONT_SIZE_BODY
            isAntiAlias = true
        }
        
        // 项目名称
        canvas.drawText(project.title, (MARGIN_LEFT + 10).toFloat(), currentY.toFloat(), titlePaint)
        currentY += FONT_SIZE_SUBHEADER.toInt() + LINE_SPACING
        
        // 时间段
        val dateRange = formatDateRange(project.startDate, project.endDate)
        canvas.drawText(dateRange, (MARGIN_LEFT + 10).toFloat(), currentY.toFloat(), bodyPaint)
        currentY += FONT_SIZE_BODY.toInt() + LINE_SPACING
        
        // 描述
        project.description?.let { desc ->
            if (desc.isNotBlank()) {
                val lines = wrapText(desc, CONTENT_WIDTH - 20, bodyPaint)
                lines.forEach { line ->
                    canvas.drawText(line, (MARGIN_LEFT + 20).toFloat(), currentY.toFloat(), bodyPaint)
                    currentY += FONT_SIZE_BODY.toInt() + LINE_SPACING
                }
            }
        }
        
        return currentY
    }
    
    /**
     * 绘制章节标题
     */
    private fun drawSectionTitle(
        canvas: android.graphics.Canvas,
        title: String,
        startY: Int
    ): Int {
        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = FONT_SIZE_HEADER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        
        canvas.drawText(title, MARGIN_LEFT.toFloat(), startY.toFloat(), titlePaint)
        return startY + FONT_SIZE_HEADER.toInt() + LINE_SPACING * 2
    }
    
    /**
     * 绘制页脚
     */
    private fun drawFooter(canvas: android.graphics.Canvas, resumeTitle: String) {
        val footerPaint = Paint().apply {
            color = Color.LTGRAY
            textSize = FONT_SIZE_CAPTION
            isAntiAlias = true
        }
        
        val footerY = PAGE_HEIGHT - MARGIN_BOTTOM / 2
        val footerText = "生成于 ${formatDate(Date())} | $resumeTitle"
        
        // 居中对齐
        val textWidth = footerPaint.measureText(footerText)
        val x = (PAGE_WIDTH - textWidth) / 2
        
        canvas.drawText(footerText, x, footerY.toFloat(), footerPaint)
    }
    
    // 辅助方法
    
    /**
     * 文本换行
     */
    private fun wrapText(text: String, maxWidth: Int, paint: Paint): List<String> {
        val lines = mutableListOf<String>()
        val words = text.split(" ")
        var currentLine = ""
        
        words.forEach { word ->
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            val width = paint.measureText(testLine)
            
            if (width > maxWidth && currentLine.isNotEmpty()) {
                lines.add(currentLine)
                currentLine = word
            } else {
                currentLine = testLine
            }
        }
        
        if (currentLine.isNotEmpty()) {
            lines.add(currentLine)
        }
        
        return lines
    }
    
    /**
     * 格式化日期
     */
    private fun formatDate(date: Date): String {
        val formatter = SimpleDateFormat("yyyy年MM月", Locale.CHINA)
        return formatter.format(date)
    }
    
    /**
     * 格式化日期范围
     */
    private fun formatDateRange(startDate: Date?, endDate: Date?): String {
        return when {
            startDate != null && endDate != null -> "${formatDate(startDate)} - ${formatDate(endDate)}"
            startDate != null -> "${formatDate(startDate)} - 至今"
            else -> ""
        }
    }
}

