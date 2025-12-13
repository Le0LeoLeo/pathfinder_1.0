package com.youthcareerguide.app.ui

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatButton

class GlassButton @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatButton(context, attrs, defStyleAttr) {

    init {
        // 強制設置默認的半透明背景
        setGlassBackground(com.youthcareerguide.app.R.drawable.glass_button_primary)
    }

    override fun setBackground(background: Drawable?) {
        // 允許外部設置背景，但確保有默認背景
        super.setBackground(background)
    }

    fun setGlassBackground(drawableRes: Int) {
        try {
            super.setBackground(resources.getDrawable(drawableRes, null))
        } catch (e: Exception) {
            // 如果drawable不存在，使用默認背景
            super.setBackground(resources.getDrawable(com.youthcareerguide.app.R.drawable.simple_glass_button_primary, null))
        }
    }
}
