package com.youthcareerguide.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.youthcareerguide.core.ui.theme.*

/**
 * 用戶註冊畫面
 * 包含註冊表單、驗證邏輯和導航
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    existingUser: com.youthcareerguide.core.data.model.User? = null,
    isEditMode: Boolean = false,
    onRegisterSuccess: (com.youthcareerguide.core.data.model.User) -> Unit,
    onNavigateToLogin: () -> Unit,
    onShowAssessmentOnboarding: ((com.youthcareerguide.core.data.model.User) -> Unit)? = null,
    onStartMBTIAssessment: () -> Unit = {}
) {
    // 使用本地狀態管理，避免 ViewModel 可能的問題
    var name by rememberSaveable { mutableStateOf(existingUser?.name ?: "") }
    var age by rememberSaveable { mutableStateOf(existingUser?.age?.toString() ?: "") }
    var selectedGradeOption by rememberSaveable(
        stateSaver = GradeOptionSaver
    ) { 
        mutableStateOf<GradeOption?>(
            existingUser?.let { user ->
                GradeDataManager.getAllGradeOptions().find { it.grade == user.grade }
            }
        )
    }
    var interests by rememberSaveable { mutableStateOf(existingUser?.interests ?: "") }
    var dreamUniversity by rememberSaveable { mutableStateOf(existingUser?.dreamUniversity ?: "") }
    var dreamMajor by rememberSaveable { mutableStateOf(existingUser?.dreamMajor ?: "") }
    // 新增完整個人資料欄位
    var email by rememberSaveable { mutableStateOf(existingUser?.email ?: "") }
    var phone by rememberSaveable { mutableStateOf(existingUser?.phone ?: "") }
    var city by rememberSaveable { mutableStateOf(existingUser?.city ?: "") }
    var postalCode by rememberSaveable { mutableStateOf(existingUser?.postalCode ?: "") }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf("") }
    
    // 获取MBTI测试结果
    val context = androidx.compose.ui.platform.LocalContext.current
    var mbtiType by remember { mutableStateOf<String?>(null) }
    
    // 监听生命周期事件，每次Resume时刷新MBTI结果
    DisposableEffect(Unit) {
        val lifecycleOwner = context as? androidx.lifecycle.LifecycleOwner
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                // 刷新MBTI测试结果
                val prefs = context.getSharedPreferences("mbti_results", android.content.Context.MODE_PRIVATE)
                mbtiType = prefs.getString("mbti_type", null)
            }
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        
        onDispose {
            lifecycleOwner?.lifecycle?.removeObserver(observer)
        }
    }
    
    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("mbti_results", android.content.Context.MODE_PRIVATE)
        mbtiType = prefs.getString("mbti_type", null)
    }
    
    val focusManager = LocalFocusManager.current
    
    // 驗證函數
    fun validateName(name: String): String {
        return when {
            name.isBlank() -> "請輸入姓名"
            name.length < 2 -> "姓名至少需要2個字符"
            name.length > 50 -> "姓名不能超過50個字符"
            else -> ""
        }
    }
    
    fun validateAge(age: String): String {
        return when {
            age.isBlank() -> "請輸入年齡"
            age.toIntOrNull() == null -> "請輸入有效的年齡"
            age.toIntOrNull()?.let { it < 15 || it > 25 } == true -> "年齡必須在15-25歲之間（高中到大學階段）"
            else -> ""
        }
    }
    
    fun validateGradeOption(gradeOption: GradeOption?): String {
        return when {
            gradeOption == null -> "請選擇年級"
            else -> ""
        }
    }
    
    fun validateEmail(email: String): String {
        if (email.isBlank()) return "" // 可選欄位
        return when {
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "請輸入有效的電子郵件地址"
            else -> ""
        }
    }
    
    fun validatePhone(phone: String): String {
        if (phone.isBlank()) return "" // 可選欄位
        return when {
            phone.length < 10 -> "電話號碼至少10位數"
            !phone.all { it.isDigit() || it == '-' || it == ' ' } -> "請輸入有效的電話號碼"
            else -> ""
        }
    }
    
    val nameError = validateName(name)
    val ageError = validateAge(age)
    val gradeError = validateGradeOption(selectedGradeOption)
    val emailError = validateEmail(email)
    val phoneError = validatePhone(phone)
    val isFormValid = name.isNotBlank() && age.isNotBlank() && selectedGradeOption != null &&
                     nameError.isEmpty() && ageError.isEmpty() && gradeError.isEmpty() &&
                     emailError.isEmpty() && phoneError.isEmpty()
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF61A2E7),
                        Color(0xFFFFFFFF)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 歡迎標題卡片
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.9f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isEditMode) "編輯個人資料" else "歡迎使用青年職涯指南！",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1976D2),
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = if (isEditMode) "修改您的個人資訊" else "請填寫以下資訊來建立您的個人檔案",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF6B7280),
                        textAlign = TextAlign.Center
                    )
                }
            }
        
            // 註冊表單
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.9f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                // 姓名輸入
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("姓名") },
                    placeholder = { Text("請輸入您的姓名") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    isError = nameError.isNotEmpty(),
                    supportingText = if (nameError.isNotEmpty()) {
                        { Text(nameError, color = MaterialTheme.colorScheme.error) }
                    } else null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    singleLine = true,
                    maxLines = 1,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedLabelColor = Color(0xFF1976D2),
                        unfocusedLabelColor = Color(0xFF6B7280),
                        focusedBorderColor = Color(0xFF1976D2),
                        unfocusedBorderColor = Color(0xFFE5E7EB)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                // 年齡輸入
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it },
                    label = { Text("年齡") },
                    placeholder = { Text("請輸入您的年齡") },
                    leadingIcon = { Icon(Icons.Default.Cake, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    isError = ageError.isNotEmpty(),
                    supportingText = if (ageError.isNotEmpty()) {
                        { Text(ageError, color = MaterialTheme.colorScheme.error) }
                    } else null,
                    singleLine = true,
                    maxLines = 1,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedLabelColor = Color(0xFF1976D2),
                        unfocusedLabelColor = Color(0xFF6B7280),
                        focusedBorderColor = Color(0xFF1976D2),
                        unfocusedBorderColor = Color(0xFFE5E7EB)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                // 多層級年級選擇
                MultiLevelGradeSelector(
                    selectedGradeOption = selectedGradeOption,
                    onGradeOptionSelected = { selectedGradeOption = it },
                    isError = gradeError.isNotEmpty(),
                    errorMessage = gradeError
                )
                
                // 興趣輸入（可選）
                OutlinedTextField(
                    value = interests,
                    onValueChange = { interests = it },
                    label = { Text("興趣（可選）") },
                    leadingIcon = { Icon(Icons.Default.Favorite, contentDescription = null) },
                    placeholder = { Text("例如：程式設計、音樂、運動...") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    singleLine = true,
                    maxLines = 1,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedLabelColor = Color(0xFF1976D2),
                        unfocusedLabelColor = Color(0xFF6B7280),
                        focusedBorderColor = Color(0xFF1976D2),
                        unfocusedBorderColor = Color(0xFFE5E7EB)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                // 理想大學輸入（可選）
                OutlinedTextField(
                    value = dreamUniversity,
                    onValueChange = { dreamUniversity = it },
                    label = { Text("理想大學（可選）") },
                    leadingIcon = { Icon(Icons.Default.School, contentDescription = null) },
                    placeholder = { Text("例如：國立台灣大學、清華大學...") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    singleLine = true,
                    maxLines = 1,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedLabelColor = Color(0xFF1976D2),
                        unfocusedLabelColor = Color(0xFF6B7280),
                        focusedBorderColor = Color(0xFF1976D2),
                        unfocusedBorderColor = Color(0xFFE5E7EB)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 理想學科輸入（可選）
                OutlinedTextField(
                    value = dreamMajor,
                    onValueChange = { dreamMajor = it },
                    label = { Text("理想學科/專業（可選）") },
                    leadingIcon = { Icon(Icons.Default.Subject, contentDescription = null) },
                    placeholder = { Text("例如：資訊工程、商學、醫學...") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    singleLine = true,
                    maxLines = 1,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedLabelColor = Color(0xFF1976D2),
                        unfocusedLabelColor = Color(0xFF6B7280),
                        focusedBorderColor = Color(0xFF1976D2),
                        unfocusedBorderColor = Color(0xFFE5E7EB)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // MBTI 性格測評卡片
                MBTIAssessmentCard(
                    mbtiType = mbtiType,
                    onStartAssessment = onStartMBTIAssessment
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 電子郵件輸入（可選）
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("電子郵件（可選）") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    placeholder = { Text("example@email.com") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    isError = emailError.isNotEmpty(),
                    supportingText = if (emailError.isNotEmpty()) {
                        { Text(emailError, color = MaterialTheme.colorScheme.error) }
                    } else null,
                    singleLine = true,
                    maxLines = 1,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedLabelColor = Color(0xFF1976D2),
                        unfocusedLabelColor = Color(0xFF6B7280),
                        focusedBorderColor = Color(0xFF1976D2),
                        unfocusedBorderColor = Color(0xFFE5E7EB)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                // 電話號碼輸入（可選）
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("電話號碼（可選）") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    placeholder = { Text("0912-345-678") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    isError = phoneError.isNotEmpty(),
                    supportingText = if (phoneError.isNotEmpty()) {
                        { Text(phoneError, color = MaterialTheme.colorScheme.error) }
                    } else null,
                    singleLine = true,
                    maxLines = 1,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedLabelColor = Color(0xFF1976D2),
                        unfocusedLabelColor = Color(0xFF6B7280),
                        focusedBorderColor = Color(0xFF1976D2),
                        unfocusedBorderColor = Color(0xFFE5E7EB)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                // 城市輸入（可選）
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("城市（可選）") },
                    leadingIcon = { Icon(Icons.Default.LocationCity, contentDescription = null) },
                    placeholder = { Text("例如：台北市、台中市...") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    ),
                    singleLine = true,
                    maxLines = 1,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedLabelColor = Color(0xFF1976D2),
                        unfocusedLabelColor = Color(0xFF6B7280),
                        focusedBorderColor = Color(0xFF1976D2),
                        unfocusedBorderColor = Color(0xFFE5E7EB)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                // 郵政編號輸入（可選）
                OutlinedTextField(
                    value = postalCode,
                    onValueChange = { postalCode = it },
                    label = { Text("郵政編號（可選）") },
                    leadingIcon = { Icon(Icons.Default.LocalPostOffice, contentDescription = null) },
                    placeholder = { Text("例如：100、400...") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() }
                    ),
                    singleLine = true,
                    maxLines = 1,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedLabelColor = Color(0xFF1976D2),
                        unfocusedLabelColor = Color(0xFF6B7280),
                        focusedBorderColor = Color(0xFF1976D2),
                        unfocusedBorderColor = Color(0xFFE5E7EB)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 註冊按鈕
                Button(
                    onClick = { 
                        isLoading = true
                        errorMessage = ""
                        // 模擬註冊過程
                        CoroutineScope(Dispatchers.Main).launch {
                            delay(1000) // 模擬網路請求
                            
                            // 創建或更新用戶對象
                            val user = if (isEditMode && existingUser != null) {
                                // 編輯模式：保持原有ID
                                existingUser.copy(
                                    name = name,
                                    age = age.toIntOrNull() ?: 0,
                                    grade = selectedGradeOption?.grade ?: 0,
                                    interests = interests,
                                    dreamUniversity = dreamUniversity,
                                    dreamMajor = dreamMajor,
                                    email = email,
                                    phone = phone,
                                    city = city,
                                    postalCode = postalCode
                                )
                            } else {
                                // 註冊模式：創建新用戶
                                com.youthcareerguide.core.data.model.User(
                                    id = System.currentTimeMillis().toString(),
                                    name = name,
                                    age = age.toIntOrNull() ?: 0,
                                    grade = selectedGradeOption?.grade ?: 0,
                                    interests = interests,
                                    dreamUniversity = dreamUniversity,
                                    dreamMajor = dreamMajor,
                                    email = email,
                                    phone = phone,
                                    city = city,
                                    postalCode = postalCode
                                )
                            }
                            
                            isLoading = false
                            
                            // 如果是新註冊用戶且有提供測評引導回調，則顯示測評引導頁
                            if (!isEditMode && onShowAssessmentOnboarding != null) {
                                onShowAssessmentOnboarding(user)
                            } else {
                                // 否則直接回調註冊成功
                                onRegisterSuccess(user)
                            }
                        }
                    },
                    enabled = !isLoading && isFormValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1976D2),
                        disabledContainerColor = Color(0xFF9E9E9E)
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 8.dp,
                        pressedElevation = 4.dp
                    )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White
                        )
                    } else {
                        Text(
                            text = if (isEditMode) "保存修改" else "開始使用",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                    }
                }
                
                }
            }
            
            // 錯誤訊息
            if (errorMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFEE2E2).copy(alpha = 0.9f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Error,
                            contentDescription = null,
                            tint = Color(0xFFDC2626)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = errorMessage,
                            color = Color(0xFFDC2626),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

/**
 * MBTI 性格測評卡片組件
 * 在註冊表單中顯示，引導用戶進行 MBTI 測評
 */
@Composable
fun MBTIAssessmentCard(
    mbtiType: String? = null,
    onStartAssessment: () -> Unit
) {
    val isCompleted = mbtiType != null
    
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) 
                Color(0xFF10B981).copy(alpha = 0.15f) 
            else 
                Color(0xFFEC4899).copy(alpha = 0.15f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // 標題行
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // 圖標
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            color = if (isCompleted) Color(0xFF10B981) else Color(0xFFEC4899),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBox,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // 標題和副標題
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MBTI 性格測評",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCompleted) Color(0xFF10B981) else Color(0xFFEC4899)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isCompleted) "已完成測評" else "了解你的性格類型",
                        fontSize = 14.sp,
                        color = Color(0xFF6B7280)
                    )
                }
                
                // 狀態圖標
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "已完成",
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 描述文字
            Text(
                text = if (isCompleted) {
                    "你的 MBTI 類型：$mbtiType\n點擊下方按鈕可重新測評"
                } else {
                    "通過 40 題專業測評，了解你的性格特點、職業傾向和學習風格"
                },
                fontSize = 14.sp,
                color = Color(0xFF374151),
                lineHeight = 20.sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 測評特點標籤
            if (!isCompleted) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AssessmentFeatureTag("🧠 40 題測試")
                    AssessmentFeatureTag("⏱️ 5-8 分鐘")
                    AssessmentFeatureTag("📊 即時結果")
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // 開始測評按鈕
            Button(
                onClick = onStartAssessment,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCompleted) Color(0xFF10B981) else Color(0xFFEC4899)
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 4.dp,
                    pressedElevation = 2.dp
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Default.Refresh else Icons.Default.Star,
                        contentDescription = null,
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isCompleted) "重新測評" else "開始測評",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

/**
 * 測評特點標籤組件
 */
@Composable
fun AssessmentFeatureTag(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFFEC4899).copy(alpha = 0.2f)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            color = Color(0xFFEC4899),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}