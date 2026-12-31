package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_stats")
data class UserStatsEntity(
    @PrimaryKey val id: Int = 1,
    val totalXp: Int = 0,
    val currentLessonId: Int = 1,
    val currentUnitNumber: Int = 1,
    val streakDays: Int = 0,
    val bestStreakDays: Int = 0,
    val lastStudyDateKey: String = "",
    val totalCorrectAnswers: Int = 0,
    val totalIncorrectAnswers: Int = 0,
    val totalSessions: Int = 0,
    val energy: Int = 5,
    val maxEnergy: Int = 5,
    val lastEnergyRefillMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: Int,
    val unitNumber: Int,
    val isCompleted: Boolean,
    val bestAccuracy: Float,
    val starsEarned: Int,
    val timesCompleted: Int,
    val completedAtMillis: Long,
)

@Entity(tableName = "exercise_results")
data class ExerciseResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseId: String,
    val lessonId: Int,
    val exerciseType: String,
    val isCorrect: Boolean,
    val answeredAtMillis: Long,
)

@Entity(tableName = "daily_activity")
data class DailyActivityEntity(
    @PrimaryKey val dateKey: String,
    val xpEarned: Int = 0,
    val minutesPracticed: Int = 0,
    val lessonsCompleted: Int = 0,
    val correctAnswers: Int = 0,
    val incorrectAnswers: Int = 0,
)

@Entity(tableName = "unlocked_achievements")
data class UnlockedAchievementEntity(
    @PrimaryKey val achievementId: String,
    val unlockedAtMillis: Long,
)