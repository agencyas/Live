package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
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
import com.example.data.GiftBurstEvent
import com.example.data.GiftItem
import com.example.data.LiveRoom
import com.example.data.LuckyWinEvent
import com.example.data.RoomMessage
import com.example.data.VoiceSeat
import com.example.ui.components.GiftPanelSheet
import com.example.ui.components.GradientAvatar
import com.example.ui.components.LevelBadge
import com.example.ui.components.formatCompactNumber
import com.example.ui.theme.AmethystSecondary
import com.example.ui.theme.BrandGradient
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CyanPk
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.MintOnline
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoomThemeGradients
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.sin
import kotlin.random.Random

private data class FloatingHeart(
    val id: Long,
    val startFractionX: Float,
    val color: Color
)

@Composable
fun LiveRoomScreen(
    room: LiveRoom,
    currentUserId: String,
    coins: Long,
    isFollowingHost: Boolean,
    messages: List<RoomMessage>,
    seats: List<VoiceSeat>,
    giftBursts: List<GiftBurstEvent>,
    heartCounter: Long,
    pkSecondsLeft: Int,
    onClose: () -> Unit,
    onToggleFollow: () -> Unit,
    onSendMessage: (String) -> Unit,
    onSendHeart: () -> Unit,
    onSendGift: (GiftItem, Int, Boolean) -> Unit,
    onOpenWallet: () -> Unit,
    onSeatClick: (Int) -> Unit,
    onToggleMyMic: () -> Unit,
    totalLuckyReturned: Long = 0L,
    luckyWinBanner: LuckyWinEvent? = null,
    onCycleTheme: () -> Unit = {}
) {
    BackHandler(onBack = onClose)

    var chatInput by remember { mutableStateOf("") }
    var showGiftSheet by remember { mutableStateOf(false) }
    val chatListState = rememberLazyListState()
    val isHost = room.hostId == currentUserId
    val mySeat = seats.firstOrNull { it.occupantId == currentUserId }

    val floatingHearts = remember { mutableStateListOf<FloatingHeart>() }

    LaunchedEffect(heartCounter) {
        if (heartCounter > 0L) {
            val colors = listOf(CoralPrimary, GoldCoin, AmethystSecondary, LiveCrimson, CyanPk)
            floatingHearts.add(
                FloatingHeart(
                    id = heartCounter,
                    startFractionX = 0.12f + Random.nextFloat() * 0.25f,
                    color = colors[(heartCounter % colors.size).toInt()]
                )
            )
            if (floatingHearts.size > 12) floatingHearts.removeAt(0)
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            chatListState.animateScrollToItem(messages.lastIndex)
        }
    }

    val palette = RoomThemeGradients[room.themeIndex.toInt().coerceIn(0, RoomThemeGradients.lastIndex)]
    val bgRes = if (room.roomType == "PARTY") R.drawable.img_party_room_bg else R.drawable.img_host_studio

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Full-bleed studio backdrop
        Image(
            painter = painterResource(id = bgRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette[0].copy(alpha = 0.58f),
                            palette[1].copy(alpha = 0.35f),
                            ObsidianBg.copy(alpha = 0.90f)
                        )
                    )
                )
        )

        // Floating hearts layer
        FloatingHeartsOverlay(
            hearts = floatingHearts,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Top Host Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.48f),
                    shape = RoundedCornerShape(50),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 4.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GradientAvatar(name = room.hostName, size = 34.dp, showLiveRing = true)
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            Text(
                                text = room.hostName,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp)
                            )
                            Text(
                                text = "${formatCompactNumber(room.likesCount)} إعجاب",
                                color = GoldCoin,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        if (!isHost) {
                            Surface(
                                color = if (isFollowingHost) Color.White.copy(alpha = 0.18f) else CoralPrimary,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onToggleFollow)
                                    .testTag("room_follow_button")
                            ) {
                                Text(
                                    text = if (isFollowingHost) "متابَع" else "متابعة",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, tint = MintOnline, modifier = Modifier.size(14.dp))
                            Text(formatCompactNumber(room.viewerCount), color = Color.White, style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    IconButton(
                        onClick = onCycleTheme,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                            .testTag("room_theme_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "تغيير إضاءة الغرفة",
                            tint = GoldCoin,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                            .testTag("close_room_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = if (isHost) "إنهاء البث" else "مغادرة الغرفة",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Room Title Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.36f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = room.title,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                if (room.showcaseOnly) {
                    Surface(
                        color = AmethystSecondary.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "معاينة تفاعلية",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // PK Battle Header Bar
            if (room.category == "PK") {
                PkBattleBar(
                    hostName = room.hostName,
                    opponentName = room.pkOpponentName ?: "المنافس",
                    hostScore = room.pkScoreHost,
                    opponentScore = room.pkScoreOpponent,
                    secondsLeft = pkSecondsLeft,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Party 8-Seat Voice Grid OR Live Stage Spotlight
            if (room.roomType == "PARTY") {
                VoicePartySeatGrid(
                    seats = seats,
                    currentUserId = currentUserId,
                    onSeatClick = onSeatClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )
                Spacer(modifier = Modifier.weight(1f))
            } else {
                // Live Video Center Stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    if (room.category == "PK") {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                GradientAvatar(name = room.hostName, size = 78.dp, showLiveRing = true)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(room.hostName, color = Color.White, style = MaterialTheme.typography.labelLarge)
                            }
                            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(38.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                GradientAvatar(name = room.pkOpponentName ?: "منافس", size = 78.dp, showLiveRing = true)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(room.pkOpponentName ?: "منافس", color = CyanPk, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            GradientAvatar(name = room.hostName, size = 94.dp, showLiveRing = true)
                            Spacer(modifier = Modifier.height(10.dp))
                            LevelBadge(level = room.hostLevel)
                        }
                    }
                }
            }

            // Glowing Lucky Return Banner
            AnimatedVisibility(
                visible = luckyWinBanner != null,
                enter = slideInHorizontally { it } + fadeIn(),
                exit = slideOutHorizontally { -it } + fadeOut(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                luckyWinBanner?.let { win ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent,
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, GoldCoin),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF065F46).copy(alpha = 0.94f),
                                        Color(0xFF0F766E).copy(alpha = 0.92f),
                                        GoldCoin.copy(alpha = 0.35f)
                                    )
                                )
                            )
                            .testTag("lucky_win_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(win.giftEmoji, fontSize = 28.sp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "🎉 ${win.winnerName} فاز بمردود حظ ×${win.multiplier}!",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "من هدية ${win.giftName} • نقاط ترفيهية افتراضية",
                                    color = Color.White.copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            }
                            Surface(
                                color = GoldCoin,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "+${win.bonusCoins}",
                                    color = ObsidianBg,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Animated Gift Combo Banners
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                giftBursts.forEach { burst ->
                    AnimatedVisibility(
                        visible = true,
                        enter = slideInHorizontally() + fadeIn(),
                        exit = slideOutHorizontally() + fadeOut()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Transparent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        if (burst.isLucky) {
                                            listOf(Color(0xFF047857).copy(alpha = 0.94f), GoldCoin.copy(alpha = 0.72f), Color.Transparent)
                                        } else {
                                            listOf(CoralPrimary.copy(alpha = 0.92f), AmethystSecondary.copy(alpha = 0.85f), Color.Transparent)
                                        }
                                    )
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(burst.emoji, fontSize = 24.sp)
                                Column {
                                    Text(
                                        text = burst.senderName,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = if (burst.isLucky && burst.luckyBonus > 0L) {
                                            "أرسل ${burst.giftName} • مردود +${burst.luckyBonus} 🍀"
                                        } else {
                                            "أرسل ${burst.giftName}"
                                        },
                                        color = GoldCoin,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                Text(
                                    text = "×${burst.combo}",
                                    color = GoldCoin,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Live Chat Stream Overlay
            LazyColumn(
                state = chatListState,
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .height(175.dp)
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(messages, key = { it.id.ifBlank { "${it.senderId}_${it.text}_${it.createdAt}" } }) { msg ->
                    ChatBubblePill(msg = msg)
                }
            }

            // Bottom Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TextField(
                    value = chatInput,
                    onValueChange = { if (it.length <= 200) chatInput = it },
                    placeholder = { Text("قل شيئاً لطيفاً...", color = TextSecondary, fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Black.copy(alpha = 0.55f),
                        unfocusedContainerColor = Color.Black.copy(alpha = 0.45f),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    trailingIcon = {
                        if (chatInput.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    onSendMessage(chatInput)
                                    chatInput = ""
                                },
                                modifier = Modifier.testTag("send_chat_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "إرسال", tint = CoralPrimary, modifier = Modifier.size(20.dp))
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("room_chat_input")
                )

                if (room.roomType == "PARTY") {
                    IconButton(
                        onClick = onToggleMyMic,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (mySeat?.muted == true) LiveCrimson.copy(alpha = 0.7f) else Color.Black.copy(alpha = 0.5f))
                            .testTag("room_mic_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (mySeat?.muted == true) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                            contentDescription = "الميكروفون",
                            tint = Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                // Gift Button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(BrandGradient)
                        .clickable { showGiftSheet = true }
                        .testTag("open_gift_sheet_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = "إرسال هدية", tint = Color.White, modifier = Modifier.size(23.dp))
                }

                // Heart Like Button
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                        .border(1.dp, CoralPrimary.copy(alpha = 0.6f), CircleShape)
                        .clickable(onClick = onSendHeart)
                        .testTag("room_heart_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = "إعجاب", tint = CoralPrimary, modifier = Modifier.size(23.dp))
                }
            }
        }
    }

    if (showGiftSheet) {
        GiftPanelSheet(
            coins = coins,
            totalLuckyReturned = totalLuckyReturned,
            isPkRoom = room.category == "PK",
            hostName = room.hostName,
            opponentName = room.pkOpponentName,
            onDismiss = { showGiftSheet = false },
            onOpenWallet = {
                showGiftSheet = false
                onOpenWallet()
            },
            onSendGift = { gift, combo, boostHost ->
                onSendGift(gift, combo, boostHost)
                showGiftSheet = false
            }
        )
    }
}

@Composable
private fun PkBattleBar(
    hostName: String,
    opponentName: String,
    hostScore: Long,
    opponentScore: Long,
    secondsLeft: Int,
    modifier: Modifier = Modifier
) {
    val total = (hostScore + opponentScore).coerceAtLeast(1L).toFloat()
    val hostRatioTarget = if (hostScore + opponentScore == 0L) 0.5f else (hostScore / total).coerceIn(0.15f, 0.85f)
    val animatedRatio by animateFloatAsState(targetValue = hostRatioTarget, animationSpec = spring(), label = "pk_ratio")
    val mins = secondsLeft / 60
    val secs = secondsLeft % 60

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("$hostName • $hostScore", color = Color.White, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            Surface(color = Color.Black.copy(alpha = 0.65f), shape = RoundedCornerShape(50)) {
                Text(
                    text = String.format(java.util.Locale.US, "PK %02d:%02d", mins, secs),
                    color = GoldCoin,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
            Text("$opponentScore • $opponentName", color = CyanPk, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = 0.45f))
        ) {
            Box(
                modifier = Modifier
                    .weight(animatedRatio)
                    .height(10.dp)
                    .background(Brush.horizontalGradient(listOf(LiveCrimson, CoralPrimary)))
            )
            Box(
                modifier = Modifier
                    .weight(1f - animatedRatio)
                    .height(10.dp)
                    .background(Brush.horizontalGradient(listOf(CyanPk, Color(0xFF2563EB))))
            )
        }
    }
}

@Composable
private fun VoicePartySeatGrid(
    seats: List<VoiceSeat>,
    currentUserId: String,
    onSeatClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val pulse = rememberInfiniteTransition(label = "mic_wave")
    val ringScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "ring"
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        for (row in 0..1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (col in 0..3) {
                    val idx = row * 4 + col
                    val seat = seats.firstOrNull { it.seatIndex.toInt() == idx }
                    val occupied = seat != null && seat.occupantId.isNotEmpty()
                    val isMine = occupied && seat!!.occupantId == currentUserId

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(78.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSeatClick(idx) }
                            .padding(vertical = 4.dp)
                            .testTag("voice_seat_$idx")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (occupied && !seat!!.muted) {
                                Box(
                                    modifier = Modifier
                                        .size(58.dp)
                                        .scale(ringScale)
                                        .clip(CircleShape)
                                        .border(1.5.dp, if (isMine) MintOnline else CoralPrimary.copy(alpha = 0.7f), CircleShape)
                                )
                            }
                            if (occupied) {
                                GradientAvatar(name = seat!!.occupantName, size = 50.dp, showLiveRing = isMine)
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(if (seat.muted) LiveCrimson else MintOnline),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (seat.muted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.12f))
                                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "اجلس على المقعد",
                                        tint = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = if (occupied) seat!!.occupantName else "مقعد ${idx + 1}",
                            color = if (occupied) Color.White else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isMine) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubblePill(msg: RoomMessage) {
    val bgColor = when (msg.msgType) {
        "GIFT" -> CoralPrimary.copy(alpha = 0.38f)
        "SYSTEM" -> AmethystSecondary.copy(alpha = 0.35f)
        else -> Color.Black.copy(alpha = 0.44f)
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (msg.msgType != "SYSTEM") {
                LevelBadge(level = msg.senderLevel)
            }
            Text(
                text = buildString {
                    append(msg.senderName)
                    append(": ")
                    append(msg.text)
                    if (!msg.giftEmoji.isNullOrBlank()) {
                        append(" ")
                        append(msg.giftEmoji)
                    }
                },
                color = if (msg.msgType == "GIFT") GoldCoin else Color.White,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp)
            )
        }
    }
}

@Composable
private fun FloatingHeartsOverlay(
    hearts: List<FloatingHeart>,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(hearts.lastOrNull()?.id) {
        if (hearts.isNotEmpty()) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(1350))
        }
    }

    Canvas(modifier = modifier) {
        val p = progress.value
        hearts.takeLast(5).forEachIndexed { idx, heart ->
            val offsetProgress = ((p + idx * 0.14f) % 1f)
            val y = size.height * (0.86f - offsetProgress * 0.56f)
            val drift = sin(offsetProgress * 7f + idx) * 26f
            val x = size.width * heart.startFractionX + drift
            val alpha = (1f - offsetProgress).coerceIn(0f, 1f)
            val r = 14f + (idx % 3) * 3f
            drawCircle(
                color = heart.color.copy(alpha = alpha * 0.9f),
                radius = r,
                center = Offset(x, y)
            )
            drawCircle(
                color = Color.White.copy(alpha = alpha * 0.4f),
                radius = r * 0.42f,
                center = Offset(x - r * 0.25f, y - r * 0.25f)
            )
        }
    }
}
