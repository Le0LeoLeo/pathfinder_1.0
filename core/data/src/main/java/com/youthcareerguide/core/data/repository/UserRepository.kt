package com.youthcareerguide.core.data.repository

import com.youthcareerguide.core.common.Result
import com.youthcareerguide.core.data.model.User
import kotlinx.coroutines.flow.Flow

/**
 * 用戶資料 Repository 接口
 */
interface UserRepository {
    
    /**
     * 根據用戶ID獲取用戶
     */
    suspend fun getUserById(userId: String): Result<User>
    
    /**
     * 根據用戶ID獲取用戶Flow
     */
    fun getUserByIdFlow(userId: String): Flow<Result<User>>
    
    /**
     * 創建用戶
     */
    suspend fun createUser(user: User): Result<User>
    
    /**
     * 更新用戶
     */
    suspend fun updateUser(user: User): Result<User>
    
    /**
     * 刪除用戶
     */
    suspend fun deleteUser(userId: String): Result<Unit>
    
    /**
     * 獲取所有用戶
     */
    fun getAllUsers(): Flow<Result<List<User>>>
}

