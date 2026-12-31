package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserStatsEntity::class,
        LessonProgressEntity::class,
        ExerciseResultEntity::class,
        DailyActivityEntity::class,
        UnlockedAchievementEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class DanaDatabase : RoomDatabase() {
    abstract fun danaDao(): DanaDao

    companion object {
        @Volatile
        private var INSTANCE: DanaDatabase? = null

        fun getInstance(context: Context): DanaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DanaDatabase::class.java,
                    "dana_parrot.db",
                ).fallbackToDestructiveMigration(false).build()
                INSTANCE = instance
                instance
            }
        }
    }
}