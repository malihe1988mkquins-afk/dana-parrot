package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DanaMood
import com.example.ui.components.DanaMascot
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.NeonLime
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.MainUiState
import com.example.util.PersianFormat

@Composable
fun SettingsScreen(
    uiState: MainUiState,
    onBack: () -> Unit,
    onSoundToggle: (Boolean) -> Unit,
    onMusicToggle: (Boolean) -> Unit,
    onVibrationToggle: (Boolean) -> Unit,
    onDarkModeToggle: (Boolean) -> Unit,
    onDailyGoalSelect: (Int) -> Unit,
    onTextSizeSelect: (Float) -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    var showResetDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    val prefs = uiState.preferences

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        // Header
        Surface(color = DeepBlack, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "بازگشت",
                        tint = PureWhite,
                    )
                }
                Text(
                    text = "تنظیمات",
                    color = PureWhite,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Audio & Feel
            item {
                SectionTitle("صدا و تجربه کاربری")
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        SettingSwitchRow(
                            icon = Icons.Rounded.VolumeUp,
                            title = "افکت‌های صوتی",
                            subtitle = "صدای پاسخ درست، نادرست و جشن پایان درس",
                            checked = prefs.soundEnabled,
                            onCheckedChange = onSoundToggle,
                            testTag = "switch_sound",
                        )
                        SettingSwitchRow(
                            icon = Icons.Rounded.MusicNote,
                            title = "موسیقی پس‌زمینه",
                            subtitle = "آهنگ ملایم هنگام تمرین",
                            checked = prefs.musicEnabled,
                            onCheckedChange = onMusicToggle,
                            testTag = "switch_music",
                        )
                        SettingSwitchRow(
                            icon = Icons.Rounded.Vibration,
                            title = "لرزش (ویبره)",
                            subtitle = "بازخورد لمسی هنگام تعامل و پاسخ‌ها",
                            checked = prefs.vibrationEnabled,
                            onCheckedChange = onVibrationToggle,
                            testTag = "switch_vibration",
                        )
                        SettingSwitchRow(
                            icon = Icons.Rounded.DarkMode,
                            title = "حالت تیره نئون",
                            subtitle = "پس‌زمینه مشکی عمیق با درخشش سبز نئون",
                            checked = prefs.darkModeEnabled,
                            onCheckedChange = onDarkModeToggle,
                            testTag = "switch_dark_mode",
                        )
                    }
                }
            }

            // Daily Goal
            item {
                SectionTitle("هدف روزانه")
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Timer, null, tint = EmeraldAccent, modifier = Modifier.size(20.dp))
                            Text(
                                text = "مدت تمرین روزانه را انتخاب کن",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(5, 10, 15, 20).forEach { minutes ->
                                val selected = prefs.dailyGoalMinutes == minutes
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) NeonLime else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onDailyGoalSelect(minutes) }
                                        .testTag("goal_${minutes}_button"),
                                ) {
                                    Text(
                                        text = "${PersianFormat.number(minutes)} د",
                                        color = if (selected) DeepBlack else MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Text Size
            item {
                SectionTitle("اندازه متن")
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.TextFields, null, tint = ElectricPurple, modifier = Modifier.size(20.dp))
                            Text(
                                text = "راحتی خواندن نوشته‌ها",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(0.92f to "کوچک", 1.0f to "متوسط", 1.12f to "بزرگ").forEach { (scale, label) ->
                                val selected = kotlin.math.abs(prefs.textSizeScale - scale) < 0.03f
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) DeepBlack else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onTextSizeSelect(scale) },
                                ) {
                                    Text(
                                        text = label,
                                        color = if (selected) NeonLime else MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Progress summary + About + Reset
            item {
                SectionTitle("پیشرفت و برنامه")
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("پیشرفت یادگیری", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                "${PersianFormat.number(uiState.completedLessonsCount)} از ${PersianFormat.number(uiState.totalLessonsCount)} درس",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldAccent,
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showAboutDialog = true }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Rounded.Info, null, tint = ElectricPurple)
                            Text("درباره طوطی سبز دانا", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("نسخه برنامه", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("۱.۰.۰", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            // Full Reset Button
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CoralSoft.copy(alpha = 0.12f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { showResetDialog = true }
                        .testTag("settings_reset_button"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Rounded.DeleteForever, "بازنشانی", tint = CoralSoft, modifier = Modifier.size(26.dp))
                        Column {
                            Text(
                                text = "بازنشانی کامل پیشرفت",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CoralSoft,
                            )
                            Text(
                                text = "پاک کردن تمام درس‌ها، دانه دانایی و مدال‌ها",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("بازنشانی کامل پیشرفت؟", fontWeight = FontWeight.Bold) },
            text = {
                Text("تمام درس‌های کامل‌شده، دانه دانایی، روزهای پرواز و مدال‌های تو پاک می‌شوند و معرفی اولیه دوباره نمایش داده می‌شود. آیا مطمئنی؟")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = CoralSoft),
                    modifier = Modifier.testTag("confirm_reset_button"),
                ) {
                    Text("بله، بازنشانی کن", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("انصراف")
                }
            },
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            icon = { DanaMascot(mood = DanaMood.HAPPY, size = 72.dp) },
            title = { Text("طوطی سبز دانا (DANA PARROT)", fontWeight = FontWeight.Bold) },
            text = {
                Text("با دانا، زبان تازه‌ای یاد بگیر!\nاپلیکیشن یادگیری تعاملی و کاملاً آفلاین زبان انگلیسی برای فارسی‌زبانان با ۱۲ واحد، ۱۲۰ درس، ۶۰۰ تمرین واقعی و بدون نیاز به ثبت‌نام.")
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("بسیار عالی", fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 8.dp, start = 4.dp),
    )
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = DeepBlack,
                checkedTrackColor = NeonLime,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}