package com.youthcareerguide.app.animation

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import androidx.core.view.isVisible
import androidx.interpolator.view.animation.FastOutSlowInInterpolator

/**
 * 🎬 APEX Motion System - 動畫擴展函數庫
 * 提供豐富的 View 動畫效果，讓 App 更加靈動有活力
 * 
 * 使用方式：
 * - 按鈕縮放：button.addBounceEffect()
 * - 卡片縮放：cardView.addBounceEffect(scaleTo = 0.92f)
 * - 不阻止點擊：view.applyBounceAnimation()
 */

// ==================== 按鈕縮放效果 (Q彈感) ====================

/**
 * 為 View 添加按壓縮放效果 (會攔截觸摸事件)
 * 按住時縮小到 0.95x，放開時彈回原始大小
 * 
 * ⚠️ 注意：此方法會攔截觸摸事件，需手動調用 performClick()
 * 如果想保留原有的 OnClickListener，請使用 applyBounceAnimation()
 */
fun View.addBounceEffect(
    scaleTo: Float = 0.95f,
    duration: Long = 100L
) {
    setOnTouchListener { v, event ->
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                // 按下時縮小
                v.animate()
                    .scaleX(scaleTo)
                    .scaleY(scaleTo)
                    .setDuration(duration)
                    .setInterpolator(DecelerateInterpolator())
                    .start()
            }
            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL -> {
                // 放開時彈回 (使用 OvershootInterpolator 產生 Q 彈感)
                v.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(duration + 50)
                    .setInterpolator(OvershootInterpolator(2f))
                    .start()
                
                // 如果是 ACTION_UP，觸發點擊事件
                if (event.action == MotionEvent.ACTION_UP) {
                    v.performClick()
                }
            }
        }
        true
    }
}

/**
 * 🎯 為 View 添加按壓縮放動畫 (不阻止點擊事件)
 * 這是推薦的方式，可以與現有的 OnClickListener 共存
 * 
 * 使用方式：
 * binding.btnStart.applyBounceAnimation()
 * binding.cardCareer.applyBounceAnimation(scaleTo = 0.97f)
 */
fun View.applyBounceAnimation(
    scaleTo: Float = 0.95f,
    duration: Long = 100L
) {
    setOnTouchListener { v, event ->
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                v.animate()
                    .scaleX(scaleTo)
                    .scaleY(scaleTo)
                    .setDuration(duration)
                    .setInterpolator(DecelerateInterpolator())
                    .start()
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                v.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(duration + 50)
                    .setInterpolator(OvershootInterpolator(2f))
                    .start()
            }
        }
        false // 返回 false，讓 onClick 事件仍然觸發
    }
}

/**
 * 🎯 為 CardView 添加優雅的縮放動畫
 * 縮放幅度較小，適合卡片類元素
 */
fun View.applyCardBounceAnimation() = applyBounceAnimation(scaleTo = 0.97f, duration = 80L)

/**
 * 🎯 為 FAB 添加強調的縮放動畫
 * 縮放幅度較大，適合浮動按鈕
 */
fun View.applyFabBounceAnimation() = applyBounceAnimation(scaleTo = 0.90f, duration = 120L)

// 用於保存動畫器引用的 Tag Key
private const val TAG_PULSE_ANIMATOR = 0x7F0A0001
private const val TAG_ROTATE_ANIMATOR = 0x7F0A0002
private const val TAG_BREATHING_ANIMATOR = 0x7F0A0003

/**
 * 為 View 添加心跳脈動效果
 * 適用於重要按鈕或需要引起注意的元素
 */
fun View.startPulseAnimation(
    scaleTo: Float = 1.05f,
    duration: Long = 800L
) {
    val scaleX = ObjectAnimator.ofFloat(this, "scaleX", 1f, scaleTo, 1f).apply {
        repeatCount = ValueAnimator.INFINITE
    }
    val scaleY = ObjectAnimator.ofFloat(this, "scaleY", 1f, scaleTo, 1f).apply {
        repeatCount = ValueAnimator.INFINITE
    }
    
    AnimatorSet().apply {
        playTogether(scaleX, scaleY)
        this.duration = duration
        interpolator = AccelerateDecelerateInterpolator()
        start()
    }.also { animator ->
        // 保存動畫器引用以便後續停止
        setTag(TAG_PULSE_ANIMATOR, animator)
    }
}

/**
 * 停止脈動動畫
 */
fun View.stopPulseAnimation() {
    (getTag(TAG_PULSE_ANIMATOR) as? AnimatorSet)?.cancel()
    scaleX = 1f
    scaleY = 1f
}

// ==================== 淡入淡出效果 ====================

/**
 * 淡入動畫
 */
fun View.fadeIn(
    duration: Long = 300L,
    startDelay: Long = 0L,
    onEnd: (() -> Unit)? = null
) {
    alpha = 0f
    isVisible = true
    animate()
        .alpha(1f)
        .setDuration(duration)
        .setStartDelay(startDelay)
        .setInterpolator(FastOutSlowInInterpolator())
        .withEndAction { onEnd?.invoke() }
        .start()
}

/**
 * 淡出動畫
 */
fun View.fadeOut(
    duration: Long = 300L,
    onEnd: (() -> Unit)? = null
) {
    animate()
        .alpha(0f)
        .setDuration(duration)
        .setInterpolator(FastOutSlowInInterpolator())
        .withEndAction {
            isVisible = false
            onEnd?.invoke()
        }
        .start()
}

// ==================== 滑入滑出效果 ====================

/**
 * 從底部滑入並淡入
 */
fun View.slideInFromBottom(
    duration: Long = 400L,
    startDelay: Long = 0L,
    translationY: Float = 100f
) {
    alpha = 0f
    this.translationY = translationY
    isVisible = true
    
    animate()
        .alpha(1f)
        .translationY(0f)
        .setDuration(duration)
        .setStartDelay(startDelay)
        .setInterpolator(FastOutSlowInInterpolator())
        .start()
}

/**
 * 從右側滑入並淡入
 */
fun View.slideInFromRight(
    duration: Long = 400L,
    startDelay: Long = 0L,
    translationX: Float = 100f
) {
    alpha = 0f
    this.translationX = translationX
    isVisible = true
    
    animate()
        .alpha(1f)
        .translationX(0f)
        .setDuration(duration)
        .setStartDelay(startDelay)
        .setInterpolator(FastOutSlowInInterpolator())
        .start()
}

/**
 * 從左側滑入
 */
fun View.slideInFromLeft(
    duration: Long = 400L,
    startDelay: Long = 0L,
    translationX: Float = -100f
) {
    alpha = 0f
    this.translationX = translationX
    isVisible = true
    
    animate()
        .alpha(1f)
        .translationX(0f)
        .setDuration(duration)
        .setStartDelay(startDelay)
        .setInterpolator(FastOutSlowInInterpolator())
        .start()
}

// ==================== 彈出效果 ====================

/**
 * 彈出縮放效果 (從小到大)
 * 適用於對話框、成功提示等
 */
fun View.popIn(
    duration: Long = 350L,
    startDelay: Long = 0L
) {
    scaleX = 0f
    scaleY = 0f
    alpha = 0f
    isVisible = true
    
    animate()
        .scaleX(1f)
        .scaleY(1f)
        .alpha(1f)
        .setDuration(duration)
        .setStartDelay(startDelay)
        .setInterpolator(OvershootInterpolator(1.5f))
        .start()
}

/**
 * 彈出消失效果
 */
fun View.popOut(
    duration: Long = 250L,
    onEnd: (() -> Unit)? = null
) {
    animate()
        .scaleX(0f)
        .scaleY(0f)
        .alpha(0f)
        .setDuration(duration)
        .setInterpolator(AccelerateDecelerateInterpolator())
        .withEndAction {
            isVisible = false
            onEnd?.invoke()
        }
        .start()
}

// ==================== 搖晃效果 ====================

/**
 * 搖晃動畫 (用於錯誤提示)
 */
fun View.shake(
    amplitude: Float = 10f,
    duration: Long = 400L
) {
    ObjectAnimator.ofFloat(
        this,
        "translationX",
        0f, amplitude, -amplitude, amplitude, -amplitude, amplitude, -amplitude, 0f
    ).apply {
        this.duration = duration
        interpolator = DecelerateInterpolator()
        start()
    }
}

// ==================== 列表項目動畫 ====================

/**
 * 為 ViewGroup 中的子 View 添加交錯進場動畫
 * 適用於列表或網格佈局
 */
fun ViewGroup.animateChildrenStaggered(
    duration: Long = 300L,
    staggerDelay: Long = 50L,
    fromBottom: Boolean = true
) {
    for (i in 0 until childCount) {
        val child = getChildAt(i)
        child.alpha = 0f
        if (fromBottom) {
            child.translationY = 50f
        } else {
            child.translationX = 50f
        }
        
        child.animate()
            .alpha(1f)
            .translationY(0f)
            .translationX(0f)
            .setDuration(duration)
            .setStartDelay(i * staggerDelay)
            .setInterpolator(FastOutSlowInInterpolator())
            .start()
    }
}

// ==================== 旋轉效果 ====================

/**
 * 旋轉動畫
 */
fun View.rotate(
    degrees: Float = 360f,
    duration: Long = 500L,
    repeatCount: Int = 0
) {
    ObjectAnimator.ofFloat(this, "rotation", 0f, degrees).apply {
        this.duration = duration
        this.repeatCount = repeatCount
        interpolator = AccelerateDecelerateInterpolator()
        start()
    }
}

/**
 * 無限旋轉 (適用於 Loading 圖標)
 */
fun View.startRotating(duration: Long = 1000L) {
    ObjectAnimator.ofFloat(this, "rotation", 0f, 360f).apply {
        this.duration = duration
        repeatCount = ValueAnimator.INFINITE
        interpolator = android.view.animation.LinearInterpolator()
        start()
    }.also { animator ->
        setTag(TAG_ROTATE_ANIMATOR, animator)
    }
}

/**
 * 停止旋轉
 */
fun View.stopRotating() {
    (getTag(TAG_ROTATE_ANIMATOR) as? ObjectAnimator)?.cancel()
    rotation = 0f
}

// ==================== 組合動畫 ====================

/**
 * 成功慶祝動畫 (彈出 + 旋轉)
 */
fun View.celebrateSuccess(duration: Long = 500L) {
    scaleX = 0f
    scaleY = 0f
    rotation = -45f
    alpha = 0f
    isVisible = true
    
    animate()
        .scaleX(1f)
        .scaleY(1f)
        .rotation(0f)
        .alpha(1f)
        .setDuration(duration)
        .setInterpolator(OvershootInterpolator(2f))
        .start()
}

/**
 * 呼吸效果 (適用於錄音按鈕)
 */
fun View.startBreathingAnimation(
    minScale: Float = 0.95f,
    maxScale: Float = 1.05f,
    duration: Long = 1500L
) {
    val scaleXAnim = ObjectAnimator.ofFloat(this, "scaleX", minScale, maxScale, minScale).apply {
        repeatCount = ValueAnimator.INFINITE
    }
    val scaleYAnim = ObjectAnimator.ofFloat(this, "scaleY", minScale, maxScale, minScale).apply {
        repeatCount = ValueAnimator.INFINITE
    }
    
    AnimatorSet().apply {
        playTogether(scaleXAnim, scaleYAnim)
        this.duration = duration
        interpolator = AccelerateDecelerateInterpolator()
        start()
    }.also { animator ->
        setTag(TAG_BREATHING_ANIMATOR, animator)
    }
}

/**
 * 停止呼吸動畫
 */
fun View.stopBreathingAnimation() {
    (getTag(TAG_BREATHING_ANIMATOR) as? AnimatorSet)?.cancel()
    scaleX = 1f
    scaleY = 1f
}

