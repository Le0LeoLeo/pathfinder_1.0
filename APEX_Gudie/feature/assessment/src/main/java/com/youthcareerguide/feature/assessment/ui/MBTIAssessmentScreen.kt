package com.youthcareerguide.feature.assessment.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.youthcareerguide.feature.assessment.data.MBTIDimension
import com.youthcareerguide.feature.assessment.data.MBTIQuestion
import com.youthcareerguide.feature.assessment.data.MBTIQuestions

/**
 * MBTI 性格測評畫面
 * 40 題 MBTI 測試
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MBTIAssessmentScreen(
    onComplete: (Map<String, Int>) -> Unit,
    onBack: () -> Unit
) {
    val questions = remember { MBTIQuestions.questions }
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var answers by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    
    val progress = (currentQuestionIndex + 1).toFloat() / questions.size
    val currentQuestion = questions[currentQuestionIndex]
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFEC4899), // 粉紅色
                        Color(0xFF8B5CF6)  // 紫色
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // 頂部進度條和標題
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.1f))
                    .padding(16.dp)
            ) {
                // 返回和進度信息
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "返回",
                            tint = Color.White
                        )
                    }
                    
                    Text(
                        text = "MBTI 性格測評",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    
                    Text(
                        text = "${currentQuestionIndex + 1}/${questions.size}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 進度條
                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.3f)
                )
            }
            
            // 問題內容區域
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // 問題編號徽章
                        Surface(
                            modifier = Modifier.size(56.dp),
                            shape = RoundedCornerShape(28.dp),
                            color = Color(0xFFEC4899).copy(alpha = 0.1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${currentQuestionIndex + 1}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFEC4899)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        // 問題文字
                        Text(
                            text = currentQuestion.question,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1F2937),
                            textAlign = TextAlign.Center,
                            lineHeight = 32.sp
                        )
                        
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        // 選項 A 標籤（左側）
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(32.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFEC4899)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "A",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = currentQuestion.optionA,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1F2937),
                                lineHeight = 22.sp
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        // 4 個李克特量表選項
                        val selectedAnswer = answers[currentQuestion.id]
                        val options = listOf(
                            1 to "非常傾向A",
                            2 to "較傾向A",
                            3 to "較傾向B",
                            4 to "非常傾向B"
                        )
                        
                        options.forEach { (value, label) ->
                            val isSelected = selectedAnswer == value
                            val gradientColors = when (value) {
                                1 -> listOf(Color(0xFFEC4899), Color(0xFFF472B6))  // 非常傾向A - 深粉紅
                                2 -> listOf(Color(0xFFF472B6), Color(0xFFFDA4AF))  // 較傾向A - 淺粉紅
                                3 -> listOf(Color(0xFFC084FC), Color(0xFFA78BFA))  // 較傾向B - 淺紫色
                                4 -> listOf(Color(0xFF8B5CF6), Color(0xFF7C3AED))  // 非常傾向B - 深紫色
                                else -> listOf(Color.Gray, Color.Gray)
                            }
                            
                            OutlinedCard(
                                onClick = {
                                    answers = answers + (currentQuestion.id to value)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.outlinedCardColors(
                                    containerColor = if (isSelected) 
                                        gradientColors[0].copy(alpha = 0.15f)
                                    else 
                                        Color.Transparent
                                ),
                                border = if (isSelected)
                                    CardDefaults.outlinedCardBorder().copy(
                                        brush = Brush.linearGradient(colors = gradientColors),
                                        width = 2.5.dp
                                    )
                                else
                                    CardDefaults.outlinedCardBorder().copy(
                                        brush = Brush.linearGradient(
                                            colors = listOf(Color(0xFFE5E7EB), Color(0xFFE5E7EB))
                                        ),
                                        width = 1.5.dp
                                    )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (isSelected) Color(0xFF1F2937) else Color(0xFF6B7280)
                                    )
                                    
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = gradientColors[0],
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        // 選項 B 標籤（右側）
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(32.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF8B5CF6)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "B",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = currentQuestion.optionB,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1F2937),
                                lineHeight = 22.sp
                            )
                        }
                    }
                }
            }
            
            // 底部導航按鈕
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.1f))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // 上一題按鈕
                OutlinedButton(
                    onClick = {
                        if (currentQuestionIndex > 0) {
                            currentQuestionIndex--
                        }
                    },
                    enabled = currentQuestionIndex > 0,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White,
                        disabledContentColor = Color.White.copy(alpha = 0.3f)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("上一題", fontSize = 16.sp)
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // 下一題/完成按鈕
                Button(
                    onClick = {
                        if (currentQuestionIndex < questions.size - 1) {
                            currentQuestionIndex++
                        } else {
                            // 計算結果
                            val results = calculateMBTIResults(answers, questions)
                            onComplete(results)
                        }
                    },
                    enabled = answers.containsKey(currentQuestion.id),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        disabledContainerColor = Color.White.copy(alpha = 0.3f)
                    )
                ) {
                    Text(
                        text = if (currentQuestionIndex < questions.size - 1) "下一題" else "完成",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (answers.containsKey(currentQuestion.id)) 
                            Color(0xFFEC4899) 
                        else 
                            Color(0xFF9CA3AF)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = if (currentQuestionIndex < questions.size - 1) 
                            Icons.Default.ArrowForward 
                        else 
                            Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = if (answers.containsKey(currentQuestion.id)) 
                            Color(0xFFEC4899) 
                        else 
                            Color(0xFF9CA3AF)
                    )
                }
            }
        }
    }
}

/**
 * 計算 MBTI 結果
 * 
 * 李克特量表評分規則：
 * - 選項 1（非常傾向A）: 給 scoreTypeA +3 分
 * - 選項 2（較傾向A）: 給 scoreTypeA +1 分
 * - 選項 3（較傾向B）: 給 scoreTypeB +1 分
 * - 選項 4（非常傾向B）: 給 scoreTypeB +3 分
 */
private fun calculateMBTIResults(
    answers: Map<Int, Int>,
    questions: List<MBTIQuestion>
): Map<String, Int> {
    val scores = mutableMapOf(
        "E" to 0, "I" to 0,
        "S" to 0, "N" to 0,
        "T" to 0, "F" to 0,
        "J" to 0, "P" to 0
    )
    
    questions.forEach { question ->
        val answer = answers[question.id]
        if (answer != null) {
            // 根據選項計算分數
            val (scoreType, scoreValue) = when (answer) {
                1 -> question.scoreTypeA.name to 3  // 非常傾向A
                2 -> question.scoreTypeA.name to 1  // 較傾向A
                3 -> question.scoreTypeB.name to 1  // 較傾向B
                4 -> question.scoreTypeB.name to 3  // 非常傾向B
                else -> "" to 0
            }
            
            if (scoreType.isNotEmpty()) {
                scores[scoreType] = scores[scoreType]!! + scoreValue
            }
        }
    }
    
    return scores
}

