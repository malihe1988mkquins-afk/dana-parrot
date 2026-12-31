package com.example.data.curriculum

import com.example.data.model.ExerciseItem
import com.example.data.model.ExerciseType
import com.example.data.model.LessonDefinition
import com.example.data.model.MatchPair
import com.example.data.model.PracticeMode
import com.example.data.model.UnitDefinition
import com.example.data.model.UnitSeed
import com.example.data.model.VocabEntry

object CurriculumBuilder {
    val units: List<UnitDefinition> by lazy {
        val allSeeds = Units1To4Data.units + Units5To8Data.units + Units9To12Data.units
        allSeeds.map { buildUnit(it) }
    }

    val allLessons: List<LessonDefinition> by lazy {
        units.flatMap { it.lessons }
    }

    fun getLesson(lessonId: Int): LessonDefinition? = allLessons.firstOrNull { it.id == lessonId }

    fun getUnit(unitNumber: Int): UnitDefinition? = units.firstOrNull { it.unitNumber == unitNumber }

    fun buildPracticeDeck(mode: PracticeMode, maxUnlockedLessonId: Int): List<ExerciseItem> {
        val unlockedLessons = allLessons.filter { it.id <= maxUnlockedLessonId.coerceAtLeast(10) }
        val pool = unlockedLessons.flatMap { it.exercises }
        val filtered = when (mode) {
            PracticeMode.QUICK_REVIEW -> pool.shuffledSeeded(maxUnlockedLessonId + 7).take(6)
            PracticeMode.LISTENING -> pool.filter { it.type == ExerciseType.LISTENING }.ifEmpty { pool }
            PracticeMode.VOCABULARY -> pool.filter {
                it.type == ExerciseType.VOCABULARY_RECOGNITION || it.type == ExerciseType.MULTIPLE_CHOICE
            }.ifEmpty { pool }
            PracticeMode.SENTENCES -> pool.filter {
                it.type == ExerciseType.SENTENCE_CONSTRUCTION ||
                    it.type == ExerciseType.TRANSLATION ||
                    it.type == ExerciseType.COMPLETE_SENTENCE
            }.ifEmpty { pool }
            PracticeMode.MATCHING -> pool.filter { it.type == ExerciseType.WORD_MATCHING }.ifEmpty { pool }
        }
        return filtered.shuffledSeeded(System.currentTimeMillis().toInt()).take(
            if (mode == PracticeMode.MATCHING) 4 else 6
        )
    }

    private fun buildUnit(seed: UnitSeed): UnitDefinition {
        val baseLessonId = (seed.unitNumber - 1) * 10 + 1
        val lessons = seed.lessonTitles.mapIndexed { idx, title ->
            val order = idx + 1
            val lessonId = baseLessonId + idx
            val exercises = buildLessonExercises(seed, lessonId, order)
            LessonDefinition(
                id = lessonId,
                unitNumber = seed.unitNumber,
                orderInUnit = order,
                titleFa = title,
                descriptionFa = "واحد ${seed.unitNumber} • ${seed.titleFa}",
                xpReward = when {
                    order == 10 -> 35
                    order >= 7 -> 25
                    else -> 20
                },
                estimatedMinutes = if (order == 10) 6 else 4,
                exercises = exercises,
            )
        }
        return UnitDefinition(
            unitNumber = seed.unitNumber,
            titleFa = seed.titleFa,
            subtitleFa = seed.subtitleFa,
            levelLabelFa = seed.levelLabelFa,
            iconKey = seed.iconKey,
            lessons = lessons,
        )
    }

    private fun buildLessonExercises(
        seed: UnitSeed,
        lessonId: Int,
        orderInUnit: Int,
    ): List<ExerciseItem> {
        val vocab = seed.vocab
        val sentences = seed.sentences
        val tf = seed.trueFalsePairs
        val vIdx = ((orderInUnit - 1) * 2) % vocab.size
        val primaryVocab = vocab[vIdx]
        val secondVocab = vocab[(vIdx + 1) % vocab.size]
        val thirdVocab = vocab[(vIdx + 2) % vocab.size]
        val fourthVocab = vocab[(vIdx + 3) % vocab.size]
        val sentence = sentences[(orderInUnit - 1) % sentences.size]
        val tfItem = tf[(orderInUnit - 1) % tf.size]

        val typePattern = when (orderInUnit % 4) {
            1 -> listOf(
                ExerciseType.MULTIPLE_CHOICE,
                ExerciseType.VOCABULARY_RECOGNITION,
                ExerciseType.WORD_MATCHING,
                ExerciseType.LISTENING,
                ExerciseType.SENTENCE_CONSTRUCTION,
            )
            2 -> listOf(
                ExerciseType.TRANSLATION,
                ExerciseType.COMPLETE_SENTENCE,
                ExerciseType.TRUE_FALSE,
                ExerciseType.WORD_MATCHING,
                ExerciseType.LISTENING,
            )
            3 -> listOf(
                ExerciseType.VOCABULARY_RECOGNITION,
                ExerciseType.SENTENCE_CONSTRUCTION,
                ExerciseType.MULTIPLE_CHOICE,
                ExerciseType.TRUE_FALSE,
                ExerciseType.TRANSLATION,
            )
            else -> listOf(
                ExerciseType.LISTENING,
                ExerciseType.COMPLETE_SENTENCE,
                ExerciseType.WORD_MATCHING,
                ExerciseType.MULTIPLE_CHOICE,
                ExerciseType.SENTENCE_CONSTRUCTION,
            )
        }

        return typePattern.mapIndexed { exIdx, type ->
            val exId = "u${seed.unitNumber}_l${orderInUnit}_e${exIdx + 1}"
            when (type) {
                ExerciseType.MULTIPLE_CHOICE -> {
                    val target = if (exIdx % 2 == 0) primaryVocab else secondVocab
                    val distractors = vocab.filter { it.persian != target.persian }
                        .rotated((vIdx + exIdx + orderInUnit) % vocab.size)
                        .distinctBy { it.persian }
                        .take(3)
                        .map { it.persian }
                    val options = (listOf(target.persian) + distractors).shuffledSeeded(lessonId * 31 + exIdx)
                    ExerciseItem(
                        id = exId,
                        lessonId = lessonId,
                        unitNumber = seed.unitNumber,
                        type = type,
                        promptFa = "معنی کلمه «\u2066${target.english}\u2069» چیست؟",
                        subtitleEn = target.english,
                        audioTextEn = target.english,
                        options = options,
                        correctOption = target.persian,
                        explanationFa = "«\u2066${target.english}\u2069» به معنی «${target.persian}» است.${if (target.hint.isNotBlank()) " (${target.hint})" else ""}",
                    )
                }

                ExerciseType.VOCABULARY_RECOGNITION -> {
                    val target = thirdVocab
                    val distractors = vocab.filter { it.english != target.english }
                        .rotated((vIdx + 5) % vocab.size)
                        .distinctBy { it.english }
                        .take(3)
                        .map { it.english }
                    val options = (listOf(target.english) + distractors).shuffledSeeded(lessonId * 17 + exIdx)
                    ExerciseItem(
                        id = exId,
                        lessonId = lessonId,
                        unitNumber = seed.unitNumber,
                        type = type,
                        promptFa = "کدام واژه انگلیسی معادل «${target.persian}» است؟",
                        glyphKey = target.glyphKey,
                        audioTextEn = target.english,
                        options = options,
                        correctOption = target.english,
                        explanationFa = "معادل دقیق «${target.persian}» واژه «\u2066${target.english}\u2069» است.",
                    )
                }

                ExerciseType.WORD_MATCHING -> {
                    val group = listOf(primaryVocab, secondVocab, thirdVocab, fourthVocab)
                        .distinctBy { it.english }
                    val pairs = group.mapIndexed { pIdx, v ->
                        MatchPair(
                            id = "${exId}_p$pIdx",
                            english = v.english,
                            persian = v.persian,
                        )
                    }
                    ExerciseItem(
                        id = exId,
                        lessonId = lessonId,
                        unitNumber = seed.unitNumber,
                        type = type,
                        promptFa = "هر واژه انگلیسی را با معنی فارسی آن جفت کن",
                        matchPairs = pairs,
                        explanationFa = "آفرین! هر چهار جفت واژه را دقیق به هم متصل کردی.",
                    )
                }

                ExerciseType.LISTENING -> {
                    val target: VocabEntry = if (orderInUnit % 2 == 0) secondVocab else primaryVocab
                    val distractors = vocab.filter { it.persian != target.persian }
                        .rotated((vIdx + 7 + exIdx) % vocab.size)
                        .distinctBy { it.persian }
                        .take(3)
                        .map { it.persian }
                    val options = (listOf(target.persian) + distractors).shuffledSeeded(lessonId * 43 + exIdx)
                    ExerciseItem(
                        id = exId,
                        lessonId = lessonId,
                        unitNumber = seed.unitNumber,
                        type = type,
                        promptFa = "به صدا گوش بده و معنی درست را انتخاب کن",
                        audioTextEn = target.english,
                        subtitleEn = target.english,
                        options = options,
                        correctOption = target.persian,
                        explanationFa = "تلفظ شنیده‌شده «\u2066${target.english}\u2069» به معنی «${target.persian}» بود.",
                    )
                }

                ExerciseType.SENTENCE_CONSTRUCTION -> {
                    val words = sentence.english.split(" ").filter { it.isNotBlank() }
                    val bank = words.shuffledSeeded(lessonId * 59 + exIdx)
                    ExerciseItem(
                        id = exId,
                        lessonId = lessonId,
                        unitNumber = seed.unitNumber,
                        type = type,
                        promptFa = "کلمات را طوری بچین که ترجمه این جمله ساخته شود:",
                        subtitleEn = sentence.persian,
                        audioTextEn = sentence.english,
                        wordBank = if (bank == words && words.size >= 2) words.reversed() else bank,
                        expectedWordOrder = words,
                        explanationFa = sentence.explanation.ifBlank {
                            "جمله صحیح: \u2066${sentence.english}\u2069"
                        },
                    )
                }

                ExerciseType.TRANSLATION -> {
                    val correctEn = sentence.english
                    val distractors = sentences.filter { it.english != correctEn }
                        .rotated((orderInUnit + exIdx) % sentences.size)
                        .take(3)
                        .map { it.english }
                    val options = (listOf(correctEn) + distractors).shuffledSeeded(lessonId * 23 + exIdx)
                    ExerciseItem(
                        id = exId,
                        lessonId = lessonId,
                        unitNumber = seed.unitNumber,
                        type = type,
                        promptFa = "ترجمه دقیق این جمله چیست؟\n«${sentence.persian}»",
                        audioTextEn = correctEn,
                        options = options,
                        correctOption = correctEn,
                        explanationFa = sentence.explanation.ifBlank {
                            "ترجمه صحیح: \u2066$correctEn\u2069"
                        },
                    )
                }

                ExerciseType.COMPLETE_SENTENCE -> {
                    val words = sentence.english.split(" ").filter { it.isNotBlank() }
                    val missing = sentence.blankWord.takeIf { it.isNotBlank() && words.contains(it) }
                        ?: words.last()
                    val blanked = words.joinToString(" ") { if (it == missing) "_____" else it }
                    val distractorWords = (vocab.map { it.english.lowercase() } +
                        sentences.flatMap { it.english.split(" ") })
                        .map { it.trim() }
                        .filter { it.length >= 2 && !it.equals(missing, ignoreCase = true) }
                        .distinct()
                        .rotated((lessonId * 3 + exIdx) % 10)
                        .take(3)
                    val options = (listOf(missing) + distractorWords).shuffledSeeded(lessonId * 71 + exIdx)
                    ExerciseItem(
                        id = exId,
                        lessonId = lessonId,
                        unitNumber = seed.unitNumber,
                        type = type,
                        promptFa = "جای خالی را با واژه درست کامل کن:",
                        subtitleEn = "$blanked\n(${sentence.persian})",
                        audioTextEn = sentence.english,
                        options = options,
                        correctOption = missing,
                        explanationFa = "جمله کامل: \u2066${sentence.english}\u2069 — ${sentence.explanation}",
                    )
                }

                ExerciseType.TRUE_FALSE -> {
                    ExerciseItem(
                        id = exId,
                        lessonId = lessonId,
                        unitNumber = seed.unitNumber,
                        type = type,
                        promptFa = tfItem.first,
                        options = listOf("درست", "نادرست"),
                        correctOption = if (tfItem.second) "درست" else "نادرست",
                        statementIsTrue = tfItem.second,
                        explanationFa = tfItem.third,
                    )
                }
            }
        }
    }

    private fun <T> List<T>.rotated(shift: Int): List<T> {
        if (isEmpty()) return this
        val offset = ((shift % size) + size) % size
        return drop(offset) + take(offset)
    }

    private fun <T> List<T>.shuffledSeeded(seed: Int): List<T> {
        return shuffled(kotlin.random.Random(seed))
    }
}