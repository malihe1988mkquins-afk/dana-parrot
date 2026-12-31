package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.AchievementsCatalog
import com.example.data.model.DanaMood
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.DanaMascot
import com.example.ui.components.iconForKey
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.NeonLime
import com.example.ui.theme.PureWhite
import com.example.ui.theme.WarmAmber
import com.example.ui.viewmodel.MainUiState
import com.example.util.PersianFormat

@Composable
fun ProfileScreen(
    uiState: MainUiState,
    onOpenSettings: () -> Unit,
    onOpenRewards: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val last7Days = remember(uiState.recentActivity) {
        val byDate = uiState.recentActivity.associateBy { it.dateKey }
        (6 downTo 0).map { offset ->
            val key = PersianFormat.todayKey(-offset)
            val label = PersianFormat.shortWeekdayPersian(key)
            val xp = byDate[key]?.xpEarned ?: 0
            label to xp
        }
    }
    val maxXp = (last7Days.maxOfOrNull { it.second } ?: 0).coerceAtLeast(30)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header Profile Banner
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = DeepBlack,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            DanaMascot(mood = DanaMood.HAPPY, size = 76.dp)
                            Column {
                                Text(
                                    text = "همراه دانا",
                                    color = PureWhite,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = "واحد ${PersianFormat.number(uiState.currentUnitNumber)} • ${uiState.currentUnitTitleFa}",
                                    color = NeonLime,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "ذخیره‌سازی کاملاً آفلاین روی دستگاه",
                                    color = PureWhite.copy(alpha = 0.62f),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("profile_settings_button"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(CharcoalElevated),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "تنظیمات",
                                    tint = NeonLime,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Overall progress + accuracy rings
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressRing(
                                progress = uiState.overallProgressFraction,
                                size = 90.dp,
                                strokeWidth = 9.dp,
                                progressColor = NeonLime,
                            ) {
                                Text(
                                    text = PersianFormat.percent(uiState.overallProgressFraction),
                                    color = PureWhite,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "پیشرفت کل مسیر",
                                color = PureWhite.copy(alpha = 0.78f),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressRing(
                                progress = uiState.accuracyPercent,
                                size = 90.dp,
                                strokeWidth = 9.dp,
                                progressColor = EmeraldAccent,
                            ) {
                                Text(
                                    text = PersianFormat.percent(uiState.accuracyPercent),
                                    color = PureWhite,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "دقت پاسخ‌ها",
                                color = PureWhite.copy(alpha = 0.78f),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            }
        }

        // Key Statistics 2x3 Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ProfileStatCard(
                        icon = Icons.Rounded.MenuBook,
                        tint = EmeraldAccent,
                        value = "${PersianFormat.number(uiState.completedLessonsCount)}/${PersianFormat.number(uiState.totalLessonsCount)}",
                        label = "درس کامل‌شده",
                        modifier = Modifier.weight(1f),
                    )
                    ProfileStatCard(
                        icon = Icons.Rounded.Star,
                        tint = WarmAmber,
                        value = PersianFormat.number(uiState.stats.totalXp),
                        label = "دانه دانایی",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ProfileStatCard(
                        icon = Icons.Rounded.LocalFireDepartment,
                        tint = Color(0xFFFF7A2F),
                        value = "${PersianFormat.number(uiState.stats.streakDays)} روز",
                        label = "روزهای پرواز",
                        modifier = Modifier.weight(1f),
                    )
                    ProfileStatCard(
                        icon = Icons.Rounded.CheckCircle,
                        tint = EmeraldAccent,
                        value = PersianFormat.number(uiState.stats.totalCorrectAnswers),
                        label = "پاسخ درست",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ProfileStatCard(
                        icon = Icons.Rounded.Schedule,
                        tint = ElectricPurple,
                        value = PersianFormat.number(uiState.stats.totalSessions),
                        label = "جلسه تمرین",
                        modifier = Modifier.weight(1f),
                    )
                    ProfileStatCard(
                        icon = Icons.Rounded.EmojiEvents,
                        tint = NeonLime,
                        iconBg = DeepBlack,
                        value = "${PersianFormat.number(uiState.unlockedAchievementIds.size)}/${PersianFormat.number(AchievementsCatalog.allAchievements.size)}",
                        label = "مدال‌های دانایی",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // 7-Day Activity Bar Chart
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "فعالیت ۷ روز گذشته",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "دانه دانایی کسب‌شده در هر روز",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                    ) {
                        val barCount = last7Days.size
                        val slotW = size.width / barCount
                        val barW = slotW * 0.46f
                        last7Days.forEachIndexed { idx, (_, xp) ->
                            val x = idx * slotW + (slotW - barW) / 2f
                            drawRoundRect(
                                color = trackColor,
                                topLeft = Offset(x, 0f),
                                size = Size(barW, size.height),
                                cornerRadius = CornerRadius(18f, 18f),
                            )
                            val frac = (xp.toFloat() / maxXp.toFloat()).coerceIn(0f, 1f)
                            val h = if (xp > 0) (size.height * frac).coerceAtLeast(18f) else 0f
                            if (h > 0f) {
                                drawRoundRect(
                                    color = if (idx == last7Days.lastIndex) NeonLime else EmeraldAccent,
                                    topLeft = Offset(x, size.height - h),
                                    size = Size(barW, h),
                                    cornerRadius = CornerRadius(18f, 18f),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                    ) {
                        last7Days.forEach { (label, _) ->
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Unlocked Badges Preview
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenRewards() },
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "آخرین مدال‌ها",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "مشاهده همه",
                            tint = ElectricPurple,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    val unlockedList = AchievementsCatalog.allAchievements
                        .filter { it.id in uiState.unlockedAchievementIds }
                        .take(4)
                    if (unlockedList.isEmpty()) {
                        Text(
                            text = "اولین درست را کامل کن تا نخستین مدال افتخارت باز شود!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            unlockedList.forEach { ach ->
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(NeonLime),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = iconForKey(ach.iconKey),
                                            contentDescription = ach.titleFa,
                                            tint = DeepBlack,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = ach.titleFa,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatCard(
    icon: ImageVector,
    tint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    iconBg: Color? = null,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg ?: tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}