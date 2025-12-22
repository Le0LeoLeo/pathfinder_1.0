package com.youthcareerguide.app.ui.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.youthcareerguide.core.ui.theme.YouthCareerGuideTheme
import com.youthcareerguide.feature.home.InspirationCard
import com.youthcareerguide.feature.home.InspirationType
import com.youthcareerguide.feature.home.data.database.DiscoveryFeedDatabase
import com.youthcareerguide.feature.home.data.model.toInspirationCard
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.parcelize.Parcelize
import android.os.Parcelable
import android.util.Log

/**
 * 發現流卡片詳情 Activity
 * 支持從數據庫緩存加載最新數據
 */
@AndroidEntryPoint
class DiscoveryDetailActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 強制把 Window 背景設為純白，避免任何主題/應用級漸變滲出
        window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.WHITE))

        // 從 Intent 獲取卡片數據（作為後備）
        val initialCard = intent.getParcelableExtra<InspirationCardParcelable>("card")?.toInspirationCard()
            ?: return finish()
        
        setContent {
            com.youthcareerguide.core.ui.theme.ApexChatTheme {
                // 使用 State 管理卡片數據，支持從緩存更新
                var card by remember { mutableStateOf(initialCard) }
                var isLoadingCache by remember { mutableStateOf(true) }
                
                // 從數據庫緩存加載最新數據
                LaunchedEffect(Unit) {
                    lifecycleScope.launch {
                        try {
                            withContext(Dispatchers.IO) {
                                val database = DiscoveryFeedDatabase.getDatabase(this@DiscoveryDetailActivity)
                                val dao = database.discoveryFeedDao()
                                
                                // 嘗試根據標題和內容查找緩存中的最新數據
                                val cachedEntity = dao.findCardByTitleAndContent(
                                    title = initialCard.title,
                                    content = initialCard.content
                                )
                                
                                if (cachedEntity != null) {
                                    val cachedCard = cachedEntity.toInspirationCard()
                                    // 如果緩存中有更完整的數據（有 detailUrl 或 detailContent），使用緩存數據
                                    if (cachedCard.detailUrl != null || !cachedCard.detailContent.isNullOrBlank()) {
                                        withContext(Dispatchers.Main) {
                                            card = cachedCard
                                            Log.d("DiscoveryDetailActivity", "✅ 從緩存加載最新數據: ${cachedCard.title}")
                                        }
                                    } else {
                                        Log.d("DiscoveryDetailActivity", "ℹ️ 緩存數據不完整，使用 Intent 數據")
                                    }
                                } else {
                                    Log.d("DiscoveryDetailActivity", "ℹ️ 緩存中未找到數據，使用 Intent 數據")
                                }
                            }
                        } catch (e: Exception) {
                            Log.e("DiscoveryDetailActivity", "❌ 加載緩存失敗", e)
                        } finally {
                            isLoadingCache = false
                        }
                    }
                }
                
                DiscoveryDetailScreen(
                    card = card,
                    onBack = { finish() }
                )
            }
        }
    }
    
    companion object {
        /**
         * 啟動詳情頁面
         */
        fun start(activity: android.app.Activity, card: InspirationCard) {
            val intent = android.content.Intent(activity, DiscoveryDetailActivity::class.java).apply {
                putExtra("card", InspirationCardParcelable.fromInspirationCard(card))
            }
            activity.startActivity(intent)
        }
    }
}

/**
 * Parcelable 版本的 InspirationCard
 */
@Parcelize
data class InspirationCardParcelable(
    val type: String,
    val title: String,
    val content: String,
    val actionText: String,
    val imageUrl: String? = null,
    val detailUrl: String? = null,
    val detailContent: String? = null
) : Parcelable {
    
    fun toInspirationCard(): InspirationCard {
        return InspirationCard(
            type = when (type) {
                "CAREER_FACT" -> InspirationType.CAREER_FACT
                "SUCCESS_STORY" -> InspirationType.SUCCESS_STORY
                "INTEREST_QUIZ" -> InspirationType.INTEREST_QUIZ
                "CAREER_EXPLORE" -> InspirationType.CAREER_EXPLORE
                else -> InspirationType.CAREER_FACT
            },
            title = title,
            content = content,
            actionText = actionText,
            imageUrl = imageUrl,
            detailUrl = detailUrl,
            detailContent = detailContent
        )
    }
    
    companion object {
        fun fromInspirationCard(card: InspirationCard): InspirationCardParcelable {
            return InspirationCardParcelable(
                type = when (card.type) {
                    InspirationType.CAREER_FACT -> "CAREER_FACT"
                    InspirationType.SUCCESS_STORY -> "SUCCESS_STORY"
                    InspirationType.INTEREST_QUIZ -> "INTEREST_QUIZ"
                    InspirationType.CAREER_EXPLORE -> "CAREER_EXPLORE"
                },
                title = card.title,
                content = card.content,
                actionText = card.actionText,
                imageUrl = card.imageUrl,
                detailUrl = card.detailUrl,
                detailContent = card.detailContent
            )
        }
    }
}

