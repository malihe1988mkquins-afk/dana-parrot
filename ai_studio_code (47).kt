package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.DanaDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.data.model.LessonStatus
import com.example.data.repository.DanaRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: DanaDatabase
    private lateinit var repo: DanaRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, DanaDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = DanaRepository(db.danaDao(), UserPreferencesDataStore(context))
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `app name matches Persian Dana Parrot branding`() {
        assertEquals("طوطی سبز دانا", context.getString(R.string.app_name))
    }

    @Test
    fun `lesson progression unlocks sequentially and persists XP and achievements`() = runTest {
        repo.ensureInitialized()
        val initialStats = repo.userStatsFlow.first()
        val initialProgress = repo.lessonProgressFlow.first()

        assertEquals(LessonStatus.CURRENT, repo.getLessonStatus(1, initialProgress, initialStats.currentLessonId))
        assertEquals(LessonStatus.LOCKED, repo.getLessonStatus(2, initialProgress, initialStats.currentLessonId))

        val result = repo.completeLessonSession(
            lessonId = 1,
            baseXp = 20,
            correctCount = 5,
            incorrectCount = 0,
            minutesSpent = 4,
        )

        assertTrue(result.xpEarned >= 20)
        assertEquals(1, result.updatedStreak)
        assertTrue(result.newAchievements.any { it.id == "first_lesson" })

        val updatedStats = repo.userStatsFlow.first()
        val updatedProgress = repo.lessonProgressFlow.first()
        assertEquals(2, updatedStats.currentLessonId)
        assertEquals(LessonStatus.COMPLETED, repo.getLessonStatus(1, updatedProgress, updatedStats.currentLessonId))
        assertEquals(LessonStatus.CURRENT, repo.getLessonStatus(2, updatedProgress, updatedStats.currentLessonId))
        assertEquals(LessonStatus.LOCKED, repo.getLessonStatus(3, updatedProgress, updatedStats.currentLessonId))
    }

    @Test
    fun `full reset clears progress, XP, streak, and onboarding state`() = runTest {
        repo.completeOnboarding()
        repo.completeLessonSession(lessonId = 1, baseXp = 20, correctCount = 5, incorrectCount = 0, minutesSpent = 4)
        assertTrue(repo.preferencesFlow.first().onboardingCompleted)
        assertTrue(repo.userStatsFlow.first().totalXp > 0)

        repo.resetAllProgress()

        val stats = repo.userStatsFlow.first()
        assertEquals(0, stats.totalXp)
        assertEquals(1, stats.currentLessonId)
        assertEquals(0, stats.streakDays)
        assertTrue(repo.lessonProgressFlow.first().isEmpty())
        assertTrue(repo.unlockedAchievementsFlow.first().isEmpty())
        assertFalse(repo.preferencesFlow.first().onboardingCompleted)
    }
}