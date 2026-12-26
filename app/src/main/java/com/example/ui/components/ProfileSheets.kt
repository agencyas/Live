package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FollowEntry
import com.example.data.GiftLog
import com.example.data.UserProfile
import com.example.ui.theme.AmethystSecondary
import com.example.ui.theme.BrandGradient
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CyanPk
import com.example.ui.theme.DividerPlum
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MintOnline
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SunsetAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.templates.AgencyTierRulesTemplateContent
import com.example.ui.templates.HelpCenterTemplateContent
import com.example.ui.templates.LevelSystemTemplateContent
import com.example.ui.templates.MessagesTemplateContent
import com.example.ui.templates.RedeemCodeTemplateContent
import com.example.ui.templates.RewardsTasksTemplateContent
import com.example.ui.templates.SettingsTemplateContent
import com.example.ui.templates.StoreTemplateContent
import com.example.ui.templates.VirtualExchangeTemplateContent
import com.example.ui.templates.WatchHistoryTemplateContent
import com.example.ui.theme.TextSecondary

enum class ProfileHubSheet {
    VIP,
    STORE,
    FUN_ISLAND,
    INVITE,
    HONOR_LEVEL,
    FAN_CLUB,
    MEDALS,
    AGENT_HUB,
    HOST_REWARDS,
    SETTINGS,
    LEVELS,
    TASKS,
    EXCHANGE,
    MESSAGES,
    HELP_CENTER,
    WATCH_HISTORY,
    REDEEM_CODE,
    AGENCY_TIER
}

private data class StoreItem(
    val id: String,
    val name: String,
    val category: String,
    val emoji: String,
    val description: String,
    val accent: Color,
    val costCoins: Long
)

private val virtualStoreItems = listOf(
    StoreItem("frame_aurora", "إطار الشفق الملكي", "إطار صورة", "🌌", "هالة نيون متحركة حول صورتك الشخصية", AmethystSecondary, 600L),
    StoreItem("frame_gold", "إطار الذكرى الذهبي", "إطار صورة", "👑", "إطار فاخر بلون الذهب المتوهج", GoldCoin, 1200L),
    StoreItem("bubble_royal", "فقاعة الدردشة الملكية", "فقاعة رسالة", "💬", "تميّز رسائلك داخل غرف البث المباشر", CyanPk, 450L),
    StoreItem("entry_car", "دخولية السجادة الحمراء", "مؤثر دخول", "🏎️", "لافتة ترحيب خاصة عند دخول أي غرفة", CoralPrimary, 900L),
    StoreItem("badge_spark", "شارة نجم المجلس", "شارة", "✨", "شارة متألقة تظهر بجانب اسمك", MintOnline, 300L)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileFeatureModalSheet(
    sheet: ProfileHubSheet,
    profile: UserProfile?,
    displayName: String,
    shortId: String,
    following: List<FollowEntry>,
    giftLogs: List<GiftLog>,
    selectedFrameId: String,
    onSelectFrame: (String) -> Unit,
    onOpenWallet: () -> Unit,
    onGoLiveClick: () -> Unit,
    onOpenPartyRooms: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onClaimBonus: () -> Unit,
    bonusClaimedToday: Boolean,
    displayCoinsBalance: Long = profile?.coins ?: 0L,
    onVirtualCoinsCredited: (Long) -> Unit = {},
    onOpenSheet: (ProfileHubSheet) -> Unit = {},
    onEditProfile: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF140D22),
        contentColor = TextPrimary
    ) {
        when (sheet) {
            ProfileHubSheet.VIP -> VipBenefitsContent(
                currentLevel = profile?.level ?: 1L,
                selectedFrameId = selectedFrameId,
                onSelectFrame = {
                    onSelectFrame(it)
                    onDismiss()
                },
                onOpenWallet = {
                    onDismiss()
                    onOpenWallet()
                }
            )
            ProfileHubSheet.STORE -> StoreTemplateContent(
                coinsBalance = displayCoinsBalance,
                selectedFrameId = selectedFrameId,
                onSelectFrame = onSelectFrame,
                onOpenWallet = {
                    onDismiss()
                    onOpenWallet()
                }
            )
            ProfileHubSheet.FUN_ISLAND -> FunIslandSheetContent(
                bonusClaimedToday = bonusClaimedToday,
                onClaimBonus = onClaimBonus,
                onOpenPartyRooms = {
                    onDismiss()
                    onOpenPartyRooms()
                },
                onOpenLeaderboard = {
                    onDismiss()
                    onOpenLeaderboard()
                }
            )
            ProfileHubSheet.INVITE -> InviteFriendsSheetContent(
                displayName = displayName,
                shortId = shortId
            )
            ProfileHubSheet.HONOR_LEVEL,
            ProfileHubSheet.LEVELS -> LevelSystemTemplateContent(
                currentLevel = profile?.level ?: 1L,
                coinsBalance = displayCoinsBalance,
                diamondsBalance = profile?.diamonds ?: 0L,
                giftsSentCount = giftLogs.size
            )
            ProfileHubSheet.FAN_CLUB -> FanClubSheetContent(following = following)
            ProfileHubSheet.MEDALS -> MedalWallSheetContent(
                profile = profile,
                giftCount = giftLogs.size,
                followingCount = following.size
            )
            ProfileHubSheet.AGENT_HUB -> AgentDashboardSheetContent(
                shortId = shortId,
                level = profile?.level ?: 1L,
                diamonds = profile?.diamonds ?: 0L,
                coins = displayCoinsBalance,
                giftsSentCount = giftLogs.size,
                followingCount = following.size,
                bonusClaimedToday = bonusClaimedToday,
                initialTab = 0,
                onClaimBonus = onClaimBonus,
                onGoLive = {
                    onDismiss()
                    onGoLiveClick()
                },
                onOpenWallet = {
                    onDismiss()
                    onOpenWallet()
                },
                onOpenLeaderboard = {
                    onDismiss()
                    onOpenLeaderboard()
                },
                onOpenPartyRooms = {
                    onDismiss()
                    onOpenPartyRooms()
                },
                onOpenExchange = { onOpenSheet(ProfileHubSheet.EXCHANGE) },
                onOpenTasks = { onOpenSheet(ProfileHubSheet.TASKS) },
                onOpenAgencyTier = { onOpenSheet(ProfileHubSheet.AGENCY_TIER) }
            )
            ProfileHubSheet.HOST_REWARDS -> AgentDashboardSheetContent(
                shortId = shortId,
                level = profile?.level ?: 1L,
                diamonds = profile?.diamonds ?: 0L,
                coins = displayCoinsBalance,
                giftsSentCount = giftLogs.size,
                followingCount = following.size,
                bonusClaimedToday = bonusClaimedToday,
                initialTab = 2,
                onClaimBonus = onClaimBonus,
                onGoLive = {
                    onDismiss()
                    onGoLiveClick()
                },
                onOpenWallet = {
                    onDismiss()
                    onOpenWallet()
                },
                onOpenLeaderboard = {
                    onDismiss()
                    onOpenLeaderboard()
                },
                onOpenPartyRooms = {
                    onDismiss()
                    onOpenPartyRooms()
                },
                onOpenExchange = { onOpenSheet(ProfileHubSheet.EXCHANGE) },
                onOpenTasks = { onOpenSheet(ProfileHubSheet.TASKS) },
                onOpenAgencyTier = { onOpenSheet(ProfileHubSheet.AGENCY_TIER) }
            )
            ProfileHubSheet.SETTINGS -> SettingsTemplateContent(
                shortId = shortId,
                onEditProfile = {
                    onDismiss()
                    onEditProfile()
                },
                onSwitchAccount = {
                    onDismiss()
                    onSignOut()
                },
                onSignOut = {
                    onDismiss()
                    onSignOut()
                }
            )
            ProfileHubSheet.TASKS -> RewardsTasksTemplateContent(
                bonusClaimedToday = bonusClaimedToday,
                giftsSentCount = giftLogs.size,
                followingCount = following.size,
                onClaimDailyBonus = onClaimBonus,
                onGoLiveClick = {
                    onDismiss()
                    onGoLiveClick()
                },
                onOpenPartyRooms = {
                    onDismiss()
                    onOpenPartyRooms()
                }
            )
            ProfileHubSheet.EXCHANGE -> VirtualExchangeTemplateContent(
                diamondsBalance = profile?.diamonds ?: 0L,
                coinsBalance = displayCoinsBalance,
                onVirtualCoinsCredited = onVirtualCoinsCredited
            )
            ProfileHubSheet.MESSAGES -> MessagesTemplateContent(
                following = following,
                onOpenPartyRooms = {
                    onDismiss()
                    onOpenPartyRooms()
                }
            )
            ProfileHubSheet.HELP_CENTER -> HelpCenterTemplateContent()
            ProfileHubSheet.WATCH_HISTORY -> WatchHistoryTemplateContent(
                onOpenPartyRooms = {
                    onDismiss()
                    onOpenPartyRooms()
                }
            )
            ProfileHubSheet.REDEEM_CODE -> RedeemCodeTemplateContent(
                onVirtualCoinsCredited = onVirtualCoinsCredited
            )
            ProfileHubSheet.AGENCY_TIER -> AgencyTierRulesTemplateContent(
                currentScore = (profile?.diamonds ?: 0L) + displayCoinsBalance + ((profile?.level ?: 1L) * 500L)
            )
        }
    }
}

@Composable
private fun SheetHeader(title: String, subtitle: String, icon: ImageVector, tint: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(tint.copy(alpha = 0.18f))
                .border(1.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(26.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.ExtraBold))
            Text(subtitle, style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
        }
    }
}

@Composable
private fun VipBenefitsContent(
    currentLevel: Long,
    selectedFrameId: String,
    onSelectFrame: (String) -> Unit,
    onOpenWallet: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.Transparent,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF3E2B14), Color(0xFF6B4616), Color(0xFF281A38))
                    )
                )
                .border(1.dp, GoldCoin.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = GoldSoft, modifier = Modifier.size(28.dp))
                    Text("عضوية نبض VIP الافتراضية", color = GoldSoft, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold))
                }
                Text(
                    text = "مستواك الحالي: Lv.$currentLevel • استمتع بإطارات فاخرة وشارات تميّز ترفيهية داخل الغرف.",
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        val perks = listOf(
            Triple("👑", "إطار VIP الماسي حول الصورة", "frame_vip_anniv"),
            Triple("🌌", "إطار الشفق النيون", "frame_aurora"),
            Triple("🔥", "إطار النجم الذهبي", "frame_gold")
        )
        perks.forEach { (emoji, label, frameId) ->
            val active = selectedFrameId == frameId
            Surface(
                color = if (active) GoldCoin.copy(alpha = 0.16f) else ElevatedPlum,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (active) GoldCoin else DividerPlum),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelectFrame(frameId) }
                    .testTag("select_frame_$frameId")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(emoji, fontSize = 24.sp)
                        Column {
                            Text(label, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                            Text("معاينة فورية على صورتك", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Text(
                        text = if (active) "مفعّل ✓" else "تفعيل",
                        color = if (active) MintOnline else GoldCoin,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        Button(
            onClick = onOpenWallet,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = GoldCoin, contentColor = ObsidianBg),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Icon(Icons.Rounded.Diamond, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("شحن عملات افتراضية للمحفظة", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold))
        }
        Text(
            text = "جميع الامتيازات والعملات ترفيهية افتراضية داخل التطبيق فقط بدون أي قيمة مالية حقيقية.",
            color = TextMuted,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun StoreSheetContent(
    selectedFrameId: String,
    onSelectFrame: (String) -> Unit,
    onOpenWallet: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SheetHeader(
            title = "متجر الزينة والشارات",
            subtitle = "اختر إطارات ومؤثرات ترفيهية افتراضية لتزيين حسابك",
            icon = Icons.Rounded.Storefront,
            tint = MintOnline
        )

        LazyColumn(
            modifier = Modifier.fillMaxWidth().height(340.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(virtualStoreItems, key = { it.id }) { item ->
                val isEquipped = selectedFrameId == item.id
                Surface(
                    color = MidnightSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, if (isEquipped) item.accent else DividerPlum),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(item.accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(item.emoji, fontSize = 26.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(item.name, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                                Surface(color = item.accent.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                                    Text(
                                        text = item.category,
                                        color = item.accent,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(item.description, color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                            Text("${item.costCoins} عملة افتراضية • معاينة مجانية", color = GoldCoin, style = MaterialTheme.typography.labelSmall)
                        }
                        Button(
                            onClick = { onSelectFrame(item.id) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isEquipped) MintOnline else item.accent,
                                contentColor = ObsidianBg
                            ),
                            modifier = Modifier.height(40.dp)
                        ) {
                            Text(if (isEquipped) "مُجهّز" else "تجربة", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onOpenWallet,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("فتح محفظة العملات الافتراضية", color = GoldCoin)
        }
    }
}

@Composable
private fun FunIslandSheetContent(
    bonusClaimedToday: Boolean,
    onClaimBonus: () -> Unit,
    onOpenPartyRooms: () -> Unit,
    onOpenLeaderboard: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SheetHeader(
            title = "جزيرة المرح والترفيه",
            subtitle = "أنشطة يومية ومجالس تفاعلية بدون أي مراهنات مالية",
            icon = Icons.Rounded.AutoAwesome,
            tint = SunsetAccent
        )

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ElevatedPlum,
            border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("🎁 صندوق الترحيب اليومي", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                    Text("احصل على +300 عملة ترفيهية يومياً", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                }
                Button(
                    onClick = onClaimBonus,
                    enabled = !bonusClaimedToday,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MintOnline, contentColor = ObsidianBg)
                ) {
                    Text(if (bonusClaimedToday) "تم" else "استلام")
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                color = MidnightSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, AmethystSecondary.copy(alpha = 0.5f)),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenPartyRooms)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🎙️", fontSize = 28.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("حفلات صوتية", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                    Text("انضم لمجلس الآن", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                }
            }
            Surface(
                color = MidnightSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.5f)),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenLeaderboard)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🏆", fontSize = 28.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("لوحة الشرف", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                    Text("نجوم الأسبوع", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun InviteFriendsSheetContent(
    displayName: String,
    shortId: String
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    val inviteCode = "NABD-$shortId"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SheetHeader(
            title = "دعوة الأصدقاء",
            subtitle = "شارك آيدي الدعوة الخاص بك واستمتعوا بالبث المباشر معاً",
            icon = Icons.Rounded.Share,
            tint = CoralPrimary
        )

        Surface(
            color = ElevatedPlum,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("كود الدعوة الخاص بك", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                    Text(inviteCode, color = GoldCoin, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold))
                }
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(inviteCode))
                        copied = true
                    },
                    modifier = Modifier.testTag("copy_invite_code_button")
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Rounded.CheckCircle else Icons.Rounded.ContentCopy,
                        contentDescription = "نسخ كود الدعوة",
                        tint = if (copied) MintOnline else TextPrimary
                    )
                }
            }
        }

        Button(
            onClick = {
                val shareText = "انضم إليّ في تطبيق نبض لايف للبث المباشر والحفلات الصوتية! استخدم كود الدعوة: $inviteCode (من: $displayName)"
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                context.startActivity(Intent.createChooser(sendIntent, "مشاركة دعوة نبض لايف"))
            },
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("share_invite_button")
        ) {
            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("مشاركة الدعوة عبر التطبيقات", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
        }

        Text(
            text = "الدعوة للمتعة والمشاركة الاجتماعية داخل التطبيق ولا تتضمن أي مكافآت نقدية.",
            color = TextMuted,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun HonorLevelSheetContent(
    profile: UserProfile?,
    giftCount: Int,
    followingCount: Int
) {
    val level = (profile?.level ?: 1L).coerceAtLeast(1L)
    val xp = (giftCount * 40 + followingCount * 15 + (level.toInt() - 1) * 100)
    val nextTarget = ((xp / 200) + 1) * 200
    val progress = ((xp % 200) / 200f).coerceIn(0.08f, 1f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SheetHeader(
            title = "مستوى الشرف والخبرة",
            subtitle = "تقدّم في مستويات الشرف عبر التفاعل في الغرف وإرسال الهدايا الافتراضية",
            icon = Icons.Rounded.Shield,
            tint = AmethystSecondary
        )

        Surface(
            color = ElevatedPlum,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, AmethystSecondary.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("المستوى الحالي: Lv.$level", color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Text("$xp / $nextTarget XP", color = GoldCoin, style = MaterialTheme.typography.labelLarge)
                }
                LinearProgressIndicator(
                    progress = { progress },
                    color = AmethystSecondary,
                    trackColor = DividerPlum,
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50))
                )
            }
        }

        val tiers = listOf(
            Triple("Lv.1", "عضو واعد", "إمكانية الدردشة وإرسال الهدايا"),
            Triple("Lv.5", "نجم صاعد", "شارة متميزة بجانب الاسم"),
            Triple("Lv.10", "أمير المجلس", "إطار أرجواني متوهج في الغرف"),
            Triple("Lv.20", "أسطورة نبض", "ترحيب خاص عند الدخول")
        )
        tiers.forEach { (lv, name, perk) ->
            val unlocked = level >= lv.removePrefix("Lv.").toLong()
            Surface(
                color = if (unlocked) AmethystSecondary.copy(alpha = 0.14f) else MidnightSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (unlocked) AmethystSecondary.copy(alpha = 0.5f) else DividerPlum),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (unlocked) MintOnline else TextMuted
                    )
                    Column {
                        Text("$lv • $name", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                        Text(perk, color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun FanClubSheetContent(following: List<FollowEntry>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SheetHeader(
            title = "نادي المعجبين",
            subtitle = "المضيفون الذين تتابعهم وتدعمهم في نبض لايف",
            icon = Icons.Rounded.Favorite,
            tint = CoralPrimary
        )

        if (following.isEmpty()) {
            Surface(
                color = MidnightSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, DividerPlum),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = CoralPrimary, modifier = Modifier.size(38.dp))
                    Text("لم تنضم لأي نادي معجبين بعد", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                    Text("اضغط متابعة داخل أي غرفة بث ليظهر المضيف هنا", color = TextSecondary, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(280.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(following, key = { it.targetId }) { entry ->
                    Surface(
                        color = ElevatedPlum,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, DividerPlum),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GradientAvatar(name = entry.targetName, size = 44.dp, showLiveRing = true)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.targetName, color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                                Text("عضو داعم في نادي المعجبين", color = CoralPrimary, style = MaterialTheme.typography.labelSmall)
                            }
                            LevelBadge(level = entry.targetLevel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MedalWallSheetContent(
    profile: UserProfile?,
    giftCount: Int,
    followingCount: Int
) {
    val medals = listOf(
        Triple("🏅", "وسام الانضمام", true),
        Triple("🎁", "كريم الهدايا", giftCount >= 1),
        Triple("💖", "صديق المضيفين", followingCount >= 1),
        Triple("👑", "جامع العملات", (profile?.coins ?: 0L) >= 2000L),
        Triple("🔥", "سفير البث", (profile?.level ?: 1L) >= 5L),
        Triple("💎", "الماسة الملكية", (profile?.diamonds ?: 0L) >= 100L)
    )
    val earnedCount = medals.count { it.third }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SheetHeader(
            title = "حائط الميداليات",
            subtitle = "الأوسمة المكتسبة: $earnedCount من ${medals.size}",
            icon = Icons.Rounded.MilitaryTech,
            tint = SunsetAccent
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            medals.chunked(3).forEach { rowItems ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowItems.forEach { (emoji, label, unlocked) ->
                        Surface(
                            color = if (unlocked) ElevatedPlum else MidnightSurface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, if (unlocked) GoldCoin.copy(alpha = 0.6f) else DividerPlum),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(emoji, fontSize = 28.sp, color = if (unlocked) Color.Unspecified else TextMuted)
                                Text(
                                    text = label,
                                    color = if (unlocked) TextPrimary else TextMuted,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (unlocked) "مكتسبة" else "مقفلة",
                                    color = if (unlocked) MintOnline else TextMuted,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

