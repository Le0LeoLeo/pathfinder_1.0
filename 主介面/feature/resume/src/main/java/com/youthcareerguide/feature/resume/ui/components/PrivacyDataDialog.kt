package com.youthcareerguide.feature.resume.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.youthcareerguide.feature.resume.data.entity.UserBasicInfoEntity

/**
 * 隐私数据填写对话框
 * 用于在导出PDF前检查并填写必要的隐私信息（身份证、学生证）
 */
@Composable
fun PrivacyDataDialog(
    userInfo: UserBasicInfoEntity?,
    onDismiss: () -> Unit,
    onConfirm: (idNumber: String?, studentId: String?) -> Unit
) {
    var idNumber by remember { mutableStateOf(userInfo?.idNumber ?: "") }
    var studentId by remember { mutableStateOf(userInfo?.studentId ?: "") }
    var showIdNumber by remember { mutableStateOf(false) }
    var showStudentId by remember { mutableStateOf(false) }
    
    var idNumberError by remember { mutableStateOf<String?>(null) }
    var studentIdError by remember { mutableStateOf<String?>(null) }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // 标题栏
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "完善隐私信息",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1976D2)
                    )
                    
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "关闭",
                            tint = Color.Gray
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // 说明文字
                Text(
                    text = "为了生成完整的履历，请填写以下必要信息。这些信息将被加密保存。",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    lineHeight = 20.sp
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // 滚动内容区
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    // 身份证号输入
                    Text(
                        text = "身份证号",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF333333)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    OutlinedTextField(
                        value = idNumber,
                        onValueChange = { 
                            idNumber = it
                            idNumberError = validateIdNumber(it)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("请输入18位身份证号") },
                        visualTransformation = if (showIdNumber) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(onClick = { showIdNumber = !showIdNumber }) {
                                Icon(
                                    imageVector = if (showIdNumber) {
                                        Icons.Default.Visibility
                                    } else {
                                        Icons.Default.VisibilityOff
                                    },
                                    contentDescription = if (showIdNumber) "隐藏" else "显示"
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = idNumberError != null,
                        supportingText = {
                            idNumberError?.let {
                                Text(text = it, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF1976D2),
                            unfocusedBorderColor = Color(0xFFE0E0E0)
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // 学生证号输入
                    Text(
                        text = "学生证号",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF333333)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    OutlinedTextField(
                        value = studentId,
                        onValueChange = { 
                            studentId = it
                            studentIdError = validateStudentId(it)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("请输入学生证号") },
                        visualTransformation = if (showStudentId) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(onClick = { showStudentId = !showStudentId }) {
                                Icon(
                                    imageVector = if (showStudentId) {
                                        Icons.Default.Visibility
                                    } else {
                                        Icons.Default.VisibilityOff
                                    },
                                    contentDescription = if (showStudentId) "隐藏" else "显示"
                                )
                            }
                        },
                        isError = studentIdError != null,
                        supportingText = {
                            studentIdError?.let {
                                Text(text = it, color = MaterialTheme.colorScheme.error)
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF1976D2),
                            unfocusedBorderColor = Color(0xFFE0E0E0)
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // 隐私提示
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFF5F5F5)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.VisibilityOff,
                                contentDescription = null,
                                tint = Color(0xFF666666),
                                modifier = Modifier.size(20.dp)
                            )
                            
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            Text(
                                text = "您的隐私信息将使用AES-256加密算法保护，仅在本地存储，不会上传到任何服务器。",
                                fontSize = 12.sp,
                                color = Color(0xFF666666),
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // 按钮组
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 取消按钮
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF666666)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("取消", fontSize = 16.sp)
                    }
                    
                    // 确认按钮
                    Button(
                        onClick = {
                            val finalIdNumber = idNumber.ifBlank { null }
                            val finalStudentId = studentId.ifBlank { null }
                            
                            // 验证
                            val idError = finalIdNumber?.let { validateIdNumber(it) }
                            val studentError = finalStudentId?.let { validateStudentId(it) }
                            
                            if (idError == null && studentError == null) {
                                onConfirm(finalIdNumber, finalStudentId)
                            } else {
                                idNumberError = idError
                                studentIdError = studentError
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1976D2)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("确认并继续", fontSize = 16.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

/**
 * 验证身份证号
 */
private fun validateIdNumber(idNumber: String): String? {
    if (idNumber.isBlank()) return null
    
    return when {
        idNumber.length != 18 -> "身份证号必须是18位"
        !idNumber.matches(Regex("^[0-9]{17}[0-9Xx]$")) -> "身份证号格式不正确"
        else -> null
    }
}

/**
 * 验证学生证号
 */
private fun validateStudentId(studentId: String): String? {
    if (studentId.isBlank()) return null
    
    return when {
        studentId.length < 4 -> "学生证号长度至少4位"
        studentId.length > 20 -> "学生证号长度不能超过20位"
        else -> null
    }
}


