package com.sanatan.kavya_kanaja.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sanatan.kavya_kanaja.model.Poem
import com.sanatan.kavya_kanaja.viewmodel.PoemViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: PoemViewModel, 
    onPoetClick: (String) -> Unit,
    onTakeQuiz: (Poem) -> Unit
) {
    val poem = viewModel.currentPoem.value
    val isPlaying = viewModel.isPlaying.value
    val progress = viewModel.progress.value
    val xp = viewModel.xp.value
    val streak = viewModel.streak.value
    val selectedDate = viewModel.selectedDate.value
    val readPoems = viewModel.readPoems.value
    val unlockedLevel = viewModel.unlockedLevel.value
    
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedWord by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    
    val dateFormatter = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        topBar = {
            Surface(shadowElevation = 4.dp) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AppColors.Cream)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Kavya Kanaja",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = AppColors.Ink
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StatItem(icon = "🔥", value = streak.toString(), label = "")
                            Spacer(modifier = Modifier.width(8.dp))
                            StatItem(icon = "⭐", value = xp.toString(), label = "XP")
                        }
                    }
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AppColors.Parchment)
                            .clickable { showDatePicker = true }
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.DateRange, 
                            contentDescription = "Select Date",
                            tint = AppColors.Gold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = dateFormatter.format(selectedDate.time),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = AppColors.Ink
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = AppColors.Cream
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                if (poem != null) {
                    val isRead = readPoems.contains(poem.title)
                    PoemCard(
                        poem = poem,
                        isPlaying = isPlaying,
                        progress = progress,
                        isRead = isRead,
                        onPlayClick = { viewModel.playAudio(if (isPlaying) "" else poem.text) },
                        onPauseClick = { viewModel.pauseAudio() },
                        onStopClick = { viewModel.stopAudio() },
                        onWordClick = { word, meaning -> 
                            selectedWord = word to meaning 
                            viewModel.addXp(2)
                        },
                        onPoetClick = onPoetClick,
                        onMarkRead = { viewModel.markPoemAsRead(poem.title) },
                        onTakeQuiz = { onTakeQuiz(poem) }
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    "Your Learning Path",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = AppColors.Ink
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            items(10) { index ->
                val level = index + 1
                val isLocked = level > unlockedLevel
                val isCompleted = level < unlockedLevel
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (index % 2 == 0) Arrangement.Center else if (index % 4 == 1) Arrangement.Start else Arrangement.End
                ) {
                    val paddingSide = if (index % 4 == 1) 64.dp else if (index % 4 == 3) 64.dp else 0.dp
                    Box(modifier = Modifier.padding(horizontal = paddingSide)) {
                        DuolingoCircle(
                            label = "Level $level",
                            isLocked = isLocked,
                            isCompleted = isCompleted,
                            onClick = { 
                                // Logic for specific level
                            }
                        )
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.timeInMillis
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val cal = Calendar.getInstance().apply { timeInMillis = millis }
                        viewModel.updatePoemForDate(cal)
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (selectedWord != null) {
        AlertDialog(
            onDismissRequest = { selectedWord = null },
            title = { Text(selectedWord!!.first, fontFamily = FontFamily.Serif) },
            text = { Text(selectedWord!!.second, fontFamily = FontFamily.Serif) },
            confirmButton = {
                TextButton(onClick = { selectedWord = null }) {
                    Text("Got it!")
                }
            }
        )
    }
}

@Composable
fun PoemCard(
    poem: Poem,
    isPlaying: Boolean,
    progress: Float,
    isRead: Boolean,
    onPlayClick: () -> Unit,
    onPauseClick: () -> Unit,
    onStopClick: () -> Unit,
    onWordClick: (String, String) -> Unit,
    onPoetClick: (String) -> Unit,
    onMarkRead: () -> Unit,
    onTakeQuiz: () -> Unit
) {
    var showEnglish by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = poem.title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center
            )
            Text(
                text = "by ${poem.poet}",
                fontSize = 16.sp,
                fontStyle = FontStyle.Italic,
                color = Color.Gray,
                modifier = Modifier.clickable { onPoetClick(poem.poet) }
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = if (showEnglish) poem.englishText else poem.text,
                fontSize = 18.sp,
                lineHeight = 28.sp,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center,
                color = if (showEnglish) Color.DarkGray else AppColors.Ink
            )

            TextButton(onClick = { showEnglish = !showEnglish }) {
                Text(if (showEnglish) "Show Kannada Version" else "Show English Translation")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(horizontalArrangement = Arrangement.Center) {
                poem.wordMeanings.forEach { (word, meaning) ->
                    AssistChip(
                        onClick = { onWordClick(word, meaning) },
                        label = { Text(word) },
                        modifier = Modifier.padding(4.dp),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(onClick = if (isPlaying) onPauseClick else onPlayClick) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Refresh else Icons.Default.PlayArrow, 
                        contentDescription = "Listen",
                        tint = AppColors.Green
                    )
                }
                
                Button(
                    onClick = onMarkRead,
                    enabled = !isRead,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRead) Color.LightGray else AppColors.Green,
                        disabledContainerColor = Color(0xFFE0E0E0)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        if (isRead) Icons.Default.CheckCircle else Icons.Default.Check, 
                        contentDescription = null,
                        tint = if (isRead) AppColors.Green else Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (isRead) "Completed" else "Mark as Read",
                        color = if (isRead) AppColors.Ink else Color.White
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Take Quiz Button
            Button(
                onClick = onTakeQuiz,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Gold)
            ) {
                Icon(Icons.Default.Star, contentDescription = null) // Using Star as Psychology is missing
                Spacer(modifier = Modifier.width(8.dp))
                Text("Take Quiz 🧠", fontWeight = FontWeight.Bold)
            }
            
            if (isPlaying) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)),
                    color = AppColors.Green,
                    trackColor = Color.LightGray
                )
            }
        }
    }
}
