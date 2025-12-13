package com.youthcareerguide.app.ui.settings

import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.youthcareerguide.app.R
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.common.Result
// import com.youthcareerguide.app.ui.resume.utils.UserProfileManager
// import com.youthcareerguide.app.data.model.UserProfile
// import java.util.Date
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 編輯個人資料 Fragment
 */
class EditProfileFragment : Fragment() {
    
    private lateinit var userRepository: UserRepositoryImpl
    private var currentUser: User? = null
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_edit_profile, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // 初始化資料庫
        val database = AppDatabase.getDatabase(requireContext())
        userRepository = UserRepositoryImpl(database.userDao())
        
        // 設置按鈕事件
        setupButtons(view)
        
        // 載入用戶資料
        loadUserData(view)
    }
    
    private fun setupButtons(view: View) {
        // 返回按鈕
        view.findViewById<View>(R.id.btn_back).setOnClickListener {
            findNavController().navigateUp()
        }
        
        // 保存按鈕
        view.findViewById<View>(R.id.btn_save).setOnClickListener {
            saveUserData(view)
        }
    }
    
    private fun loadUserData(view: View) {
        lifecycleScope.launch {
            try {
                // 從數據庫獲取用戶資料
                val userId = "user_1"
                val result = withContext(Dispatchers.IO) {
                    userRepository.getUserById(userId)
                }
                
                when (result) {
                    is Result.Success -> {
                        currentUser = result.data
                        // 填充表單
                        currentUser?.let { user ->
                            view.findViewById<android.widget.EditText>(R.id.et_name).setText(user.name)
                            view.findViewById<android.widget.EditText>(R.id.et_age).setText(user.age.toString())
                            view.findViewById<android.widget.EditText>(R.id.et_grade).setText(user.grade.toString())
                            view.findViewById<android.widget.EditText>(R.id.et_interests).setText(user.interests)
                            view.findViewById<android.widget.EditText>(R.id.et_dream_university).setText(user.dreamUniversity)
                            view.findViewById<android.widget.EditText>(R.id.et_phone).setText(user.phone ?: "")
                        }
                    }
                    is Result.Error -> {
                        // 如果用戶不存在，創建一個默認用戶
                        val defaultUser = User(
                            id = userId,
                            name = "",
                            age = 18,
                            grade = 12,
                            interests = "",
                            dreamUniversity = ""
                        )
                        val createResult = withContext(Dispatchers.IO) {
                            userRepository.createUser(defaultUser)
                        }
                        when (createResult) {
                            is Result.Success -> {
                                currentUser = defaultUser
                            }
                            is Result.Error -> {
                                Toast.makeText(requireContext(), "創建用戶失敗: ${createResult.exception.message}", Toast.LENGTH_SHORT).show()
                                return@launch
                            }
                            is Result.Loading -> {
                                // 處理載入狀態
                            }
                        }
                    }
                    is Result.Loading -> {
                        // 處理載入狀態
                    }
                }
                
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "載入用戶資料失敗: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun saveUserData(view: View) {
        val name = view.findViewById<android.widget.EditText>(R.id.et_name).text.toString().trim()
        val ageText = view.findViewById<android.widget.EditText>(R.id.et_age).text.toString().trim()
        val gradeText = view.findViewById<android.widget.EditText>(R.id.et_grade).text.toString().trim()
        val interests = view.findViewById<android.widget.EditText>(R.id.et_interests).text.toString().trim()
        val dreamUniversity = view.findViewById<android.widget.EditText>(R.id.et_dream_university).text.toString().trim()
        val phone = view.findViewById<android.widget.EditText>(R.id.et_phone).text.toString().trim()
        
        // 驗證輸入
        if (TextUtils.isEmpty(name)) {
            Toast.makeText(requireContext(), "請輸入姓名", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (TextUtils.isEmpty(ageText)) {
            Toast.makeText(requireContext(), "請輸入年齡", Toast.LENGTH_SHORT).show()
            return
        }
        
        val age = try {
            ageText.toInt()
        } catch (e: NumberFormatException) {
            Toast.makeText(requireContext(), "年齡必須是數字", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (age < 1 || age > 100) {
            Toast.makeText(requireContext(), "年齡必須在1-100之間", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (TextUtils.isEmpty(gradeText)) {
            Toast.makeText(requireContext(), "請輸入年級", Toast.LENGTH_SHORT).show()
            return
        }
        
        val grade = try {
            gradeText.toInt()
        } catch (e: NumberFormatException) {
            Toast.makeText(requireContext(), "年級必須是數字", Toast.LENGTH_SHORT).show()
            return
        }
        
        if (grade < 10 || grade > 16) {
            Toast.makeText(requireContext(), "年級必須在10-16之間（高中一年級到大學四年級）", Toast.LENGTH_SHORT).show()
            return
        }
        
        // 更新用戶資料
        lifecycleScope.launch {
            try {
                val userId = currentUser?.id ?: "user_1"
                
                // 檢查資料是否完整（必填欄位：姓名、年齡、年級）
                val isComplete = name.isNotBlank() && age > 0 && grade > 0
                
                // 更新數據庫
                val updatedUser = currentUser?.copy(
                    name = name,
                    age = age,
                    grade = grade,
                    interests = interests,
                    dreamUniversity = dreamUniversity,
                    phone = phone,
                    isProfileComplete = isComplete, // ✅ 設置資料完整性標誌
                    updatedAt = System.currentTimeMillis()
                ) ?: User(
                    id = userId,
                    name = name,
                    age = age,
                    grade = grade,
                    interests = interests,
                    dreamUniversity = dreamUniversity,
                    phone = phone,
                    isProfileComplete = isComplete // ✅ 設置資料完整性標誌
                )
                
                val updateResult = withContext(Dispatchers.IO) {
                    userRepository.updateUser(updatedUser)
                }
                
                when (updateResult) {
                    is Result.Success -> {
                        val message = if (isComplete) {
                            "個人資料已更新並標記為完整"
                        } else {
                            "個人資料已更新（部分資料未填寫）"
                        }
                        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                        findNavController().navigateUp()
                    }
                    is Result.Error -> {
                        Toast.makeText(requireContext(), "保存失敗: ${updateResult.exception.message}", Toast.LENGTH_SHORT).show()
                    }
                    is Result.Loading -> {
                        // 處理載入狀態
                    }
                }
                
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "保存失敗: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}