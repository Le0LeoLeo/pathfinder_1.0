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
import com.youthcareerguide.app.ui.resume.utils.UserProfileManager
import com.youthcareerguide.app.data.model.UserProfile
import java.util.Date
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
                // 首先嘗試從UserProfileManager獲取資料
                val userProfileManager = UserProfileManager(requireContext())
                val userProfile = userProfileManager.getUserProfile()
                
                if (userProfile != null) {
                    // 從UserProfile創建User對象
                    currentUser = User(
                        id = userProfile.userId,
                        name = userProfile.name,
                        age = 20, // 默認年齡
                        grade = 12, // 默認年級
                        interests = userProfile.interests.ifBlank { userProfile.city },
                        dreamUniversity = userProfile.dreamUniversity.ifBlank { userProfile.dreamMajor },
                        phone = userProfile.phone
                    )
                    
                    // 填充表單
                    view.findViewById<android.widget.EditText>(R.id.et_name).setText(userProfile.name)
                    view.findViewById<android.widget.EditText>(R.id.et_age).setText("20") // 默認年齡
                    view.findViewById<android.widget.EditText>(R.id.et_grade).setText("12") // 默認年級
                    view.findViewById<android.widget.EditText>(R.id.et_interests).setText(userProfile.interests.ifBlank { userProfile.city })
                    view.findViewById<android.widget.EditText>(R.id.et_dream_university).setText(userProfile.dreamUniversity.ifBlank { userProfile.dreamMajor })
                    view.findViewById<android.widget.EditText>(R.id.et_phone).setText(userProfile.phone)
                } else {
                    // 如果UserProfileManager沒有資料，嘗試從數據庫獲取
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
                
                // 1. 更新UserProfileManager
                val userProfileManager = UserProfileManager(requireContext())
                val userProfile = UserProfile(
                    userId = userId,
                    name = name,
                    email = "", // 保持原有email
                    phone = phone,
                    city = "", // 保持原有city
                    postalCode = "", // 保持原有postalCode
                    dreamUniversity = dreamUniversity,
                    dreamMajor = interests, // 使用interests作為dreamMajor
                    interests = interests,
                    isProfileComplete = true,
                    updatedAt = Date()
                )
                userProfileManager.saveUserProfile(userProfile)
                
                // 2. 更新數據庫
                val updatedUser = currentUser?.copy(
                    name = name,
                    age = age,
                    grade = grade,
                    interests = interests,
                    dreamUniversity = dreamUniversity,
                    phone = phone,
                    updatedAt = System.currentTimeMillis()
                ) ?: User(
                    id = userId,
                    name = name,
                    age = age,
                    grade = grade,
                    interests = interests,
                    dreamUniversity = dreamUniversity,
                    phone = phone
                )
                
                val updateResult = withContext(Dispatchers.IO) {
                    userRepository.updateUser(updatedUser)
                }
                
                when (updateResult) {
                    is Result.Success -> {
                        Toast.makeText(requireContext(), "個人資料已更新", Toast.LENGTH_SHORT).show()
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