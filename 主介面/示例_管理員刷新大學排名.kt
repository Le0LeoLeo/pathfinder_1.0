/**
 * 大學排名刷新功能使用示例
 * 
 * 本示例展示如何使用 AdminUniversityRankingTool 刷新大學排名
 * 
 * 使用方法：
 * 1. 確保已配置 qianfan_api_key
 * 2. 在 Activity 中集成此代碼
 * 3. 運行並觀察日誌
 * 
 * @since 2025-10-26
 */

package com.youthcareerguide.app.example

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.app.R
import com.youthcareerguide.app.utils.AdminUniversityRankingTool
import com.youthcareerguide.app.utils.AdminUniversityRankingTool.RefreshState
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * 管理員排名刷新界面示例
 */
@AndroidEntryPoint
class AdminRankingRefreshActivity : AppCompatActivity() {
    
    // 使用 Hilt 注入 ViewModel
    private val rankingTool: AdminUniversityRankingTool by viewModels()
    
    // UI 元件
    private lateinit var statusText: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var editTextUniversity: EditText
    private lateinit var btnRefreshSingle: Button
    private lateinit var btnRefreshTop: Button
    private lateinit var btnRefreshAll: Button
    private lateinit var btnViewResults: Button
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_ranking_refresh)
        
        // 初始化 UI
        initViews()
        
        // 觀察刷新狀態
        observeRefreshState()
        
        // 設置按鈕事件
        setupButtons()
    }
    
    /**
     * 初始化 UI 元件
     */
    private fun initViews() {
        statusText = findViewById(R.id.statusText)
        progressBar = findViewById(R.id.progressBar)
        editTextUniversity = findViewById(R.id.editTextUniversity)
        btnRefreshSingle = findViewById(R.id.btnRefreshSingle)
        btnRefreshTop = findViewById(R.id.btnRefreshTop)
        btnRefreshAll = findViewById(R.id.btnRefreshAll)
        btnViewResults = findViewById(R.id.btnViewResults)
    }
    
    /**
     * 觀察刷新狀態變化
     */
    private fun observeRefreshState() {
        lifecycleScope.launch {
            rankingTool.refreshState.collect { state ->
                when (state) {
                    is RefreshState.Idle -> {
                        // 空閒狀態
                        statusText.text = "準備就緒"
                        progressBar.progress = 0
                        enableButtons(true)
                    }
                    
                    is RefreshState.Loading -> {
                        // 正在刷新
                        val progress = "${state.current}/${state.total}"
                        statusText.text = "正在刷新 ($progress)\n${state.currentUniversity}"
                        progressBar.progress = (state.current * 100 / state.total)
                        enableButtons(false)
                    }
                    
                    is RefreshState.Success -> {
                        // 刷新完成
                        val message = "✅ 刷新完成\n" +
                                     "成功: ${state.successCount}\n" +
                                     "失敗: ${state.failCount}"
                        statusText.text = message
                        progressBar.progress = 100
                        enableButtons(true)
                        
                        Toast.makeText(this@AdminRankingRefreshActivity, message, Toast.LENGTH_LONG).show()
                        
                        // 自動顯示詳細結果
                        if (state.failCount > 0) {
                            showResultsDialog()
                        }
                    }
                    
                    is RefreshState.Error -> {
                        // 刷新失敗
                        statusText.text = "❌ 錯誤: ${state.message}"
                        progressBar.progress = 0
                        enableButtons(true)
                        
                        Toast.makeText(this@AdminRankingRefreshActivity, state.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }
    
    /**
     * 設置按鈕事件
     */
    private fun setupButtons() {
        // ========== 刷新單個大學 ==========
        btnRefreshSingle.setOnClickListener {
            val universityName = editTextUniversity.text.toString().trim()
            
            if (universityName.isEmpty()) {
                Toast.makeText(this, "請輸入大學名稱", Toast.LENGTH_SHORT).show()
                editTextUniversity.requestFocus()
                return@setOnClickListener
            }
            
            // 確認對話框
            AlertDialog.Builder(this)
                .setTitle("確認刷新")
                .setMessage("將刷新「$universityName」的排名數據。\n\n是否繼續？")
                .setPositiveButton("確認") { _, _ ->
                    rankingTool.refreshSingleUniversity(universityName)
                }
                .setNegativeButton("取消", null)
                .show()
        }
        
        // ========== 刷新台灣頂尖大學 ==========
        btnRefreshTop.setOnClickListener {
            val count = AdminUniversityRankingTool.TOP_TAIWAN_UNIVERSITIES.size
            val estimatedTime = count * 2.5 / 60  // 估計時間（分鐘）
            
            AlertDialog.Builder(this)
                .setTitle("確認刷新")
                .setMessage(
                    "將刷新台灣頂尖大學（前 $count 名）：\n\n" +
                    AdminUniversityRankingTool.TOP_TAIWAN_UNIVERSITIES.joinToString("\n") { "• $it" } +
                    "\n\n預計耗時：約 ${String.format("%.1f", estimatedTime)} 分鐘\n\n是否繼續？"
                )
                .setPositiveButton("確認") { _, _ ->
                    rankingTool.refreshTopUniversities()
                }
                .setNegativeButton("取消", null)
                .show()
        }
        
        // ========== 刷新所有台灣公立大學 ==========
        btnRefreshAll.setOnClickListener {
            val count = AdminUniversityRankingTool.ALL_TAIWAN_PUBLIC_UNIVERSITIES.size
            val estimatedTime = count * 2.5 / 60  // 估計時間（分鐘）
            
            AlertDialog.Builder(this)
                .setTitle("⚠️ 重要提示")
                .setMessage(
                    "將刷新所有台灣公立大學（共 $count 所）。\n\n" +
                    "⏱️ 預計耗時：約 ${String.format("%.1f", estimatedTime)} 分鐘\n" +
                    "📱 請保持應用在前台運行\n" +
                    "🌐 確保網絡連接穩定\n\n" +
                    "是否繼續？"
                )
                .setPositiveButton("確認") { _, _ ->
                    rankingTool.refreshAllTaiwanUniversities()
                    
                    Toast.makeText(
                        this,
                        "已開始刷新，請勿關閉應用",
                        Toast.LENGTH_LONG
                    ).show()
                }
                .setNegativeButton("取消", null)
                .show()
        }
        
        // ========== 查看詳細結果 ==========
        btnViewResults.setOnClickListener {
            showResultsDialog()
        }
    }
    
    /**
     * 顯示詳細結果對話框
     */
    private fun showResultsDialog() {
        val summary = rankingTool.getLastResultSummary()
        
        if (summary != null) {
            AlertDialog.Builder(this)
                .setTitle("刷新結果")
                .setMessage(summary)
                .setPositiveButton("確定", null)
                .setNeutralButton("複製") { _, _ ->
                    // 複製到剪貼板
                    val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    val clip = android.content.ClipData.newPlainText("刷新結果", summary)
                    clipboard.setPrimaryClip(clip)
                    Toast.makeText(this, "已複製到剪貼板", Toast.LENGTH_SHORT).show()
                }
                .show()
        } else {
            Toast.makeText(this, "尚無刷新結果", Toast.LENGTH_SHORT).show()
        }
    }
    
    /**
     * 啟用/禁用按鈕
     */
    private fun enableButtons(enabled: Boolean) {
        btnRefreshSingle.isEnabled = enabled
        btnRefreshTop.isEnabled = enabled
        btnRefreshAll.isEnabled = enabled
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // 重置狀態
        rankingTool.resetState()
    }
}

// ==================== 快速使用示例 ====================

/**
 * 示例 1：最簡單的使用方式
 */
fun example1_SimplestUsage(rankingTool: AdminUniversityRankingTool) {
    // 只需一行代碼！
    rankingTool.refreshSingleUniversity("國立台灣大學")
}

/**
 * 示例 2：刷新多個大學
 */
fun example2_RefreshMultiple(rankingTool: AdminUniversityRankingTool) {
    val universities = listOf(
        "國立台灣大學",
        "國立清華大學",
        "國立陽明交通大學"
    )
    
    rankingTool.refreshMultipleUniversities(universities)
}

/**
 * 示例 3：使用預設列表
 */
fun example3_UsePresetLists(rankingTool: AdminUniversityRankingTool) {
    // 刷新頂尖大學
    rankingTool.refreshTopUniversities()
    
    // 或刷新所有公立大學
    // rankingTool.refreshAllTaiwanUniversities()
}

/**
 * 示例 4：直接使用服務類（更底層）
 */
suspend fun example4_DirectServiceUsage(
    context: android.content.Context,
    firestore: com.google.firebase.firestore.FirebaseFirestore
) {
    val service = com.youthcareerguide.core.data.service.UniversityRankingRefreshService(
        context,
        firestore
    )
    
    // 刷新單個大學
    val result = service.refreshSingleUniversity("國立台灣大學")
    
    if (result.success) {
        println("✅ 刷新成功")
        println("QS: ${result.rankingData?.qs}")
        println("THE: ${result.rankingData?.the}")
        println("ARWU: ${result.rankingData?.arwu}")
        println("台灣: ${result.rankingData?.taiwan}")
    } else {
        println("❌ 刷新失敗: ${result.errorMessage}")
    }
}

