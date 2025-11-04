package com.youthcareerguide.feature.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color

/**
 * 多層級年級選擇器
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiLevelGradeSelector(
    selectedGradeOption: GradeOption?,
    onGradeOptionSelected: (GradeOption?) -> Unit,
    isError: Boolean = false,
    errorMessage: String = ""
) {
    var expanded by remember { mutableStateOf(false) }
    val gradeOptionsByLevel = remember { GradeDataManager.getGradeOptionsByLevel() }
    
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = GradeDataManager.getDisplayText(selectedGradeOption),
            onValueChange = { },
            readOnly = true,
            label = { Text("年級") },
            leadingIcon = { Icon(Icons.Default.School, contentDescription = null) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            isError = isError,
            supportingText = if (isError && errorMessage.isNotEmpty()) {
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
            // 按教育階段分組顯示
            gradeOptionsByLevel.forEach { (level, gradeOptions) ->
                // 教育階段標題
                DropdownMenuItem(
                    text = { 
                        Text(
                            text = level.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    onClick = { /* 不處理點擊，只是標題 */ },
                    enabled = false
                )
                
                // 該教育階段下的年級選項
                gradeOptions.forEach { gradeOption ->
                    DropdownMenuItem(
                        text = { 
                            Text(
                                text = gradeOption.displayName,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        onClick = {
                            onGradeOptionSelected(gradeOption)
                            expanded = false
                        },
                        leadingIcon = {
                            if (selectedGradeOption == gradeOption) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "已選擇",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    )
                }
                
                // 添加分隔線（除了最後一個教育階段）
                if (level != EducationLevel.UNIVERSITY) {
                    Divider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                }
            }
        }
    }
}
