package com.youthcareerguide.app.animation

import android.animation.AnimatorInflater
import android.content.Context
import android.view.animation.AnimationUtils
import android.view.animation.LayoutAnimationController
import androidx.recyclerview.widget.RecyclerView
import com.youthcareerguide.app.R

/**
 * 🎬 RecyclerView 列表動畫工具
 * 為列表添加流暢的進場動畫效果
 */
object RecyclerViewAnimations {

    /**
     * 為 RecyclerView 設置從底部滑入的進場動畫
     * 每個 Item 依序從底部滑入並帶有淡入效果
     * 
     * @param recyclerView 目標 RecyclerView
     * @param delayMultiplier 延遲倍數 (越大，Item 之間間隔越長)
     */
    fun setSlideInFromBottomAnimation(
        recyclerView: RecyclerView,
        delayMultiplier: Float = 0.15f
    ) {
        val context = recyclerView.context
        val animation = AnimationUtils.loadAnimation(context, R.anim.item_slide_in_bottom)
        val controller = LayoutAnimationController(animation).apply {
            delay = delayMultiplier
            order = LayoutAnimationController.ORDER_NORMAL
        }
        recyclerView.layoutAnimation = controller
    }

    /**
     * 為 RecyclerView 設置從右側滑入的進場動畫
     */
    fun setSlideInFromRightAnimation(
        recyclerView: RecyclerView,
        delayMultiplier: Float = 0.15f
    ) {
        val context = recyclerView.context
        val animation = AnimationUtils.loadAnimation(context, R.anim.item_slide_in_right)
        val controller = LayoutAnimationController(animation).apply {
            delay = delayMultiplier
            order = LayoutAnimationController.ORDER_NORMAL
        }
        recyclerView.layoutAnimation = controller
    }

    /**
     * 為 RecyclerView 設置縮放彈入動畫
     */
    fun setScaleInAnimation(
        recyclerView: RecyclerView,
        delayMultiplier: Float = 0.1f
    ) {
        val context = recyclerView.context
        val animation = AnimationUtils.loadAnimation(context, R.anim.item_scale_in)
        val controller = LayoutAnimationController(animation).apply {
            delay = delayMultiplier
            order = LayoutAnimationController.ORDER_NORMAL
        }
        recyclerView.layoutAnimation = controller
    }

    /**
     * 為 RecyclerView 設置淡入動畫
     */
    fun setFadeInAnimation(
        recyclerView: RecyclerView,
        delayMultiplier: Float = 0.1f
    ) {
        val context = recyclerView.context
        val animation = AnimationUtils.loadAnimation(context, R.anim.item_fade_in)
        val controller = LayoutAnimationController(animation).apply {
            delay = delayMultiplier
            order = LayoutAnimationController.ORDER_NORMAL
        }
        recyclerView.layoutAnimation = controller
    }

    /**
     * 為 RecyclerView 設置瀑布流動畫 (隨機順序)
     */
    fun setWaterfallAnimation(
        recyclerView: RecyclerView,
        delayMultiplier: Float = 0.08f
    ) {
        val context = recyclerView.context
        val animation = AnimationUtils.loadAnimation(context, R.anim.item_slide_in_bottom)
        val controller = LayoutAnimationController(animation).apply {
            delay = delayMultiplier
            order = LayoutAnimationController.ORDER_RANDOM
        }
        recyclerView.layoutAnimation = controller
    }

    /**
     * 執行列表動畫 (在設置 Adapter 或更新數據後調用)
     */
    fun runLayoutAnimation(recyclerView: RecyclerView) {
        recyclerView.scheduleLayoutAnimation()
    }

    /**
     * 清除列表動畫
     */
    fun clearAnimation(recyclerView: RecyclerView) {
        recyclerView.layoutAnimation = null
    }
}

/**
 * RecyclerView 擴展函數 - 方便調用
 */
fun RecyclerView.animateItemsFromBottom(delayMultiplier: Float = 0.15f) {
    RecyclerViewAnimations.setSlideInFromBottomAnimation(this, delayMultiplier)
    scheduleLayoutAnimation()
}

fun RecyclerView.animateItemsFromRight(delayMultiplier: Float = 0.15f) {
    RecyclerViewAnimations.setSlideInFromRightAnimation(this, delayMultiplier)
    scheduleLayoutAnimation()
}

fun RecyclerView.animateItemsScaleIn(delayMultiplier: Float = 0.1f) {
    RecyclerViewAnimations.setScaleInAnimation(this, delayMultiplier)
    scheduleLayoutAnimation()
}

fun RecyclerView.animateItemsFadeIn(delayMultiplier: Float = 0.1f) {
    RecyclerViewAnimations.setFadeInAnimation(this, delayMultiplier)
    scheduleLayoutAnimation()
}

fun RecyclerView.animateWaterfall(delayMultiplier: Float = 0.08f) {
    RecyclerViewAnimations.setWaterfallAnimation(this, delayMultiplier)
    scheduleLayoutAnimation()
}

