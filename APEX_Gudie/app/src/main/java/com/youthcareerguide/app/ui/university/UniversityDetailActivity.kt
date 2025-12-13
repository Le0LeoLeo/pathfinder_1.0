package com.youthcareerguide.app.ui.university

import android.os.Bundle
import androidx.activity.compose.setContent
import com.youthcareerguide.app.BaseComponentActivity
import com.youthcareerguide.core.ui.theme.YouthCareerGuideTheme
import com.youthcareerguide.feature.university.UniversityDetailScreen
import dagger.hilt.android.AndroidEntryPoint

/**
 * 大學詳情 Activity
 * 
 * 用於從 AI 聊天等頁面導航到大學詳情
 * 包裝 Compose 的 UniversityDetailScreen
 */
@AndroidEntryPoint
class UniversityDetailActivity : BaseComponentActivity() {
    
    companion object {
        const val EXTRA_UNIVERSITY_ID = "universityId"
        const val EXTRA_UNIVERSITY_NAME = "universityName"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 從 Intent 獲取大學 ID
        val universityId = intent.getStringExtra(EXTRA_UNIVERSITY_ID) ?: run {
            android.util.Log.e("UniversityDetailActivity", "❌ 缺少 universityId 參數")
            finish()
            return
        }
        
        val universityName = intent.getStringExtra(EXTRA_UNIVERSITY_NAME) ?: universityId
        
        android.util.Log.d("UniversityDetailActivity", "🎓 打開大學詳情: $universityName (ID: $universityId)")
        
        setContent {
            YouthCareerGuideTheme {
                UniversityDetailScreen(
                    universityId = universityId,
                    onNavigateBack = { finish() }
                )
            }
        }
    }
}

