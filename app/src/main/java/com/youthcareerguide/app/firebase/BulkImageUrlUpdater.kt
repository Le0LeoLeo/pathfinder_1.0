package com.youthcareerguide.app.firebase

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.toObject
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.tasks.await
import java.io.File

/**
 * 批量更新大學圖片 URL 工具
 *
 * 支援從 JSON 檔案批次寫入以下欄位：
 * - images.logo (String)
 * - images.thumbnail (String)
 * - images.campus (List<String>)
 *
 * JSON 資料格式（兩種二選一）：
 * 1) 以 universityId 指定（推薦，最準確）
 *    {
 *      "universityId": "sjtu_0",
 *      "logo": "https://.../logo.svg",
 *      "thumbnail": "https://.../cover.jpg",
 *      "campus": ["https://.../1.jpg", "https://.../2.jpg"]
 *    }
 * 2) 以 name 指定（會以 name -> docId 查表，若重複取第一個）
 *    {
 *      "name": "上海交通大學",
 *      "logo": "https://.../logo.svg"
 *    }
 */
class BulkImageUrlUpdater(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val context: Context
) {
    companion object {
        private const val TAG = "BulkImageUrlUpdater"
        private const val COLLECTION_UNIVERSITIES = "universities"
        private const val BATCH_LIMIT = 400  // 預留空間，避免接近 500 的上限
    }

    data class UniversityImageJson(
        val universityId: String? = null,
        val name: String? = null,
        val logo: String? = null,
        val thumbnail: String? = null,
        val campus: List<String>? = null
    )

    /**
     * 從 JSON 檔案批次更新圖片 URL
     * @param jsonFilePath JSON 檔案路徑
     * @param clearExistingCampus 若為 true，將覆蓋 images.campus；若為 false 且提供 campus，將以 arrayUnion 追加
     * @return 成功更新的筆數
     */
    suspend fun updateFromJson(
        jsonFilePath: String,
        clearExistingCampus: Boolean = true
    ): Result<Int> {
        return try {
            Log.d(TAG, "🚀 開始批量更新圖片 URL ...")
            Log.d(TAG, "📁 讀取檔案: $jsonFilePath")

            val file = File(jsonFilePath)
            if (!file.exists()) return Result.failure(IllegalArgumentException("文件不存在: $jsonFilePath"))

            val content = file.readText()
            val listType = object : TypeToken<List<UniversityImageJson>>() {}.type
            val items: List<UniversityImageJson> = Gson().fromJson(content, listType)

            Log.d(TAG, "📊 解析完成，共 ${items.size} 筆待更新")

            // 構建 name -> docId 快取（一次拉取所有 universities，提高配對效率）
            Log.d(TAG, "🔍 構建名稱映射...")
            val allDocs = firestore.collection(COLLECTION_UNIVERSITIES).get().await()
            val nameToId = mutableMapOf<String, String>()
            allDocs.documents.forEach { doc ->
                val name = doc.getString("name")
                if (!name.isNullOrBlank()) {
                    // 僅在未存在時填入，避免覆蓋先前映射
                    if (!nameToId.containsKey(name)) nameToId[name] = doc.id
                }
            }
            Log.d(TAG, "✅ 映射完成，收錄 ${nameToId.size} 筆名稱")

            var success = 0
            var processed = 0
            val failedItems = mutableListOf<String>()

            // 以批次提交
            val pending = mutableListOf<Pair<String, Map<String, Any>>>()

            suspend fun flushBatch() {
                if (pending.isEmpty()) return
                val batch = firestore.batch()
                pending.forEach { (docId, fields) ->
                    val ref = firestore.collection(COLLECTION_UNIVERSITIES).document(docId)
                    batch.set(ref, fields, SetOptions.merge())
                }
                batch.commit().await()
                success += pending.size
                Log.d(TAG, "   ✅ 已提交批次：${pending.size} 筆，累計成功 $success")
                pending.clear()
            }

            for (item in items) {
                processed++
                val docId = item.universityId ?: (item.name?.let { nameToId[it] })
                if (docId == null) {
                    failedItems.add(item.name ?: item.universityId ?: "<unknown>")
                    Log.w(TAG, "   ⏭️ 找不到對應 docId，已跳過: ${item.name}")
                    continue
                }

                // 組裝欄位
                val fields = mutableMapOf<String, Any>()
                item.logo?.let { fields["images.logo"] = it }
                item.thumbnail?.let { fields["images.thumbnail"] = it }

                // campus 根據 clearExistingCampus 決策：覆蓋 or 追加
                if (item.campus != null) {
                    if (clearExistingCampus) {
                        fields["images.campus"] = item.campus
                    } else {
                        // 以 sentinels 的方式做 arrayUnion，這裡無法與其他欄位同時使用 FieldValue
                        // 所以先提交 fields（若有），再單獨做 arrayUnion 更新
                        if (fields.isNotEmpty()) {
                            pending.add(docId to fields)
                            if (pending.size >= BATCH_LIMIT) flushBatch()
                        }
                        try {
                            firestore.collection(COLLECTION_UNIVERSITIES)
                                .document(docId)
                                .update("images.campus", FieldValue.arrayUnion(*item.campus.toTypedArray()))
                                .await()
                            success++
                        } catch (e: Exception) {
                            failedItems.add(docId)
                            Log.e(TAG, "❌ arrayUnion 追加 campus 失敗: $docId - ${e.message}", e)
                        }
                        continue
                    }
                }

                if (fields.isNotEmpty()) {
                    pending.add(docId to fields)
                    if (pending.size >= BATCH_LIMIT) flushBatch()
                }
            }

            // 提交剩餘批次
            flushBatch()

            if (failedItems.isNotEmpty()) {
                Log.w(TAG, "⚠️ 有 ${failedItems.size} 筆失敗，例：${failedItems.take(5)} ...")
            }

            Log.d(TAG, "🎉 批量更新完成：成功 $success / 共 ${items.size}（處理過程中部分項可能被跳過）")
            Result.success(success)
        } catch (e: Exception) {
            Log.e(TAG, "❌ 批量更新失敗", e)
            Result.failure(e)
        }
    }
}




















