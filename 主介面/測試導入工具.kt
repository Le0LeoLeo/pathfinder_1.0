package com.youthcareerguide.examples

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.core.data.firebase.FirebaseUniversityRepository
import com.youthcareerguide.core.data.importer.BatchUniversityImporter
import kotlinx.coroutines.launch

/**
 * 測試批次導入工具
 * 
 * 這個示例展示如何使用 BatchUniversityImporter 導入大學資料
 */
class TestImportActivity : AppCompatActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 測試導入
        testImport()
    }
    
    private fun testImport() {
        lifecycleScope.launch {
            // 1. 創建導入器
            val repository = FirebaseUniversityRepository()
            val importer = BatchUniversityImporter(repository)
            
            // 2. 準備測試資料（從範本檔案讀取）
            val testData = """
[
  {
    "name": "國立臺灣大學",
    "englishName": "National Taiwan University",
    "location": "台北市",
    "type": "國立",
    "website": "https://www.ntu.edu.tw",
    "ranking": {
      "qs": 68,
      "the": 187,
      "arwu": 201,
      "taiwan": 1
    },
    "description": "國立臺灣大學是台灣第一所現代綜合大學，前身為日治時期的臺北帝國大學。",
    "features": ["研究型", "綜合大學", "頂尖大學"],
    "establishedYear": 1928
  },
  {
    "name": "國立清華大學",
    "englishName": "National Tsing Hua University",
    "location": "新竹市",
    "type": "國立",
    "website": "https://www.nthu.edu.tw",
    "ranking": {
      "qs": 151,
      "the": 301,
      "arwu": 401,
      "taiwan": 2
    },
    "description": "國立清華大學以理工科聞名，是台灣頂尖的研究型大學之一。",
    "features": ["研究型", "理工見長", "頂尖大學"],
    "establishedYear": 1911
  },
  {
    "name": "國立成功大學",
    "englishName": "National Cheng Kung University",
    "location": "台南市",
    "type": "國立",
    "website": "https://www.ncku.edu.tw",
    "ranking": {
      "qs": 234,
      "the": 401,
      "arwu": 501,
      "taiwan": 3
    },
    "description": "國立成功大學是台灣南部最頂尖的綜合大學，工程、醫學等領域表現優異。",
    "features": ["研究型", "綜合大學", "工程強校"],
    "establishedYear": 1931
  }
]
            """.trimIndent()
            
            // 3. 執行導入
            println("========================================")
            println("🧪 開始測試導入工具")
            println("========================================")
            
            val result = importer.importFromJson(
                jsonArray = testData,
                overwriteExisting = false,
                listener = object : BatchUniversityImporter.ProgressListener {
                    override fun onStart(totalCount: Int) {
                        println("📥 開始導入 $totalCount 所大學")
                    }
                    
                    override fun onProgress(current: Int, total: Int, universityName: String) {
                        println("[$current/$total] 正在處理: $universityName")
                    }
                    
                    override fun onItemSuccess(universityName: String) {
                        println("   ✅ $universityName 導入成功")
                    }
                    
                    override fun onItemFailure(universityName: String, reason: String) {
                        println("   ❌ $universityName 導入失敗: $reason")
                    }
                    
                    override fun onItemSkipped(universityName: String, reason: String) {
                        println("   ⏭️  $universityName 已跳過: $reason")
                    }
                    
                    override fun onComplete(result: BatchUniversityImporter.ImportResult) {
                        println("")
                        println("========================================")
                        println("🎉 導入完成！")
                        println("========================================")
                        println("總計: ${result.totalCount} 所")
                        println("成功: ${result.successCount} 所")
                        println("失敗: ${result.failureCount} 所")
                        println("跳過: ${result.skippedCount} 所")
                        println("耗時: ${result.duration / 1000.0} 秒")
                        println("========================================")
                    }
                }
            )
            
            // 4. 處理結果
            if (result.isSuccess) {
                val importResult = result.getOrNull()!!
                
                if (importResult.failedItems.isNotEmpty()) {
                    println("")
                    println("❌ 失敗項目:")
                    importResult.failedItems.forEach { item ->
                        println("   - ${item.name}: ${item.reason}")
                    }
                    
                    // 詢問是否重試
                    println("")
                    println("💡 提示: 可以使用 retryFailedItems() 重試失敗項目")
                }
                
                // 5. 驗證導入結果
                println("")
                println("🔍 驗證導入結果...")
                
                val universityNames = listOf(
                    "國立臺灣大學",
                    "國立清華大學",
                    "國立成功大學"
                )
                
                val verifyResult = importer.verifyImportedData(universityNames)
                
                if (verifyResult.isSuccess) {
                    val verificationResults = verifyResult.getOrNull()!!
                    
                    println("驗證結果:")
                    verificationResults.forEach { (name, exists) ->
                        if (exists) {
                            println("   ✅ $name - 資料存在")
                        } else {
                            println("   ❌ $name - 資料不存在")
                        }
                    }
                    
                    val successCount = verificationResults.values.count { it }
                    println("")
                    println("📊 驗證統計: $successCount/${universityNames.size} 所資料正確")
                }
                
            } else {
                println("❌ 導入失敗: ${result.exceptionOrNull()?.message}")
            }
            
            println("")
            println("========================================")
            println("✅ 測試完成")
            println("========================================")
        }
    }
}

/**
 * 測試 CSV 導入
 */
fun testCsvImport() {
    // 準備 CSV 資料
    val csvData = """
name,englishName,location,type,website,qs,the,arwu,taiwan,description
國立臺灣大學,National Taiwan University,台北市,國立,https://www.ntu.edu.tw,68,187,201,1,國立臺灣大學是台灣第一所現代綜合大學
國立清華大學,National Tsing Hua University,新竹市,國立,https://www.nthu.edu.tw,151,301,401,2,國立清華大學以理工科聞名
國立成功大學,National Cheng Kung University,台南市,國立,https://www.ncku.edu.tw,234,401,501,3,國立成功大學是台灣南部最頂尖的綜合大學
    """.trimIndent()
    
    // TODO: 實現 CSV 導入測試
}

/**
 * 測試重試失敗項目
 */
fun testRetryFailedItems() {
    // TODO: 實現重試測試
}

