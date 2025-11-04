package com.youthcareerguide.app

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.youthcareerguide.core.ui.theme.YouthCareerGuideTheme
import com.youthcareerguide.feature.assessment.ui.MBTIAssessmentScreen
import com.youthcareerguide.feature.assessment.ui.AssessmentResultScreen
import com.youthcareerguide.feature.assessment.data.MBTIResult
import com.youthcareerguide.feature.assessment.data.AssessmentResult
import com.youthcareerguide.feature.assessment.viewmodel.AssessmentResultViewModel
import com.youthcareerguide.feature.assessment.viewmodel.ResultUiState

/**
 * MBTI 性格測評 Activity
 * 提供完整的 40 題 MBTI 測試，測試完成後顯示 AI 分析結果
 */
class MBTIActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 強制設置為直屏模式
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        
        enableEdgeToEdge()
        
        setContent {
            YouthCareerGuideTheme {
                // 控制顯示測評或結果畫面
                var showResult by remember { mutableStateOf(false) }
                var mbtiResult by remember { mutableStateOf<MBTIResult?>(null) }
                
                if (!showResult) {
                    // 顯示測評畫面
                    MBTIAssessmentScreen(
                        onComplete = { scores ->
                            // 計算 MBTI 類型
                            val result = calculateMBTIResult(scores)
                            mbtiResult = result
                            
                            // 保存結果
                            saveMBTIResult(result)
                            
                            // 切換到結果畫面
                            showResult = true
                        },
                        onBack = {
                            // 返回主介面
                            finish()
                        }
                    )
                } else {
                    // 顯示結果畫面（帶 AI 分析）
                    mbtiResult?.let { result ->
                        AssessmentResultScreenContainer(
                            mbtiResult = result,
                            onBackToHome = { finish() }
                        )
                    }
                }
            }
        }
    }
    
    /**
     * 計算 MBTI 結果
     */
    private fun calculateMBTIResult(scores: Map<String, Int>): MBTIResult {
        val eScore = scores["E"] ?: 0
        val iScore = scores["I"] ?: 0
        val sScore = scores["S"] ?: 0
        val nScore = scores["N"] ?: 0
        val tScore = scores["T"] ?: 0
        val fScore = scores["F"] ?: 0
        val jScore = scores["J"] ?: 0
        val pScore = scores["P"] ?: 0
        
        // 計算百分比 (0-100)
        val totalEI = (eScore + iScore).coerceAtLeast(1)
        val totalSN = (sScore + nScore).coerceAtLeast(1)
        val totalTF = (tScore + fScore).coerceAtLeast(1)
        val totalJP = (jScore + pScore).coerceAtLeast(1)
        
        val ePercent = (eScore * 100) / totalEI
        val iPercent = (iScore * 100) / totalEI
        val sPercent = (sScore * 100) / totalSN
        val nPercent = (nScore * 100) / totalSN
        val tPercent = (tScore * 100) / totalTF
        val fPercent = (fScore * 100) / totalTF
        val jPercent = (jScore * 100) / totalJP
        val pPercent = (pScore * 100) / totalJP
        
        // 確定 MBTI 類型
        val dimension1 = if (eScore > iScore) "E" else "I"
        val dimension2 = if (sScore > nScore) "S" else "N"
        val dimension3 = if (tScore > fScore) "T" else "F"
        val dimension4 = if (jScore > pScore) "J" else "P"
        
        val mbtiType = "$dimension1$dimension2$dimension3$dimension4"
        
        return MBTIResult(
            type = mbtiType,
            eScore = ePercent,
            iScore = iPercent,
            sScore = sPercent,
            nScore = nPercent,
            tScore = tPercent,
            fScore = fPercent,
            jScore = jPercent,
            pScore = pPercent
        )
    }
    
    /**
     * 保存 MBTI 結果到 SharedPreferences
     */
    private fun saveMBTIResult(result: MBTIResult) {
        val prefs = getSharedPreferences("mbti_results", MODE_PRIVATE)
        val success = prefs.edit().apply {
            putString("mbti_type", result.type)
            putInt("e_score", result.eScore)
            putInt("i_score", result.iScore)
            putInt("s_score", result.sScore)
            putInt("n_score", result.nScore)
            putInt("t_score", result.tScore)
            putInt("f_score", result.fScore)
            putInt("j_score", result.jScore)
            putInt("p_score", result.pScore)
            putLong("test_date", System.currentTimeMillis())
        }.commit()  // ✅ 使用 commit() 同步保存，確保數據立即寫入
        
        // ✅ 添加日志輸出，方便調試
        if (success) {
            android.util.Log.d("MBTIActivity", "✅ 保存 MBTI 結果成功: ${result.type}")
            android.util.Log.d("MBTIActivity", "   E/I: ${result.eScore}/${result.iScore}")
            android.util.Log.d("MBTIActivity", "   S/N: ${result.sScore}/${result.nScore}")
            android.util.Log.d("MBTIActivity", "   T/F: ${result.tScore}/${result.fScore}")
            android.util.Log.d("MBTIActivity", "   J/P: ${result.jScore}/${result.pScore}")
        } else {
            android.util.Log.e("MBTIActivity", "❌ 保存 MBTI 結果失敗")
        }
    }
}

/**
 * 結果畫面容器
 * 整合 ViewModel 和 UI
 */
@Composable
fun AssessmentResultScreenContainer(
    mbtiResult: MBTIResult,
    onBackToHome: () -> Unit
) {
    val viewModel: AssessmentResultViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    
    // 創建 AssessmentResult（用於 AI 分析）
    val assessmentResult = remember {
        AssessmentResult(
            userId = "user_default", // TODO: 從用戶系統獲取真實 userId
            mbtiType = mbtiResult.type,
            mbtiCompleted = true,
            mbtiCompletedAt = System.currentTimeMillis()
        )
    }
    
    // 初次進入時自動開始 AI 分析
    LaunchedEffect(Unit) {
        viewModel.generateMBTIAnalysis(mbtiResult, assessmentResult)
    }
    
    // 根據狀態顯示不同的 UI
    when (val state = uiState) {
        is ResultUiState.Initial -> {
            // 初始狀態
            AssessmentResultScreen(
                mbtiResult = mbtiResult,
                analysisResult = null,
                isAnalyzing = false,
                onBackToHome = onBackToHome
            )
        }
        
        is ResultUiState.Loading -> {
            // 載入中（通常很快就會進入 Analyzing 狀態）
            AssessmentResultScreen(
                mbtiResult = mbtiResult,
                analysisResult = null,
                isAnalyzing = true,
                onBackToHome = onBackToHome
            )
        }
        
        is ResultUiState.Analyzing -> {
            // AI 分析中
            AssessmentResultScreen(
                mbtiResult = mbtiResult,
                analysisResult = null,
                isAnalyzing = true,
                onBackToHome = onBackToHome
            )
        }
        
        is ResultUiState.Success -> {
            // 分析成功，顯示完整結果
            AssessmentResultScreen(
                mbtiResult = state.mbtiResult,
                analysisResult = state.analysisResult,
                isAnalyzing = false,
                onShareResult = {
                    // TODO: 實現分享功能
                    Toast.makeText(
                        context,
                        "分享功能開發中",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onBackToHome = onBackToHome
            )
        }
        
        is ResultUiState.Error -> {
            // 分析失敗，顯示錯誤並提供重試
            AssessmentResultScreen(
                mbtiResult = mbtiResult,
                analysisResult = null,
                isAnalyzing = false,
                onRetryAnalysis = {
                    viewModel.retryAnalysis(mbtiResult, assessmentResult)
                },
                onBackToHome = onBackToHome
            )
        }
    }
}

