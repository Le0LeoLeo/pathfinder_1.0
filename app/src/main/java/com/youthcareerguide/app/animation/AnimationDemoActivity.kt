package com.youthcareerguide.app.animation

import android.os.Bundle
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import com.google.android.material.button.MaterialButton
import com.youthcareerguide.app.R
import com.youthcareerguide.app.databinding.ActivityAnimationDemoBinding

/**
 * 🎬 動畫效果展示頁面
 * 
 * 展示 APEX導師 App 中的各種動畫效果
 * 可用於測試和調試動畫
 */
class AnimationDemoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAnimationDemoBinding
    private var isPulsing = false
    private var isBreathing = false
    private var isRotating = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnimationDemoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBounceEffects()
        setupWaveformControls()
        setupLottieControls()
        setupViewAnimationControls()
        
        // 頁面進場動畫
        binding.contentLayout.animateChildrenStaggered()
    }

    /**
     * 設置按鈕縮放效果
     */
    private fun setupBounceEffects() {
        // 為按鈕添加 Q 彈效果
        binding.btnBounce1.addBounceEffect()
        binding.btnBounce2.addBounceEffect()
        binding.cardBounce.addBounceEffect(scaleTo = 0.97f)
        
        binding.btnBounce1.setOnClickListener {
            Toast.makeText(this, "按鈕被點擊！", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnBounce2.setOnClickListener {
            Toast.makeText(this, "Q 彈效果！", Toast.LENGTH_SHORT).show()
        }
        
        binding.cardBounce.setOnClickListener {
            Toast.makeText(this, "卡片被點擊！", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 設置聲波視覺化控制
     */
    private fun setupWaveformControls() {
        binding.btnStartWave.setOnClickListener {
            binding.audioWaveform.startAnimation()
            // 模擬音量變化
            simulateAudioAmplitude()
        }
        
        binding.btnStopWave.setOnClickListener {
            binding.audioWaveform.stopAnimation()
        }
    }

    /**
     * 模擬音量變化
     */
    private fun simulateAudioAmplitude() {
        val handler = android.os.Handler(mainLooper)
        val runnable = object : Runnable {
            override fun run() {
                // 隨機生成音量值
                val amplitude = (Math.random() * 0.8 + 0.2).toFloat()
                binding.audioWaveform.updateAmplitude(amplitude)
                handler.postDelayed(this, 100)
            }
        }
        handler.post(runnable)
    }

    /**
     * 設置 Lottie 動畫控制
     */
    private fun setupLottieControls() {
        binding.btnLottieLoading.setOnClickListener {
            binding.lottieDemo.setAnimationFromUrl(
                LottieAnimationHelper.getAnimationUrl(LottieAnimationHelper.AnimationType.LOADING_DOTS)
            )
            binding.lottieDemo.playAnimation()
        }
        
        binding.btnLottieSuccess.setOnClickListener {
            binding.lottieDemo.setAnimationFromUrl(
                LottieAnimationHelper.getAnimationUrl(LottieAnimationHelper.AnimationType.SUCCESS)
            )
            binding.lottieDemo.playAnimation()
        }
        
        binding.btnLottieEmpty.setOnClickListener {
            binding.lottieDemo.setAnimationFromUrl(
                LottieAnimationHelper.getAnimationUrl(LottieAnimationHelper.AnimationType.EMPTY_STATE)
            )
            binding.lottieDemo.playAnimation()
        }
    }

    /**
     * 設置 View 動畫控制
     */
    private fun setupViewAnimationControls() {
        val target = binding.cardAnimTarget
        
        // 淡入淡出
        binding.btnFadeIn.setOnClickListener {
            target.fadeIn()
        }
        
        binding.btnFadeOut.setOnClickListener {
            target.fadeOut {
                // 淡出後再淡入，方便繼續測試
                target.fadeIn(startDelay = 500)
            }
        }
        
        // 滑入
        binding.btnSlideIn.setOnClickListener {
            target.slideInFromBottom()
        }
        
        // 彈入
        binding.btnPopIn.setOnClickListener {
            target.popIn()
        }
        
        // 搖晃
        binding.btnShake.setOnClickListener {
            target.shake()
        }
        
        // 慶祝
        binding.btnCelebrate.setOnClickListener {
            target.celebrateSuccess()
        }
        
        // 脈動
        binding.btnPulse.setOnClickListener {
            if (isPulsing) {
                target.stopPulseAnimation()
                binding.btnPulse.text = "脈動"
            } else {
                target.startPulseAnimation()
                binding.btnPulse.text = "停止"
            }
            isPulsing = !isPulsing
        }
        
        // 呼吸
        binding.btnBreathing.setOnClickListener {
            if (isBreathing) {
                target.stopBreathingAnimation()
                binding.btnBreathing.text = "呼吸"
            } else {
                target.startBreathingAnimation()
                binding.btnBreathing.text = "停止"
            }
            isBreathing = !isBreathing
        }
        
        // 旋轉
        binding.btnRotate.setOnClickListener {
            if (isRotating) {
                target.stopRotating()
                binding.btnRotate.text = "旋轉"
            } else {
                target.startRotating()
                binding.btnRotate.text = "停止"
            }
            isRotating = !isRotating
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // 停止所有動畫
        binding.audioWaveform.stopAnimation()
        binding.cardAnimTarget.apply {
            stopPulseAnimation()
            stopBreathingAnimation()
            stopRotating()
        }
    }
}

