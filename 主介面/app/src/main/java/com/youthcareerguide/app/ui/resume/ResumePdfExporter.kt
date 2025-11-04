package com.youthcareerguide.app.ui.resume

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.util.Log
import android.webkit.WebView
import android.print.PrintAttributes
import android.print.PrintManager
import com.youthcareerguide.app.data.model.UserProfile
import java.io.File
import java.io.FileOutputStream

/**
 * 履歷 PDF 導出工具
 * 將履歷內容導出為 PDF 文件
 */
class ResumePdfExporter {
    
    companion object {
        private const val TAG = "ResumePdfExporter"
        
        /**
         * 生成履歷文本
         */
        fun generateResumeText(
            userProfile: UserProfile?,
            dataList: List<ResumeDataItem>,
            certificateCount: Int,
            awardCount: Int,
            volunteerHours: Int
        ): String {
            val sb = StringBuilder()
            
            // 添加用户信息
            userProfile?.let {
                sb.appendLine("=== 個人資料 ===")
                sb.appendLine("姓名: ${it.name ?: "未填寫"}")
                sb.appendLine()
            }
            
            // 添加統計信息
            sb.appendLine("=== 履歷統計 ===")
            sb.appendLine("證書數量: $certificateCount")
            sb.appendLine("獎項數量: $awardCount")
            sb.appendLine("義工時數: $volunteerHours 小時")
            sb.appendLine()
            
            // 添加詳細數據
            if (dataList.isNotEmpty()) {
                sb.appendLine("=== 詳細記錄 ===")
                dataList.forEach { item ->
                    sb.appendLine("${item.title}")
                    sb.appendLine("  ${item.subtitle}")
                    sb.appendLine()
                }
            }
            
            return sb.toString()
        }
        
        /**
         * 生成履歷 HTML
         */
        fun generateResumeHtml(
            userProfile: UserProfile?,
            dataList: List<ResumeDataItem>,
            certificateCount: Int,
            awardCount: Int,
            volunteerHours: Int
        ): String {
            return """
                <html>
                <head>
                    <style>
                        body { font-family: Arial, sans-serif; padding: 20px; }
                        h1 { color: #333; }
                        .section { margin-bottom: 20px; }
                        .item { margin-bottom: 10px; }
                    </style>
                </head>
                <body>
                    <h1>個人履歷</h1>
                    <div class="section">
                        <h2>個人資料</h2>
                        <p>姓名: ${userProfile?.name ?: "未填寫"}</p>
                    </div>
                    <div class="section">
                        <h2>統計資料</h2>
                        <p>證書數量: $certificateCount</p>
                        <p>獎項數量: $awardCount</p>
                        <p>義工時數: $volunteerHours 小時</p>
                    </div>
                </body>
                </html>
            """.trimIndent()
        }
        
        /**
         * 打印 PDF
         */
        fun printPdf(context: Context, webView: WebView, jobName: String = "Resume") {
            try {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
                val printAdapter = webView.createPrintDocumentAdapter(jobName)
                printManager.print(jobName, printAdapter, PrintAttributes.Builder().build())
                Log.d(TAG, "打印任務已創建: $jobName")
            } catch (e: Exception) {
                Log.e(TAG, "打印失敗", e)
            }
        }
        
        /**
         * 導出履歷為 PDF
         * @param context 上下文
         * @param resumeData 履歷數據（HTML 或純文本）
         * @param fileName 文件名
         * @return 生成的 PDF 文件路徑，失敗返回 null
         */
        fun exportToPdf(
            context: Context,
            resumeData: String,
            fileName: String = "resume_${System.currentTimeMillis()}.pdf"
        ): String? {
            return try {
                Log.d(TAG, "開始導出 PDF: $fileName")
                
                // 創建 PDF 文件
                val pdfDocument = PdfDocument()
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                val page = pdfDocument.startPage(pageInfo)
                
                // 繪製內容
                val canvas: Canvas = page.canvas
                val paint = Paint()
                paint.textSize = 12f
                
                // 簡單文本渲染（可以後續擴展為更複雜的排版）
                var yPosition = 50f
                val lines = resumeData.split("\n")
                for (line in lines) {
                    if (yPosition > 792f) break // 防止超出頁面
                    canvas.drawText(line, 50f, yPosition, paint)
                    yPosition += 20f
                }
                
                pdfDocument.finishPage(page)
                
                // 保存文件
                val outputDir = context.getExternalFilesDir("resumes")
                outputDir?.mkdirs()
                val file = File(outputDir, fileName)
                
                FileOutputStream(file).use { out ->
                    pdfDocument.writeTo(out)
                }
                
                pdfDocument.close()
                
                Log.d(TAG, "PDF 導出成功: ${file.absolutePath}")
                file.absolutePath
                
            } catch (e: Exception) {
                Log.e(TAG, "PDF 導出失敗", e)
                null
            }
        }
        
        /**
         * 分享 PDF 文件
         */
        fun sharePdf(context: Context, pdfPath: String) {
            // 待實現：使用 Intent 分享 PDF
            Log.d(TAG, "分享 PDF: $pdfPath")
        }
    }
}



