package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.DanaMood
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.NeonLime
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftGray

@Composable
fun DanaMascot(
    mood: DanaMood,
    size: Dp = 140.dp,
    modifier: Modifier = Modifier,
    circular: Boolean = true,
) {
    val resId = when (mood) {
        DanaMood.HAPPY, DanaMood.EXCITED, DanaMood.SLEEPING -> R.drawable.img_dana_happy
        DanaMood.CELEBRATING -> R.drawable.img_dana_celebrating
        DanaMood.THINKING, DanaMood.EXPLAINING -> R.drawable.img_dana_thinking
        DanaMood.ENCOURAGING, DanaMood.SURPRISED -> R.drawable.img_dana_encouraging
    }

    val bgColor = when (mood) {
        DanaMood.HAPPY, DanaMood.EXCITED, DanaMood.CELEBRATING, DanaMood.SLEEPING -> DeepBlack
        DanaMood.THINKING, DanaMood.EXPLAINING, DanaMood.ENCOURAGING, DanaMood.SURPRISED -> SoftGray
    }

    val infiniteTransition = rememberInfiniteTransition(label = "dana_motion")
    val bobOffset by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (mood == DanaMood.EXCITED || mood == DanaMood.CELEBRATING) 850 else 1800,
                easing = FastOutSlowInEasing,
            ),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bob",
    )
    val tilt by infiniteTransition.animateFloat(
        initialValue = when (mood) {
            DanaMood.EXCITED, DanaMood.CELEBRATING -> -4f
            DanaMood.THINKING -> -2f
            else -> -1.2f
        },
        targetValue = when (mood) {
            DanaMood.EXCITED, DanaMood.CELEBRATING -> 4f
            DanaMood.THINKING -> 2f
            else -> 1.2f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (mood == DanaMood.CELEBRATING) 900 else 2200),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "tilt",
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (mood == DanaMood.SURPRISED || mood == DanaMood.EXCITED) 1.045f else 1.015f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "scale",
    )

    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    val shape = if (circular) CircleShape else RoundedCornerShape(28.dp)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = bobOffset.dp)
                .scale(pulseScale)
                .rotate(tilt)
                .clip(shape)
                .background(bgColor),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = resId,
                contentDescription = "طوطی دانا",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        when (mood) {
            DanaMood.SLEEPING -> {
                Surface(
                    shape = CircleShape,
                    color = ElectricPurple,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 2.dp, y = 2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NightlightRound,
                        contentDescription = "خواب‌آلود",
                        tint = PureWhite,
                        modifier = Modifier.padding(5.dp).size(14.dp),
                    )
                }
            }
            DanaMood.EXPLAINING -> {
                Surface(
                    shape = CircleShape,
                    color = NeonLime,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 2.dp, y = 2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = "نکته آموزشی",
                        tint = DeepBlack,
                        modifier = Modifier.padding(5.dp).size(14.dp),
                    )
                }
            }
            DanaMood.EXCITED -> {
                Surface(
                    shape = CircleShape,
                    color = NeonLime,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-2).dp, y = 2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "هیجان‌زده",
                        tint = DeepBlack,
                        modifier = Modifier.padding(5.dp).size(14.dp),
                    )
                }
            }
            DanaMood.SURPRISED -> {
                Surface(
                    shape = CircleShape,
                    color = ElectricPurple,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-2).dp, y = 2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PriorityHigh,
                        contentDescription = "شگفت‌زده",
                        tint = PureWhite,
                        modifier = Modifier.padding(5.dp).size(14.dp),
                    )
                }
            }
            else -> Unit
        }
    }
}

@Composable
fun DanaMiniAvatar(
    mood: DanaMood = DanaMood.HAPPY,
    size: Dp = 44.dp,
    badgeColor: Color = NeonLime,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(badgeColor)
            .padding(2.dp),
        contentAlignment = Alignment.Center,
    ) {
        DanaMascot(mood = mood, size = size - 4.dp, circular = true)
    }
}

@Composable
fun DanaSpeechBubble(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = PureWhite,
    textColor: Color = DeepBlack,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(
            topStart = 20.dp,
            topEnd = 20.dp,
            bottomEnd = 6.dp,
            bottomStart = 20.dp,
        ),
        color = containerColor,
        shadowElevation = 2.dp,
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 22.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}