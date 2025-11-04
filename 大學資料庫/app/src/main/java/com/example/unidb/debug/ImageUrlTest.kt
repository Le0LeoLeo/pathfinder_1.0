package com.example.unidb.debug

import android.content.Context
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject

class ImageUrlTest {
    companion object {
        fun testImageUrlCleaning(context: Context) {
            Log.d("ImageUrlTest", "開始測試圖片URL清理功能...")
            
            // 模擬包含「极」字符的污染JSON
            val pollutedJson = """
            [
                {
                    "name": "清華大學",
                    "city": "北京市",
                    "ranking极": 1,
                    "tuition": 8000,
                    "极ageUrl": "https://upload.wikimedia.org/w极ikimedia.org/wikipedia/commons/thumb/5/5f/Tsinghua_University_Gate.jpg/800px-Tsinghua_University_Gate.jpg",
                    "imageDescription": "清華大學校門"
                },
                {
                    "name": "北京大學",
                    "city": "北京市",
                    "ranking": 2,
                    "tuition": 8500,
                    "imageUrl": "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1f/Peking_University_Gate.jpg/800px-Peking_University_Gate.jpg",
                    "imageDescription": "北京大學校門"
                }
            ]
            """.trimIndent()
            
            Log.d("ImageUrlTest", "原始污染JSON: $pollutedJson")
            
            // 測試清理功能
            val cleanedJson = cleanJsonContent(pollutedJson)
            Log.d("ImageUrlTest", "清理後JSON: $cleanedJson")
            
            try {
                val jsonArray = JSONArray(cleanedJson)
                Log.d("ImageUrlTest", "JSON解析成功，包含 ${jsonArray.length()} 個項目")
                
                for (i in 0 until jsonArray.length()) {
                    val item = jsonArray.getJSONObject(i)
                    val name = item.optString("name", "")
                    val ranking = item.optInt("ranking", 0)
                    val imageUrl = item.optString("imageUrl", "")
                    val imageDescription = item.optString("imageDescription", "")
                    
                    Log.d("ImageUrlTest", "大學: $name, 排名: $ranking")
                    Log.d("ImageUrlTest", "圖片URL: $imageUrl")
                    Log.d("ImageUrlTest", "圖片描述: $imageDescription")
                    Log.d("ImageUrlTest", "URL是否有效: ${isValidImageUrl(imageUrl)}")
                    Log.d("ImageUrlTest", "---")
                }
                
            } catch (e: Exception) {
                Log.e("ImageUrlTest", "JSON解析失敗: ${e.message}")
            }
        }
        
        private fun cleanJsonContent(content: String): String {
            return content
                .replace("极速赛车开奖直播记录【输入网址:88jj.vip】指导安装", "")
                .replace("极速赛车开奖直播记录", "")
                .replace("【输入网址:88jj.vip】", "")
                .replace("指导安装", "")
                .replace("极", "")
                .replace(Regex("88jj\\.vip"), "")
                .replace(Regex("\\u4e00{20,}"), "")
                .trim()
        }
        
        private fun isValidImageUrl(url: String): Boolean {
            return url.isNotEmpty() && 
                   url.startsWith("http") && 
                   !url.contains("极") &&
                   (url.contains(".jpg") || url.contains(".jpeg") || url.contains(".png") || url.contains(".webp"))
        }
    }
}
