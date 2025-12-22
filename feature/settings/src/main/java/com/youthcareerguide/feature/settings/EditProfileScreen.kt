package com.youthcareerguide.feature.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.youthcareerguide.core.data.model.User
import com.youthcareerguide.core.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

/**
 * 編輯個人資料頁面
 * 允許用戶修改註冊時填寫的個人信息
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    currentUser: User?,
    onSaveSuccess: (User) -> Unit,
    onNavigateBack: () -> Unit
) {
    // 使用本地狀態管理
    var name by rememberSaveable { mutableStateOf(currentUser?.name ?: "") }
    var age by rememberSaveable { mutableStateOf(currentUser?.age?.toString() ?: "") }
    var selectedGradeOption by rememberSaveable { mutableStateOf<GradeOption?>(null) }
    var interests by rememberSaveable { mutableStateOf(currentUser?.interests ?: "") }
    var dreamUniversity by rememberSaveable { mutableStateOf(currentUser?.dreamUniversity ?: "") }
    var isLoading by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf("") }
    var successMessage by rememberSaveable { mutableStateOf("") }
    
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()
    
    // 初始化年級選擇
    LaunchedEffect(currentUser?.grade) {
        currentUser?.grade?.let { grade ->
            selectedGradeOption = GradeOption.fromLegacyGrade(grade)
        }
    }
    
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
            age.toIntOrNull()?.let { it < 12 || it > 25 } == true -> "年齡必須在12-25歲之間"
            else -> ""
        }
    }
    
    fun validateGradeOption(gradeOption: GradeOption?): String {
        return when {
            gradeOption == null -> "請選擇年級"
            else -> ""
        }
    }
    
    val nameError = validateName(name)
    val ageError = validateAge(age)
    val gradeError = validateGradeOption(selectedGradeOption)
    val isFormValid = name.isNotBlank() && age.isNotBlank() && selectedGradeOption != null &&
                     nameError.isEmpty() && ageError.isEmpty() && gradeError.isEmpty()
    
    val scrollState = rememberScrollState()
    
    // 調試：記錄按鈕狀態
    LaunchedEffect(isLoading, isFormValid) {
        android.util.Log.d("EditProfileScreen", "📊 按鈕狀態:")
        android.util.Log.d("EditProfileScreen", "   isLoading: $isLoading")
        android.util.Log.d("EditProfileScreen", "   isFormValid: $isFormValid")
        android.util.Log.d("EditProfileScreen", "   按鈕 enabled: ${!isLoading}")
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 標題
        Text(
            text = "編輯個人資料",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        
        Text(
            text = "修改您的個人信息",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        
        // 編輯表單
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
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
                
                // 保存按鈕
                Button(
                    onClick = { 
                        android.util.Log.d("EditProfileScreen", "========================================")
                        android.util.Log.d("EditProfileScreen", "🔘🔘🔘 保存按鈕被點擊 🔘🔘🔘")
                        android.util.Log.d("EditProfileScreen", "   時間戳: ${System.currentTimeMillis()}")
                        android.util.Log.d("EditProfileScreen", "   isLoading: $isLoading")
                        android.util.Log.d("EditProfileScreen", "   isFormValid: $isFormValid")
                        android.util.Log.d("EditProfileScreen", "========================================")
                        
                        // 驗證表單
                        if (!isFormValid) {
                            android.util.Log.w("EditProfileScreen", "⚠️ 表單驗證失敗")
                            android.util.Log.d("EditProfileScreen", "   name: '$name', nameError: '$nameError'")
                            android.util.Log.d("EditProfileScreen", "   age: '$age', ageError: '$ageError'")
                            android.util.Log.d("EditProfileScreen", "   grade: ${selectedGradeOption?.displayName}, gradeError: '$gradeError'")
                            errorMessage = "請填寫所有必填欄位"
                            return@Button
                        }
                        
                        android.util.Log.d("EditProfileScreen", "✅ 表單驗證通過，開始保存")
                        
                        isLoading = true
                        errorMessage = ""
                        successMessage = ""
                        
                        // 創建更新後的用戶對象
                        val updatedUser = currentUser?.copy(
                            name = name,
                            age = age.toIntOrNull() ?: 0,
                            grade = selectedGradeOption?.grade ?: 0,
                            interests = interests,
                            dreamUniversity = dreamUniversity,
                            updatedAt = System.currentTimeMillis()
                        ) ?: run {
                            // 如果沒有現有用戶，創建新用戶（使用當前時間戳作為ID）
                            User(
                                id = System.currentTimeMillis().toString(),
                                name = name,
                                age = age.toIntOrNull() ?: 0,
                                grade = selectedGradeOption?.grade ?: 0,
                                interests = interests,
                                dreamUniversity = dreamUniversity
                            )
                        }
                        
                        android.util.Log.d("EditProfileScreen", "📝 創建更新後的用戶對象: ${updatedUser.name}, 年齡: ${updatedUser.age}, 年級: ${updatedUser.grade}")
                        
                        // 調用回調保存用戶數據
                        coroutineScope.launch {
                            try {
                                android.util.Log.d("EditProfileScreen", "🔄 調用 onSaveSuccess 回調...")
                                // 調用 onSaveSuccess 回調，讓父組件處理實際的數據庫保存
                                onSaveSuccess(updatedUser)
                                android.util.Log.d("EditProfileScreen", "✅ onSaveSuccess 回調已調用")
                                
                                // 等待一小段時間，讓父組件有時間處理保存操作
                                delay(500)
                                
                                // 顯示成功消息（實際的保存結果由父組件通過 Toast 顯示）
                                isLoading = false
                                successMessage = "個人資料已成功更新！"
                                android.util.Log.d("EditProfileScreen", "✅ 保存流程完成")
                                
                                // 1.5秒後自動關閉（由父組件處理）
                                delay(1500)
                            } catch (e: Exception) {
                                android.util.Log.e("EditProfileScreen", "❌ 保存時發生錯誤", e)
                                isLoading = false
                                errorMessage = "保存失敗：${e.message ?: "未知錯誤"}"
                            }
                        }
                    },
                    enabled = !isLoading, // 允許點擊以顯示驗證錯誤
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF424242), // 深灰色背景
                        contentColor = Color.White, // 白色文字
                        disabledContainerColor = Color(0xFF757575),
                        disabledContentColor = Color(0xFFBDBDBD)
                    ),
                    shape = MaterialTheme.shapes.medium, // 圓角按鈕
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .onGloballyPositioned { coordinates ->
                            // 調試：記錄按鈕位置信息
                            android.util.Log.d("EditProfileScreen", "📍 按鈕位置:")
                            android.util.Log.d("EditProfileScreen", "   大小: ${coordinates.size.width}x${coordinates.size.height}")
                            android.util.Log.d("EditProfileScreen", "   位置: ${coordinates.positionInRoot()}")
                            android.util.Log.d("EditProfileScreen", "   是否在窗口內: ${coordinates.isAttached}")
                        }
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White
                        )
                    } else {
                        Text(
                            text = "保存修改",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
                // 取消按鈕
                OutlinedButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text(
                        text = "取消",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        
        // 錯誤訊息
        if (errorMessage.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Error,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        
        // 成功訊息
        if (successMessage.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = successMessage,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

/**
 * 年級選項枚舉
 */
enum class GradeOption(val displayName: String, val grade: Int) {
    GRADE_10("高中一年級", 10),
    GRADE_11("高中二年級", 11),
    GRADE_12("高中三年級", 12),
    UNIVERSITY_1("大學一年級", 13),
    UNIVERSITY_2("大學二年級", 14),
    UNIVERSITY_3("大學三年級", 15),
    UNIVERSITY_4("大學四年級", 16);

    companion object {
        fun fromLegacyGrade(grade: Int): GradeOption? {
            values().find { it.grade == grade }?.let { return it }
            val normalizedGrade = when (grade) {
                1 -> 10
                2 -> 11
                3 -> 12
                4 -> 13
                5 -> 14
                6 -> 15
                7 -> 16
                else -> null
            } ?: return null
            return values().find { it.grade == normalizedGrade }
        }
    }
}

/**
 * 多層級年級選擇器
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MultiLevelGradeSelector(
    selectedGradeOption: GradeOption?,
    onGradeOptionSelected: (GradeOption?) -> Unit,
    isError: Boolean,
    errorMessage: String
) {
    var expanded by remember { mutableStateOf(false) }
    
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedGradeOption?.displayName ?: "",
            onValueChange = { },
            readOnly = true,
            label = { Text("年級") },
            leadingIcon = { Icon(Icons.Default.School, contentDescription = null) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            isError = isError,
            supportingText = if (isError) {
                { Text(errorMessage, color = MaterialTheme.colorScheme.error) }
            } else null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                focusedLabelColor = Color(0xFF1976D2),
                unfocusedLabelColor = Color(0xFF6B7280),
                focusedBorderColor = Color(0xFF1976D2),
                unfocusedBorderColor = Color(0xFFE5E7EB)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            GradeOption.values().forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.displayName) },
                    onClick = {
                        onGradeOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
