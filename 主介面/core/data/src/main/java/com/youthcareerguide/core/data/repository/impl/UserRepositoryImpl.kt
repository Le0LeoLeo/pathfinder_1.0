package com.youthcareerguide.core.data.repository.impl

import com.youthcareerguide.core.common.Result
import com.youthcareerguide.core.data.database.dao.UserDao
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.repository.UserRepository
import com.youthcareerguide.core.data.session.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
// import javax.inject.Inject
// import javax.inject.Singleton

/**
 * 用戶資料 Repository 實作
 */
// @Singleton
class UserRepositoryImpl(
    private val userDao: UserDao
) : UserRepository {
    
    override suspend fun getUserById(userId: String): Result<User> {
        return try {
            val user = userDao.getUserById(userId)
            if (user != null) {
                Result.Success(user)
            } else {
                Result.Error(Exception("用戶不存在"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    override fun getUserByIdFlow(userId: String): Flow<Result<User>> = 
        userDao.getUserByIdFlow(userId)
            .map { user ->
                if (user != null) {
                    Result.Success(user)
                } else {
                    Result.Error(Exception("用戶不存在"))
                }
            }
            .catch { e ->
                emit(Result.Error(e))
            }
    
    // 注意：User模型中沒有email字段，所以移除此方法
    // override suspend fun getUserByEmail(email: String): Result<User> {
    //     return try {
    //         val user = userDao.getUserByEmail(email)
    //         if (user != null) {
    //             Result.Success(user)
    //         } else {
    //             Result.Error(Exception("用戶不存在"))
    //         }
    //     } catch (e: Exception) {
    //         Result.Error(e)
    //     }
    // }
    
    override suspend fun createUser(user: User): Result<User> {
        return try {
            userDao.insertUser(user)
            // 自动登录新创建的用户
            UserSession.login(user)
            Result.Success(user)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    override suspend fun updateUser(user: User): Result<User> {
        return try {
            val updatedUser = user.copy(updatedAt = System.currentTimeMillis())
            userDao.updateUser(updatedUser)
            // 如果是当前用户，更新Session
            if (user.id == UserSession.getCurrentUserId()) {
                UserSession.updateCurrentUser(updatedUser)
            }
            Result.Success(updatedUser)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    override suspend fun deleteUser(userId: String): Result<Unit> {
        return try {
            userDao.deleteUserById(userId)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
    
    override fun getAllUsers(): Flow<Result<List<User>>> = 
        userDao.getAllUsersFlow()
            .map { users: List<User> ->
                Result.Success(users) as Result<List<User>>
            }
            .catch { e ->
                emit(Result.Error(e))
            }
}
