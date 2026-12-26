package com.example.ui.templates

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.HelpCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IdempotencyKeyFactory
import com.example.data.NabdCatalog
import com.example.data.VirtualTxLedger
import com.example.data.VirtualTxType
import com.example.ui.components.GradientAvatar
import com.example.ui.components.formatCompactNumber
import com.example.ui.theme.AmethystSecondary
import com.example.ui.theme.BrandGradient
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

/**
 * Template Name: HelpCenterTemplate (قالب مركز المساعدة)
 */
@Composable
fun HelpCenterTemplateContent() {
    val scroll = rememberScrollState()
    var expandedIndex by remember { mutableStateOf<Int?>(0) }

    val faqs = listOf(
        "كيف أستلم عملات افتراضية يومياً؟" to "يمكنك استلام المكافأة اليومية من تبويب «أنا» أو من «مركز المكافآت والمهام» مرة واحدة يومياً.",
        "كيف أستبدل النقاط إلى عملات؟" to "افتح شاشة «استبدال النقاط إلى عملات» وأدخل رمز التحقق؛ جميع العمليات محمية بمفتاح Idempotency لمنع التكرار.",
        "كيف أغيّر إطار الصورة الشخصية؟" to "ادخل إلى «المتجر» واختر فئة «إطار الصورة الرمزية» واضغط «تجهيز» ليظهر الإطار فوراً حول صورتك.",
        "هل توجد معاملات مالية حقيقية؟" to "لا. نبض لايف منصة ترفيهية واجتماعية تعتمد على عملات ونقاط افتراضية داخل التطبيق فقط بدون أي سحب نقدي."
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scroll)
            .padding(horizontal = 18.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Rounded.HelpCenter, contentDescription = null, tint = MintOnline, modifier = Modifier.size(26.dp))
            Column {
                Text("مركز المساعدة (24h)", style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.ExtraBold))
                Text("الأسئلة الشائعة وإرشادات الاستخدام", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
            }
        }

        faqs.forEachIndexed { idx, (q, a) ->
            val open = expandedIndex == idx
            Surface(
                color = MidnightSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (open) MintOnline.copy(alpha = 0.5f) else DividerPlum),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { expandedIndex = if (open) null else idx }
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(q, color = TextPrimary, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                        Icon(
                            imageVector = if (open) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = TextSecondary
                        )
                    }
                    if (open) {
                        Text(a, color = TextSecondary, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp))
                    }
                }
            }
        }

        Surface(
            color = ElevatedPlum,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CyanPk.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = CyanPk, modifier = Modifier.size(28.dp))
                Column {
                    Text("دعم المجتمع متاح دائماً", color = TextPrimary, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    Text("احفظ الآيدي الخاص بك عند التواصل للاستفسار عن الحساب أو الغرف.", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

/**
 * Template Name: WatchHistoryTemplate (قالب سجل المشاهدة)
 */
@Composable
fun WatchHistoryTemplateContent(
    onOpenPartyRooms: () -> Unit
) {
    val rooms = remember { NabdCatalog.featuredShowcaseRooms.take(5) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Rounded.History, contentDescription = null, tint = SunsetAccent, modifier = Modifier.size(26.dp))
            Text("سجل المشاهدة", style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.ExtraBold))
        }

        rooms.forEach { room ->
            Surface(
                color = MidnightSurface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, DividerPlum),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenPartyRooms)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GradientAvatar(name = room.hostName, size = 46.dp, showLiveRing = true)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(room.title, color = TextPrimary, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1)
                        Text("${room.hostName} • ${formatCompactNumber(room.viewerCount)} مشاهد", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                    }
                    Surface(color = CoralPrimary.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                        Text(
                            text = if (room.roomType == "PARTY") "حفلة" else "مباشر",
                            color = CoralPrimary,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Template Name: RedeemCodeTemplate (قالب كود الاسترداد)
 * Protected by IdempotencyKeyFactory to avoid duplicate virtual code redemptions.
 */
@Composable
fun RedeemCodeTemplateContent(
    onVirtualCoinsCredited: (Long) -> Unit = {}
) {
    var codeInput by remember { mutableStateOf("") }
    var pendingRedeemKey by remember { mutableStateOf<String?>(null) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(26.dp))
            Column {
                Text("كود الاسترداد", style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.ExtraBold))
                Text("استبدل أكواد الهدايا الترفيهية الافتراضية", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
            }
        }

        Surface(
            color = MidnightSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, DividerPlum),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { codeInput = it.uppercase().take(20) },
                    label = { Text("أدخل الكود (مثال: NABD2026)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("redeem_code_input")
                )
                Text(
                    text = "أكواد تجريبية افتراضية: NABD2026 • VIPGIFT",
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        if (!statusText.isNullOrBlank()) {
            Surface(
                color = if (isError) LiveCrimson.copy(alpha = 0.14f) else MintOnline.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, (if (isError) LiveCrimson else MintOnline).copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = statusText!!,
                    color = if (isError) LiveCrimson else MintOnline,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                )
            }
        }

        Button(
            onClick = {
                val normalized = codeInput.trim().uppercase()
                val reward = when (normalized) {
                    "NABD2026" -> 500L
                    "VIPGIFT" -> 300L
                    else -> 0L
                }
                if (reward <= 0L) {
                    isError = true
                    statusText = "الكود غير صالح. جرّب NABD2026 أو VIPGIFT."
                } else {
                    val key = pendingRedeemKey ?: "redeem-$normalized".also { pendingRedeemKey = it }
                    val uniqueAttemptKey = "${key}-${IdempotencyKeyFactory.create("rc").takeLast(6)}"
                    if (VirtualTxLedger.isProcessed("redeem_used_$normalized")) {
                        isError = true
                        statusText = "تم استخدام هذا الكود مسبقاً في هذه الجلسة."
                    } else if (VirtualTxLedger.recordOnce("redeem_used_$normalized", VirtualTxType.REDEEM_CODE, "كود $normalized", "+$reward عملة")) {
                        onVirtualCoinsCredited(reward)
                        isError = false
                        statusText = "تم استرداد +$reward عملة افتراضية! ($uniqueAttemptKey)"
                        codeInput = ""
                        pendingRedeemKey = null
                    }
                }
            },
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(BrandGradient, RoundedCornerShape(50))
                .testTag("redeem_submit_button")
        ) {
            Text("تفعيل الكود", color = Color.White, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
        }
    }
}

/**
 * Template Name: AgencyTierRulesTemplate (قالب مستوى الوكيل وقواعده)
 * Mirrors the semicircular gauge + D/C/B/A/S engagement tier table screenshot.
 * Purely virtual engagement tiers — zero real-money commissions or salaries.
 */
@Composable
fun AgencyTierRulesTemplateContent(
    currentScore: Long
) {
    val scroll = rememberScrollState()
    val tiers = listOf(
        Triple("D", 0L, 1.0f),
        Triple("C", 2_000L, 1.2f),
        Triple("B", 10_000L, 1.4f),
        Triple("A", 30_000L, 1.6f),
        Triple("S", 80_000L, 2.0f)
    )
    val currentTier = tiers.lastOrNull { currentScore >= it.second } ?: tiers.first()
    val nextTier = tiers.firstOrNull { currentScore < it.second }
    val progress = if (nextTier == null) 1f else (currentScore.toFloat() / nextTier.second.toFloat()).coerceIn(0.08f, 1f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scroll)
            .padding(horizontal = 18.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = CyanPk, modifier = Modifier.size(26.dp))
            Text("مستوى الوكيل وقواعد التفاعل", style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.ExtraBold))
        }

        // Semicircular Gauge Card
        Surface(
            color = ElevatedPlum,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, CyanPk.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(width = 190.dp, height = 110.dp)) {
                    Canvas(modifier = Modifier.size(width = 180.dp, height = 100.dp)) {
                        val stroke = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                        val arcSize = Size(size.width - 20.dp.toPx(), (size.width - 20.dp.toPx()))
                        val topLeft = Offset(10.dp.toPx(), 10.dp.toPx())
                        drawArc(
                            color = DividerPlum,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = stroke
                        )
                        drawArc(
                            color = CyanPk,
                            startAngle = 180f,
                            sweepAngle = 180f * progress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = stroke
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 26.dp)) {
                        Text(currentTier.first, color = GoldSoft, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold))
                        Text("${(progress * 100).toInt()}%", color = CyanPk, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
                Text(
                    text = if (nextTier != null) "المطلوب للترقية إلى (${nextTier.first}): ${formatCompactNumber(nextTier.second - currentScore)} نقطة" else "وصلت إلى أعلى مستوى (S)!",
                    color = TextSecondary,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        // Tier Table (D / C / B / A / S)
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
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("المستوى", color = TextSecondary, style = MaterialTheme.typography.labelLarge)
                    Text("نقاط النشاط (30 يوماً)", color = TextSecondary, style = MaterialTheme.typography.labelLarge)
                    Text("معامل الشارة", color = TextSecondary, style = MaterialTheme.typography.labelLarge)
                }
                tiers.forEach { (tier, req, mult) ->
                    val active = tier == currentTier.first
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (active) CyanPk.copy(alpha = 0.14f) else Color.Transparent)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (active) GoldCoin else ElevatedPlum,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = tier,
                                color = if (active) ObsidianBg else TextPrimary,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                            )
                        }
                        Text(formatCompactNumber(req), color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                        Text("×$mult XP", color = MintOnline, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                    Spacer(modifier = Modifier.fillMaxWidth().height(1.dp).background(DividerPlum.copy(alpha = 0.45f)))
                }
            }
        }

        Surface(
            color = MidnightSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, DividerPlum),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("قواعد التقييم الافتراضي", color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Text("1. يتحدد مستوى الوكالة بناءً على تفاعل الغرف وإجمالي نقاط الهدايا الافتراضية خلال آخر 30 يوماً.", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                Text("2. المستويات تمنح شارات وتصنيفات تجميلية داخل المجتمع ولا تتضمن أي عمولات أو مدفوعات مالية.", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
