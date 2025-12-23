package com.youthcareerguide.feature.interview.camera

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import com.google.common.util.concurrent.ListenableFuture
import java.util.concurrent.Executor

class InterviewCameraController(
    private val context: Context,
    private val cameraProviderFuture: ListenableFuture<ProcessCameraProvider>,
    private val lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    private val mainExecutor: Executor
) {

    fun startCamera(previewView: androidx.camera.view.PreviewView) {
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            bindPreview(cameraProvider, previewView)
        }, mainExecutor)
    }

    private fun bindPreview(cameraProvider: ProcessCameraProvider, previewView: androidx.camera.view.PreviewView) {
        val preview = Preview.Builder().build()
        val cameraSelector = CameraSelector.Builder()
            .requireLensFacing(CameraSelector.LENS_FACING_FRONT)
            .build()

        preview.setSurfaceProvider(previewView.surfaceProvider)

        cameraProvider.unbindAll()
        cameraProvider.bindToLifecycle(
            lifecycleOwner,
            cameraSelector,
            preview
        )
    }
}





