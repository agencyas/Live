package com.example.ui.templates

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.formatCompactNumber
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
 * Template Name: LevelSystemTemplate (قالب نظام المستويات)
 * Mirrors the 3-tab Level System from the uploaded screenshots:
 *  - Tab 0: مستوى الثروة (Wealth Level)
 *  - Tab 1: مستوى البث المباشر (Live Level)
 *  - Tab 2: حفلة مرحة (Fun Party Level)
 */
private data class LevelThresholdRow(
    val level: Int,
    val requirement: Long,
    val badgeColor: Color
)

private data class LevelPerk(
    val minLevel: Int,
    val title: String,
    val detail: String
)

private val wealthThresholds = listOf(
    LevelThresholdRow(1, 0L, MintOnline),
    LevelThresholdRow(2, 3_000L, MintOnline),
    LevelThresholdRow(3, 6_000L, MintOnline),
    LevelThresholdRow(4, 16_000L, MintOnline),
    LevelThresholdRow(5, 66_000L, GoldCoin),
    LevelThresholdRow(6, 166_000L, GoldCoin),
    LevelThresholdRow(7, 330_000L, GoldCoin),
    LevelThresholdRow(8, 500_000L, GoldCoin),
    LevelThresholdRow(9, 700_000L, GoldCoin),
    LevelThresholdRow(10, 1_000_000L, CoralPrimary),
    LevelThresholdRow(12, 1_300_000L, CoralPrimary),
    LevelThresholdRow(15, 2_600_000L, CoralPrimary),
    LevelThresholdRow(20, 6_500_000L, CyanPk)
)

private val liveThresholds = listOf(
    LevelThresholdRow(1, 0L, CyanPk),
    LevelThresholdRow(2, 2_000L, CyanPk),
    LevelThresholdRow(3, 5_000L, CyanPk),
    LevelThresholdRow(5, 20_000L, GoldCoin),
    LevelThresholdRow(8, 80_000L, GoldCoin),
    LevelThresholdRow(10, 150_000L, CoralPrimary),
    LevelThresholdRow(15, 450_000L, CoralPrimary),
    LevelThresholdRow(20, 900_000L, MintOnline)
)

private val funPartyThresholds = listOf(
    LevelThresholdRow(1, 0L, MintOnline),
    LevelThresholdRow(2, 1_500L, MintOnline),
    LevelThresholdRow(4, 8_000L, CyanPk),
    LevelThresholdRow(6, 25_000L, CyanPk),
    LevelThresholdRow(10, 90_000L, GoldCoin),
    LevelThresholdRow(15, 220_000L, CoralPrimary),
    LevelThresholdRow(20, 500_000L, CoralPrimary)
)

@Composable
fun LevelSystemTemplateContent(
    currentLevel: Long,
    coinsBalance: Long,
    diamondsBalance: Long,
    giftsSentCount: Int
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabMeta: Triple<String, Color, ImageVector> = when (selectedTab) {
        0 -> Triple("مستوى الثروة", CoralPrimary, Icons.Rounded.Star)
        1 -> Triple("مستوى البث المباشر", CyanPk, Icons.Rounded.Videocam)
        else -> Triple("حفلة مرحة", MintOnline, Icons.Rounded.SportsEsports)
    }
    val (tabTitle, accent, shieldIcon) = tabMeta

    val rows = when (selectedTab) {
        0 -> wealthThresholds
        1 -> liveThresholds
        else -> funPartyThresholds
    }
    val valueLabel = when (selectedTab) {
        0 -> "تكلفة ترقية العملات"
        1 -> "نقاط البث الترفيهية"
        else -> "خبرة الحفلات الصوتية"
    }
    val activeScore = when (selectedTab) {
        0 -> coinsBalance + (giftsSentCount * 250L)
        1 -> diamondsBalance + (currentLevel * 500L)
        else -> (giftsSentCount * 180L) + (currentLevel * 400L)
    }
    val nextThreshold = rows.firstOrNull { it.requirement > activeScore }?.requirement ?: rows.last().requirement
    val progress = if (nextThreshold <= 0L) 1f else (activeScore.toFloat() / nextThreshold.toFloat()).coerceIn(0.08f, 1f)

    val perks = remember(selectedTab) {
        when (selectedTab) {
            0 -> listOf(
                LevelPerk(1, "شارة الثروة الأساسية", "تظهر بجانب اسمك داخل كل غرفة"),
                LevelPerk(5, "لون رسالة مميز", "تمييز تعليقاتك في دردشة البث"),
                LevelPerk(10, "إطار دخول متوهج", "مؤثر بصري عند دخول غرف النخبة")
            )
            1 -> listOf(
                LevelPerk(1, "درع البث المباشر", "شارة المضيف النشط على البطاقة"),
                LevelPerk(5, "أولوية الظهور", "فرصة أعلى للظهور في قائمة شائع"),
                LevelPerk(10, "شارة البث الكريستالي", "لون متوهج حول اسم المضيف")
            )
            else -> listOf(
                LevelPerk(1, "عضوية الحفلات", "الصعود إلى مقاعد الصوت المفتوحة"),
                LevelPerk(5, "تأثير مايك نيون", "إضاءة متحركة أثناء التحدث"),
                LevelPerk(10, "تاج مضيف الحفلة", "وسام خاص لمشرفي الحفلات الصوتية")
            )
        }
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
                    .background(accent.copy(alpha = 0.18f))
                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = accent, modifier = Modifier.size(25.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "نظام المستويات",
                    style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.ExtraBold)
                )
                Text(
                    text = "مستوى الثروة • مستوى البث المباشر • حفلة مرحة",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                )
            }
        }

        // 3 Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(ElevatedPlum)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("مستوى الثروة", "البث المباشر", "حفلة مرحة").forEachIndexed { idx, label ->
                val selected = selectedTab == idx
                val tabColor = when (idx) {
                    0 -> CoralPrimary
                    1 -> CyanPk
                    else -> MintOnline
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) tabColor.copy(alpha = 0.28f) else Color.Transparent)
                        .border(1.dp, if (selected) tabColor else Color.Transparent, RoundedCornerShape(50))
                        .clickable { selectedTab = idx }
                        .padding(vertical = 8.dp)
                        .testTag("level_tab_$idx"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (selected) tabColor else TextSecondary,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }
            }
        }

        // Shield Summary Card
        Surface(
            color = Color.Transparent,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(accent.copy(alpha = 0.26f), ElevatedPlum, MidnightSurface)
                    )
                )
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.25f))
                            .border(2.dp, accent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(shieldIcon, contentDescription = tabTitle, tint = GoldSoft, modifier = Modifier.size(30.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("$tabTitle • Lv.$currentLevel", color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
                        Text("الرصيد النشط: ${formatCompactNumber(activeScore)} / ${formatCompactNumber(nextThreshold)}", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                    }
                }
                LinearProgressIndicator(
                    progress = { progress },
                    color = accent,
                    trackColor = DividerPlum,
                    modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(50))
                )
            }
        }

        // Perks Strip
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            perks.forEach { perk ->
                val unlocked = currentLevel >= perk.minLevel
                Surface(
                    color = if (unlocked) accent.copy(alpha = 0.14f) else MidnightSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (unlocked) accent.copy(alpha = 0.55f) else DividerPlum),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (unlocked) MintOnline else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Lv.${perk.minLevel}",
                            color = if (unlocked) GoldSoft else TextMuted,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold)
                        )
                        Text(
                            text = perk.title,
                            color = TextPrimary,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }
            }
        }

        // Threshold Table (mirrored from Poppo dark level table screenshot)
        Surface(
            color = MidnightSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, DividerPlum),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ElevatedPlum)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(valueLabel, color = TextSecondary, style = MaterialTheme.typography.labelLarge)
                    Text("مستوى", color = TextSecondary, style = MaterialTheme.typography.labelLarge)
                }
                LazyColumn(modifier = Modifier.fillMaxWidth().height(230.dp)) {
                    items(rows, key = { "${selectedTab}_${it.level}" }) { row ->
                        val reached = currentLevel >= row.level
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (reached) accent.copy(alpha = 0.08f) else Color.Transparent)
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatCompactNumber(row.requirement),
                                color = if (reached) GoldSoft else TextPrimary,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            Surface(
                                color = row.badgeColor,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "▲ ${row.level}",
                                    color = ObsidianBg,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 11.sp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.fillMaxWidth().height(1.dp).background(DividerPlum.copy(alpha = 0.45f)))
                    }
                }
            }
        }
    }
}
