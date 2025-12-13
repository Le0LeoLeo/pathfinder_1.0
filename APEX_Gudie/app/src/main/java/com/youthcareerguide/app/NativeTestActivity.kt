package com.youthcareerguide.app

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import com.youthcareerguide.app.databinding.ActivityNativeTestBinding
import java.text.SimpleDateFormat
import java.util.*

/**
 * 原生 Android 测试活动
 * 使用纯 XML 布局，无 WebView
 */
class NativeTestActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNativeTestBinding
    private var clickCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 使用 DataBinding
        binding = DataBindingUtil.setContentView(this, R.layout.activity_native_test)
        
        // 设置工具栏
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
        
        // 初始化界面
        initializeViews()
        
        // 设置点击事件
        setupClickListeners()
        
        // 设置下拉刷新
        binding.swipeRefreshLayout.setOnRefreshListener {
            refreshData()
        }
    }
    
    private fun initializeViews() {
        // 更新状态显示
        binding.tvNativeStatus.text = "✓ 正常"
        binding.tvDataBindingStatus.text = "✓ 已连接"
        binding.tvViewModelStatus.text = "✓ 活跃"
        
        // 显示欢迎消息
        binding.tvDynamicData.text = "欢迎使用原生 Android 界面！\n" +
                "这是一个纯 XML 布局，完全使用 Android 原生组件。\n" +
                "当前时间: ${getCurrentTime()}"
    }
    
    private fun setupClickListeners() {
        // 显示 Toast
        binding.btnShowToast.setOnClickListener {
            clickCount++
            Toast.makeText(
                this,
                "这是第 $clickCount 次点击！",
                Toast.LENGTH_SHORT
            ).show()
        }
        
        // 显示对话框
        binding.btnShowDialog.setOnClickListener {
            showCustomDialog()
        }
        
        // 更新数据
        binding.btnUpdateData.setOnClickListener {
            updateData()
        }
        
        // 获取用户信息
        binding.btnGetUserInfo.setOnClickListener {
            showUserInfo()
        }
    }
    
    private fun showCustomDialog() {
        AlertDialog.Builder(this)
            .setTitle("📱 原生对话框")
            .setMessage("这是一个标准的 Android AlertDialog。\n\n" +
                    "✓ 完全原生\n" +
                    "✓ Material Design\n" +
                    "✓ 无需 WebView")
            .setPositiveButton("确定") { dialog, _ ->
                dialog.dismiss()
                Toast.makeText(this, "对话框已关闭", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("取消") { dialog, _ ->
                dialog.cancel()
            }
            .show()
    }
    
    private fun updateData() {
        val currentTime = getCurrentTime()
        val newText = "数据已更新！\n\n" +
                "更新时间: $currentTime\n" +
                "点击次数: $clickCount\n" +
                "界面状态: 活跃\n" +
                "数据绑定: 正常"
        
        binding.tvDynamicData.text = newText
        
        // 显示更新动画
        binding.tvDynamicData.animate()
            .scaleX(0.9f)
            .scaleY(0.9f)
            .setDuration(100)
            .withEndAction {
                binding.tvDynamicData.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .setDuration(100)
                    .start()
            }
            .start()
        
        Toast.makeText(this, "✓ 数据已更新", Toast.LENGTH_SHORT).show()
    }
    
    private fun showUserInfo() {
        val userInfo = """
            👤 用户信息
            
            姓名: 测试用户
            身份: Android 开发者
            应用版本: 1.0.0
            设备型号: ${android.os.Build.MODEL}
            Android 版本: ${android.os.Build.VERSION.RELEASE}
            SDK 版本: ${android.os.Build.VERSION.SDK_INT}
            
            界面类型: 原生 XML
            使用组件: 
            • MaterialCardView
            • NestedScrollView
            • DataBinding
            • Material Design 3
        """.trimIndent()
        
        binding.tvDynamicData.text = userInfo
        
        Toast.makeText(this, "用户信息已加载", Toast.LENGTH_SHORT).show()
    }
    
    private fun refreshData() {
        // 模拟数据刷新
        binding.swipeRefreshLayout.postDelayed({
            initializeViews()
            binding.swipeRefreshLayout.isRefreshing = false
            Toast.makeText(this, "✓ 刷新成功", Toast.LENGTH_SHORT).show()
        }, 1000)
    }
    
    private fun getCurrentTime(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return dateFormat.format(Date())
    }
}





















