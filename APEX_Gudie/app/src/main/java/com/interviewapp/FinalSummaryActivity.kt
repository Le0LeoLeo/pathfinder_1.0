package com.interviewapp

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.interviewapp.data.UserSurvey
import com.interviewapp.data.InterviewMode
import com.interviewapp.data.InterviewLanguage
import com.interviewapp.service.BaiduAIService
import com.interviewapp.utils.InterviewPromptProvider
import com.youthcareerguide.app.BaseActivity
import com.youthcareerguide.app.R
import com.youthcareerguide.app.databinding.ActivityFinalSummaryBinding
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.youthcareerguide.app.interview.service.InterviewRecordService
import com.youthcareerguide.app.interview.data.InterviewRecord

/**
 * 顯示面試總結與總建議的新介面
 */
class FinalSummaryActivity : BaseActivity() {
    
    private lateinit var binding: ActivityFinalSummaryBinding
    private lateinit var baiduAIService: BaiduAIService
    private lateinit var interviewLanguage: InterviewLanguage
    private lateinit var scoreEngine: ScoreEngine
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFinalSummaryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        baiduAIService = BaiduAIService.getInstance(this)
        scoreEngine = ScoreEngine(this)
        val language = intent.getStringExtra("interview_language")?.let {
            runCatching { InterviewLanguage.valueOf(it) }.getOrNull()
        } ?: InterviewLanguage.MANDARIN
        interviewLanguage = language
        baiduAIService.setInterviewLanguage(language)
        
        setupUI()
        renderAndLoad()
    }
    
    // 判斷是否使用簡體中文
    private fun isSimplifiedChinese(): Boolean = InterviewPromptProvider.isSimplifiedChinese(this)
    
    private fun setupUI() {
        binding.btnBack.setOnClickListener {
            finish()
        }
        binding.btnRetry.setOnClickListener {
            renderAndLoad()
        }
        binding.btnCopy.setOnClickListener {
            val text = binding.tvSummary.text?.toString().orEmpty()
            if (text.isNotEmpty()) {
                val clipboard = getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText(
                    getString(R.string.final_summary_title), text
                ))
                Toast.makeText(this, R.string.final_summary_copied, Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun renderAndLoad() {
        val conversationEntries = intent.getStringArrayListExtra("conversation_entries") ?: arrayListOf()
        val logId = intent.getStringExtra("interview_log_id")
        val userSurvey = intent.getParcelableExtra<UserSurvey>("user_survey")
        val mode = (intent.getStringExtra("interview_mode")?.let {
            runCatching { InterviewMode.valueOf(it) }.getOrNull()
        }) ?: InterviewMode.TEST
        val durationMs = intent.getLongExtra("interview_duration_ms", 0L)
        
        binding.progress.visibility = View.VISIBLE
        binding.tvSummary.text = getString(R.string.final_summary_loading)
        binding.btnRetry.visibility = View.GONE
        
        lifecycleScope.launch {
            try {
                val result = baiduAIService.generateFinalAssessment(conversationEntries, userSurvey, mode)
                result.onSuccess { summary ->
                    val processed = scoreEngine.process(
                        rawSummary = summary,
                        mode = mode,
                        durationMs = durationMs,
                        conversationEntries = conversationEntries,
                        logId = logId,
                        interviewLanguage = interviewLanguage
                    )
                    val finalSummary = processed.summaryJson
                    
                    // 获取上次评分记录并进行对比
                    lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        try {
                            val recordService = InterviewRecordService(this@FinalSummaryActivity)
                            val currentScoreJson = try {
                                val unFenced = finalSummary
                                    .replaceFirst(Regex("^```\\s*json\\s*\\n"), "")
                                    .replaceFirst(Regex("^```\\s*JSON\\s*\\n"), "")
                                    .replace(Regex("\\n?```\\s*$"), "")
                                JSONObject(unFenced)
                            } catch (e: Exception) {
                                null
                            }
                            val currentScore = processed.totalScore
                            val currentPartScores = processed.partScores
                            
                            // 在保存当前记录之前获取上次记录（避免获取到刚保存的当前记录）
                            // 根据当前分数决定对比记录：0分用上次有分数的记录，否则用上次记录
                            val previousRecord = if (currentScore == 0) {
                                recordService.getLastNonZeroRecord()
                            } else {
                                recordService.getLastRecord()
                            }
                            
                            // 保存当前评分记录
                            if (currentScoreJson != null) {
                                recordService.saveRecord(
                                    score = currentScore,
                                    durationMillis = durationMs,
                                    notes = "",
                                    partScores = currentPartScores
                                )
                            }
                            
                            // 生成对比信息
                            val comparison = if (previousRecord != null) {
                                generateComparison(currentScore, currentPartScores, previousRecord)
                            } else {
                                null
                            }
                            
                            // 格式化并显示（包含对比信息）
                            withContext(Dispatchers.Main) {
                                // 🎯 更新分数显示（使用AI分析的真实分数）
                                updateScoreDisplay(currentScore)
                                
                                binding.tvSummary.text = formatFinalSummary(finalSummary, comparison)
                                binding.progress.visibility = View.GONE
                            }
                            
                            // 保存最終建議/總結
                            if (!finalSummary.isNullOrBlank() && !logId.isNullOrBlank()) {
                                try {
                                    val db = com.youthcareerguide.core.data.database.AppDatabase.getDatabase(this@FinalSummaryActivity)
                                    db.interviewSuggestionDao().insert(
                                        com.youthcareerguide.core.data.model.InterviewSuggestion(
                                            id = java.util.UUID.randomUUID().toString(),
                                            logId = logId,
                                            type = "FINAL",
                                            content = formatFinalSummary(finalSummary, comparison),
                                            createdAt = System.currentTimeMillis()
                                        )
                                    )
                                } catch (_: Exception) {
                                }
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("FinalSummaryActivity", "获取对比记录失败: ${e.message}")
                            withContext(Dispatchers.Main) {
                                // 🎯 即使对比失败，也要更新分数显示
                                updateScoreDisplay(processed.totalScore)
                                
                                binding.tvSummary.text = formatFinalSummary(finalSummary, null)
                                binding.progress.visibility = View.GONE
                            }
                        }
                    }
                }.onFailure { e ->
                    binding.tvSummary.text = getString(R.string.final_summary_failed, e.message)
                    binding.progress.visibility = View.GONE
                    binding.btnRetry.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                binding.tvSummary.text = getString(R.string.final_summary_error, e.message)
                binding.progress.visibility = View.GONE
                binding.btnRetry.visibility = View.VISIBLE
            }
        }
    }
    /**
     * 对比信息数据类
     */
    data class ComparisonInfo(
        val improvedParts: List<String>,      // 改进的部分
        val declinedParts: List<String>,      // 退步的部分
        val unchangedParts: List<String>      // 保持不变的部分
    )
    
    /**
     * 生成对比信息
     */
    private fun generateComparison(
        currentScore: Int,
        currentPartScores: Map<String, Int>,
        previousRecord: InterviewRecord
    ): ComparisonInfo {
        val partLabels = mapOf(
            "part1_intro" to getString(R.string.interview_part1_intro).removePrefix("PART 1: "),
            "part2_academic" to getString(R.string.interview_part2_academic).removePrefix("PART 2: "),
            "part3_activity_leadership" to getString(R.string.interview_part3_activity).removePrefix("PART 3: "),
            "part4_current_affairs" to getString(R.string.interview_part4_current_affairs).removePrefix("PART 4: "),
            "part5_personality_stress" to getString(R.string.interview_part5_personality).removePrefix("PART 5: "),
            "part6_future_values" to getString(R.string.interview_part6_future).removePrefix("PART 6: "),
            "part7_open_scenario" to getString(R.string.interview_part7_scenario).removePrefix("PART 7: ")
        )
        
        val improvedParts = mutableListOf<String>()
        val declinedParts = mutableListOf<String>()
        val unchangedParts = mutableListOf<String>()
        
        val previousPartScores = previousRecord.partScores
        
        // 对比各部分分数
        currentPartScores.forEach { (key, currentScore) ->
            val previousScore = previousPartScores[key] ?: 0
            val label = partLabels[key] ?: key
            
            // 0分不参与对比
            if (currentScore == 0) {
                return@forEach
            }
            
            when {
                currentScore > previousScore -> {
                    improvedParts.add("$label：${previousScore} → $currentScore (⬆️ +${currentScore - previousScore})")
                }
                currentScore < previousScore -> {
                    declinedParts.add("$label：${previousScore} → $currentScore (⬇️ ${currentScore - previousScore})")
                }
                else -> {
                    unchangedParts.add("$label：$currentScore (${getString(R.string.final_summary_keep)})")
                }
            }
        }
        
        // 对比总分
        val previousOverallScore = previousRecord.overallScore
        val totalLabel = getString(R.string.final_summary_total_score).removeSuffix("：")
        if (currentScore > 0 && previousOverallScore > 0) {
            when {
                currentScore > previousOverallScore -> {
                    improvedParts.add(0, "$totalLabel：${previousOverallScore} → $currentScore (⬆️ +${currentScore - previousOverallScore})")
                }
                currentScore < previousOverallScore -> {
                    declinedParts.add(0, "$totalLabel：${previousOverallScore} → $currentScore (⬇️ ${currentScore - previousOverallScore})")
                }
            }
        }
        
        return ComparisonInfo(improvedParts, declinedParts, unchangedParts)
    }
    
    /**
     * 將 AI 返回的 JSON（可能被 ```json 包裹）轉成易讀的段落與項目清單。
     * 若解析失敗，則回傳去除圍欄標記的原文字。
     */
    private fun formatFinalSummary(rawText: String, comparison: ComparisonInfo? = null): String {
        val unFenced = rawText
            .replaceFirst(Regex("^```\\s*json\\s*\\n"), "")
            .replaceFirst(Regex("^```\\s*JSON\\s*\\n"), "")
            .replace(Regex("\\n?```\\s*$"), "")
        
        return try {
            val json = JSONObject(unFenced)
            val score = json.opt("score")?.toString()?.trim().orEmpty()
            val partScores = json.optJSONObject("part_scores")
            val summary = json.optString("summary").trim()
            val strengths = json.optJSONArray("strengths") ?: JSONArray()
            val weaknesses = json.optJSONArray("weaknesses") ?: JSONArray()
            val suggestions = json.optJSONArray("suggestions") ?: JSONArray()
            
            val sb = StringBuilder()
            if (score.isNotEmpty()) {
                sb.append(getString(R.string.final_summary_total_score)).append(score).append("\n\n")
            }
            // 分部評分
            if (partScores != null && partScores.length() > 0) {
                sb.append(getString(R.string.final_summary_part_scores)).append("\n")
                val labels = mapOf(
                    "part1_intro" to "1. ${getString(R.string.interview_part1_intro).removePrefix("PART 1: ")}",
                    "part2_academic" to "2. ${getString(R.string.interview_part2_academic).removePrefix("PART 2: ")}",
                    "part3_activity_leadership" to "3. ${getString(R.string.interview_part3_activity).removePrefix("PART 3: ")}",
                    "part4_current_affairs" to "4. ${getString(R.string.interview_part4_current_affairs).removePrefix("PART 4: ")}",
                    "part5_personality_stress" to "5. ${getString(R.string.interview_part5_personality).removePrefix("PART 5: ")}",
                    "part6_future_values" to "6. ${getString(R.string.interview_part6_future).removePrefix("PART 6: ")}",
                    "part7_open_scenario" to "7. ${getString(R.string.interview_part7_scenario).removePrefix("PART 7: ")}"
                )
                labels.forEach { (key, label) ->
                    val v = partScores.opt(key)
                    if (v != null) {
                        sb.append("• ").append(label).append("：").append(v.toString()).append("\n")
                    }
                }
                sb.append("\n")
            }
            
            // 添加对比信息
            if (comparison != null) {
                val hasComparison = comparison.improvedParts.isNotEmpty() || 
                                   comparison.declinedParts.isNotEmpty() || 
                                   comparison.unchangedParts.isNotEmpty()
                
                if (hasComparison) {
                    sb.append(getString(R.string.final_summary_comparison)).append("\n\n")
                    
                    if (comparison.improvedParts.isNotEmpty()) {
                        sb.append(getString(R.string.final_summary_improved)).append("\n")
                        comparison.improvedParts.forEach { part ->
                            sb.append("• ").append(part).append("\n")
                        }
                        sb.append("\n")
                    }
                    
                    if (comparison.declinedParts.isNotEmpty()) {
                        sb.append(getString(R.string.final_summary_declined)).append("\n")
                        comparison.declinedParts.forEach { part ->
                            sb.append("• ").append(part).append("\n")
                        }
                        sb.append("\n")
                    }
                    
                    if (comparison.unchangedParts.isNotEmpty() && comparison.improvedParts.isEmpty() && comparison.declinedParts.isEmpty()) {
                        sb.append(getString(R.string.final_summary_unchanged)).append("\n")
                        comparison.unchangedParts.forEach { part ->
                            sb.append("• ").append(part).append("\n")
                        }
                        sb.append("\n")
                    }
                }
            }
            
            if (summary.isNotEmpty()) {
                sb.append(summary).append("\n\n")
            }
            if (strengths.length() > 0) {
                sb.append(getString(R.string.final_summary_strengths)).append("\n")
                appendList(sb, strengths, tighten = true)
                sb.append("\n")
            }
            if (weaknesses.length() > 0) {
                sb.append(getString(R.string.final_summary_weaknesses)).append("\n")
                appendList(sb, weaknesses)
                sb.append("\n")
            }
            if (suggestions.length() > 0) {
                sb.append(getString(R.string.final_summary_suggestions)).append("\n")
                appendList(sb, suggestions)
            }
            sb.toString().trimEnd()
        } catch (_: Exception) {
            // 不是有效 JSON，至少移除 ``` 標記再顯示
            unFenced.trim()
        }
    }
    
    private fun appendList(sb: StringBuilder, array: JSONArray, tighten: Boolean = false) {
        for (i in 0 until array.length()) {
            val item = array.optString(i).trim()
            if (item.isNotEmpty()) {
                val content = if (tighten) tightenStrengthText(item) else item
                if (content.isNotEmpty()) {
                    sb.append("• ").append(content).append("\n")
                }
            }
        }
    }

    /**
     * 更新分数显示（分数数字、进度环、评价标签）
     */
    private fun updateScoreDisplay(score: Int) {
        // 更新分数文字
        binding.tvScore.text = score.toString()
        
        // 更新进度环
        binding.scoreRing.progress = score.coerceIn(0, 100)
        
        // 根据分数生成评价标签
        val (label, colorRes) = getScoreLabel(score)
        binding.tvScoreLabel.text = label
        
        // 更新评价标签颜色
        val color = ContextCompat.getColor(this, colorRes)
        binding.tvScoreLabel.setTextColor(color)
    }
    
    /**
     * 根据分数返回评价标签和颜色
     */
    private fun getScoreLabel(score: Int): Pair<String, Int> {
        return when {
            score >= 90 -> {
                val label = if (isSimplifiedChinese()) "优秀表现" else "優秀表現"
                Pair(label, R.color.apex_success)
            }
            score >= 80 -> {
                val label = if (isSimplifiedChinese()) "良好表现" else "良好表現"
                Pair(label, R.color.apex_success)
            }
            score >= 70 -> {
                val label = if (isSimplifiedChinese()) "一般表现" else "一般表現"
                Pair(label, R.color.apex_warning)
            }
            score >= 60 -> {
                val label = if (isSimplifiedChinese()) "需改进" else "需改進"
                Pair(label, R.color.apex_warning)
            }
            else -> {
                val label = if (isSimplifiedChinese()) "待提升" else "待提升"
                Pair(label, R.color.apex_error)
            }
        }
    }
    
    private fun tightenStrengthText(raw: String): String {
        var text = raw.trim()
        // 繁體和簡體的禮貌性前綴
        val courtesyPrefixes = listOf(
            "整體而言，", "整体而言，",
            "整體來說，", "整体来说，",
            "整體表現出色，", "整体表现出色，",
            "整體表現良好，", "整体表现良好，",
            "總體而言，", "总体而言，",
            "總體來說，", "总体来说，",
            "總體來看，", "总体来看，",
            "總的來說，", "总的来说，",
            "總體上來說，", "总体上来说，"
        )
        courtesyPrefixes.firstOrNull { text.startsWith(it) }?.let { prefix ->
            text = text.removePrefix(prefix).trimStart()
        }
        // 繁體和簡體的禮貌性後綴
        val courtesySuffixes = listOf(
            "，請繼續保持。", "，请继续保持。",
            "，請保持。", "，请保持。",
            "，建議持續保持。", "，建议持续保持。",
            "，值得保持。",
            "，值得維持。", "，值得维持。",
            "，繼續保持。", "，继续保持。",
            "，可望持續保持。", "，可望持续保持。"
        )
        courtesySuffixes.firstOrNull { text.endsWith(it) }?.let { suffix ->
            text = text.removeSuffix(suffix).trimEnd('，', '。', ' ')
        }
        return text.trim()
    }
}


