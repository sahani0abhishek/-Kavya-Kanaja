package com.sanatan.kavya_kanaja.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sanatan.kavya_kanaja.viewmodel.PoemViewModel
import java.util.Calendar

@Composable
fun StreaksScreen(viewModel: PoemViewModel) {
    val streak = viewModel.streak.value
    val weeklyCompletions = viewModel.weeklyCompletions.value
    
    val calendar = Calendar.getInstance()
    val today = calendar.get(Calendar.DAY_OF_WEEK)
    
    val isTodayCompleted = weeklyCompletions.contains(today)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Cream)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Your Streak",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            color = AppColors.Ink
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Animated Flame
        val infiniteTransition = rememberInfiniteTransition(label = "flame")
        val scale by infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.1f,
            animationSpec = infiniteRepeatable(
                animation = tween(800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scale"
        )

        Box(
            modifier = Modifier
                .size(160.dp)
                .scale(scale)
                .background(
                    brush = androidx.compose.ui.graphics.Brush.radialGradient(
                        colors = listOf(Color(0xFFFFE0B2), Color(0xFFFFCC80), Color.Transparent)
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "🔥", fontSize = 72.sp)
                Text(
                    text = streak.toString(),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFE65100)
                )
            }
        }
        
        Text(
            text = "Day Streak!",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = AppColors.Ink.copy(alpha = 0.7f)
        )
        
        Spacer(modifier = Modifier.height(48.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "Weekly Progress",
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    fontSize = 18.sp,
                    color = AppColors.Ink
                )
                Spacer(modifier = Modifier.height(20.dp))
                
                val days = listOf(
                    "S" to Calendar.SUNDAY,
                    "M" to Calendar.MONDAY,
                    "T" to Calendar.TUESDAY,
                    "W" to Calendar.WEDNESDAY,
                    "T" to Calendar.THURSDAY,
                    "F" to Calendar.FRIDAY,
                    "S" to Calendar.SATURDAY
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    days.forEach { (label, dayConst) ->
                        val isDone = weeklyCompletions.contains(dayConst)
                        val isCurrent = today == dayConst
                        
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        color = if (isDone) AppColors.Green else if (isCurrent) AppColors.Gold.copy(alpha = 0.2f) else Color.LightGray.copy(alpha = 0.2f),
                                        shape = CircleShape
                                    )
                                    .then(
                                        if (isCurrent) Modifier.border(2.dp, AppColors.Gold, CircleShape) 
                                        else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isDone) {
                                    Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(20.dp))
                                } else {
                                    Text(text = "•", color = if (isCurrent) AppColors.Gold else Color.Gray)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = label, 
                                fontSize = 12.sp, 
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                color = if (isCurrent) AppColors.Ink else Color.Gray
                            )
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        if (isTodayCompleted) {
            val buttonTransition = rememberInfiniteTransition(label = "btn")
            val btnScale by buttonTransition.animateFloat(
                initialValue = 1f,
                targetValue = 1.05f,
                animationSpec = infiniteRepeatable(
                    animation = tween(500),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "scale"
            )

            Button(
                onClick = { viewModel.claimStreakReward() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .scale(btnScale),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Green),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Text("CLAIM STREAK REWARD!", fontWeight = FontWeight.Black, fontSize = 18.sp)
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.LightGray.copy(alpha = 0.1f),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
            ) {
                Text(
                    "Read today's poem to claim streak!",
                    modifier = Modifier.padding(16.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        }
    }
}
