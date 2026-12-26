package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class ManagedHost(
    val id: String,
    val name: String,
    val hostCode: String,
    val isActive: Boolean
)

private data class DashboardToolCard(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

private data class HostTutorialCard(
    val id: String,
    val title: String,
    val duration: String,
    val summary: String,
    val accent: Color
)

/**
 * Unified 3-Tab Agent Dashboard implemented in Jetpack Compose:
 *  - Tab 0: البيانات (ملخص / تحليل المضيف / تحليل النقاط)
 *  - Tab 1: يدير (أدوات تحفيز المُضيف، إدارة المضيفين، وكيل مدعو، مكافآت المنصة)
 *  - Tab 2: المكافآت (ملخص النقاط، لائحة المتصدرين، أدوات كسب النقاط، دروس النجاح)
 *
 * Strictly entertainment/virtual points only — zero real-money withdrawals, salaries, or commissions.
 */
@Composable
fun AgentDashboardSheetContent(
    shortId: String,
    level: Long,
    diamonds: Long,
    coins: Long,
    giftsSentCount: Int,
    followingCount: Int,
    bonusClaimedToday: Boolean,
    initialTab: Int = 0,
    onClaimBonus: () -> Unit,
    onGoLive: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenPartyRooms: () -> Unit,
    onOpenExchange: () -> Unit = onOpenWallet,
    onOpenTasks: () -> Unit = onClaimBonus,
    onOpenAgencyTier: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    var mainTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    val managedHosts = remember { mutableStateListOf<ManagedHost>() }
    var invitedAgenciesCount by remember { mutableIntStateOf(0) }
    var showAddHostDialog by remember { mutableStateOf(false) }

    val agencyCode = "AG-$shortId"
    val tabLabels = listOf("البيانات", "يدير", "المكافآت")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CyanPk.copy(alpha = 0.18f))
                    .border(1.dp, CyanPk.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Groups, contentDescription = null, tint = CyanPk, modifier = Modifier.size(26.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "لوحة الوكيل والمضيفين",
                    style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.ExtraBold)
                )
                Text(
                    text = "رمز الوكالة: $agencyCode • المستوى Lv.$level",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                )
            }
            // Semicircular Agency Tier Badge (matches Agent screenshot header)
            val tierScore = diamonds + coins + (level * 500L)
            val tierLabel = when {
                tierScore >= 80_000L -> "S"
                tierScore >= 30_000L -> "A"
                tierScore >= 10_000L -> "B"
                tierScore >= 2_000L -> "C"
                else -> "D"
            }
            val tierProgress = ((tierScore % 20_000L) / 20_000f).coerceIn(0.18f, 1f)
            Surface(
                color = ElevatedPlum,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CyanPk.copy(alpha = 0.5f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenAgencyTier)
                    .testTag("agent_tier_gauge_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(30.dp)) {
                        Canvas(modifier = Modifier.size(28.dp)) {
                            drawArc(
                                color = DividerPlum,
                                startAngle = 150f,
                                sweepAngle = 240f,
                                useCenter = false,
                                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = CyanPk,
                                startAngle = 150f,
                                sweepAngle = 240f * tierProgress,
                                useCenter = false,
                                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Text(tierLabel, color = GoldSoft, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 10.sp))
                    }
                    Text("${(tierProgress * 100).toInt()}%", color = CyanPk, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                }
            }
        }

        // Main 3 Tabs: البيانات | يدير | المكافآت
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(ElevatedPlum)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabLabels.forEachIndexed { idx, label ->
                val selected = mainTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .then(
                            if (selected) Modifier.background(BrandGradient) else Modifier
                        )
                        .clickable { mainTab = idx }
                        .padding(vertical = 8.dp)
                        .testTag("agent_main_tab_$idx"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (selected) Color.White else TextSecondary,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }
            }
        }

        when (mainTab) {
            0 -> AgentDataTabContent(
                level = level,
                diamonds = diamonds,
                coins = coins,
                giftsSentCount = giftsSentCount,
                followingCount = followingCount,
                bonusClaimedToday = bonusClaimedToday,
                hostsCount = managedHosts.size,
                activeHostsCount = managedHosts.count { it.isActive },
                onAddHostClick = { showAddHostDialog = true },
                onGoLive = onGoLive
            )
            1 -> AgentManageTabContent(
                agencyCode = agencyCode,
                managedHosts = managedHosts,
                invitedAgenciesCount = invitedAgenciesCount,
                onAddHostClick = { showAddHostDialog = true },
                onToggleHostActive = { hostId ->
                    val idx = managedHosts.indexOfFirst { it.id == hostId }
                    if (idx >= 0) managedHosts[idx] = managedHosts[idx].copy(isActive = !managedHosts[idx].isActive)
                },
                onRemoveHost = { hostId -> managedHosts.removeAll { it.id == hostId } },
                onAgencyInviteSent = { invitedAgenciesCount++ },
                onGoLive = onGoLive,
                onOpenWallet = onOpenWallet,
                onOpenLeaderboard = onOpenLeaderboard
            )
            else -> AgentRewardsTabContent(
                level = level,
                diamonds = diamonds,
                coins = coins,
                giftsSentCount = giftsSentCount,
                bonusClaimedToday = bonusClaimedToday,
                onClaimBonus = onClaimBonus,
                onOpenWallet = onOpenWallet,
                onOpenLeaderboard = onOpenLeaderboard,
                onOpenPartyRooms = onOpenPartyRooms,
                onGoLive = onGoLive,
                onOpenExchange = onOpenExchange,
                onOpenTasks = onOpenTasks
            )
        }

        Text(
            text = "تنويه: لوحة الوكيل مخصصة لتنظيم البث والمجتمع ونقاط الترفيه الافتراضية داخل التطبيق فقط، دون رواتب أو سحب نقدي أو عمولات مالية حقيقية.",
            color = TextMuted,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }

    if (showAddHostDialog) {
        var hostNameInput by remember { mutableStateOf("") }
        var hostCodeInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddHostDialog = false },
            containerColor = MidnightSurface,
            title = { Text("إضافة مضيف إلى وكالتي", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = hostNameInput,
                        onValueChange = { if (it.length <= 40) hostNameInput = it },
                        label = { Text("اسم المضيف") },
                        singleLine = true,
                        modifier = Modifier.testTag("add_host_name_input")
                    )
                    OutlinedTextField(
                        value = hostCodeInput,
                        onValueChange = { if (it.length <= 16) hostCodeInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("آيدي المضيف (أرقام)") },
                        singleLine = true,
                        modifier = Modifier.testTag("add_host_id_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmedName = hostNameInput.trim()
                        val trimmedId = hostCodeInput.trim()
                        if (trimmedName.isNotEmpty() && trimmedId.isNotEmpty()) {
                            managedHosts.add(
                                0,
                                ManagedHost(
                                    id = "h_${System.currentTimeMillis()}_${managedHosts.size}",
                                    name = trimmedName,
                                    hostCode = trimmedId,
                                    isActive = true
                                )
                            )
                            showAddHostDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                    modifier = Modifier.testTag("confirm_add_host_button")
                ) { Text("إضافة") }
            },
            dismissButton = {
                TextButton(onClick = { showAddHostDialog = false }) { Text("إلغاء", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun AgentDataTabContent(
    level: Long,
    diamonds: Long,
    coins: Long,
    giftsSentCount: Int,
    followingCount: Int,
    bonusClaimedToday: Boolean,
    hostsCount: Int,
    activeHostsCount: Int,
    onAddHostClick: () -> Unit,
    onGoLive: () -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) }
    val subTabs = listOf("ملخص", "تحليل المضيف", "تحليل النقاط")

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Sub-tabs mirroring DataTabHostFragment
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            subTabs.forEachIndexed { idx, label ->
                val selected = subTab == idx
                Surface(
                    color = if (selected) CyanPk.copy(alpha = 0.22f) else MidnightSurface,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, if (selected) CyanPk else DividerPlum),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { subTab = idx }
                        .testTag("agent_data_subtab_$idx")
                ) {
                    Text(
                        text = label,
                        color = if (selected) CyanPk else TextSecondary,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                    )
                }
            }
        }

        when (subTab) {
            0 -> {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricBox("رصيد العملات", formatCompactNumber(coins), GoldCoin, Modifier.weight(1f))
                    MetricBox("رصيد النقاط", formatCompactNumber(diamonds), CoralPrimary, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricBox("مضيفي", "$hostsCount", CyanPk, Modifier.weight(1f))
                    MetricBox("الهدايا المرسلة", "$giftsSentCount", MintOnline, Modifier.weight(1f))
                }
                Surface(
                    color = ElevatedPlum,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, DividerPlum),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("تقدّم المستوى الحالي (Lv.$level)", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                            Text("متابَعون: $followingCount", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                        }
                        LinearProgressIndicator(
                            progress = { (((giftsSentCount * 20) + (followingCount * 10)) % 100 / 100f).coerceIn(0.12f, 1f) },
                            color = CoralPrimary,
                            trackColor = DividerPlum,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
                        )
                    }
                }
                // 7-Day Activity Line Chart (Compose Canvas)
                ActivityLineChartCard(
                    giftsSentCount = giftsSentCount,
                    followingCount = followingCount,
                    bonusClaimedToday = bonusClaimedToday
                )
            }
            1 -> {
                val activeRatio = if (hostsCount == 0) 0f else activeHostsCount.toFloat() / hostsCount.toFloat()
                HourlyGradeDonutCard(
                    hostsCount = hostsCount,
                    activeHostsCount = activeHostsCount
                )
                Surface(
                    color = ElevatedPlum,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, DividerPlum),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("نسبة نشاط المضيفين", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "النشطون: $activeHostsCount من أصل $hostsCount مضيف",
                            color = MintOnline,
                            style = MaterialTheme.typography.labelLarge
                        )
                        LinearProgressIndicator(
                            progress = { activeRatio.coerceIn(0f, 1f) },
                            color = MintOnline,
                            trackColor = DividerPlum,
                            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50))
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onAddHostClick,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("إضافة مضيف") }
                            OutlinedButton(
                                onClick = onGoLive,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, CyanPk),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) { Text("بدء بث", color = CyanPk) }
                        }
                    }
                }
            }
            else -> {
                val todayPoints = (if (bonusClaimedToday) 300L else 0L) + (giftsSentCount * 15L)
                val cumulative = diamonds + coins + (level * 100L)
                Surface(
                    color = ElevatedPlum,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BreakdownRow("نقاط اليوم الترفيهية", formatCompactNumber(todayPoints), MintOnline)
                        BreakdownRow("مكافأة الدخول اليومي", if (bonusClaimedToday) "تم استلام +300" else "جاهزة للاستلام", GoldCoin)
                        BreakdownRow("نقاط الهدايا التفاعلية", "${giftsSentCount * 15}", CoralPrimary)
                        BreakdownRow("إجمالي النقاط المتراكمة", formatCompactNumber(cumulative), TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun AgentManageTabContent(
    agencyCode: String,
    managedHosts: List<ManagedHost>,
    invitedAgenciesCount: Int,
    onAddHostClick: () -> Unit,
    onToggleHostActive: (String) -> Unit,
    onRemoveHost: (String) -> Unit,
    onAgencyInviteSent: () -> Unit,
    onGoLive: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenLeaderboard: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var agencyCodeCopied by remember { mutableStateOf(false) }
    var boostNotice by remember { mutableStateOf<String?>(null) }

    val boostTools = remember {
        listOf(
            DashboardToolCard("go_live", "بث فوري", "ابدأ غرفة مباشرة الآن", Icons.Rounded.Videocam, CoralPrimary),
            DashboardToolCard("announce", "إعلان حفلة", "نسخ رسالة دعوة جاهزة", Icons.Rounded.Campaign, GoldCoin),
            DashboardToolCard("pk_boost", "تحدي PK", "استعراض لوحة الصدارة", Icons.Rounded.Bolt, CyanPk),
            DashboardToolCard("tips", "نصائح التفاعل", "طرق رفع تفاعل الغرفة", Icons.Rounded.Star, AmethystSecondary)
        )
    }

    val activeHostsCount = managedHosts.count { it.isActive }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("أدوات تحفيز المُضيف", color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth().testTag("host_boost_tools_row")
        ) {
            items(boostTools, key = { it.id }) { tool ->
                Surface(
                    color = ElevatedPlum,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, tool.accent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .width(136.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            when (tool.id) {
                                "go_live" -> onGoLive()
                                "announce" -> {
                                    clipboard.setText(AnnotatedString("🎉 انضموا لحفلتي المباشرة الآن في نبض لايف! كود الوكالة: $agencyCode"))
                                    boostNotice = "تم نسخ نص دعوة الحفلة لمشاركته في غرفك!"
                                }
                                "pk_boost" -> onOpenLeaderboard()
                                "tips" -> boostNotice = "نصيحة: ثبّت موعداً يومياً للحفلة الصوتية وشغّل هدايا الحظ لزيادة التفاعل."
                            }
                        }
                        .testTag("boost_tool_${tool.id}")
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(tool.accent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(tool.icon, contentDescription = tool.title, tint = tool.accent, modifier = Modifier.size(21.dp))
                        }
                        Text(tool.title, color = TextPrimary, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1)
                        Text(tool.subtitle, color = TextSecondary, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
            }
        }

        if (!boostNotice.isNullOrBlank()) {
            Surface(
                color = MintOnline.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MintOnline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = boostNotice!!,
                    color = MintOnline,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        Text("إدارة المضيفين", color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))

        Surface(
            color = ElevatedPlum,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, DividerPlum),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("مضيفي", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                        Text("${managedHosts.size}", color = TextPrimary, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("المضيفون النشطون", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                        Text("$activeHostsCount", color = MintOnline, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold))
                    }
                    Button(
                        onClick = onAddHostClick,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                        modifier = Modifier.height(48.dp).testTag("agent_add_host_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("إضافة مضيف", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp))
                    }
                }

                if (managedHosts.isEmpty()) {
                    Text(
                        text = "لم تُضف مضيفين بعد. اضغط «إضافة مضيف» لتنظيم فريقك داخل التطبيق.",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp)
                    )
                } else {
                    managedHosts.forEach { host ->
                        Surface(
                            color = MidnightSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (host.isActive) MintOnline.copy(alpha = 0.45f) else DividerPlum),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                GradientAvatar(name = host.name, size = 38.dp, showLiveRing = host.isActive)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(host.name, color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                                    Text("ID: ${host.hostCode}", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                                }
                                TextButton(onClick = { onToggleHostActive(host.id) }) {
                                    Text(
                                        text = if (host.isActive) "نشط" else "متوقف",
                                        color = if (host.isActive) MintOnline else TextMuted,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                                IconButton(onClick = { onRemoveHost(host.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "إزالة المضيف", tint = TextMuted, modifier = Modifier.size(19.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Invited Agency Card
        Surface(
            color = ElevatedPlum,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, AmethystSecondary.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "وكيل مدعو: $invitedAgenciesCount  |  وكالتي: 1",
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    )
                    Text("رمز الوكالة: $agencyCode", color = GoldCoin, style = MaterialTheme.typography.labelSmall)
                }
                Row {
                    IconButton(onClick = {
                        clipboard.setText(AnnotatedString(agencyCode))
                        agencyCodeCopied = true
                    }) {
                        Icon(
                            imageVector = if (agencyCodeCopied) Icons.Rounded.CheckCircle else Icons.Rounded.ContentCopy,
                            contentDescription = "نسخ رمز الوكالة",
                            tint = if (agencyCodeCopied) MintOnline else TextPrimary
                        )
                    }
                    IconButton(onClick = {
                        onAgencyInviteSent()
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "انضم إلى وكالتي في تطبيق نبض لايف! رمز الوكالة: $agencyCode")
                        }
                        context.startActivity(Intent.createChooser(intent, "دعوة وكيل إلى نبض لايف"))
                    }) {
                        Icon(Icons.Rounded.Share, contentDescription = "دعوة وكيل", tint = CyanPk)
                    }
                }
            }
        }

        // Platform Milestones
        Text("مكافآت المنصة", color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
        listOf(
            Triple("وسام الترحيب", "أضف أول مضيف إلى فريقك", managedHosts.isNotEmpty()),
            Triple("نجم الفريق", "فعّل 3 مضيفين نشطين داخل الوكالة", activeHostsCount >= 3),
            Triple("درع الوكالة", "ادعُ وكيلاً باستخدام رمزك الخاص", invitedAgenciesCount >= 1)
        ).forEach { (title, desc, unlocked) ->
            Surface(
                color = if (unlocked) GoldCoin.copy(alpha = 0.14f) else MidnightSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (unlocked) GoldCoin.copy(alpha = 0.6f) else DividerPlum),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (unlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (unlocked) GoldCoin else TextMuted
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, color = TextPrimary, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        Text(desc, color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                    }
                    Text(
                        text = if (unlocked) "مكتسبة" else "قريباً",
                        color = if (unlocked) MintOnline else TextMuted,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onOpenWallet,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.55f)),
                modifier = Modifier.weight(1f).height(48.dp)
            ) { Text("شحن العملات", color = GoldCoin) }
            OutlinedButton(
                onClick = onOpenLeaderboard,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, CyanPk.copy(alpha = 0.55f)),
                modifier = Modifier.weight(1f).height(48.dp)
            ) { Text("الترتيب", color = CyanPk) }
        }
    }
}

@Composable
private fun AgentRewardsTabContent(
    level: Long,
    diamonds: Long,
    coins: Long,
    giftsSentCount: Int,
    bonusClaimedToday: Boolean,
    onClaimBonus: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenPartyRooms: () -> Unit,
    onGoLive: () -> Unit,
    onOpenExchange: () -> Unit,
    onOpenTasks: () -> Unit
) {
    var expandedTutorialId by remember { mutableStateOf<String?>(null) }
    val earnedTodayPoints = (if (bonusClaimedToday) 300L else 0L) + (giftsSentCount * 15L)
    val cumulativeVirtualPoints = diamonds + coins + (level * 100L)

    val earnTools = remember {
        listOf(
            DashboardToolCard("live", "بث مباشر", "اجمع نقاط التفاعل", Icons.Rounded.Videocam, CoralPrimary),
            DashboardToolCard("party", "حفلات صوتية", "تفاعل 8 مقاعد", Icons.Rounded.Groups, AmethystSecondary),
            DashboardToolCard("daily", "المكافأة اليومية", "+300 عملة افتراضية", Icons.Rounded.Star, GoldCoin),
            DashboardToolCard("rank", "لوحة الشرف", "نجوم الشهر", Icons.Rounded.EmojiEvents, CyanPk)
        )
    }

    val tutorials = remember {
        listOf(
            HostTutorialCard("tut_1", "كيف تضاعف تفاعل غرفتك المباشرة؟", "دليل سريع • 2 دقيقة", "اختر عنواناً جذاباً، استخدم إضاءة غرفة مناسبة، ورحّب بكل مشاهد جديد بالاسم لتشجيع المحادثة والقلوب.", CoralPrimary),
            HostTutorialCard("tut_2", "تنظيم حفلة صوتية من 8 مقاعد", "دليل المضيف • 3 دقائق", "ادعُ أصدقاءك إلى المقاعد المفتوحة وعيّن موضوعاً مشتركاً لزيادة التفاعل وبقاء المستمعين.", CyanPk),
            HostTutorialCard("tut_3", "أسرار تحديات PK المشوّقة", "دليل التحدي • 2 دقيقة", "تعاون مع مضيف آخر وابدأ جولة PK من 3 دقائق مع تشجيع المتابعين باستخدام الهدايا الافتراضية وهدايا الحظ.", GoldCoin)
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            color = ElevatedPlum,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("مكتسبة اليوم", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                        Text(formatCompactNumber(earnedTodayPoints), color = MintOnline, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("رصيد النقاط", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                        Text(formatCompactNumber(diamonds), color = GoldCoin, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold))
                    }
                    Button(
                        onClick = onOpenExchange,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                        modifier = Modifier.height(48.dp).testTag("exchange_points_button")
                    ) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("استبدال", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp))
                    }
                }
                Surface(color = MidnightSurface, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("مجموع النقاط الترفيهية المتراكمة", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                        Text(formatCompactNumber(cumulativeVirtualPoints), color = TextPrimary, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold))
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(124.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, GoldCoin.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                .clickable(onClick = onOpenLeaderboard)
                .testTag("monthly_leaderboard_banner")
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_stage_banner),
                contentDescription = "قائمة المتصدرين لدعوة الوكيل الشهرية",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.horizontalGradient(listOf(ObsidianBg.copy(alpha = 0.90f), ObsidianBg.copy(alpha = 0.55f), Color.Transparent)))
            )
            Column(modifier = Modifier.align(Alignment.CenterStart).padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(color = GoldCoin, shape = RoundedCornerShape(50)) {
                    Text(
                        text = "التحدي الشهري",
                        color = ObsidianBg,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Text("قائمة المتصدرين لنجوم الوكالة", color = Color.White, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("اضغط لعرض ترتيب المضيفين والداعمين", color = GoldSoft, style = MaterialTheme.typography.labelSmall)
            }
        }

        Text("أدوات كسب النقاط الترفيهية", color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            items(earnTools, key = { it.id }) { tool ->
                Surface(
                    color = ElevatedPlum,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, tool.accent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .width(136.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            when (tool.id) {
                                "live" -> onGoLive()
                                "party" -> onOpenPartyRooms()
                                "daily" -> onOpenTasks()
                                "rank" -> onOpenLeaderboard()
                            }
                        }
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(tool.accent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(tool.icon, contentDescription = tool.title, tint = tool.accent, modifier = Modifier.size(21.dp))
                        }
                        Text(tool.title, color = TextPrimary, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1)
                        Text(tool.subtitle, color = TextSecondary, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
            }
        }

        Text("دروس ونصائح النجاح", color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))

        tutorials.forEach { tutorial ->
            val expanded = expandedTutorialId == tutorial.id
            Surface(
                color = MidnightSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (expanded) tutorial.accent.copy(alpha = 0.65f) else DividerPlum),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { expandedTutorialId = if (expanded) null else tutorial.id }
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(tutorial.accent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = tutorial.accent, modifier = Modifier.size(24.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tutorial.title, color = TextPrimary, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            Text(tutorial.duration, color = tutorial.accent, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    if (expanded) {
                        Text(tutorial.summary, color = TextSecondary, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp))
                    }
                }
            }
        }

        Button(
            onClick = onGoLive,
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth().height(50.dp).background(BrandGradient, RoundedCornerShape(50)),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
        ) {
            Text("ابدأ بثاً الآن واكسب النقاط", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
private fun MetricBox(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        color = ElevatedPlum,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, color = TextSecondary, style = MaterialTheme.typography.labelSmall)
            Text(value, color = accent, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold))
        }
    }
}

@Composable
private fun BreakdownRow(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        Text(value, color = color, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold))
    }
}

@Composable
private fun ActivityLineChartCard(
    giftsSentCount: Int,
    followingCount: Int,
    bonusClaimedToday: Boolean
) {
    val points = remember(giftsSentCount, followingCount, bonusClaimedToday) {
        val today = (if (bonusClaimedToday) 3f else 1f) + giftsSentCount * 0.8f + followingCount * 0.5f
        listOf(1.2f, 2.0f, 1.5f, 3.1f, 2.6f, 3.8f, today.coerceAtLeast(1.5f))
    }
    val maxVal = (points.maxOrNull() ?: 4f).coerceAtLeast(1f)

    Surface(
        color = MidnightSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, CyanPk.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("مؤشر النشاط (آخر 7 أيام)", color = TextPrimary, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                Text("تحديث فوري", color = CyanPk, style = MaterialTheme.typography.labelSmall)
            }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
            ) {
                val stepX = if (points.size > 1) size.width / (points.size - 1) else size.width
                val linePath = Path()
                points.forEachIndexed { i, v ->
                    val x = i * stepX
                    val y = size.height - ((v / maxVal) * (size.height * 0.82f)) - 8.dp.toPx()
                    if (i == 0) linePath.moveTo(x, y) else linePath.lineTo(x, y)
                }
                // Grid lines
                repeat(3) { row ->
                    val gy = (row + 1) * (size.height / 4f)
                    drawLine(
                        color = DividerPlum.copy(alpha = 0.55f),
                        start = Offset(0f, gy),
                        end = Offset(size.width, gy),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                drawPath(
                    path = linePath,
                    color = CyanPk,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
                points.forEachIndexed { i, v ->
                    val x = i * stepX
                    val y = size.height - ((v / maxVal) * (size.height * 0.82f)) - 8.dp.toPx()
                    drawCircle(color = GoldSoft, radius = 4.dp.toPx(), center = Offset(x, y))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("س", "ح", "ن", "ث", "ر", "خ", "اليوم").forEach { day ->
                    Text(day, color = TextMuted, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp))
                }
            }
        }
    }
}

@Composable
private fun HourlyGradeDonutCard(
    hostsCount: Int,
    activeHostsCount: Int
) {
    val grades = listOf("S", "A", "B", "C", "D", "E", "F")
    var selectedGrade by remember { mutableStateOf("S") }
    val segmentColors = listOf(
        Color(0xFF4F46E5),
        Color(0xFF6366F1),
        Color(0xFF00D4FF),
        Color(0xFF22E58B),
        Color(0xFFFFB800),
        Color(0xFFFF7A45),
        Color(0xFFFF3B7F)
    )
    val selectedPercent = if (hostsCount == 0) 0 else ((activeHostsCount * 100) / hostsCount).coerceIn(0, 100)

    Surface(
        color = MidnightSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, DividerPlum),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("توزيع الدرجات بالساعة", color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Text("$selectedGrade: $selectedPercent%", color = CyanPk, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }

            // S / A / B / C / D / E / F selector chips matching screenshot
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                grades.forEachIndexed { idx, g ->
                    val active = selectedGrade == g
                    Surface(
                        color = if (active) segmentColors[idx] else ElevatedPlum,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedGrade = g }
                            .testTag("donut_grade_$g")
                    ) {
                        Text(
                            text = g,
                            color = if (active) Color.White else TextSecondary,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                }
            }

            // Donut Ring Chart
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(144.dp)) {
                Canvas(modifier = Modifier.size(128.dp)) {
                    val strokeWidth = 22.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                    val sweep = 360f / segmentColors.size
                    segmentColors.forEachIndexed { i, col ->
                        val isHighlighted = grades[i] == selectedGrade
                        drawArc(
                            color = col.copy(alpha = if (isHighlighted) 1f else 0.35f),
                            startAngle = -90f + (i * sweep),
                            sweepAngle = sweep - 4f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(diameter, diameter),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$activeHostsCount", color = TextPrimary, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold))
                    Text("رقم", color = TextMuted, style = MaterialTheme.typography.labelSmall)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricBox("اليوم", "$activeHostsCount", CyanPk, Modifier.weight(1f))
                MetricBox("أمس", "$hostsCount", GoldCoin, Modifier.weight(1f))
                MetricBox("نفس اليوم", "$hostsCount", AmethystSecondary, Modifier.weight(1f))
            }
        }
    }
}

