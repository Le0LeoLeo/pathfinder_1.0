package com.interviewapp

import android.view.View
import androidx.core.content.ContextCompat
import com.interviewapp.emotion.EmotionDetector
import com.youthcareerguide.app.databinding.ActivityInterviewBinding

/**
 * 表情 UI 更新輔助類
 */
object EmotionUIHelper {
    
    fun updateEmotionUI(
        activity: InterviewActivity,
        binding: ActivityInterviewBinding,
        result: EmotionDetector.EmotionResult,
        isEnglishInterview: Boolean
    ) {
        binding.emotionResultCard.visibility = View.VISIBLE
        
        val emoji = getEmotionEmoji(result.emotionEn)
        
        binding.tvEmotionIcon.text = emoji
        binding.tvEmotionName.text = if (isEnglishInterview) {
            result.emotionEn
        } else {
            result.emotion
        }
        binding.tvEmotionConfidence.text = "${result.getConfidencePercent()}%"
        
        val confidenceColor = when {
            result.confidence >= 0.7f -> ContextCompat.getColor(activity, com.youthcareerguide.app.R.color.apex_success)
            result.confidence >= 0.5f -> ContextCompat.getColor(activity, com.youthcareerguide.app.R.color.apex_warning)
            else -> ContextCompat.getColor(activity, com.youthcareerguide.app.R.color.apex_error)
        }
        binding.tvEmotionConfidence.setTextColor(confidenceColor)
    }
    
    private fun getEmotionEmoji(emotionEn: String): String {
        return when (emotionEn) {
            "Happy" -> "\uD83D\uDE0A"
            "Sad" -> "\uD83D\uDE22"
            "Angry" -> "\uD83D\uDE20"
            "Surprise" -> "\uD83D\uDE32"
            "Fear" -> "\uD83D\uDE28"
            "Disgust" -> "\uD83E\uDD22"
            "Neutral" -> "\uD83D\uDE10"
            else -> "\uD83D\uDE10"
        }
    }
}
