package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HelpCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.FollowEntry
import com.example.data.GiftLog
import com.example.data.UserProfile
import com.example.ui.components.GradientAvatar
import com.example.ui.components.ProfileFeatureModalSheet
import com.example.ui.components.ProfileHubSheet
import com.example.ui.components.formatCompactNumber
import com.example.ui.theme.AmethystSecondary
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CyanPk
import com.example.ui.theme.DividerPlum
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MintOnline
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SunsetAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    fallbackName: String,
    following: List<FollowEntry>,
    giftLogs: List<GiftLog>,
    bonusClaimedToday: Boolean,
    onOpenWallet: () -> Unit,
    onClaimDailyBonus: () -> Unit,
    onUpdateProfile: (displayName: String, bio: String, photoUrl: String?) -> Unit,
    onSignOut: () -> Unit,
    onOpenLeaderboard: () -> Unit = {},
    onGoLiveClick: () -> Unit = {},
    onOpenPartyRooms: () -> Unit = {},
    topBanner: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var showEditDialog by remember { mutableStateOf(false) }
    var activeHubSheet by remember { mutableStateOf<ProfileHubSheet?>(null) }
    var selectedFrameId by remember { mutableStateOf("frame_vip_anniv") }
    var idCopied by remember { mutableStateOf(false) }
    var sessionCreditedCoins by remember { mutableStateOf(0L) }
    val displayCoinsBalance = (profile?.coins ?: 0L) + sessionCreditedCoins

    val displayName = profile?.displayName?.ifBlank { fallbackName } ?: fallbackName
    val bio = profile?.bio?.ifBlank { "مستكشف حفلات صوتية وبث مباشر على نبض لايف" }
        ?: "مستكشف حفلات صوتية وبث مباشر على نبض لايف"
    val rawId = profile?.userId?.ifBlank { profile.id } ?: fallbackName
    val shortNumericId = remember(rawId) {
        val digitsOnly = rawId.filter { it.isDigit() }
        if (digitsOnly.length >= 6) digitsOnly.take(7)
        else (1000000 + abs(rawId.hashCode() % 8999999)).toString()
    }

    var localPhotoUri by remember(profile?.photoUrl) { mutableStateOf(profile?.photoUrl) }
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            localPhotoUri = uri.toString()
        }
    }

    val frameGradient = remember(selectedFrameId) {
        when (selectedFrameId) {
            "frame_gold" -> listOf(GoldSoft, GoldCoin, SunsetAccent)
            "frame_aurora" -> listOf(MintOnline, CyanPk, AmethystSecondary)
            "badge_spark" -> listOf(MintOnline, GoldCoin, CoralPrimary)
            else -> listOf(CyanPk, AmethystSecondary, CoralPrimary)
        }
    }

    val level = (profile?.level ?: 1L).coerceAtLeast(1L)
    val charmLevel = (level + (giftLogs.size / 2)).coerceAtLeast(1L)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF231336), ObsidianBg, ObsidianBg)
                )
            )
            .statusBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Top Header ("أنا" + Settings + Sign Out)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "أنا",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { activeHubSheet = ProfileHubSheet.MESSAGES },
                            modifier = Modifier.testTag("profile_messages_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChatBubbleOutline,
                                contentDescription = "الرسائل والإشعارات",
                                tint = CyanPk,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = { activeHubSheet = ProfileHubSheet.SETTINGS },
                            modifier = Modifier.testTag("profile_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "الإعدادات",
                                tint = TextPrimary,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = "تسجيل الخروج",
                                tint = LiveCrimson,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }
                }
            }

            if (topBanner != null) {
                item { topBanner() }
            }

            // 2. Identity Row (Avatar with Glowing VIP Frame + Name + VIP Badge + Copyable ID + Level Pills)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { showEditDialog = true }
                        .padding(vertical = 4.dp)
                        .testTag("profile_identity_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Glowing VIP Frame Avatar
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(86.dp)
                                .clip(CircleShape)
                                .background(Brush.sweepGradient(frameGradient))
                                .padding(3.5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(ObsidianBg)
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!localPhotoUri.isNullOrBlank()) {
                                    AsyncImage(
                                        model = localPhotoUri,
                                        contentDescription = "الصورة الشخصية",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                    )
                                } else {
                                    GradientAvatar(name = displayName, size = 74.dp, showLiveRing = false)
                                }
                            }
                        }

                        // Camera Upload Badge
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .minimumInteractiveComponentSize()
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(CoralPrimary)
                                .border(2.dp, ObsidianBg, CircleShape)
                                .clickable {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("pick_avatar_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoCamera,
                                contentDescription = "تغيير الصورة",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }

                        // Mini VIP ribbon chip at top of frame
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ObsidianBg,
                            border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.8f)),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .offset(y = (-6).dp)
                        ) {
                            Text(
                                text = "VIP",
                                color = GoldSoft,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                            )
                        }
                    }

                    // Name + Badges
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = displayName,
                                color = TextPrimary,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Surface(
                                color = Color(0xFF3E3552),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(0.8.dp, GoldSoft.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Diamond,
                                        contentDescription = null,
                                        tint = CyanPk,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "VIP",
                                        color = GoldSoft,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                }
                            }
                        }

                        // Bio snippet
                        Text(
                            text = bio,
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Copyable ID + Wealth Level (Pink) + Gift Level (Cyan)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = ElevatedPlum,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        clipboard.setText(AnnotatedString(shortNumericId))
                                        idCopied = true
                                    }
                                    .testTag("copy_profile_id_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "ID $shortNumericId",
                                        color = TextSecondary,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Icon(
                                        imageVector = if (idCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                        contentDescription = "نسخ الآيدي",
                                        tint = if (idCopied) MintOnline else TextMuted,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }

                            // Pink Star Level Pill
                            Surface(
                                color = CoralPrimary,
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                                    Text(
                                        text = "$level",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    )
                                }
                            }

                            // Cyan Charm Level Pill
                            Surface(
                                color = Color(0xFF0EA5B7),
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                                    Text(
                                        text = "$charmLevel",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    )
                                }
                            }
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "تعديل الملف الشخصي",
                        tint = TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // 3. 4-Column Stats Row (أصدقاء • المتابَعين • المتابعون • الهدايا)
            item {
                val friendsCount = minOf(following.size.toLong(), profile?.followersCount ?: 0L)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ProfileMetric("أصدقاء", friendsCount)
                    ProfileMetric("المتابَعين", following.size.toLong())
                    ProfileMetric("المتابعون", profile?.followersCount ?: 0L)
                    ProfileMetric("الهدايا", giftLogs.size.toLong())
                }
            }

            // 4. Dual Gradient Currency Cards (العملات & نقاط)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Gold Coins Card
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.42f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF3E3010), Color(0xFF241B1E))
                                )
                            )
                            .clickable(onClick = onOpenWallet)
                            .testTag("profile_coins_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 15.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("العملات", color = GoldSoft, style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = formatCompactNumber(displayCoinsBalance),
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(GoldCoin.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MonetizationOn,
                                    contentDescription = null,
                                    tint = GoldCoin,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }

                    // Rose-Pink Points / Diamonds Card
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.40f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF421633), Color(0xFF221426))
                                )
                            )
                            .clickable { activeHubSheet = ProfileHubSheet.HOST_REWARDS }
                            .testTag("profile_points_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 15.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("نقاط", color = CoralPrimary.copy(alpha = 0.92f), style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = formatCompactNumber(profile?.diamonds ?: 0L),
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(CoralPrimary.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Diamond,
                                    contentDescription = null,
                                    tint = CoralPrimary,
                                    modifier = Modifier.size(25.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 5. VIP Header Strip + 2x4 Quick Feature Grid Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MidnightSurface,
                    border = BorderStroke(1.dp, DividerPlum),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        // Warm Gold VIP Header Banner
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF4B3719), Color(0xFF332215))
                                    )
                                )
                                .clickable { activeHubSheet = ProfileHubSheet.VIP }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("vip_banner_row"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = GoldSoft,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "VIP • احصل على الامتيازات والإطارات",
                                    color = GoldSoft,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("عرض", color = GoldSoft, style = MaterialTheme.typography.labelMedium)
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = null,
                                    tint = GoldSoft,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Row 1: مكافأة • الترتيب • جزيرة المرح • متجر
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp, start = 6.dp, end = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            QuickTileItem(
                                label = "مكافأة",
                                icon = Icons.Rounded.CardGiftcard,
                                tint = LiveCrimson,
                                badgeText = if (!bonusClaimedToday) "جديد" else null,
                                modifier = Modifier.weight(1f).testTag("tile_reward"),
                                onClick = { activeHubSheet = ProfileHubSheet.TASKS }
                            )
                            QuickTileItem(
                                label = "الترتيب",
                                icon = Icons.Rounded.EmojiEvents,
                                tint = GoldCoin,
                                modifier = Modifier.weight(1f).testTag("tile_leaderboard"),
                                onClick = onOpenLeaderboard
                            )
                            QuickTileItem(
                                label = "جزيرة المرح",
                                icon = Icons.Rounded.BeachAccess,
                                tint = SunsetAccent,
                                modifier = Modifier.weight(1f).testTag("tile_fun_island"),
                                onClick = { activeHubSheet = ProfileHubSheet.FUN_ISLAND }
                            )
                            QuickTileItem(
                                label = "متجر",
                                icon = Icons.Rounded.Storefront,
                                tint = MintOnline,
                                modifier = Modifier.weight(1f).testTag("tile_store"),
                                onClick = { activeHubSheet = ProfileHubSheet.STORE }
                            )
                        }

                        // Row 2: دعوة • مستوى الشرف • نادي المعجبين • حائط الميداليات
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp, bottom = 14.dp, start = 6.dp, end = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            QuickTileItem(
                                label = "دعوة",
                                icon = Icons.Rounded.PersonAdd,
                                tint = CoralPrimary,
                                badgeText = "كود",
                                modifier = Modifier.weight(1f).testTag("tile_invite"),
                                onClick = { activeHubSheet = ProfileHubSheet.INVITE }
                            )
                            QuickTileItem(
                                label = "مستوى الشرف",
                                icon = Icons.Rounded.Shield,
                                tint = AmethystSecondary,
                                modifier = Modifier.weight(1f).testTag("tile_honor_level"),
                                onClick = { activeHubSheet = ProfileHubSheet.HONOR_LEVEL }
                            )
                            QuickTileItem(
                                label = "نادي المعجبين",
                                icon = Icons.Rounded.Favorite,
                                tint = Color(0xFFFF6E9E),
                                modifier = Modifier.weight(1f).testTag("tile_fan_club"),
                                onClick = { activeHubSheet = ProfileHubSheet.FAN_CLUB }
                            )
                            QuickTileItem(
                                label = "حائط الميداليات",
                                icon = Icons.Rounded.MilitaryTech,
                                tint = Color(0xFFFF8A65),
                                modifier = Modifier.weight(1f).testTag("tile_medals"),
                                onClick = { activeHubSheet = ProfileHubSheet.MEDALS }
                            )
                        }
                    }
                }
            }

            // 6. Agent / Host Hub Card ("الوكيل")
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MidnightSurface,
                    border = BorderStroke(1.dp, DividerPlum),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { activeHubSheet = ProfileHubSheet.AGENT_HUB },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "الوكيل والمضيفون",
                                color = TextPrimary,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("الجميع", color = CyanPk, style = MaterialTheme.typography.labelMedium)
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = null,
                                    tint = CyanPk,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            QuickTileItem(
                                label = "الوكيل",
                                icon = Icons.Rounded.SupportAgent,
                                tint = Color(0xFF60A5FA),
                                modifier = Modifier.weight(1f).testTag("agent_hub_tile"),
                                onClick = { activeHubSheet = ProfileHubSheet.AGENT_HUB }
                            )
                            QuickTileItem(
                                label = "إضافة مضيف",
                                icon = Icons.Rounded.Mic,
                                tint = AmethystSecondary,
                                modifier = Modifier.weight(1f).testTag("agent_add_host_tile"),
                                onClick = onGoLiveClick
                            )
                            QuickTileItem(
                                label = "دعوة صديق",
                                icon = Icons.Rounded.Groups,
                                tint = MintOnline,
                                modifier = Modifier.weight(1f).testTag("agent_invite_tile"),
                                onClick = { activeHubSheet = ProfileHubSheet.INVITE }
                            )
                            QuickTileItem(
                                label = "شحن العملات",
                                icon = Icons.Rounded.AutoAwesome,
                                tint = GoldCoin,
                                modifier = Modifier.weight(1f).testTag("agent_coins_tile"),
                                onClick = onOpenWallet
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = ElevatedPlum,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, DividerPlum),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { activeHubSheet = ProfileHubSheet.HOST_REWARDS }
                                    .testTag("agent_rewards_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = SunsetAccent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "مكافآت المضيف",
                                        color = TextPrimary,
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                        maxLines = 1
                                    )
                                }
                            }

                            Surface(
                                color = ElevatedPlum,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, DividerPlum),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(onClick = onOpenLeaderboard)
                                    .testTag("agent_rank_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Rounded.Leaderboard, contentDescription = null, tint = CyanPk, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "رتبة المضيفين",
                                        color = TextPrimary,
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6b. Organized Templates Menu ("أدوات وقوالب حسابي")
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MidnightSurface,
                    border = BorderStroke(1.dp, DividerPlum),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Text(
                            text = "أدوات وقوالب حسابي",
                            color = TextPrimary,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                        ProfileMenuRow("المستوى (الثروة • البث • حفلة مرحة)", Icons.Rounded.Shield, AmethystSecondary, "menu_levels") {
                            activeHubSheet = ProfileHubSheet.LEVELS
                        }
                        ProfileMenuRow("مركز المكافآت والمهام", Icons.Rounded.TaskAlt, GoldCoin, "menu_tasks") {
                            activeHubSheet = ProfileHubSheet.TASKS
                        }
                        ProfileMenuRow("استبدال النقاط إلى عملات", Icons.Rounded.SwapHoriz, CoralPrimary, "menu_exchange") {
                            activeHubSheet = ProfileHubSheet.EXCHANGE
                        }
                        ProfileMenuRow("مستوى الوكيل وقواعد التفاعل", Icons.Rounded.TrendingUp, CyanPk, "menu_agency_tier") {
                            activeHubSheet = ProfileHubSheet.AGENCY_TIER
                        }
                        ProfileMenuRow("الرسائل والإشعارات", Icons.Rounded.ChatBubbleOutline, CyanPk, "menu_messages") {
                            activeHubSheet = ProfileHubSheet.MESSAGES
                        }
                        ProfileMenuRow("سجل المشاهدة", Icons.Rounded.History, SunsetAccent, "menu_watch_history") {
                            activeHubSheet = ProfileHubSheet.WATCH_HISTORY
                        }
                        ProfileMenuRow("كود الاسترداد", Icons.Rounded.ConfirmationNumber, GoldSoft, "menu_redeem") {
                            activeHubSheet = ProfileHubSheet.REDEEM_CODE
                        }
                        ProfileMenuRow("مركز المساعدة (24h)", Icons.Rounded.HelpCenter, MintOnline, "menu_help") {
                            activeHubSheet = ProfileHubSheet.HELP_CENTER
                        }
                        ProfileMenuRow("الإعدادات", Icons.Rounded.Settings, TextSecondary, "menu_settings") {
                            activeHubSheet = ProfileHubSheet.SETTINGS
                        }
                    }
                }
            }

            // 7. Recent Gift History
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "سجل الهدايا الأخيرة",
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
                    )
                    if (giftLogs.isNotEmpty()) {
                        Text(
                            text = "${giftLogs.size} هدية",
                            style = MaterialTheme.typography.labelSmall.copy(color = CoralPrimary)
                        )
                    }
                }
            }

            if (giftLogs.isEmpty()) {
                item {
                    Surface(
                        color = MidnightSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, DividerPlum),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.Badge, contentDescription = null, tint = TextMuted, modifier = Modifier.size(28.dp))
                            Text(
                                text = "لم ترسل أي هدايا بعد. ادخل إلى أي غرفة بث وأرسل هديتك الأولى!",
                                color = TextSecondary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            } else {
                items(giftLogs.take(10), key = { it.id }) { log ->
                    Surface(
                        color = MidnightSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, DividerPlum.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(log.giftEmoji, style = MaterialTheme.typography.headlineMedium)
                                Column {
                                    Text(
                                        text = "${log.giftName} ×${log.combo} → ${log.recipientName}",
                                        color = TextPrimary,
                                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(log.roomTitle, color = TextSecondary, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                            }
                            Text("-${log.cost} 🪙", color = GoldCoin, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }

    if (activeHubSheet != null) {
        ProfileFeatureModalSheet(
            sheet = activeHubSheet!!,
            profile = profile,
            displayName = displayName,
            shortId = shortNumericId,
            following = following,
            giftLogs = giftLogs,
            selectedFrameId = selectedFrameId,
            onSelectFrame = { selectedFrameId = it },
            onOpenWallet = onOpenWallet,
            onGoLiveClick = onGoLiveClick,
            onOpenPartyRooms = onOpenPartyRooms,
            onOpenLeaderboard = onOpenLeaderboard,
            onClaimBonus = onClaimDailyBonus,
            bonusClaimedToday = bonusClaimedToday,
            displayCoinsBalance = displayCoinsBalance,
            onVirtualCoinsCredited = { delta -> sessionCreditedCoins += delta },
            onOpenSheet = { next -> activeHubSheet = next },
            onEditProfile = { showEditDialog = true },
            onSignOut = onSignOut,
            onDismiss = { activeHubSheet = null }
        )
    }

    if (showEditDialog) {
        var nameInput by remember { mutableStateOf(displayName) }
        var bioInput by remember { mutableStateOf(bio) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = MidnightSurface,
            title = { Text("تعديل الملف الشخصي", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { if (it.length <= 50) nameInput = it },
                        label = { Text("الاسم المعروض") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = bioInput,
                        onValueChange = { if (it.length <= 200) bioInput = it },
                        label = { Text("نبذة عنك") },
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(nameInput, bioInput, null)
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                ) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("إلغاء", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun ProfileMetric(label: String, value: Long) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = formatCompactNumber(value),
            color = TextPrimary,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
        )
        Text(
            text = label,
            color = TextSecondary,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
private fun QuickTileItem(
    label: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp)
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(25.dp)
                )
            }
            if (!badgeText.isNullOrBlank()) {
                Surface(
                    color = SunsetAccent,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.offset(x = 6.dp, y = (-5).dp)
                ) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = TextPrimary,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ProfileMenuRow(
    title: String,
    icon: ImageVector,
    tint: Color,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
        }
        Text(
            text = title,
            color = TextPrimary,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}
