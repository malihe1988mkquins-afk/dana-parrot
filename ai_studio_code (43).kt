package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.CurriculumBuilder
import com.example.data.model.DanaMood
import com.example.data.model.LessonDefinition
import com.example.data.model.LessonStatus
import com.example.ui.components.DanaMascot
import com.example.ui.components.DanaPrimaryButton
import com.example.ui.components.iconForKey
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.LockedGray
import com.example.ui.theme.NeonLime
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarmAmber
import com.example.ui.viewmodel.MainUiState
import com.example.util.PersianFormat
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningPathScreen(
    uiState: MainUiState,
    onStartLesson: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val units = remember { CurriculumBuilder.units }
    val listState = rememberLazyListState()
    var selectedLesson by remember { mutableStateOf<LessonDefinition?>(null) }

    LaunchedEffect(Unit) {
        val targetUnitIndex = (uiState.currentUnitNumber - 1).coerceIn(0, units.lastIndex)
        if (targetUnitIndex > 0) {
            listState.scrollToItem(targetUnitIndex * 11)
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "node_pulse")
    val activePulse by pulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Header bar
        Surface(
            color = DeepBlack,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "مسیر یادگیری",
                        color = PureWhite,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "${PersianFormat.number(uiState.completedLessonsCount)} از ${PersianFormat.number(uiState.totalLessonsCount)} درس کامل شده",
                        color = NeonLime,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CharcoalElevated,
                ) {
                    Text(
                        text = PersianFormat.percent(uiState.overallProgressFraction),
                        color = NeonLime,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    )
                }
            }
        }

        // Scrollable winding vertical map across all 12 units and 120 lessons
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 14.dp, bottom = 36.dp),
        ) {
            units.forEach { unit ->
                val doneInUnit = uiState.completedInUnit(unit.unitNumber)
                val unitColor = when (unit.unitNumber % 3) {
                    1 -> NeonLime
                    2 -> EmeraldAccent
                    else -> ElectricPurple
                }
                val unitTextColor = if (unit.unitNumber % 3 == 0) PureWhite else DeepBlack

                // Unit Header Banner
                item(key = "unit_header_${unit.unitNumber}") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = DeepBlack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(unitColor),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = iconForKey(unit.iconKey),
                                        contentDescription = unit.titleFa,
                                        tint = unitTextColor,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "واحد ${PersianFormat.number(unit.unitNumber)} • ${unit.levelLabelFa}",
                                        color = unitColor,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = unit.titleFa,
                                        color = PureWhite,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                                Text(
                                    text = "${PersianFormat.number(doneInUnit)}/۱۰",
                                    color = PureWhite,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = unit.subtitleFa,
                                color = PureWhite.copy(alpha = 0.72f),
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { doneInUnit / 10f },
                                color = unitColor,
                                trackColor = CharcoalElevated,
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                            )
                        }
                    }
                }

                // 10 Winding Lesson Nodes
                items(
                    count = unit.lessons.size,
                    key = { idx -> "lesson_node_${unit.lessons[idx].id}" },
                ) { idx ->
                    val lesson = unit.lessons[idx]
                    val status = uiState.statusOfLesson(lesson.id)
                    val stars = uiState.lessonProgress[lesson.id]?.starsEarned ?: 0
                    val xOffsetDp = windingOffset(idx)
                    val nextOffsetDp = if (idx < unit.lessons.lastIndex) windingOffset(idx + 1) else xOffsetDp
                    val showConnector = idx < unit.lessons.lastIndex

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(112.dp),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        // Winding path connector line
                        if (showConnector) {
                            val connectorColor = if (status == LessonStatus.COMPLETED) EmeraldAccent else LockedGray
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(112.dp),
                            ) {
                                val startX = size.width / 2f + xOffsetDp.toPx()
                                val endX = size.width / 2f + nextOffsetDp.toPx()
                                drawLine(
                                    color = connectorColor,
                                    start = Offset(startX, 38.dp.toPx()),
                                    end = Offset(endX, 112.dp.toPx() + 26.dp.toPx()),
                                    strokeWidth = 6.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    pathEffect = if (status == LessonStatus.COMPLETED) null
                                    else PathEffect.dashPathEffect(floatArrayOf(14f, 12f)),
                                )
                            }
                        }

                        // Circular Node + Label
                        Column(
                            modifier = Modifier
                                .offset(x = xOffsetDp, y = 4.dp)
                                .clickable { selectedLesson = lesson }
                                .testTag("path_lesson_node_${lesson.id}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            val nodeBg = when (status) {
                                LessonStatus.COMPLETED -> EmeraldAccent
                                LessonStatus.CURRENT -> NeonLime
                                LessonStatus.AVAILABLE -> NeonLime.copy(alpha = 0.8f)
                                LessonStatus.LOCKED -> LockedGray
                            }
                            val nodeBorder = when (status) {
                                LessonStatus.CURRENT -> DeepBlack
                                LessonStatus.COMPLETED -> DeepBlack.copy(alpha = 0.25f)
                                else -> Color.Transparent
                            }

                            Box(
                                modifier = Modifier
                                    .size(if (status == LessonStatus.CURRENT) 74.dp else 66.dp)
                                    .scale(if (status == LessonStatus.CURRENT) activePulse else 1f)
                                    .clip(CircleShape)
                                    .background(nodeBg)
                                    .border(
                                        width = if (status == LessonStatus.CURRENT) 4.dp else 2.dp,
                                        color = nodeBorder,
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                when (status) {
                                    LessonStatus.COMPLETED -> Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "کامل‌شده",
                                        tint = DeepBlack,
                                        modifier = Modifier.size(32.dp),
                                    )
                                    LessonStatus.CURRENT -> Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "درس فعال",
                                        tint = DeepBlack,
                                        modifier = Modifier.size(34.dp),
                                    )
                                    LessonStatus.LOCKED -> Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "قفل‌شده",
                                        tint = PureWhite,
                                        modifier = Modifier.size(26.dp),
                                    )
                                    LessonStatus.AVAILABLE -> Text(
                                        text = PersianFormat.number(lesson.orderInUnit),
                                        color = DeepBlack,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 20.sp,
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            if (status == LessonStatus.COMPLETED && stars > 0) {
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    repeat(3) { sIdx ->
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = if (sIdx < stars) WarmAmber else LockedGray,
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = "درس ${PersianFormat.number(lesson.orderInUnit)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (status == LessonStatus.LOCKED) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Lesson Preview Bottom Sheet
    val lessonToShow = selectedLesson
    if (lessonToShow != null) {
        val status = uiState.statusOfLesson(lessonToShow.id)
        val isUnlocked = status != LessonStatus.LOCKED
        ModalBottomSheet(
            onDismissRequest = { selectedLesson = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = if (isUnlocked) DeepBlack else MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                DanaMascot(
                    mood = when (status) {
                        LessonStatus.COMPLETED -> DanaMood.CELEBRATING
                        LessonStatus.LOCKED -> DanaMood.SLEEPING
                        else -> DanaMood.EXCITED
                    },
                    size = 92.dp,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = lessonToShow.titleFa,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isUnlocked) PureWhite else MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${lessonToShow.descriptionFa} • ۵ تمرین تعاملی • +${PersianFormat.number(lessonToShow.xpReward)} دانه دانایی",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isUnlocked) PureWhite.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(18.dp))
                if (isUnlocked) {
                    DanaPrimaryButton(
                        text = if (status == LessonStatus.COMPLETED) "مرور دوباره درس" else "شروع درس",
                        trailingIcon = Icons.Rounded.PlayArrow,
                        testTag = "sheet_start_lesson_button",
                        onClick = {
                            selectedLesson = null
                            onStartLesson(lessonToShow.id)
                        },
                    )
                } else {
                    Text(
                        text = "برای باز شدن این درس، ابتدا درس قبلی را کامل کن.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    DanaPrimaryButton(
                        text = "متوجه شدم",
                        containerColor = DeepBlack,
                        contentColor = PureWhite,
                        onClick = { selectedLesson = null },
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}

private fun windingOffset(index: Int): Dp {
    val wave = sin(index * 1.15) * 68.0
    return wave.dp
}