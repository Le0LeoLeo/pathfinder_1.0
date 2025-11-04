package com.youthcareerguide.app.interview.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.util.Log
import android.view.View
import com.youthcareerguide.app.interview.data.EmotionType

/**
 * 簡化的2D頭像視圖
 * 當3D頭像不可用時使用
 */
class SimpleAvatarView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    
    companion object {
        private const val TAG = "SimpleAvatarView"
    }
    
    private val paint = Paint().apply {
        isAntiAlias = true
        style = Paint.Style.FILL
    }
    
    private var currentEmotion = EmotionType.NEUTRAL
    private var isSpeaking = false
    private var animationTime = 0f
    
    init {
        Log.d(TAG, "初始化簡化2D頭像視圖")
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        val centerX = width / 2f
        val centerY = height / 2f
        val radius = minOf(width, height) / 3f
        
        // 繪製頭像背景
        drawHead(canvas, centerX, centerY, radius)
        
        // 繪製眼睛
        drawEyes(canvas, centerX, centerY, radius)
        
        // 繪製嘴巴
        drawMouth(canvas, centerX, centerY, radius)
        
        // 更新動畫
        updateAnimation()
        invalidate()
    }
    
    private fun drawHead(canvas: Canvas, centerX: Float, centerY: Float, radius: Float) {
        // 頭像背景色
        when (currentEmotion) {
            EmotionType.HAPPY -> paint.color = 0xFFE8F5E8.toInt()
            EmotionType.SAD -> paint.color = 0xFFE8E8F5.toInt()
            EmotionType.NERVOUS -> paint.color = 0xFFF5E8E8.toInt()
            EmotionType.CONFIDENT -> paint.color = 0xFFF5F5E8.toInt()
            else -> paint.color = 0xFFF0F8FF.toInt()
        }
        
        canvas.drawCircle(centerX, centerY, radius, paint)
        
        // 頭像邊框
        paint.color = 0xFF2196F3.toInt()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 4f
        canvas.drawCircle(centerX, centerY, radius, paint)
        paint.style = Paint.Style.FILL
    }
    
    private fun drawEyes(canvas: Canvas, centerX: Float, centerY: Float, radius: Float) {
        paint.color = 0xFF000000.toInt()
        
        val eyeY = centerY - radius * 0.3f
        val eyeSpacing = radius * 0.4f
        
        // 左眼
        canvas.drawCircle(centerX - eyeSpacing, eyeY, radius * 0.1f, paint)
        // 右眼
        canvas.drawCircle(centerX + eyeSpacing, eyeY, radius * 0.1f, paint)
        
        // 眨眼動畫
        if (isSpeaking) {
            val blinkHeight = (Math.sin(animationTime * 10.0) * radius * 0.05f).toFloat()
            paint.color = 0xFFF0F8FF.toInt()
            canvas.drawRect(
                centerX - eyeSpacing - radius * 0.1f,
                eyeY - radius * 0.1f + blinkHeight,
                centerX - eyeSpacing + radius * 0.1f,
                eyeY + radius * 0.1f - blinkHeight,
                paint
            )
            canvas.drawRect(
                centerX + eyeSpacing - radius * 0.1f,
                eyeY - radius * 0.1f + blinkHeight,
                centerX + eyeSpacing + radius * 0.1f,
                eyeY + radius * 0.1f - blinkHeight,
                paint
            )
        }
    }
    
    private fun drawMouth(canvas: Canvas, centerX: Float, centerY: Float, radius: Float) {
        paint.color = 0xFF000000.toInt()
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        
        val mouthY = centerY + radius * 0.2f
        val mouthWidth = radius * 0.6f
        
        when (currentEmotion) {
            EmotionType.HAPPY -> {
                // 微笑
                val path = Path()
                path.moveTo(centerX - mouthWidth/2, mouthY)
                path.quadTo(centerX, mouthY + radius * 0.2f, centerX + mouthWidth/2, mouthY)
                canvas.drawPath(path, paint)
            }
            EmotionType.SAD -> {
                // 悲傷
                val path = Path()
                path.moveTo(centerX - mouthWidth/2, mouthY)
                path.quadTo(centerX, mouthY - radius * 0.2f, centerX + mouthWidth/2, mouthY)
                canvas.drawPath(path, paint)
            }
            else -> {
                // 中性
                canvas.drawLine(
                    centerX - mouthWidth/2, mouthY,
                    centerX + mouthWidth/2, mouthY,
                    paint
                )
            }
        }
        
        paint.style = Paint.Style.FILL
    }
    
    private fun updateAnimation() {
        animationTime += 0.016f
        if (animationTime >= 360f) {
            animationTime -= 360f
        }
    }
    
    fun setEmotion(emotion: EmotionType) {
        currentEmotion = emotion
        Log.d(TAG, "設置頭像情緒: $emotion")
    }
    
    fun setSpeaking(speaking: Boolean) {
        isSpeaking = speaking
        Log.d(TAG, "設置頭像說話狀態: $speaking")
    }
    
    fun startAnimation() {
        Log.d(TAG, "開始2D頭像動畫")
    }
    
    fun stopAnimation() {
        Log.d(TAG, "停止2D頭像動畫")
    }
}
