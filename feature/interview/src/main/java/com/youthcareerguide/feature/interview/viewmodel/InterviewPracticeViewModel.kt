package com.youthcareerguide.feature.interview.viewmodel

import android.content.Context
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.common.util.concurrent.ListenableFuture
import com.youthcareerguide.feature.interview.camera.InterviewCameraController
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.Executor
import javax.inject.Inject

@HiltViewModel
class InterviewPracticeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val cameraProviderFuture: ListenableFuture<ProcessCameraProvider>,
    private val mainExecutor: Executor
) : ViewModel() {

    private val _cameraController = MutableStateFlow<InterviewCameraController?>(null)
    val cameraController: StateFlow<InterviewCameraController?> = _cameraController

    fun initCamera(lifecycleOwner: androidx.lifecycle.LifecycleOwner) {
        viewModelScope.launch {
            val controller = InterviewCameraController(
                context = context,
                cameraProviderFuture = cameraProviderFuture,
                lifecycleOwner = lifecycleOwner,
                mainExecutor = mainExecutor
            )
            _cameraController.value = controller
        }
    }
}