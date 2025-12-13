package com.interviewapp

import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.app.BaseActivity
import com.youthcareerguide.app.R
import com.youthcareerguide.app.databinding.ActivitySettingsBinding
import com.interviewapp.service.BaiduAIService
import com.interviewapp.service.TTSService
import kotlinx.coroutines.launch

/**
 * 設置界面Activity
 * 提供應用設置和API配置功能
 */
class SettingsActivity : BaseActivity() {
    
    private lateinit var binding: ActivitySettingsBinding
    private lateinit var baiduAIService: BaiduAIService
    private lateinit var ttsService: TTSService
    private lateinit var sharedPreferences: SharedPreferences
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        initializeServices()
        setupUI()
        loadSettings()
    }
    
    /**
     * 初始化服務
     */
    private fun initializeServices() {
        baiduAIService = BaiduAIService.getInstance(this)
        ttsService = TTSService.getInstance(this)
        sharedPreferences = getSharedPreferences("interview_app_settings", MODE_PRIVATE)
    }
    
    /**
     * 設置UI
     */
    private fun setupUI() {
        binding.apply {
            // 保存按鈕
            btnSave.setOnClickListener {
                saveSettings()
            }
            
            // 測試按鈕
            btnTest.setOnClickListener {
                testSettings()
            }
            
            // 重置按鈕
            btnReset.setOnClickListener {
                resetSettings()
            }
        }
    }
    
    /**
     * 載入設置
     */
    private fun loadSettings() {
        binding.apply {
            // 載入API設置
            etAppId.setText(sharedPreferences.getString("app_id", getString(R.string.baidu_app_id)))
            etApiKey.setText(sharedPreferences.getString("api_key", getString(R.string.baidu_api_key)))
            etSecretKey.setText(sharedPreferences.getString("secret_key", getString(R.string.baidu_secret_key)))
            
            // 載入語音設置
            val speechRate = sharedPreferences.getFloat("speech_rate", 1.0f)
            val speechPitch = sharedPreferences.getFloat("speech_pitch", 1.0f)
            val speechVolume = sharedPreferences.getFloat("speech_volume", 1.0f)
            val voiceGender = sharedPreferences.getString("voice_gender", "female")
            
            seekBarSpeechRate.progress = (speechRate.coerceIn(0f, 2f) * 10).toInt()
            seekBarSpeechPitch.progress = (speechPitch.coerceIn(0f, 2f) * 10).toInt()
            seekBarSpeechVolume.progress = (speechVolume.coerceIn(0f, 2f) * 10).toInt()
            
            when (voiceGender) {
                "male" -> radioMale.isChecked = true
                "female" -> radioFemale.isChecked = true
            }
            
            // 更新顯示值
            tvSpeechRateValue.text = "%.1f".format(speechRate)
            tvSpeechPitchValue.text = "%.1f".format(speechPitch)
            tvSpeechVolumeValue.text = "%.1f".format(speechVolume)
            
            // 設置滑動條監聽器
            seekBarSpeechRate.setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
                    val value = progress / 10.0f
                    tvSpeechRateValue.text = "%.1f".format(value)
                }
                override fun onStartTrackingTouch(seekBar: android.widget.SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: android.widget.SeekBar?) {}
            })
            
            seekBarSpeechPitch.setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
                    val value = progress / 10.0f
                    tvSpeechPitchValue.text = "%.1f".format(value)
                }
                override fun onStartTrackingTouch(seekBar: android.widget.SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: android.widget.SeekBar?) {}
            })

            seekBarSpeechVolume.setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
                    val value = progress / 10.0f
                    tvSpeechVolumeValue.text = "%.1f".format(value)
                }
                override fun onStartTrackingTouch(seekBar: android.widget.SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: android.widget.SeekBar?) {}
            })
        }
    }
    
    /**
     * 保存設置
     */
    private fun saveSettings() {
        binding.apply {
            val appId = etAppId.text.toString().trim()
            val apiKey = etApiKey.text.toString().trim()
            val secretKey = etSecretKey.text.toString().trim()
            
            // 驗證API設置
            if (appId.isEmpty() || apiKey.isEmpty() || secretKey.isEmpty()) {
                Toast.makeText(this@SettingsActivity, R.string.settings_api_incomplete, Toast.LENGTH_SHORT).show()
                return
            }
            
            // 保存API設置
            sharedPreferences.edit().apply {
                putString("app_id", appId)
                putString("api_key", apiKey)
                putString("secret_key", secretKey)
                
                // 保存語音設置
                val speechRate = seekBarSpeechRate.progress / 10.0f
                val speechPitch = seekBarSpeechPitch.progress / 10.0f
                val speechVolume = seekBarSpeechVolume.progress / 10.0f
                val voiceGender = if (radioMale.isChecked) "male" else "female"
                
                putFloat("speech_rate", speechRate)
                putFloat("speech_pitch", speechPitch)
                putFloat("speech_volume", speechVolume)
                putString("voice_gender", voiceGender)
                
                apply()
            }
            
            // 更新服務設置
            lifecycleScope.launch {
                try {
                    baiduAIService.setApiKeys(appId, apiKey, secretKey)
                    ttsService.setApiKeys(appId, apiKey, secretKey)
                } catch (e: Exception) {
                    android.util.Log.e("SettingsActivity", "設置API密鑰失敗: ${e.message}")
                }
            }
            
            val speechRate = seekBarSpeechRate.progress / 10.0f
            val speechPitch = seekBarSpeechPitch.progress / 10.0f
            val speechVolume = seekBarSpeechVolume.progress / 10.0f
            ttsService.setTTSSettings(
                speechRate,
                speechPitch,
                speechVolume,
                if (radioMale.isChecked) TTSService.VoiceGender.MALE else TTSService.VoiceGender.FEMALE
            )
            
            Toast.makeText(this@SettingsActivity, R.string.settings_saved, Toast.LENGTH_SHORT).show()
        }
    }
    
    /**
     * 測試設置
     */
    private fun testSettings() {
        binding.apply {
            val appId = etAppId.text.toString().trim()
            val apiKey = etApiKey.text.toString().trim()
            val secretKey = etSecretKey.text.toString().trim()
            
            if (appId.isEmpty() || apiKey.isEmpty() || secretKey.isEmpty()) {
                Toast.makeText(this@SettingsActivity, R.string.settings_api_first, Toast.LENGTH_SHORT).show()
                return
            }
            
            // 設置API密鑰
            lifecycleScope.launch {
                try {
                    baiduAIService.setApiKeys(appId, apiKey, secretKey)
                    ttsService.setApiKeys(appId, apiKey, secretKey)
                } catch (e: Exception) {
                    android.util.Log.e("SettingsActivity", "測試API密鑰失敗: ${e.message}")
                }
            }
            
            // 測試TTS
            val testText = getString(R.string.settings_tts_test_text)
            val speechRate = seekBarSpeechRate.progress / 10.0f
            val speechPitch = seekBarSpeechPitch.progress / 10.0f
            val speechVolume = seekBarSpeechVolume.progress / 10.0f
            val voiceGender = if (radioMale.isChecked) TTSService.VoiceGender.MALE else TTSService.VoiceGender.FEMALE
            
            ttsService.setTTSSettings(speechRate, speechPitch, speechVolume, voiceGender)
            
            lifecycleScope.launch {
                try {
                    val result = ttsService.speakWithAndroidTTS(testText)
                    result.onSuccess {
                        Toast.makeText(this@SettingsActivity, R.string.settings_tts_test_success, Toast.LENGTH_SHORT).show()
                    }.onFailure { error ->
                        Toast.makeText(this@SettingsActivity, getString(R.string.settings_tts_test_failed, error.message), Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@SettingsActivity, getString(R.string.settings_test_failed, e.message), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    /**
     * 重置設置
     */
    private fun resetSettings() {
        binding.apply {
            // 重置API設置
            etAppId.setText(getString(R.string.baidu_app_id))
            etApiKey.setText(getString(R.string.baidu_api_key))
            etSecretKey.setText(getString(R.string.baidu_secret_key))
            
            // 重置語音設置
            seekBarSpeechRate.progress = 10 // 1.0
            seekBarSpeechPitch.progress = 10 // 1.0
            seekBarSpeechVolume.progress = 10 // 1.0
            radioFemale.isChecked = true
            
            tvSpeechRateValue.text = "1.0"
            tvSpeechPitchValue.text = "1.0"
            tvSpeechVolumeValue.text = "1.0"
            
            Toast.makeText(this@SettingsActivity, R.string.settings_reset, Toast.LENGTH_SHORT).show()
        }
    }
}

