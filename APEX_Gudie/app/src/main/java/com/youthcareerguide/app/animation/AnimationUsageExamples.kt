package com.youthcareerguide.app.animation

/**
 * 🎬 APEX Motion System - 動畫系統使用範例
 * 
 * 此檔案展示如何在 App 中使用各種動畫效果
 * 讓 App 更加「青春」、「有活力」且「靈動」
 * 
 * 📦 APEX Motion System 包含：
 * - 按鈕縮放效果 (Bounce Effect)
 * - RecyclerView 列表動畫
 * - Lottie 動畫組件
 * - 頁面轉場動畫
 * - 微交互效果
 */

/*

==================== 1. 按鈕縮放效果 (Q彈感) ====================

🎯 推薦方式：使用 applyBounceAnimation() - 不會阻止 onClick 事件

```kotlin
import com.youthcareerguide.app.animation.applyBounceAnimation
import com.youthcareerguide.app.animation.applyCardBounceAnimation
import com.youthcareerguide.app.animation.applyFabBounceAnimation

// ✅ 推薦：不阻止點擊事件的縮放動畫
binding.btnStart.applyBounceAnimation()

// ✅ 為 CardView 添加優雅縮放 (0.97x)
binding.cardCareer.applyCardBounceAnimation()

// ✅ 為 FAB 添加強調縮放 (0.90x)
binding.fabSend.applyFabBounceAnimation()

// 自定義縮放比例
binding.btnImportant.applyBounceAnimation(scaleTo = 0.92f)

// 為多個按鈕批量添加
listOf(binding.btn1, binding.btn2, binding.btn3).forEach { 
    it.applyBounceAnimation() 
}
```

⚠️ 舊方式：addBounceEffect() 會攔截觸摸事件

```kotlin
import com.youthcareerguide.app.animation.addBounceEffect

// 會攔截觸摸事件，需手動處理點擊
binding.btnStart.addBounceEffect()
```

==================== 2. RecyclerView 列表動畫 ====================

為列表添加流暢的進場動畫：

```kotlin
import com.youthcareerguide.app.animation.animateItemsFromBottom
import com.youthcareerguide.app.animation.animateItemsFromRight

// 從底部滑入 (適合垂直列表)
recyclerView.animateItemsFromBottom()

// 從右側滑入 (適合水平列表)
recyclerView.animateItemsFromRight()

// 縮放彈入效果
recyclerView.animateItemsScaleIn()

// 瀑布流隨機效果
recyclerView.animateWaterfall()
```

==================== 3. Lottie 動畫組件 ====================

在 XML 佈局中添加 Lottie 動畫：

```xml
<!-- Loading 動畫 -->
<include 
    layout="@layout/view_lottie_loading"
    android:id="@+id/loadingView" />

<!-- Empty State 動畫 -->
<include 
    layout="@layout/view_lottie_empty_state"
    android:id="@+id/emptyStateView" />

<!-- Success 慶祝動畫 -->
<include 
    layout="@layout/view_lottie_success"
    android:id="@+id/successView" />
```

在 Kotlin 中控制動畫：

```kotlin
import com.youthcareerguide.app.animation.AnimationManager

// 使用 AnimationManager
val animManager = AnimationManager.from(this)

// 顯示 Loading
animManager.showLoading("正在載入資料...")

// 隱藏 Loading
animManager.hideLoading()

// 顯示空狀態
animManager.showEmptyState(
    title = "還沒有面試記錄",
    description = "開始你的第一次模擬面試吧！"
)

// 顯示成功動畫
animManager.showSuccess(
    title = "面試完成！🎉",
    description = "你的表現很棒！"
) {
    // 動畫結束後的回調
    navigateToResult()
}
```

==================== 4. 音頻聲波視覺化 ====================

在面試錄音時顯示聲波動畫：

XML:
```xml
<com.youthcareerguide.app.animation.AudioWaveformView
    android:id="@+id/audioWaveform"
    android:layout_width="match_parent"
    android:layout_height="80dp" />
```

Kotlin:
```kotlin
// 開始錄音時
binding.audioWaveform.startAnimation()

// 更新音量 (根據 MediaRecorder 的 maxAmplitude)
val amplitude = mediaRecorder?.maxAmplitude?.toFloat() ?: 0f
val normalizedAmplitude = (amplitude / 32767f).coerceIn(0f, 1f)
binding.audioWaveform.updateAmplitude(normalizedAmplitude)

// 停止錄音時
binding.audioWaveform.stopAnimation()
```

==================== 5. View 動畫擴展函數 ====================

各種 View 動畫效果：

```kotlin
import com.youthcareerguide.app.animation.*

// 淡入淡出
view.fadeIn(duration = 300)
view.fadeOut(duration = 300)

// 滑入效果
view.slideInFromBottom(startDelay = 100)
view.slideInFromRight(startDelay = 100)
view.slideInFromLeft(startDelay = 100)

// 彈出效果
view.popIn()
view.popOut()

// 搖晃 (錯誤提示)
editText.shake()

// 慶祝動畫
imageView.celebrateSuccess()

// 脈動效果 (引起注意)
button.startPulseAnimation()
button.stopPulseAnimation()

// 呼吸效果 (錄音按鈕)
recordButton.startBreathingAnimation()
recordButton.stopBreathingAnimation()

// 旋轉 (Loading 圖標)
loadingIcon.startRotating()
loadingIcon.stopRotating()
```

==================== 6. 頁面進場動畫 ====================

讓頁面元素依序出現：

```kotlin
// 使用 AnimationManager
animManager.animatePageEntrance(binding.contentLayout)

// 或手動控制
binding.card1.slideInFromBottom(startDelay = 0)
binding.card2.slideInFromBottom(startDelay = 50)
binding.card3.slideInFromBottom(startDelay = 100)
```

==================== 7. 在 Activity/Fragment 中的完整範例 ====================

```kotlin
class MyFragment : Fragment() {
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // 初始化動畫管理器
        val animManager = AnimationManager.from(this)
        
        // 設置按鈕動畫
        animManager.setupButtonAnimations(
            binding.btnAction1,
            binding.btnAction2,
            binding.btnAction3
        )
        
        // 設置列表動畫
        animManager.animateRecyclerView(
            binding.recyclerView,
            AnimationManager.ListAnimationType.SLIDE_FROM_BOTTOM
        )
        
        // 載入資料
        loadData()
    }
    
    private fun loadData() {
        val animManager = AnimationManager.from(this)
        
        // 顯示 Loading
        animManager.showLoading("正在載入...")
        
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val data = repository.fetchData()
                
                animManager.hideLoading()
                
                if (data.isEmpty()) {
                    animManager.showEmptyState()
                } else {
                    adapter.submitList(data)
                    binding.recyclerView.animateItemsFromBottom()
                }
            } catch (e: Exception) {
                animManager.hideLoading()
                binding.errorView.shake()
            }
        }
    }
    
    private fun onTaskCompleted() {
        val animManager = AnimationManager.from(this)
        animManager.showSuccess(
            title = "完成！🎉",
            description = "做得很好！"
        ) {
            // 動畫結束後導航
            findNavController().navigateUp()
        }
    }
}
```

==================== 8. Ripple Effect (水波紋) ====================

確保所有可點擊元件都有水波紋效果：

XML:
```xml
<!-- 使用 foreground 添加水波紋 -->
<androidx.cardview.widget.CardView
    android:foreground="?attr/selectableItemBackground"
    android:clickable="true"
    android:focusable="true" />

<!-- 或使用 background -->
<Button
    android:background="?attr/selectableItemBackground" />

<!-- 無邊界水波紋 -->
<ImageButton
    android:background="?attr/selectableItemBackgroundBorderless" />
```

==================== 動畫效能建議 ====================

1. 使用 Property Animation 而非 View Animation
2. 避免在動畫中進行複雜計算
3. 使用 hardware acceleration
4. 控制動畫時長 (建議 200-400ms)
5. 避免同時播放過多動畫
6. 使用 Lottie 時注意動畫檔案大小

*/

// 此檔案僅作為文檔使用，不包含實際代碼

