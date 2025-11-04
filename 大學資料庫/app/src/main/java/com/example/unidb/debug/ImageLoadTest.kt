package com.example.unidb.debug

import android.content.Context
import android.util.Log
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.unidb.R

object ImageLoadTest {
    
    fun testImageLoading(context: Context, imageView: ImageView) {
        val testUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/5/5f/Tsinghua_University_Gate.jpg/800px-Tsinghua_University_Gate.jpg"
        
        Log.d("ImageLoadTest", "開始測試圖片載入: $testUrl")
        
        Glide.with(context)
            .load(testUrl)
            .placeholder(R.drawable.ic_university_placeholder)
            .error(R.drawable.ic_university_default)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .centerCrop()
            .timeout(10000)
            .listener(object : com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable> {
                override fun onLoadFailed(
                    e: com.bumptech.glide.load.engine.GlideException?,
                    model: Any?,
                    target: com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable>,
                    isFirstResource: Boolean
                ): Boolean {
                    Log.e("ImageLoadTest", "❌ 圖片載入失敗: $testUrl")
                    e?.logRootCauses("ImageLoadTest")
                    return false
                }
                
                override fun onResourceReady(
                    resource: android.graphics.drawable.Drawable,
                    model: Any,
                    target: com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable>,
                    dataSource: com.bumptech.glide.load.DataSource,
                    isFirstResource: Boolean
                ): Boolean {
                    Log.d("ImageLoadTest", "✅ 圖片載入成功: $testUrl (來源: $dataSource)")
                    return false
                }
            })
            .into(imageView)
    }
    
    fun testMultipleImages(context: Context) {
        val testUrls = listOf(
            "https://upload.wikimedia.org/wikipedia/commons/thumb/5/5f/Tsinghua_University_Gate.jpg/800px-Tsinghua_University_Gate.jpg",
            "https://upload.wikimedia.org/wikipedia/commons/thumb/4/4f/Peking_University_Gate.jpg/800px-Peking_University_Gate.jpg",
            "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1a/Hong_Kong_University_Main_Building.jpg/800px-Hong_Kong_University_Main_Building.jpg"
        )
        
        Log.d("ImageLoadTest", "開始測試多個圖片載入...")
        
        testUrls.forEachIndexed { index, url ->
            Log.d("ImageLoadTest", "測試圖片 ${index + 1}: $url")
            
            // 測試 URL 可訪問性
            try {
                val connection = java.net.URL(url).openConnection()
                connection.connectTimeout = 5000
                connection.readTimeout = 5000
                connection.connect()
                Log.d("ImageLoadTest", "✅ URL 可訪問: $url")
            } catch (e: Exception) {
                Log.e("ImageLoadTest", "❌ URL 不可訪問: $url - ${e.message}")
            }
        }
    }
}
