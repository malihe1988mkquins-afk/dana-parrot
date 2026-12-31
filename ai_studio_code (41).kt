package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.AchievementsCatalog
import com.example.data.model.ChallengeMetric
import com.example.data.model.DanaMood
import com.example.ui.components.DanaMascot
import com.example.ui.components.iconForKey
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.LockedGray
import com.example.ui.theme.NeonLime
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.MainUiState
import com.example.util.PersianFormat

@Composable
fun RewardsScreen(
    uiState: MainUiState,
    modifier: Modifier = Modifier,
) {
    val league = uiState.leagueTier
    val nextLeague = uiState.nextLeagueTier
    val leagueProgress = if (nextLeague == null) 1f else {
        val range = (nextLeague.minXp - league.minXp).coerceAtLeast(1)
        ((uiState.stats.totalXp - league.minXp).toFloat() / range.toFloat()).coerceIn(0f, 1f)
    }

    val weeklyLessonsDone = uiState.recentActivity.take(7).sumOf { it.lessonsCompleted }
    val weeklyCorrect = uiState.recentActivity.take(7).sumOf { it.correctAnswers }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // League Card
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = DeepBlack,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "لیگ پرواز",
                                color = NeonLime,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = league.persianTitle,
                                color = PureWhite,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${PersianFormat.number(uiState.stats.totalXp)} دانه دانایی کسب شده",
                                color = PureWhite.copy(alpha = 0.78f),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        DanaMascot(mood = DanaMood.CELEBRATING, size = 84.dp)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { leagueProgress },
                        color = NeonLime,
                        trackColor = CharcoalElevated,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp)
                            .clip(RoundedCornerShape(50)),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (nextLeague != null) {
                            "${PersianFormat.number((nextLeague.minXp - uiState.stats.totalXp).coerceAtLeast(0))} دانه تا لیگ ${nextLeague.persianTitle}"
                        } else {
                            "به بالاترین لیگ پرواز رسیدی!"
                        },
                        color = PureWhite.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }

        // Weekly Challenges
        item {
            Text(
                text = "چالش‌های هفتگی",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        items(AchievementsCatalog.weeklyChallenges.size) { idx ->
            val ch = AchievementsCatalog.weeklyChallenges[idx]
            val currentVal = when (ch.metric) {
                ChallengeMetric.LESSONS_COMPLETED -> weeklyLessonsDone
                ChallengeMetric.CORRECT_ANSWERS -> weeklyCorrect
                ChallengeMetric.DAILY_XP -> uiState.todayActivity.xpEarned
                ChallengeMetric.STREAK_DAYS -> uiState.stats.streakDays
            }
            val done = currentVal >= ch.target
            val frac = (currentVal.toFloat() / ch.target.toFloat()).coerceIn(0f, 1f)

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ch.titleFa,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = ch.descriptionFa,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (done) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "تکمیل‌شده",
                                tint = EmeraldAccent,
                                modifier = Modifier.size(26.dp),
                            )
                        } else {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ElectricPurple.copy(alpha = 0.14f),
                            ) {
                                Text(
                                    text = "+${PersianFormat.number(ch.rewardXp)}",
                                    color = ElectricPurple,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { frac },
                        color = if (done) EmeraldAccent else NeonLime,
                        trackColor = MaterialTheme.colorScheme.outline,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${PersianFormat.number(currentVal.coerceAtMost(ch.target))} از ${PersianFormat.number(ch.target)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Achievements Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "مدال‌های دانایی",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "${PersianFormat.number(uiState.unlockedAchievementIds.size)} از ${PersianFormat.number(AchievementsCatalog.allAchievements.size)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldAccent,
                )
            }
        }

        val chunked = AchievementsCatalog.allAchievements.chunked(2)
        items(chunked.size) { rowIdx ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                chunked[rowIdx].forEach { ach ->
                    val unlocked = ach.id in uiState.unlockedAchievementIds
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (unlocked) DeepBlack else MaterialTheme.colorScheme.surface,
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(if (unlocked) NeonLime else LockedGray.copy(alpha = 0.5f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (unlocked) iconForKey(ach.iconKey) else Icons.Rounded.Lock,
                                    contentDescription = ach.titleFa,
                                    tint = if (unlocked) DeepBlack else PureWhite,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = ach.titleFa,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (unlocked) PureWhite else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = ach.conditionLabelFa,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) NeonLime else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                            )
                            if (unlocked) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = EmeraldAccent,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
                if (chunked[rowIdx].size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}