package com.youthcareerguide.app.examples

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.core.data.firebase.*
import com.youthcareerguide.core.data.firebase.model.FirebaseUniversity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Firebase PathAdapter 使用範例
 * 
 * 這個文件展示了如何使用 FirebasePathAdapter 來處理路徑不匹配的問題
 * 
 * @author Youth Career Guide Team
 * @since 2024-10-26
 */

// ==================== 範例 1：基本使用 ====================

/**
 * 範例 1：基本的路徑適配使用
 * 
 * 場景：Firebase 使用 "uni" 集合，應用程式使用 "universities"
 */
class BasicPathAdapterExample(
    private val context: Context,
    private val firestore: FirebaseFirestore
) {
    companion object {
        private const val TAG = "BasicExample"
    }
    
    private lateinit var pathAdapter: FirebasePathAdapter
    
    fun initialize() {
        // 步驟 1：創建路徑映射配置
        val config = PathMappingConfig.custom(
            PathMapping(
                appPath = "universities",
                firebasePath = "uni",
                description = "大學資料集合"
            )
        )
        
        // 步驟 2：創建 PathAdapter
        pathAdapter = FirebasePathAdapter(firestore, config)
        
        Log.i(TAG, "PathAdapter 初始化完成")
    }
    
    suspend fun loadAllUniversities() {
        Log.i(TAG, "開始載入所有大學...")
        
        // 使用應用程式路徑 "universities"
        // PathAdapter 會自動映射到 Firebase 的 "uni" 路徑
        val result = pathAdapter.queryCollection(
            appCollectionPath = "universities",
            resultClass = FirebaseUniversity::class.java
        )
        
        result.onSuccess { universities ->
            Log.i(TAG, "成功載入 ${universities.size} 所大學")
            universities.take(5).forEach {
                Log.d(TAG, "  - ${it.name} (${it.city})")
            }
        }.onFailure { error ->
            Log.e(TAG, "載入失敗", error)
        }
    }
    
    suspend fun loadUniversityById(universityId: String) {
        Log.i(TAG, "載入大學 ID: $universityId")
        
        val result = pathAdapter.getDocument(
            appDocumentPath = "universities/$universityId",
            resultClass = FirebaseUniversity::class.java
        )
        
        result.onSuccess { university ->
            university?.let {
                Log.i(TAG, "載入成功：${it.name}")
                Log.d(TAG, "  城市：${it.city}")
                Log.d(TAG, "  排名：${it.ranking?.domestic}")
            } ?: Log.w(TAG, "找不到大學")
        }.onFailure { error ->
            Log.e(TAG, "載入失敗", error)
        }
    }
    
    suspend fun searchUniversitiesByCity(city: String) {
        Log.i(TAG, "搜尋城市：$city")
        
        val result = pathAdapter.queryCollection(
            appCollectionPath = "universities",
            resultClass = FirebaseUniversity::class.java,
            queryBuilder = { query ->
                query.whereEqualTo("city", city)
                    .orderBy("ranking.domestic")
                    .limit(10)
            }
        )
        
        result.onSuccess { universities ->
            Log.i(TAG, "找到 ${universities.size} 所大學在 $city")
            universities.forEach {
                Log.d(TAG, "  - ${it.name}")
            }
        }
    }
}

// ==================== 範例 2：多層級路徑適配 ====================

/**
 * 範例 2：多層級路徑適配
 * 
 * 場景：Firebase 路徑 /users/data/{userId}
 *      應用路徑 /app/users/{userId}
 */
class MultiLevelPathExample(
    private val firestore: FirebaseFirestore
) {
    companion object {
        private const val TAG = "MultiLevelExample"
    }
    
    private val pathAdapter: FirebasePathAdapter
    
    init {
        val config = PathMappingConfig.custom(
            PathMapping(
                appPath = "app/users",
                firebasePath = "users/data",
                description = "用戶資料多層級路徑"
            ),
            PathMapping(
                appPath = "app/settings",
                firebasePath = "system/settings",
                description = "系統設定"
            )
        )
        
        pathAdapter = FirebasePathAdapter(firestore, config)
    }
    
    suspend fun getUserData(userId: String) {
        Log.i(TAG, "獲取用戶資料：$userId")
        
        // 應用路徑：app/users/user123
        // 實際路徑：users/data/user123
        val result = pathAdapter.getDocument(
            appDocumentPath = "app/users/$userId",
            resultClass = Map::class.java  // 使用 Map 接收通用數據
        )
        
        result.onSuccess { data ->
            Log.i(TAG, "用戶資料：$data")
        }
    }
    
    suspend fun saveUserData(userId: String, userData: Map<String, Any>) {
        Log.i(TAG, "保存用戶資料：$userId")
        
        val result = pathAdapter.saveDocument(
            appDocumentPath = "app/users/$userId",
            data = userData,
            merge = true
        )
        
        result.onSuccess {
            Log.i(TAG, "保存成功")
        }
    }
}

// ==================== 範例 3：使用配置文件 ====================

/**
 * 範例 3：從 JSON 配置文件載入路徑映射
 */
class ConfigFileExample(
    private val context: Context,
    private val firestore: FirebaseFirestore
) {
    companion object {
        private const val TAG = "ConfigFileExample"
    }
    
    private lateinit var pathAdapter: FirebasePathAdapter
    
    fun initializeFromConfigFile() {
        Log.i(TAG, "從配置文件初始化...")
        
        // 步驟 1：載入配置文件
        val configLoader = PathMappingConfigLoader(context)
        val config = configLoader.loadFromAssets("firebase_path_mapping.json")
        
        // 步驟 2：創建 PathAdapter
        pathAdapter = FirebasePathAdapter(firestore, config)
        
        Log.i(TAG, "配置載入完成，映射規則數：${config.mappings.size}")
        
        // 步驟 3：顯示所有映射規則
        config.mappings.forEach { mapping ->
            Log.d(TAG, "  ${mapping.appPath} -> ${mapping.firebasePath}")
        }
    }
    
    suspend fun testAllMappings() {
        val configLoader = PathMappingConfigLoader(context)
        val config = configLoader.loadFromAssets()
        
        Log.i(TAG, "測試所有映射規則...")
        
        config.mappings.forEach { mapping ->
            val testResult = pathAdapter.testPath(mapping.appPath)
            Log.i(TAG, testResult.printResult())
        }
    }
}

// ==================== 範例 4：多環境配置 ====================

/**
 * 範例 4：根據環境載入不同的路徑配置
 */
class MultiEnvironmentExample(
    private val context: Context,
    private val firestore: FirebaseFirestore
) {
    companion object {
        private const val TAG = "MultiEnvExample"
    }
    
    enum class Environment {
        DEVELOPMENT,
        TESTING,
        PRODUCTION
    }
    
    private lateinit var pathAdapter: FirebasePathAdapter
    private var currentEnvironment: Environment = Environment.PRODUCTION
    
    fun switchEnvironment(env: Environment) {
        Log.i(TAG, "切換到環境：$env")
        currentEnvironment = env
        
        val configLoader = PathMappingConfigLoader(context)
        
        val config = when (env) {
            Environment.DEVELOPMENT -> {
                Log.d(TAG, "載入開發環境配置")
                configLoader.loadFromEnvironment("development")
            }
            Environment.TESTING -> {
                Log.d(TAG, "載入測試環境配置")
                configLoader.loadFromEnvironment("testing")
            }
            Environment.PRODUCTION -> {
                Log.d(TAG, "載入生產環境配置")
                configLoader.loadFromEnvironment("production")
            }
        }
        
        pathAdapter = FirebasePathAdapter(firestore, config)
        Log.i(TAG, "環境切換完成")
    }
    
    suspend fun loadDataBasedOnEnvironment() {
        Log.i(TAG, "根據當前環境 ($currentEnvironment) 載入資料")
        
        // 開發環境：dev_uni
        // 測試環境：test_uni
        // 生產環境：uni
        
        val result = pathAdapter.queryCollection(
            appCollectionPath = "universities",
            resultClass = FirebaseUniversity::class.java
        )
        
        result.onSuccess { data ->
            Log.i(TAG, "[$currentEnvironment] 載入 ${data.size} 筆資料")
        }
    }
}

// ==================== 範例 5：實時監聽 ====================

/**
 * 範例 5：使用 PathAdapter 進行實時資料監聽
 */
class RealtimeListenerExample(
    private val firestore: FirebaseFirestore
) {
    companion object {
        private const val TAG = "RealtimeExample"
    }
    
    private val pathAdapter: FirebasePathAdapter
    
    init {
        val config = PathMappingConfig.custom(
            PathMapping("universities", "uni", "大學資料")
        )
        pathAdapter = FirebasePathAdapter(firestore, config)
    }
    
    fun startListeningToUniversities() {
        Log.i(TAG, "開始監聽大學資料變更...")
        
        val listener = pathAdapter.observeCollection(
            appCollectionPath = "universities",
            resultClass = FirebaseUniversity::class.java
        ) { universities ->
            Log.i(TAG, "資料更新！當前大學數：${universities.size}")
            
            // 處理更新的資料
            universities.take(5).forEach {
                Log.d(TAG, "  - ${it.name}")
            }
        }
        
        // 保存 listener 以便稍後取消
        // listener.remove()
    }
    
    fun startListeningToSingleUniversity(universityId: String) {
        Log.i(TAG, "開始監聽單個大學：$universityId")
        
        val listener = pathAdapter.observeDocument(
            appDocumentPath = "universities/$universityId",
            resultClass = FirebaseUniversity::class.java
        ) { university ->
            university?.let {
                Log.i(TAG, "大學更新：${it.name}")
                Log.d(TAG, "  排名：${it.ranking?.domestic}")
                Log.d(TAG, "  學費：${it.tuition?.undergraduate?.perYear}")
            } ?: Log.w(TAG, "大學不存在或已刪除")
        }
        
        // 保存 listener
    }
}

// ==================== 範例 6：批次操作 ====================

/**
 * 範例 6：使用 PathAdapter 進行批次寫入
 */
class BatchOperationExample(
    private val firestore: FirebaseFirestore
) {
    companion object {
        private const val TAG = "BatchExample"
    }
    
    private val pathAdapter: FirebasePathAdapter
    
    init {
        val config = PathMappingConfig.custom(
            PathMapping("universities", "uni")
        )
        pathAdapter = FirebasePathAdapter(firestore, config)
    }
    
    suspend fun batchImportUniversities(universities: List<FirebaseUniversity>) {
        Log.i(TAG, "批次導入 ${universities.size} 所大學...")
        
        val operations = universities.map { university ->
            BatchOperation(
                appDocumentPath = "universities/${university.id}",
                type = BatchOperationType.SET,
                data = university,
                merge = true
            )
        }
        
        val result = pathAdapter.batchWrite(operations)
        
        result.onSuccess {
            Log.i(TAG, "批次導入成功！")
        }.onFailure { error ->
            Log.e(TAG, "批次導入失敗", error)
        }
    }
    
    suspend fun batchUpdateRankings(updates: Map<String, Int>) {
        Log.i(TAG, "批次更新排名...")
        
        val operations = updates.map { (universityId, ranking) ->
            BatchOperation(
                appDocumentPath = "universities/$universityId",
                type = BatchOperationType.UPDATE,
                data = mapOf("ranking.domestic" to ranking)
            )
        }
        
        pathAdapter.batchWrite(operations)
    }
}

// ==================== 範例 7：路徑診斷 ====================

/**
 * 範例 7：使用診斷工具驗證路徑映射
 */
class PathDiagnosticExample(
    private val firestore: FirebaseFirestore
) {
    companion object {
        private const val TAG = "DiagnosticExample"
    }
    
    private val pathAdapter: FirebasePathAdapter
    
    init {
        val config = PathMappingConfig.custom(
            PathMapping("universities", "uni"),
            PathMapping("app/users", "users/data"),
            PathMapping("favorites", "user_favorites")
        )
        pathAdapter = FirebasePathAdapter(firestore, config)
    }
    
    fun diagnoseAllPaths() {
        Log.i(TAG, "開始診斷所有路徑...")
        
        val paths = listOf(
            "universities",
            "universities/uni_001",
            "app/users",
            "app/users/user123",
            "favorites"
        )
        
        paths.forEach { path ->
            val diagnostic = pathAdapter.diagnosePathMapping(path)
            Log.i(TAG, "\n${diagnostic.printDiagnostic()}")
        }
    }
    
    suspend fun testAllPaths() {
        Log.i(TAG, "測試所有路徑是否存在...")
        
        val paths = listOf(
            "universities",
            "app/users",
            "favorites"
        )
        
        paths.forEach { path ->
            val testResult = pathAdapter.testPath(path)
            Log.i(TAG, "\n${testResult.printResult()}")
        }
    }
}

// ==================== 範例 8：整合到現有 Repository ====================

/**
 * 範例 8：將 PathAdapter 整合到現有的 Repository
 */
class IntegratedRepositoryExample(
    private val firestore: FirebaseFirestore,
    private val pathAdapter: FirebasePathAdapter
) {
    companion object {
        private const val TAG = "IntegratedRepo"
    }
    
    /**
     * 大學 Repository（使用 PathAdapter）
     */
    class UniversityRepository(
        private val pathAdapter: FirebasePathAdapter
    ) {
        suspend fun getAllUniversities(limit: Int = 20): Result<List<FirebaseUniversity>> {
            Log.i(TAG, "Repository: 獲取所有大學...")
            
            return pathAdapter.queryCollection(
                appCollectionPath = "universities",
                resultClass = FirebaseUniversity::class.java,
                queryBuilder = { query ->
                    query.orderBy("ranking.domestic")
                        .limit(limit.toLong())
                }
            )
        }
        
        suspend fun getUniversityById(id: String): Result<FirebaseUniversity?> {
            Log.i(TAG, "Repository: 獲取大學 $id")
            
            return pathAdapter.getDocument(
                appDocumentPath = "universities/$id",
                resultClass = FirebaseUniversity::class.java
            )
        }
        
        suspend fun searchUniversities(
            city: String? = null,
            type: String? = null
        ): Result<List<FirebaseUniversity>> {
            Log.i(TAG, "Repository: 搜尋大學 (city=$city, type=$type)")
            
            return pathAdapter.queryCollection(
                appCollectionPath = "universities",
                resultClass = FirebaseUniversity::class.java,
                queryBuilder = { query ->
                    var q = query
                    city?.let { q = q.whereEqualTo("city", it) }
                    type?.let { q = q.whereEqualTo("type", it) }
                    q.orderBy("ranking.domestic")
                }
            )
        }
        
        suspend fun saveUniversity(university: FirebaseUniversity): Result<Unit> {
            Log.i(TAG, "Repository: 保存大學 ${university.name}")
            
            return pathAdapter.saveDocument(
                appDocumentPath = "universities/${university.id}",
                data = university,
                merge = true
            )
        }
    }
    
    /**
     * 在 ViewModel 中使用
     */
    class UniversityViewModel(
        private val repository: UniversityRepository
    ) {
        suspend fun loadUniversities() {
            Log.i(TAG, "ViewModel: 載入大學列表")
            
            withContext(Dispatchers.IO) {
                repository.getAllUniversities().onSuccess { universities ->
                    Log.i(TAG, "ViewModel: 成功載入 ${universities.size} 所大學")
                    // 更新 UI
                }
            }
        }
        
        suspend fun searchByCity(city: String) {
            Log.i(TAG, "ViewModel: 搜尋城市 $city")
            
            withContext(Dispatchers.IO) {
                repository.searchUniversities(city = city).onSuccess { universities ->
                    Log.i(TAG, "ViewModel: 找到 ${universities.size} 所大學")
                    // 更新 UI
                }
            }
        }
    }
}

// ==================== 使用所有範例 ====================

/**
 * 主示範類：運行所有範例
 */
class PathAdapterDemo(
    private val context: Context,
    private val firestore: FirebaseFirestore
) {
    companion object {
        private const val TAG = "PathAdapterDemo"
    }
    
    suspend fun runAllExamples() {
        Log.i(TAG, "========== 開始 PathAdapter 示範 ==========\n")
        
        // 範例 1：基本使用
        Log.i(TAG, "\n----- 範例 1：基本使用 -----")
        val example1 = BasicPathAdapterExample(context, firestore)
        example1.initialize()
        example1.loadAllUniversities()
        example1.searchUniversitiesByCity("台北市")
        
        // 範例 2：多層級路徑
        Log.i(TAG, "\n----- 範例 2：多層級路徑 -----")
        val example2 = MultiLevelPathExample(firestore)
        example2.getUserData("user123")
        
        // 範例 3：配置文件
        Log.i(TAG, "\n----- 範例 3：配置文件 -----")
        val example3 = ConfigFileExample(context, firestore)
        example3.initializeFromConfigFile()
        
        // 範例 4：多環境
        Log.i(TAG, "\n----- 範例 4：多環境 -----")
        val example4 = MultiEnvironmentExample(context, firestore)
        example4.switchEnvironment(MultiEnvironmentExample.Environment.PRODUCTION)
        example4.loadDataBasedOnEnvironment()
        
        // 範例 5：實時監聽
        Log.i(TAG, "\n----- 範例 5：實時監聽 -----")
        val example5 = RealtimeListenerExample(firestore)
        example5.startListeningToUniversities()
        
        // 範例 7：診斷工具
        Log.i(TAG, "\n----- 範例 7：診斷工具 -----")
        val example7 = PathDiagnosticExample(firestore)
        example7.diagnoseAllPaths()
        example7.testAllPaths()
        
        Log.i(TAG, "\n========== PathAdapter 示範完成 ==========")
    }
}

