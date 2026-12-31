package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface DanaDao {
    @Query("SELECT * FROM user_stats WHERE id = 1")
    fun observeUserStats(): Flow<UserStatsEntity?>

    @Query("SELECT * FROM user_stats WHERE id = 1")
    suspend fun getUserStatsOnce(): UserStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserStats(stats: UserStatsEntity)

    @Query("SELECT * FROM lesson_progress ORDER BY lessonId ASC")
    fun observeAllLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    suspend fun getLessonProgressOnce(lessonId: Int): LessonProgressEntity?

    @Query("SELECT COUNT(*) FROM lesson_progress WHERE isCompleted = 1")
    suspend fun countCompletedLessons(): Int

    @Query("SELECT COUNT(*) FROM lesson_progress WHERE unitNumber = :unitNumber AND isCompleted = 1")
    suspend fun countCompletedInUnit(unitNumber: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(progress: LessonProgressEntity)

    @Insert
    suspend fun insertExerciseResult(result: ExerciseResultEntity)

    @Query("SELECT * FROM daily_activity ORDER BY dateKey DESC LIMIT 14")
    fun observeRecentDailyActivity(): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activity WHERE dateKey = :dateKey")
    suspend fun getDailyActivityOnce(dateKey: String): DailyActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyActivity(activity: DailyActivityEntity)

    @Query("SELECT * FROM unlocked_achievements ORDER BY unlockedAtMillis DESC")
    fun observeUnlockedAchievements(): Flow<List<UnlockedAchievementEntity>>

    @Query("SELECT achievementId FROM unlocked_achievements")
    suspend fun getUnlockedAchievementIdsOnce(): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievement(achievement: UnlockedAchievementEntity)

    @Query("DELETE FROM user_stats")
    suspend fun clearUserStats()

    @Query("DELETE FROM lesson_progress")
    suspend fun clearLessonProgress()

    @Query("DELETE FROM exercise_results")
    suspend fun clearExerciseResults()

    @Query("DELETE FROM daily_activity")
    suspend fun clearDailyActivity()

    @Query("DELETE FROM unlocked_achievements")
    suspend fun clearAchievements()

    @Transaction
    suspend fun resetAllProgress() {
        clearUserStats()
        clearLessonProgress()
        clearExerciseResults()
        clearDailyActivity()
        clearAchievements()
        upsertUserStats(UserStatsEntity())
    }
}