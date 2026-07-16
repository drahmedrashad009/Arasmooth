package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.api.AiChallengeResponse
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = GameRepository(database.childProgressDao(), database.levelActivityDao())

    // UI state for child progress
    val progress: StateFlow<ChildProgress> = repository.progressFlow
        .filterNotNull()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ChildProgress()
        )

    // UI state for recent achievements/activities
    val activities: StateFlow<List<LevelActivity>> = repository.activitiesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // AI Challenge States
    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    private val _aiChallenge = MutableStateFlow<AiChallengeResponse?>(null)
    val aiChallenge: StateFlow<AiChallengeResponse?> = _aiChallenge.asStateFlow()

    private val _aiChallengeSuccess = MutableStateFlow<Boolean?>(null)
    val aiChallengeSuccess: StateFlow<Boolean?> = _aiChallengeSuccess.asStateFlow()

    // Active Interactive Level Quiz States
    private val _activeQuizLevel = MutableStateFlow<Int?>(null) // null, 1, 2, or 3
    val activeQuizLevel: StateFlow<Int?> = _activeQuizLevel.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _quizFeedback = MutableStateFlow<String?>(null)
    val quizFeedback: StateFlow<String?> = _quizFeedback.asStateFlow()

    private val _isAnsweredCorrectly = MutableStateFlow<Boolean?>(null)
    val isAnsweredCorrectly: StateFlow<Boolean?> = _isAnsweredCorrectly.asStateFlow()

    private val _quizStarsEarned = MutableStateFlow(0)
    val quizStarsEarned: StateFlow<Int> = _quizStarsEarned.asStateFlow()

    private val _isQuizCompleted = MutableStateFlow(false)
    val isQuizCompleted: StateFlow<Boolean> = _isQuizCompleted.asStateFlow()

    init {
        // Initialize child progress if not already present
        viewModelScope.launch {
            repository.getOrCreateProgress()
        }
    }

    // Update child's name
    fun changeChildName(newName: String) {
        viewModelScope.launch {
            val current = repository.getOrCreateProgress()
            repository.saveProgress(current.copy(name = newName))
        }
    }

    // Select character assistant
    fun selectCharacter(characterName: String) {
        viewModelScope.launch {
            val current = repository.getOrCreateProgress()
            repository.saveProgress(current.copy(selectedCharacter = characterName))
        }
    }

    // Trigger AI Dynamic Personalized Challenge
    fun loadPersonalizedAiChallenge() {
        viewModelScope.launch {
            _isAiLoading.value = true
            _aiChallengeSuccess.value = null
            try {
                // Fetch key from BuildConfig
                val apiKey = BuildConfig.GEMINI_API_KEY
                val charSelected = progress.value.selectedCharacter
                val challenge = repository.generateAiChallenge(apiKey, charSelected)
                _aiChallenge.value = challenge
            } catch (e: Exception) {
                Log.e("GameViewModel", "Failed to load AI challenge", e)
            } finally {
                _isAiLoading.value = false
            }
        }
    }

    // Submit AI Challenge answer
    fun submitAiChallengeAnswer(isCorrect: Boolean) {
        _aiChallengeSuccess.value = isCorrect
        val challenge = _aiChallenge.value ?: return

        viewModelScope.launch {
            val current = repository.getOrCreateProgress()
            val rewardStars = if (isCorrect) 15 else 0
            val updatedProgress = current.copy(
                stars = current.stars + rewardStars,
                completedChallengesCount = current.completedChallengesCount + 1
            )
            repository.saveProgress(updatedProgress)

            // Save activity to DB
            repository.addActivity(
                LevelActivity(
                    levelIndex = challenge.levelType,
                    activityName = "التحدي الذكي: ${challenge.targetWordOrPhrase}",
                    isCorrect = isCorrect,
                    feedback = if (isCorrect) "أجاب بشكل رائع على تحدي الذكاء الاصطناعي!" else "حاول مرة أخرى في تحدي الذكاء الاصطناعي"
                )
            )
        }
    }

    // Start a pre-defined level quiz (1, 2, or 3)
    fun startQuiz(level: Int) {
        _activeQuizLevel.value = level
        _currentQuestionIndex.value = 0
        _quizFeedback.value = null
        _isAnsweredCorrectly.value = null
        _quizStarsEarned.value = 0
        _isQuizCompleted.value = false
    }

    // Exit active quiz back to dashboard
    fun exitQuiz() {
        _activeQuizLevel.value = null
        _isQuizCompleted.value = false
    }

    // Submit answer to the current level question
    fun submitQuizAnswer(selectedOption: String, correctOption: String, questionText: String) {
        val isCorrect = selectedOption == correctOption
        _isAnsweredCorrectly.value = isCorrect

        val character = progress.value.selectedCharacter
        val feedbackText = if (isCorrect) {
            _quizStarsEarned.value += 5 // 5 stars per correct answer
            when (character) {
                "مون نايت" -> "أوووه! قوى الليل تلمع في عينيك! إجابة صحيحة يا بطل الضوء الشجاع! 🌟"
                "مايكل جاكسون" -> "Hee-Hee! ضربة إيقاعية صحيحة! قراءة مذهلة جداً! (Shamone!) 🕺"
                else -> "ياهووو! لقد قفزنا فوق العقبة وصندوق الذهب انفتح! إجابة رائعة! 🍄"
            }
        } else {
            when (character) {
                "مون نايت" -> "لا بأس يا بطل، فالقمر يعود مكتملاً دائماً! حاول مجدداً مع فارس الهلال. 🌙"
                "مايكل جاكسون" -> "أووو! ركز قليلاً يا صديقي ونقّر مجدداً لكي نمشي على القمر معاً! 🎶"
                else -> "ماما ميا! ماريو يحتاج لمساعدتك ثانية! ركّز واضغط الخيار الصحيح! ⭐️"
            }
        }
        _quizFeedback.value = feedbackText

        viewModelScope.launch {
            // Log this activity attempt
            repository.addActivity(
                LevelActivity(
                    levelIndex = activeQuizLevel.value ?: 1,
                    activityName = "$questionText ($selectedOption)",
                    isCorrect = isCorrect,
                    feedback = feedbackText
                )
            )
        }
    }

    // Advance to next question or complete quiz
    fun nextQuestion(totalQuestions: Int) {
        val nextIndex = _currentQuestionIndex.value + 1
        _isAnsweredCorrectly.value = null
        _quizFeedback.value = null

        if (nextIndex < totalQuestions) {
            _currentQuestionIndex.value = nextIndex
        } else {
            // Quiz completed!
            _isQuizCompleted.value = true
            viewModelScope.launch {
                val current = repository.getOrCreateProgress()
                val newlyEarnedStars = _quizStarsEarned.value
                val currentLevelToUnlock = if (current.currentLevel == activeQuizLevel.value && current.currentLevel < 3) {
                    current.currentLevel + 1
                } else {
                    current.currentLevel
                }
                repository.saveProgress(
                    current.copy(
                        stars = current.stars + newlyEarnedStars,
                        currentLevel = currentLevelToUnlock
                    )
                )
            }
        }
    }

    // Reset progress entirely (for dad to reset and test)
    fun resetProgress() {
        viewModelScope.launch {
            repository.clearActivities()
            repository.saveProgress(ChildProgress())
            _activeQuizLevel.value = null
            _aiChallenge.value = null
        }
    }

    // Mock logs helper to prevent empty database state warnings
    object Log {
        fun e(tag: String, msg: String, e: Throwable? = null) {
            android.util.Log.e(tag, msg, e)
        }
    }
}
