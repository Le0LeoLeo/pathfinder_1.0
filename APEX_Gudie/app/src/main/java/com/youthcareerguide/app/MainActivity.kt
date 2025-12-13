package com.youthcareerguide.app

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.youthcareerguide.core.ui.theme.YouthCareerGuideTheme
import com.youthcareerguide.core.ui.components.ModernIOSNavigationBar
import com.youthcareerguide.core.ui.components.localizedNavigationItems
import com.youthcareerguide.feature.home.HomeScreen
import com.youthcareerguide.feature.auth.RegisterScreen
import com.youthcareerguide.feature.settings.EditProfileScreen
import com.youthcareerguide.feature.university.UniversityScreen
import com.youthcareerguide.app.interview.InterviewScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.pager.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.database.DatabaseInitializer
import com.youthcareerguide.core.data.repository.UserRepository
import com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.session.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope
import android.util.Log
import android.content.Intent
import android.net.Uri
import com.youthcareerguide.app.service.HomeDataService
import com.youthcareerguide.feature.home.ActivityData
import dagger.hilt.android.AndroidEntryPoint
import com.youthcareerguide.scripts.ImportBatch1
import com.youthcareerguide.scripts.ImportBatch2
import com.youthcareerguide.scripts.ImportBatch3
import com.youthcareerguide.scripts.ImportBatch4
import com.youthcareerguide.scripts.ImportBatch5
import com.youthcareerguide.scripts.ImportBatch6
import com.youthcareerguide.scripts.ImportBatch7
import com.youthcareerguide.scripts.ImportBatch8
import com.youthcareerguide.scripts.ImportBatch9
import com.youthcareerguide.scripts.ImportBatch10
import com.youthcareerguide.scripts.ImportBatch11
import android.widget.Toast

/**
 * 主活動
 * 應用程式的入口點，整合所有功能模組
 */
@AndroidEntryPoint
class MainActivity : BaseComponentActivity() {

    private var userRepository: UserRepository? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 強制設置為直屏模式
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        // ✅ 性能優化：立即顯示 UI（使用 Application Context 避免記憶體洩漏）
        enableEdgeToEdge()
        setContent {
            YouthCareerGuideTheme {
                // 如果 Repository 尚未初始化，顯示加載畫面
                if (userRepository == null) {
                    LoadingScreen()
                } else {
                    MainApp(
                        userRepository = userRepository!!,
                        onEditProfile = {
                            val intent = Intent(this@MainActivity, RegisterActivity::class.java)
                            startActivity(intent)
                        }
                    )
                }
            }
        }

        // ✅ 性能優化：在背景線程初始化資料庫和 Repository
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                Log.d("MainActivity", "🚀 開始在背景線程初始化資料庫...")
                
                // 初始化數據庫和Repository（在 IO 線程執行）
                val database = AppDatabase.getDatabase(this@MainActivity.applicationContext)
                val repository = UserRepositoryImpl(database.userDao())
                
                // ✅ 切換回主線程更新 UI
                withContext(Dispatchers.Main) {
                    userRepository = repository
                    Log.d("MainActivity", "✅ 資料庫初始化完成，更新 UI")
                    // UI 會自動重組（因為 userRepository 變化）
                }

                // 🔥 注入新聞提供者（使用緩存服務）
                com.youthcareerguide.feature.home.UniversityNewsLoader.newsProvider =
                    com.youthcareerguide.app.service.CachedNewsProvider()

                // 🚀 自動執行大學資料導入（順序執行批次 1-11）
                // 🔧 性能優化：使用 lifecycleScope 避免內存洩漏，確保 Activity 銷毀時自動取消
                val prefs = getSharedPreferences("import_status", MODE_PRIVATE)
            try {
                // 第 1 批 (排名 26-43，共 18 所)
                if (!prefs.getBoolean("batch1_imported", false)) {
                    android.util.Log.d("MainActivity", "========================================")
                    android.util.Log.d("MainActivity", "🚀 自動開始第 1 批大學資料導入")
                    android.util.Log.d("MainActivity", "========================================")

                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "🚀 開始導入第 1 批大學資料...", Toast.LENGTH_SHORT).show()
                    }

                    val importer1 = ImportBatch1()
                    val result1 = importer1.importBatch1()

                    // 標記為已導入
                    prefs.edit().putBoolean("batch1_imported", true).apply()

                    android.util.Log.d("MainActivity", "========================================")
                    android.util.Log.d("MainActivity", "🎉 第 1 批導入完成")
                    android.util.Log.d("MainActivity", "   成功: ${result1.successCount} 所")
                    android.util.Log.d("MainActivity", "   失敗: ${result1.failureCount} 所")
                    android.util.Log.d("MainActivity", "   跳過: ${result1.skippedCount} 所")
                    android.util.Log.d("MainActivity", "   總計: ${result1.totalCount} 所")
                    android.util.Log.d("MainActivity", "   耗時: ${result1.duration} 秒")
                    android.util.Log.d("MainActivity", "========================================")
                } else {
                    android.util.Log.d("MainActivity", "✅ 第 1 批已導入，跳過")
                }

                // 第 2 批 (排名 13-18，共 6 所)
                if (!prefs.getBoolean("batch2_imported", false)) {
                    android.util.Log.d("MainActivity", "========================================")
                    android.util.Log.d("MainActivity", "🚀 自動開始第 2 批大學資料導入")
                    android.util.Log.d("MainActivity", "========================================")

                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "🚀 開始導入第 2 批大學資料...", Toast.LENGTH_SHORT).show()
                    }

                    val importer2 = ImportBatch2()
                    val result2 = importer2.importBatch2()

                    // 標記為已導入
                    prefs.edit().putBoolean("batch2_imported", true).apply()

                    android.util.Log.d("MainActivity", "========================================")
                    android.util.Log.d("MainActivity", "🎉 第 2 批導入完成")
                    android.util.Log.d("MainActivity", "   成功: ${result2.successCount} 所")
                    android.util.Log.d("MainActivity", "   失敗: ${result2.failureCount} 所")
                    android.util.Log.d("MainActivity", "   跳過: ${result2.skippedCount} 所")
                    android.util.Log.d("MainActivity", "   總計: ${result2.totalCount} 所")
                    android.util.Log.d("MainActivity", "   耗時: ${result2.duration} 秒")
                    android.util.Log.d("MainActivity", "========================================")
                } else {
                    android.util.Log.d("MainActivity", "✅ 第 2 批已導入，跳過")
                }

                // 第 3 批 (排名 19-25，共 7 所)
                if (!prefs.getBoolean("batch3_imported", false)) {
                    android.util.Log.d("MainActivity", "========================================")
                    android.util.Log.d("MainActivity", "🚀 自動開始第 3 批大學資料導入")
                    android.util.Log.d("MainActivity", "========================================")

                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "🚀 開始導入第 3 批大學資料...", Toast.LENGTH_SHORT).show()
                    }

                    val importer3 = ImportBatch3()
                    val result3 = importer3.importBatch3()

                    // 標記為已導入
                    prefs.edit().putBoolean("batch3_imported", true).apply()

                    android.util.Log.d("MainActivity", "========================================")
                    android.util.Log.d("MainActivity", "🎉 第 3 批導入完成")
                    android.util.Log.d("MainActivity", "   成功: ${result3.successCount} 所")
                    android.util.Log.d("MainActivity", "   失敗: ${result3.failureCount} 所")
                    android.util.Log.d("MainActivity", "   跳過: ${result3.skippedCount} 所")
                    android.util.Log.d("MainActivity", "   總計: ${result3.totalCount} 所")
                    android.util.Log.d("MainActivity", "   耗時: ${result3.duration} 秒")
                    android.util.Log.d("MainActivity", "========================================")
                } else {
                    android.util.Log.d("MainActivity", "✅ 第 3 批已導入，跳過")
                }

                // 第 4 批 (台灣大學 + 中國大陸頂尖大學，共 35 所)
                if (!prefs.getBoolean("batch4_imported", false)) {
                    android.util.Log.d("MainActivity", "========================================")
                    android.util.Log.d("MainActivity", "🚀 自動開始第 4 批大學資料導入")
                    android.util.Log.d("MainActivity", "========================================")

                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "🚀 開始導入第 4 批大學資料...", Toast.LENGTH_SHORT).show()
                    }

                    val importer4 = ImportBatch4()
                    val result4 = importer4.importBatch4()

                    // 標記為已導入
                    prefs.edit().putBoolean("batch4_imported", true).apply()

                    android.util.Log.d("MainActivity", "========================================")
                    android.util.Log.d("MainActivity", "🎉 第 4 批導入完成")
                    android.util.Log.d("MainActivity", "   成功: ${result4.successCount} 所")
                    android.util.Log.d("MainActivity", "   失敗: ${result4.failureCount} 所")
                    android.util.Log.d("MainActivity", "   跳過: ${result4.skippedCount} 所")
                    android.util.Log.d("MainActivity", "   總計: ${result4.totalCount} 所")
                    android.util.Log.d("MainActivity", "   耗時: ${result4.duration} 秒")
                    android.util.Log.d("MainActivity", "========================================")
                } else {
                    android.util.Log.d("MainActivity", "✅ 第 4 批已導入，跳過")
                }

                // 第 5 批 (台灣大學，共 27 所)
                if (!prefs.getBoolean("batch5_imported", false)) {
                    android.util.Log.d("MainActivity", "========================================")
                    android.util.Log.d("MainActivity", "🚀 自動開始第 5 批大學資料導入")
                    android.util.Log.d("MainActivity", "========================================")

                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "🚀 開始導入第 5 批大學資料...", Toast.LENGTH_SHORT).show()
                    }

                    val importer5 = ImportBatch5()
                    val result5 = importer5.importBatch5()

                    // 標記為已導入
                    prefs.edit().putBoolean("batch5_imported", true).apply()

                    android.util.Log.d("MainActivity", "========================================")
                    android.util.Log.d("MainActivity", "🎉 第 5 批導入完成")
                    android.util.Log.d("MainActivity", "   成功: ${result5.successCount} 所")
                    android.util.Log.d("MainActivity", "   失敗: ${result5.failCount} 所")
                    android.util.Log.d("MainActivity", "   跳過: ${result5.skipCount} 所")
                    android.util.Log.d("MainActivity", "   總計: ${result5.successCount + result5.failCount + result5.skipCount} 所")
                    android.util.Log.d("MainActivity", "   耗時: ${result5.durationSeconds} 秒")
                    android.util.Log.d("MainActivity", "========================================")
                } else {
                    android.util.Log.d("MainActivity", "✅ 第 5 批已導入，跳過")
                }

                // 第 6 批 (香港、澳門、台灣頂尖大學，共 29 所)
                if (!prefs.getBoolean("batch6_imported", false)) {
                    android.util.Log.d("MainActivity", "========================================")
                    android.util.Log.d("MainActivity", "🚀 自動開始第 6 批大學資料導入")
                    android.util.Log.d("MainActivity", "========================================")

                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "🚀 開始導入第 6 批大學資料...", Toast.LENGTH_SHORT).show()
                    }

                    val importer6 = ImportBatch6()
                    val result6 = importer6.importBatch6()

                    // 標記為已導入
                    prefs.edit().putBoolean("batch6_imported", true).apply()

                    android.util.Log.d("MainActivity", "========================================")
                    android.util.Log.d("MainActivity", "🎉 第 6 批導入完成")
                    android.util.Log.d("MainActivity", "   成功: ${result6.successCount} 所")
                    android.util.Log.d("MainActivity", "   失敗: ${result6.failCount} 所")
                    android.util.Log.d("MainActivity", "   跳過: ${result6.skipCount} 所")
                    android.util.Log.d("MainActivity", "   總計: ${result6.successCount + result6.failCount + result6.skipCount} 所")
                    android.util.Log.d("MainActivity", "   耗時: ${result6.durationSeconds} 秒")
                    android.util.Log.d("MainActivity", "========================================")
                } else {
                    android.util.Log.d("MainActivity", "✅ 第 6 批已導入，跳過")
                }

                // 第 7 批 (中國大學 排名 115-143，共 29 所)
                if (!prefs.getBoolean("batch7_imported", false)) {
                    android.util.Log.d("MainActivity", "========================================")
                    android.util.Log.d("MainActivity", "🚀 自動開始第 7 批大學資料導入")
                    android.util.Log.d("MainActivity", "========================================")

                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "🚀 開始導入第 7 批大學資料...", Toast.LENGTH_SHORT).show()
                    }

                    val importer7 = ImportBatch7()
                    val result7 = importer7.importBatch7()

                    // 標記為已導入
                    prefs.edit().putBoolean("batch7_imported", true).apply()

                    android.util.Log.d("MainActivity", "========================================")
                    android.util.Log.d("MainActivity", "🎉 第 7 批導入完成")
                    android.util.Log.d("MainActivity", "   成功: ${result7.successCount} 所")
                    android.util.Log.d("MainActivity", "   失敗: ${result7.failureCount} 所")
                    android.util.Log.d("MainActivity", "   跳過: ${result7.skippedCount} 所")
                    android.util.Log.d("MainActivity", "   總計: ${result7.totalCount} 所")
                    android.util.Log.d("MainActivity", "   耗時: ${result7.durationMs / 1000.0} 秒")
                    android.util.Log.d("MainActivity", "========================================")

                } else {
                    android.util.Log.d("MainActivity", "✅ 第 7 批已導入，跳過")
                }

                // 第 8 批 (包含台灣大學及中國大學 排名 #3, 77-114，共 39 所)
                if (!prefs.getBoolean("batch8_imported", false)) {
                    android.util.Log.d("MainActivity", "========================================")
                    android.util.Log.d("MainActivity", "🚀 自動開始第 8 批大學資料導入")
                    android.util.Log.d("MainActivity", "========================================")

                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "🚀 開始導入第 8 批大學資料...", Toast.LENGTH_SHORT).show()
                    }

                    val importer8 = ImportBatch8()
                    val result8 = importer8.importBatch8()

                    // 標記為已導入
                    prefs.edit().putBoolean("batch8_imported", true).apply()

                    if (result8.isSuccess) {
                        android.util.Log.d("MainActivity", "========================================")
                        android.util.Log.d("MainActivity", "🎉 第 8 批導入完成")
                        android.util.Log.d("MainActivity", result8.getOrNull() ?: "導入完成")
                        android.util.Log.d("MainActivity", "========================================")
                    } else {
                        android.util.Log.e("MainActivity", "❌ 第 8 批導入失敗: ${result8.exceptionOrNull()?.message}")
                    }

                } else {
                    android.util.Log.d("MainActivity", "✅ 第 8 批已導入，跳過")
                }

                // 第 9 批 (包含頂尖985/211及台港澳大學 排名 30-1050，共 64 所)
                if (!prefs.getBoolean("batch9_imported", false)) {
                    android.util.Log.d("MainActivity", "========================================")
                    android.util.Log.d("MainActivity", "🚀 自動開始第 9 批大學資料導入")
                    android.util.Log.d("MainActivity", "========================================")

                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "🚀 開始導入第 9 批大學資料...", Toast.LENGTH_SHORT).show()
                    }

                    val importer9 = ImportBatch9()
                    val result9 = importer9.importBatch9()

                    // 標記為已導入
                    prefs.edit().putBoolean("batch9_imported", true).apply()

                    if (result9.isSuccess) {
                        android.util.Log.d("MainActivity", "========================================")
                        android.util.Log.d("MainActivity", "🎉 第 9 批導入完成")
                        android.util.Log.d("MainActivity", result9.getOrNull() ?: "導入完成")
                        android.util.Log.d("MainActivity", "========================================")
                    } else {
                        android.util.Log.e("MainActivity", "❌ 第 9 批導入失敗: ${result9.exceptionOrNull()?.message}")
                    }

                } else {
                    android.util.Log.d("MainActivity", "✅ 第 9 批已導入，跳過")
                }

                // 第 10 批 (包含19所頂尖大學及詳細學科資訊)
                if (!prefs.getBoolean("batch10_imported", false)) {
                    android.util.Log.d("MainActivity", "========================================")
                    android.util.Log.d("MainActivity", "🚀 自動開始第 10 批大學資料導入")
                    android.util.Log.d("MainActivity", "========================================")

                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "🚀 開始導入第 10 批大學資料...", Toast.LENGTH_SHORT).show()
                    }

                    val importer10 = ImportBatch10()
                    val result10 = importer10.importBatch10()

                    // 標記為已導入
                    prefs.edit().putBoolean("batch10_imported", true).apply()

                    android.util.Log.d("MainActivity", "========================================")
                    android.util.Log.d("MainActivity", "🎉 第 10 批導入完成")
                    android.util.Log.d("MainActivity", "========================================")
                } else {
                    android.util.Log.d("MainActivity", "✅ 第 10 批已導入，跳過")
                }

                // 第 11 批 (包含20所大學：中國14所+香港3所+台灣2所+澳門1所)
                if (!prefs.getBoolean("batch11_imported", false)) {
                    android.util.Log.d("MainActivity", "========================================")
                    android.util.Log.d("MainActivity", "🚀 自動開始第 11 批大學資料導入")
                    android.util.Log.d("MainActivity", "========================================")

                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "🚀 開始導入第 11 批大學資料...", Toast.LENGTH_SHORT).show()
                    }

                    val importer11 = ImportBatch11()
                    importer11.importBatch11()

                    // 標記為已導入
                    prefs.edit().putBoolean("batch11_imported", true).apply()

                    android.util.Log.d("MainActivity", "========================================")
                    android.util.Log.d("MainActivity", "🎉 第 11 批導入完成")
                    android.util.Log.d("MainActivity", "========================================")

                    // 所有批次完成後顯示總結
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@MainActivity, "🎉 所有 11 批資料導入完成！", Toast.LENGTH_LONG).show()
                    }
                } else {
                    android.util.Log.d("MainActivity", "✅ 第 11 批已導入，跳過")
                }

            } catch (e: Exception) {
                android.util.Log.e("MainActivity", "❌ 批次導入失敗", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "❌ 導入失敗: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "❌ 資料庫初始化失敗", e)
            withContext(Dispatchers.Main) {
                Toast.makeText(this@MainActivity, "❌ 應用程式初始化失敗: ${e.message}", Toast.LENGTH_LONG).show()
                // 即使失敗也顯示 UI（使用空的 Repository）
                if (userRepository == null) {
                    // 可以使用一個空實現或錯誤狀態的 Repository
                    Log.w("MainActivity", "⚠️ 使用空 Repository 作為後備方案")
                }
            }
        }
    }
}

/**
 * 載入畫面（資料庫初始化時顯示）
 */
@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(
                        androidx.compose.ui.graphics.Color(0xFF61A2E7),
                        androidx.compose.ui.graphics.Color(0xFFFFFFFF)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(64.dp),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 6.dp
            )
            Text(
                text = "初始化中...",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "正在載入應用程式資料",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 主應用程式組合
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(
    userRepository: UserRepository,
    onEditProfile: () -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val navController = rememberNavController()
    var selectedTab by remember { mutableStateOf(0) }
    var showRegisterScreen by rememberSaveable { mutableStateOf(false) }
    var showEditProfileScreen by rememberSaveable { mutableStateOf(false) }
    var isFirstTimeUser by rememberSaveable { mutableStateOf(true) } // 檢查是否為首次使用
    var currentUser by rememberSaveable { mutableStateOf<com.youthcareerguide.core.data.model.User?>(null) }
    var selectedUniversityId by remember { mutableStateOf<String?>(null) } // 🆕 選中的大學ID

    // 首页数据状态
    var interviewCount by remember { mutableStateOf(0) }
    var averageScore by remember { mutableStateOf(0) }
    var usageDays by remember { mutableStateOf(1) }
    var dailyTip by remember { mutableStateOf("加油！開始你的職涯規劃之旅吧！") }
    var recentActivities by remember { mutableStateOf<List<ActivityData>>(emptyList()) }

    // 加载首页数据
    LaunchedEffect(currentUser) {
        currentUser?.let {
            try {
                val homeDataService = HomeDataService(context)
                interviewCount = homeDataService.getInterviewCount()
                averageScore = homeDataService.getAverageScore()
                usageDays = homeDataService.getUsageDays()
                dailyTip = homeDataService.getDailyTip()
                recentActivities = homeDataService.getRecentActivities()
                Log.d("MainActivity", "首页数据加载完成: interviewCount=$interviewCount, usageDays=$usageDays")
            } catch (e: Exception) {
                Log.e("MainActivity", "加载首页数据失败", e)
            }
        }
    }

    // 檢查用戶是否已註冊
    LaunchedEffect(Unit) {
        try {
            Log.d("MainActivity", "開始檢查用戶數據...")
            // 檢查數據庫中是否有用戶資料
            userRepository.getAllUsers().collect { userResult ->
                Log.d("MainActivity", "收到用戶數據結果: $userResult")
                when (userResult) {
                    is com.youthcareerguide.core.common.Result.Success -> {
                        val users = userResult.data
                        Log.d("MainActivity", "找到 ${users.size} 個用戶")
                        if (users.isNotEmpty()) {
                            // 有已註冊的用戶，使用第一個用戶
                            currentUser = users.first()
                            isFirstTimeUser = false
                            showRegisterScreen = false
                            Log.d("MainActivity", "載入用戶: ${currentUser?.name}")
                        } else {
                            // 沒有用戶，顯示註冊頁面
                            isFirstTimeUser = true
                            showRegisterScreen = true
                            Log.d("MainActivity", "沒有找到用戶，顯示註冊頁面")
                        }
                    }
                    is com.youthcareerguide.core.common.Result.Error -> {
                        // 發生錯誤，顯示註冊頁面
                        isFirstTimeUser = true
                        showRegisterScreen = true
                        Log.e("MainActivity", "載入用戶數據時發生錯誤: ${userResult.exception}")
                    }
                    is com.youthcareerguide.core.common.Result.Loading -> {
                        // 載入中，暫時不處理
                        Log.d("MainActivity", "載入用戶數據中...")
                    }
                }
            }
        } catch (e: Exception) {
            // 發生異常，顯示註冊頁面
            isFirstTimeUser = true
            showRegisterScreen = true
            Log.e("MainActivity", "檢查用戶數據時發生異常", e)
        }
    }

    if (showRegisterScreen) {
        RegisterScreen(
            onRegisterSuccess = { user ->
                // 儲存用戶數據到資料庫
                try {
                    Log.d("MainActivity", "開始儲存用戶數據: ${user.name}")
                    CoroutineScope(Dispatchers.IO).launch {
                        // 儲存到資料庫
                        userRepository.createUser(user)

                        withContext(Dispatchers.Main) {
                            Log.d("MainActivity", "用戶數據儲存成功")
                            currentUser = user
                            showRegisterScreen = false
                            isFirstTimeUser = false
                        }
                    }
                } catch (e: Exception) {
                    // 處理儲存錯誤
                    Log.e("MainActivity", "儲存用戶數據時發生錯誤", e)
                    e.printStackTrace()
                }
            },
            onNavigateToLogin = {
                showRegisterScreen = false
                // TODO: 導航到登入頁面
            }
        )
    } else if (showEditProfileScreen) {
        val coroutineScope = rememberCoroutineScope()
        val context = LocalContext.current
        EditProfileScreen(
            currentUser = currentUser,
            onSaveSuccess = { updatedUser ->
                Log.d("MainActivity", "🔄 onSaveSuccess 回調被調用，開始保存用戶資料...")
                Log.d("MainActivity", "   用戶ID: ${updatedUser.id}")
                Log.d("MainActivity", "   姓名: ${updatedUser.name}, 年齡: ${updatedUser.age}, 年級: ${updatedUser.grade}")
                
                // 更新用戶數據到數據庫
                coroutineScope.launch {
                    try {
                        Log.d("MainActivity", "📝 開始更新數據庫...")
                        val result = withContext(Dispatchers.IO) {
                            userRepository.updateUser(updatedUser)
                        }
                        
                        Log.d("MainActivity", "📝 數據庫更新完成，結果類型: ${result::class.simpleName}")
                        
                        when (result) {
                            is com.youthcareerguide.core.common.Result.Success -> {
                                Log.d("MainActivity", "✅ 用戶資料更新成功")
                                withContext(Dispatchers.Main) {
                                    currentUser = updatedUser
                                    // 更新會話狀態
                                    UserSession.login(updatedUser)
                                    Log.d("MainActivity", "✅ 會話狀態已更新")
                                    Toast.makeText(context, "個人資料已成功更新", Toast.LENGTH_SHORT).show()
                                    showEditProfileScreen = false
                                    Log.d("MainActivity", "✅ 編輯頁面已關閉")
                                }
                            }
                            is com.youthcareerguide.core.common.Result.Error -> {
                                Log.e("MainActivity", "❌ 用戶資料更新失敗: ${result.exception?.message}")
                                Log.e("MainActivity", "   異常詳情:", result.exception)
                                withContext(Dispatchers.Main) {
                                    Toast.makeText(context, "保存失敗：${result.exception?.message ?: "未知錯誤"}", Toast.LENGTH_LONG).show()
                                }
                            }
                            is com.youthcareerguide.core.common.Result.Loading -> {
                                // 不應該到達這裡
                                Log.w("MainActivity", "⚠️ 收到 Loading 狀態，這不應該發生")
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("MainActivity", "❌ 更新用戶資料時發生錯誤", e)
                        e.printStackTrace()
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "保存失敗：${e.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            },
            onNavigateBack = {
                showEditProfileScreen = false
            }
        )
    } else {
        // 使用 HorizontalPager 狀態
        val pagerState = rememberPagerState(initialPage = selectedTab)

        // 同步 pager 和 selectedTab
        LaunchedEffect(selectedTab) {
            if (pagerState.currentPage != selectedTab) {
                pagerState.animateScrollToPage(selectedTab)
            }
        }

        LaunchedEffect(pagerState.currentPage, pagerState.isScrollInProgress) {
            if (!pagerState.isScrollInProgress && selectedTab != pagerState.currentPage) {
                selectedTab = pagerState.currentPage
            }
        }

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            androidx.compose.ui.graphics.Color(0xFF61A2E7), // gradient_start
                            androidx.compose.ui.graphics.Color(0xFFFFFFFF)  // gradient_end
                        )
                    )
                ),
            // 🔧 修復：讓 Scaffold 正確處理系統狀態欄
            contentWindowInsets = WindowInsets.statusBars,
            bottomBar = {
                AnimatedVisibility(
                    visible = true,
                    enter = slideInVertically(
                        animationSpec = tween(400, easing = FastOutSlowInEasing),
                        initialOffsetY = { it }
                    ) + fadeIn(animationSpec = tween(400)),
                    exit = slideOutVertically(
                        animationSpec = tween(300, easing = FastOutSlowInEasing),
                        targetOffsetY = { it }
                    ) + fadeOut(animationSpec = tween(300))
                ) {
                    // 🌐 使用本地化的導航項目
                    val navItems = localizedNavigationItems()
                    ModernIOSNavigationBar(
                        selectedTab = pagerState.currentPage,
                        onTabSelected = { index ->
                            selectedTab = index
                        },
                        items = navItems,
                        pagerOffset = pagerState.currentPageOffset
                    )
                }
            }
        ) { paddingValues ->
            // 🔧 优化：使用 key 参数确保页面正确缓存和恢复
            HorizontalPager(
                count = 5,  // 🔧 修正為5個頁面（履歷已移除）：首頁、面試、助手、大學、設定
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                key = { page -> page }  // 🆕 添加 key 以优化页面重组
            ) { page ->
                // 🔧 优化：只在当前页面或相邻页面时才渲染内容
                val shouldRender = remember(pagerState.currentPage) {
                    kotlin.math.abs(page - pagerState.currentPage) <= 1
                }

                if (shouldRender) {
                    // 🔧 頁面索引對應（履歷已移除）：
                    // 0 = 首頁, 1 = 面試, 2 = AI助手, 3 = 大學, 4 = 設定
                    when (page) {
                        0 -> {
                            val context = androidx.compose.ui.platform.LocalContext.current
                            HomeScreen(
                                onNavigateToInterview = { selectedTab = 1 },
                                onNavigateToAI = { selectedTab = 2 },
                                onNavigateToUniversity = { selectedTab = 3 },
                                onNavigateToSettings = { selectedTab = 4 },
                                onNavigateToMBTI = {
                                    val intent = Intent(context, MBTIActivity::class.java)
                                    context.startActivity(intent)
                                },
                                onUniversityClick = { universityId ->
                                    selectedUniversityId = universityId
                                    selectedTab = 3  // 切換到大學標籤
                                },
                                onViewAllNews = {
                                    com.youthcareerguide.app.ui.university.UniversityNewsListActivity.start(context)
                                },
                                currentUser = currentUser,
                                interviewCount = interviewCount,
                                averageScore = averageScore,
                                usageDays = usageDays,
                                dailyTip = dailyTip,
                                recentActivities = recentActivities
                            )
                        }
                        1 -> InterviewScreen()
                        2 -> AiAssistantScreen()
                        3 -> {
                            UniversityScreen(initialUniversityId = selectedUniversityId)
                            LaunchedEffect(selectedUniversityId) {
                                if (selectedUniversityId != null) {
                                    kotlinx.coroutines.delay(500)
                                    selectedUniversityId = null
                                }
                            }
                        }
                        4 -> {
                            val context = androidx.compose.ui.platform.LocalContext.current
                            com.youthcareerguide.app.ui.settings.SettingsScreen(
                                currentUser = currentUser,
                                onEditProfile = {
                                    val intent = Intent(context, RegisterActivity::class.java)
                                    context.startActivity(intent)
                                },
                                onStartMBTI = {
                                    val intent = Intent(context, MBTIActivity::class.java)
                                    context.startActivity(intent)
                                }
                            )
                        }
                    }
                } else {
                    // 占位符，避免不必要的渲染
                    Box(modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}

/**
 * AI 助手頁面
 */
@Composable
private fun AiAssistantScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = androidx.compose.ui.graphics.Color(0xFFF5F5F5)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // 顶部标题区
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                tonalElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "AI 助手",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = androidx.compose.ui.graphics.Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "智能職業規劃助手，為您提供專業建議",
                        style = MaterialTheme.typography.bodyLarge,
                        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            // 服务卡片区域
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AiServiceCard(
                    title = "心理輔導",
                    description = "獲取個性化的職業發展建議",
                    icon = "💡",
                    onClick = {
                        Toast.makeText(context, "正在打開 AI 心理輔導...", Toast.LENGTH_SHORT).show()
                        context.startActivity(
                            Intent(context, com.youthcareerguide.app.ui.ai_assistant.AiChatActivity::class.java)
                        )
                    }
                )

                AiServiceCard(
                    title = "面試準備",
                    description = "AI 面試問題練習和建議",
                    icon = "💬",
                    onClick = {
                        Toast.makeText(context, "正在打開 AI 面試準備...", Toast.LENGTH_SHORT).show()
                        context.startActivity(
                            Intent(context, com.youthcareerguide.app.ui.ai_assistant.AiChatActivity::class.java).apply {
                                putExtra("mode", "interview")
                            }
                        )
                    }
                )
            }
        }
    }
}

/**
 * AI 服务卡片
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AiServiceCard(
    title: String,
    description: String,
    icon: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = androidx.compose.ui.graphics.Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
            pressedElevation = 4.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 图标
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        androidx.compose.ui.graphics.Color(0xFFF3E5F5),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = icon,
                    fontSize = 24.sp
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // 文字内容
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = androidx.compose.ui.graphics.Color(0xFF1C1B1F)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = androidx.compose.ui.graphics.Color(0xFF49454F)
                )
            }

            // 箭头图标
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "前往",
                tint = androidx.compose.ui.graphics.Color(0xFF49454F)
            )
        }
    }
}

/**
 * 大學頁面佔位符
 */
@Composable
private fun UniversityPlaceholder() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        Text(
            text = "大學資料頁面\n(開發中)",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

/**
 * 設定頁面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsPlaceholder(
    @Suppress("UNUSED_PARAMETER") onEditProfile: () -> Unit
) {
    // 🎨 使用主题颜色
    val blackText = MaterialTheme.colorScheme.onSurface
    val lightSurface = MaterialTheme.colorScheme.surface
    val lightOnSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val lightPrimary = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "設定",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            color = blackText
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 編輯個人資料按鈕
        Card(
            modifier = Modifier.fillMaxWidth(),
            onClick = onEditProfile,
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = lightSurface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Person,
                    contentDescription = null,
                    tint = lightPrimary
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "編輯個人資料",
                        style = MaterialTheme.typography.titleMedium,
                        color = blackText
                    )
                    Text(
                        text = "修改您的姓名、年齡、興趣等資料",
                        style = MaterialTheme.typography.bodyMedium,
                        color = lightOnSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = lightOnSurfaceVariant
                )
            }
        }

        // 通知設定（開發中）
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = lightSurface.copy(alpha = 0.7f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Notifications,
                    contentDescription = null,
                    tint = lightOnSurfaceVariant.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "通知設定",
                        style = MaterialTheme.typography.titleMedium,
                        color = blackText.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "管理應用程式通知",
                        style = MaterialTheme.typography.bodyMedium,
                        color = lightOnSurfaceVariant.copy(alpha = 0.4f)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "開發中",
                    style = MaterialTheme.typography.labelSmall,
                    color = lightOnSurfaceVariant.copy(alpha = 0.4f)
                )
            }
        }

        // 隱私設定（開發中）
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = lightSurface.copy(alpha = 0.7f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.PrivacyTip,
                    contentDescription = null,
                    tint = lightOnSurfaceVariant.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "隱私設定",
                        style = MaterialTheme.typography.titleMedium,
                        color = blackText.copy(alpha = 0.6f)
                    )
                    Text(
                        text = "管理您的隱私和數據",
                        style = MaterialTheme.typography.bodyMedium,
                        color = lightOnSurfaceVariant.copy(alpha = 0.4f)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "開發中",
                    style = MaterialTheme.typography.labelSmall,
                    color = lightOnSurfaceVariant.copy(alpha = 0.4f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 應用程式資訊
        Text(
            text = "應用程式資訊",
            style = MaterialTheme.typography.titleLarge,
            color = blackText,
            modifier = Modifier.align(androidx.compose.ui.Alignment.Start)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = lightSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "版本",
                        style = MaterialTheme.typography.bodyMedium,
                        color = blackText
                    )
                    Text(
                        text = "1.0.0",
                        style = MaterialTheme.typography.bodyMedium,
                        color = blackText
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "開發團隊",
                        style = MaterialTheme.typography.bodyMedium,
                        color = blackText
                    )
                    Text(
                        text = "Youth Career Guide",
                        style = MaterialTheme.typography.bodyMedium,
                        color = blackText
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "更新日期",
                        style = MaterialTheme.typography.bodyMedium,
                        color = blackText
                    )
                    Text(
                        text = "2024-09-26",
                        style = MaterialTheme.typography.bodyMedium,
                        color = blackText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 支援與回饋
        Text(
            text = "支援與回饋",
            style = MaterialTheme.typography.titleLarge,
            color = blackText,
            modifier = Modifier.align(androidx.compose.ui.Alignment.Start)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 幫助中心按鈕
            Card(
                modifier = Modifier.weight(1f),
                onClick = { /* TODO: 實現幫助中心功能 */ },
                colors = CardDefaults.cardColors(containerColor = lightSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Help,
                        contentDescription = null,
                        tint = lightPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "幫助中心",
                        style = MaterialTheme.typography.bodyMedium,
                        color = blackText,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            // 意見回饋按鈕
            Card(
                modifier = Modifier.weight(1f),
                onClick = { /* TODO: 實現意見回饋功能 */ },
                colors = CardDefaults.cardColors(containerColor = lightSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Feedback,
                        contentDescription = null,
                        tint = lightPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "意見回饋",
                        style = MaterialTheme.typography.bodyMedium,
                        color = blackText,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainAppPreview() {
    YouthCareerGuideTheme {
        // 創建一個模擬的UserRepository用於預覽
        val mockUserRepository = object : com.youthcareerguide.core.data.repository.UserRepository {
            override suspend fun getUserById(userId: String) = com.youthcareerguide.core.common.Result.Success(
                com.youthcareerguide.core.data.model.User(
                    id = "preview_user",
                    name = "預覽用戶",
                    age = 18,
                    grade = 12
                )
            )
            override fun getUserByIdFlow(userId: String) = kotlinx.coroutines.flow.flowOf(
                com.youthcareerguide.core.common.Result.Success(
                    com.youthcareerguide.core.data.model.User(
                        id = "preview_user",
                        name = "預覽用戶",
                        age = 18,
                        grade = 12
                    )
                )
            )
            override suspend fun createUser(user: com.youthcareerguide.core.data.model.User) = com.youthcareerguide.core.common.Result.Success(user)
            override suspend fun updateUser(user: com.youthcareerguide.core.data.model.User) = com.youthcareerguide.core.common.Result.Success(user)
            override suspend fun deleteUser(userId: String) = com.youthcareerguide.core.common.Result.Success(Unit)
            override fun getAllUsers() = kotlinx.coroutines.flow.flowOf(
                com.youthcareerguide.core.common.Result.Success(emptyList<com.youthcareerguide.core.data.model.User>())
            )
        }
        MainApp(userRepository = mockUserRepository)
    }
}
}
