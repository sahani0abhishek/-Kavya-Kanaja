package com.sanatan.kavya_kanaja.viewmodel

import android.app.Application
import android.content.Context
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sanatan.kavya_kanaja.model.Poem
import com.sanatan.kavya_kanaja.repository.PoemRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

class PoemViewModel(application: Application) : AndroidViewModel(application), TextToSpeech.OnInitListener {
    private val repository = PoemRepository(application)
    private var mediaPlayer: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private val prefs = application.getSharedPreferences("kavya_kanaja_prefs", Context.MODE_PRIVATE)

    private val _poems = mutableStateOf<List<Poem>>(emptyList())
    val poems: State<List<Poem>> = _poems

    private val _currentPoem = mutableStateOf<Poem?>(null)
    val currentPoem: State<Poem?> = _currentPoem

    private val _selectedDate = mutableStateOf(Calendar.getInstance(TimeZone.getTimeZone("UTC")))
    val selectedDate: State<Calendar> = _selectedDate

    private val _isPlaying = mutableStateOf(false)
    val isPlaying: State<Boolean> = _isPlaying

    private val _progress = mutableStateOf(0f)
    val progress: State<Float> = _progress

    // Gamification State
    private val _xp = mutableIntStateOf(prefs.getInt("user_xp", 0))
    val xp: State<Int> = _xp

    private val _streak = mutableIntStateOf(prefs.getInt("user_streak", 0))
    val streak: State<Int> = _streak

    private val _level = mutableIntStateOf((_xp.intValue / 100) + 1)
    val level: State<Int> = _level
    
    // Level Unlock Logic
    private val _unlockedLevel = mutableIntStateOf(prefs.getInt("unlocked_level", 1))
    val unlockedLevel: State<Int> = _unlockedLevel

    // Achievement State
    private val _claimedAchievements = mutableStateOf<Set<String>>(
        prefs.getStringSet("claimed_achievements", emptySet()) ?: emptySet()
    )
    val claimedAchievements: State<Set<String>> = _claimedAchievements

    // Weekly progress: Store days of the current week that are completed (0-6, Sunday-Saturday)
    private val _weeklyCompletions = mutableStateOf<Set<Int>>(
        prefs.getStringSet("weekly_completions", emptySet())?.map { it.toInt() }?.toSet() ?: emptySet()
    )
    val weeklyCompletions: State<Set<Int>> = _weeklyCompletions

    private val _eventFlow = MutableSharedFlow<String>()
    val eventFlow = _eventFlow.asSharedFlow()

    private val _readPoems = mutableStateOf<Set<String>>(
        prefs.getStringSet("read_poem_titles", null) ?: emptySet()
    )
    val readPoems: State<Set<String>> = _readPoems

    private val _completedPoemsCount = mutableIntStateOf(_readPoems.value.size)
    val completedPoemsCount: State<Int> = _completedPoemsCount

    // Theme State - Default to false (Light Mode) as requested
    private val _isDarkMode = mutableStateOf(prefs.getBoolean("is_dark_mode", false))
    val isDarkMode: State<Boolean> = _isDarkMode

    fun toggleDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
        prefs.edit().putBoolean("is_dark_mode", enabled).apply()
    }

    // Using UTC for all internal date calculations to prevent timezone/DST shifts
    val startDate: Calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        set(2024, Calendar.MAY, 1, 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }

    init {
        loadPoems()
        checkStreak()
        tts = TextToSpeech(application, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("kn", "IN"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale.US)
            }
            isTtsReady = true
        }
    }

    private fun loadPoems() {
        _poems.value = repository.getPoems()
        updatePoemForDate(Calendar.getInstance())
    }

    private fun checkStreak() {
        val today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val lastLoginDay = prefs.getInt("last_login_day", -1)
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val lastLoginYear = prefs.getInt("last_login_year", -1)
        
        val savedStreak = prefs.getInt("user_streak", 0)
        _streak.intValue = savedStreak

        if (lastLoginDay != -1) {
            if (currentYear == lastLoginYear && today > lastLoginDay + 1) {
                _streak.intValue = 0
                prefs.edit().putInt("user_streak", 0).apply()
            }
        }

        prefs.edit().apply {
            putInt("last_login_day", today)
            putInt("last_login_year", currentYear)
            apply()
        }
    }

    fun addXp(amount: Int) {
        _xp.intValue += amount
        _level.intValue = (_xp.intValue / 100) + 1
        prefs.edit().putInt("user_xp", _xp.intValue).apply()
    }
    
    fun unlockNextLevel(currentLevel: Int) {
        if (currentLevel >= _unlockedLevel.intValue) {
            _unlockedLevel.intValue = currentLevel + 1
            prefs.edit().putInt("unlocked_level", _unlockedLevel.intValue).apply()
            addXp(50) // Bonus XP for unlocking new level
            viewModelScope.launch {
                _eventFlow.emit("Level ${currentLevel + 1} Unlocked! 🎉")
            }
        }
    }

    fun markPoemAsRead(title: String) {
        if (!_readPoems.value.contains(title)) {
            val newReadSet = _readPoems.value.toMutableSet().apply { add(title) }
            _readPoems.value = newReadSet
            prefs.edit().putStringSet("read_poem_titles", HashSet(newReadSet)).apply()
            
            addXp(10)
            _completedPoemsCount.intValue = newReadSet.size
            prefs.edit().putInt("completed_poems", _completedPoemsCount.intValue).apply()

            val dayOfWeek = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
            val newWeeklySet = _weeklyCompletions.value.toMutableSet().apply { add(dayOfWeek) }
            _weeklyCompletions.value = newWeeklySet
            prefs.edit().putStringSet("weekly_completions", newWeeklySet.map { it.toString() }.toSet()).apply()
            
            viewModelScope.launch {
                _eventFlow.emit("Congratulations! Poem marked as read. +10 XP")
            }
        }
    }

    fun claimAchievement(id: String) {
        val newClaimed = _claimedAchievements.value.toMutableSet().apply { add(id) }
        _claimedAchievements.value = newClaimed
        prefs.edit().putStringSet("claimed_achievements", newClaimed).apply()
        addXp(50)
        viewModelScope.launch {
            _eventFlow.emit("Achievement Claimed! +50 XP")
        }
    }

    fun claimStreakReward() {
        val dayOfWeek = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        if (_weeklyCompletions.value.contains(dayOfWeek)) {
            _streak.intValue += 1
            prefs.edit().putInt("user_streak", _streak.intValue).apply()
            addXp(20)
            viewModelScope.launch {
                _eventFlow.emit("Streak Reward Claimed! +20 XP")
            }
        }
    }

    fun updatePoemForDate(date: Calendar) {
        // Normalize any input date to UTC start-of-day
        val targetDate = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = date.timeInMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        
        _selectedDate.value = targetDate
        val allPoems = _poems.value
        if (allPoems.isNotEmpty()) {
            val diffInMillis = targetDate.timeInMillis - startDate.timeInMillis
            // In UTC, each day is exactly 24 hours, so toDays is accurate
            val diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis)
            val index = ((diffInDays % allPoems.size + allPoems.size) % allPoems.size).toInt()
            _currentPoem.value = allPoems[index]
            stopAudio()
        }
    }

    fun playAudio(text: String) {
        if (isTtsReady) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "poem_tts")
            _isPlaying.value = true
            addXp(5)
            
            viewModelScope.launch {
                _progress.value = 0f
                for (i in 1..100) {
                    if (!_isPlaying.value) break
                    delay(200) 
                    _progress.value = i / 100f
                }
                _isPlaying.value = false
                _progress.value = 0f
            }
        }
    }

    fun pauseAudio() {
        tts?.stop()
        _isPlaying.value = false
    }

    fun stopAudio() {
        tts?.stop()
        _isPlaying.value = false
        _progress.value = 0f
    }

    override fun onCleared() {
        super.onCleared()
        tts?.shutdown()
        stopAudio()
    }
}
