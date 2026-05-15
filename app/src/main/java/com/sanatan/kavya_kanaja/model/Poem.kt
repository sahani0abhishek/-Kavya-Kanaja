package com.sanatan.kavya_kanaja.model

data class Poem(
    val id: Int,
    val title: String,
    val poet: String,
    val text: String,
    val englishText: String = "",
    val wordMeanings: Map<String, String>,
    val bhavartha: String,
    val audio: String,
    val poetBio: String = "",
    val poetWorks: List<String> = emptyList(),
    val quiz: List<QuizQuestion> = emptyList()
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int
)
