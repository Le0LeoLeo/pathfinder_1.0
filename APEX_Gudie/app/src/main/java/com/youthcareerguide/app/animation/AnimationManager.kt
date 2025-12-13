package com.youthcareerguide.app.animation

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.airbnb.lottie.LottieAnimationView
import com.youthcareerguide.app.R

/**
 * 🎬 APEX導師 動畫管理器
 * 
 * 統一管理 App 中的各種動畫效果
 * 提供簡潔的 API 讓動畫整合更加方便
 */
class AnimationManager(private val rootView: View) {

    // ==================== Loading 動畫 ====================

    private var loadingView: View? = null
    private var loadingLottie: LottieAnimationView? = null
    private var loadingText: TextView? = null

    /**
     * 顯示載入動畫
     * @param message 載入提示文字
     */
    fun showLoading(message: String = "載入中...") {
        ensureLoadingView()
        loadingText?.text = message
        loadingView?.apply {
            isVisible = true
            fadeIn(duration = 200)
        }
        loadingLottie?.playAnimation()
    }

    /**
     * 隱藏載入動畫
     */
    fun hideLoading() {
        loadingView?.fadeOut(duration = 200) {
            loadingLottie?.pauseAnimation()
        }
    }

    private fun ensureLoadingView() {
        if (loadingView == null) {
            // 嘗試找到已存在的 loading view
            loadingView = rootView.findViewById(R.id.loadingContainer)
            loadingLottie = rootView.findViewById(R.id.lottieLoading)
            loadingText = rootView.findViewById(R.id.loadingText)
        }
    }

    // ==================== Empty State 動畫 ====================

    private var emptyStateView: View? = null
    private var emptyLottie: LottieAnimationView? = null
    private var emptyTitle: TextView? = null
    private var emptyDescription: TextView? = null

    /**
     * 顯示空狀態
     */
    fun showEmptyState(
        title: String = "還沒有資料",
        description: String = "開始使用吧！"
    ) {
        ensureEmptyStateView()
        emptyTitle?.text = title
        emptyDescription?.text = description
        emptyStateView?.apply {
            isVisible = true
            fadeIn(duration = 300)
        }
        emptyLottie?.playAnimation()
    }

    /**
     * 隱藏空狀態
     */
    fun hideEmptyState() {
        emptyStateView?.fadeOut(duration = 200) {
            emptyLottie?.pauseAnimation()
        }
    }

    private fun ensureEmptyStateView() {
        if (emptyStateView == null) {
            emptyStateView = rootView.findViewById(R.id.emptyStateContainer)
            emptyLottie = rootView.findViewById(R.id.lottieEmptyState)
            emptyTitle = rootView.findViewById(R.id.emptyTitle)
            emptyDescription = rootView.findViewById(R.id.emptyDescription)
        }
    }

    // ==================== Success 動畫 ====================

    private var successView: View? = null
    private var successLottie: LottieAnimationView? = null
    private var confettiLottie: LottieAnimationView? = null
    private var successTitle: TextView? = null
    private var successDescription: TextView? = null

    /**
     * 顯示成功動畫
     */
    fun showSuccess(
        title: String = "太棒了！🎉",
        description: String = "任務完成！",
        onDismiss: (() -> Unit)? = null
    ) {
        ensureSuccessView()
        successTitle?.text = title
        successDescription?.text = description
        
        successView?.apply {
            isVisible = true
            popIn(duration = 300)
        }
        
        // 播放動畫
        successLottie?.playAnimation()
        confettiLottie?.playAnimation()
        
        // 點擊關閉
        successView?.findViewById<View>(R.id.successButton)?.setOnClickListener {
            hideSuccess(onDismiss)
        }
    }

    /**
     * 隱藏成功動畫
     */
    fun hideSuccess(onDismiss: (() -> Unit)? = null) {
        successView?.popOut(duration = 250) {
            successLottie?.pauseAnimation()
            confettiLottie?.pauseAnimation()
            onDismiss?.invoke()
        }
    }

    private fun ensureSuccessView() {
        if (successView == null) {
            successView = rootView.findViewById(R.id.successContainer)
            successLottie = rootView.findViewById(R.id.lottieSuccess)
            confettiLottie = rootView.findViewById(R.id.lottieConfetti)
            successTitle = rootView.findViewById(R.id.successTitle)
            successDescription = rootView.findViewById(R.id.successDescription)
        }
    }

    // ==================== RecyclerView 動畫 ====================

    /**
     * 為 RecyclerView 添加進場動畫
     */
    fun animateRecyclerView(
        recyclerView: RecyclerView,
        animationType: ListAnimationType = ListAnimationType.SLIDE_FROM_BOTTOM
    ) {
        when (animationType) {
            ListAnimationType.SLIDE_FROM_BOTTOM -> recyclerView.animateItemsFromBottom()
            ListAnimationType.SLIDE_FROM_RIGHT -> recyclerView.animateItemsFromRight()
            ListAnimationType.SCALE_IN -> recyclerView.animateItemsScaleIn()
            ListAnimationType.FADE_IN -> recyclerView.animateItemsFadeIn()
            ListAnimationType.WATERFALL -> recyclerView.animateWaterfall()
        }
    }

    enum class ListAnimationType {
        SLIDE_FROM_BOTTOM,
        SLIDE_FROM_RIGHT,
        SCALE_IN,
        FADE_IN,
        WATERFALL
    }

    // ==================== 按鈕動畫 ====================

    /**
     * 為所有按鈕添加縮放效果
     */
    fun setupButtonAnimations(vararg buttons: View) {
        buttons.forEach { button ->
            button.addBounceEffect()
        }
    }

    /**
     * 為 ViewGroup 中的所有可點擊元素添加動畫
     */
    fun setupAllClickableAnimations(viewGroup: ViewGroup) {
        for (i in 0 until viewGroup.childCount) {
            val child = viewGroup.getChildAt(i)
            if (child.isClickable) {
                child.addBounceEffect()
            }
            if (child is ViewGroup) {
                setupAllClickableAnimations(child)
            }
        }
    }

    // ==================== 頁面進場動畫 ====================

    /**
     * 執行頁面進場動畫
     * 讓頁面元素依序出現
     */
    fun animatePageEntrance(viewGroup: ViewGroup, staggerDelay: Long = 50L) {
        viewGroup.animateChildrenStaggered(staggerDelay = staggerDelay)
    }

    /**
     * 單個 View 的進場動畫
     */
    fun animateViewEntrance(
        view: View,
        delay: Long = 0L,
        fromBottom: Boolean = true
    ) {
        if (fromBottom) {
            view.slideInFromBottom(startDelay = delay)
        } else {
            view.slideInFromRight(startDelay = delay)
        }
    }

    companion object {
        /**
         * 從 Activity 創建 AnimationManager
         */
        fun from(activity: Activity): AnimationManager {
            val rootView = activity.window.decorView.findViewById<View>(android.R.id.content)
            return AnimationManager(rootView)
        }

        /**
         * 從 Fragment 創建 AnimationManager
         */
        fun from(fragment: Fragment): AnimationManager {
            return AnimationManager(fragment.requireView())
        }

        /**
         * 從 View 創建 AnimationManager
         */
        fun from(view: View): AnimationManager {
            return AnimationManager(view)
        }
    }
}

// ==================== Activity/Fragment 擴展 ====================

/**
 * Activity 擴展 - 獲取 AnimationManager
 */
val Activity.animationManager: AnimationManager
    get() = AnimationManager.from(this)

/**
 * Fragment 擴展 - 獲取 AnimationManager
 */
val Fragment.animationManager: AnimationManager
    get() = AnimationManager.from(this)

