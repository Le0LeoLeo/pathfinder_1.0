package com.youthcareerguide.app

import android.app.Application
import android.util.Log
import com.youthcareerguide.app.utils.AppLifecycleManager
import com.youthcareerguide.app.utils.ToastManager
import com.youthcareerguide.core.data.session.UserSession
import com.youthcareerguide.core.data.session.UserModeManagerObject
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import com.youthcareerguide.core.data.cache.UniversityDataCache
import com.youthcareerguide.core.data.firebase.FirebaseUniversityRepository
import com.youthcareerguide.core.common.Result
import com.youthcareerguide.feature.home.worker.DiscoveryFeedRefreshWorker
// import com.youthcareerguide.feature.resume.data.repository.ResumeTemplateRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * 應用程式類別
 * 初始化 Firebase 和應用程式服務
 */
@HiltAndroidApp
class YouthCareerGuideApplication : Application(), coil.ImageLoaderFactory {
    
    companion object {
        private const val TAG = "YouthCareerGuideApp"
        
        lateinit var instance: YouthCareerGuideApplication
            private set
    }
    
    private lateinit var lifecycleManager: AppLifecycleManager
    
    // 應用程式級別的 CoroutineScope
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    
    override fun onCreate() {
        super.onCreate()
        instance = this
        
        Log.d(TAG, "========================================")
        Log.d(TAG, "🚀 應用程式啟動")
        Log.d(TAG, "========================================")
        
        // 初始化 Firebase
        FirebaseApp.initializeApp(this)
        Log.d(TAG, "✅ Firebase 初始化成功")
        
        // 初始化用戶會話管理器
        UserSession.initialize(this)
        
        // 🆕 初始化用戶模式管理器
        UserModeManagerObject.initialize(this)
        
        // 初始化生命週期管理器
        lifecycleManager = AppLifecycleManager()
        registerActivityLifecycleCallbacks(lifecycleManager)
        
        // 🎯 啟動預載入機制
        startDataPreloading()
        
        // 🎨 初始化履歷模板
        initializeResumeTemplates()
        
        // 🔄 排程發現流每日刷新（00:00）
        DiscoveryFeedRefreshWorker.schedule(this)
        Log.d(TAG, "✅ 發現流每日刷新已排程（00:00）")

        // 🔄 排程大學新聞每日刷新（00:00）
        com.youthcareerguide.app.worker.UniversityNewsRefreshWorker.schedule(this)
        Log.d(TAG, "✅ 大學新聞每日刷新已排程（00:00）")
    }

    // 全域 ImageLoader（啟用 crossfade、記憶體/磁碟快取、SVG 支援）
    override fun newImageLoader(): coil.ImageLoader =
        coil.ImageLoader.Builder(this)
            .crossfade(true)
            .components {
                add(coil.decode.SvgDecoder.Factory())
            }
            .memoryCache {
                coil.memory.MemoryCache.Builder(this)
                    .maxSizePercent(0.25) // 最高使用 25% 記憶體做快取
                    .build()
            }
            .diskCache {
                coil.disk.DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizePercent(0.02) // 最高使用 2% 磁碟空間
                    .build()
            }
            .build()
    
    /**
     * 初始化履歷模板
     */
    private fun initializeResumeTemplates() {
        // TODO: Re-implement when resume module is properly integrated
        // applicationScope.launch {
        //     try {
        //         Log.d(TAG, "========================================")
        //         Log.d(TAG, "🎨 開始初始化履歷模板")
        //         Log.d(TAG, "========================================")
        //         
        //         val gson = Gson()
        //         val templateRepository = ResumeTemplateRepository(this@YouthCareerGuideApplication, gson)
        //         templateRepository.initializeDefaultTemplates()
        //         
        //         Log.d(TAG, "✅ 履歷模板初始化完成")
        //         Log.d(TAG, "========================================")
        //         
        //     } catch (e: Exception) {
        //         Log.e(TAG, "❌ 履歷模板初始化失敗", e)
        //     }
        // }
    }
    
    /**
     * 啟動資料預載入
     * 在背景預先載入大學資料到快取，加速後續頁面切換
     */
    private fun startDataPreloading() {
        applicationScope.launch {
            try {
                Log.d(TAG, "========================================")
                Log.d(TAG, "🎯 開始預載入大學資料")
                Log.d(TAG, "========================================")
                
                // 初始化 Firebase Firestore
                val firestore = FirebaseFirestore.getInstance()
                
                // 初始化快取和 Repository
                val dataCache = UniversityDataCache.getInstance(this@YouthCareerGuideApplication)
                val firebaseRepo = FirebaseUniversityRepository(firestore, this@YouthCareerGuideApplication)
                
                // 🔥 預載入大學列表（使用快取優先策略）
                Log.d(TAG, "📋 預載入大學列表...")
                val result = firebaseRepo.getAllUniversities(
                    limit = 50,  // 預載入前 50 所大學
                    forceRefresh = false  // 優先使用快取
                )
                
                when (result) {
                    is Result.Success -> {
                        val universities = result.data
                        Log.d(TAG, "✅ 預載入完成：${universities.size} 所大學")
                        Log.d(TAG, "   快取已就緒，切換介面將更流暢")
                    }
                    is Result.Error -> {
                        val exception = result.exception
                        Log.w(TAG, "⚠️ 預載入失敗：${exception.message}")
                        Log.w(TAG, "   將在首次進入時載入資料")
                    }
                    is Result.Loading -> {
                        Log.d(TAG, "⏳ 正在載入大學資料...")
                    }
                }
                
                Log.d(TAG, "========================================")
                
            } catch (e: Exception) {
                Log.e(TAG, "❌ 預載入發生異常", e)
                Log.w(TAG, "   將在首次進入時載入資料")
            }
        }
    }
    
    /**
     * 獲取生命週期管理器
     */
    fun getLifecycleManager(): AppLifecycleManager {
        return lifecycleManager
    }
    
    /**
     * 顯示 Toast 的便捷方法
     */
    fun showToast(message: String, duration: Int = android.widget.Toast.LENGTH_SHORT) {
        ToastManager.showToast(this, message, duration)
    }
}
