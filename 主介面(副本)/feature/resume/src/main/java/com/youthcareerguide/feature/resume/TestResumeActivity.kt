package com.youthcareerguide.feature.resume

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.youthcareerguide.feature.resume.data.entity.ResumeDataEntity
import com.youthcareerguide.feature.resume.data.model.ResumeTemplate
import com.youthcareerguide.feature.resume.ui.screens.NewResumeHomeScreen
import com.youthcareerguide.feature.resume.ui.screens.BasicInfoScreen
import com.youthcareerguide.feature.resume.ui.screens.AddDataScreen
import com.youthcareerguide.feature.resume.ui.screens.GenerateResumeScreen
import com.youthcareerguide.feature.resume.ui.viewmodel.ResumeBuilderViewModel
import com.youthcareerguide.core.ui.theme.YouthCareerGuideTheme

/**
 * 测试履历功能的Activity
 * 用于验证新功能是否正常工作
 */
class TestResumeActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            YouthCareerGuideTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TestResumeApp()
                }
            }
        }
    }
    
    @Composable
    private fun TestResumeApp() {
        val navController = rememberNavController()
        val viewModel: ResumeBuilderViewModel = viewModel()
        
        // 初始化 ViewModel
        LaunchedEffect(Unit) {
            viewModel.initialize(this@TestResumeActivity)
        }
        
        // 简单的导航状态管理
        var currentScreen by remember { mutableStateOf("home") }
        
        when (currentScreen) {
            "home" -> {
                NewResumeHomeScreen(
                    onNavigateToBasicInfo = { currentScreen = "basic_info" },
                    onNavigateToAddData = { currentScreen = "add_data" },
                    onNavigateToGenerateResume = { currentScreen = "generate_resume" },
                    viewModel = viewModel
                )
            }
            "basic_info" -> {
                BasicInfoScreen(
                    onNavigateBack = { currentScreen = "home" },
                    viewModel = viewModel
                )
            }
            "add_data" -> {
                AddDataScreen(
                    onNavigateBack = { currentScreen = "home" },
                    viewModel = viewModel
                )
            }
            "generate_resume" -> {
                GenerateResumeScreen(
                    onNavigateBack = { currentScreen = "home" },
                    viewModel = viewModel
                )
            }
        }
    }
}
