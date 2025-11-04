package com.example.unidb

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import android.widget.SearchView
import com.example.unidb.data.SortOption
import com.example.unidb.databinding.ActivityMainBinding
import com.example.unidb.ext.setOnItemSelectedListener
import com.example.unidb.ui.MainViewModel
import com.example.unidb.ui.UniversityAdapter
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import android.widget.Toast
import com.example.unidb.debug.ApiKeyTest
import com.example.unidb.debug.DatabaseTest
import com.example.unidb.debug.ImageDebugTest
import com.example.unidb.debug.ImageUrlTest
import com.example.unidb.debug.ImageLoadTest

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private val adapter = UniversityAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter


        ArrayAdapter.createFromResource(
            this,
            R.array.sort_options,
            android.R.layout.simple_spinner_item
        ).also { arrAdapter ->
            arrAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerSort.adapter = arrAdapter
        }
        
        // 設置默認排序為 "排名 ↑" (position 2)
        binding.spinnerSort.setSelection(2)

        binding.spinnerSort.setOnItemSelectedListener(
            onItemSelected = { position ->
                viewModel.setSort(
                    when (position) {
                        0 -> SortOption.NAME_ASC
                        1 -> SortOption.NAME_DESC
                        2 -> SortOption.RANKING_ASC
                        3 -> SortOption.RANKING_DESC
                        4 -> SortOption.TUITION_ASC
                        5 -> SortOption.TUITION_DESC
                        6 -> SortOption.EXTERNAL_RANK_ASC
                        7 -> SortOption.EXTERNAL_RANK_DESC
                        else -> SortOption.EXTERNAL_SCORE_DESC
                    }
                )
            }
        )

        // 搜索欄默認收起狀態
        binding.searchView.isIconified = true
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                val searchQuery = query?.toString()?.trim().orEmpty()
                viewModel.setQuery(searchQuery)
                // 如果搜索為空，收起搜索欄
                if (searchQuery.isEmpty()) {
                    binding.searchView.isIconified = true
                    binding.searchView.clearFocus()
                }
                return true
            }
            override fun onQueryTextChange(newText: String?): Boolean {
                val searchQuery = newText?.toString()?.trim().orEmpty()
                viewModel.setQuery(searchQuery)
                return true
            }
        })

        lifecycleScope.launch {
            viewModel.universities.collectLatest { list ->
                adapter.submitList(list)
            }
        }


        // 設置刷新按鈕
        binding.btnRefresh.setOnClickListener {
            viewModel.refreshExternalRanking()
        }

        // 監聽刷新狀態
        lifecycleScope.launch {
            viewModel.isRefreshing.collectLatest { isRefreshing ->
                binding.btnRefresh.isEnabled = !isRefreshing
                binding.btnRefresh.text = if (isRefreshing) getString(R.string.refreshing) else getString(R.string.refresh_button)
            }
        }

        // 監聽刷新進度
        lifecycleScope.launch {
            viewModel.refreshProgress.collectLatest { progress ->
                if (progress.isNotEmpty()) {
                    binding.btnRefresh.text = progress
                }
            }
        }

        lifecycleScope.launch {
            viewModel.events.collectLatest { msg ->
                Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
            }
        }

        // 測試 API 金鑰
        ApiKeyTest.logApiKey()
        
        // 測試數據庫
        DatabaseTest.testDatabase(this)
        
        // 檢查圖片數據
        ImageDebugTest.checkImageData(this)
        
        // 測試圖片URL清理功能
        ImageUrlTest.testImageUrlCleaning(this)
        
        // 測試圖片載入功能
        ImageLoadTest.testMultipleImages(this)
        
        // 檢查是否為首次開啟，如果是則自動刷新
        viewModel.checkAndPerformFirstTimeRefresh()
    }
}


