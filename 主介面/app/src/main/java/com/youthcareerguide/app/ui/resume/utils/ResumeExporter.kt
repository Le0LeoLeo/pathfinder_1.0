package com.youthcareerguide.app.ui.resume.utils

import android.content.Context
import com.example.appcpa.data.dao.ResumeSummary
import com.example.appcpa.data.dao.TimelineItem
import java.text.SimpleDateFormat
import java.util.*

/**
 * 履歷導出工具類
 * 提供履歷數據的導出功能
 */
object ResumeExporter {
    
    private val dateFormat = SimpleDateFormat("yyyy年MM月dd日", Locale.getDefault())
    
    /**
     * 導出履歷為文本格式
     */
    fun exportToText(
        summary: ResumeSummary?,
        timelineItems: List<TimelineItem>
    ): String {
        val sb = StringBuilder()
        
        // 標題
        sb.appendLine("=== 學生履歷 ===")
        sb.appendLine("生成時間: ${dateFormat.format(Date())}")
        sb.appendLine()
        
        // 統計摘要
        summary?.let {
            sb.appendLine("=== 履歷統計 ===")
            sb.appendLine("學術成就: ${it.achievementCount} 項")
            sb.appendLine("課外活動: ${it.activityCount} 項")
            sb.appendLine("志願服務: ${it.volunteerHours} 小時")
            sb.appendLine("技能證書: ${it.certificateCount} 項")
            sb.appendLine("個人項目: ${it.projectCount} 項")
            sb.appendLine()
        }
        
        // 時間軸記錄
        sb.appendLine("=== 成長時間軸 ===")
        timelineItems.forEach { item ->
            val date = dateFormat.format(Date(item.date))
            sb.appendLine("[$date] ${item.name}")
            sb.appendLine("  類別: ${item.category}")
            sb.appendLine("  描述: ${item.description}")
            sb.appendLine()
        }
        
        return sb.toString()
    }
    
    /**
     * 導出履歷為HTML格式
     */
    fun exportToHtml(
        summary: ResumeSummary?,
        timelineItems: List<TimelineItem>
    ): String {
        val sb = StringBuilder()
        
        sb.appendLine("<!DOCTYPE html>")
        sb.appendLine("<html lang='zh-CN'>")
        sb.appendLine("<head>")
        sb.appendLine("    <meta charset='UTF-8'>")
        sb.appendLine("    <meta name='viewport' content='width=device-width, initial-scale=1.0'>")
        sb.appendLine("    <title>學生履歷</title>")
        sb.appendLine("    <style>")
        sb.appendLine("        body { font-family: Arial, sans-serif; margin: 20px; }")
        sb.appendLine("        .header { text-align: center; margin-bottom: 30px; }")
        sb.appendLine("        .summary { background-color: #f5f5f5; padding: 20px; border-radius: 8px; margin-bottom: 30px; }")
        sb.appendLine("        .timeline-item { border-left: 3px solid #2196F3; padding-left: 20px; margin-bottom: 20px; }")
        sb.appendLine("        .timeline-date { color: #666; font-size: 14px; }")
        sb.appendLine("        .timeline-title { font-weight: bold; margin: 5px 0; }")
        sb.appendLine("        .timeline-category { color: #2196F3; font-size: 14px; }")
        sb.appendLine("        .timeline-description { margin-top: 5px; }")
        sb.appendLine("    </style>")
        sb.appendLine("</head>")
        sb.appendLine("<body>")
        
        // 標題
        sb.appendLine("    <div class='header'>")
        sb.appendLine("        <h1>學生履歷</h1>")
        sb.appendLine("        <p>生成時間: ${dateFormat.format(Date())}</p>")
        sb.appendLine("    </div>")
        
        // 統計摘要
        summary?.let {
            sb.appendLine("    <div class='summary'>")
            sb.appendLine("        <h2>履歷統計</h2>")
            sb.appendLine("        <p>學術成就: ${it.achievementCount} 項</p>")
            sb.appendLine("        <p>課外活動: ${it.activityCount} 項</p>")
            sb.appendLine("        <p>志願服務: ${it.volunteerHours} 小時</p>")
            sb.appendLine("        <p>技能證書: ${it.certificateCount} 項</p>")
            sb.appendLine("        <p>個人項目: ${it.projectCount} 項</p>")
            sb.appendLine("    </div>")
        }
        
        // 時間軸記錄
        sb.appendLine("    <div>")
        sb.appendLine("        <h2>成長時間軸</h2>")
        timelineItems.forEach { item ->
            val date = dateFormat.format(Date(item.date))
            sb.appendLine("        <div class='timeline-item'>")
            sb.appendLine("            <div class='timeline-date'>$date</div>")
            sb.appendLine("            <div class='timeline-title'>${item.name}</div>")
            sb.appendLine("            <div class='timeline-category'>${item.category}</div>")
            sb.appendLine("            <div class='timeline-description'>${item.description}</div>")
            sb.appendLine("        </div>")
        }
        sb.appendLine("    </div>")
        
        sb.appendLine("</body>")
        sb.appendLine("</html>")
        
        return sb.toString()
    }
    
    /**
     * 導出履歷為Markdown格式
     */
    fun exportToMarkdown(
        summary: ResumeSummary?,
        timelineItems: List<TimelineItem>
    ): String {
        val sb = StringBuilder()
        
        // 標題
        sb.appendLine("# 學生履歷")
        sb.appendLine()
        sb.appendLine("**生成時間:** ${dateFormat.format(Date())}")
        sb.appendLine()
        
        // 統計摘要
        summary?.let {
            sb.appendLine("## 履歷統計")
            sb.appendLine()
            sb.appendLine("| 項目 | 數量 |")
            sb.appendLine("|------|------|")
            sb.appendLine("| 學術成就 | ${it.achievementCount} 項 |")
            sb.appendLine("| 課外活動 | ${it.activityCount} 項 |")
            sb.appendLine("| 志願服務 | ${it.volunteerHours} 小時 |")
            sb.appendLine("| 技能證書 | ${it.certificateCount} 項 |")
            sb.appendLine("| 個人項目 | ${it.projectCount} 項 |")
            sb.appendLine()
        }
        
        // 時間軸記錄
        sb.appendLine("## 成長時間軸")
        sb.appendLine()
        timelineItems.forEach { item ->
            val date = dateFormat.format(Date(item.date))
            sb.appendLine("### $date - ${item.name}")
            sb.appendLine()
            sb.appendLine("**類別:** ${item.category}")
            sb.appendLine()
            sb.appendLine("**描述:** ${item.description}")
            sb.appendLine()
            sb.appendLine("---")
            sb.appendLine()
        }
        
        return sb.toString()
    }
}
