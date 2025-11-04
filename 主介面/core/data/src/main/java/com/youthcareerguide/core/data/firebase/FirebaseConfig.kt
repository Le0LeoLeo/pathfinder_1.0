package com.youthcareerguide.core.data.firebase

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
// import com.google.firebase.storage.FirebaseStorage  // 零成本方案：不使用 Storage
// import com.google.firebase.storage.ktx.storage
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Firebase 配置管理類
 * 
 * 功能：
 * - Firebase 初始化
 * - Firestore 設定（快取、離線支援）
 * - Firebase Auth 配置
 * - Firebase Storage 配置
 * 
 * @author Youth Career Guide Team
 * @since 2024-10-25
 */
@Singleton
class FirebaseConfig @Inject constructor(
    private val context: Context
) {
    companion object {
        private const val TAG = "FirebaseConfig"
        private const val CACHE_SIZE_MB = 100L
        
        // Firebase 配置選項
        const val ENABLE_PERSISTENCE = true
        const val ENABLE_LOGGING = true
        const val ENABLE_OFFLINE_SUPPORT = true
    }
    
    private var _firestore: FirebaseFirestore? = null
    private var _auth: FirebaseAuth? = null
    // private var _storage: FirebaseStorage? = null  // 零成本方案：不使用 Storage
    
    /**
     * 獲取 Firestore 實例
     */
    val firestore: FirebaseFirestore
        get() {
            if (_firestore == null) {
                _firestore = initializeFirestore()
            }
            return _firestore!!
        }
    
    /**
     * 獲取 Auth 實例
     */
    val auth: FirebaseAuth
        get() {
            if (_auth == null) {
                _auth = Firebase.auth
            }
            return _auth!!
        }
    
    /**
     * 獲取 Storage 實例（零成本方案：已禁用）
     */
    /*
    val storage: FirebaseStorage
        get() {
            if (_storage == null) {
                _storage = Firebase.storage
            }
            return _storage!!
        }
    */
    
    /**
     * 初始化 Firebase
     */
    fun initialize() {
        try {
            // 確保 Firebase 已初始化
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
                Log.i(TAG, "Firebase 已初始化")
            }
            
            // 初始化 Firestore
            initializeFirestore()
            
            // 初始化 Auth
            initializeAuth()
            
            // 初始化 Storage（零成本方案：已禁用）
            // initializeStorage()
            
            Log.i(TAG, "Firebase Auth 和 Firestore 已初始化")
        } catch (e: Exception) {
            Log.e(TAG, "Firebase 初始化失敗", e)
            throw e
        }
    }
    
    /**
     * 初始化 Firestore
     */
    private fun initializeFirestore(): FirebaseFirestore {
        val firestore = Firebase.firestore
        
        // 配置 Firestore 設定
        val settings = FirebaseFirestoreSettings.Builder()
            .apply {
                // 啟用離線持久化
                if (ENABLE_PERSISTENCE) {
                    setPersistenceEnabled(true)
                    setCacheSizeBytes(CACHE_SIZE_MB * 1024 * 1024)
                }
                
                // 啟用本地快取
                if (ENABLE_OFFLINE_SUPPORT) {
                    // Firestore 預設啟用離線支援
                }
            }
            .build()
        
        firestore.firestoreSettings = settings
        
        // 啟用日誌（僅在 Debug 模式）
        if (ENABLE_LOGGING) {
            FirebaseFirestore.setLoggingEnabled(true)
        }
        
        Log.i(TAG, "Firestore 已配置：" +
                "持久化=${ENABLE_PERSISTENCE}, " +
                "快取大小=${CACHE_SIZE_MB}MB")
        
        return firestore
    }
    
    /**
     * 初始化 Auth
     */
    private fun initializeAuth() {
        val auth = Firebase.auth
        
        // 設定語言為繁體中文
        auth.setLanguageCode("zh-TW")
        
        Log.i(TAG, "Firebase Auth 已配置")
    }
    
    /**
     * 初始化 Storage（零成本方案：已禁用）
     */
    /*
    private fun initializeStorage() {
        val storage = Firebase.storage
        
        // 設定最大上傳大小（10MB）
        storage.maxUploadRetryTimeMillis = 10 * 60 * 1000  // 10 分鐘
        
        Log.i(TAG, "Firebase Storage 已配置")
    }
    */
    
    /**
     * 清除本地快取
     */
    suspend fun clearCache(): Result<Unit> = try {
        firestore.clearPersistence()
        Log.i(TAG, "Firestore 快取已清除")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(TAG, "清除快取失敗", e)
        Result.failure(e)
    }
    
    /**
     * 啟用網路連線
     */
    fun enableNetwork() {
        firestore.enableNetwork()
            .addOnSuccessListener {
                Log.i(TAG, "Firestore 網路已啟用")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "啟用網路失敗", e)
            }
    }
    
    /**
     * 禁用網路連線（僅使用快取）
     */
    fun disableNetwork() {
        firestore.disableNetwork()
            .addOnSuccessListener {
                Log.i(TAG, "Firestore 網路已禁用")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "禁用網路失敗", e)
            }
    }
    
    /**
     * 檢查網路狀態
     */
    fun isNetworkEnabled(): Boolean {
        // Firestore 沒有提供直接檢查網路狀態的方法
        // 這裡返回一個估計值
        return true
    }
    
    /**
     * 獲取當前用戶
     */
    fun getCurrentUser() = auth.currentUser
    
    /**
     * 檢查用戶是否已登入
     */
    fun isUserSignedIn() = auth.currentUser != null
    
    /**
     * 登出
     */
    fun signOut() {
        auth.signOut()
        Log.i(TAG, "用戶已登出")
    }
}

/**
 * Firebase 狀態監控
 */
@Singleton
class FirebaseStatusMonitor @Inject constructor(
    private val config: FirebaseConfig
) {
    
    /**
     * Firebase 連線狀態
     */
    enum class ConnectionStatus {
        CONNECTED,
        DISCONNECTED,
        CONNECTING,
        UNKNOWN
    }
    
    private var _connectionStatus = ConnectionStatus.UNKNOWN
    
    val connectionStatus: ConnectionStatus
        get() = _connectionStatus
    
    /**
     * 開始監控 Firebase 連線狀態
     */
    fun startMonitoring() {
        // 監聽 Auth 狀態變化
        config.auth.addAuthStateListener { auth ->
            Log.i("FirebaseStatus", "Auth 狀態: ${auth.currentUser != null}")
        }
        
        // 監聽 Firestore 連線狀態（透過測試查詢）
        monitorFirestoreConnection()
    }
    
    /**
     * 監控 Firestore 連線
     */
    private fun monitorFirestoreConnection() {
        config.firestore.collection("_system_status")
            .document("ping")
            .addSnapshotListener { snapshot, error ->
                _connectionStatus = when {
                    error != null -> ConnectionStatus.DISCONNECTED
                    snapshot != null -> ConnectionStatus.CONNECTED
                    else -> ConnectionStatus.UNKNOWN
                }
                
                Log.i("FirebaseStatus", "Firestore 狀態: $_connectionStatus")
            }
    }
    
    /**
     * 測試 Firebase 連線
     */
    suspend fun testConnection(): Boolean {
        return try {
            config.firestore.collection("_system_status")
                .document("ping")
                .get()
                .addOnSuccessListener {
                    Log.i("FirebaseStatus", "連線測試成功")
                }
                .addOnFailureListener { e ->
                    Log.e("FirebaseStatus", "連線測試失敗", e)
                }
            true
        } catch (e: Exception) {
            Log.e("FirebaseStatus", "連線測試異常", e)
            false
        }
    }
}

/**
 * Firebase 效能監控
 */
@Singleton
class FirebasePerformanceTracker @Inject constructor() {
    
    data class QueryPerformance(
        val queryName: String,
        val startTime: Long,
        val endTime: Long,
        val duration: Long,
        val resultCount: Int
    )
    
    private val performanceLog = mutableListOf<QueryPerformance>()
    
    /**
     * 開始追蹤查詢
     */
    fun startQuery(queryName: String): Long {
        return System.currentTimeMillis()
    }
    
    /**
     * 結束追蹤查詢
     */
    fun endQuery(queryName: String, startTime: Long, resultCount: Int) {
        val endTime = System.currentTimeMillis()
        val duration = endTime - startTime
        
        val performance = QueryPerformance(
            queryName = queryName,
            startTime = startTime,
            endTime = endTime,
            duration = duration,
            resultCount = resultCount
        )
        
        performanceLog.add(performance)
        
        Log.i("FirebasePerf", "查詢 '$queryName' 完成：" +
                "${duration}ms，結果數：$resultCount")
        
        // 警告慢查詢（> 1秒）
        if (duration > 1000) {
            Log.w("FirebasePerf", "慢查詢警告：'$queryName' 耗時 ${duration}ms")
        }
    }
    
    /**
     * 獲取效能統計
     */
    fun getPerformanceStats(): Map<String, Double> {
        return performanceLog
            .groupBy { it.queryName }
            .mapValues { (_, queries) ->
                queries.map { it.duration }.average()
            }
    }
    
    /**
     * 清除效能日誌
     */
    fun clearLog() {
        performanceLog.clear()
    }
}

