package com.youthcareerguide.app

import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.youthcareerguide.app.R
import com.youthcareerguide.core.data.database.AppDatabase
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.data.repository.UserRepository
import com.youthcareerguide.core.data.repository.impl.UserRepositoryImpl
import com.youthcareerguide.core.data.session.UserSession
import com.youthcareerguide.core.data.service.UserUniversityRecommendationService
import com.youthcareerguide.app.di.RepositoryProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 註冊活動
 * 使用新UI設計的XML佈局
 */
class RegisterActivity : AppCompatActivity() {
    
    private lateinit var userRepository: UserRepository
    private var existingUser: User? = null
    private var isEditMode = false
    
    // UI Components
    private lateinit var titleText: android.widget.TextView
    private lateinit var subtitleText: android.widget.TextView
    private lateinit var nameInput: TextInputEditText
    private lateinit var ageInput: TextInputEditText
    private lateinit var gradeInput: AutoCompleteTextView
    private lateinit var interestsInput: TextInputEditText
    private lateinit var dreamUniversityInput: TextInputEditText
    private lateinit var dreamMajorInput: TextInputEditText
    private lateinit var universityBudgetInput: TextInputEditText
    private lateinit var financialCapabilityInput: TextInputEditText
    private lateinit var cityInput: TextInputEditText
    private lateinit var registerButton: MaterialButton
    private lateinit var nameError: android.widget.TextView
    private lateinit var ageError: android.widget.TextView
    private lateinit var gradeError: android.widget.TextView
    private lateinit var errorMessage: android.widget.TextView
    
    // Grade options - 使用与GradeDataManager相同的结构
    // 注意：User中的grade值直接使用GradeOption的grade值（高中1-3，大学1-4）
    // 这可能导致无法区分高中1和大学1，但保持与RegisterScreen一致
    private data class GradeOptionData(
        val displayName: String,
        val grade: Int,
        val isUniversity: Boolean
    )
    
    private val gradeOptions = listOf(
        GradeOptionData("高中一年級", 1, false),
        GradeOptionData("高中二年級", 2, false),
        GradeOptionData("高中三年級", 3, false),
        GradeOptionData("大學一年級", 1, true),
        GradeOptionData("大學二年級", 2, true),
        GradeOptionData("大學三年級", 3, true),
        GradeOptionData("大學四年級", 4, true)
    )
    
    private var selectedGrade: GradeOptionData? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 強制設置為直屏模式
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        
        setContentView(R.layout.activity_register)
        
        // 初始化數據庫和Repository
        val database = AppDatabase.getDatabase(this)
        userRepository = UserRepositoryImpl(database.userDao())
        
        // 初始化UI組件
        initViews()
        
        // 設置年級選擇器
        setupGradeSelector()
        
        // 檢查是否有現有用戶資料（編輯模式）
        checkExistingUser()
        
        // 設置表單驗證
        setupFormValidation()
        
        // 設置註冊按鈕
        registerButton.setOnClickListener {
            android.util.Log.d("RegisterActivity", "========================================")
            android.util.Log.d("RegisterActivity", "🔘🔘🔘 保存按鈕被點擊 🔘🔘🔘")
            android.util.Log.d("RegisterActivity", "   時間戳: ${System.currentTimeMillis()}")
            android.util.Log.d("RegisterActivity", "   按鈕 enabled: ${registerButton.isEnabled}")
            android.util.Log.d("RegisterActivity", "   按鈕 visible: ${registerButton.visibility == View.VISIBLE}")
            android.util.Log.d("RegisterActivity", "   按鈕 clickable: ${registerButton.isClickable}")
            android.util.Log.d("RegisterActivity", "========================================")
            
            if (validateForm()) {
                android.util.Log.d("RegisterActivity", "✅ 表單驗證通過，開始保存")
                registerUser()
            } else {
                android.util.Log.w("RegisterActivity", "⚠️ 表單驗證失敗")
            }
        }
        
        // 監聽按鈕狀態變化
        registerButton.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) {
                android.util.Log.d("RegisterActivity", "📍 按鈕已附加到窗口")
                android.util.Log.d("RegisterActivity", "   按鈕位置: ${registerButton.left}, ${registerButton.top}")
                android.util.Log.d("RegisterActivity", "   按鈕大小: ${registerButton.width}x${registerButton.height}")
            }
            
            override fun onViewDetachedFromWindow(v: View) {
                android.util.Log.d("RegisterActivity", "📍 按鈕已從窗口分離")
            }
        })
    }
    
    private fun initViews() {
        titleText = findViewById(R.id.titleText)
        subtitleText = findViewById(R.id.subtitleText)
        nameInput = findViewById(R.id.nameInput)
        ageInput = findViewById(R.id.ageInput)
        gradeInput = findViewById(R.id.gradeInput)
        interestsInput = findViewById(R.id.interestsInput)
        dreamUniversityInput = findViewById(R.id.dreamUniversityInput)
        dreamMajorInput = findViewById(R.id.dreamMajorInput)
        universityBudgetInput = findViewById(R.id.universityBudgetInput)
        financialCapabilityInput = findViewById(R.id.financialCapabilityInput)
        cityInput = findViewById(R.id.cityInput)
        registerButton = findViewById(R.id.registerButton)
        nameError = findViewById(R.id.nameError)
        ageError = findViewById(R.id.ageError)
        gradeError = findViewById(R.id.gradeError)
        errorMessage = findViewById(R.id.errorMessage)
    }
    
    private fun setupGradeSelector() {
        val gradeNames = gradeOptions.map { it.displayName }
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, gradeNames)
        gradeInput.setAdapter(adapter)
        gradeInput.setOnItemClickListener { _, _, position, _ ->
            selectedGrade = gradeOptions[position]
            gradeError.visibility = View.GONE
            updateRegisterButtonState()
        }
    }
    
    private fun checkExistingUser() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                userRepository.getAllUsers().collect { userResult ->
                    when (userResult) {
                        is com.youthcareerguide.core.common.Result.Success -> {
                            val users = userResult.data
                            if (users.isNotEmpty()) {
                                existingUser = users.first()
                                isEditMode = true
                                Log.d("RegisterActivity", "編輯模式：找到現有用戶 ${existingUser?.name}")
                                
                                withContext(Dispatchers.Main) {
                                    loadUserData()
                                }
                            } else {
                                isEditMode = false
                                Log.d("RegisterActivity", "註冊模式：沒有現有用戶")
                            }
                        }
                        else -> {
                            isEditMode = false
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("RegisterActivity", "檢查現有用戶時發生錯誤", e)
                isEditMode = false
            }
        }
    }
    
    private fun loadUserData() {
        existingUser?.let { user ->
            titleText.text = getString(R.string.register_edit_title)
            subtitleText.text = getString(R.string.register_edit_subtitle)
            registerButton.text = getString(R.string.register_button_edit)
            
            nameInput.setText(user.name)
            ageInput.setText(user.age.toString())
            
            // 設置年級
            // 注意：由于User中的grade值无法区分高中和大学，我们优先匹配高中
            // 如果用户年龄较大（>=18），则优先匹配大学
            val preferUniversity = user.age >= 18
            val gradeOption = if (preferUniversity) {
                // 优先匹配大学
                gradeOptions.find { it.isUniversity && it.grade == user.grade } 
                    ?: gradeOptions.find { !it.isUniversity && it.grade == user.grade }
            } else {
                // 优先匹配高中
                gradeOptions.find { !it.isUniversity && it.grade == user.grade }
                    ?: gradeOptions.find { it.isUniversity && it.grade == user.grade }
            }
            gradeOption?.let {
                gradeInput.setText(it.displayName, false)
                selectedGrade = it
            }
            
            interestsInput.setText(user.interests ?: "")
            dreamUniversityInput.setText(user.dreamUniversity ?: "")
            dreamMajorInput.setText(user.dreamMajor ?: "")
            universityBudgetInput.setText(user.universityBudget ?: "")
            financialCapabilityInput.setText(user.financialCapability ?: "")
            cityInput.setText(user.city ?: "")
            
            // 加載數據後更新按鈕狀態
            updateRegisterButtonState()
        }
    }
    
    private fun setupFormValidation() {
        // 添加文本監聽器以實時驗證
        nameInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                validateName()
                updateRegisterButtonState()
            }
        })
        
        ageInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                validateAge()
                updateRegisterButtonState()
            }
        })
    }
    
    private fun validateName(): Boolean {
        val name = nameInput.text?.toString()?.trim() ?: ""
        return when {
            name.isBlank() -> {
                showError(nameError, getString(R.string.error_name_required))
                false
            }
            name.length < 2 -> {
                showError(nameError, getString(R.string.error_name_length))
                false
            }
            else -> {
                hideError(nameError)
                true
            }
        }
    }
    
    private fun validateAge(): Boolean {
        val ageStr = ageInput.text?.toString()?.trim() ?: ""
        return when {
            ageStr.isBlank() -> {
                showError(ageError, getString(R.string.error_age_required))
                false
            }
            ageStr.toIntOrNull() == null -> {
                showError(ageError, getString(R.string.error_age_invalid))
                false
            }
            ageStr.toIntOrNull()?.let { it < 15 || it > 25 } == true -> {
                showError(ageError, getString(R.string.error_age_range))
                false
            }
            else -> {
                hideError(ageError)
                true
            }
        }
    }
    
    private fun validateGrade(): Boolean {
        return if (selectedGrade == null) {
            showError(gradeError, getString(R.string.error_grade_required))
            false
        } else {
            hideError(gradeError)
            true
        }
    }
    
    private fun validateForm(): Boolean {
        val nameValid = validateName()
        val ageValid = validateAge()
        val gradeValid = validateGrade()
        
        return nameValid && ageValid && gradeValid
    }
    
    private fun updateRegisterButtonState() {
        val name = nameInput.text?.toString()?.trim() ?: ""
        val age = ageInput.text?.toString()?.trim() ?: ""
        val isValid = name.isNotBlank() && 
                     age.isNotBlank() && 
                     selectedGrade != null &&
                     validateName() && 
                     validateAge()
        
        registerButton.isEnabled = isValid
        
        // 調試：記錄按鈕狀態變化
        android.util.Log.d("RegisterActivity", "📊 按鈕狀態更新:")
        android.util.Log.d("RegisterActivity", "   name: '$name' (isNotBlank: ${name.isNotBlank()})")
        android.util.Log.d("RegisterActivity", "   age: '$age' (isNotBlank: ${age.isNotBlank()})")
        android.util.Log.d("RegisterActivity", "   selectedGrade: ${selectedGrade?.displayName}")
        android.util.Log.d("RegisterActivity", "   isValid: $isValid")
        android.util.Log.d("RegisterActivity", "   按鈕 enabled: ${registerButton.isEnabled}")
    }
    
    private fun showError(errorView: android.widget.TextView, message: String) {
        errorView.text = message
        errorView.visibility = View.VISIBLE
    }
    
    private fun hideError(errorView: android.widget.TextView) {
        errorView.visibility = View.GONE
    }
    
    private fun registerUser() {
        android.util.Log.d("RegisterActivity", "🔄 registerUser() 被調用")
        android.util.Log.d("RegisterActivity", "   禁用按鈕以防止重複點擊")
        registerButton.isEnabled = false
        errorMessage.visibility = View.GONE
        
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val name = nameInput.text?.toString()?.trim() ?: ""
                val age = ageInput.text?.toString()?.toIntOrNull() ?: 0
                // 直接使用GradeOption的grade值，与RegisterScreen保持一致
                val grade = selectedGrade?.grade ?: 0
                val universityBudget = universityBudgetInput.text?.toString()?.trim() ?: ""
                val financialCapability = financialCapabilityInput.text?.toString()?.trim() ?: ""
                
                // 檢查資料是否完整（必填欄位：姓名、年齡、年級）
                val isComplete = name.isNotBlank() && age > 0 && grade > 0
                
                val user = if (isEditMode && existingUser != null) {
                    existingUser!!.copy(
                        name = name,
                        age = age,
                        grade = grade,
                        interests = interestsInput.text?.toString()?.trim() ?: "",
                        dreamUniversity = dreamUniversityInput.text?.toString()?.trim() ?: "",
                        dreamMajor = dreamMajorInput.text?.toString()?.trim() ?: "",
                        universityBudget = universityBudget,
                        financialCapability = financialCapability,
                        city = cityInput.text?.toString()?.trim() ?: "",
                        isProfileComplete = isComplete // ✅ 設置資料完整性標誌
                    )
                } else {
                    User(
                        id = System.currentTimeMillis().toString(),
                        name = name,
                        age = age,
                        grade = grade,
                        interests = interestsInput.text?.toString()?.trim() ?: "",
                        dreamUniversity = dreamUniversityInput.text?.toString()?.trim() ?: "",
                        dreamMajor = dreamMajorInput.text?.toString()?.trim() ?: "",
                        universityBudget = universityBudget,
                        financialCapability = financialCapability,
                        city = cityInput.text?.toString()?.trim() ?: "",
                        isProfileComplete = isComplete // ✅ 設置資料完整性標誌
                    )
                }
                
                                // 等待數據庫操作完成
                                val result = if (isEditMode) {
                                    userRepository.updateUser(user)
                                } else {
                                    userRepository.createUser(user)
                                }
                                
                                // 檢查操作是否成功
                                when (result) {
                                    is com.youthcareerguide.core.common.Result.Success -> {
                                        Log.d("RegisterActivity", if (isEditMode) "用戶數據更新成功" else "用戶數據創建成功")
                                        
                                        // 保存用戶會話狀態
                                        UserSession.login(user)
                                        Log.d("RegisterActivity", "用戶會話已保存")
                                        
                                        // 🎯 自動觸發AI推薦（註冊完成或資料修改時）
                                        triggerAIRecommendation(user.id, isEditMode)
                                        
                                        withContext(Dispatchers.Main) {
                                            // 返回主應用，並傳遞標誌表示用戶已註冊
                                            val intent = Intent(this@RegisterActivity, NewUIMainActivity::class.java)
                                            intent.putExtra("user_registered", true)
                                            startActivity(intent)
                                            finish()
                                        }
                                    }
                                    is com.youthcareerguide.core.common.Result.Error -> {
                                        Log.e("RegisterActivity", "保存用戶數據失敗: ${result.exception?.message}")
                                        withContext(Dispatchers.Main) {
                                            errorMessage.text = "保存失敗：${result.exception?.message ?: "未知錯誤"}"
                                            errorMessage.visibility = View.VISIBLE
                                            registerButton.isEnabled = true
                                        }
                                    }
                                    is com.youthcareerguide.core.common.Result.Loading -> {
                                        // 不應該到達這裡
                                        Log.w("RegisterActivity", "收到 Loading 狀態，這不應該發生")
                                        withContext(Dispatchers.Main) {
                                            errorMessage.text = "保存失敗：操作仍在進行中"
                                            errorMessage.visibility = View.VISIBLE
                                            registerButton.isEnabled = true
                                        }
                                    }
                                }
                        } catch (e: Exception) {
                            Log.e("RegisterActivity", "保存用戶數據時發生錯誤", e)
                withContext(Dispatchers.Main) {
                    errorMessage.text = "保存失敗：${e.message}"
                    errorMessage.visibility = View.VISIBLE
                    registerButton.isEnabled = true
                }
            }
        }
    }
    
    /**
     * 觸發AI推薦生成
     * @param userId 用戶ID
     * @param isEditMode 是否為編輯模式（編輯模式下強制刷新推薦）
     */
    private fun triggerAIRecommendation(userId: String, isEditMode: Boolean) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                Log.d("RegisterActivity", "🎯 開始生成AI推薦...")
                
                // 初始化推薦服務
                val database = AppDatabase.getDatabase(this@RegisterActivity)
                val universityRepository = RepositoryProvider.getUniversityRepository(this@RegisterActivity)
                val recommendationService = UserUniversityRecommendationService(
                    context = this@RegisterActivity,
                    userRepository = userRepository,
                    universityRepository = universityRepository,
                    recommendationDao = database.userUniversityRecommendationDao()
                )
                
                // 生成推薦（編輯模式下強制刷新）
                val result = recommendationService.generateAndSaveRecommendations(
                    userId = userId,
                    forceRefresh = isEditMode
                )
                
                when {
                    result.isSuccess -> {
                        val count = result.getOrNull() ?: 0
                        Log.d("RegisterActivity", "✅ AI推薦生成成功：推薦了 $count 所大學")
                    }
                    else -> {
                        val error = result.exceptionOrNull()
                        Log.w("RegisterActivity", "⚠️ AI推薦生成失敗: ${error?.message}")
                        // 不影響用戶註冊流程，僅記錄日誌
                    }
                }
            } catch (e: Exception) {
                Log.e("RegisterActivity", "❌ 觸發AI推薦時發生錯誤: ${e.message}", e)
                // 不影響用戶註冊流程，僅記錄日誌
            }
        }
    }
}
