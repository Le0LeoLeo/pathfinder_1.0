package com.youthcareerguide.app.ui.settings

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.youthcareerguide.app.data.model.WeightTemplate
import com.youthcareerguide.core.ui.theme.YouthCareerGuideTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * 推薦權重自訂頁面
 * 允許用戶調整大學推薦的各維度權重
 */
@AndroidEntryPoint
class WeightCustomizationActivity : AppCompatActivity() {
    
    private val viewModel: WeightCustomizationViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            YouthCareerGuideTheme {
                WeightCustomizationScreen(
                    viewModel = viewModel,
                    onBack = { finish() },
                    onSaved = {
                        Toast.makeText(this, "權重已保存", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeightCustomizationScreen(
    viewModel: WeightCustomizationViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val weights by viewModel.currentWeights.observeAsState()
    val templates by viewModel.templates.observeAsState(emptyList())
    var selectedTemplate by remember { mutableStateOf<WeightTemplate?>(null) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("推薦權重設定", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "返回")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.saveWeights()
                        onSaved()
                    }) {
                        Icon(Icons.Default.Check, "保存")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            weights?.let { currentWeights ->
                
                // 說明卡片
                InfoCard()
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 預設模板選擇
                TemplateSelectionCard(
                    templates = templates,
                    selectedTemplate = selectedTemplate,
                    onTemplateSelected = { template ->
                        selectedTemplate = template
                        viewModel.applyTemplate(template)
                    }
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // 自訂權重滑桿
                Text(
                    "自訂權重",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 學術匹配度
                WeightSlider(
                    label = "學術匹配度",
                    description = "成績、科目興趣與大學要求的匹配程度",
                    icon = "📚",
                    value = currentWeights.academicMatch,
                    onValueChange = { viewModel.updateAcademicWeight(it) }
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 性格適配
                WeightSlider(
                    label = "性格適配",
                    description = "MBTI性格類型與大學氛圍的契合度",
                    icon = "🧠",
                    value = currentWeights.personalityFit,
                    onValueChange = { viewModel.updatePersonalityWeight(it) }
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 生活條件
                WeightSlider(
                    label = "生活條件",
                    description = "天氣、飲食、交通等生活環境因素",
                    icon = "🏙️",
                    value = currentWeights.livingConditions,
                    onValueChange = { viewModel.updateLivingWeight(it) }
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 經濟因素
                WeightSlider(
                    label = "經濟因素",
                    description = "學費、生活成本、獎學金機會",
                    icon = "💰",
                    value = currentWeights.economicFactor,
                    onValueChange = { viewModel.updateEconomicWeight(it) }
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 文化適應
                WeightSlider(
                    label = "文化適應",
                    description = "語言、飲食文化、社交環境的適應度",
                    icon = "🌏",
                    value = currentWeights.culturalFit,
                    onValueChange = { viewModel.updateCulturalWeight(it) }
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // 總和顯示
                WeightSummaryCard(currentWeights)
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 重置按鈕
                OutlinedButton(
                    onClick = { viewModel.resetToDefault() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Refresh, "重置", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("重置為默認值")
                }
            }
        }
    }
}

@Composable
fun InfoCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                Icons.Default.Info,
                "提示",
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    "什麼是推薦權重？",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "我們會根據您設定的權重，為您推薦最合適的大學。權重越高，該因素在推薦中的影響力越大。",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun TemplateSelectionCard(
    templates: List<WeightTemplate>,
    selectedTemplate: WeightTemplate?,
    onTemplateSelected: (WeightTemplate) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "快速模板",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "選擇預設模板快速設定權重",
                fontSize = 13.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            templates.forEach { template ->
                TemplateChip(
                    template = template,
                    isSelected = selectedTemplate == template,
                    onClick = { onTemplateSelected(template) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateChip(
    template: WeightTemplate,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) 
                MaterialTheme.colorScheme.primary 
            else 
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = Color.White,
                    unselectedColor = Color.Gray
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    template.name,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else Color.Black
                )
                Text(
                    template.description,
                    fontSize = 12.sp,
                    color = if (isSelected) 
                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                    else 
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun WeightSlider(
    label: String,
    description: String,
    icon: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(icon, fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(label, fontWeight = FontWeight.Bold)
                        Text(description, fontSize = 11.sp, color = Color.Gray)
                    }
                }
                Text(
                    "${(value * 100).toInt()}%",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = 0f..1f,
                steps = 19,  // 5%步進
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}

@Composable
fun WeightSummaryCard(weights: com.youthcareerguide.app.data.model.RecommendationWeights) {
    val sum = weights.academicMatch + weights.personalityFit + 
              weights.livingConditions + weights.economicFactor + weights.culturalFit
    val isValid = kotlin.math.abs(sum - 1.0f) < 0.01f
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isValid) 
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
            else 
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (isValid) Icons.Default.CheckCircle else Icons.Default.Warning,
                null,
                tint = if (isValid) 
                    MaterialTheme.colorScheme.primary
                else 
                    MaterialTheme.colorScheme.error,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    if (isValid) "權重設定正確 ✓" else "權重總和應為100%",
                    fontWeight = FontWeight.Bold,
                    color = if (isValid) 
                        MaterialTheme.colorScheme.primary
                    else 
                        MaterialTheme.colorScheme.error
                )
                Text(
                    "當前總和: ${(sum * 100).toInt()}%",
                    fontSize = 13.sp,
                    color = if (isValid) 
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                    else 
                        MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                )
            }
        }
    }
}



