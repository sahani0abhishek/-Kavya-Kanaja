package com.sanatan.kavya_kanaja.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object AppColors {
    val Green = Color(0xFF58CC02)
    val GreenDark = Color(0xFF46A302)
    val Cream = Color(0xFFFDF5E6)
    val Parchment = Color(0xFFF5F5DC)
    val Gold = Color(0xFFD4AF37)
    val Ink = Color(0xFF3E2723)
}

@Composable
fun DuolingoCircle(
    label: String,
    isLocked: Boolean = false,
    isCompleted: Boolean = false,
    onClick: () -> Unit = {}
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .shadow(if (isLocked) 0.dp else 4.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    if (isLocked) Color.LightGray
                    else if (isCompleted) AppColors.Green 
                    else AppColors.Gold
                )
                .clickable(enabled = !isLocked) { onClick() }
                .border(
                    width = 4.dp,
                    color = if (isLocked) Color.Gray else Color.White.copy(alpha = 0.3f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isLocked) "🔒" else "📖",
                fontSize = 24.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            color = AppColors.Ink
        )
    }
}

@Composable
fun StatItem(icon: String, value: String, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .background(Color.White.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text = icon, fontSize = 16.sp)
        Spacer(modifier = Modifier.width(4.dp))
        Column {
            Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink)
            Text(text = label, fontSize = 10.sp, color = Color.Gray)
        }
    }
}
