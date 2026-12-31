package com.example

import com.example.data.curriculum.AchievementsCatalog
import com.example.data.curriculum.CurriculumBuilder
import com.example.data.model.ExerciseType
import com.example.data.model.LeagueTier
import com.example.util.PersianFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumIntegrityTest {

    @Test
    fun `curriculum has 12 units, 120 lessons, and 600 exercises`() {
        val units = CurriculumBuilder.units
        assertEquals(12, units.size)
        val lessons = CurriculumBuilder.allLessons
        assertEquals(120, lessons.size)
        assertEquals(120, lessons.map { it.id }.toSet().size)
        val totalExercises = lessons.sumOf { it.exercises.size }
        assertEquals(600, totalExercises)
    }

    @Test
    fun `all 8 exercise types are present and valid`() {
        val allExercises = CurriculumBuilder.allLessons.flatMap { it.exercises }
        val presentTypes = allExercises.map { it.type }.toSet()
        assertEquals(ExerciseType.entries.toSet(), presentTypes)

        for (ex in allExercises) {
            assertTrue("Prompt blank for ${ex.id}", ex.promptFa.isNotBlank())
            assertTrue("Explanation blank for ${ex.id}", ex.explanationFa.isNotBlank())
            when (ex.type) {
                ExerciseType.WORD_MATCHING -> {
                    assertTrue("Match pairs missing for ${ex.id}", ex.matchPairs.size >= 3)
                }
                ExerciseType.SENTENCE_CONSTRUCTION -> {
                    assertTrue("Word bank empty for ${ex.id}", ex.wordBank.isNotEmpty())
                    assertEquals(
                        "Bank and expected words mismatch for ${ex.id}",
                        ex.expectedWordOrder.sorted(),
                        ex.wordBank.sorted(),
                    )
                }
                else -> {
                    assertTrue("Options missing for ${ex.id}", ex.options.size >= 2)
                    assertTrue(
                        "Correct option '${ex.correctOption}' not in options ${ex.options} for ${ex.id}",
                        ex.correctOption in ex.options,
                    )
                }
            }
        }
    }

    @Test
    fun `achievements catalog and league tiers are consistent`() {
        assertTrue(AchievementsCatalog.allAchievements.size >= 15)
        assertEquals(LeagueTier.NEST, LeagueTier.forXp(0))
        assertEquals(LeagueTier.SPARK, LeagueTier.forXp(180))
        assertEquals(LeagueTier.MASTER, LeagueTier.forXp(3000))
    }

    @Test
    fun `persian format converts digits and calculates days difference`() {
        assertEquals("۱۲۰", PersianFormat.number(120))
        assertEquals("۷۵٪", PersianFormat.percent(0.75f))
        assertEquals(1, PersianFormat.daysDifference("2026-12-30", "2026-12-31"))
        assertEquals(0, PersianFormat.daysDifference("2026-12-31", "2026-12-31"))
    }
}