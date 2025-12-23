package com.youthcareerguide.feature.interview.di

import android.content.Context
import androidx.camera.lifecycle.ProcessCameraProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.Executor
import java.util.concurrent.Executors

@Module
@InstallIn(SingletonComponent::class)
object InterviewCameraModule {

    @Provides
    fun provideCameraProvider(@ApplicationContext context: Context): com.google.common.util.concurrent.ListenableFuture<ProcessCameraProvider> {
        return ProcessCameraProvider.getInstance(context)
    }

    @Provides
    fun provideMainExecutor(@ApplicationContext context: Context): Executor =
        context.mainExecutor ?: Executors.newSingleThreadExecutor()
}

