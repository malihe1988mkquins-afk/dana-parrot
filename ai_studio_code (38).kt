package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.FlutterDash
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TableRestaurant
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.NeonLime
import com.example.ui.theme.WarmAmber

fun iconForKey(key: String): ImageVector = when (key.lowercase()) {
    "wave" -> Icons.Rounded.WavingHand
    "sun", "sunset" -> Icons.Rounded.WbSunny
    "moon" -> Icons.Rounded.NightlightRound
    "door" -> Icons.Rounded.DoorFront
    "heart" -> Icons.Rounded.Favorite
    "thumb" -> Icons.Rounded.ThumbUp
    "home" -> Icons.Rounded.Home
    "hand" -> Icons.Rounded.WavingHand
    "cloud" -> Icons.Rounded.Cloud
    "check", "check_circle" -> Icons.Rounded.CheckCircle
    "close" -> Icons.Rounded.Close
    "badge" -> Icons.Rounded.Badge
    "people" -> Icons.Rounded.Group
    "abc", "font" -> Icons.Rounded.Edit
    "sound" -> Icons.Rounded.GraphicEq
    "book", "menu_book", "menu" -> Icons.AutoMirrored.Rounded.MenuBook
    "school" -> Icons.Rounded.School
    "person" -> Icons.Rounded.Person
    "smile" -> Icons.Rounded.SentimentSatisfiedAlt
    "apple", "bread", "food" -> Icons.Rounded.Restaurant
    "water" -> Icons.Rounded.WaterDrop
    "milk", "coffee" -> Icons.Rounded.LocalCafe
    "red", "blue", "green", "yellow", "palette" -> Icons.Rounded.Palette
    "pet" -> Icons.Rounded.Pets
    "bird" -> Icons.Rounded.FlutterDash
    "table", "chair" -> Icons.Rounded.TableRestaurant
    "pen" -> Icons.Rounded.Edit
    "headphones" -> Icons.Rounded.Headphones
    "arrow" -> Icons.AutoMirrored.Rounded.ArrowForward
    "star", "auto_awesome" -> Icons.Rounded.Star
    "bolt", "grain" -> Icons.Rounded.Bolt
    "question" -> Icons.Rounded.QuestionMark
    "map" -> Icons.Rounded.Map
    "clock" -> Icons.Rounded.Schedule
    "alarm" -> Icons.Rounded.Alarm
    "briefcase" -> Icons.Rounded.Work
    "calendar" -> Icons.Rounded.CalendarMonth
    "repeat" -> Icons.Rounded.Repeat
    "play" -> Icons.Rounded.PlayArrow
    "eye" -> Icons.Rounded.Visibility
    "bag" -> Icons.Rounded.ShoppingBag
    "rocket" -> Icons.Rounded.RocketLaunch
    "tag" -> Icons.Rounded.LocalOffer
    "wallet" -> Icons.Rounded.Wallet
    "receipt" -> Icons.Rounded.ReceiptLong
    "train" -> Icons.Rounded.Train
    "ticket" -> Icons.Rounded.ConfirmationNumber
    "bus" -> Icons.Rounded.DirectionsBus
    "car" -> Icons.Rounded.DirectionsCar
    "flight" -> Icons.Rounded.Flight
    "hotel" -> Icons.Rounded.Hotel
    "key" -> Icons.Rounded.Key
    "globe" -> Icons.Rounded.Public
    "city" -> Icons.Rounded.LocationCity
    "camera" -> Icons.Rounded.CameraAlt
    "mountain" -> Icons.Rounded.Landscape
    "shield" -> Icons.Rounded.Shield
    "compass" -> Icons.Rounded.Explore
    "trophy", "crown" -> Icons.Rounded.EmojiEvents
    "bulb" -> Icons.Rounded.Lightbulb
    "search" -> Icons.Rounded.Search
    "flag" -> Icons.Rounded.Flag
    "chat" -> Icons.Rounded.ChatBubble
    "music" -> Icons.Rounded.MusicNote
    "mic" -> Icons.Rounded.Mic
    "pause" -> Icons.Rounded.PauseCircle
    "trending" -> Icons.AutoMirrored.Rounded.TrendingUp
    "fire", "flame_pro" -> Icons.Rounded.LocalFireDepartment
    "diamond" -> Icons.Rounded.Diamond
    "workspace" -> Icons.Rounded.WorkspacePremium
    "tune" -> Icons.Rounded.Tune
    "blocks" -> Icons.Rounded.AutoAwesome
    else -> Icons.Rounded.AutoAwesome
}

@Composable
fun VocabGlyphBadge(
    glyphKey: String,
    size: Dp = 84.dp,
    modifier: Modifier = Modifier,
) {
    val bgTint = when (glyphKey.lowercase()) {
        "red" -> Color(0xFFFFE5E8)
        "blue" -> Color(0xFFE0F2FE)
        "green", "bird", "apple" -> NeonLime
        "yellow", "sun", "trophy", "crown" -> Color(0xFFFFF1C1)
        "flight", "rocket", "compass" -> Color(0xFFF3E8FF)
        "water", "milk" -> Color(0xFFDFFBF3)
        else -> NeonLime
    }
    val iconTint = when (glyphKey.lowercase()) {
        "red" -> Color(0xFFDC2626)
        "blue" -> Color(0xFF0284C7)
        "flight", "rocket", "compass" -> ElectricPurple
        "water", "milk" -> EmeraldAccent
        "yellow", "sun", "trophy", "crown" -> WarmAmber
        else -> DeepBlack
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(26.dp))
            .background(bgTint),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = iconForKey(glyphKey),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(size * 0.5f),
        )
    }
}