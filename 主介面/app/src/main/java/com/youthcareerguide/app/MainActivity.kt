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
import com.youthcareerguide.feature.home.HomeScreen
import com.youthcareerguide.feature.auth.RegisterScreen
import com.youthcareerguide.feature.settings.EditProfileScreen
import com.youthcareerguide.feature.university.UniversityScreen
import com.youthcareerguide.app.interview.InterviewScreen
// 履历功能导入 - 使用 app 模块的完整实现
import com.youthcareerguide.app.ui.resume.ResumeActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.pager.*
import androidx.compose.ui.Alignment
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
import android.util.Log
import android.content.Intent
import android.net.Uri
import com.youthcareerguide.app.ui.resume.AddDataActivity
import com.youthcareerguide.app.ui.resume.utils.UserProfileManager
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
class MainActivity : ComponentActivity() {

    private lateinit var userRepository: UserRepository
    private lateinit var userProfileManager: com.youthcareerguide.app.ui.resume.utils.UserProfileManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 強制設置為直屏模式
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        // 初始化數據庫和Repository
        val database = AppDatabase.getDatabase(this)
        userRepository = UserRepositoryImpl(database.userDao())
        userProfileManager = com.youthcareerguide.app.ui.resume.utils.UserProfileManager(this)

        // 🔥 注入新聞提供者（使用緩存服務）
        com.youthcareerguide.feature.home.UniversityNewsLoader.newsProvider =
            com.youthcareerguide.app.service.CachedNewsProvider()

        // 大學數據庫已遷移到 Firebase，不再需要本地初始化
        // val databaseInitializer = DatabaseInitializer(database.universityDao())
        // CoroutineScope(Dispatchers.IO).launch {
        //     databaseInitializer.initializeUniversities()
        // }

        // 🚀 自動執行大學資料導入（順序執行批次 1, 2, 3）
        val prefs = getSharedPreferences("import_status", MODE_PRIVATE)
        CoroutineScope(Dispatchers.IO).launch {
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
        }

        // 檢查是否需要首次設置
        checkInitialSetup()
    }

    private fun checkInitialSetup() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // 檢查是否有用戶資料
                userRepository.getAllUsers().collect { userResult ->
                    when (userResult) {
                        is com.youthcareerguide.core.common.Result.Success -> {
                            val users = userResult.data
                            if (users.isNotEmpty()) {
                                val user = users.first()
                                // 檢查是否已完成用戶資料設置
                                if (!userProfileManager.hasUserProfile()) {
                                    // 從數據庫同步到 UserProfileManager
                                    Log.d("MainActivity", "同步用戶資料到 UserProfileManager")
                                    userProfileManager.createUserProfileFromDatabaseUser(user)
                                }
                                // 正常啟動應用
                                withContext(Dispatchers.Main) {
                                    startMainApp()
                                }
                            } else {
                                // 沒有用戶，正常啟動應用（會顯示註冊頁面）
                                withContext(Dispatchers.Main) {
                                    startMainApp()
                                }
                            }
                        }
                        is com.youthcareerguide.core.common.Result.Error -> {
                            // 發生錯誤，正常啟動應用
                            withContext(Dispatchers.Main) {
                                startMainApp()
                            }
                        }
                        is com.youthcareerguide.core.common.Result.Loading -> {
                            // 載入中，等待
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("MainActivity", "檢查初始設置時發生異常", e)
                withContext(Dispatchers.Main) {
                    startMainApp()
                }
            }
        }
    }

    private fun startMainApp() {
        enableEdgeToEdge()
        setContent {
            YouthCareerGuideTheme {
                MainApp(
                    userRepository = userRepository,
                    onEditProfile = {
                        // 啟動RegisterActivity
                        val intent = Intent(this@MainActivity, RegisterActivity::class.java)
                        startActivity(intent)
                    },
                    onAddData = {
                        // 履歷功能暂时通过底部导航的"履歷"标签访问
                        Toast.makeText(this@MainActivity, "请通过底部导航的'履歷'标签访问履歷功能", Toast.LENGTH_SHORT).show()
                    }
                )
            }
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
    onEditProfile: () -> Unit = {},
    onAddData: () -> Unit = {}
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
        EditProfileScreen(
            currentUser = currentUser,
            onSaveSuccess = { updatedUser ->
                // 更新用戶數據到數據庫
                try {
                    CoroutineScope(Dispatchers.IO).launch {
                        userRepository.updateUser(updatedUser)
                        withContext(Dispatchers.Main) {
                            currentUser = updatedUser
                            showEditProfileScreen = false
                        }
                    }
                } catch (e: Exception) {
                    // 處理更新錯誤
                    e.printStackTrace()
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
                    ModernIOSNavigationBar(
                        selectedTab = pagerState.currentPage,
                        onTabSelected = { index ->
                            selectedTab = index
                        },
                        pagerOffset = pagerState.currentPageOffset
                    )
                }
            }
        ) { paddingValues ->
            // 🔧 优化：使用 key 参数确保页面正确缓存和恢复
            HorizontalPager(
                count = 6,  // 🆕 增加到6个页面，包含设置页面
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
                    when (page) {
                        0 -> {
                            val context = androidx.compose.ui.platform.LocalContext.current
                            HomeScreen(
                                onNavigateToInterview = { selectedTab = 1 },
                                onNavigateToResume = { selectedTab = 2 },
                                onNavigateToAI = { selectedTab = 3 },
                                onNavigateToUniversity = { selectedTab = 4 },
                                onNavigateToSettings = { selectedTab = 5 },
                                onNavigateToMBTI = {  // 🆕 啟動 MBTI 測評
                                    val intent = Intent(context, MBTIActivity::class.java)
                                    context.startActivity(intent)
                                },
                                onUniversityClick = { universityId ->  // 🆕 點擊推薦大學
                                    selectedUniversityId = universityId
                                    selectedTab = 4  // 切換到大學標籤
                                },
                                onAddData = onAddData,
                                onViewAllNews = {
                                    // 🔥 打開完整新聞列表頁面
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
                        2 -> ResumeScreen()
                        3 -> AiAssistantScreen()
                        4 -> {
                            UniversityScreen(initialUniversityId = selectedUniversityId)
                            // 重置選中的大學ID（避免重複導航）
                            LaunchedEffect(selectedUniversityId) {
                                if (selectedUniversityId != null) {
                                    kotlinx.coroutines.delay(500)  // 等待導航完成
                                    selectedUniversityId = null
                                }
                            }
                        }
                        5 -> {
                            val context = androidx.compose.ui.platform.LocalContext.current
                            com.youthcareerguide.app.ui.settings.SettingsScreen(
                                currentUser = currentUser,
                                onEditProfile = {
                                    // 啟動RegisterActivity編輯模式
                                    val intent = Intent(context, RegisterActivity::class.java)
                                    context.startActivity(intent)
                                },
                                onStartMBTI = {
                                    // 啟動MBTI測試Activity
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
 * 底部導航列 (已棄用 - 改用 IOSNavigationBar)
 * 保留此代碼以供參考
 */
/*
@Composable
private fun BottomNavigationBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val items = listOf(
        "首頁" to "🏠",
        "面試" to "💬",
        "履歷" to "📃",
        "助手" to "🤖",
        "大學" to "🏛️"
    )

    NavigationBar(
        containerColor = androidx.compose.ui.graphics.Color(0xFFF0F8FF).copy(alpha = 0.95f),
        contentColor = androidx.compose.ui.graphics.Color(0xFF4A5568)
    ) {
        items.forEachIndexed { index, (title, emoji) ->
            val isSelected = selectedTab == index

            NavigationBarItem(
                icon = {
                    AnimatedContent(
                        targetState = isSelected,
                        transitionSpec = {
                            scaleIn(animationSpec = tween(300)) togetherWith scaleOut(animationSpec = tween(300))
                        },
                        label = "nav_icon_$index"
                    ) { selected ->
                        Text(
                            text = emoji,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = if (selected) 28.sp else 24.sp
                            ),
                            modifier = Modifier.animateContentSize(
                                animationSpec = tween(300, easing = FastOutSlowInEasing)
                            )
                        )
                    }
                },
                label = {
                    AnimatedContent(
                        targetState = isSelected,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                        },
                        label = "nav_label_$index"
                    ) { selected ->
                        Text(
                            title,
                            style = if (selected) {
                                MaterialTheme.typography.labelSmall.copy(
                                    color = androidx.compose.ui.graphics.Color(0xFF2D3748),
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                )
                            } else {
                                MaterialTheme.typography.labelSmall.copy(
                                    color = androidx.compose.ui.graphics.Color(0xFF4A5568)
                                )
                            }
                        )
                    }
                },
                selected = isSelected,
                onClick = {
                    onTabSelected(index)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = androidx.compose.ui.graphics.Color(0xFF2D3748),
                    unselectedIconColor = androidx.compose.ui.graphics.Color(0xFF4A5568),
                    selectedTextColor = androidx.compose.ui.graphics.Color(0xFF2D3748),
                    unselectedTextColor = androidx.compose.ui.graphics.Color(0xFF4A5568),
                    indicatorColor = androidx.compose.ui.graphics.Color(0xFFE2E8F0)
                )
            )
        }
    }
}
*/


/**
 * 履歷編寫頁面 - 統一的Compose界面，與主界面風格一致
 * 🔧 修復：移除重複的ResumeActivity調用，直接啟動對應功能
 * 🔧 修復：顯示真實的統計數據，連接ViewModel
 */
@Composable
private fun ResumeScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val lightOnSurface = androidx.compose.ui.graphics.Color(0xFF1C1B1F)
    val lightOnSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF666666)

    // 🆕 連接ViewModel以獲取真實統計數據
    val resumeViewModel: com.youthcareerguide.app.ui.resume.ResumeViewModel = viewModel()
    val certificateCount by resumeViewModel.certificateCount.observeAsState(0)
    val awardCount by resumeViewModel.awardCount.observeAsState(0)
    val volunteerHours by resumeViewModel.volunteerHours.observeAsState(0)

    // 🆕 對話框狀態
    var showAddDataDialog by remember { mutableStateOf(false) }
    var showManualInputDialog by remember { mutableStateOf(false) }
    var showTemplateSelectionDialog by remember { mutableStateOf(false) } // 🆕 模板選擇對話框

    // 使用ScrollView支持滚动
    androidx.compose.foundation.layout.Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // 顶部标题区域
        Text(
            text = "📄 履歷編寫",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = lightOnSurface,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        Text(
            text = "🤖 使用AI智能分析，打造專業履歷",
            style = MaterialTheme.typography.bodyMedium,
            color = lightOnSurfaceVariant,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        // 统计卡片 - 使用玻璃拟态风格，顯示真實數據
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .background(
                    brush = androidx.compose.ui.graphics.Brush.radialGradient(
                        colors = listOf(
                            com.youthcareerguide.core.ui.theme.GlassLight70,
                            com.youthcareerguide.core.ui.theme.GlassLight50,
                            com.youthcareerguide.core.ui.theme.GlassLight30
                        ),
                        radius = 500f
                    ),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
                )
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(20.dp)),
            colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
            elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                brush = androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = listOf(
                        com.youthcareerguide.core.ui.theme.GlassLight40,
                        com.youthcareerguide.core.ui.theme.GlassLight20,
                        com.youthcareerguide.core.ui.theme.GlassLight40
                    )
                )
            )
        ) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "📊 履歷統計",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = lightOnSurface,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // 统计数据行 - 🔧 顯示真實數據
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ResumeStatisticItem("🏆", "證書", "$certificateCount", lightOnSurface, lightOnSurfaceVariant)
                    ResumeStatisticItem("🤝", "義工", "${volunteerHours}小時", lightOnSurface, lightOnSurfaceVariant)
                    ResumeStatisticItem("🎖️", "獎項", "$awardCount", lightOnSurface, lightOnSurfaceVariant)
                }
            }
        }

        // 功能卡片 - 使用玻璃拟态风格
        val resumeGreen = androidx.compose.ui.graphics.Color(0xFF4CAF50)
        val resumeBlue = androidx.compose.ui.graphics.Color(0xFF2196F3)
        val resumeOrange = androidx.compose.ui.graphics.Color(0xFFFF9800)

        // 🆕 新版履历系统入口
        ResumeActionCard(
            title = "🚀 新版履歷系統",
            description = "全新AI智能履歷系統，支持OCR、模板、PDF生成",
            icon = Icons.Default.Star,
            color = androidx.compose.ui.graphics.Color(0xFF9C27B0),
            onClick = {
                try {
                    val intent = Intent(context, com.youthcareerguide.app.ui.resume.NewResumeActivity::class.java)
                    context.startActivity(intent)
                } catch (e: Exception) {
                    android.widget.Toast.makeText(context, "啟動失敗: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))
        
        // 🔧 修復：新增资料卡片 - 直接顯示選項對話框，不再跳轉到ResumeActivity
        ResumeActionCard(
            title = "新增資料",
            description = "上傳文件或手動輸入資料",
            icon = Icons.Default.Add,
            color = resumeGreen,
            onClick = {
                showAddDataDialog = true
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 查看资料卡片
        ResumeActionCard(
            title = "目前資料檢視",
            description = "檢視和管理已新增的履歷資料",
            icon = Icons.Default.List,
            color = resumeBlue,
            onClick = {
                try {
                    val intent = Intent(context, com.youthcareerguide.app.ui.resume.DataManagementActivity::class.java)
                    context.startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(context, "暫時無法開啟資料管理：${e.message}", Toast.LENGTH_SHORT).show()
                    Log.e("MainActivity", "無法啟動 DataManagementActivity", e)
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 生成履历卡片 - 🆕 顯示模板選擇對話框
        ResumeActionCard(
            title = "生成履歷",
            description = "選擇模板並生成專業PDF履歷",
            icon = Icons.Default.Description,
            color = resumeOrange,
            onClick = {
                showTemplateSelectionDialog = true
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 底部提示卡片
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = androidx.compose.ui.graphics.Brush.linearGradient(
                        colors = listOf(
                            com.youthcareerguide.core.ui.theme.GlassLight70,
                            com.youthcareerguide.core.ui.theme.GlassLight50
                        )
                    ),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                )
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp)),
            colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
            elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                color = com.youthcareerguide.core.ui.theme.GlassLight40
            )
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = androidx.compose.ui.graphics.Color(0xFF2196F3),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "💡 點擊卡片進入對應功能，開始打造你的專業履歷",
                    style = MaterialTheme.typography.bodyMedium,
                    color = lightOnSurfaceVariant
                )
            }
        }
    }

    // 🆕 新增資料選項對話框
    if (showAddDataDialog) {
        AlertDialog(
            onDismissRequest = { showAddDataDialog = false },
            title = { Text("選擇新增方式") },
            text = {
                Column {
                    TextButton(
                        onClick = {
                            showAddDataDialog = false
                            val intent = Intent(context, com.youthcareerguide.app.ui.resume.FileUploadActivity::class.java)
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("📤 上傳文件識別（PNG/JPG/PDF）", modifier = Modifier.fillMaxWidth())
                    }
                    TextButton(
                        onClick = {
                            showAddDataDialog = false
                            showManualInputDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("✍️ 手動輸入資料", modifier = Modifier.fillMaxWidth())
                    }
                    TextButton(
                        onClick = {
                            showAddDataDialog = false
                            resumeViewModel.addSampleData()
                            Toast.makeText(context, "🎉 示例數據已添加！請稍候查看統計更新...", Toast.LENGTH_LONG).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🎲 添加示例數據（用於測試）", modifier = Modifier.fillMaxWidth())
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddDataDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    // 🆕 手動輸入選項對話框
    if (showManualInputDialog) {
        AlertDialog(
            onDismissRequest = { showManualInputDialog = false },
            title = { Text("選擇資料類型") },
            text = {
                Column {
                    TextButton(
                        onClick = {
                            showManualInputDialog = false
                            val intent = Intent(context, com.youthcareerguide.app.ui.resume.ManualInputCertificateActivity::class.java)
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🏆 獎狀/證書", modifier = Modifier.fillMaxWidth())
                    }
                    TextButton(
                        onClick = {
                            showManualInputDialog = false
                            val intent = Intent(context, com.youthcareerguide.app.ui.resume.UnifiedInputActivity::class.java)
                            intent.putExtra("input_type", "grade")
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("📊 成績表", modifier = Modifier.fillMaxWidth())
                    }
                    TextButton(
                        onClick = {
                            showManualInputDialog = false
                            val intent = Intent(context, com.youthcareerguide.app.ui.resume.UnifiedInputActivity::class.java)
                            intent.putExtra("input_type", "volunteer")
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🤝 義工記錄", modifier = Modifier.fillMaxWidth())
                    }
                    TextButton(
                        onClick = {
                            showManualInputDialog = false
                            val intent = Intent(context, com.youthcareerguide.app.ui.resume.UserProfileActivity::class.java)
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("👤 個人資料", modifier = Modifier.fillMaxWidth())
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showManualInputDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    // 🆕 模板選擇對話框 - 帶有可視化預覽
    if (showTemplateSelectionDialog) {
        TemplateSelectionDialog(
            onDismiss = { showTemplateSelectionDialog = false },
            onTemplateSelected = { templateId ->
                showTemplateSelectionDialog = false
                val intent = Intent(context, com.youthcareerguide.app.ui.resume.SimpleResumePreviewActivity::class.java)
                intent.putExtra("template_id", templateId)
                context.startActivity(intent)
            }
        )
    }
}

/**
 * 履历统计项目组件 - 与主界面风格一致
 */
@Composable
private fun ResumeStatisticItem(
    icon: String,
    label: String,
    value: String,
    onSurfaceColor: androidx.compose.ui.graphics.Color,
    onSurfaceVariantColor: androidx.compose.ui.graphics.Color
) {
    androidx.compose.foundation.layout.Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = onSurfaceColor
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "$icon $label",
            style = MaterialTheme.typography.bodySmall,
            color = onSurfaceVariantColor
        )
    }
}

/**
 * 履历操作卡片 - 使用玻璃拟态设计
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ResumeActionCard(
    title: String,
    description: String,
    icon: ImageVector,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    val lightOnSurface = androidx.compose.ui.graphics.Color(0xFF1C1B1F)
    val lightOnSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF666666)

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                    colors = listOf(
                        color.copy(alpha = 0.1f),
                        com.youthcareerguide.core.ui.theme.GlassLight40
                    )
                ),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
            )
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp)),
        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = color.copy(alpha = 0.3f)
        )
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 图标
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = color.copy(alpha = 0.2f),
                        shape = androidx.compose.foundation.shape.CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // 文字内容
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = lightOnSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = lightOnSurfaceVariant
                )
            }

            // 箭头
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = lightOnSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/**
 * 🆕 模板選擇對話框 - 帶有可視化預覽
 * 顯示4種不同風格的履歷模板，用戶可以預覽並選擇
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TemplateSelectionDialog(
    onDismiss: () -> Unit,
    onTemplateSelected: (Int) -> Unit
) {
    // 定義4種模板的數據
    val templates = listOf(
        ResumeTemplate(
            id = 0,
            name = "經典黑白",
            description = "簡潔專業，適合傳統行業",
            icon = "📄",
            primaryColor = androidx.compose.ui.graphics.Color(0xFF000000),
            secondaryColor = androidx.compose.ui.graphics.Color(0xFF666666),
            features = listOf("單欄布局", "清晰排版", "專業嚴謹")
        ),
        ResumeTemplate(
            id = 1,
            name = "現代彩色",
            description = "活潑創新，展現個人特色",
            icon = "🎨",
            primaryColor = androidx.compose.ui.graphics.Color(0xFF2196F3),
            secondaryColor = androidx.compose.ui.graphics.Color(0xFF4CAF50),
            features = listOf("雙欄布局", "彩色區塊", "創意設計")
        ),
        ResumeTemplate(
            id = 2,
            name = "商務風格",
            description = "正式莊重，適合金融商業",
            icon = "💼",
            primaryColor = androidx.compose.ui.graphics.Color(0xFF1565C0),
            secondaryColor = androidx.compose.ui.graphics.Color(0xFF0D47A1),
            features = listOf("商務配色", "層次分明", "專業氣質")
        ),
        ResumeTemplate(
            id = 3,
            name = "創意極簡",
            description = "獨特風格，突出創造力",
            icon = "🌟",
            primaryColor = androidx.compose.ui.graphics.Color(0xFFFF6F00),
            secondaryColor = androidx.compose.ui.graphics.Color(0xFFE65100),
            features = listOf("極簡設計", "視覺焦點", "獨特風格")
        )
    )

    // 使用Dialog而不是AlertDialog以獲得更大的定制空間
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f)
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(
                            com.youthcareerguide.core.ui.theme.GlassLight70,
                            com.youthcareerguide.core.ui.theme.GlassLight50
                        )
                    ),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
                )
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(24.dp)),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = androidx.compose.ui.graphics.Color.White
            ),
            elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                // 標題欄
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🎯 選擇履歷模板",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = androidx.compose.ui.graphics.Color(0xFF1C1B1F)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "關閉",
                            tint = androidx.compose.ui.graphics.Color(0xFF666666)
                        )
                    }
                }

                Text(
                    text = "選擇適合您的履歷模板，點擊預覽查看完整效果",
                    style = MaterialTheme.typography.bodyMedium,
                    color = androidx.compose.ui.graphics.Color(0xFF666666),
                    modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                )

                // 模板列表 - 使用垂直滾動
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    templates.forEach { template ->
                        TemplatePreviewCard(
                            template = template,
                            onClick = { onTemplateSelected(template.id) }
                        )
                    }
                }

                // 提示文字
                Text(
                    text = "💡 提示：選擇模板後將進入預覽頁面，您可以查看完整履歷效果",
                    style = MaterialTheme.typography.bodySmall,
                    color = androidx.compose.ui.graphics.Color(0xFF2196F3),
                    modifier = Modifier.padding(top = 16.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

/**
 * 🆕 模板預覽卡片 - 展示單個模板的預覽和信息
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TemplatePreviewCard(
    template: ResumeTemplate,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .background(
                brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                    colors = listOf(
                        template.primaryColor.copy(alpha = 0.05f),
                        com.youthcareerguide.core.ui.theme.GlassLight30
                    )
                ),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
            )
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp)),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = androidx.compose.ui.graphics.Color.Transparent
        ),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.5.dp,
            color = template.primaryColor.copy(alpha = 0.3f)
        )
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // 左側：模板信息
            androidx.compose.foundation.layout.Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                androidx.compose.foundation.layout.Column {
                    // 模板名稱
                    androidx.compose.foundation.layout.Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = template.icon,
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = template.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            color = androidx.compose.ui.graphics.Color(0xFF1C1B1F)
                        )
                    }

                    // 模板描述
                    Text(
                        text = template.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = androidx.compose.ui.graphics.Color(0xFF666666),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                // 特性標籤
                androidx.compose.foundation.layout.Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    template.features.take(2).forEach { feature ->
                        Box(
                            modifier = Modifier
                                .background(
                                    color = template.primaryColor.copy(alpha = 0.1f),
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = feature,
                                style = MaterialTheme.typography.labelSmall,
                                color = template.primaryColor,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            // 右側：可視化預覽縮略圖
            TemplateVisualPreview(
                template = template,
                modifier = Modifier
                    .width(100.dp)
                    .fillMaxHeight()
                    .padding(start = 12.dp)
            )
        }
    }
}

/**
 * 🆕 模板可視化預覽 - 使用Canvas繪製簡化的履歷布局預覽
 */
@Composable
private fun TemplateVisualPreview(
    template: ResumeTemplate,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = androidx.compose.ui.graphics.Color.White,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            )
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
            .border(
                width = 1.dp,
                color = androidx.compose.ui.graphics.Color(0xFFE0E0E0),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            )
            .padding(8.dp)
    ) {
        androidx.compose.foundation.Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            when (template.id) {
                0 -> {
                    // 經典黑白 - 單欄布局
                    // 標題區
                    drawRect(
                        color = template.primaryColor,
                        topLeft = androidx.compose.ui.geometry.Offset(0f, 0f),
                        size = androidx.compose.ui.geometry.Size(canvasWidth, canvasHeight * 0.15f)
                    )
                    // 內容行
                    for (i in 0..3) {
                        drawRect(
                            color = template.secondaryColor.copy(alpha = 0.3f),
                            topLeft = androidx.compose.ui.geometry.Offset(0f, canvasHeight * (0.25f + i * 0.15f)),
                            size = androidx.compose.ui.geometry.Size(canvasWidth, canvasHeight * 0.08f)
                        )
                    }
                }
                1 -> {
                    // 現代彩色 - 雙欄布局
                    // 左側欄
                    drawRect(
                        color = template.primaryColor.copy(alpha = 0.2f),
                        topLeft = androidx.compose.ui.geometry.Offset(0f, 0f),
                        size = androidx.compose.ui.geometry.Size(canvasWidth * 0.35f, canvasHeight)
                    )
                    // 右側標題
                    drawRect(
                        color = template.primaryColor,
                        topLeft = androidx.compose.ui.geometry.Offset(canvasWidth * 0.4f, 0f),
                        size = androidx.compose.ui.geometry.Size(canvasWidth * 0.6f, canvasHeight * 0.12f)
                    )
                    // 右側內容
                    for (i in 0..2) {
                        drawRect(
                            color = template.secondaryColor.copy(alpha = 0.3f),
                            topLeft = androidx.compose.ui.geometry.Offset(canvasWidth * 0.4f, canvasHeight * (0.2f + i * 0.2f)),
                            size = androidx.compose.ui.geometry.Size(canvasWidth * 0.55f, canvasHeight * 0.12f)
                        )
                    }
                }
                2 -> {
                    // 商務風格 - 頂部橫條
                    drawRect(
                        color = template.primaryColor,
                        topLeft = androidx.compose.ui.geometry.Offset(0f, 0f),
                        size = androidx.compose.ui.geometry.Size(canvasWidth, canvasHeight * 0.2f)
                    )
                    drawRect(
                        color = template.secondaryColor,
                        topLeft = androidx.compose.ui.geometry.Offset(0f, canvasHeight * 0.2f),
                        size = androidx.compose.ui.geometry.Size(canvasWidth, canvasHeight * 0.08f)
                    )
                    // 內容區塊
                    for (i in 0..2) {
                        drawRect(
                            color = androidx.compose.ui.graphics.Color.Gray.copy(alpha = 0.2f),
                            topLeft = androidx.compose.ui.geometry.Offset(0f, canvasHeight * (0.35f + i * 0.18f)),
                            size = androidx.compose.ui.geometry.Size(canvasWidth, canvasHeight * 0.12f)
                        )
                    }
                }
                3 -> {
                    // 創意極簡 - 不對稱布局
                    drawRect(
                        color = template.primaryColor,
                        topLeft = androidx.compose.ui.geometry.Offset(0f, 0f),
                        size = androidx.compose.ui.geometry.Size(canvasWidth * 0.15f, canvasHeight)
                    )
                    drawRect(
                        color = template.primaryColor.copy(alpha = 0.3f),
                        topLeft = androidx.compose.ui.geometry.Offset(canvasWidth * 0.2f, 0f),
                        size = androidx.compose.ui.geometry.Size(canvasWidth * 0.8f, canvasHeight * 0.15f)
                    )
                    for (i in 0..2) {
                        drawRect(
                            color = template.secondaryColor.copy(alpha = 0.2f),
                            topLeft = androidx.compose.ui.geometry.Offset(canvasWidth * 0.2f, canvasHeight * (0.25f + i * 0.2f)),
                            size = androidx.compose.ui.geometry.Size(canvasWidth * 0.75f, canvasHeight * 0.12f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * 🆕 履歷模板數據類
 */
private data class ResumeTemplate(
    val id: Int,
    val name: String,
    val description: String,
    val icon: String,
    val primaryColor: androidx.compose.ui.graphics.Color,
    val secondaryColor: androidx.compose.ui.graphics.Color,
    val features: List<String>
)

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
                    title = "職業建議",
                    description = "獲取個性化的職業發展建議",
                    icon = "💡",
                    onClick = {
                        Toast.makeText(context, "正在打開 AI 職業建議...", Toast.LENGTH_SHORT).show()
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
