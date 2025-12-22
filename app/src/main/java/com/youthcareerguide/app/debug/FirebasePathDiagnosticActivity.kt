package com.youthcareerguide.app.debug

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Firebase 路徑診斷工具
 * 用於診斷 Firebase Firestore 的實際路徑結構
 */
class FirebasePathDiagnosticActivity : AppCompatActivity() {
    
    private lateinit var logTextView: TextView
    private lateinit var scrollView: ScrollView
    private lateinit var diagnoseButton: Button
    
    private val firestore = FirebaseFirestore.getInstance()
    private val logs = StringBuilder()
    
    companion object {
        private const val TAG = "FirebasePathDiagnostic"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_firebase_path_diagnostic)
        
        logTextView = findViewById(R.id.log_text_view)
        scrollView = findViewById(R.id.scroll_view)
        diagnoseButton = findViewById(R.id.btn_diagnose)
        
        diagnoseButton.setOnClickListener {
            runDiagnosis()
        }
    }
    
    private fun runDiagnosis() {
        logs.clear()
        addLog("=== 開始診斷 Firebase 路徑結構 ===\n")
        
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // 測試 1: 檢查 /uni/ 集合
                addLog("📋 測試 1: 檢查 /uni/ 集合")
                test1CheckUniCollection()
                
                // 測試 2: 檢查 /uni/uni/ 文檔
                addLog("\n📋 測試 2: 檢查 /uni/uni/ 文檔")
                test2CheckUniDocument()
                
                // 測試 3: 嘗試不同的子集合名稱
                addLog("\n📋 測試 3: 嘗試不同的子集合名稱")
                test3CheckSubcollections()
                
                // 測試 4: 嘗試直接訪問已知大學
                addLog("\n📋 測試 4: 嘗試直接訪問已知大學")
                test4CheckKnownUniversities()
                
                addLog("\n=== 診斷完成 ===")
                addLog("\n💡 建議：根據上述結果修改應用程式的路徑配置")
                
            } catch (e: Exception) {
                addLog("\n❌ 診斷過程發生錯誤: ${e.message}")
                Log.e(TAG, "診斷錯誤", e)
            }
        }
    }
    
    private suspend fun test1CheckUniCollection() = withContext(Dispatchers.IO) {
        try {
            val snapshot = firestore.collection("uni")
                .limit(10)
                .get()
                .await()
            
            withContext(Dispatchers.Main) {
                addLog("  結果: ${snapshot.size()} 個文檔")
                if (snapshot.isEmpty) {
                    addLog("  ⚠️ 集合為空")
                } else {
                    addLog("  文檔列表:")
                    snapshot.documents.forEach {
                        addLog("    - ${it.id}")
                    }
                }
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                addLog("  ❌ 錯誤: ${e.message}")
            }
        }
    }
    
    private suspend fun test2CheckUniDocument() = withContext(Dispatchers.IO) {
        try {
            val doc = firestore.collection("uni")
                .document("uni")
                .get()
                .await()
            
            withContext(Dispatchers.Main) {
                addLog("  文檔存在: ${doc.exists()}")
                if (doc.exists()) {
                    val data = doc.data
                    if (data != null && data.isNotEmpty()) {
                        addLog("  文檔包含數據:")
                        data.keys.take(10).forEach { key ->
                            addLog("    - $key: ${data[key]}")
                        }
                    } else {
                        addLog("  ⚠️ 文檔存在但無數據（可能只是作為父節點）")
                    }
                }
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                addLog("  ❌ 錯誤: ${e.message}")
            }
        }
    }
    
    private suspend fun test3CheckSubcollections() = withContext(Dispatchers.IO) {
        val testNames = listOf(
            "uni",
            "所有大學",
            "universities",
            "上海交通大學",
            "中國海洋大學",
            "中國科學院大學"
        )
        
        for (name in testNames) {
            try {
                val snapshot = firestore.collection("uni")
                    .document("uni")
                    .collection(name)
                    .limit(3)
                    .get()
                    .await()
                
                withContext(Dispatchers.Main) {
                    if (!snapshot.isEmpty) {
                        addLog("  ✅ 找到子集合: '$name' (${snapshot.size()} 個文檔)")
                        snapshot.documents.forEach {
                            addLog("      - ${it.id}")
                            // 顯示部分數據
                            val data = it.data
                            if (data != null) {
                                val keys = data.keys.take(3).joinToString(", ")
                                addLog("        欄位: $keys")
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                // 忽略錯誤，繼續測試下一個
            }
        }
    }
    
    private suspend fun test4CheckKnownUniversities() = withContext(Dispatchers.IO) {
        val universityNames = listOf("上海交通大學", "中國海洋大學", "中國科學院大學")
        
        for (uniName in universityNames) {
            // 嘗試不同的路徑
            val paths = listOf(
                Pair("universities/$uniName", "在 universities 集合下"),
                Pair("uni/$uniName", "直接在 uni 集合下（舊路徑）"),
                Pair("uni/uni/$uniName", "在 uni/uni 文檔的子集合 $uniName 下（舊路徑）")
            )
            
            for ((path, description) in paths) {
                try {
                    val parts = path.split("/")
                    val doc = when (parts.size) {
                        2 -> firestore.collection(parts[0]).document(parts[1])
                        3 -> {
                            // 這是子集合中的文檔
                            firestore.collection(parts[0])
                                .document(parts[1])
                                .collection(parts[2])
                                .limit(1)
                                .get()
                                .await()
                            null
                        }
                        4 -> {
                            firestore.collection(parts[0])
                                .document(parts[1])
                                .collection(parts[2])
                                .document(parts[3])
                        }
                        else -> null
                    }
                    
                    if (doc != null) {
                        val result = doc.get().await()
                        if (result.exists()) {
                            withContext(Dispatchers.Main) {
                                addLog("  ✅ 找到: $uniName")
                                addLog("      路徑: $path")
                                addLog("      說明: $description")
                                val data = result.data
                                if (data != null) {
                                    val keys = data.keys.take(5).joinToString(", ")
                                    addLog("      欄位: $keys")
                                }
                            }
                            return@withContext  // 找到就停止
                        }
                    }
                } catch (e: Exception) {
                    // 忽略錯誤，繼續測試
                }
            }
        }
    }
    
    private fun addLog(message: String) {
        logs.append(message).append("\n")
        logTextView.text = logs.toString()
        Log.d(TAG, message)
        
        // 自動滾動到底部
        scrollView.post {
            scrollView.fullScroll(ScrollView.FOCUS_DOWN)
        }
    }
}

