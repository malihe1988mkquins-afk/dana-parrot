package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DanaMood
import com.example.data.model.ExerciseItem
import com.example.data.model.ExerciseType
import com.example.ui.components.DanaConfettiBurst
import com.example.ui.components.DanaMascot
import com.example.ui.components.DanaPrimaryButton
import com.example.ui.components.VocabGlyphBadge
import com.example.ui.components.iconForKey
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.CoralSoftBg
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.NeonLime
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftGray
import com.example.ui.theme.WarmAmber
import com.example.ui.viewmodel.AnswerFeedback
import com.example.ui.viewmodel.LessonUiState
import com.example.ui.viewmodel.LessonViewModel
import com.example.util.PersianFormat

@Composable
fun LessonScreen(
    viewModel: LessonViewModel,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onExit: () -> Unit,
    onNextLesson: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showExitConfirm by remember { mutableStateOf(false) }

    BackHandler {
        if (state.isCompleted) onExit() else showExitConfirm = true
    }

    if (state.isCompleted) {
        LessonCompletedScreen(
            state = state,
            onBackToPath = onExit,
            onNextLesson = { onNextLesson(state.lessonId + 1) },
            modifier = modifier,
        )
        return
    }

    val exercise = state.currentExercise
    val animatedProgress by animateFloatAsState(
        targetValue = state.progressFraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "lesson_progress",
    )

    // Auto-speak audio exercises once when entering the question
    LaunchedEffect(exercise?.id) {
        if (exercise?.type == ExerciseType.LISTENING) {
            viewModel.speakCurrent(slow = false)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar: Back, Progress Bar, Question Counter, Sound Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(
                    onClick = { showExitConfirm = true },
                    modifier = Modifier.testTag("lesson_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "خروج از درس",
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = NeonLime,
                    trackColor = MaterialTheme.colorScheme.outline,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                )

                Text(
                    text = "${PersianFormat.number(state.currentIndex + 1)}/${PersianFormat.number(state.exercises.size)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier.testTag("lesson_sound_toggle"),
                ) {
                    Icon(
                        imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.Rounded.Close,
                        contentDescription = "کنترل صدا",
                        tint = if (soundEnabled) ElectricPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Exercise Content Area
            if (exercise != null) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Type chip + Mascot Reaction
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DanaMascot(
                            mood = when (state.feedback) {
                                AnswerFeedback.CORRECT -> DanaMood.CELEBRATING
                                AnswerFeedback.INCORRECT -> DanaMood.ENCOURAGING
                                AnswerFeedback.NONE -> when (exercise.type) {
                                    ExerciseType.LISTENING -> DanaMood.EXPLAINING
                                    ExerciseType.WORD_MATCHING -> DanaMood.EXCITED
                                    else -> DanaMood.THINKING
                                }
                            },
                            size = 68.dp,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = DeepBlack,
                            ) {
                                Text(
                                    text = exercise.type.persianLabel,
                                    color = NeonLime,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = exercise.promptFa,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                lineHeight = 26.sp,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Exercise-specific interactive body
                    when (exercise.type) {
                        ExerciseType.MULTIPLE_CHOICE,
                        ExerciseType.TRANSLATION,
                        ExerciseType.COMPLETE_SENTENCE,
                        -> MultipleChoiceBody(
                            exercise = exercise,
                            selectedOption = state.selectedOption,
                            feedback = state.feedback,
                            onSelect = viewModel::selectOption,
                            onSpeak = { viewModel.speakCurrent(slow = false) },
                        )

                        ExerciseType.VOCABULARY_RECOGNITION -> VocabRecognitionBody(
                            exercise = exercise,
                            selectedOption = state.selectedOption,
                            feedback = state.feedback,
                            onSelect = {
                                viewModel.selectOption(it)
                                viewModel.speakText(it)
                            },
                        )

                        ExerciseType.LISTENING -> ListeningBody(
                            exercise = exercise,
                            selectedOption = state.selectedOption,
                            feedback = state.feedback,
                            onSelect = viewModel::selectOption,
                            onPlayNormal = { viewModel.speakCurrent(slow = false) },
                            onPlaySlow = { viewModel.speakCurrent(slow = true) },
                        )

                        ExerciseType.TRUE_FALSE -> TrueFalseBody(
                            exercise = exercise,
                            selectedOption = state.selectedOption,
                            feedback = state.feedback,
                            onSelect = viewModel::selectOption,
                        )

                        ExerciseType.SENTENCE_CONSTRUCTION -> SentenceConstructionBody(
                            exercise = exercise,
                            constructedWords = state.constructedWords,
                            availableWordIndices = state.availableWordIndices,
                            feedback = state.feedback,
                            onTapWord = viewModel::toggleWordChip,
                            onClear = viewModel::clearConstructedSentence,
                        )

                        ExerciseType.WORD_MATCHING -> WordMatchingBody(
                            exercise = exercise,
                            selectedEnglishId = state.selectedMatchEnglishId,
                            matchedPairIds = state.matchedPairIds,
                            wrongFlashPairId = state.wrongMatchFlashPairId,
                            onSelectEnglish = viewModel::selectMatchEnglish,
                            onSelectPersian = viewModel::selectMatchPersian,
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // Bottom Action & Feedback Area
            AnimatedVisibility(
                visible = state.feedback != AnswerFeedback.NONE,
                enter = slideInVertically { it } + fadeIn(),
            ) {
                val isOk = state.feedback == AnswerFeedback.CORRECT
                Surface(
                    color = if (isOk) EmeraldSoft else CoralSoftBg,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (isOk) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = if (isOk) EmeraldAccent else CoralSoft,
                                modifier = Modifier.size(28.dp),
                            )
                            Text(
                                text = if (isOk) "آفرین! پاسخ درست بود." else "نزدیک بود! پاسخ درست این گزینه است.",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlack,
                            )
                        }
                        if (state.feedbackExplanation.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = state.feedbackExplanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = DeepBlack.copy(alpha = 0.82f),
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        DanaPrimaryButton(
                            text = if (state.currentIndex == state.exercises.lastIndex) "پایان و دریافت جایزه" else "ادامه",
                            containerColor = if (isOk) EmeraldAccent else CoralSoft,
                            contentColor = if (isOk) DeepBlack else PureWhite,
                            testTag = "lesson_continue_button",
                            onClick = viewModel::nextOrFinish,
                        )
                    }
                }
            }

            if (state.feedback == AnswerFeedback.NONE) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                        DanaPrimaryButton(
                            text = "بررسی پاسخ",
                            enabled = state.canCheckAnswer,
                            testTag = "lesson_check_button",
                            onClick = viewModel::checkAnswer,
                        )
                    }
                }
            }
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text("خروج از درس؟", fontWeight = FontWeight.Bold) },
            text = { Text("پیشرفت این درس ذخیره نخواهد شد. می‌خواهی خارج شوی؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitConfirm = false
                        onExit()
                    },
                ) { Text("خروج", color = CoralSoft, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text("ادامه درس", fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}

@Composable
private fun MultipleChoiceBody(
    exercise: ExerciseItem,
    selectedOption: String?,
    feedback: AnswerFeedback,
    onSelect: (String) -> Unit,
    onSpeak: () -> Unit,
) {
    if (!exercise.subtitleEn.isNullOrBlank()) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = DeepBlack,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSpeak() },
        ) {
            Row(
                modifier = Modifier.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "پخش تلفظ",
                    tint = NeonLime,
                    modifier = Modifier.size(26.dp),
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = exercise.subtitleEn,
                        color = PureWhite,
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        exercise.options.forEachIndexed { idx, opt ->
            OptionChoiceCard(
                text = opt,
                isEnglish = exercise.type == ExerciseType.TRANSLATION || exercise.type == ExerciseType.COMPLETE_SENTENCE,
                isSelected = selectedOption == opt,
                isCorrectAnswer = opt == exercise.correctOption,
                feedback = feedback,
                testTag = "option_card_$idx",
                onClick = { onSelect(opt) },
            )
        }
    }
}

@Composable
private fun VocabRecognitionBody(
    exercise: ExerciseItem,
    selectedOption: String?,
    feedback: AnswerFeedback,
    onSelect: (String) -> Unit,
) {
    VocabGlyphBadge(
        glyphKey = exercise.glyphKey ?: "star",
        size = 104.dp,
    )
    Spacer(modifier = Modifier.height(22.dp))
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        exercise.options.forEachIndexed { idx, opt ->
            OptionChoiceCard(
                text = opt,
                isEnglish = true,
                isSelected = selectedOption == opt,
                isCorrectAnswer = opt == exercise.correctOption,
                feedback = feedback,
                testTag = "option_card_$idx",
                onClick = { onSelect(opt) },
            )
        }
    }
}

@Composable
private fun ListeningBody(
    exercise: ExerciseItem,
    selectedOption: String?,
    feedback: AnswerFeedback,
    onSelect: (String) -> Unit,
    onPlayNormal: () -> Unit,
    onPlaySlow: () -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = NeonLime,
            modifier = Modifier
                .size(92.dp)
                .clip(CircleShape)
                .clickable { onPlayNormal() }
                .testTag("listen_play_button"),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = "پخش صدا",
                    tint = DeepBlack,
                    modifier = Modifier.size(44.dp),
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = DeepBlack,
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .clickable { onPlaySlow() }
                .testTag("listen_slow_button"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.SlowMotionVideo, null, tint = NeonLime, modifier = Modifier.size(20.dp))
                Text("پخش آرام", color = PureWhite, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
    Spacer(modifier = Modifier.height(22.dp))
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        exercise.options.forEachIndexed { idx, opt ->
            OptionChoiceCard(
                text = opt,
                isEnglish = false,
                isSelected = selectedOption == opt,
                isCorrectAnswer = opt == exercise.correctOption,
                feedback = feedback,
                testTag = "option_card_$idx",
                onClick = { onSelect(opt) },
            )
        }
    }
}

@Composable
private fun TrueFalseBody(
    exercise: ExerciseItem,
    selectedOption: String?,
    feedback: AnswerFeedback,
    onSelect: (String) -> Unit,
) {
    Spacer(modifier = Modifier.height(10.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        listOf("درست", "نادرست").forEachIndexed { idx, label ->
            Box(modifier = Modifier.weight(1f)) {
                OptionChoiceCard(
                    text = label,
                    isEnglish = false,
                    isSelected = selectedOption == label,
                    isCorrectAnswer = label == exercise.correctOption,
                    feedback = feedback,
                    testTag = "option_card_$idx",
                    onClick = { onSelect(label) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SentenceConstructionBody(
    exercise: ExerciseItem,
    constructedWords: List<String>,
    availableWordIndices: Set<Int>,
    feedback: AnswerFeedback,
    onTapWord: (Int) -> Unit,
    onClear: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = DeepBlack,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = exercise.subtitleEn ?: "",
            color = PureWhite,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(16.dp),
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Built English sentence slot (LTR)
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(2.dp, if (constructedWords.isNotEmpty()) NeonLime else MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("جمله تو:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (constructedWords.isNotEmpty() && feedback == AnswerFeedback.NONE) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onClear() }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.Backspace, "پاک کردن", tint = CoralSoft, modifier = Modifier.size(16.dp))
                        Text("پاک کردن", color = CoralSoft, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                if (constructedWords.isEmpty()) {
                    Text(
                        text = "Tap words below...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        fontFamily = PlusJakartaFontFamily,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        constructedWords.forEach { w ->
                            Surface(shape = RoundedCornerShape(14.dp), color = NeonLime) {
                                Text(
                                    text = w,
                                    color = DeepBlack,
                                    fontFamily = PlusJakartaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(18.dp))

    // Word bank chips (LTR)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            exercise.wordBank.forEachIndexed { idx, word ->
                val available = idx in availableWordIndices
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (available) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    border = BorderStroke(1.5.dp, if (available) DeepBlack.copy(alpha = 0.14f) else Color.Transparent),
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = available && feedback == AnswerFeedback.NONE) { onTapWord(idx) }
                        .testTag("word_chip_$idx"),
                ) {
                    Text(
                        text = word,
                        color = if (available) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun WordMatchingBody(
    exercise: ExerciseItem,
    selectedEnglishId: String?,
    matchedPairIds: Set<String>,
    wrongFlashPairId: String?,
    onSelectEnglish: (String) -> Unit,
    onSelectPersian: (String) -> Unit,
) {
    val shuffledPersian = remember(exercise.id) {
        exercise.matchPairs.shuffled(kotlin.random.Random(exercise.id.hashCode()))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Persian column
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            shuffledPersian.forEach { pair ->
                val matched = pair.id in matchedPairIds
                val isWrong = wrongFlashPairId == pair.id
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = when {
                        matched -> EmeraldSoft
                        isWrong -> CoralSoftBg
                        else -> MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        width = 2.dp,
                        color = when {
                            matched -> EmeraldAccent
                            isWrong -> CoralSoft
                            else -> MaterialTheme.colorScheme.outline
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(enabled = !matched) { onSelectPersian(pair.id) }
                        .testTag("match_fa_${pair.id}"),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                        Text(
                            text = pair.persian,
                            color = DeepBlack,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                        )
                    }
                }
            }
        }

        // English column
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            exercise.matchPairs.forEach { pair ->
                val matched = pair.id in matchedPairIds
                val selected = selectedEnglishId == pair.id
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = when {
                        matched -> EmeraldSoft
                        selected -> NeonLime
                        else -> MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        width = 2.dp,
                        color = when {
                            matched -> EmeraldAccent
                            selected -> DeepBlack
                            else -> MaterialTheme.colorScheme.outline
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(enabled = !matched) { onSelectEnglish(pair.id) }
                        .testTag("match_en_${pair.id}"),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = pair.english,
                                color = DeepBlack,
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionChoiceCard(
    text: String,
    isEnglish: Boolean,
    isSelected: Boolean,
    isCorrectAnswer: Boolean,
    feedback: AnswerFeedback,
    testTag: String,
    onClick: () -> Unit,
) {
    val bgColor = when {
        feedback != AnswerFeedback.NONE && isCorrectAnswer -> EmeraldSoft
        feedback == AnswerFeedback.INCORRECT && isSelected -> CoralSoftBg
        isSelected -> NeonLime
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        feedback != AnswerFeedback.NONE && isCorrectAnswer -> EmeraldAccent
        feedback == AnswerFeedback.INCORRECT && isSelected -> CoralSoft
        isSelected -> DeepBlack
        else -> MaterialTheme.colorScheme.outline
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        border = BorderStroke(2.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = feedback == AnswerFeedback.NONE, onClick = onClick)
            .testTag(testTag),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (isEnglish) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = text,
                        fontFamily = PlusJakartaFontFamily,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepBlack,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DeepBlack,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun LessonCompletedScreen(
    state: LessonUiState,
    onBackToPath: () -> Unit,
    onNextLesson: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val total = (state.correctCount + state.incorrectCount).coerceAtLeast(1)
    val accuracy = state.correctCount.toFloat() / total.toFloat()
    val stars = when {
        accuracy >= 0.9f -> 3
        accuracy >= 0.7f -> 2
        else -> 1
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        DanaConfettiBurst(trigger = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            DanaMascot(mood = DanaMood.CELEBRATING, size = 160.dp)
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { idx ->
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = if (idx < stars) WarmAmber else CharcoalElevated,
                        modifier = Modifier.size(38.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = when {
                    state.courseCompleted -> "تبریک! پرواز نهایی کامل شد!"
                    state.unitCompleted -> "فوق‌العاده! یک واحد کامل شد!"
                    else -> "عالی بود! درس کامل شد"
                },
                color = PureWhite,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = state.titleFa,
                color = NeonLime,
                style = MaterialTheme.typography.titleMedium,
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CompletionStatTile("دانه دانایی", "+${PersianFormat.number(state.earnedXp)}", NeonLime, Modifier.weight(1f))
                CompletionStatTile("دقت", PersianFormat.percent(accuracy), EmeraldAccent, Modifier.weight(1f))
                CompletionStatTile("روزهای پرواز", "${PersianFormat.number(state.updatedStreak)}", ElectricPurple, Modifier.weight(1f))
            }

            if (state.newAchievements.isNotEmpty()) {
                Spacer(modifier = Modifier.height(18.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CharcoalElevated,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, null, tint = NeonLime, modifier = Modifier.size(20.dp))
                            Text("مدال جدید باز شد!", color = NeonLime, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        state.newAchievements.take(2).forEach { ach ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(iconForKey(ach.iconKey), null, tint = PureWhite, modifier = Modifier.size(18.dp))
                                Text(ach.titleFa, color = PureWhite, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            if (state.hasNextLesson) {
                DanaPrimaryButton(
                    text = "درس بعدی",
                    testTag = "completed_next_lesson_button",
                    onClick = onNextLesson,
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            DanaPrimaryButton(
                text = "بازگشت به مسیر",
                containerColor = CharcoalElevated,
                contentColor = PureWhite,
                testTag = "completed_back_button",
                onClick = onBackToPath,
            )
        }
    }
}

@Composable
private fun CompletionStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CharcoalElevated,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                color = accent,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                color = PureWhite.copy(alpha = 0.72f),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
            )
        }
    }
}