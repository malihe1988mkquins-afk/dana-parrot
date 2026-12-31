package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.DanaFeedbackManager
import com.example.data.curriculum.CurriculumBuilder
import com.example.data.model.AchievementDefinition
import com.example.data.model.ExerciseItem
import com.example.data.model.ExerciseType
import com.example.data.model.PracticeMode
import com.example.data.repository.DanaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AnswerFeedback {
    NONE,
    CORRECT,
    INCORRECT,
}

data class LessonUiState(
    val isLoading: Boolean = true,
    val lessonId: Int = -1,
    val titleFa: String = "",
    val unitNumber: Int = 1,
    val baseXp: Int = 20,
    val estimatedMinutes: Int = 4,
    val exercises: List<ExerciseItem> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: String? = null,
    val constructedWords: List<String> = emptyList(),
    val availableWordIndices: Set<Int> = emptySet(),
    val selectedMatchEnglishId: String? = null,
    val matchedPairIds: Set<String> = emptySet(),
    val wrongMatchFlashPairId: String? = null,
    val feedback: AnswerFeedback = AnswerFeedback.NONE,
    val feedbackExplanation: String = "",
    val correctCount: Int = 0,
    val incorrectCount: Int = 0,
    val isCompleted: Boolean = false,
    val earnedXp: Int = 0,
    val bonusXp: Int = 0,
    val newAchievements: List<AchievementDefinition> = emptyList(),
    val updatedStreak: Int = 1,
    val unitCompleted: Boolean = false,
    val courseCompleted: Boolean = false,
    val hasNextLesson: Boolean = false,
) {
    val currentExercise: ExerciseItem? get() = exercises.getOrNull(currentIndex)
    val progressFraction: Float
        get() = if (exercises.isEmpty()) 0f else (currentIndex + if (feedback != AnswerFeedback.NONE) 1 else 0).toFloat() / exercises.size.toFloat()

    val canCheckAnswer: Boolean
        get() {
            val ex = currentExercise ?: return false
            if (feedback != AnswerFeedback.NONE) return false
            return when (ex.type) {
                ExerciseType.WORD_MATCHING -> matchedPairIds.size == ex.matchPairs.size && ex.matchPairs.isNotEmpty()
                ExerciseType.SENTENCE_CONSTRUCTION -> constructedWords.isNotEmpty()
                else -> selectedOption != null
            }
        }
}

class LessonViewModel(
    private val repository: DanaRepository,
    private val feedbackManager: DanaFeedbackManager,
    lessonId: Int,
    practiceModeKey: String?,
    maxUnlockedLessonId: Int,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LessonUiState())
    val uiState: StateFlow<LessonUiState> = _uiState.asStateFlow()

    private val startedAtMillis = System.currentTimeMillis()

    init {
        loadSession(lessonId, practiceModeKey, maxUnlockedLessonId)
    }

    private fun loadSession(lessonId: Int, practiceModeKey: String?, maxUnlockedLessonId: Int) {
        if (practiceModeKey != null) {
            val mode = PracticeMode.entries.firstOrNull { it.routeKey == practiceModeKey } ?: PracticeMode.QUICK_REVIEW
            val deck = CurriculumBuilder.buildPracticeDeck(mode, maxUnlockedLessonId)
            _uiState.value = prepareExerciseState(
                LessonUiState(
                    isLoading = false,
                    lessonId = -1,
                    titleFa = mode.titleFa,
                    unitNumber = ((maxUnlockedLessonId - 1) / 10 + 1).coerceIn(1, 12),
                    baseXp = 18,
                    estimatedMinutes = mode.estimatedMinutes,
                    exercises = deck,
                    hasNextLesson = false,
                )
            )
        } else {
            val lesson = CurriculumBuilder.getLesson(lessonId) ?: CurriculumBuilder.getLesson(1)!!
            _uiState.value = prepareExerciseState(
                LessonUiState(
                    isLoading = false,
                    lessonId = lesson.id,
                    titleFa = lesson.titleFa,
                    unitNumber = lesson.unitNumber,
                    baseXp = lesson.xpReward,
                    estimatedMinutes = lesson.estimatedMinutes,
                    exercises = lesson.exercises,
                    hasNextLesson = lesson.id < 120,
                )
            )
        }
    }

    private fun prepareExerciseState(state: LessonUiState): LessonUiState {
        val ex = state.exercises.getOrNull(state.currentIndex)
        return state.copy(
            selectedOption = null,
            constructedWords = emptyList(),
            availableWordIndices = ex?.wordBank?.indices?.toSet() ?: emptySet(),
            selectedMatchEnglishId = null,
            matchedPairIds = emptySet(),
            wrongMatchFlashPairId = null,
            feedback = AnswerFeedback.NONE,
            feedbackExplanation = "",
        )
    }

    fun selectOption(option: String) {
        if (_uiState.value.feedback != AnswerFeedback.NONE) return
        feedbackManager.playTap()
        _uiState.update { it.copy(selectedOption = option) }
    }

    fun toggleWordChip(wordIndex: Int) {
        val state = _uiState.value
        val ex = state.currentExercise ?: return
        if (state.feedback != AnswerFeedback.NONE) return
        if (wordIndex !in state.availableWordIndices) return
        feedbackManager.playTap()
        val word = ex.wordBank[wordIndex]
        _uiState.update {
            it.copy(
                constructedWords = it.constructedWords + word,
                availableWordIndices = it.availableWordIndices - wordIndex,
            )
        }
    }

    fun clearConstructedSentence() {
        val ex = _uiState.value.currentExercise ?: return
        if (_uiState.value.feedback != AnswerFeedback.NONE) return
        feedbackManager.playTap()
        _uiState.update {
            it.copy(
                constructedWords = emptyList(),
                availableWordIndices = ex.wordBank.indices.toSet(),
            )
        }
    }

    fun selectMatchEnglish(pairId: String) {
        val state = _uiState.value
        if (state.feedback != AnswerFeedback.NONE || pairId in state.matchedPairIds) return
        feedbackManager.playTap()
        val pair = state.currentExercise?.matchPairs?.firstOrNull { it.id == pairId }
        if (pair != null) {
            feedbackManager.speakEnglish(pair.english)
        }
        _uiState.update { it.copy(selectedMatchEnglishId = pairId, wrongMatchFlashPairId = null) }
    }

    fun selectMatchPersian(pairId: String) {
        val state = _uiState.value
        if (state.feedback != AnswerFeedback.NONE || pairId in state.matchedPairIds) return
        val selectedEn = state.selectedMatchEnglishId ?: return
        if (selectedEn == pairId) {
            feedbackManager.playCorrect()
            val newMatched = state.matchedPairIds + pairId
            _uiState.update {
                it.copy(
                    matchedPairIds = newMatched,
                    selectedMatchEnglishId = null,
                    wrongMatchFlashPairId = null,
                )
            }
        } else {
            feedbackManager.playIncorrect()
            _uiState.update {
                it.copy(
                    selectedMatchEnglishId = null,
                    wrongMatchFlashPairId = pairId,
                )
            }
        }
    }

    fun speakCurrent(slow: Boolean = false) {
        val text = _uiState.value.currentExercise?.audioTextEn
            ?: _uiState.value.currentExercise?.subtitleEn
            ?: return
        feedbackManager.speakEnglish(text, slow)
    }

    fun speakText(text: String, slow: Boolean = false) {
        feedbackManager.speakEnglish(text, slow)
    }

    fun checkAnswer() {
        val state = _uiState.value
        val ex = state.currentExercise ?: return
        if (state.feedback != AnswerFeedback.NONE) return

        val isCorrect = when (ex.type) {
            ExerciseType.WORD_MATCHING ->
                state.matchedPairIds.size == ex.matchPairs.size && ex.matchPairs.isNotEmpty()
            ExerciseType.SENTENCE_CONSTRUCTION ->
                state.constructedWords.joinToString(" ").equals(
                    ex.expectedWordOrder.joinToString(" "),
                    ignoreCase = true,
                )
            else ->
                state.selectedOption?.equals(ex.correctOption, ignoreCase = true) == true
        }

        if (isCorrect) {
            feedbackManager.playCorrect()
        } else {
            feedbackManager.playIncorrect()
        }

        val explanation = if (isCorrect) {
            ex.explanationFa
        } else {
            val rightText = when (ex.type) {
                ExerciseType.SENTENCE_CONSTRUCTION -> ex.expectedWordOrder.joinToString(" ")
                ExerciseType.WORD_MATCHING -> "همه جفت‌ها را با هم تطبیق بده"
                else -> ex.correctOption
            }
            "پاسخ درست: \u2066$rightText\u2069\n${ex.explanationFa}"
        }

        viewModelScope.launch {
            repository.recordExerciseResult(
                exerciseId = ex.id,
                lessonId = ex.lessonId,
                exerciseType = ex.type.name,
                isCorrect = isCorrect,
            )
        }

        _uiState.update {
            it.copy(
                feedback = if (isCorrect) AnswerFeedback.CORRECT else AnswerFeedback.INCORRECT,
                feedbackExplanation = explanation,
                correctCount = it.correctCount + if (isCorrect) 1 else 0,
                incorrectCount = it.incorrectCount + if (isCorrect) 0 else 1,
            )
        }
    }

    fun nextOrFinish() {
        val state = _uiState.value
        if (state.currentIndex < state.exercises.lastIndex) {
            _uiState.update { prepareExerciseState(it.copy(currentIndex = it.currentIndex + 1)) }
        } else {
            finishLesson()
        }
    }

    private fun finishLesson() {
        val state = _uiState.value
        val elapsedMinutes = ((System.currentTimeMillis() - startedAtMillis) / 60000L).toInt()
            .coerceAtLeast(state.estimatedMinutes.coerceAtMost(3))

        viewModelScope.launch {
            val result = repository.completeLessonSession(
                lessonId = state.lessonId,
                baseXp = state.baseXp,
                correctCount = state.correctCount,
                incorrectCount = state.incorrectCount,
                minutesSpent = elapsedMinutes,
            )
            if (result.newAchievements.isNotEmpty()) {
                feedbackManager.playAchievementUnlocked()
            } else {
                feedbackManager.playLessonComplete()
            }
            _uiState.update {
                it.copy(
                    isCompleted = true,
                    earnedXp = result.xpEarned,
                    bonusXp = result.bonusXp,
                    newAchievements = result.newAchievements,
                    updatedStreak = result.updatedStreak,
                    unitCompleted = result.unitCompleted,
                    courseCompleted = result.courseCompleted,
                )
            }
        }
    }

    class Factory(
        private val repository: DanaRepository,
        private val feedbackManager: DanaFeedbackManager,
        private val lessonId: Int,
        private val practiceModeKey: String?,
        private val maxUnlockedLessonId: Int,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LessonViewModel(
                repository = repository,
                feedbackManager = feedbackManager,
                lessonId = lessonId,
                practiceModeKey = practiceModeKey,
                maxUnlockedLessonId = maxUnlockedLessonId,
            ) as T
        }
    }
}