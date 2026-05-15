package com.sanatan.kavya_kanaja.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sanatan.kavya_kanaja.viewmodel.QuizViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    onBack: () -> Unit,
    onFinish: (Int, Int) -> Unit
) {
    val poem = viewModel.currentPoem.value ?: return
    val currentIndex = viewModel.currentQuestionIndex.value
    val questions = poem.quiz
    val currentQuestion = questions.getOrNull(currentIndex) ?: return
    val selectedOption = viewModel.selectedOptionIndex.value
    val isAnswerChecked = viewModel.isAnswerChecked.value
    val isFinished = viewModel.isQuizFinished.value

    LaunchedEffect(isFinished) {
        if (isFinished) {
            onFinish(viewModel.score.value, questions.size)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quiz: ${poem.title}", fontSize = 18.sp, fontFamily = FontFamily.Serif) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.Cream)
            )
        },
        containerColor = AppColors.Cream
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Progress Bar
            LinearProgressIndicator(
                progress = { (currentIndex + 1).toFloat() / questions.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = AppColors.Green,
                trackColor = Color.LightGray.copy(alpha = 0.3f)
            )
            
            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Question ${currentIndex + 1} of ${questions.size}",
                fontSize = 14.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = currentQuestion.question,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center,
                color = AppColors.Ink
            )

            Spacer(modifier = Modifier.height(32.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                currentQuestion.options.forEachIndexed { index, option ->
                    val isSelected = selectedOption == index
                    val isCorrect = currentQuestion.correctAnswerIndex == index
                    
                    val borderColor = when {
                        isAnswerChecked && isCorrect -> AppColors.Green
                        isAnswerChecked && isSelected && !isCorrect -> Color.Red
                        isSelected -> AppColors.Gold
                        else -> Color.LightGray.copy(alpha = 0.5f)
                    }

                    val bgColor = when {
                        isAnswerChecked && isCorrect -> AppColors.Green.copy(alpha = 0.1f)
                        isAnswerChecked && isSelected && !isCorrect -> Color.Red.copy(alpha = 0.1f)
                        isSelected -> AppColors.Gold.copy(alpha = 0.1f)
                        else -> Color.White
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isAnswerChecked) { viewModel.selectOption(index) }
                            .border(2.dp, borderColor, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = bgColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option,
                                modifier = Modifier.weight(1f),
                                fontSize = 16.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = AppColors.Ink
                            )
                            
                            if (isAnswerChecked) {
                                if (isCorrect) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = AppColors.Green)
                                } else if (isSelected) {
                                    Icon(Icons.Default.Close, contentDescription = null, tint = Color.Red)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    if (isAnswerChecked) {
                        viewModel.nextQuestion()
                    } else {
                        viewModel.checkAnswer()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = selectedOption != -1,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isAnswerChecked) AppColors.Ink else AppColors.Green
                )
            ) {
                Text(
                    text = if (isAnswerChecked) "NEXT" else "CHECK",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}
