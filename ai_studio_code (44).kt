package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.CurriculumBuilder
import com.example.data.model.DanaMood
import com.example.data.model.LessonStatus
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.DanaMascot
import com.example.ui.components.DanaPrimaryButton
import com.example.ui.components.StatBadgePill
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.LockedGray
import com.example.ui.theme.NeonLime
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarmAmber
import com.example.ui.viewmodel.MainUiState
import com.example.util.PersianFormat

@Composable
fun HomeScreen(
    uiState: MainUiState,
    onContinueLesson: (Int) -> Unit,
    onOpenPath: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenRewards: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeLesson = CurriculumBuilder.getLesson(uiState.stats.currentLessonId)
        ?: CurriculumBuilder.getLesson(1)!!
    val activeUnit = CurriculumBuilder.getUnit(uiState.currentUnitNumber)
        ?: CurriculumBuilder.getUnit(1)!!
    val unitCompleted = uiState.completedInUnit(activeUnit.unitNumber)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Brand Header + Settings
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "طوطی سبز دانا",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "انگلیسی از فارسی • ${uiState.currentLevelLabelFa}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("home_settings_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "تنظیمات",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }

        // Quick Gamification Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatBadgePill(
                    icon = Icons.Rounded.Star,
                    value = "${PersianFormat.number(uiState.stats.totalXp)}",
                    iconTint = WarmAmber,
                    containerColor = DeepBlack,
                    contentColor = NeonLime,
                    modifier = Modifier.weight(1f),
                )
                StatBadgePill(
                    icon = Icons.Rounded.LocalFireDepartment,
                    value = "${PersianFormat.number(uiState.stats.streakDays)} روز",
                    iconTint = Color(0xFFFF7A2F),
                    modifier = Modifier.weight(1f),
                )
                StatBadgePill(
                    icon = Icons.Rounded.Bolt,
                    value = "${PersianFormat.number(uiState.stats.energy)}/${PersianFormat.number(uiState.stats.maxEnergy)}",
                    iconTint = ElectricPurple,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Hero Greeting & Continue Learning Card
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = DeepBlack,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(NeonLime.copy(alpha = 0.14f), Color.Transparent),
                                radius = 560f,
                            )
                        )
                        .padding(20.dp),
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = CharcoalElevated,
                                    modifier = Modifier.clickable { onOpenRewards() },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.EmojiEvents,
                                            contentDescription = null,
                                            tint = NeonLime,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = "لیگ ${uiState.leagueTier.persianTitle}",
                                            color = NeonLime,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "سلام! آماده‌ای امروز پرواز تازه‌ای داشته باشی؟",
                                    color = PureWhite,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 26.sp,
                                )
                            }
                            DanaMascot(
                                mood = if (uiState.dailyGoalProgressFraction >= 1f) DanaMood.CELEBRATING else DanaMood.HAPPY,
                                size = 96.dp,
                                circular = true,
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = CharcoalSurface,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "واحد ${PersianFormat.number(activeUnit.unitNumber)}: ${activeUnit.titleFa}",
                                        color = PureWhite.copy(alpha = 0.8f),
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    Text(
                                        text = "درس ${PersianFormat.number(activeLesson.orderInUnit)} از ۱۰",
                                        color = NeonLime,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = activeLesson.titleFa,
                                    color = PureWhite,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { unitCompleted / 10f },
                                    color = NeonLime,
                                    trackColor = CharcoalElevated,
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50)),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        DanaPrimaryButton(
                            text = if (uiState.completedLessonsCount == 0) "شروع اولین درس" else "ادامه یادگیری",
                            trailingIcon = Icons.Rounded.PlayArrow,
                            testTag = "home_continue_button",
                            onClick = { onContinueLesson(activeLesson.id) },
                        )
                    }
                }
            }
        }

        // Daily Goal Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    CircularProgressRing(
                        progress = uiState.dailyGoalProgressFraction,
                        size = 86.dp,
                        strokeWidth = 9.dp,
                        trackColor = MaterialTheme.colorScheme.outline,
                        progressColor = if (uiState.dailyGoalProgressFraction >= 1f) EmeraldAccent else NeonLime,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = PersianFormat.percent(uiState.dailyGoalProgressFraction),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "امروز",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "هدف روزانه",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${PersianFormat.number(uiState.todayActivity.minutesPracticed)} از ${PersianFormat.number(uiState.preferences.dailyGoalMinutes)} دقیقه تمرین شده",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "دانه امروز: ${PersianFormat.number(uiState.todayActivity.xpEarned)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = ElectricPurple,
                            )
                            Text(
                                text = "کل: ${PersianFormat.number(uiState.completedLessonsCount)}/${PersianFormat.number(uiState.totalLessonsCount)} درس",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldAccent,
                            )
                        }
                    }
                }
            }
        }

        // Main Learning Path Preview Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "مسیر یادگیری تو",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenPath() }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("home_open_path_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "مشاهده ۱۲۰ درس",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = ElectricPurple,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = ElectricPurple,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        // Preview of next 5 lessons in active unit
        val previewLessons = activeUnit.lessons.take(5)
        items(previewLessons.size) { idx ->
            val lesson = previewLessons[idx]
            val status = uiState.statusOfLesson(lesson.id)
            val isUnlocked = status != LessonStatus.LOCKED
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (status == LessonStatus.CURRENT) DeepBlack else MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = isUnlocked) { onContinueLesson(lesson.id) }
                    .testTag("home_lesson_preview_${lesson.id}"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                when (status) {
                                    LessonStatus.COMPLETED -> EmeraldAccent
                                    LessonStatus.CURRENT -> NeonLime
                                    LessonStatus.AVAILABLE -> NeonLime.copy(alpha = 0.25f)
                                    LessonStatus.LOCKED -> LockedGray
                                }
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        when (status) {
                            LessonStatus.COMPLETED -> Icon(Icons.Rounded.CheckCircle, "کامل‌شده", tint = DeepBlack, modifier = Modifier.size(24.dp))
                            LessonStatus.CURRENT -> Icon(Icons.Rounded.PlayArrow, "درس فعلی", tint = DeepBlack, modifier = Modifier.size(26.dp))
                            LessonStatus.LOCKED -> Icon(Icons.Rounded.Lock, "قفل‌شده", tint = PureWhite, modifier = Modifier.size(20.dp))
                            LessonStatus.AVAILABLE -> Text(
                                text = PersianFormat.number(lesson.orderInUnit),
                                color = DeepBlack,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lesson.titleFa,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (status == LessonStatus.CURRENT) PureWhite else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "۵ تمرین • +${PersianFormat.number(lesson.xpReward)} دانه دانایی",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (status == LessonStatus.CURRENT) PureWhite.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (status == LessonStatus.CURRENT) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = NeonLime,
                        ) {
                            Text(
                                text = "شروع",
                                color = DeepBlack,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}