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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FollowEntry
import com.example.ui.components.GradientAvatar
import com.example.ui.theme.AmethystSecondary
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CyanPk
import com.example.ui.theme.DividerPlum
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MintOnline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Template Name: MessagesTemplate (قالب الرسائل والإشعارات)
 * Mirrors the online strip + official notifications + conversation rows template.
 */
private data class OfficialNoticeRow(
    val id: String,
    val title: String,
    val preview: String,
    val timeLabel: String,
    val icon: ImageVector,
    val tint: Color,
    val unreadCount: Int
)

@Composable
fun MessagesTemplateContent(
    following: List<FollowEntry>,
    onOpenPartyRooms: () -> Unit
) {
    var selectedNoticeDetail by remember { mutableStateOf<String?>(null) }

    val officialNotices = remember(following.size) {
        listOf(
            OfficialNoticeRow(
                id = "sys",
                title = "رسائل النظام",
                preview = "مرحباً بك في نبض لايف! تم تحديث قوالب الحساب والمستويات.",
                timeLabel = "الآن",
                icon = Icons.Rounded.Campaign,
                tint = CoralPrimary,
                unreadCount = 1
            ),
            OfficialNoticeRow(
                id = "followers",
                title = "متابعون جدد",
                preview = if (following.isEmpty()) "تابع مضيفين جدد لتبدأ التواصل." else "تتابع حالياً ${following.size} من نجوم نبض لايف.",
                timeLabel = "اليوم",
                icon = Icons.Rounded.PersonAdd,
                tint = CyanPk,
                unreadCount = 0
            ),
            OfficialNoticeRow(
                id = "achievements",
                title = "تذكير الإنجاز",
                preview = "أكمل مهام اليوم لاستلام المكافآت الترفيهية الافتراضية.",
                timeLabel = "اليوم",
                icon = Icons.Rounded.EmojiEvents,
                tint = GoldCoin,
                unreadCount = 1
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, tint = CyanPk, modifier = Modifier.size(25.dp))
            Text(
                text = "الرسائل والإشعارات",
                style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.ExtraBold)
            )
        }

        // Online Avatars Strip
        Text("أصدقاء متصلون", color = TextSecondary, style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            val onlineNames = if (following.isNotEmpty()) following.map { it.targetName } else listOf("ليان", "سارة", "ماجد", "عمر", "ديما")
            items(onlineNames) { name ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.clickable(onClick = onOpenPartyRooms)
                ) {
                    Box {
                        GradientAvatar(name = name, size = 50.dp, showLiveRing = true)
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(MintOnline)
                                .border(2.dp, MidnightSurface, CircleShape)
                        )
                    }
                    Text(name, color = TextPrimary, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
            }
        }

        if (!selectedNoticeDetail.isNullOrBlank()) {
            Surface(
                color = ElevatedPlum,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, CyanPk.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = selectedNoticeDetail!!,
                    color = TextPrimary,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // Official Notifications
        LazyColumn(
            modifier = Modifier.fillMaxWidth().height(290.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(officialNotices, key = { it.id }) { notice ->
                Surface(
                    color = MidnightSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, DividerPlum),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { selectedNoticeDetail = "${notice.title}: ${notice.preview}" }
                        .testTag("msg_notice_${notice.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(notice.tint.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(notice.icon, contentDescription = null, tint = notice.tint, modifier = Modifier.size(23.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(notice.title, color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold))
                                Text(notice.timeLabel, color = TextMuted, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(notice.preview, color = TextSecondary, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        if (notice.unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(CoralPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${notice.unreadCount}", color = Color.White, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }

            if (following.isNotEmpty()) {
                items(following.take(5), key = { "dm_${it.targetId}" }) { entry ->
                    Surface(
                        color = ElevatedPlum,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, AmethystSecondary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenPartyRooms)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GradientAvatar(name = entry.targetName, size = 44.dp, showLiveRing = false)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.targetName, color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold))
                                Text("اضغط للدخول إلى غرف الحفلات المباشرة", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
