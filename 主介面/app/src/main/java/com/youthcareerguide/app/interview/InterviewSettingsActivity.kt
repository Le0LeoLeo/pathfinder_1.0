package com.youthcareerguide.app.interview

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.slider.Slider
import com.google.android.material.switchmaterial.SwitchMaterial
import com.youthcareerguide.app.R
import com.youthcareerguide.app.interview.data.InterviewSettings
import com.youthcareerguide.app.interview.service.InterviewSettingsService
import kotlinx.coroutines.launch

/**
 * 面试设置Activity
 */
class InterviewSettingsActivity : AppCompatActivity() {
    
    private lateinit var btnTtsEngine: MaterialButton
    private lateinit var speedValueText: TextView
    private lateinit var speedSlider: Slider
    private lateinit var pitchValueText: TextView
    private lateinit var pitchSlider: Slider
    private lateinit var btnDifficulty: MaterialButton
    private lateinit var questionCountValueText: TextView
    private lateinit var questionCountSlider: Slider
    private lateinit var switchAutoSave: SwitchMaterial
    private lateinit var switchEmotionDetection: SwitchMaterial
    private lateinit var switchSpeechRecognition: SwitchMaterial
    private lateinit var btnSaveSettings: MaterialButton
    
    private lateinit var settingsService: InterviewSettingsService
    private var currentSettings: InterviewSettings = InterviewSettings()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_interview_settings)
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        supportActionBar?.title = "面试设置"
        
        initViews()
        initServices()
        loadSettings()
        setupClickListeners()
    }
    
    private fun initViews() {
        btnTtsEngine = findViewById(R.id.btnTtsEngine)
        speedValueText = findViewById(R.id.speedValueText)
        speedSlider = findViewById(R.id.speedSlider)
        pitchValueText = findViewById(R.id.pitchValueText)
        pitchSlider = findViewById(R.id.pitchSlider)
        btnDifficulty = findViewById(R.id.btnDifficulty)
        questionCountValueText = findViewById(R.id.questionCountValueText)
        questionCountSlider = findViewById(R.id.questionCountSlider)
        switchAutoSave = findViewById(R.id.switchAutoSave)
        switchEmotionDetection = findViewById(R.id.switchEmotionDetection)
        switchSpeechRecognition = findViewById(R.id.switchSpeechRecognition)
        btnSaveSettings = findViewById(R.id.btnSaveSettings)
    }
    
    private fun initServices() {
        settingsService = InterviewSettingsService(this)
    }
    
    private fun loadSettings() {
        lifecycleScope.launch {
            try {
                currentSettings = settingsService.getSettings()
                updateUI()
            } catch (e: Exception) {
                android.util.Log.e("InterviewSettingsActivity", "加载设置失败: ${e.message}")
            }
        }
    }
    
    private fun updateUI() {
        // 更新TTS引擎
        btnTtsEngine.text = currentSettings.ttsEngine
        
        // 更新语音速度
        speedValueText.text = currentSettings.speechSpeed.toString()
        speedSlider.value = currentSettings.speechSpeed.toFloat()
        
        // 更新语音音调
        pitchValueText.text = currentSettings.speechPitch.toString()
        pitchSlider.value = currentSettings.speechPitch.toFloat()
        
        // 更新难度
        btnDifficulty.text = currentSettings.difficulty
        
        // 更新问题数量
        questionCountValueText.text = currentSettings.questionCount.toString()
        questionCountSlider.value = currentSettings.questionCount.toFloat()
        
        // 更新开关状态
        switchAutoSave.isChecked = currentSettings.autoSave
        switchEmotionDetection.isChecked = currentSettings.emotionDetection
        switchSpeechRecognition.isChecked = currentSettings.speechRecognition
    }
    
    private fun setupClickListeners() {
        // TTS引擎选择
        btnTtsEngine.setOnClickListener {
            showTtsEngineDialog()
        }
        
        // 语音速度滑块
        speedSlider.addOnChangeListener { _, value, _ ->
            speedValueText.text = value.toInt().toString()
        }
        
        // 语音音调滑块
        pitchSlider.addOnChangeListener { _, value, _ ->
            pitchValueText.text = value.toInt().toString()
        }
        
        // 难度选择
        btnDifficulty.setOnClickListener {
            showDifficultyDialog()
        }
        
        // 问题数量滑块
        questionCountSlider.addOnChangeListener { _, value, _ ->
            questionCountValueText.text = value.toInt().toString()
        }
        
        // 保存设置
        btnSaveSettings.setOnClickListener {
            saveSettings()
        }
    }
    
    private fun showTtsEngineDialog() {
        val options = InterviewSettings.TTS_ENGINE_OPTIONS.toTypedArray()
        val currentIndex = options.indexOf(currentSettings.ttsEngine)
        
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("选择TTS引擎")
            .setSingleChoiceItems(options, currentIndex) { dialog, which ->
                currentSettings = currentSettings.copy(ttsEngine = options[which])
                btnTtsEngine.text = options[which]
                dialog.dismiss()
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private fun showDifficultyDialog() {
        val options = InterviewSettings.DIFFICULTY_OPTIONS.toTypedArray()
        val currentIndex = options.indexOf(currentSettings.difficulty)
        
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("选择问题难度")
            .setSingleChoiceItems(options, currentIndex) { dialog, which ->
                currentSettings = currentSettings.copy(difficulty = options[which])
                btnDifficulty.text = options[which]
                dialog.dismiss()
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    private fun saveSettings() {
        lifecycleScope.launch {
            try {
                // 更新当前设置
                currentSettings = currentSettings.copy(
                    speechSpeed = speedSlider.value.toInt(),
                    speechPitch = pitchSlider.value.toInt(),
                    questionCount = questionCountSlider.value.toInt(),
                    autoSave = switchAutoSave.isChecked,
                    emotionDetection = switchEmotionDetection.isChecked,
                    speechRecognition = switchSpeechRecognition.isChecked
                )
                
                val result = settingsService.saveSettings(currentSettings)
                result.onSuccess {
                    // 显示保存成功提示
                    androidx.appcompat.app.AlertDialog.Builder(this@InterviewSettingsActivity)
                        .setTitle("保存成功")
                        .setMessage("设置已保存")
                        .setPositiveButton("确定", null)
                        .show()
                }.onFailure { error ->
                    android.util.Log.e("InterviewSettingsActivity", "保存设置失败: ${error.message}")
                }
                
            } catch (e: Exception) {
                android.util.Log.e("InterviewSettingsActivity", "保存设置异常: ${e.message}")
            }
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
