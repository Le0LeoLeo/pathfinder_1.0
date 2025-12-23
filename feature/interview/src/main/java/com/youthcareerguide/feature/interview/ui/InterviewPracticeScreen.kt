package com.youthcareerguide.feature.interview.ui

import android.Manifest
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.youthcareerguide.feature.interview.viewmodel.InterviewPracticeViewModel

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun InterviewPracticeScreen(
    viewModel: InterviewPracticeViewModel = hiltViewModel(),
) {
    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        if (!cameraPermission.status.isGranted) {
            cameraPermission.launchPermissionRequest()
        } else {
            viewModel.initCamera(lifecycleOwner)
        }
    }

    LaunchedEffect(cameraPermission.status) {
        if (cameraPermission.status.isGranted) {
            viewModel.initCamera(lifecycleOwner)
        }
    }

    val cameraController by viewModel.cameraController.collectAsState()

    Scaffold {
        padding ->
        Box(modifier = Modifier.padding(padding)) {
            when {
                !cameraPermission.status.isGranted -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("需要相機權限才能預覽面試畫面")
                    }
                }

                cameraController == null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        CameraPreviewView(
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}









