package com.youthcareerguide.app.interview.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * 面试设置数据类
 */
@Parcelize
data class InterviewSettings(
    val ttsEngine: String = "百度TTS", // TTS引擎
    val speechSpeed: Int = 5, // 语音速度 (1-10)
    val speechPitch: Int = 5, // 语音音调 (1-10)
    val difficulty: String = "中等", // 问题难度
    val questionCount: Int = 8, // 问题数量 (3-15)
    val autoSave: Boolean = true, // 自动保存记录
    val emotionDetection: Boolean = true, // 情绪检测
    val speechRecognition: Boolean = true // 语音识别
) : Parcelable {
    
    companion object {
        const val TTS_BAIDU = "百度TTS"
        const val TTS_ANDROID = "Android TTS"
        
        const val DIFFICULTY_EASY = "简单"
        const val DIFFICULTY_MEDIUM = "中等"
        const val DIFFICULTY_HARD = "困难"
        
        val DIFFICULTY_OPTIONS = listOf(DIFFICULTY_EASY, DIFFICULTY_MEDIUM, DIFFICULTY_HARD)
        val TTS_ENGINE_OPTIONS = listOf(TTS_BAIDU, TTS_ANDROID)
    }
}
