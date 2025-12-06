package com.interviewapp

import android.os.Bundle
import com.youthcareerguide.app.BaseActivity
import com.youthcareerguide.app.R
import com.youthcareerguide.app.databinding.ActivityInterviewSettingsBinding
import com.interviewapp.service.TTSService

class InterviewSettingsActivity : BaseActivity() {
    
    private lateinit var binding: ActivityInterviewSettingsBinding
    private lateinit var ttsService: TTSService
    private val prefs by lazy { getSharedPreferences("interview_settings", MODE_PRIVATE) }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInterviewSettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        ttsService = TTSService.getInstance(this)
        setupUI()
        loadSettings()
    }
    
    private fun setupUI() {
        binding.apply {
            // TTS性別切換
            btnTtsGender.setOnClickListener {
                val current = ttsService.getCurrentGender()
                val next = if (current == com.interviewapp.service.TTSService.VoiceGender.FEMALE)
                    com.interviewapp.service.TTSService.VoiceGender.MALE
                else
                    com.interviewapp.service.TTSService.VoiceGender.FEMALE
                
                // 立即套用到服務（速率/音調/音量維持不變）
                ttsService.setTTSSettings(
                    ttsService.getCurrentRate(),
                    ttsService.getCurrentPitch(),
                    ttsService.getCurrentVolume(),
                    next
                )
                btnTtsGender.text = if (next == com.interviewapp.service.TTSService.VoiceGender.MALE) getString(R.string.tts_male) else getString(R.string.tts_female)
            }
            // Speed
            speedSlider.addOnChangeListener { _, value, _ ->
                speedValueText.text = value.toInt().toString()
            }
            // Pitch
            pitchSlider.addOnChangeListener { _, value, _ ->
                pitchValueText.text = value.toInt().toString()
            }
            
            btnSaveSettings.setOnClickListener {
                saveSettings()
                finish()
            }
        }
    }
    
    private fun loadSettings() {
        binding.apply {
            // TTS settings are 1..10 sliders; convert from TTSService 0.5..1.5 to 1..10 scale
            val currentRate = ttsService.getCurrentRate().coerceIn(0.5f, 1.5f)
            val currentPitch = ttsService.getCurrentPitch().coerceIn(0.5f, 1.5f)
            btnTtsGender.text = if (ttsService.getCurrentGender() == com.interviewapp.service.TTSService.VoiceGender.MALE) getString(R.string.tts_male) else getString(R.string.tts_female)
            val rateScaled = ((currentRate - 0.5f) / 1.0f * 9f + 1f).toInt().coerceIn(1, 10)
            val pitchScaled = ((currentPitch - 0.5f) / 1.0f * 9f + 1f).toInt().coerceIn(1, 10)
            
            speedSlider.value = rateScaled.toFloat()
            pitchSlider.value = pitchScaled.toFloat()
            speedValueText.text = rateScaled.toString()
            pitchValueText.text = pitchScaled.toString()
            
            switchAutoSave.isChecked = prefs.getBoolean("auto_save", true)
            switchEmotionDetection.isChecked = prefs.getBoolean("emotion_detection", true)
            switchSpeechRecognition.isChecked = prefs.getBoolean("speech_recognition", true)
        }
    }
    
    private fun saveSettings() {
        binding.apply {
            // Convert 1..10 slider to 0.5..1.5 range
            val rate = 0.5f + ((speedSlider.value.toInt().coerceIn(1, 10) - 1) / 9f) * 1.0f
            val pitch = 0.5f + ((pitchSlider.value.toInt().coerceIn(1, 10) - 1) / 9f) * 1.0f
            val volume = ttsService.getCurrentVolume() // keep current volume
            val gender = ttsService.getCurrentGender()
            ttsService.setTTSSettings(rate, pitch, volume, gender)
            
            prefs.edit()
                .putBoolean("auto_save", switchAutoSave.isChecked)
                .putBoolean("emotion_detection", switchEmotionDetection.isChecked)
                .putBoolean("speech_recognition", switchSpeechRecognition.isChecked)
                .apply()
        }
    }
}


