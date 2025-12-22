package com.youthcareerguide.app.di

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.core.data.di.DataModule
import com.youthcareerguide.core.data.firebase.FirebaseUniversityRepository
import com.youthcareerguide.core.data.repository.UniversityRepository
import com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl

/**
 * Repository 提供者（替代 Hilt 依賴注入）
 * 
 * 使用單例模式管理 Repository 實例
 */
object RepositoryProvider {
    
    @Volatile
    private var firebaseUniversityRepository: FirebaseUniversityRepository? = null
    
    @Volatile
    private var universityRepository: UniversityRepository? = null
    
    /**
     * 獲取 FirebaseUniversityRepository 實例
     * @param context Application Context（用於快取）
     */
    fun getFirebaseUniversityRepository(context: Context): FirebaseUniversityRepository {
        return firebaseUniversityRepository ?: synchronized(this) {
            firebaseUniversityRepository ?: FirebaseUniversityRepository(
                FirebaseFirestore.getInstance(),
                context.applicationContext
            ).also { firebaseUniversityRepository = it }
        }
    }
    
    /**
     * 獲取 UniversityRepository 實例
     * @param context Application Context（用於快取）
     */
    fun getUniversityRepository(context: Context): UniversityRepository {
        return universityRepository ?: synchronized(this) {
            universityRepository ?: run {
                val database = DataModule.provideAppDatabase(context.applicationContext)
                val userDao = database.userDao()
                val userRepository = UserRepositoryImpl(userDao)
                UniversityRepository(
                    getFirebaseUniversityRepository(context),
                    context.applicationContext,
                    userRepository
                )
            }.also { universityRepository = it }
        }
    }
    
    /**
     * 清除所有實例（用於測試）
     */
    fun clear() {
        firebaseUniversityRepository = null
        universityRepository = null
    }
}

