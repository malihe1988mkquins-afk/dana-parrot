package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.DanaFeedbackManager
import com.example.data.curriculum.CurriculumBuilder
import com.example.data.local.DailyActivityEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserStatsEntity
import com.example.data.model.LeagueTier
import com.example.data.model.LessonStatus
import com.example.data.repository.DanaRepository
import com.example.util.PersianFormat
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
    val isReady: Boolean = false,
    val preferences: UserPreferences = UserPreferences(),
    val stats: UserStatsEntity = UserStatsEntity(),
    val lessonProgress: Map<Int, LessonProgressEntity> = emptyMap(),
    val recentActivity: List<DailyActivityEntity> = emptyList(),
    val unlockedAchievementIds: Set<String> = emptySet(),
) {
    val completedLessonsCount: Int get() = lessonProgress.values.count { it.isCompleted }
    val totalLessonsCount: Int get() = CurriculumBuilder.allLessons.size
    val overallProgressFraction: Float
        get() = if (totalLessonsCount == 0) 0f else completedLessonsCount.toFloat() / totalLessonsCount.toFloat()

    val currentUnitNumber: Int get() = stats.currentUnitNumber.coerceIn(1, 12)
    val currentUnitTitleFa: String
        get() = CurriculumBuilder.getUnit(currentUnitNumber)?.titleFa ?: "اولین قدم‌ها"
    val currentLevelLabelFa: String
        get() = CurriculumBuilder.getUnit(currentUnitNumber)?.levelLabelFa ?: "مقدماتی ۱"

    val todayActivity: DailyActivityEntity
        get() {
            val key = PersianFormat.todayKey()
            return recentActivity.firstOrNull { it.dateKey == key } ?: DailyActivityEntity(dateKey = key)
        }

    val dailyGoalProgressFraction: Float
        get() {
            val goal = preferences.dailyGoalMinutes.coerceAtLeast(1)
            return (todayActivity.minutesPracticed.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
        }

    val leagueTier: LeagueTier get() = LeagueTier.forXp(stats.totalXp)
    val nextLeagueTier: LeagueTier? get() = LeagueTier.nextAfter(leagueTier)

    val accuracyPercent: Float
        get() {
            val total = stats.totalCorrectAnswers + stats.totalIncorrectAnswers
            return if (total == 0) 0f else stats.totalCorrectAnswers.toFloat() / total.toFloat()
        }

    fun statusOfLesson(lessonId: Int): LessonStatus {
        val progress = lessonProgress[lessonId]
        if (progress?.isCompleted == true) return LessonStatus.COMPLETED
        if (lessonId == stats.currentLessonId) return LessonStatus.CURRENT
        if (lessonId == 1) return LessonStatus.AVAILABLE
        val prevDone = lessonProgress[lessonId - 1]?.isCompleted == true
        return if (prevDone) LessonStatus.AVAILABLE else LessonStatus.LOCKED
    }

    fun completedInUnit(unitNumber: Int): Int {
        return lessonProgress.values.count { it.unitNumber == unitNumber && it.isCompleted }
    }
}

class MainViewModel(
    private val repository: DanaRepository,
    val feedbackManager: DanaFeedbackManager,
) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    val uiState: StateFlow<MainUiState> = combine(
        repository.preferencesFlow,
        repository.userStatsFlow,
        repository.lessonProgressFlow,
        repository.recentDailyActivityFlow,
        repository.unlockedAchievementsFlow,
    ) { prefs, stats, progress, daily, unlocked ->
        feedbackManager.soundEnabled = prefs.soundEnabled
        feedbackManager.vibrationEnabled = prefs.vibrationEnabled
        if (feedbackManager.musicEnabled != prefs.musicEnabled) {
            feedbackManager.updateAmbientMusic(prefs.musicEnabled)
        }
        MainUiState(
            isReady = true,
            preferences = prefs,
            stats = stats,
            lessonProgress = progress,
            recentActivity = daily,
            unlockedAchievementIds = unlocked,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState(isReady = false),
    )

    fun completeOnboarding() {
        viewModelScope.launch {
            feedbackManager.playAchievementUnlocked()
            repository.completeOnboarding()
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setSoundEnabled(enabled)
            feedbackManager.soundEnabled = enabled
            if (enabled) feedbackManager.playTap()
        }
    }

    fun setMusicEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setMusicEnabled(enabled)
            feedbackManager.updateAmbientMusic(enabled)
        }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setVibrationEnabled(enabled)
            feedbackManager.vibrationEnabled = enabled
            if (enabled) feedbackManager.playCorrect()
        }
    }

    fun setDailyGoalMinutes(minutes: Int) {
        viewModelScope.launch {
            feedbackManager.playTap()
            repository.setDailyGoalMinutes(minutes)
        }
    }

    fun setTextSizeScale(scale: Float) {
        viewModelScope.launch {
            feedbackManager.playTap()
            repository.setTextSizeScale(scale)
        }
    }

    fun setDarkModeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            feedbackManager.playTap()
            repository.setDarkModeEnabled(enabled)
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            feedbackManager.updateAmbientMusic(false)
        }
    }

    fun playTap() = feedbackManager.playTap()
    fun speakEnglish(text: String, slow: Boolean = false) = feedbackManager.speakEnglish(text, slow)

    class Factory(
        private val repository: DanaRepository,
        private val feedbackManager: DanaFeedbackManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository, feedbackManager) as T
        }
    }
}