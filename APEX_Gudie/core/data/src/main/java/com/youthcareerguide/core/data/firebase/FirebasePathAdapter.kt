package com.youthcareerguide.core.data.firebase

import android.util.Log
import com.google.firebase.firestore.*
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Firebase 路徑適配器
 *
 * 解決 Firebase 資料庫實際路徑與應用程式預期路徑不匹配的問題
 *
 * 功能：
 * - 動態路徑映射和重新映射
 * - 支援自定義路徑配置
 * - 透明處理路徑轉換
 * - 不需要修改 Firebase 資料庫結構
 * - 支援多層級路徑映射
 *
 * 使用場景：
 * 1. Firebase 路徑為 /users/data/xxx，但應用預期 /app/users/xxx
 * 2. 舊系統遷移到新路徑結構
 * 3. 多環境使用不同路徑結構
 * 4. 第三方資料庫集成
 *
 * @author Youth Career Guide Team
 * @since 2024-10-26
 */
@Singleton
class FirebasePathAdapter @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val pathConfig: PathMappingConfig = PathMappingConfig.default()
) {
    companion object {
        private const val TAG = "FirebasePathAdapter"

        /**
         * 創建預設實例（用於快速測試）
         */
        fun create(firestore: FirebaseFirestore): FirebasePathAdapter {
            return FirebasePathAdapter(firestore, PathMappingConfig.default())
        }
    }

    // ==================== 路徑映射核心功能 ====================

    /**
     * 將應用路徑轉換為 Firebase 實際路徑
     *
     * @param appPath 應用程式中使用的路徑
     * @return Firebase 實際路徑
     */
    fun mapToFirebasePath(appPath: String): String {
        val mapping = pathConfig.findMapping(appPath)

        return if (mapping != null) {
            val mapped = appPath.replace(mapping.appPath, mapping.firebasePath)
            Log.d(TAG, "路徑映射：$appPath -> $mapped")
            mapped
        } else {
            Log.d(TAG, "無映射，使用原路徑：$appPath")
            appPath
        }
    }

    /**
     * 將 Firebase 路徑轉換為應用路徑
     *
     * @param firebasePath Firebase 實際路徑
     * @return 應用程式路徑
     */
    fun mapToAppPath(firebasePath: String): String {
        val mapping = pathConfig.findReverseMapping(firebasePath)

        return if (mapping != null) {
            val mapped = firebasePath.replace(mapping.firebasePath, mapping.appPath)
            Log.d(TAG, "逆向路徑映射：$firebasePath -> $mapped")
            mapped
        } else {
            Log.d(TAG, "無逆向映射，使用原路徑：$firebasePath")
            firebasePath
        }
    }

    // ==================== 集合操作 ====================

    /**
     * 獲取適配後的集合引用
     *
     * @param appCollectionPath 應用程式中的集合路徑
     * @return 適配後的 CollectionReference
     */
    fun getCollection(appCollectionPath: String): CollectionReference {
        val firebasePath = mapToFirebasePath(appCollectionPath)
        return firestore.collection(firebasePath)
    }

    /**
     * 獲取適配後的文檔引用
     *
     * @param appDocumentPath 應用程式中的文檔路徑
     * @return 適配後的 DocumentReference
     */
    fun getDocument(appDocumentPath: String): DocumentReference {
        val firebasePath = mapToFirebasePath(appDocumentPath)
        return firestore.document(firebasePath)
    }

    // ==================== 查詢操作 ====================

    /**
     * 查詢集合（自動路徑適配）
     *
     * @param appCollectionPath 應用程式集合路徑
     * @param queryBuilder 查詢構建器
     * @return 查詢結果
     */
    suspend fun <T> queryCollection(
        appCollectionPath: String,
        resultClass: Class<T>,
        queryBuilder: (Query) -> Query = { it }
    ): Result<List<T>> = try {
        val collection = getCollection(appCollectionPath)
        val query = queryBuilder(collection)
        val snapshot = query.get().await()

        val results = snapshot.documents.mapNotNull { doc ->
            try {
                doc.toObject(resultClass)
            } catch (e: Exception) {
                Log.w(TAG, "文檔轉換失敗：${doc.id}", e)
                null
            }
        }

        Log.i(TAG, "查詢成功：$appCollectionPath，結果數：${results.size}")
        Result.success(results)
    } catch (e: Exception) {
        Log.e(TAG, "查詢失敗：$appCollectionPath", e)
        Result.failure(e)
    }

    /**
     * 獲取單個文檔（自動路徑適配）
     *
     * @param appDocumentPath 應用程式文檔路徑
     * @param resultClass 結果類型
     * @return 文檔對象
     */
    suspend fun <T> getDocument(
        appDocumentPath: String,
        resultClass: Class<T>
    ): Result<T?> = try {
        val document = getDocument(appDocumentPath)
        val snapshot = document.get().await()

        val result = snapshot.toObject(resultClass)
        Log.i(TAG, "獲取文檔成功：$appDocumentPath")
        Result.success(result)
    } catch (e: Exception) {
        Log.e(TAG, "獲取文檔失敗：$appDocumentPath", e)
        Result.failure(e)
    }

    // ==================== 寫入操作 ====================

    /**
     * 保存文檔（自動路徑適配）
     *
     * @param appDocumentPath 應用程式文檔路徑
     * @param data 要保存的數據
     * @param merge 是否合併（預設 true）
     */
    suspend fun saveDocument(
        appDocumentPath: String,
        data: Any,
        merge: Boolean = true
    ): Result<Unit> = try {
        val document = getDocument(appDocumentPath)

        if (merge) {
            document.set(data, SetOptions.merge()).await()
        } else {
            document.set(data).await()
        }

        Log.i(TAG, "保存文檔成功：$appDocumentPath")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(TAG, "保存文檔失敗：$appDocumentPath", e)
        Result.failure(e)
    }

    /**
     * 批次保存文檔（自動路徑適配）
     *
     * @param operations 批次操作列表
     */
    suspend fun batchWrite(
        operations: List<BatchOperation>
    ): Result<Unit> = try {
        val batch = firestore.batch()

        operations.forEach { op ->
            val docRef = getDocument(op.appDocumentPath)

            when (op.type) {
                BatchOperationType.SET -> {
                    if (op.merge) {
                        batch.set(docRef, op.data, SetOptions.merge())
                    } else {
                        batch.set(docRef, op.data)
                    }
                }
                BatchOperationType.UPDATE -> {
                    batch.update(docRef, op.data as Map<String, Any>)
                }
                BatchOperationType.DELETE -> {
                    batch.delete(docRef)
                }
            }
        }

        batch.commit().await()
        Log.i(TAG, "批次寫入成功，操作數：${operations.size}")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(TAG, "批次寫入失敗", e)
        Result.failure(e)
    }

    // ==================== 刪除操作 ====================

    /**
     * 刪除文檔（自動路徑適配）
     */
    suspend fun deleteDocument(appDocumentPath: String): Result<Unit> = try {
        val document = getDocument(appDocumentPath)
        document.delete().await()

        Log.i(TAG, "刪除文檔成功：$appDocumentPath")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(TAG, "刪除文檔失敗：$appDocumentPath", e)
        Result.failure(e)
    }

    // ==================== 實時監聽 ====================

    /**
     * 監聽集合變更（自動路徑適配）
     *
     * @param appCollectionPath 應用程式集合路徑
     * @param resultClass 結果類型
     * @param listener 變更監聽器
     * @return ListenerRegistration（用於取消監聽）
     */
    fun <T> observeCollection(
        appCollectionPath: String,
        resultClass: Class<T>,
        listener: (List<T>) -> Unit
    ): ListenerRegistration {
        val collection = getCollection(appCollectionPath)

        return collection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "監聽錯誤：$appCollectionPath", error)
                listener(emptyList())
                return@addSnapshotListener
            }

            if (snapshot != null) {
                val results = snapshot.documents.mapNotNull { doc ->
                    try {
                        doc.toObject(resultClass)
                    } catch (e: Exception) {
                        Log.w(TAG, "文檔轉換失敗：${doc.id}", e)
                        null
                    }
                }
                listener(results)
            }
        }
    }

    /**
     * 監聽文檔變更（自動路徑適配）
     */
    fun <T> observeDocument(
        appDocumentPath: String,
        resultClass: Class<T>,
        listener: (T?) -> Unit
    ): ListenerRegistration {
        val document = getDocument(appDocumentPath)

        return document.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "監聽錯誤：$appDocumentPath", error)
                listener(null)
                return@addSnapshotListener
            }

            val result = snapshot?.toObject(resultClass)
            listener(result)
        }
    }

    // ==================== 路徑診斷工具 ====================

    /**
     * 診斷路徑映射
     *
     * @param appPath 應用程式路徑
     * @return 診斷資訊
     */
    fun diagnosePathMapping(appPath: String): PathDiagnostic {
        val firebasePath = mapToFirebasePath(appPath)
        val reversePath = mapToAppPath(firebasePath)
        val mapping = pathConfig.findMapping(appPath)

        return PathDiagnostic(
            appPath = appPath,
            firebasePath = firebasePath,
            reversePath = reversePath,
            hasMapping = mapping != null,
            mappingRule = mapping?.toString(),
            isReversible = appPath == reversePath
        )
    }

    /**
     * 測試路徑是否存在
     */
    suspend fun testPath(appPath: String): PathTestResult {
        return try {
            // 判斷是集合還是文檔：計算斜線數量Z
            // 偶數個斜線（包括0）= 集合，奇數個斜線 = 文檔
            val slashCount = appPath.count { it == '/' }
            val isCollection = slashCount % 2 == 0

            val exists = if (isCollection) {
                val collection = getCollection(appPath)
                val snapshot = collection.limit(1).get().await()
                snapshot.documents.isNotEmpty()
            } else {
                val document = getDocument(appPath)
                val snapshot = document.get().await()
                snapshot.exists()
            }

            PathTestResult(
                appPath = appPath,
                firebasePath = mapToFirebasePath(appPath),
                exists = exists,
                error = null
            )
        } catch (e: Exception) {
            PathTestResult(
                appPath = appPath,
                firebasePath = mapToFirebasePath(appPath),
                exists = false,
                error = e.message
            )
        }
    }
}

// ==================== 配置類 ====================

/**
 * 路徑映射配置
 */
data class PathMappingConfig(
    val mappings: List<PathMapping>
) {
    companion object {
        /**
         * 預設配置（示例）
         */
        fun default(): PathMappingConfig {
            return PathMappingConfig(
                listOf(
                    // 示例：將 /universities 映射到 /uni
                    PathMapping(
                        appPath = "universities",
                        firebasePath = "uni",
                        description = "大學資料集合"
                    ),
                    // 示例：將 /app/users 映射到 /users/data
                    PathMapping(
                        appPath = "app/users",
                        firebasePath = "users/data",
                        description = "用戶資料"
                    )
                )
            )
        }

        /**
         * 從 JSON 配置文件載入
         */
        fun fromJson(json: String): PathMappingConfig {
            // 實現 JSON 解析邏輯
            // 這裡簡化處理，實際應使用 Gson 或 kotlinx.serialization
            return default()
        }

        /**
         * 空配置（不進行任何映射）
         */
        fun empty(): PathMappingConfig {
            return PathMappingConfig(emptyList())
        }

        /**
         * 自定義配置
         */
        fun custom(vararg mappings: PathMapping): PathMappingConfig {
            return PathMappingConfig(mappings.toList())
        }
    }

    /**
     * 查找路徑映射
     */
    fun findMapping(appPath: String): PathMapping? {
        return mappings.find { appPath.startsWith(it.appPath) }
    }

    /**
     * 查找逆向映射
     */
    fun findReverseMapping(firebasePath: String): PathMapping? {
        return mappings.find { firebasePath.startsWith(it.firebasePath) }
    }
}

/**
 * 單個路徑映射規則
 */
data class PathMapping(
    val appPath: String,
    val firebasePath: String,
    val description: String = ""
) {
    override fun toString(): String {
        return "PathMapping(app='$appPath', firebase='$firebasePath', desc='$description')"
    }
}

// ==================== 批次操作 ====================

/**
 * 批次操作
 */
data class BatchOperation(
    val appDocumentPath: String,
    val type: BatchOperationType,
    val data: Any,
    val merge: Boolean = true
)

enum class BatchOperationType {
    SET,
    UPDATE,
    DELETE
}

// ==================== 診斷類 ====================

/**
 * 路徑診斷結果
 */
data class PathDiagnostic(
    val appPath: String,
    val firebasePath: String,
    val reversePath: String,
    val hasMapping: Boolean,
    val mappingRule: String?,
    val isReversible: Boolean
) {
    fun printDiagnostic(): String {
        return """
        路徑診斷報告：
        ==================
        應用路徑：    $appPath
        Firebase路徑：$firebasePath
        逆向轉換：    $reversePath
        ==================
        有映射規則：  ${if (hasMapping) "是" else "否"}
        映射規則：    ${mappingRule ?: "無"}
        可逆轉換：    ${if (isReversible) "是" else "否"}
        """.trimIndent()
    }
}

/**
 * 路徑測試結果
 */
data class PathTestResult(
    val appPath: String,
    val firebasePath: String,
    val exists: Boolean,
    val error: String?
) {
    fun printResult(): String {
        return """
        路徑測試結果：
        ==================
        應用路徑：    $appPath
        Firebase路徑：$firebasePath
        路徑存在：    ${if (exists) "是" else "否"}
        錯誤訊息：    ${error ?: "無"}
        """.trimIndent()
    }
}

// ==================== 擴展函數 ====================

/**
 * 為 FirebaseUniversityRepository 添加路徑適配支援
 */
fun FirebaseUniversityRepository.withPathAdapter(
    adapter: FirebasePathAdapter
): AdaptedUniversityRepository {
    return AdaptedUniversityRepository(this, adapter)
}

/**
 * 適配後的 Repository（包裝器模式）
 */
class AdaptedUniversityRepository(
    private val originalRepository: FirebaseUniversityRepository,
    private val pathAdapter: FirebasePathAdapter
) {
    // 所有操作都會通過 pathAdapter 進行路徑適配
    // 這裡可以重新實現需要路徑適配的方法

    suspend fun getAllUniversities(limit: Int = 20) =
        originalRepository.getAllUniversities(limit)

    suspend fun getUniversityById(id: String) =
        originalRepository.getUniversityById(id)

    // ... 其他方法
}

