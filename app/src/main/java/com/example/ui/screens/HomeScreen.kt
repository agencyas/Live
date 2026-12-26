package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LiveRoom
import com.example.data.NabdCatalog
import com.example.ui.components.CoinPillButton
import com.example.ui.components.GradientAvatar
import com.example.ui.components.LevelBadge
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.formatCompactNumber
import com.example.ui.theme.AmethystSecondary
import com.example.ui.theme.BrandGradient
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CyanPk
import com.example.ui.theme.DividerPlum
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoomThemeGradients
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    isPartyOnlyMode: Boolean,
    rooms: List<LiveRoom>,
    coins: Long,
    selectedCategory: String,
    searchQuery: String,
    onCategorySelected: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onRoomClick: (LiveRoom) -> Unit,
    onGoLiveClick: () -> Unit,
    onWalletClick: () -> Unit,
    onDailyBonusClick: () -> Unit,
    onLeaderboardClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showSearch by remember { mutableStateOf(false) }

    val visibleRooms = remember(rooms, isPartyOnlyMode) {
        if (isPartyOnlyMode) {
            rooms.filter { it.roomType == "PARTY" || it.category == "PARTY" }
        } else {
            rooms
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val columns = if (maxWidth >= 840.dp) 3 else 2

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_nabd_launcher_art),
                        contentDescription = "شعار نبض لايف",
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Column {
                        Text(
                            text = if (isPartyOnlyMode) "حفلات صوتية" else "نبض لايف",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        if (isPartyOnlyMode) {
                            Text(
                                text = "غرف جماعية حتى 8 مقاعد صوتية",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CoinPillButton(coins = coins, onClick = onWalletClick)
                    IconButton(
                        onClick = onLeaderboardClick,
                        modifier = Modifier.testTag("leaderboard_icon_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "لوحة الصدارة وهدايا الحظ",
                            tint = GoldCoin,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = onDailyBonusClick,
                        modifier = Modifier.testTag("daily_bonus_icon_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = "المكافأة اليومية",
                            tint = CoralPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            showSearch = !showSearch
                            if (!showSearch) onSearchQueryChange("")
                        },
                        modifier = Modifier.testTag("search_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                            contentDescription = "بحث",
                            tint = TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            if (showSearch) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("ابحث عن مضيف أو عنوان غرفة...", color = TextSecondary) },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CoralPrimary,
                        unfocusedBorderColor = DividerPlum,
                        focusedContainerColor = MidnightSurface,
                        unfocusedContainerColor = MidnightSurface,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("home_search_input")
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Hero Stage Banner
                item(span = { GridItemSpan(columns) }) {
                    FeaturedStageBanner(
                        isPartyOnlyMode = isPartyOnlyMode,
                        onPrimaryAction = {
                            if (isPartyOnlyMode) onGoLiveClick()
                            else visibleRooms.firstOrNull { it.category == "PK" }?.let(onRoomClick) ?: onGoLiveClick()
                        },
                        onGoLive = onGoLiveClick
                    )
                }

                // Category Chips
                if (!isPartyOnlyMode) {
                    item(span = { GridItemSpan(columns) }) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(NabdCatalog.roomCategories) { (key, label) ->
                                val selected = selectedCategory == key
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .then(
                                            if (selected) Modifier.background(BrandGradient)
                                            else Modifier
                                                .background(ElevatedPlum)
                                                .border(1.dp, DividerPlum, RoundedCornerShape(50))
                                        )
                                        .clickable { onCategorySelected(key) }
                                        .padding(horizontal = 16.dp, vertical = 9.dp)
                                        .testTag("category_chip_$key"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (selected) Color.White else TextSecondary,
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Section Title
                item(span = { GridItemSpan(columns) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isPartyOnlyMode) "الغرف الصوتية النشطة الآن" else "بث مباشر رائج الآن",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "${visibleRooms.size} غرفة",
                            style = MaterialTheme.typography.labelMedium.copy(color = CoralPrimary)
                        )
                    }
                }

                if (visibleRooms.isEmpty()) {
                    item(span = { GridItemSpan(columns) }) {
                        EmptyRoomsCard(onGoLiveClick = onGoLiveClick)
                    }
                } else {
                    items(visibleRooms, key = { it.id }) { room ->
                        LiveRoomGridCard(
                            room = room,
                            onClick = { onRoomClick(room) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedStageBanner(
    isPartyOnlyMode: Boolean,
    onPrimaryAction: () -> Unit,
    onGoLive: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, CoralPrimary.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
            .clickable(onClick = onPrimaryAction)
            .testTag("featured_stage_banner")
    ) {
        Image(
            painter = painterResource(
                id = if (isPartyOnlyMode) R.drawable.img_party_room_bg else R.drawable.img_stage_banner
            ),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ObsidianBg.copy(alpha = 0.88f),
                            ObsidianBg.copy(alpha = 0.50f),
                            Color.Transparent
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LivePulseBadge(label = if (isPartyOnlyMode) "مجلس صوتي" else "فعالية PK")
                Surface(
                    color = GoldCoin.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "مضاعف النجوم ×2",
                        color = GoldCoin,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Column {
                Text(
                    text = if (isPartyOnlyMode) "افتح حفلتك الصوتية الخاصة" else "مواجهات القمة الليلة",
                    style = MaterialTheme.typography.titleLarge.copy(color = Color.White),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onGoLive,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp).testTag("banner_go_live_button")
                    ) {
                        Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ابدأ بثك", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp))
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveRoomGridCard(
    room: LiveRoom,
    onClick: () -> Unit
) {
    val palette = RoomThemeGradients[(room.themeIndex.toInt().coerceIn(0, RoomThemeGradients.lastIndex))]
    val bgRes = if (room.roomType == "PARTY") R.drawable.img_party_room_bg else R.drawable.img_host_studio

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.76f)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(palette))
            .border(
                width = 1.dp,
                color = if (room.category == "PK") CoralPrimary.copy(alpha = 0.65f) else DividerPlum.copy(alpha = 0.7f),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .testTag("room_card_${room.id}")
    ) {
        Image(
            painter = painterResource(id = bgRes),
            contentDescription = room.title,
            contentScale = ContentScale.Crop,
            alpha = 0.58f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette[0].copy(alpha = 0.5f),
                            Color.Transparent,
                            ObsidianBg.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        // Top badges
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            when {
                room.category == "PK" -> {
                    Surface(
                        color = LiveCrimson,
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(12.dp))
                            Text("PK", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold))
                        }
                    }
                }
                room.roomType == "PARTY" -> {
                    Surface(
                        color = AmethystSecondary.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                            Text("صوتي", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
                else -> LivePulseBadge()
            }

            Surface(
                color = Color.Black.copy(alpha = 0.52f),
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = formatCompactNumber(room.viewerCount),
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        // Center Avatar Spotlight
        GradientAvatar(
            name = room.hostName,
            size = 56.dp,
            showLiveRing = true,
            modifier = Modifier.align(Alignment.Center)
        )

        // Bottom info
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(11.dp)
        ) {
            if (!room.showcaseOnly) {
                Surface(
                    color = CyanPk.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Text(
                        text = "غرفة حقيقية الآن",
                        color = CyanPk,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = room.title,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = room.hostName,
                    color = TextSecondary,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                LevelBadge(level = room.hostLevel)
            }
        }
    }
}

@Composable
private fun EmptyRoomsCard(onGoLiveClick: () -> Unit) {
    Surface(
        color = MidnightSurface,
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, DividerPlum),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp)
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.Videocam,
                contentDescription = null,
                tint = CoralPrimary,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "لا توجد غرف مطابقة حالياً",
                style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "كن أول من يطلق بثاً مباشراً أو حفلة صوتية في هذا التصنيف!",
                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onGoLiveClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
            ) {
                Text("ابدأ البث الآن")
            }
        }
    }
}
