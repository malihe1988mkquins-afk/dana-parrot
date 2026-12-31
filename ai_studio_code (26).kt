package com.example.data.model

enum class DanaMood {
    HAPPY,
    EXCITED,
    THINKING,
    SURPRISED,
    CELEBRATING,
    ENCOURAGING,
    EXPLAINING,
    SLEEPING,
}

enum class ExerciseType(val persianLabel: String) {
    MULTIPLE_CHOICE("چندگزینه‌ای"),
    WORD_MATCHING("تطبیق واژه‌ها"),
    SENTENCE_CONSTRUCTION("جمله‌سازی"),
    LISTENING("مهارت شنیداری"),
    TRANSLATION("ترجمه جمله"),
    COMPLETE_SENTENCE("تکمیل جمله"),
    VOCABULARY_RECOGNITION("تشخیص تصویر واژه"),
    TRUE_FALSE("درست یا نادرست"),
}

enum class LessonStatus {
    COMPLETED,
    CURRENT,
    AVAILABLE,
    LOCKED,
}

enum class LeagueTier(
    val persianTitle: String,
    val minXp: Int,
    val badgeColorHex: Long,
) {
    NEST("آشیانه سبز", 0, 0xFF00D9A5),
    SPARK("پرواز نوپا", 150, 0xFFB7FF00),
    BREEZE("نسیم آبی", 450, 0xFF38BDF8),
    HORIZON("افق بنفش", 900, 0xFFA855F7),
    CROWN("تاج دانایی", 1600, 0xFFFFB020),
    MASTER("استاد آسمان", 2600, 0xFFB7FF00);

    companion object {
        fun forXp(xp: Int): LeagueTier = entries.lastOrNull { xp >= it.minXp } ?: NEST
        fun nextAfter(tier: LeagueTier): LeagueTier? {
            val idx = entries.indexOf(tier)
            return if (idx in 0 until entries.lastIndex) entries[idx + 1] else null
        }
    }
}

data class VocabEntry(
    val english: String,
    val persian: String,
    val glyphKey: String = "spark",
    val hint: String = "",
    val exampleEn: String = "",
    val exampleFa: String = "",
)

data class SentenceEntry(
    val english: String,
    val persian: String,
    val blankWord: String = "",
    val explanation: String = "",
)

data class UnitSeed(
    val unitNumber: Int,
    val titleFa: String,
    val subtitleFa: String,
    val levelLabelFa: String,
    val iconKey: String,
    val lessonTitles: List<String>,
    val vocab: List<VocabEntry>,
    val sentences: List<SentenceEntry>,
    val trueFalsePairs: List<Triple<String, Boolean, String>>, // statement, isTrue, explanation
)

data class MatchPair(
    val id: String,
    val english: String,
    val persian: String,
)

data class ExerciseItem(
    val id: String,
    val lessonId: Int,
    val unitNumber: Int,
    val type: ExerciseType,
    val promptFa: String,
    val subtitleEn: String? = null,
    val audioTextEn: String? = null,
    val glyphKey: String? = null,
    val options: List<String> = emptyList(),
    val correctOption: String = "",
    val matchPairs: List<MatchPair> = emptyList(),
    val wordBank: List<String> = emptyList(),
    val expectedWordOrder: List<String> = emptyList(),
    val statementIsTrue: Boolean = true,
    val explanationFa: String = "",
)

data class LessonDefinition(
    val id: Int, // 1..120
    val unitNumber: Int, // 1..12
    val orderInUnit: Int, // 1..10
    val titleFa: String,
    val descriptionFa: String,
    val xpReward: Int,
    val estimatedMinutes: Int,
    val exercises: List<ExerciseItem>,
)

data class UnitDefinition(
    val unitNumber: Int,
    val titleFa: String,
    val subtitleFa: String,
    val levelLabelFa: String,
    val iconKey: String,
    val lessons: List<LessonDefinition>,
)

data class AchievementDefinition(
    val id: String,
    val titleFa: String,
    val descriptionFa: String,
    val iconKey: String,
    val conditionLabelFa: String,
    val xpBonus: Int,
)

data class WeeklyChallengeDefinition(
    val id: String,
    val titleFa: String,
    val descriptionFa: String,
    val target: Int,
    val rewardXp: Int,
    val metric: ChallengeMetric,
)

enum class ChallengeMetric {
    LESSONS_COMPLETED,
    CORRECT_ANSWERS,
    DAILY_XP,
    STREAK_DAYS,
}

enum class PracticeMode(
    val routeKey: String,
    val titleFa: String,
    val subtitleFa: String,
    val estimatedMinutes: Int,
) {
    QUICK_REVIEW("quick", "مرور سریع ۵ دقیقه‌ای", "ترکیبی از واژه‌ها، ترجمه و شنیداری", 5),
    LISTENING("listening", "تمرین شنیداری", "گوش بده و معنی دقیق را تشخیص بده", 4),
    VOCABULARY("vocab", "تشخیص واژه‌ها", "تقویت دایره لغات با تصویر و انتخاب", 4),
    SENTENCES("sentences", "جمله‌سازی و ترجمه", "چیدن کلمات و ساخت جملات روان انگلیسی", 5),
    MATCHING("matching", "تطبیق سریع کلمات", "جفت‌کردن پرسرعت واژه‌های انگلیسی و فارسی", 3),
}