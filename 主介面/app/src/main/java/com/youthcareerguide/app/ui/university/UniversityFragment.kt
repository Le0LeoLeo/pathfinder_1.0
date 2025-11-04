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
        
        android.util.Log.d("UniversityFragment", "========================================")
        android.util.Log.d("UniversityFragment", "🎬 onViewCreated() - Fragment 初始化")
        android.util.Log.d("UniversityFragment", "========================================")
        
        // 強制設置背景漸層
        view.setBackgroundResource(R.drawable.background_gradient)
        
        // 初始化視圖元素
        initializeViews(view)
        android.util.Log.d("UniversityFragment", "   ✓ Views 初始化完成")
        
        // 初始化資料庫和Repository
        initializeDatabase()
        android.util.Log.d("UniversityFragment", "   ✓ Database 初始化完成")
        
        // 設置事件處理
        setupEventHandlers()
        android.util.Log.d("UniversityFragment", "   ✓ Event Handlers 設置完成")
        
        // 設置RecyclerView
        setupRecyclerView()
        android.util.Log.d("UniversityFragment", "   ✓ RecyclerView 設置完成")
        
        // 載入初始資料
        android.util.Log.d("UniversityFragment", "   📂 開始載入初始資料...")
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
        // 大學資料庫已遷移至 Firebase
        val firebaseRepo = com.youthcareerguide.core.data.firebase.FirebaseUniversityRepository(
            com.google.firebase.firestore.FirebaseFirestore.getInstance(),
            requireContext().applicationContext
        )
        universityRepository = UniversityRepository(firebaseRepo)
        
        // UniversityInfoGenerator 需要 UniversityDao，暫時無法使用
        // universityInfoGenerator = UniversityInfoGenerator(
        //     apiKey = "sk-ea13fc4a7efe4bb786a3fc0c28bae6ce",
        //     universityDao = universityDao
        // )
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
        android.util.Log.d("UniversityFragment", "📂 loadInitialData() 被呼叫")
        
        // 載入統計數據
        android.util.Log.d("UniversityFragment", "   1️⃣ 載入統計數據...")
        loadStatistics()
        
        // 載入熱門大學
        android.util.Log.d("UniversityFragment", "   2️⃣ 載入熱門大學...")
        loadPopularUniversities()
        
        // 載入所有大學資料
        android.util.Log.d("UniversityFragment", "   3️⃣ 載入所有大學資料...")
        performSearch("")
    }
    
    private fun performSearch(query: String) {
        android.util.Log.d("UniversityFragment", "========================================")
        android.util.Log.d("UniversityFragment", "🔍 performSearch() 被呼叫")
        android.util.Log.d("UniversityFragment", "   query: '$query', sortOption: $currentSortOption")
        android.util.Log.d("UniversityFragment", "   universityRepository: ${universityRepository != null}")
        android.util.Log.d("UniversityFragment", "   universityAdapter: ${universityAdapter != null}")
        
        lifecycleScope.launch {
            try {
                if (universityRepository != null) {
                    android.util.Log.d("UniversityFragment", "   🌐 開始調用 repository.search()")
                    // 使用真實資料庫
                    val result = universityRepository!!.search(query, currentSortOption)
                    android.util.Log.d("UniversityFragment", "   📦 repository.search() 返回 Result")
                    
                    result.fold(
                        onSuccess = { universities ->
                            android.util.Log.d("UniversityFragment", "   ✅ 搜尋成功: ${universities.size} 所大學")
                            universities.forEachIndexed { index, univ ->
                                if (index < 5) { // 只記錄前5筆
                                    android.util.Log.d("UniversityFragment", "      [$index] ${univ.name} (${univ.city})")
                                }
                            }
                            
                            if (isAdded && context != null) {
                                android.util.Log.d("UniversityFragment", "   📊 更新 Adapter 資料")
                                universityAdapter?.updateData(universities)
                                android.util.Log.d("UniversityFragment", "   ✓ Adapter 已更新，itemCount: ${universityAdapter?.itemCount}")
                            } else {
                                android.util.Log.w("UniversityFragment", "   ⚠️ Fragment 未附加或 context 為 null，無法更新 UI")
                            }
                        },
                        onFailure = { e ->
                            android.util.Log.e("UniversityFragment", "   ❌ 搜尋失敗: ${e.message}", e)
                            showToast("搜尋失敗: ${e.message}")
                        }
                    )
                } else {
                    // 如果資料庫未初始化，顯示提示
                    android.util.Log.w("UniversityFragment", "   ⚠️ Repository 未初始化")
                    showToast("資料庫初始化中，請稍後再試")
                }
            } catch (e: Exception) {
                android.util.Log.e("UniversityFragment", "   ❌ 載入異常: ${e.message}", e)
                showToast("載入大學資料時發生錯誤: ${e.message}")
            }
        }
        android.util.Log.d("UniversityFragment", "========================================")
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
                    
                    // 獲取收藏數（UniversityFavoriteDao 已遷移至 Firebase，暫時使用 0）
                    val favoritesCount = 0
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