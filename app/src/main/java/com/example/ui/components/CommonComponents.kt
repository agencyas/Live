package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainTab
import com.example.ui.theme.AmethystSecondary
import com.example.ui.theme.BrandGradient
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CyanPk
import com.example.ui.theme.DividerPlum
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PurplePinkGradient
import com.example.ui.theme.SunsetAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

fun avatarColorForName(name: String): Brush {
    val palettes = listOf(
        listOf(CoralPrimary, SunsetAccent),
        listOf(AmethystSecondary, CoralPrimary),
        listOf(CyanPk, Color(0xFF4F46E5)),
        listOf(Color(0xFFEC4899), AmethystSecondary),
        listOf(Color(0xFFFF9F1C), CoralPrimary),
        listOf(Color(0xFF10B981), CyanPk)
    )
    val idx = (name.hashCode().let { if (it < 0) -it else it }) % palettes.size
    return Brush.linearGradient(palettes[idx])
}

@Composable
fun GradientAvatar(
    name: String,
    size: Dp = 44.dp,
    showLiveRing: Boolean = false,
    modifier: Modifier = Modifier
) {
    val initial = name.trim().firstOrNull()?.toString() ?: "ن"
    Box(
        modifier = modifier
            .size(size + if (showLiveRing) 6.dp else 0.dp)
            .then(
                if (showLiveRing) {
                    Modifier
                        .clip(CircleShape)
                        .border(2.dp, BrandGradient, CircleShape)
                        .padding(3.dp)
                } else Modifier
            )
            .clip(CircleShape)
            .background(avatarColorForName(name)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            color = TextPrimary,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = (size.value * 0.42f).sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun LivePulseBadge(
    label: String = "مباشر",
    modifier: Modifier = Modifier
) {
    val pulse = rememberInfiniteTransition(label = "live_pulse")
    val scale by pulse.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
        label = "dot_scale"
    )
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(LiveCrimson.copy(alpha = 0.92f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(Color.White)
        )
        Text(
            text = label,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
        )
    }
}

@Composable
fun LevelBadge(level: Long, modifier: Modifier = Modifier) {
    val bg = when {
        level >= 30 -> Brush.horizontalGradient(listOf(Color(0xFFFF9F1C), CoralPrimary))
        level >= 15 -> Brush.horizontalGradient(listOf(AmethystSecondary, CoralPrimary))
        else -> Brush.horizontalGradient(listOf(Color(0xFF2563EB), CyanPk))
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "LV $level",
            color = Color.White,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            )
        )
    }
}

@Composable
fun CoinPillButton(
    coins: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag("coin_wallet_button"),
        shape = RoundedCornerShape(50),
        color = Color(0xFF261B3A),
        border = androidx.compose.foundation.BorderStroke(1.dp, GoldCoin.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MonetizationOn,
                contentDescription = "عملات",
                tint = GoldCoin,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = formatCompactNumber(coins),
                color = GoldCoin,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

fun formatCompactNumber(value: Long): String {
    return when {
        value >= 1_000_000L -> String.format(java.util.Locale.US, "%.1fM", value / 1_000_000.0)
        value >= 10_000L -> String.format(java.util.Locale.US, "%.1fK", value / 1_000.0)
        else -> value.toString()
    }
}

@Composable
fun NabdBottomBar(
    activeTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    onGoLiveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Transparent),
        color = MidnightSurface.copy(alpha = 0.96f),
        tonalElevation = 8.dp
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(DividerPlum.copy(alpha = 0.6f))
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(
                    label = "الرئيسية",
                    selected = activeTab == MainTab.HOME,
                    selectedIcon = Icons.Rounded.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    tag = "nav_home",
                    onClick = { onTabSelected(MainTab.HOME) }
                )
                BottomNavItem(
                    label = "حفلات",
                    selected = activeTab == MainTab.PARTY,
                    selectedIcon = Icons.Rounded.Groups,
                    unselectedIcon = Icons.Outlined.Groups,
                    tag = "nav_party",
                    onClick = { onTabSelected(MainTab.PARTY) }
                )

                // Center Glowing Go Live CTA
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(PurplePinkGradient)
                        .border(2.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                        .clickable(onClick = onGoLiveClick)
                        .testTag("nav_go_live_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Videocam,
                        contentDescription = "بدء بث مباشر",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                BottomNavItem(
                    label = "لحظات",
                    selected = activeTab == MainTab.MOMENTS,
                    selectedIcon = Icons.Rounded.AutoAwesome,
                    unselectedIcon = Icons.Outlined.AutoAwesome,
                    tag = "nav_moments",
                    onClick = { onTabSelected(MainTab.MOMENTS) }
                )
                BottomNavItem(
                    label = "حسابي",
                    selected = activeTab == MainTab.PROFILE,
                    selectedIcon = Icons.Rounded.Person,
                    unselectedIcon = Icons.Outlined.Person,
                    tag = "nav_profile",
                    onClick = { onTabSelected(MainTab.PROFILE) }
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    tag: String,
    onClick: () -> Unit
) {
    val tint = if (selected) CoralPrimary else TextSecondary
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(23.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        )
    }
}
