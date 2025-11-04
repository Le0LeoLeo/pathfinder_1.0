package com.youthcareerguide.core.data.firebase

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.youthcareerguide.core.data.firebase.model.FirebaseUserFavorite
import com.youthcareerguide.core.data.firebase.model.FirebaseUserRole
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Firebase 使用者管理服務
 * 
 * 功能：
 * - 使用者註冊、登入、登出
 * - 使用者資料管理
 * - 角色權限管理
 * - 收藏管理
 * 
 * @author Youth Career Guide Team
 * @since 2024-10-25
 */
@Singleton
class FirebaseUserManager @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    companion object {
        private const val TAG = "FirebaseUserManager"
        private const val COLLECTION_USERS = "users"
        private const val COLLECTION_FAVORITES = "favorites"
    }
    
    /**
     * 獲取當前用戶
     */
    val currentUser: FirebaseUser?
        get() = auth.currentUser
    
    /**
     * 檢查是否已登入
     */
    val isSignedIn: Boolean
        get() = auth.currentUser != null
    
    // ==================== 認證操作 ====================
    
    /**
     * 使用者註冊
     * @param email 電子郵件
     * @param password 密碼
     * @param displayName 顯示名稱
     * @param role 使用者角色（預設為 student）
     * @return Result<FirebaseUser>
     */
    suspend fun signUp(
        email: String,
        password: String,
        displayName: String? = null,
        role: String = "student"
    ): Result<FirebaseUser> = try {
        // 創建認證帳號
        val authResult = auth.createUserWithEmailAndPassword(email, password).await()
        val user = authResult.user ?: throw Exception("用戶創建失敗")
        
        // 更新用戶資料
        displayName?.let {
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(it)
                .build()
            user.updateProfile(profileUpdates).await()
        }
        
        // 創建 Firestore 用戶資料
        val userRole = FirebaseUserRole(
            uid = user.uid,
            email = email,
            role = role,
            displayName = displayName,
            photoUrl = user.photoUrl?.toString()
        )
        
        firestore.collection(COLLECTION_USERS)
            .document(user.uid)
            .set(userRole)
            .await()
        
        Log.i(TAG, "用戶註冊成功: ${user.email}")
        Result.success(user)
    } catch (e: Exception) {
        Log.e(TAG, "用戶註冊失敗", e)
        Result.failure(e)
    }
    
    /**
     * 使用者登入
     * @param email 電子郵件
     * @param password 密碼
     * @return Result<FirebaseUser>
     */
    suspend fun signIn(email: String, password: String): Result<FirebaseUser> = try {
        val authResult = auth.signInWithEmailAndPassword(email, password).await()
        val user = authResult.user ?: throw Exception("登入失敗")
        
        // 更新最後登入時間
        updateLastLogin(user.uid)
        
        Log.i(TAG, "用戶登入成功: ${user.email}")
        Result.success(user)
    } catch (e: Exception) {
        Log.e(TAG, "用戶登入失敗", e)
        Result.failure(e)
    }
    
    /**
     * 使用者登出
     */
    fun signOut() {
        auth.signOut()
        Log.i(TAG, "用戶已登出")
    }
    
    /**
     * 重設密碼
     * @param email 電子郵件
     * @return Result<Unit>
     */
    suspend fun resetPassword(email: String): Result<Unit> = try {
        auth.sendPasswordResetEmail(email).await()
        Log.i(TAG, "密碼重設郵件已發送至: $email")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(TAG, "密碼重設失敗", e)
        Result.failure(e)
    }
    
    /**
     * 更新電子郵件
     * @param newEmail 新電子郵件
     * @return Result<Unit>
     */
    suspend fun updateEmail(newEmail: String): Result<Unit> = try {
        val user = currentUser ?: throw Exception("未登入")
        user.updateEmail(newEmail).await()
        
        // 更新 Firestore 資料
        firestore.collection(COLLECTION_USERS)
            .document(user.uid)
            .update("email", newEmail)
            .await()
        
        Log.i(TAG, "電子郵件已更新: $newEmail")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(TAG, "更新電子郵件失敗", e)
        Result.failure(e)
    }
    
    /**
     * 刪除帳號
     * @return Result<Unit>
     */
    suspend fun deleteAccount(): Result<Unit> = try {
        val user = currentUser ?: throw Exception("未登入")
        val uid = user.uid
        
        // 1. 刪除 Firestore 用戶資料
        deleteUserData(uid)
        
        // 2. 刪除認證帳號
        user.delete().await()
        
        Log.i(TAG, "帳號已刪除: $uid")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(TAG, "刪除帳號失敗", e)
        Result.failure(e)
    }
    
    // ==================== 用戶資料管理 ====================
    
    /**
     * 獲取使用者角色資訊
     * @param uid 使用者 ID（可選，預設為當前用戶）
     * @return Result<FirebaseUserRole?>
     */
    suspend fun getUserRole(uid: String? = null): Result<FirebaseUserRole?> = try {
        val userId = uid ?: currentUser?.uid ?: throw Exception("未登入")
        
        val snapshot = firestore.collection(COLLECTION_USERS)
            .document(userId)
            .get()
            .await()
        
        val userRole = snapshot.toObject(FirebaseUserRole::class.java)
        Result.success(userRole)
    } catch (e: Exception) {
        Log.e(TAG, "獲取使用者角色失敗", e)
        Result.failure(e)
    }
    
    /**
     * 更新使用者角色（僅管理員）
     * @param uid 使用者 ID
     * @param newRole 新角色
     * @return Result<Unit>
     */
    suspend fun updateUserRole(uid: String, newRole: String): Result<Unit> = try {
        // 驗證角色有效性
        if (newRole !in listOf("admin", "editor", "student", "guest")) {
            throw IllegalArgumentException("無效的角色: $newRole")
        }
        
        firestore.collection(COLLECTION_USERS)
            .document(uid)
            .update("role", newRole)
            .await()
        
        Log.i(TAG, "使用者角色已更新: $uid -> $newRole")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(TAG, "更新使用者角色失敗", e)
        Result.failure(e)
    }
    
    /**
     * 更新使用者資料
     * @param updates 更新內容
     * @return Result<Unit>
     */
    suspend fun updateUserProfile(updates: Map<String, Any>): Result<Unit> = try {
        val user = currentUser ?: throw Exception("未登入")
        
        firestore.collection(COLLECTION_USERS)
            .document(user.uid)
            .update(updates)
            .await()
        
        Log.i(TAG, "使用者資料已更新")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(TAG, "更新使用者資料失敗", e)
        Result.failure(e)
    }
    
    /**
     * 更新最後登入時間
     */
    private suspend fun updateLastLogin(uid: String) {
        try {
            firestore.collection(COLLECTION_USERS)
                .document(uid)
                .update("lastLogin", com.google.firebase.Timestamp.now())
                .await()
        } catch (e: Exception) {
            Log.e(TAG, "更新最後登入時間失敗", e)
        }
    }
    
    /**
     * 刪除使用者資料
     */
    private suspend fun deleteUserData(uid: String) {
        // 1. 刪除收藏
        val favorites = firestore.collection(COLLECTION_USERS)
            .document(uid)
            .collection(COLLECTION_FAVORITES)
            .get()
            .await()
        
        favorites.documents.forEach { doc ->
            doc.reference.delete().await()
        }
        
        // 2. 刪除用戶文檔
        firestore.collection(COLLECTION_USERS)
            .document(uid)
            .delete()
            .await()
        
        Log.i(TAG, "使用者資料已刪除: $uid")
    }
    
    // ==================== 收藏管理 ====================
    
    /**
     * 新增收藏
     * @param universityId 大學 ID
     * @param notes 備註（可選）
     * @param tags 標籤（可選）
     * @return Result<String> 返回收藏 ID
     */
    suspend fun addFavorite(
        universityId: String,
        notes: String? = null,
        tags: List<String>? = null
    ): Result<String> = try {
        val user = currentUser ?: throw Exception("未登入")
        
        val favorite = FirebaseUserFavorite(
            userId = user.uid,
            universityId = universityId,
            type = "UNIVERSITY",
            notes = notes,
            tags = tags,
            createdAt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US)
                .format(java.util.Date()),
            updatedAt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US)
                .format(java.util.Date())
        )
        
        val docRef = firestore.collection(COLLECTION_USERS)
            .document(user.uid)
            .collection(COLLECTION_FAVORITES)
            .add(favorite)
            .await()
        
        Log.i(TAG, "已新增收藏: $universityId")
        Result.success(docRef.id)
    } catch (e: Exception) {
        Log.e(TAG, "新增收藏失敗", e)
        Result.failure(e)
    }
    
    /**
     * 移除收藏
     * @param favoriteId 收藏 ID
     * @return Result<Unit>
     */
    suspend fun removeFavorite(favoriteId: String): Result<Unit> = try {
        val user = currentUser ?: throw Exception("未登入")
        
        firestore.collection(COLLECTION_USERS)
            .document(user.uid)
            .collection(COLLECTION_FAVORITES)
            .document(favoriteId)
            .delete()
            .await()
        
        Log.i(TAG, "已移除收藏: $favoriteId")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(TAG, "移除收藏失敗", e)
        Result.failure(e)
    }
    
    /**
     * 根據大學 ID 移除收藏
     * @param universityId 大學 ID
     * @return Result<Unit>
     */
    suspend fun removeFavoriteByUniversity(universityId: String): Result<Unit> = try {
        val user = currentUser ?: throw Exception("未登入")
        
        val snapshot = firestore.collection(COLLECTION_USERS)
            .document(user.uid)
            .collection(COLLECTION_FAVORITES)
            .whereEqualTo("universityId", universityId)
            .get()
            .await()
        
        snapshot.documents.forEach { doc ->
            doc.reference.delete().await()
        }
        
        Log.i(TAG, "已移除大學收藏: $universityId")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(TAG, "移除大學收藏失敗", e)
        Result.failure(e)
    }
    
    /**
     * 獲取所有收藏
     * @return Result<List<FirebaseUserFavorite>>
     */
    suspend fun getFavorites(): Result<List<FirebaseUserFavorite>> = try {
        val user = currentUser ?: throw Exception("未登入")
        
        val snapshot = firestore.collection(COLLECTION_USERS)
            .document(user.uid)
            .collection(COLLECTION_FAVORITES)
            .get()
            .await()
        
        val favorites = snapshot.documents.mapNotNull { doc ->
            doc.toObject(FirebaseUserFavorite::class.java)?.copy(id = doc.id)
        }
        
        Result.success(favorites)
    } catch (e: Exception) {
        Log.e(TAG, "獲取收藏失敗", e)
        Result.failure(e)
    }
    
    /**
     * 檢查是否已收藏
     * @param universityId 大學 ID
     * @return Result<Boolean>
     */
    suspend fun isFavorite(universityId: String): Result<Boolean> = try {
        val user = currentUser ?: throw Exception("未登入")
        
        val snapshot = firestore.collection(COLLECTION_USERS)
            .document(user.uid)
            .collection(COLLECTION_FAVORITES)
            .whereEqualTo("universityId", universityId)
            .limit(1)
            .get()
            .await()
        
        Result.success(!snapshot.isEmpty)
    } catch (e: Exception) {
        Log.e(TAG, "檢查收藏失敗", e)
        Result.failure(e)
    }
    
    // ==================== 權限檢查 ====================
    
    /**
     * 檢查是否為管理員
     */
    suspend fun isAdmin(): Boolean {
        return getUserRole().getOrNull()?.role == "admin"
    }
    
    /**
     * 檢查是否為編輯者
     */
    suspend fun isEditor(): Boolean {
        val role = getUserRole().getOrNull()?.role
        return role in listOf("admin", "editor")
    }
    
    /**
     * 檢查是否有特定權限
     * @param permission 權限名稱
     */
    suspend fun hasPermission(permission: String): Boolean {
        val userRole = getUserRole().getOrNull() ?: return false
        return userRole.permissions?.contains(permission) ?: false
    }
}

