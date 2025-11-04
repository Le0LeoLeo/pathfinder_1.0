package com.youthcareerguide.app.interview.service

import android.content.Context
import android.content.SharedPreferences
import com.youthcareerguide.app.interview.data.InterviewSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 面试设置管理服务
 */
class InterviewSettingsService(private val context: Context) {
    
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences("interview_settings", Context.MODE_PRIVATE)
    
    companion object {
        private const val TTS_ENGINE_KEY = "tts_engine"
        private const val SPEECH_SPEED_KEY = "speech_speed"
        private const val SPEECH_PITCH_KEY = "speech_pitch"
        private const val DIFFICULTY_KEY = "difficulty"
        private const val QUESTION_COUNT_KEY = "question_count"
        private const val AUTO_SAVE_KEY = "auto_save"
        private const val EMOTION_DETECTION_KEY = "emotion_detection"
        private const val SPEECH_RECOGNITION_KEY = "speech_recognition"
    }
    
    /**
     * 获取当前设置
     */
    suspend fun getSettings(): InterviewSettings = withContext(Dispatchers.IO) {
        InterviewSettings(
            ttsEngine = sharedPreferences.getString(TTS_ENGINE_KEY, InterviewSettings.TTS_BAIDU) ?: InterviewSettings.TTS_BAIDU,
            speechSpeed = sharedPreferences.getInt(SPEECH_SPEED_KEY, 5),
            speechPitch = sharedPreferences.getInt(SPEECH_PITCH_KEY, 5),
            difficulty = sharedPreferences.getString(DIFFICULTY_KEY, InterviewSettings.DIFFICULTY_MEDIUM) ?: InterviewSettings.DIFFICULTY_MEDIUM,
            questionCount = sharedPreferences.getInt(QUESTION_COUNT_KEY, 8),
            autoSave = sharedPreferences.getBoolean(AUTO_SAVE_KEY, true),
            emotionDetection = sharedPreferences.getBoolean(EMOTION_DETECTION_KEY, true),
            speechRecognition = sharedPreferences.getBoolean(SPEECH_RECOGNITION_KEY, true)
        )
    }
    
    /**
     * 保存设置
     */
    suspend fun saveSettings(settings: InterviewSettings): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            sharedPreferences.edit().apply {
                putString(TTS_ENGINE_KEY, settings.ttsEngine)
                putInt(SPEECH_SPEED_KEY, settings.speechSpeed)
                putInt(SPEECH_PITCH_KEY, settings.speechPitch)
                putString(DIFFICULTY_KEY, settings.difficulty)
                putInt(QUESTION_COUNT_KEY, settings.questionCount)
                putBoolean(AUTO_SAVE_KEY, settings.autoSave)
                putBoolean(EMOTION_DETECTION_KEY, settings.emotionDetection)
                putBoolean(SPEECH_RECOGNITION_KEY, settings.speechRecognition)
                apply()
            }
            
            android.util.Log.d("InterviewSettingsService", "设置保存成功")
            Result.success(Unit)
            
        } catch (e: Exception) {
            android.util.Log.e("InterviewSettingsService", "保存设置失败: ${e.message}")
            Result.failure(e)
        }
    }
    
    /**
     * 重置为默认设置
     */
    suspend fun resetToDefault(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val defaultSettings = InterviewSettings()
            saveSettings(defaultSettings)
            
            android.util.Log.d("InterviewSettingsService", "设置已重置为默认值")
            Result.success(Unit)
            
        } catch (e: Exception) {
            android.util.Log.e("InterviewSettingsService", "重置设置失败: ${e.message}")
            Result.failure(e)
        }
    }
}
