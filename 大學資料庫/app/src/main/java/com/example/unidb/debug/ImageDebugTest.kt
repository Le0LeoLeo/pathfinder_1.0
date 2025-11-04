package com.example.unidb.debug

import android.content.Context
import android.util.Log
import com.example.unidb.data.AppDatabase
import com.example.unidb.data.University
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object ImageDebugTest {
    fun checkImageData(context: Context) {
        val db = AppDatabase.getInstance(context)
        val dao = db.universityDao()
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val universities = dao.getAllUniversities()
                Log.d("ImageDebug", "=== 圖片數據檢查 ===")
                Log.d("ImageDebug", "總共 ${universities.size} 所大學")
                
                var hasImageCount = 0
                var noImageCount = 0
                
                universities.forEachIndexed { index: Int, university: University ->
                    val hasImage = !university.imageUrl.isNullOrEmpty()
                    val imageStatus = if (hasImage) "有圖片" else "無圖片"
                    
                    Log.d("ImageDebug", "${index + 1}. ${university.name} - $imageStatus")
                    
                    if (hasImage) {
                        hasImageCount++
                        Log.d("ImageDebug", "   圖片URL: ${university.imageUrl}")
                        Log.d("ImageDebug", "   圖片描述: ${university.imageDescription}")
                    } else {
                        noImageCount++
                    }
                }
                
                Log.d("ImageDebug", "=== 統計結果 ===")
                Log.d("ImageDebug", "有圖片: $hasImageCount 所")
                Log.d("ImageDebug", "無圖片: $noImageCount 所")
                
            } catch (e: Exception) {
                Log.e("ImageDebug", "檢查圖片數據時發生錯誤", e)
            }
        }
    }
}
