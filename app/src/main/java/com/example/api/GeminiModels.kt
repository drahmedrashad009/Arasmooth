package com.example.api

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Part(val text: String?)

@JsonClass(generateAdapter = true)
data class Content(val parts: List<Part>)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val responseMimeType: String? = null,
    val temperature: Float? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class PartResponse(val text: String?)

@JsonClass(generateAdapter = true)
data class ContentResponse(val parts: List<PartResponse>?)

@JsonClass(generateAdapter = true)
data class Candidate(val content: ContentResponse?)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(val candidates: List<Candidate>?)

// Target JSON format for Gemini AI Analysis Response
@JsonClass(generateAdapter = true)
data class AiChallengeResponse(
    val characterName: String, // e.g. "مون نايت", "مايكل جاكسون", "ماريو"
    val characterGreeting: String, // Arabic words of encouragement from that character
    val targetWordOrPhrase: String, // Arabic phrase/word appropriate for child
    val soundGuidingText: String, // Phonetic spelling or guidance in Arabic (e.g., "مـ - ا - ر - ي - و")
    val levelType: Int, // 1 for letter, 2 for word, 3 for sentence
    val questionPrompt: String, // "اقرأ الكلمة التالية لمساعدة البطل"
    val rewardDetails: String // "ستحصل على 15 نجمة وبطل جديد!"
)
