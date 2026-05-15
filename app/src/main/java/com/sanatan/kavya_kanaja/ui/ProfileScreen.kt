package com.sanatan.kavya_kanaja.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sanatan.kavya_kanaja.viewmodel.PoemViewModel

@Composable
fun ProfileScreen(viewModel: PoemViewModel) {
    val xp = viewModel.xp.value
    val level = viewModel.level.value
    val completedPoems = viewModel.completedPoemsCount.value
    val streak = viewModel.streak.value
    val claimed = viewModel.claimedAchievements.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Cream)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(AppColors.Gold.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = AppColors.Ink.copy(alpha = 0.6f)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Kavya Learner",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            color = AppColors.Ink
        )
        Text(
            text = "Level $level",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = AppColors.Gold
        )

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ProfileStatCard(label = "Total XP", value = xp.toString(), icon = Icons.Default.Star)
            ProfileStatCard(label = "Completed", value = completedPoems.toString(), icon = Icons.Default.CheckCircle)
            ProfileStatCard(label = "Day Streak", value = streak.toString(), icon = Icons.Default.Favorite)
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "Achievement Badges",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            color = AppColors.Ink,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        val achievements = listOf(
            AchievementData("first_poem", "First Poem", "Read 1 poem", completedPoems >= 1, "🌱"),
            AchievementData("consistent", "Consistent", "3-day streak", streak >= 3, "🔥"),
            AchievementData("scholar", "Scholar", "Read 5 poems", completedPoems >= 5, "📚"),
            AchievementData("early_bird", "Early Bird", "Earn 100 XP", xp >= 100, "🌅"),
            AchievementData("word_smith", "Word Smith", "Check meanings", xp > 20, "✍️"), 
            AchievementData("mastery", "Mastery", "Reach Level 5", level >= 5, "👑")
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(achievements) { data ->
                val isClaimed = claimed.contains(data.id)
                BadgeItem(
                    data = data,
                    isClaimed = isClaimed,
                    onClaim = { viewModel.claimAchievement(data.id) }
                )
            }
        }
    }
}

@Composable
fun ProfileStatCard(label: String, value: String, icon: ImageVector) {
    Card(
        modifier = Modifier.width(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon, 
                contentDescription = null, 
                tint = AppColors.Gold, 
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppColors.Ink)
            Text(text = label, fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun BadgeItem(data: AchievementData, isClaimed: Boolean, onClaim: () -> Unit) {
    val isReadyToClaim = data.isMet && !isClaimed
    
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(4.dp)
    ) {
        Surface(
            modifier = Modifier
                .size(80.dp),
            shape = CircleShape,
            color = if (isClaimed) Color.White else if (isReadyToClaim) AppColors.Gold.copy(alpha = glowAlpha) else Color.LightGray.copy(alpha = 0.3f),
            shadowElevation = if (data.isMet) 6.dp else 0.dp,
            border = if (isClaimed) 
                androidx.compose.foundation.BorderStroke(2.dp, AppColors.Green) 
            else if (isReadyToClaim)
                androidx.compose.foundation.BorderStroke(3.dp, AppColors.Gold)
            else 
                androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = if (data.isMet) data.icon else "🔒",
                    fontSize = 32.sp,
                    modifier = Modifier.alpha(if (data.isMet) 1f else 0.5f)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = data.name,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = if (data.isMet) AppColors.Ink else Color.Gray,
            lineHeight = 12.sp
        )
        
        if (isReadyToClaim) {
            Button(
                onClick = onClaim,
                modifier = Modifier.height(24.dp).padding(top = 4.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Green),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("CLAIM", fontSize = 8.sp, fontWeight = FontWeight.Black)
            }
        } else if (isClaimed) {
            Text("✅", fontSize = 10.sp, modifier = Modifier.padding(top = 2.dp))
        } else {
            Text(data.target, fontSize = 8.sp, color = Color.Gray)
        }
    }
}

data class AchievementData(
    val id: String,
    val name: String, 
    val target: String,
    val isMet: Boolean,
    val icon: String
)
