package com.youthcareerguide.app.animation

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.sin
import kotlin.random.Random

/**
 * 🎤 音頻聲波視覺化 View
 * 
 * 在面試錄音時顯示隨音量跳動的聲波紋，讓介面感覺在「呼吸」
 * 
 * 使用方式：
 * XML:
 * <com.youthcareerguide.app.animation.AudioWaveformView
 *     android:id="@+id/audioWaveform"
 *     android:layout_width="match_parent"
 *     android:layout_height="80dp" />
 * 
 * Kotlin:
 * audioWaveform.startAnimation()
 * audioWaveform.updateAmplitude(0.8f)  // 根據實際音量更新
 * audioWaveform.stopAnimation()
 */
class AudioWaveformView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // ==================== 配置參數 ====================
    
    /** 聲波條數量 */
    var barCount: Int = 40
        set(value) {
            field = value
            initBars()
            invalidate()
        }

    /** 聲波條寬度 (dp) */
    var barWidth: Float = 4f
        set(value) {
            field = value
            invalidate()
        }

    /** 聲波條間距 (dp) */
    var barSpacing: Float = 2f
        set(value) {
            field = value
            invalidate()
        }

    /** 聲波條圓角 (dp) */
    var barCornerRadius: Float = 2f
        set(value) {
            field = value
            invalidate()
        }

    /** 主色調 */
    var primaryColor: Int = Color.parseColor("#6366F1")  // 紫色
        set(value) {
            field = value
            updateGradient()
            invalidate()
        }

    /** 次色調 */
    var secondaryColor: Int = Color.parseColor("#EC4899")  // 粉色
        set(value) {
            field = value
            updateGradient()
            invalidate()
        }

    /** 最小高度比例 */
    var minHeightRatio: Float = 0.1f

    /** 最大高度比例 */
    var maxHeightRatio: Float = 0.9f

    // ==================== 內部狀態 ====================

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val barRect = RectF()
    private var barHeights = FloatArray(barCount)
    private var targetHeights = FloatArray(barCount)
    private var animator: ValueAnimator? = null
    private var isAnimating = false
    private var currentAmplitude = 0.5f  // 當前音量 (0.0 - 1.0)
    private var phaseOffset = 0f
    private val density = resources.displayMetrics.density

    init {
        initBars()
        updateGradient()
    }

    private fun initBars() {
        barHeights = FloatArray(barCount) { minHeightRatio }
        targetHeights = FloatArray(barCount) { minHeightRatio }
    }

    private fun updateGradient() {
        // 漸變會在 onDraw 中根據實際尺寸設置
    }

    // ==================== 公開方法 ====================

    /**
     * 開始動畫
     */
    fun startAnimation() {
        if (isAnimating) return
        isAnimating = true

        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 50  // 20 FPS
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                updateBars()
                invalidate()
            }
            start()
        }
    }

    /**
     * 停止動畫
     */
    fun stopAnimation() {
        isAnimating = false
        animator?.cancel()
        animator = null
        
        // 平滑回到最小高度
        for (i in barHeights.indices) {
            targetHeights[i] = minHeightRatio
        }
        invalidate()
    }

    /**
     * 更新音量振幅
     * @param amplitude 音量值 (0.0 - 1.0)
     */
    fun updateAmplitude(amplitude: Float) {
        currentAmplitude = amplitude.coerceIn(0f, 1f)
    }

    /**
     * 設置靜音模式 (顯示靜態波形)
     */
    fun setIdleMode() {
        currentAmplitude = 0.2f
    }

    // ==================== 內部邏輯 ====================

    private fun updateBars() {
        phaseOffset += 0.15f
        
        for (i in barHeights.indices) {
            // 使用正弦波 + 隨機擾動創建自然的波動效果
            val wave = sin((i.toFloat() / barCount * Math.PI * 2 + phaseOffset).toFloat())
            val randomFactor = Random.nextFloat() * 0.3f
            
            // 根據音量調整高度
            val baseHeight = minHeightRatio + (maxHeightRatio - minHeightRatio) * currentAmplitude
            targetHeights[i] = (baseHeight * (0.5f + wave * 0.5f + randomFactor)).coerceIn(minHeightRatio, maxHeightRatio)
            
            // 平滑過渡到目標高度
            barHeights[i] += (targetHeights[i] - barHeights[i]) * 0.3f
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val viewWidth = width.toFloat()
        val viewHeight = height.toFloat()
        val barWidthPx = barWidth * density
        val barSpacingPx = barSpacing * density
        val cornerRadiusPx = barCornerRadius * density

        // 計算總寬度並居中
        val totalBarsWidth = barCount * barWidthPx + (barCount - 1) * barSpacingPx
        var startX = (viewWidth - totalBarsWidth) / 2

        // 設置漸變
        paint.shader = LinearGradient(
            0f, 0f, viewWidth, 0f,
            primaryColor, secondaryColor,
            Shader.TileMode.CLAMP
        )

        // 繪製每個聲波條
        for (i in 0 until barCount) {
            val barHeight = viewHeight * barHeights[i]
            val top = (viewHeight - barHeight) / 2
            val bottom = top + barHeight

            barRect.set(
                startX,
                top,
                startX + barWidthPx,
                bottom
            )

            canvas.drawRoundRect(barRect, cornerRadiusPx, cornerRadiusPx, paint)
            startX += barWidthPx + barSpacingPx
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stopAnimation()
    }
}

/**
 * 🎤 圓形聲波視覺化 View
 * 
 * 以圓形脈動的方式顯示音量變化
 */
class CircularAudioWaveView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    /** 主色調 */
    var primaryColor: Int = Color.parseColor("#6366F1")
        set(value) {
            field = value
            invalidate()
        }

    /** 波紋數量 */
    var waveCount: Int = 3

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f * resources.displayMetrics.density
    }

    private var animator: ValueAnimator? = null
    private var isAnimating = false
    private var currentAmplitude = 0.5f
    private var waveProgress = 0f
    private var waveRadii = FloatArray(waveCount)
    private var waveAlphas = FloatArray(waveCount)

    /**
     * 開始動畫
     */
    fun startAnimation() {
        if (isAnimating) return
        isAnimating = true

        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1500
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener { animation ->
                waveProgress = animation.animatedValue as Float
                updateWaves()
                invalidate()
            }
            start()
        }
    }

    /**
     * 停止動畫
     */
    fun stopAnimation() {
        isAnimating = false
        animator?.cancel()
        animator = null
    }

    /**
     * 更新音量
     */
    fun updateAmplitude(amplitude: Float) {
        currentAmplitude = amplitude.coerceIn(0f, 1f)
    }

    private fun updateWaves() {
        for (i in 0 until waveCount) {
            val offset = i.toFloat() / waveCount
            val progress = (waveProgress + offset) % 1f
            
            // 波紋從中心向外擴散
            waveRadii[i] = progress
            // 透明度從 1 到 0
            waveAlphas[i] = 1f - progress
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val centerX = width / 2f
        val centerY = height / 2f
        val maxRadius = minOf(width, height) / 2f * 0.9f
        val minRadius = maxRadius * 0.3f

        // 繪製中心圓
        paint.style = Paint.Style.FILL
        paint.color = primaryColor
        paint.alpha = 255
        val centerRadius = minRadius + (maxRadius - minRadius) * 0.2f * currentAmplitude
        canvas.drawCircle(centerX, centerY, centerRadius, paint)

        // 繪製波紋
        paint.style = Paint.Style.STROKE
        for (i in 0 until waveCount) {
            val radius = minRadius + (maxRadius - minRadius) * waveRadii[i] * (0.5f + currentAmplitude * 0.5f)
            paint.alpha = (waveAlphas[i] * 255 * 0.6f).toInt()
            canvas.drawCircle(centerX, centerY, radius, paint)
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stopAnimation()
    }
}

