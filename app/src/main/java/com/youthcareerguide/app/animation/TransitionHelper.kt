package com.youthcareerguide.app.animation

import android.graphics.Color
import android.view.View
import androidx.core.view.ViewCompat
import androidx.fragment.app.Fragment
import androidx.navigation.Navigator
import com.google.android.material.transition.MaterialContainerTransform
import com.google.android.material.transition.MaterialElevationScale
import com.google.android.material.transition.MaterialFadeThrough
import com.google.android.material.transition.MaterialSharedAxis

/**
 * 🎬 APEX導師 轉場動畫輔助工具
 * 
 * 提供 Material Design 3 風格的轉場動畫配置
 */
object TransitionHelper {
    
    // 動畫持續時間常量
    private const val DURATION_SHORT = 200L
    private const val DURATION_MEDIUM = 300L
    private const val DURATION_LONG = 450L
    
    /**
     * 創建 MaterialContainerTransform 用於卡片展開效果
     * 
     * 使用場景：
     * - 從列表項目展開到詳情頁面
     * - 從 FAB 展開到新頁面
     * - 從卡片展開到全屏對話框
     */
    fun createContainerTransform(
        startView: View,
        endContainerId: Int = android.R.id.content,
        duration: Long = DURATION_LONG
    ): MaterialContainerTransform {
        return MaterialContainerTransform().apply {
            this.startView = startView
            this.endContainerColor = Color.WHITE
            this.startContainerColor = Color.WHITE
            this.scrimColor = Color.TRANSPARENT
            this.duration = duration
            this.fadeMode = MaterialContainerTransform.FADE_MODE_THROUGH
            this.containerColor = Color.WHITE
            
            // 設置繪製順序
            drawingViewId = endContainerId
        }
    }
    
    /**
     * 為 Fragment 設置共享元素轉場
     * 
     * @param fragment 目標 Fragment
     * @param duration 動畫持續時間
     */
    fun setupSharedElementTransition(
        fragment: Fragment,
        duration: Long = DURATION_LONG
    ) {
        fragment.sharedElementEnterTransition = MaterialContainerTransform().apply {
            this.duration = duration
            this.scrimColor = Color.TRANSPARENT
            this.fadeMode = MaterialContainerTransform.FADE_MODE_THROUGH
            this.containerColor = Color.WHITE
            this.startContainerColor = Color.WHITE
            this.endContainerColor = Color.WHITE
        }
        
        fragment.sharedElementReturnTransition = MaterialContainerTransform().apply {
            this.duration = duration
            this.scrimColor = Color.TRANSPARENT
            this.fadeMode = MaterialContainerTransform.FADE_MODE_THROUGH
            this.containerColor = Color.WHITE
            this.startContainerColor = Color.WHITE
            this.endContainerColor = Color.WHITE
        }
    }
    
    /**
     * 為 Fragment 設置淡入淡出轉場
     */
    fun setupFadeThroughTransition(fragment: Fragment, duration: Long = DURATION_MEDIUM) {
        fragment.enterTransition = MaterialFadeThrough().apply {
            this.duration = duration
        }
        fragment.exitTransition = MaterialFadeThrough().apply {
            this.duration = duration
        }
    }
    
    /**
     * 為 Fragment 設置軸向轉場 (向前/向後)
     * 
     * @param axis 軸向: MaterialSharedAxis.X, Y, 或 Z
     */
    fun setupSharedAxisTransition(
        fragment: Fragment,
        axis: Int = MaterialSharedAxis.Z,
        duration: Long = DURATION_MEDIUM
    ) {
        fragment.enterTransition = MaterialSharedAxis(axis, true).apply {
            this.duration = duration
        }
        fragment.returnTransition = MaterialSharedAxis(axis, false).apply {
            this.duration = duration
        }
        fragment.exitTransition = MaterialSharedAxis(axis, true).apply {
            this.duration = duration
        }
        fragment.reenterTransition = MaterialSharedAxis(axis, false).apply {
            this.duration = duration
        }
    }
    
    /**
     * 為 Fragment 設置高度縮放轉場
     * 適用於從列表進入詳情頁面
     */
    fun setupElevationScaleTransition(fragment: Fragment, duration: Long = DURATION_MEDIUM) {
        fragment.exitTransition = MaterialElevationScale(false).apply {
            this.duration = duration
        }
        fragment.reenterTransition = MaterialElevationScale(true).apply {
            this.duration = duration
        }
    }
    
    /**
     * 創建 Navigator.Extras 用於導航時的共享元素
     * 
     * 使用方式：
     * ```kotlin
     * val extras = TransitionHelper.createNavigatorExtras(
     *     cardView to "card_detail"
     * )
     * findNavController().navigate(R.id.action_to_detail, null, null, extras)
     * ```
     */
    fun createNavigatorExtras(vararg sharedElements: Pair<View, String>): Navigator.Extras {
        return androidx.navigation.fragment.FragmentNavigatorExtras(*sharedElements)
    }
    
    /**
     * 為 View 設置 transitionName
     * 確保共享元素轉場正常工作
     */
    fun setTransitionName(view: View, name: String) {
        ViewCompat.setTransitionName(view, name)
    }
}

/**
 * Fragment 擴展函數：快速設置容器轉場
 */
fun Fragment.setupContainerTransform(duration: Long = 450L) {
    TransitionHelper.setupSharedElementTransition(this, duration)
}

/**
 * Fragment 擴展函數：快速設置淡入淡出轉場
 */
fun Fragment.setupFadeTransition(duration: Long = 300L) {
    TransitionHelper.setupFadeThroughTransition(this, duration)
}

/**
 * Fragment 擴展函數：快速設置高度縮放轉場
 */
fun Fragment.setupElevationScale(duration: Long = 300L) {
    TransitionHelper.setupElevationScaleTransition(this, duration)
}

/**
 * View 擴展函數：設置 transitionName
 */
fun View.setTransitionName(name: String) {
    ViewCompat.setTransitionName(this, name)
}

