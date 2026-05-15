package com.sanatan.kavya_kanaja.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.sanatan.kavya_kanaja.model.Poem
import com.sanatan.kavya_kanaja.model.QuizQuestion

class QuizViewModel : ViewModel() {
    private val _currentPoem = mutableStateOf<Poem?>(null)
    val currentPoem: State<Poem?> = _currentPoem

    private val _currentQuestionIndex = mutableIntStateOf(0)
    val currentQuestionIndex: State<Int> = _currentQuestionIndex

    private val _selectedOptionIndex = mutableIntStateOf(-1)
    val selectedOptionIndex: State<Int> = _selectedOptionIndex

    private val _score = mutableIntStateOf(0)
    val score: State<Int> = _score

    private val _isQuizFinished = mutableStateOf(false)
    val isQuizFinished: State<Boolean> = _isQuizFinished

    private val _isAnswerChecked = mutableStateOf(false)
    val isAnswerChecked: State<Boolean> = _isAnswerChecked

    fun startQuiz(poem: Poem) {
        _currentPoem.value = poem
        _currentQuestionIndex.intValue = 0
        _selectedOptionIndex.intValue = -1
        _score.intValue = 0
        _isQuizFinished.value = false
        _isAnswerChecked.value = false
    }

    fun selectOption(index: Int) {
        if (!_isAnswerChecked.value) {
            _selectedOptionIndex.intValue = index
        }
    }

    fun checkAnswer() {
        val currentQuestion = _currentPoem.value?.quiz?.getOrNull(_currentQuestionIndex.intValue)
        if (currentQuestion != null && _selectedOptionIndex.intValue != -1) {
            if (_selectedOptionIndex.intValue == currentQuestion.correctAnswerIndex) {
                _score.intValue += 1
            }
            _isAnswerChecked.value = true
        }
    }

    fun nextQuestion() {
        val quizSize = _currentPoem.value?.quiz?.size ?: 0
        if (_currentQuestionIndex.intValue < quizSize - 1) {
            _currentQuestionIndex.intValue += 1
            _selectedOptionIndex.intValue = -1
            _isAnswerChecked.value = false
        } else {
            _isQuizFinished.value = true
        }
    }
    
    fun restartQuiz() {
        _currentQuestionIndex.intValue = 0
        _selectedOptionIndex.intValue = -1
        _score.intValue = 0
        _isQuizFinished.value = false
        _isAnswerChecked.value = false
    }
}
