package com.youthcareerguide.app.animation

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import com.airbnb.lottie.LottieAnimationView
import com.airbnb.lottie.LottieDrawable
import com.youthcareerguide.app.R

/**
 * 🎬 Lottie 動畫輔助工具
 * 提供各種場景的 Lottie 動畫配置
 */
object LottieAnimationHelper {

    /**
     * 動畫類型枚舉
     */
    enum class AnimationType {
        LOADING,           // 載入中
        LOADING_ROCKET,    // 火箭載入
        LOADING_DOTS,      // 點點載入
        EMPTY_STATE,       // 空狀態
        EMPTY_SEARCH,      // 搜尋無結果
        SUCCESS,           // 成功
        CONFETTI,          // 彩帶慶祝
        TROPHY,            // 獎盃
        RECORDING,         // 錄音中
        AI_THINKING,       // AI 思考中
        INTERVIEW_START,   // 面試開始
        ERROR,             // 錯誤
        WELCOME            // 歡迎
    }

    /**
     * 獲取動畫資源 URL
     * 使用 LottieFiles 的免費動畫資源
     */
    fun getAnimationUrl(type: AnimationType): String {
        return when (type) {
            // 載入動畫
            AnimationType.LOADING -> 
                "https://lottie.host/b5d8c8c0-c8f0-4e3c-b8c0-c8f0b5d8c8c0/loading.json"
            AnimationType.LOADING_ROCKET -> 
                "https://assets10.lottiefiles.com/packages/lf20_jcikwtux.json"
            AnimationType.LOADING_DOTS -> 
                "https://assets5.lottiefiles.com/packages/lf20_b88nh30c.json"
            
            // 空狀態動畫
            AnimationType.EMPTY_STATE -> 
                "https://assets9.lottiefiles.com/packages/lf20_wnqlfojb.json"
            AnimationType.EMPTY_SEARCH -> 
                "https://assets1.lottiefiles.com/packages/lf20_aBYmBC.json"
            
            // 成功/慶祝動畫
            AnimationType.SUCCESS -> 
                "https://assets4.lottiefiles.com/packages/lf20_jbrw3hcz.json"
            AnimationType.CONFETTI -> 
                "https://assets1.lottiefiles.com/packages/lf20_u4yrau.json"
            AnimationType.TROPHY -> 
                "https://assets7.lottiefiles.com/packages/lf20_touohxv0.json"
            
            // 互動動畫
            AnimationType.RECORDING -> 
                "https://assets2.lottiefiles.com/packages/lf20_hzfmxrr7.json"
            AnimationType.AI_THINKING -> 
                "https://assets5.lottiefiles.com/packages/lf20_ofa3xwo7.json"
            AnimationType.INTERVIEW_START -> 
                "https://assets3.lottiefiles.com/packages/lf20_xyadoh9h.json"
            
            // 其他
            AnimationType.ERROR -> 
                "https://assets4.lottiefiles.com/packages/lf20_qp1spzqv.json"
            AnimationType.WELCOME -> 
                "https://assets8.lottiefiles.com/packages/lf20_oyi9a28g.json"
        }
    }

    /**
     * 配置 LottieAnimationView
     * @param lottieView 目標 LottieAnimationView
     * @param type 動畫類型
     * @param loop 是否循環播放
     * @param autoPlay 是否自動播放
     */
    fun setupAnimation(
        lottieView: LottieAnimationView,
        type: AnimationType,
        loop: Boolean = true,
        autoPlay: Boolean = true
    ) {
        lottieView.apply {
            setAnimationFromUrl(getAnimationUrl(type))
            repeatCount = if (loop) LottieDrawable.INFINITE else 0
            if (autoPlay) playAnimation()
        }
    }

    /**
     * 使用 Raw 資源配置動畫 (離線可用)
     */
    fun setupAnimationFromRaw(
        lottieView: LottieAnimationView,
        rawResId: Int,
        loop: Boolean = true,
        autoPlay: Boolean = true
    ) {
        lottieView.apply {
            setAnimation(rawResId)
            repeatCount = if (loop) LottieDrawable.INFINITE else 0
            if (autoPlay) playAnimation()
        }
    }

    /**
     * 播放一次性動畫 (如成功、慶祝)
     */
    fun playOnce(
        lottieView: LottieAnimationView,
        type: AnimationType,
        onComplete: (() -> Unit)? = null
    ) {
        lottieView.apply {
            setAnimationFromUrl(getAnimationUrl(type))
            repeatCount = 0
            addAnimatorListener(object : android.animation.Animator.AnimatorListener {
                override fun onAnimationStart(animation: android.animation.Animator) {}
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    onComplete?.invoke()
                }
                override fun onAnimationCancel(animation: android.animation.Animator) {}
                override fun onAnimationRepeat(animation: android.animation.Animator) {}
            })
            playAnimation()
        }
    }
}

/**
 * LottieAnimationView 擴展函數
 */
fun LottieAnimationView.setupLoading() {
    LottieAnimationHelper.setupAnimation(this, LottieAnimationHelper.AnimationType.LOADING)
}

fun LottieAnimationView.setupEmptyState() {
    LottieAnimationHelper.setupAnimation(this, LottieAnimationHelper.AnimationType.EMPTY_STATE)
}

fun LottieAnimationView.setupSuccess(onComplete: (() -> Unit)? = null) {
    LottieAnimationHelper.playOnce(this, LottieAnimationHelper.AnimationType.SUCCESS, onComplete)
}

fun LottieAnimationView.setupConfetti(onComplete: (() -> Unit)? = null) {
    LottieAnimationHelper.playOnce(this, LottieAnimationHelper.AnimationType.CONFETTI, onComplete)
}

fun LottieAnimationView.setupRecording() {
    LottieAnimationHelper.setupAnimation(this, LottieAnimationHelper.AnimationType.RECORDING)
}

fun LottieAnimationView.setupAIThinking() {
    LottieAnimationHelper.setupAnimation(this, LottieAnimationHelper.AnimationType.AI_THINKING)
}

