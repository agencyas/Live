package com.example.ui.templates

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IdempotencyKeyFactory
import com.example.data.VirtualTxLedger
import com.example.data.VirtualTxType
import com.example.ui.theme.AmethystSecondary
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

/**
 * Template Name: RewardsTasksTemplate (قالب مركز المكافآت والمهام)
 * Uses IdempotencyKeyFactory to prevent duplicate claims for virtual reward tasks.
 */
private data class RewardTaskItem(
    val id: String,
    val primaryTab: Int, // 0 = نشاط, 1 = عادي
    val categoryKey: String,
    val title: String,
    val subtitle: String,
    val progress: Int,
    val target: Int,
    val rewardLabel: String,
    val accent: Color
)

@Composable
fun RewardsTasksTemplateContent(
    bonusClaimedToday: Boolean,
    giftsSentCount: Int,
    followingCount: Int,
    onClaimDailyBonus: () -> Unit,
    onGoLiveClick: () -> Unit,
    onOpenPartyRooms: () -> Unit
) {
    var primaryTab by remember { mutableIntStateOf(0) } // 0 = نشاط, 1 = عادي
    var selectedChip by remember { mutableStateOf("DAILY") }
    var lastClaimNotice by remember { mutableStateOf<String?>(null) }

    // Per-task pending idempotency keys & claimed state
    val claimedTaskKeys = remember { mutableStateMapOf<String, String>() }

    val chips = listOf(
        "DAILY" to "مهام يومية",
        "SOCIAL" to "تفاعلي",
        "FAN" to "نادي المعجبين",
        "PK" to "مهمة PK"
    )

    val allTasks = remember(bonusClaimedToday, giftsSentCount, followingCount) {
        listOf(
            RewardTaskItem("task_checkin", 0, "DAILY", "تسجيل الدخول اليومي", "افتح التطبيق واستلم هدية الترحيب", if (bonusClaimedToday) 1 else 0, 1, "+300 عملة", GoldCoin),
            RewardTaskItem("task_send_gift", 0, "DAILY", "أرسل هدية ترحيبية", "أرسل هدية داخل أي غرفة بث", giftsSentCount.coerceAtMost(3), 3, "+150 نقطة", CoralPrimary),
            RewardTaskItem("task_follow_host", 0, "SOCIAL", "تابع مضيفين جدد", "اكتشف غرف البث وتابع 3 مضيفين", followingCount.coerceAtMost(3), 3, "+120 نقطة", CyanPk),
            RewardTaskItem("task_party_chat", 0, "SOCIAL", "شارك في حفلة صوتية", "انضم إلى غرفة صوتية من 8 مقاعد", 1, 1, "+80 عملة", MintOnline),
            RewardTaskItem("task_fan_join", 1, "FAN", "انضم لنادي المعجبين", "ادعم مضيفك المفضل بشارة المتابعة", followingCount.coerceAtMost(1), 1, "+100 نقطة", AmethystSecondary),
            RewardTaskItem("task_pk_cheer", 1, "PK", "تشجيع تحدي PK", "ادعم فريقك خلال جولة PK", giftsSentCount.coerceAtMost(1), 1, "+200 عملة", CoralPrimary),
            RewardTaskItem("task_live_start", 1, "DAILY", "جرّب بدء بث مباشر", "افتح غرفة بث وتعرّف على أدوات المضيف", 0, 1, "+250 نقطة", CyanPk)
        )
    }

    val visibleTasks = remember(allTasks, primaryTab, selectedChip) {
        val tabList = allTasks.filter { it.primaryTab == primaryTab }
        val filtered = tabList.filter { it.categoryKey == selectedChip }
        if (filtered.isNotEmpty()) filtered else tabList
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    .background(GoldCoin.copy(alpha = 0.18f))
                    .border(1.dp, GoldCoin.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.TaskAlt, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(25.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "مركز المكافآت والمهام",
                    style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.ExtraBold)
                )
                Text(
                    text = "مهام ترفيهية يومية محمية بمفتاح Idempotency",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                )
            }
        }

        // Daily Virtual Reward Summary Card
        Surface(
            color = ElevatedPlum,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = GoldSoft, modifier = Modifier.size(28.dp))
                    Column {
                        Text("مكافآت اليوم الافتراضية", color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text("تم إنجاز ${allTasks.count { it.progress >= it.target }} من ${allTasks.size} مهمة", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                    }
                }
                Button(
                    onClick = {
                        val key = IdempotencyKeyFactory.create("daily")
                        if (VirtualTxLedger.recordOnce(key, VirtualTxType.DAILY_BONUS, "مكافأة الدخول اليومي", "+300 عملة")) {
                            onClaimDailyBonus()
                            lastClaimNotice = "تم استلام المكافأة اليومية • ${key.take(14)}…"
                        }
                    },
                    enabled = !bonusClaimedToday,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MintOnline, contentColor = ObsidianBg),
                    modifier = Modifier.height(48.dp).testTag("tasks_daily_bonus_button")
                ) {
                    Text(if (bonusClaimedToday) "تم" else "استلام", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }

        // Primary Tabs: نشاط | عادي
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(ElevatedPlum)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("نشاط", "عادي").forEachIndexed { idx, label ->
                val selected = primaryTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) CoralPrimary else Color.Transparent)
                        .clickable { primaryTab = idx }
                        .padding(vertical = 8.dp)
                        .testTag("tasks_primary_tab_$idx"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (selected) Color.White else TextSecondary,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // Sub-chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            items(chips, key = { it.first }) { (key, label) ->
                val active = selectedChip == key
                Surface(
                    color = if (active) CyanPk.copy(alpha = 0.22f) else MidnightSurface,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, if (active) CyanPk else DividerPlum),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { selectedChip = key }
                        .testTag("tasks_chip_$key")
                ) {
                    Text(
                        text = label,
                        color = if (active) CyanPk else TextSecondary,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        if (!lastClaimNotice.isNullOrBlank()) {
            Surface(
                color = MintOnline.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MintOnline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = lastClaimNotice!!,
                    color = MintOnline,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth().height(290.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(visibleTasks, key = { it.id }) { task ->
                val completed = task.progress >= task.target
                val alreadyClaimed = claimedTaskKeys.containsKey(task.id)
                val ratio = (task.progress.toFloat() / task.target.toFloat()).coerceIn(0f, 1f)

                Surface(
                    color = MidnightSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (alreadyClaimed) MintOnline.copy(alpha = 0.5f) else DividerPlum),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(task.title, color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold))
                                Surface(color = task.accent.copy(alpha = 0.18f), shape = RoundedCornerShape(50)) {
                                    Text(
                                        text = task.rewardLabel,
                                        color = task.accent,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(task.subtitle, color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    color = if (completed) MintOnline else task.accent,
                                    trackColor = DividerPlum,
                                    modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(50))
                                )
                                Text("${task.progress}/${task.target}", color = TextMuted, style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        if (alreadyClaimed) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "تم الاستلام", tint = MintOnline, modifier = Modifier.size(28.dp))
                        } else if (completed) {
                            Button(
                                onClick = {
                                    val key = claimedTaskKeys[task.id] ?: IdempotencyKeyFactory.create("task")
                                    if (VirtualTxLedger.recordOnce(key, VirtualTxType.TASK_CLAIM, task.title, task.rewardLabel)) {
                                        claimedTaskKeys[task.id] = key
                                        if (task.id == "task_checkin") onClaimDailyBonus()
                                        lastClaimNotice = "تم تسجيل مكافأة «${task.title}» (${task.rewardLabel}) بنجاح."
                                    }
                                },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = MintOnline, contentColor = ObsidianBg),
                                modifier = Modifier.height(48.dp).testTag("claim_${task.id}")
                            ) {
                                Text("استلام", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold))
                            }
                        } else {
                            Button(
                                onClick = {
                                    if (task.id == "task_live_start") onGoLiveClick() else onOpenPartyRooms()
                                },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = ElevatedPlum, contentColor = task.accent),
                                border = BorderStroke(1.dp, task.accent.copy(alpha = 0.55f)),
                                modifier = Modifier.height(48.dp).testTag("go_${task.id}")
                            ) {
                                Text("اذهب", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = "جميع المهام والمكافآت افتراضية للتسلية والتفاعل داخل التطبيق فقط.",
            color = TextMuted,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
