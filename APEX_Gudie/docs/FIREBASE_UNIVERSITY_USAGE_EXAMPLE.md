# 🎓 Firebase 大學資料使用範例

> **更新日期**：2024-10-25  
> **目標**：展示如何在 UI 中使用新的 Firebase 大學資料系統

---

## 📚 目錄

1. [基本使用](#基本使用)
2. [Fragment 中使用](#fragment-中使用)
3. [Compose 中使用](#compose-中使用)
4. [搜尋和篩選](#搜尋和篩選)
5. [離線支援](#離線支援)

---

## 🚀 基本使用

### 1. 初始化 Repository

在您的 Activity 或 Fragment 中：

```kotlin
import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.core.data.firebase.FirebaseUniversityRepository
import com.youthcareerguide.core.data.repository.UniversityRepository

class UniversityActivity : AppCompatActivity() {
    
    // 初始化 Firebase Firestore
    private val firestore by lazy { FirebaseFirestore.getInstance() }
    
    // 初始化 Firebase Repository
    private val firebaseRepo by lazy {
        FirebaseUniversityRepository(firestore)
    }
    
    // 初始化 University Repository（門面層）
    private val universityRepository by lazy {
        UniversityRepository(firebaseRepo)
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // ...
    }
}
```

---

### 2. 載入所有大學

```kotlin
private fun loadAllUniversities() {
    // 顯示加載動畫
    progressBar.visibility = View.VISIBLE
    
    lifecycleScope.launch {
        universityRepository.getAll(limit = 100).fold(
            onSuccess = { universities ->
                // 成功載入
                progressBar.visibility = View.GONE
                universityAdapter.submitList(universities)
                
                Log.d("University", "✅ 載入 ${universities.size} 所大學")
            },
            onFailure = { error ->
                // 載入失敗
                progressBar.visibility = View.GONE
                Toast.makeText(this@UniversityActivity,
                    "載入失敗：${error.message}", Toast.LENGTH_SHORT).show()
                
                Log.e("University", "❌ 載入失敗", error)
            }
        )
    }
}
```

---

### 3. 搜尋大學

```kotlin
private fun searchUniversities(query: String) {
    lifecycleScope.launch {
        universityRepository.search(
            query = query,
            sort = SortOption.RANKING_ASC
        ).fold(
            onSuccess = { universities ->
                universityAdapter.submitList(universities)
                resultCountText.text = "找到 ${universities.size} 所大學"
            },
            onFailure = { error ->
                Toast.makeText(this@UniversityActivity,
                    "搜尋失敗", Toast.LENGTH_SHORT).show()
            }
        )
    }
}
```

---

### 4. 即時監聽（Real-time）

```kotlin
private fun observeUniversities() {
    lifecycleScope.launch {
        universityRepository.observeUniversities().collect { universities ->
            // 每次資料更新都會觸發
            universityAdapter.submitList(universities)
            Log.d("University", "📡 即時更新：${universities.size} 所大學")
        }
    }
}
```

---

## 📱 Fragment 中使用

### 完整示例：`UniversityFragment.kt`

```kotlin
package com.youthcareerguide.app.ui.university

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.viewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.FirebaseFirestore
import com.youthcareerguide.app.R
import com.youthcareerguide.core.data.firebase.FirebaseUniversityRepository
import com.youthcareerguide.core.data.firebase.model.FirebaseUniversity
import com.youthcareerguide.core.data.model.SortOption
import com.youthcareerguide.core.data.repository.UniversityRepository
import kotlinx.coroutines.launch

class UniversityFragment : Fragment() {
    
    // UI 元件
    private lateinit var searchEditText: TextInputEditText
    private lateinit var sortByRankButton: MaterialButton
    private lateinit var sortByNameButton: MaterialButton
    private lateinit var recyclerView: RecyclerView
    
    // Repository（Firebase 版本）
    private val universityRepository by lazy {
        val firestore = FirebaseFirestore.getInstance()
        val firebaseRepo = FirebaseUniversityRepository(firestore)
        UniversityRepository(firebaseRepo)
    }
    
    // Adapter
    private val universityAdapter by lazy {
        FirebaseUniversityAdapter(
            onItemClick = { university -> showUniversityDetail(university) }
        )
    }
    
    private var currentSortOption = SortOption.RANKING_ASC
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_university, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initializeViews(view)
        setupRecyclerView()
        setupEventHandlers()
        loadUniversities()
    }
    
    private fun initializeViews(view: View) {
        searchEditText = view.findViewById(R.id.search_edit_text)
        sortByRankButton = view.findViewById(R.id.btn_sort_by_rank)
        sortByNameButton = view.findViewById(R.id.btn_sort_by_name)
        recyclerView = view.findViewById(R.id.university_recycler_view)
    }
    
    private fun setupRecyclerView() {
        recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = universityAdapter
        }
    }
    
    private fun setupEventHandlers() {
        // 搜尋按鈕
        searchEditText.setOnEditorActionListener { _, _, _ ->
            val query = searchEditText.text.toString()
            searchUniversities(query)
            true
        }
        
        // 排名排序按鈕
        sortByRankButton.setOnClickListener {
            currentSortOption = SortOption.RANKING_ASC
            loadUniversities()
        }
        
        // 名稱排序按鈕
        sortByNameButton.setOnClickListener {
            currentSortOption = SortOption.NAME_ASC
            loadUniversities()
        }
    }
    
    private fun loadUniversities() {
        lifecycleScope.launch {
            universityRepository.getAll(limit = 100).fold(
                onSuccess = { universities ->
                    universityAdapter.submitList(universities)
                },
                onFailure = { error ->
                    // 處理錯誤
                }
            )
        }
    }
    
    private fun searchUniversities(query: String) {
        lifecycleScope.launch {
            universityRepository.search(query, currentSortOption).fold(
                onSuccess = { universities ->
                    universityAdapter.submitList(universities)
                },
                onFailure = { error ->
                    // 處理錯誤
                }
            )
        }
    }
    
    private fun showUniversityDetail(university: FirebaseUniversity) {
        // 顯示詳細資訊
    }
}
```

---

### Adapter 範例：`FirebaseUniversityAdapter.kt`

```kotlin
package com.youthcareerguide.app.ui.university

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.youthcareerguide.app.R
import com.youthcareerguide.core.data.firebase.model.FirebaseUniversity

class FirebaseUniversityAdapter(
    private val onItemClick: (FirebaseUniversity) -> Unit
) : ListAdapter<FirebaseUniversity, FirebaseUniversityAdapter.ViewHolder>(DiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_university, parent, false)
        return ViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val university = getItem(position)
        holder.bind(university)
    }
    
    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameText: TextView = itemView.findViewById(R.id.university_name)
        private val cityText: TextView = itemView.findViewById(R.id.university_city)
        private val rankingText: TextView = itemView.findViewById(R.id.university_ranking)
        
        fun bind(university: FirebaseUniversity) {
            nameText.text = university.name
            cityText.text = university.city
            rankingText.text = "排名：${university.ranking?.domestic ?: "N/A"}"
            
            itemView.setOnClickListener {
                onItemClick(university)
            }
        }
    }
    
    private class DiffCallback : DiffUtil.ItemCallback<FirebaseUniversity>() {
        override fun areItemsTheSame(
            oldItem: FirebaseUniversity,
            newItem: FirebaseUniversity
        ): Boolean = oldItem.id == newItem.id
        
        override fun areContentsTheSame(
            oldItem: FirebaseUniversity,
            newItem: FirebaseUniversity
        ): Boolean = oldItem == newItem
    }
}
```

---

## 🎨 Compose 中使用

### ViewModel

```kotlin
package com.youthcareerguide.app.ui.university

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youthcareerguide.core.data.firebase.model.FirebaseUniversity
import com.youthcareerguide.core.data.model.SortOption
import com.youthcareerguide.core.data.repository.UniversityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class UniversityViewModel @Inject constructor(
    private val repository: UniversityRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<UniversityUiState>(UniversityUiState.Loading)
    val uiState: StateFlow<UniversityUiState> = _uiState.asStateFlow()
    
    init {
        loadUniversities()
    }
    
    fun loadUniversities() {
        viewModelScope.launch {
            _uiState.value = UniversityUiState.Loading
            
            repository.getAll().fold(
                onSuccess = { universities ->
                    _uiState.value = UniversityUiState.Success(universities)
                },
                onFailure = { error ->
                    _uiState.value = UniversityUiState.Error(error.message ?: "Unknown error")
                }
            )
        }
    }
    
    fun search(query: String, sort: SortOption = SortOption.RANKING_ASC) {
        viewModelScope.launch {
            _uiState.value = UniversityUiState.Loading
            
            repository.search(query, sort).fold(
                onSuccess = { universities ->
                    _uiState.value = UniversityUiState.Success(universities)
                },
                onFailure = { error ->
                    _uiState.value = UniversityUiState.Error(error.message ?: "Search failed")
                }
            )
        }
    }
}

sealed class UniversityUiState {
    object Loading : UniversityUiState()
    data class Success(val universities: List<FirebaseUniversity>) : UniversityUiState()
    data class Error(val message: String) : UniversityUiState()
}
```

### Compose UI

```kotlin
package com.youthcareerguide.app.ui.university

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.youthcareerguide.core.data.firebase.model.FirebaseUniversity

@Composable
fun UniversityScreen(
    viewModel: UniversityViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // 標題
        Text(
            text = "大學列表",
            style = MaterialTheme.typography.headlineLarge
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // 內容
        when (val state = uiState) {
            is UniversityUiState.Loading -> {
                CircularProgressIndicator()
            }
            is UniversityUiState.Success -> {
                UniversityList(
                    universities = state.universities,
                    onUniversityClick = { /* 處理點擊 */ }
                )
            }
            is UniversityUiState.Error -> {
                Text(
                    text = "錯誤：${state.message}",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun UniversityList(
    universities: List<FirebaseUniversity>,
    onUniversityClick: (FirebaseUniversity) -> Unit
) {
    LazyColumn {
        items(universities) { university ->
            UniversityItem(
                university = university,
                onClick = { onUniversityClick(university) }
            )
        }
    }
}

@Composable
fun UniversityItem(
    university: FirebaseUniversity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = university.name,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = university.city,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "排名：${university.ranking?.domestic ?: "N/A"}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
```

---

## 🔍 搜尋和篩選

### 按城市篩選

```kotlin
private fun filterByCity(city: String) {
    lifecycleScope.launch {
        universityRepository.getByCity(city).fold(
            onSuccess = { universities ->
                universityAdapter.submitList(universities)
                Toast.makeText(requireContext(),
                    "找到 ${universities.size} 所位於${city}的大學",
                    Toast.LENGTH_SHORT).show()
            },
            onFailure = { error ->
                Toast.makeText(requireContext(),
                    "篩選失敗", Toast.LENGTH_SHORT).show()
            }
        )
    }
}
```

### 獲取排名前 10

```kotlin
private fun loadTopUniversities() {
    lifecycleScope.launch {
        universityRepository.getTopUniversities(limit = 10).fold(
            onSuccess = { universities ->
                topUniversitiesAdapter.submitList(universities)
            },
            onFailure = { error ->
                // 處理錯誤
            }
        )
    }
}
```

---

## 💾 離線支援

Firebase 自動提供離線快取！

### 確保離線功能啟用

在 Application 類中：

```kotlin
class YouthCareerGuideApp : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // 配置 Firestore 離線支援
        val settings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)  // 啟用離線快取
            .setCacheSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
            .build()
        
        FirebaseFirestore.getInstance().firestoreSettings = settings
        
        Log.d("App", "✅ Firebase 離線支援已啟用")
    }
}
```

### 離線狀態提示

```kotlin
private fun checkOfflineStatus() {
    // 監聽網路狀態
    val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = connectivityManager.activeNetwork
    
    if (network == null) {
        // 離線模式
        offlineIndicator.visibility = View.VISIBLE
        Toast.makeText(this,
            "離線模式：顯示快取資料", Toast.LENGTH_SHORT).show()
    } else {
        // 線上模式
        offlineIndicator.visibility = View.GONE
    }
}
```

---

## 📊 統計數據

### 獲取大學總數

```kotlin
private fun loadStatistics() {
    lifecycleScope.launch {
        universityRepository.getAll().fold(
            onSuccess = { universities ->
                totalUniversitiesText.text = "共 ${universities.size} 所大學"
                
                val publicCount = universities.count { it.type == "PUBLIC" }
                val privateCount = universities.count { it.type == "PRIVATE" }
                
                statisticsText.text = "公立：$publicCount | 私立：$privateCount"
            },
            onFailure = { error ->
                // 處理錯誤
            }
        )
    }
}
```

---

## 🎯 完整示例：搜尋功能

```kotlin
class UniversitySearchActivity : AppCompatActivity() {
    
    private lateinit var searchEditText: EditText
    private lateinit var searchButton: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    
    private val universityRepository by lazy {
        val firestore = FirebaseFirestore.getInstance()
        val firebaseRepo = FirebaseUniversityRepository(firestore)
        UniversityRepository(firebaseRepo)
    }
    
    private val adapter by lazy {
        FirebaseUniversityAdapter { university ->
            showUniversityDetail(university)
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_university_search)
        
        searchEditText = findViewById(R.id.search_edit_text)
        searchButton = findViewById(R.id.search_button)
        recyclerView = findViewById(R.id.recycler_view)
        progressBar = findViewById(R.id.progress_bar)
        
        recyclerView.adapter = adapter
        
        searchButton.setOnClickListener {
            val query = searchEditText.text.toString()
            if (query.isNotBlank()) {
                searchUniversities(query)
            }
        }
    }
    
    private fun searchUniversities(query: String) {
        progressBar.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            universityRepository.search(
                query = query,
                sort = SortOption.RANKING_ASC
            ).fold(
                onSuccess = { universities ->
                    progressBar.visibility = View.GONE
                    adapter.submitList(universities)
                    
                    Toast.makeText(this@UniversitySearchActivity,
                        "找到 ${universities.size} 所大學", Toast.LENGTH_SHORT).show()
                },
                onFailure = { error ->
                    progressBar.visibility = View.GONE
                    Toast.makeText(this@UniversitySearchActivity,
                        "搜尋失敗：${error.message}", Toast.LENGTH_LONG).show()
                }
            )
        }
    }
    
    private fun showUniversityDetail(university: FirebaseUniversity) {
        val intent = Intent(this, UniversityDetailActivity::class.java)
        intent.putExtra("university_id", university.id)
        startActivity(intent)
    }
}
```

---

## ✅ 總結

### 主要變化

| 舊代碼（Room） | 新代碼（Firebase） |
|--------------|------------------|
| `universityDao.getAll()` | `universityRepository.getAll()` |
| `Flow<List<University>>` | `Result<List<FirebaseUniversity>>` |
| `dao.searchByName(query)` | `repository.search(query, sort)` |
| 自動 Flow 更新 | 需要手動調用或使用 `observeUniversities()` |

### 優點

✅ **即時同步**：資料自動從雲端同步  
✅ **離線支援**：自動快取，無需額外配置  
✅ **多設備訪問**：用戶可以在不同設備查看相同資料  
✅ **易於維護**：資料更新不需要應用更新

---

**需要幫助？** 查看 `MIGRATION_TO_FIREBASE.md` 或 `FIREBASE_INTEGRATION_GUIDE.md`

**版本：** 1.0  
**最後更新：** 2024-10-25

