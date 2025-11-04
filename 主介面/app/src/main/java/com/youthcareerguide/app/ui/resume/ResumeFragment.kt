package com.youthcareerguide.app.ui.resume

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.youthcareerguide.app.databinding.FragmentResumeBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ResumeFragment : Fragment() {
    
    private var _binding: FragmentResumeBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: ResumeViewModel by viewModels()
    private lateinit var dataAdapter: ResumeDataAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResumeBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupClickListeners()
        observeData()
        
        // 檢查用戶是否已設置基本資料
        viewModel.checkUserSetup()
    }
    
    private fun setupRecyclerView() {
        dataAdapter = ResumeDataAdapter(
            onItemClick = { item ->
                // 點擊項目處理
                Toast.makeText(requireContext(), "點擊了: ${item.title}", Toast.LENGTH_SHORT).show()
            },
            onEditClick = { item ->
                // 點擊編輯按鈕處理
                Toast.makeText(requireContext(), "編輯: ${item.title}", Toast.LENGTH_SHORT).show()
            },
            onDeleteClick = { item ->
                // 點擊刪除按鈕處理
                Toast.makeText(requireContext(), "刪除: ${item.title}", Toast.LENGTH_SHORT).show()
            }
        )
        
        // TODO: 如果需要顯示數據列表，需要在布局中添加RecyclerView
        // binding.recyclerView.apply {
        //     layoutManager = LinearLayoutManager(requireContext())
        //     adapter = dataAdapter
        // }
    }
    
    private fun setupClickListeners() {
        binding.btnAddData.setOnClickListener {
            // 檢查用戶是否已設置基本資料
            lifecycleScope.launch {
                val userProfile = viewModel.getUserProfileOnce()
                if (userProfile?.isProfileComplete != true) {
                    // 跳轉到用戶資料設置
                    startActivity(Intent(requireContext(), UserSetupActivity::class.java))
                } else {
                    // 跳轉到資料類型選擇
                    startActivity(Intent(requireContext(), DataTypeSelectionActivity::class.java))
                }
            }
        }
        
        binding.btnGenerateResume.setOnClickListener {
            // TODO: 創建ResumeGenerationActivity或使用現有的活動
            // startActivity(Intent(requireContext(), ResumeGenerationActivity::class.java))
        }
    }
    
    private fun observeData() {
        // 觀察統計數據
        viewModel.certificateCount.observe(viewLifecycleOwner) { count ->
            binding.tvCertificateCount.text = count.toString()
        }
        
        viewModel.awardCount.observe(viewLifecycleOwner) { count ->
            binding.tvAwardCount.text = count.toString()
        }
        
        viewModel.volunteerHours.observe(viewLifecycleOwner) { hours ->
            binding.tvVolunteerHours.text = "${hours}小時"
        }
        
        // 觀察成績表狀態
        viewModel.gradeReports.observe(viewLifecycleOwner) { reports ->
            val grade1 = reports.any { it.gradeLevel == "高一" }
            val grade2 = reports.any { it.gradeLevel == "高二" }
            val grade3 = reports.any { it.gradeLevel == "高三" }
            
            binding.tvGrade1Status.text = if (grade1) "已加入" else "未加入"
            binding.tvGrade2Status.text = if (grade2) "已加入" else "未加入"
            binding.tvGrade3Status.text = if (grade3) "已加入" else "未加入"
            
            binding.tvGrade1Status.setTextColor(
                if (grade1) requireContext().getColor(android.R.color.holo_green_dark)
                else requireContext().getColor(android.R.color.holo_red_dark)
            )
            binding.tvGrade2Status.setTextColor(
                if (grade2) requireContext().getColor(android.R.color.holo_green_dark)
                else requireContext().getColor(android.R.color.holo_red_dark)
            )
            binding.tvGrade3Status.setTextColor(
                if (grade3) requireContext().getColor(android.R.color.holo_green_dark)
                else requireContext().getColor(android.R.color.holo_red_dark)
            )
        }
        
        // 觀察所有資料
        viewModel.allResumeData.observe(viewLifecycleOwner) { data ->
            dataAdapter.submitList(data)
        }
    }
    
    override fun onResume() {
        super.onResume()
        viewModel.refreshData()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}