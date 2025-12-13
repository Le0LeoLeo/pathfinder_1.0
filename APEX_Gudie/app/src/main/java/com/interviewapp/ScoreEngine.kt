package com.interviewapp

import android.content.Context
import android.util.Log
import com.interviewapp.data.InterviewLanguage
import com.interviewapp.data.InterviewMode
import com.interviewapp.utils.InterviewPromptProvider
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.model.InterviewAudio
import com.youthcareerguide.core.data.model.InterviewMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

class ScoreEngine(private val context: Context) {

    // 判斷是否使用簡體中文
    private fun isSimplifiedChinese(): Boolean = InterviewPromptProvider.isSimplifiedChinese(context)
    
    // 根據語言返回對應文字
    private fun localized(traditional: String, simplified: String): String =
        if (isSimplifiedChinese()) simplified else traditional

    data class Result(
        val summaryJson: String,
        val totalScore: Int,
        val partScores: Map<String, Int>,
        val zeroScoreApplied: Boolean
    )

    suspend fun process(
        rawSummary: String,
        mode: InterviewMode,
        durationMs: Long,
        conversationEntries: List<String>,
        logId: String?,
        interviewLanguage: InterviewLanguage
    ): Result {
        var finalSummary = rawSummary
        var zeroScoreApplied = false

        if (mode == InterviewMode.REAL && durationMs > 0) {
            val durationMinutes = durationMs / (60 * 1000.0)
            val minMinutes = 5.0
            val maxMinutes = 10.0
            val isOutOfRange = durationMinutes <= minMinutes || durationMinutes >= maxMinutes

            if (isOutOfRange) {
                Log.w(
                    "ScoreEngine",
                    "面试时长不在范围内: ${String.format("%.2f", durationMinutes)} 分钟 (要求: >$minMinutes 且 <$maxMinutes)"
                )
                finalSummary = forceZeroScore(finalSummary, durationMs)
                zeroScoreApplied = true
            }
        }

        if (mode == InterviewMode.REAL && !logId.isNullOrBlank()) {
            try {
                adjustPartScoresByRecordingDuration(finalSummary, logId!!)?.let { adjusted ->
                    finalSummary = adjusted
                }
            } catch (e: Exception) {
                Log.w("ScoreEngine", "按分部校驗30秒規則時發生例外: ${e.message}")
            }
        }

        adjustPartScoresByParticipation(finalSummary, conversationEntries, interviewLanguage)?.let { adjusted ->
            finalSummary = adjusted
        }

        val (score, partScores) = extractScoreAndParts(finalSummary)

        return Result(
            summaryJson = finalSummary,
            totalScore = score,
            partScores = partScores,
            zeroScoreApplied = zeroScoreApplied
        )
    }

    private suspend fun adjustPartScoresByRecordingDuration(summaryJson: String, logId: String): String? =
        withContext(Dispatchers.IO) {
            try {
                val unFenced = stripJsonFence(summaryJson)
                val json = JSONObject(unFenced)

                val db = AppDatabase.getDatabase(context)
                val messages: List<InterviewMessage> = db.interviewMessageDao().getMessagesByLogIdFlow(logId).first()
                val audios: List<InterviewAudio> = db.interviewAudioDao().getAudioByLogIdFlow(logId).first()

                if (messages.isEmpty() || audios.isEmpty()) {
                    return@withContext null
                }

                data class PartWindow(val key: String, val startTs: Long, val endTs: Long?)
                val partMarkers = listOf(
                    "PART 1" to "part1_intro",
                    "PART 2" to "part2_academic",
                    "PART 3" to "part3_activity_leadership",
                    "PART 4" to "part4_current_affairs",
                    "PART 5" to "part5_personality_stress",
                    "PART 6" to "part6_future_values",
                    "PART 7" to "part7_open_scenario"
                )

                val windows = mutableListOf<PartWindow>()
                val markersFound = mutableListOf<Triple<String, String, Long>>()
                for (msg in messages) {
                    if (msg.role == "system") {
                        val content = msg.content
                        val found = partMarkers.firstOrNull { (marker, _) -> content.startsWith(marker) }
                        if (found != null) {
                            markersFound.add(Triple(found.first, found.second, msg.timestamp))
                        }
                    }
                }
                if (markersFound.isEmpty()) {
                    return@withContext null
                }
                markersFound.forEachIndexed { idx, triple ->
                    val (_, key, startTs) = triple
                    val endTs: Long? = markersFound.getOrNull(idx + 1)?.third
                    windows.add(PartWindow(key, startTs, endTs))
                }

                val partDurationsMs = windows.associate { window ->
                    val duration = audios
                        .asSequence()
                        .filter { it.role == "user" }
                        .filter { audio ->
                            val t = audio.startedAt
                            if (window.endTs != null) {
                                t in window.startTs..(window.endTs - 1)
                            } else {
                                t >= window.startTs
                            }
                        }
                        .map { it.durationMs.coerceAtLeast(0L) }
                        .sum()
                    window.key to duration
                }

                if (partDurationsMs.isEmpty()) {
                    return@withContext null
                }

                val partScores = json.optJSONObject("part_scores") ?: JSONObject()
                val affectedParts = mutableListOf<String>()
                partDurationsMs.forEach { (key, dur) ->
                    if (dur < 30_000L) {
                        if (partScores.has(key)) {
                            partScores.put(key, 0)
                            affectedParts.add(key)
                        }
                    }
                }
                if (affectedParts.isEmpty()) {
                    return@withContext null
                }
                json.put("part_scores", partScores)

                val keyToLabel = if (isSimplifiedChinese()) {
                    mapOf(
                        "part1_intro" to "自我介绍与个人背景",
                        "part2_academic" to "学术能力与学习动机",
                        "part3_activity_leadership" to "课外活动与领导力",
                        "part4_current_affairs" to "时事与社会议题",
                        "part5_personality_stress" to "个人特质与压力应对",
                        "part6_future_values" to "未来规划与价值观",
                        "part7_open_scenario" to "开放式／情境题"
                    )
                } else {
                    mapOf(
                        "part1_intro" to "自我介紹與個人背景",
                        "part2_academic" to "學術能力與學習動機",
                        "part3_activity_leadership" to "課外活動與領導力",
                        "part4_current_affairs" to "時事與社會議題",
                        "part5_personality_stress" to "個人特質與壓力應對",
                        "part6_future_values" to "未來規劃與價值觀",
                        "part7_open_scenario" to "開放式／情境題"
                    )
                }
                val labels = affectedParts.map { keyToLabel[it] ?: it }
                val note = localized(
                    "真實模式規則：每部分錄音需≥30秒。未達標的部分（${labels.joinToString("、")}）已記為0分。",
                    "真实模式规则：每部分录音需≥30秒。未达标的部分（${labels.joinToString("、")}）已记为0分。"
                )

                val originalSummary = json.optString("summary", "").trim()
                val newSummary = if (originalSummary.isNotEmpty()) {
                    "⚠️ $note\n\n$originalSummary"
                } else {
                    "⚠️ $note"
                }
                json.put("summary", newSummary)

                val suggestions = json.optJSONArray("suggestions") ?: JSONArray()
                suggestions.put(localized(
                    "請確保每個部分的作答時間至少30秒，以獲得有效分數。",
                    "请确保每个部分的作答时间至少30秒，以获得有效分数。"
                ))
                json.put("suggestions", suggestions)

                json.toString()
            } catch (e: Exception) {
                Log.w("ScoreEngine", "調整分部30秒規則失敗: ${e.message}")
                null
            }
        }

    private fun adjustPartScoresByParticipation(
        summaryJson: String,
        conversationEntries: List<String>,
        interviewLanguage: InterviewLanguage
    ): String? {
        if (conversationEntries.isEmpty()) return null

        val participation = detectPartParticipation(conversationEntries)
        if (participation.values.all { it }) {
            return null
        }

        return try {
            val unFenced = stripJsonFence(summaryJson)
            val json = JSONObject(unFenced)
            val partScores = json.optJSONObject("part_scores") ?: JSONObject()

            val missingKeys = mutableListOf<String>()
            participation.forEach { (key, answered) ->
                if (!answered) {
                    if (partScores.optInt(key, 0) != 0) {
                        partScores.put(key, 0)
                    } else if (!partScores.has(key)) {
                        partScores.put(key, 0)
                    }
                    missingKeys.add(key)
                }
            }

            if (missingKeys.isEmpty()) {
                return null
            }

            json.put("part_scores", partScores)

            val orderedKeys = participation.keys.toList()
            val scores = orderedKeys.map { partScores.optInt(it, 0).coerceAtLeast(0) }
            if (scores.isNotEmpty()) {
                val average = scores.average()
                val currentScore = json.optInt("score", 0)
                val adjustedScore = minOf(currentScore, average.roundToInt())
                json.put("score", adjustedScore)
            }

            val labels = formatPartLabels(missingKeys, interviewLanguage)
            val note = if (interviewLanguage == InterviewLanguage.ENGLISH) {
                "⚠️ System adjustment: ${labels.joinToString(", ")} were not answered, so each has been set to 0."
            } else {
                localized(
                    "⚠️ 系統調整：${labels.joinToString("、")} 未作答，已記為 0 分。",
                    "⚠️ 系统调整：${labels.joinToString("、")} 未作答，已记为 0 分。"
                )
            }

            val originalSummary = json.optString("summary", "")
            val summaryHasNote =
                originalSummary.contains("系統調整") || originalSummary.contains("System adjustment")
            val newSummary = if (summaryHasNote) {
                originalSummary
            } else if (originalSummary.isBlank()) {
                note
            } else {
                "$originalSummary\n\n$note"
            }
            json.put("summary", newSummary)

            val suggestionsArray = json.optJSONArray("suggestions") ?: JSONArray()
            val suggestionText = if (interviewLanguage == InterviewLanguage.ENGLISH) {
                "Ensure you provide an answer for every interview part before ending the session."
            } else {
                localized(
                    "請在結束面試前，為每個面試部分提供答覆，以獲得有效分數。",
                    "请在结束面试前，为每个面试部分提供答复，以获得有效分数。"
                )
            }
            val alreadyContainsSuggestion = (0 until suggestionsArray.length()).any { idx ->
                suggestionsArray.optString(idx) == suggestionText
            }
            if (!alreadyContainsSuggestion) {
                suggestionsArray.put(suggestionText)
            }
            json.put("suggestions", suggestionsArray)

            json.toString()
        } catch (e: Exception) {
            Log.w("ScoreEngine", "調整未作答部分分數失敗: ${e.message}")
            null
        }
    }

    private fun detectPartParticipation(conversationEntries: List<String>): LinkedHashMap<String, Boolean> {
        val partMarkers = listOf(
            "PART 1" to "part1_intro",
            "PART 2" to "part2_academic",
            "PART 3" to "part3_activity_leadership",
            "PART 4" to "part4_current_affairs",
            "PART 5" to "part5_personality_stress",
            "PART 6" to "part6_future_values",
            "PART 7" to "part7_open_scenario"
        )
        val participation = LinkedHashMap<String, Boolean>().apply {
            partMarkers.forEach { put(it.second, false) }
        }

        var currentKey: String? = null
        conversationEntries.forEach { raw ->
            val text = raw.trim()
            if (text.isEmpty()) return@forEach

            val marker = partMarkers.firstOrNull { (markerText, _) ->
                text.contains(markerText)
            }
            if (marker != null) {
                currentKey = marker.second
                return@forEach
            }

            val isUserMessage = text.startsWith("你:") ||
                text.startsWith("你：") ||
                text.startsWith("You:") ||
                text.startsWith("You：")

            if (isUserMessage && currentKey != null) {
                participation[currentKey!!] = true
            }
        }

        return participation
    }

    private fun formatPartLabels(keys: List<String>, interviewLanguage: InterviewLanguage): List<String> {
        val labelsZhTraditional = mapOf(
            "part1_intro" to "PART 1 自我介紹與個人背景",
            "part2_academic" to "PART 2 學術能力與學習動機",
            "part3_activity_leadership" to "PART 3 課外活動與領導力",
            "part4_current_affairs" to "PART 4 時事與社會議題",
            "part5_personality_stress" to "PART 5 個人特質與壓力應對",
            "part6_future_values" to "PART 6 未來規劃與價值觀",
            "part7_open_scenario" to "PART 7 開放式／情境題"
        )
        val labelsZhSimplified = mapOf(
            "part1_intro" to "PART 1 自我介绍与个人背景",
            "part2_academic" to "PART 2 学术能力与学习动机",
            "part3_activity_leadership" to "PART 3 课外活动与领导力",
            "part4_current_affairs" to "PART 4 时事与社会议题",
            "part5_personality_stress" to "PART 5 个人特质与压力应对",
            "part6_future_values" to "PART 6 未来规划与价值观",
            "part7_open_scenario" to "PART 7 开放式／情境题"
        )
        val labelsEn = mapOf(
            "part1_intro" to "PART 1 Self Introduction & Background",
            "part2_academic" to "PART 2 Academic Strengths & Motivation",
            "part3_activity_leadership" to "PART 3 Activities & Leadership",
            "part4_current_affairs" to "PART 4 Current Affairs & Social Issues",
            "part5_personality_stress" to "PART 5 Personality & Stress Management",
            "part6_future_values" to "PART 6 Future Plans & Values",
            "part7_open_scenario" to "PART 7 Open Scenario"
        )

        return when {
            interviewLanguage == InterviewLanguage.ENGLISH -> keys.map { labelsEn[it] ?: it }
            isSimplifiedChinese() -> keys.map { labelsZhSimplified[it] ?: it }
            else -> keys.map { labelsZhTraditional[it] ?: it }
        }
    }

    private fun forceZeroScore(summary: String, durationMs: Long): String {
        val durationMinutes = durationMs / (60 * 1000.0)
        val timeWarning = if (durationMinutes <= 5.0) {
            localized(
                "面試時長過短（${String.format("%.2f", durationMinutes)} 分鐘，要求 >5 分鐘）",
                "面试时长过短（${String.format("%.2f", durationMinutes)} 分钟，要求 >5 分钟）"
            )
        } else {
            localized(
                "面試時長過長（${String.format("%.2f", durationMinutes)} 分鐘，要求 <10 分鐘）",
                "面试时长过长（${String.format("%.2f", durationMinutes)} 分钟，要求 <10 分钟）"
            )
        }

        return try {
            val unFenced = stripJsonFence(summary)

            val json = JSONObject(unFenced)
            json.put("score", 0)

            val partScores = json.optJSONObject("part_scores") ?: JSONObject()
            val partKeys = listOf(
                "part1_intro",
                "part2_academic",
                "part3_activity_leadership",
                "part4_current_affairs",
                "part5_personality_stress",
                "part6_future_values",
                "part7_open_scenario"
            )
            partKeys.forEach { key ->
                partScores.put(key, 0)
            }
            json.put("part_scores", partScores)

            val zeroScoreMsg = localized("本次面試評分為0分。", "本次面试评分为0分。")
            val originalSummary = json.optString("summary", "").trim()
            val newSummary = if (originalSummary.isNotEmpty()) {
                "⚠️ $timeWarning，$zeroScoreMsg\n\n$originalSummary"
            } else {
                "⚠️ $timeWarning，$zeroScoreMsg"
            }
            json.put("summary", newSummary)

            val suggestions = json.optJSONArray("suggestions") ?: JSONArray()
            suggestions.put(0, localized(
                "請確保面試時長在5-10分鐘之間（大於5分鐘且小於10分鐘）",
                "请确保面试时长在5-10分钟之间（大于5分钟且小于10分钟）"
            ))
            json.put("suggestions", suggestions)

            json.toString()
        } catch (e: Exception) {
            val zeroScoreMsg = localized("本次面試評分為0分。", "本次面试评分为0分。")
            "⚠️ $timeWarning，$zeroScoreMsg\n\n$summary"
        }
    }

    private fun extractScoreAndParts(summaryJson: String): Pair<Int, Map<String, Int>> {
        return try {
            val unFenced = stripJsonFence(summaryJson)
            val json = JSONObject(unFenced)
            val score = json.optInt("score", 0)
            val partScoresJson = json.optJSONObject("part_scores") ?: JSONObject()
            val keys = listOf(
                "part1_intro",
                "part2_academic",
                "part3_activity_leadership",
                "part4_current_affairs",
                "part5_personality_stress",
                "part6_future_values",
                "part7_open_scenario"
            )
            val partScores = buildMap {
                keys.forEach { key ->
                    if (partScoresJson.has(key)) {
                        put(key, partScoresJson.optInt(key, 0))
                    }
                }
            }
            score to partScores
        } catch (_: Exception) {
            0 to emptyMap()
        }
    }

    private fun stripJsonFence(text: String): String {
        return text
            .replaceFirst(Regex("^```\\s*json\\s*\\n"), "")
            .replaceFirst(Regex("^```\\s*JSON\\s*\\n"), "")
            .replace(Regex("\\n?```\\s*$"), "")
    }
}

