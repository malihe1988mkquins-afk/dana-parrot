package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DanaMood
import com.example.ui.components.DanaMascot
import com.example.ui.components.DanaPrimaryButton
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.NeonLime
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.launch

private data class OnboardingPageData(
    val stepTag: String,
    val title: String,
    val description: String,
    val mood: DanaMood,
    val accent: Color,
    val chipLabel: String,
)

private val onboardingPages = listOf(
    OnboardingPageData(
        stepTag = "۰۱ / ۰۴",
        title = "طوطی سبز دانا",
        description = "سلام! من دانا هستم. قراره با هم زبان جدیدی یاد بگیریم!",
        mood = DanaMood.HAPPY,
        accent = NeonLime,
        chipLabel = "با دانا، زبان تازه‌ای یاد بگیر!",
    ),
    OnboardingPageData(
        stepTag = "۰۲ / ۰۴",
        title = "مسیر هوشمند و مرحله‌به‌مرحله",
        description = "قدم‌به‌قدم جلو برو و هر روز چیز تازه‌ای یاد بگیر.",
        mood = DanaMood.EXPLAINING,
        accent = EmeraldAccent,
        chipLabel = "۱۲ واحد • ۱۲۰ درس • ۶۰۰+ تمرین",
    ),
    OnboardingPageData(
        stepTag = "۰۳ / ۰۴",
        title = "پاداش، لیگ و پیشرفت روزانه",
        description = "تمرین کن، امتیاز بگیر و مسیر پیشرفتت رو بساز.",
        mood = DanaMood.CELEBRATING,
        accent = ElectricPurple,
        chipLabel = "دانه دانایی و مدال‌های افتخار",
    ),
    OnboardingPageData(
        stepTag = "۰۴ / ۰۴",
        title = "آماده پرواز بزرگ هستی؟",
        description = "آماده‌ای؟ پس بزن بریم!",
        mood = DanaMood.EXCITED,
        accent = NeonLime,
        chipLabel = "کاملاً آفلاین • بدون نیاز به ثبت‌نام",
    ),
)

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == onboardingPages.lastIndex

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepBlack, Color(0xFF151922), DeepBlack),
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            // Top bar with brand label and skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CharcoalSurface,
                ) {
                    Text(
                        text = onboardingPages[pagerState.currentPage].stepTag,
                        color = NeonLime,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
                if (!isLastPage) {
                    TextButton(
                        onClick = onFinish,
                        modifier = Modifier.testTag("onboarding_skip_button"),
                    ) {
                        Text(
                            text = "رد کردن",
                            color = PureWhite.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(48.dp))
                }
            }

            // Pager content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) { pageIndex ->
                val page = onboardingPages[pageIndex]
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    // Subtle accent halo behind mascot
                    Box(
                        modifier = Modifier
                            .size(264.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        page.accent.copy(alpha = 0.22f),
                                        Color.Transparent,
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (page.mood == DanaMood.EXPLAINING) Color(0xFFF2F3F5) else DeepBlack,
                            modifier = Modifier.size(218.dp),
                            shadowElevation = 0.dp,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                DanaMascot(
                                    mood = page.mood,
                                    size = 212.dp,
                                    circular = true,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = page.accent.copy(alpha = 0.16f),
                    ) {
                        Text(
                            text = page.chipLabel,
                            color = page.accent,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = page.title,
                        color = PureWhite,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = page.description,
                        color = PureWhite.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyLarge,
                        fontSize = 17.sp,
                        lineHeight = 29.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                }
            }

            // Indicators
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(onboardingPages.size) { idx ->
                    val selected = pagerState.currentPage == idx
                    val width by animateDpAsState(
                        targetValue = if (selected) 34.dp else 9.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "dot_width",
                    )
                    val color by animateColorAsState(
                        targetValue = if (selected) NeonLime else PureWhite.copy(alpha = 0.25f),
                        label = "dot_color",
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(9.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(color),
                    )
                }
            }

            // Bottom Action Button
            DanaPrimaryButton(
                text = if (isLastPage) "شروع یادگیری" else "بعدی",
                trailingIcon = if (isLastPage) Icons.Rounded.RocketLaunch else Icons.AutoMirrored.Rounded.ArrowBack,
                testTag = if (isLastPage) "onboarding_start_button" else "onboarding_next_button",
                onClick = {
                    if (isLastPage) {
                        onFinish()
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}