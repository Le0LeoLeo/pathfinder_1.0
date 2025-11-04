package com.youthcareerguide.app.ui.university

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.youthcareerguide.app.R
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.database.DatabaseInitializer
import com.youthcareerguide.core.data.database.dao.UniversityDao
import com.youthcareerguide.core.data.model.University
import com.youthcareerguide.core.data.model.SortOption
import com.youthcareerguide.core.data.repository.UniversityRepository
import com.youthcareerguide.core.data.network.RemoteRankingUpdater
import com.youthcareerguide.core.data.network.UniversityInfoGenerator
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

/**
 * 大學資料 Fragment
 * 整合自大學資料庫的完整功能
 */
class UniversityFragment : Fragment() {
    
    private lateinit var searchEditText: TextInputEditText
    private lateinit var sortByRankButton: MaterialButton
    private lateinit var sortByNameButton: MaterialButton
    private lateinit var refreshButton: MaterialButton
    private lateinit var recyclerView: RecyclerView
    
    // 統計數據視圖
    private lateinit var totalUniversitiesText: TextView
    private lateinit var topUniversitiesText: TextView
    private lateinit var favoritesCountText: TextView
    
    // 熱門大學視圖
    private lateinit var popularUniversitiesContainer: LinearLayout
    
    private var currentSortOption = SortOption.RANKING_ASC
    private var universityAdapter: UniversityAdapter? = null
    private var universityRepository: UniversityRepository? = null
    private var databaseInitializer: DatabaseInitializer? = null
    private var universityInfoGenerator: UniversityInfoGenerator? = null
    
    // 依賴注入 - 需要從外部獲取
    private var universityDao: UniversityDao? = null
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_university, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // 強制設置背景漸層
        view.setBackgroundResource(R.drawable.background_gradient)
        
        // 初始化視圖元素
        initializeViews(view)
        
        // 初始化資料庫和Repository
        initializeDatabase()
        
        // 設置事件處理
        setupEventHandlers()
        
        // 設置RecyclerView
        setupRecyclerView()
        
        // 載入初始資料
        loadInitialData()
    }
    
    private fun initializeViews(view: View) {
        searchEditText = view.findViewById(R.id.search_edit_text)
        sortByRankButton = view.findViewById(R.id.btn_sort_by_rank)
        sortByNameButton = view.findViewById(R.id.btn_sort_by_name)
        refreshButton = view.findViewById(R.id.btn_refresh)
        recyclerView = view.findViewById(R.id.university_recycler_view)
        
        // 統計數據視圖
        totalUniversitiesText = view.findViewById(R.id.total_universities_text)
        topUniversitiesText = view.findViewById(R.id.top_universities_text)
        favoritesCountText = view.findViewById(R.id.favorites_count_text)
        
        // 熱門大學容器
        popularUniversitiesContainer = view.findViewById(R.id.popular_universities_container)
    }
    
    private fun initializeDatabase() {
        // 使用現有的資料庫系統
        val database = AppDatabase.getDatabase(requireContext())
        universityDao = database.universityDao()
        universityRepository = UniversityRepository(universityDao!!)
        
        // 初始化大學資訊生成器
        universityInfoGenerator = UniversityInfoGenerator(
            apiKey = "sk-ea13fc4a7efe4bb786a3fc0c28bae6ce",
            universityDao = universityDao
        )
        
        // 確保首次啟動時自動刷新資料
        lifecycleScope.launch {
            val databaseInitializer = DatabaseInitializer(universityDao!!)
            databaseInitializer.initializeUniversities()
        }
    }
    
    private fun setupEventHandlers() {
        // 搜尋功能
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString() ?: ""
                performSearch(query)
            }
        })
        
        // 按排名排序
        sortByRankButton.setOnClickListener {
            currentSortOption = SortOption.RANKING_ASC
            updateSortButtons()
            performSearch(searchEditText.text?.toString() ?: "")
        }
        
        // 按名稱排序
        sortByNameButton.setOnClickListener {
            currentSortOption = SortOption.NAME_ASC
            updateSortButtons()
            performSearch(searchEditText.text?.toString() ?: "")
        }
        
        // 刷新按鈕
        refreshButton.setOnClickListener {
            refreshUniversityData()
        }
    }
    
    private fun setupRecyclerView() {
        universityAdapter = UniversityAdapter { university ->
            // 點擊大學項目時的處理
            showUniversityDetails(university)
        }
        
        recyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = universityAdapter
        }
    }
    
    private fun loadInitialData() {
        // 載入統計數據
        loadStatistics()
        
        // 載入熱門大學
        loadPopularUniversities()
        
        // 載入所有大學資料
        performSearch("")
    }
    
    private fun performSearch(query: String) {
        lifecycleScope.launch {
            try {
                if (universityRepository != null) {
                    // 使用真實資料庫
                    universityRepository!!.search(query, currentSortOption).collect { universities ->
                        if (isAdded && context != null) {
                            universityAdapter?.updateData(universities)
                        }
                    }
                } else {
                    // 如果資料庫未初始化，顯示提示
                    showToast("資料庫初始化中，請稍後再試")
                }
            } catch (e: Exception) {
                showToast("載入大學資料時發生錯誤: ${e.message}")
            }
        }
    }
    
    private fun updateSortButtons() {
        when (currentSortOption) {
            SortOption.RANKING_ASC -> {
                sortByRankButton.isSelected = true
                sortByNameButton.isSelected = false
            }
            SortOption.NAME_ASC -> {
                sortByRankButton.isSelected = false
                sortByNameButton.isSelected = true
            }
            else -> {
                sortByRankButton.isSelected = false
                sortByNameButton.isSelected = false
            }
        }
    }
    
    private fun showUniversityDetails(university: University) {
        showUniversityInfoDialog(university)
    }
    
    private fun refreshUniversityData() {
        lifecycleScope.launch {
            try {
                if (isAdded && context != null) {
                    showToast("正在刷新大學資料...")
                    val updater = RemoteRankingUpdater(universityDao!!)
                    val refreshedCount = updater.refreshAll()
                    showToast("已刷新 $refreshedCount 所大學的資料")
                    
                    // 重新載入所有資料
                    loadStatistics()
                    loadPopularUniversities()
                    performSearch(searchEditText.text?.toString() ?: "")
                }
            } catch (e: Exception) {
                showToast("刷新資料時發生錯誤: ${e.message}")
            }
        }
    }
    
    private fun loadStatistics() {
        lifecycleScope.launch {
            try {
                if (universityDao != null && isAdded && context != null) {
                    // 獲取總大學數
                    val totalCount = universityDao!!.getTotalCount()
                    totalUniversitiesText.text = totalCount.toString()
                    
                    // 獲取頂尖大學數（排名前50）
                    val topCount = universityDao!!.getTopUniversitiesCount(50)
                    topUniversitiesText.text = topCount.toString()
                    
                    // 獲取收藏數（這裡暫時使用0，可以後續添加收藏功能）
                    // 从数据库获取收藏数量
                    val favoritesCount = try {
                        val database = com.youthcareerguide.core.data.database.AppDatabase.getDatabase(requireContext())
                        val userId = com.youthcareerguide.core.data.session.UserSession.getCurrentUserId() ?: ""
                        kotlinx.coroutines.runBlocking {
                            database.universityFavoriteDao().getFavoriteCount(userId)
                        }
                    } catch (e: Exception) {
                        0
                    }
                    favoritesCountText.text = favoritesCount.toString()
                }
            } catch (e: Exception) {
                showToast("載入統計數據時發生錯誤: ${e.message}")
            }
        }
    }
    
    private fun loadPopularUniversities() {
        lifecycleScope.launch {
            try {
                if (universityDao != null) {
                    // 獲取排名前3的大學
                    val topUniversities = universityDao!!.getTopUniversities(3)
                    
                    // 清除現有的熱門大學
                    popularUniversitiesContainer.removeAllViews()
                    
                    // 動態創建熱門大學項目
                    if (isAdded && context != null) {
                        topUniversities.forEachIndexed { index, university ->
                            val universityView = createPopularUniversityView(university, index + 1)
                            popularUniversitiesContainer.addView(universityView)
                        }
                    }
                }
            } catch (e: Exception) {
                showToast("載入熱門大學時發生錯誤: ${e.message}")
            }
        }
    }
    
    private fun createPopularUniversityView(university: University, rank: Int): View {
        val inflater = LayoutInflater.from(context ?: return View(context))
        val view = inflater.inflate(R.layout.item_popular_university, popularUniversitiesContainer, false)
        
        // 設定大學資訊
        view.findViewById<TextView>(R.id.university_name).text = university.name
        view.findViewById<TextView>(R.id.university_info).text = "排名: #$rank | ${university.city}"
        
        // 設置點擊事件
        view.setOnClickListener {
            showUniversityDetails(university)
        }
        
        return view
    }
    
    private fun showUniversityInfoDialog(university: University) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_university_info, null)
        
        // 設定基本資訊
        dialogView.findViewById<TextView>(R.id.university_name).text = university.name
        dialogView.findViewById<TextView>(R.id.university_city).text = university.city
        dialogView.findViewById<TextView>(R.id.university_rank).text = "#${university.ranking}"
        dialogView.findViewById<TextView>(R.id.university_tuition).text = "HK$${String.format("%,d", university.tuition)}"
        
        // 創建對話框
        val dialog = androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(true)
            .create()
        
        // 設置按鈕事件
        dialogView.findViewById<android.widget.Button>(R.id.close_button).setOnClickListener {
            dialog.dismiss()
        }
        
        dialogView.findViewById<android.widget.Button>(R.id.regenerate_button).setOnClickListener {
            regenerateUniversityInfo(dialogView, university)
        }
        
        // 顯示載入狀態並生成大學資訊
        showLoadingState(dialogView)
        generateUniversityInfo(dialogView, university)
        
        dialog.show()
    }
    
    private fun showLoadingState(dialogView: View) {
        dialogView.findViewById<CardView>(R.id.loading_container).visibility = View.VISIBLE
        dialogView.findViewById<TextView>(R.id.university_info).visibility = View.GONE
        dialogView.findViewById<TextView>(R.id.loading_text).text = "正在生成大學資訊..."
    }
    
    private fun hideLoadingState(dialogView: View) {
        dialogView.findViewById<CardView>(R.id.loading_container).visibility = View.GONE
        dialogView.findViewById<TextView>(R.id.university_info).visibility = View.VISIBLE
    }
    
    private fun generateUniversityInfo(dialogView: View, university: University) {
        lifecycleScope.launch {
            try {
                val info = universityInfoGenerator?.getSavedUniversityInfo(university)
                if (info != null) {
                    // 使用已儲存的資訊
                    dialogView.findViewById<TextView>(R.id.university_info).text = info
                    hideLoadingState(dialogView)
                } else {
                    // 生成新的資訊
                    val generatedInfo = universityInfoGenerator?.generateUniversityInfo(university, saveToDatabase = true)
                    dialogView.findViewById<TextView>(R.id.university_info).text = generatedInfo ?: "無法獲取大學資訊"
                    hideLoadingState(dialogView)
                }
            } catch (e: Exception) {
                dialogView.findViewById<TextView>(R.id.university_info).text = "生成大學資訊時發生錯誤: ${e.message}"
                hideLoadingState(dialogView)
            }
        }
    }
    
    private fun regenerateUniversityInfo(dialogView: View, university: University) {
        showLoadingState(dialogView)
        dialogView.findViewById<TextView>(R.id.loading_text).text = "正在重新生成大學資訊..."
        
        lifecycleScope.launch {
            try {
                val info = universityInfoGenerator?.regenerateUniversityInfo(university)
                dialogView.findViewById<TextView>(R.id.university_info).text = info ?: "重新生成失敗"
                hideLoadingState(dialogView)
            } catch (e: Exception) {
                dialogView.findViewById<TextView>(R.id.university_info).text = "重新生成時發生錯誤: ${e.message}"
                hideLoadingState(dialogView)
            }
        }
    }
    
    private fun showToast(message: String) {
        if (isAdded && context != null) {
            android.widget.Toast.makeText(requireContext(), message, android.widget.Toast.LENGTH_SHORT).show()
        }
    }
}