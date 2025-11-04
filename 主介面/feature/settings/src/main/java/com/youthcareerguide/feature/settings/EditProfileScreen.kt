package com.youthcareerguide.feature.settings

import androidx.compose.foundation.layout.*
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    
    // 初始化年級選擇
    LaunchedEffect(currentUser?.grade) {
        currentUser?.grade?.let { grade ->
            selectedGradeOption = GradeOption.values().find { it.grade == grade }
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
    
    Column(
        modifier = Modifier
            .fillMaxSize()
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
                        isLoading = true
                        errorMessage = ""
                        successMessage = ""
                        
                        // 模擬保存過程
                        CoroutineScope(Dispatchers.Main).launch {
                            delay(1000) // 模擬網路請求
                            
                            // 創建更新後的用戶對象
                            val updatedUser = currentUser?.copy(
                                name = name,
                                age = age.toIntOrNull() ?: 0,
                                grade = selectedGradeOption?.grade ?: 0,
                                interests = interests,
                                dreamUniversity = dreamUniversity,
                                updatedAt = System.currentTimeMillis()
                            ) ?: User(
                                id = "1", // 模擬用戶ID
                                name = name,
                                age = age.toIntOrNull() ?: 0,
                                grade = selectedGradeOption?.grade ?: 0,
                                interests = interests,
                                dreamUniversity = dreamUniversity
                            )
                            
                            // TODO: 實際應用中應該調用 UserRepository 更新用戶數據
                            // userRepository.updateUser(updatedUser)
                            
                            isLoading = false
                            successMessage = "個人資料已成功更新！"
                            onSaveSuccess(updatedUser)
                        }
                    },
                    enabled = !isLoading && isFormValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(
                            text = "保存更改",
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
    UNIVERSITY_4("大學四年級", 16)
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
