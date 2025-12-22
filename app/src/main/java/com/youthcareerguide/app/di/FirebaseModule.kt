package com.youthcareerguide.app.di

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.core.data.firebase.FirebaseUniversityRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Firebase 依賴注入模組
 */
@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {
    
    /**
     * 提供 FirebaseFirestore 實例
     */
    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }
    
    /**
     * 提供 FirebaseUniversityRepository 實例
     */
    @Provides
    @Singleton
    fun provideFirebaseUniversityRepository(
        @ApplicationContext context: Context,
        firestore: FirebaseFirestore
    ): FirebaseUniversityRepository {
        return FirebaseUniversityRepository(firestore, context)
    }
}

