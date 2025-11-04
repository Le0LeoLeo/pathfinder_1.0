package com.example.unidb.ui

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.unidb.data.AppDatabase
import com.example.unidb.data.SortOption
import com.example.unidb.data.University
import com.example.unidb.data.UniversityRepository
import com.example.unidb.data.RemoteRankingUpdater
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.delay
import kotlinx.coroutines.ExperimentalCoroutinesApi
import android.content.SharedPreferences
import kotlinx.coroutines.flow.first

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = UniversityRepository(
        AppDatabase.getInstance(application).universityDao()
    )
    private val updater = RemoteRankingUpdater(
        AppDatabase.getInstance(application).universityDao()
    )
    
    private val prefs: SharedPreferences = application.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    val events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val isRefreshing = MutableStateFlow(false)
    val autoRefreshEnabled = MutableStateFlow(false)
    val refreshProgress = MutableStateFlow("")
    val lastUpdateTime = MutableStateFlow<Long?>(null)
    val isOnline = MutableStateFlow(true)

    private val queryFlow = MutableStateFlow("")
    private val sortFlow = MutableStateFlow(SortOption.RANKING_ASC)

    @OptIn(ExperimentalCoroutinesApi::class)
    val universities = queryFlow
        .combine(sortFlow) { q, sort -> q to sort }
        .flatMapLatest { (q, sort) -> repo.search(q, sort) }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList<University>())

    fun setQuery(q: String) {
        queryFlow.value = q
    }

    fun setSort(option: SortOption) {
        sortFlow.value = option
    }
    
    fun checkAndPerformFirstTimeRefresh() {
        viewModelScope.launch {
            // 檢查數據庫是否為空
            val universities = repo.search("", SortOption.NAME_ASC).first()
            
            if (universities.isEmpty()) {
                // 數據庫為空，自動生成AI排行榜
                delay(2000) // 延遲2秒讓UI載入完成
                events.emit("🎉 歡迎使用！正在使用百度千帆 AI 生成最新的2025年大學排行榜...")
                generate2025RankingsWithAI()
            }
        }
    }

    private fun isNetworkAvailable(): Boolean {
        // 簡化網路檢測：直接返回 true，讓 API 調用來決定網路是否可用
        android.util.Log.d("NetworkCheck", "Skipping network check, assuming network is available")
        return true
    }

    fun toggleAutoRefresh() {
        autoRefreshEnabled.value = !autoRefreshEnabled.value
        if (autoRefreshEnabled.value) {
            startAutoRefresh()
        }
    }

    private fun startAutoRefresh() {
        viewModelScope.launch {
            while (autoRefreshEnabled.value) {
                delay(180000) // 3分鐘自動刷新一次，更適合即時排名更新
                if (autoRefreshEnabled.value && !isRefreshing.value) {
                    refreshExternalRanking()
                }
            }
        }
    }

    fun refreshExternalRanking() {
        viewModelScope.launch {
            if (isRefreshing.value) return@launch // 防止重複刷新
            
            // 檢查網路狀態
            isOnline.value = isNetworkAvailable()
            android.util.Log.d("MainViewModel", "Network check result: ${isOnline.value}")
            
            // 即使網路檢測失敗，也嘗試 API 調用（讓 API 調用來決定是否真的失敗）
            if (!isOnline.value) {
                events.emit("⚠️ 網路檢測異常，但仍嘗試 API 調用...")
            }
            
            isRefreshing.value = true
            refreshProgress.value = "正在連接百度千帆 API..."
            
            try {
                refreshProgress.value = "正在獲取最新大學排名數據..."
                events.emit("🔄 開始調用百度千帆 API，請稍候...")
                
                val count = updater.refreshAll()
                
                lastUpdateTime.value = System.currentTimeMillis()
                
                if (count > 0) {
                    events.emit("✅ 已成功更新外部排名：$count 筆大學數據")
                    refreshProgress.value = "更新完成"
                } else {
                    events.emit("ℹ️ 外部排名無變更或 API 金鑰未設定")
                    refreshProgress.value = "無需更新"
                }
            } catch (e: Exception) {
                val errorMsg = when {
                    e.message?.contains("timeout", ignoreCase = true) == true -> 
                        "❌ API 請求超時，請稍後再試"
                    e.message?.contains("百度千帆 API 金鑰未設定") == true -> 
                        "❌ API 金鑰未設定，請檢查配置"
                    else -> "❌ 刷新失敗：${e.message}"
                }
                events.emit(errorMsg)
                refreshProgress.value = "更新失敗"
            } finally {
                isRefreshing.value = false
                
                // 強制觸發 UI 重新讀取 - 多重刷新策略
                val currentQuery = queryFlow.value
                val currentSort = sortFlow.value
                
                // 策略1: 重置查詢和排序
                queryFlow.value = ""
                sortFlow.value = SortOption.NAME_ASC
                kotlinx.coroutines.delay(50)
                
                // 策略2: 恢復原始設置
                queryFlow.value = currentQuery
                sortFlow.value = currentSort
                kotlinx.coroutines.delay(50)
                
                // 策略3: 強制觸發排序變化
                sortFlow.value = SortOption.EXTERNAL_RANK_ASC
                kotlinx.coroutines.delay(50)
                sortFlow.value = currentSort
                
                // 清除進度提示
                kotlinx.coroutines.delay(2000)
                refreshProgress.value = ""
            }
        }
    }

    fun refreshTuitionInfo() {
        viewModelScope.launch {
            if (isRefreshing.value) return@launch // 防止重複刷新
            
            // 檢查網路狀態
            isOnline.value = isNetworkAvailable()
            android.util.Log.d("MainViewModel", "Network check result: ${isOnline.value}")
            
            // 即使網路檢測失敗，也嘗試 API 調用（讓 API 調用來決定是否真的失敗）
            if (!isOnline.value) {
                events.emit("⚠️ 網路檢測異常，但仍嘗試 API 調用...")
            }
            
            isRefreshing.value = true
            refreshProgress.value = "正在連接百度千帆 API..."
            
            try {
                refreshProgress.value = "正在搜尋最新學費資訊..."
                events.emit("🔄 開始搜尋最新學費資訊，請稍候...")
                
                val count = updater.refreshTuition()
                
                lastUpdateTime.value = System.currentTimeMillis()
                
                if (count > 0) {
                    events.emit("✅ 已成功更新學費資訊：$count 筆大學數據")
                    refreshProgress.value = "學費更新完成"
                } else {
                    events.emit("ℹ️ 學費資訊無變更或 API 金鑰未設定")
                    refreshProgress.value = "無需更新"
                }
            } catch (e: Exception) {
                val errorMsg = when {
                    e.message?.contains("timeout", ignoreCase = true) == true -> 
                        "❌ API 請求超時，請稍後再試"
                    e.message?.contains("百度千帆 API 金鑰未設定") == true -> 
                        "❌ API 金鑰未設定，請檢查配置"
                    else -> "❌ 學費更新失敗：${e.message}"
                }
                events.emit(errorMsg)
                refreshProgress.value = "更新失敗"
            } finally {
                isRefreshing.value = false
                
                // 強制觸發 UI 重新讀取
                val currentQuery = queryFlow.value
                val currentSort = sortFlow.value
                
                queryFlow.value = ""
                sortFlow.value = SortOption.NAME_ASC
                kotlinx.coroutines.delay(50)
                
                queryFlow.value = currentQuery
                sortFlow.value = currentSort
                kotlinx.coroutines.delay(50)
                
                sortFlow.value = SortOption.TUITION_ASC
                kotlinx.coroutines.delay(50)
                sortFlow.value = currentSort
                
                kotlinx.coroutines.delay(2000)
                refreshProgress.value = ""
            }
        }
    }

    fun generate2025RankingsWithAI() {
        viewModelScope.launch {
            if (isRefreshing.value) return@launch
            
            isRefreshing.value = true
            refreshProgress.value = "正在使用 AI 搜尋最新排行榜..."
            
            try {
                events.emit("🤖 開始使用百度千帆 AI 搜尋並生成 2025 年最新排行榜（包含圖片）...")
                
                val count = updater.generateComplete2025Rankings()
                
                lastUpdateTime.value = System.currentTimeMillis()
                
                if (count > 0) {
                    events.emit("✅ AI 已成功生成 2025 年排行榜：$count 筆大學數據（包含圖片）")
                    refreshProgress.value = "AI 排行榜生成完成"
                } else {
                    events.emit("ℹ️ AI 未找到需要更新的數據")
                    refreshProgress.value = "無需更新"
                }
            } catch (e: Exception) {
                val errorMsg = "❌ AI 生成排行榜失敗：${e.message}"
                events.emit(errorMsg)
                refreshProgress.value = "生成失敗"
            } finally {
                isRefreshing.value = false
                
                // 強制觸發 UI 重新讀取
                val currentQuery = queryFlow.value
                val currentSort = sortFlow.value
                
                queryFlow.value = ""
                sortFlow.value = SortOption.NAME_ASC
                kotlinx.coroutines.delay(50)
                
                queryFlow.value = currentQuery
                sortFlow.value = currentSort
                kotlinx.coroutines.delay(50)
                
                sortFlow.value = SortOption.RANKING_ASC
                kotlinx.coroutines.delay(50)
                sortFlow.value = currentSort
                
                kotlinx.coroutines.delay(2000)
                refreshProgress.value = ""
            }
        }
    }

    fun updateTuitionWithAI() {
        viewModelScope.launch {
            if (isRefreshing.value) return@launch
            
            isRefreshing.value = true
            refreshProgress.value = "正在使用 AI 搜尋最新學費..."
            
            try {
                events.emit("🤖 開始使用百度千帆 AI 搜尋最新學費資訊...")
                
                val count = updater.refreshTuition()
                
                lastUpdateTime.value = System.currentTimeMillis()
                
                if (count > 0) {
                    events.emit("✅ AI 已成功更新學費：$count 筆大學數據")
                    refreshProgress.value = "AI 學費更新完成"
                } else {
                    events.emit("ℹ️ 學費數據已是最新版本")
                    refreshProgress.value = "無需更新"
                }
            } catch (e: Exception) {
                val errorMsg = "❌ AI 學費更新失敗：${e.message}"
                events.emit(errorMsg)
                refreshProgress.value = "更新失敗"
            } finally {
                isRefreshing.value = false
                
                // 強制觸發 UI 重新讀取
                val currentQuery = queryFlow.value
                val currentSort = sortFlow.value
                
                queryFlow.value = ""
                sortFlow.value = SortOption.NAME_ASC
                kotlinx.coroutines.delay(50)
                
                queryFlow.value = currentQuery
                sortFlow.value = currentSort
                kotlinx.coroutines.delay(50)
                
                sortFlow.value = SortOption.TUITION_ASC
                kotlinx.coroutines.delay(50)
                sortFlow.value = currentSort
                
                kotlinx.coroutines.delay(2000)
                refreshProgress.value = ""
            }
        }
    }
}


