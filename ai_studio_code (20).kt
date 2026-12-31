package com.example.data.repository

import com.example.data.curriculum.AchievementsCatalog
import com.example.data.curriculum.CurriculumBuilder
import com.example.data.local.DailyActivityEntity
import com.example.data.local.DanaDao
import com.example.data.local.ExerciseResultEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.UnlockedAchievementEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesDataStore
import com.example.data.local.UserStatsEntity
import com.example.data.model.AchievementDefinition
import com.example.data.model.LessonStatus
import com.example.util.PersianFormat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class LessonCompletionResult(
    val xpEarned: Int,
    val bonusXp: Int,
    val newAchievements: List<AchievementDefinition>,
    val updatedStreak: Int,
    val unitCompleted: Boolean,
    val courseCompleted: Boolean,
)

class DanaRepository(
    private val dao: DanaDao,
    private val preferencesDataStore: UserPreferencesDataStore,
) {
    val userStatsFlow: Flow<UserStatsEntity> = dao.observeUserStats().map { it ?: UserStatsEntity() }
    val lessonProgressFlow: Flow<Map<Int, LessonProgressEntity>> =
        dao.observeAllLessonProgress().map { list -> list.associateBy { it.lessonId } }
    val recentDailyActivityFlow: Flow<List<DailyActivityEntity>> = dao.observeRecentDailyActivity()
    val unlockedAchievementsFlow: Flow<Set<String>> =
        dao.observeUnlockedAchievements().map { list -> list.map { it.achievementId }.toSet() }
    val preferencesFlow: Flow<UserPreferences> = preferencesDataStore.preferencesFlow

    suspend fun ensureInitialized() {
        if (dao.getUserStatsOnce() == null) {
            dao.upsertUserStats(UserStatsEntity())
        }
    }

    suspend fun completeOnboarding() {
        ensureInitialized()
        preferencesDataStore.setOnboardingCompleted(true)
        unlockAchievementIfNeeded("first_flight")
    }

    suspend fun setSoundEnabled(enabled: Boolean) = preferencesDataStore.setSoundEnabled(enabled)
    suspend fun setMusicEnabled(enabled: Boolean) = preferencesDataStore.setMusicEnabled(enabled)
    suspend fun setVibrationEnabled(enabled: Boolean) = preferencesDataStore.setVibrationEnabled(enabled)
    suspend fun setDailyGoalMinutes(minutes: Int) = preferencesDataStore.setDailyGoalMinutes(minutes)
    suspend fun setTextSizeScale(scale: Float) = preferencesDataStore.setTextSizeScale(scale)
    suspend fun setDarkModeEnabled(enabled: Boolean) = preferencesDataStore.setDarkModeEnabled(enabled)

    suspend fun resetAllProgress() {
        dao.resetAllProgress()
        preferencesDataStore.resetPreferences()
    }

    fun getLessonStatus(
        lessonId: Int,
        completedMap: Map<Int, LessonProgressEntity>,
        currentLessonId: Int,
    ): LessonStatus {
        val progress = completedMap[lessonId]
        if (progress?.isCompleted == true) return LessonStatus.COMPLETED
        if (lessonId == currentLessonId) return LessonStatus.CURRENT
        if (lessonId == 1) return LessonStatus.AVAILABLE
        val prevDone = completedMap[lessonId - 1]?.isCompleted == true
        return if (prevDone) LessonStatus.AVAILABLE else LessonStatus.LOCKED
    }

    suspend fun recordExerciseResult(
        exerciseId: String,
        lessonId: Int,
        exerciseType: String,
        isCorrect: Boolean,
    ) {
        dao.insertExerciseResult(
            ExerciseResultEntity(
                exerciseId = exerciseId,
                lessonId = lessonId,
                exerciseType = exerciseType,
                isCorrect = isCorrect,
                answeredAtMillis = System.currentTimeMillis(),
            )
        )
    }

    suspend fun completeLessonSession(
        lessonId: Int, // -1 for Practice sessions
        baseXp: Int,
        correctCount: Int,
        incorrectCount: Int,
        minutesSpent: Int,
    ): LessonCompletionResult {
        ensureInitialized()
        val now = System.currentTimeMillis()
        val today = PersianFormat.todayKey()
        val currentStats = dao.getUserStatsOnce() ?: UserStatsEntity()
        val totalAnswers = (correctCount + incorrectCount).coerceAtLeast(1)
        val accuracy = correctCount.toFloat() / totalAnswers.toFloat()
        val stars = when {
            accuracy >= 0.9f -> 3
            accuracy >= 0.7f -> 2
            else -> 1
        }
        val bonusXp = if (accuracy == 1f) 10 else if (accuracy >= 0.8f) 5 else 0
        val earnedXp = baseXp + bonusXp

        var unitCompleted = false
        var courseCompleted = false
        var nextLessonId = currentStats.currentLessonId
        var nextUnit = currentStats.currentUnitNumber

        if (lessonId > 0) {
            val lesson = CurriculumBuilder.getLesson(lessonId)
            val unitNum = lesson?.unitNumber ?: ((lessonId - 1) / 10 + 1)
            val prev = dao.getLessonProgressOnce(lessonId)
            val updated = LessonProgressEntity(
                lessonId = lessonId,
                unitNumber = unitNum,
                isCompleted = true,
                bestAccuracy = maxOf(prev?.bestAccuracy ?: 0f, accuracy),
                starsEarned = maxOf(prev?.starsEarned ?: 0, stars),
                timesCompleted = (prev?.timesCompleted ?: 0) + 1,
                completedAtMillis = now,
            )
            dao.upsertLessonProgress(updated)

            if (lessonId >= currentStats.currentLessonId && lessonId < 120) {
                nextLessonId = lessonId + 1
            } else if (lessonId == 120) {
                nextLessonId = 120
            }
            nextUnit = ((nextLessonId - 1) / 10 + 1).coerceIn(1, 12)
            val unitDoneCount = dao.countCompletedInUnit(unitNum)
            unitCompleted = (unitDoneCount >= 10 && prev?.isCompleted != true)
            courseCompleted = (dao.countCompletedLessons() >= 120)
        }

        // Real local-date streak calculation
        val updatedStreak = when {
            currentStats.lastStudyDateKey == today -> currentStats.streakDays.coerceAtLeast(1)
            currentStats.lastStudyDateKey.isBlank() -> 1
            PersianFormat.daysDifference(currentStats.lastStudyDateKey, today) == 1 ->
                currentStats.streakDays + 1
            else -> 1
        }

        val todayActivity = dao.getDailyActivityOnce(today) ?: DailyActivityEntity(dateKey = today)
        dao.upsertDailyActivity(
            todayActivity.copy(
                xpEarned = todayActivity.xpEarned + earnedXp,
                minutesPracticed = todayActivity.minutesPracticed + minutesSpent.coerceAtLeast(1),
                lessonsCompleted = todayActivity.lessonsCompleted + if (lessonId > 0) 1 else 0,
                correctAnswers = todayActivity.correctAnswers + correctCount,
                incorrectAnswers = todayActivity.incorrectAnswers + incorrectCount,
            )
        )

        val newStats = currentStats.copy(
            totalXp = currentStats.totalXp + earnedXp,
            currentLessonId = nextLessonId,
            currentUnitNumber = nextUnit,
            streakDays = updatedStreak,
            bestStreakDays = maxOf(currentStats.bestStreakDays, updatedStreak),
            lastStudyDateKey = today,
            totalCorrectAnswers = currentStats.totalCorrectAnswers + correctCount,
            totalIncorrectAnswers = currentStats.totalIncorrectAnswers + incorrectCount,
            totalSessions = currentStats.totalSessions + 1,
            energy = currentStats.energy.coerceIn(1, currentStats.maxEnergy),
        )
        dao.upsertUserStats(newStats)

        val unlockedNow = evaluateAndUnlockAchievements(newStats)
        val achievementBonus = unlockedNow.sumOf { it.xpBonus }
        if (achievementBonus > 0) {
            dao.upsertUserStats(newStats.copy(totalXp = newStats.totalXp + achievementBonus))
        }

        return LessonCompletionResult(
            xpEarned = earnedXp,
            bonusXp = bonusXp + achievementBonus,
            newAchievements = unlockedNow,
            updatedStreak = updatedStreak,
            unitCompleted = unitCompleted,
            courseCompleted = courseCompleted,
        )
    }

    private suspend fun unlockAchievementIfNeeded(id: String): AchievementDefinition? {
        val existing = dao.getUnlockedAchievementIdsOnce()
        if (id in existing) return null
        val def = AchievementsCatalog.allAchievements.firstOrNull { it.id == id } ?: return null
        dao.insertAchievement(UnlockedAchievementEntity(id, System.currentTimeMillis()))
        val stats = dao.getUserStatsOnce() ?: UserStatsEntity()
        dao.upsertUserStats(stats.copy(totalXp = stats.totalXp + def.xpBonus))
        return def
    }

    private suspend fun evaluateAndUnlockAchievements(stats: UserStatsEntity): List<AchievementDefinition> {
        val existing = dao.getUnlockedAchievementIdsOnce().toMutableSet()
        val completedTotal = dao.countCompletedLessons()
        val unit6Done = dao.countCompletedInUnit(6) >= 10
        val anyUnitDone = (1..12).any { dao.countCompletedInUnit(it) >= 10 }

        val candidates = buildList {
            add("first_flight")
            if (completedTotal >= 1) add("first_lesson")
            if (completedTotal >= 5) add("five_lessons")
            if (completedTotal >= 10) add("ten_lessons")
            if (anyUnitDone) add("unit_complete")
            if (completedTotal >= 30) add("thirty_lessons")
            if (completedTotal >= 60) add("sixty_lessons")
            if (completedTotal >= 120) add("full_path")
            if (stats.totalCorrectAnswers >= 25) add("correct_25")
            if (stats.totalCorrectAnswers >= 100) add("correct_100")
            if (stats.totalCorrectAnswers >= 300) add("vocab_master")
            if (stats.streakDays >= 3) add("streak_3")
            if (stats.streakDays >= 7) add("streak_7")
            if (stats.streakDays >= 30) add("streak_30")
            if (stats.totalXp >= 500) add("xp_500")
            if (unit6Done) add("conversation_hero")
        }

        val newlyUnlocked = mutableListOf<AchievementDefinition>()
        for (id in candidates) {
            if (id !in existing) {
                val def = AchievementsCatalog.allAchievements.firstOrNull { it.id == id }
                if (def != null) {
                    dao.insertAchievement(UnlockedAchievementEntity(id, System.currentTimeMillis()))
                    existing.add(id)
                    newlyUnlocked.add(def)
                }
            }
        }
        return newlyUnlocked
    }
}