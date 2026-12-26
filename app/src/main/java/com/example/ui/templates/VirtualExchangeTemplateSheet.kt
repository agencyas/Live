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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IdempotencyKeyFactory
import com.example.data.VirtualTxLedger
import com.example.data.VirtualTxType
import com.example.ui.components.formatCompactNumber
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.random.Random

/**
 * Template Name: VirtualExchangeTemplate (قالب استبدال النقاط الترفيهية)
 *
 * Safe in-app Points → Virtual Coins exchange replacing real-money withdrawal screens.
 * Uses IdempotencyKeyFactory (`pendingExchangeKey`) to prevent duplicate submissions
 * and logs completed requests in VirtualTxLedger.
 * Zero real-money payouts, zero crypto/USDT/Binance, zero bank/card forms.
 */
@Composable
fun VirtualExchangeTemplateContent(
    diamondsBalance: Long,
    coinsBalance: Long,
    onVirtualCoinsCredited: (Long) -> Unit = {}
) {
    val scroll = rememberScrollState()
    var selectedPoints by remember { mutableLongStateOf(100L) }
    var customPointsText by remember { mutableStateOf("100") }
    var captchaCode by remember { mutableStateOf(generateFourDigitCode()) }
    var captchaInput by remember { mutableStateOf("") }

    // Mirrors user's IdempotencyKeyFactory snippet pattern:
    // store key for the current pending transaction until it succeeds.
    var pendingExchangeKey by remember { mutableStateOf<String?>(null) }

    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var feedbackIsError by remember { mutableStateOf(false) }

    val availablePoints = diamondsBalance.coerceAtLeast(0L)
    val parsedPoints = customPointsText.toLongOrNull() ?: selectedPoints
    val coinsToReceive = parsedPoints * 2L // Virtual entertainment conversion rate: 1 point = 2 coins
    val presets = listOf(100L, 500L, 1000L, 2500L)
    val ledgerRecords = VirtualTxLedger.records

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scroll)
            .padding(horizontal = 18.dp)
            .padding(bottom = 26.dp),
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
                    .background(CoralPrimary.copy(alpha = 0.18f))
                    .border(1.dp, CoralPrimary.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = CoralPrimary, modifier = Modifier.size(26.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "استبدال النقاط إلى عملات",
                    style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.ExtraBold)
                )
                Text(
                    text = "تحويل ترفيهي داخلي آمن محمي بمفتاح Idempotency",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                )
            }
        }

        // Dual Balance Banner
        Surface(
            color = Color.Transparent,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF3E2618), ElevatedPlum, Color(0xFF28173A))))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("النقاط المتاحة للاستبدال", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                    Text(formatCompactNumber(availablePoints), color = CoralPrimary, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold))
                }
                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = GoldSoft, modifier = Modifier.size(28.dp))
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("رصيد العملات الحالي", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                    Text(formatCompactNumber(coinsBalance), color = GoldSoft, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold))
                }
            }
        }

        // Amount Input & Presets
        Surface(
            color = MidnightSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, DividerPlum),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("اختر كمية النقاط الافتراضية", color = TextPrimary, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.forEach { preset ->
                        val active = parsedPoints == preset
                        Surface(
                            color = if (active) CoralPrimary else ElevatedPlum,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, if (active) CoralPrimary else DividerPlum),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    selectedPoints = preset
                                    customPointsText = preset.toString()
                                }
                                .testTag("exchange_preset_$preset")
                        ) {
                            Text(
                                text = "$preset",
                                color = if (active) Color.White else TextSecondary,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = customPointsText,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }.take(7)
                        customPointsText = digits
                        digits.toLongOrNull()?.let { selectedPoints = it }
                    },
                    label = { Text("عدد النقاط المراد تحويلها") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("exchange_amount_input")
                )

                Surface(color = ElevatedPlum, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("العملات الترفيهية المقابلة (×2)", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                        Text("+${formatCompactNumber(coinsToReceive)} عملة", color = MintOnline, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold))
                    }
                }
            }
        }

        // Captcha Verification Row (inspired by exchange verification screen)
        Surface(
            color = MidnightSurface,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, DividerPlum),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = CyanPk, modifier = Modifier.size(18.dp))
                    Text("رمز التحقق لمنع الإرسال الخاطئ", color = TextPrimary, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = captchaInput,
                        onValueChange = { captchaInput = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("أدخل الرمز") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("exchange_captcha_input")
                    )
                    Surface(
                        color = ElevatedPlum,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CyanPk.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = captchaCode,
                            color = GoldSoft,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 4.sp
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                        )
                    }
                    IconButton(
                        onClick = { captchaCode = generateFourDigitCode() },
                        modifier = Modifier.testTag("exchange_refresh_captcha")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "تحديث رمز التحقق", tint = CyanPk)
                    }
                }
                val previewKey = pendingExchangeKey ?: "سيُنشأ تلقائياً عند الإرسال"
                Text(
                    text = "Idempotency-Key: $previewKey",
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                )
            }
        }

        if (!feedbackMessage.isNullOrBlank()) {
            Surface(
                color = if (feedbackIsError) LiveCrimson.copy(alpha = 0.14f) else MintOnline.copy(alpha = 0.14f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, (if (feedbackIsError) LiveCrimson else MintOnline).copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = feedbackMessage!!,
                    color = if (feedbackIsError) LiveCrimson else MintOnline,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }

        Button(
            onClick = {
                when {
                    parsedPoints <= 0L -> {
                        feedbackIsError = true
                        feedbackMessage = "يرجى إدخال كمية نقاط صالحة أكبر من صفر."
                    }
                    captchaInput != captchaCode -> {
                        feedbackIsError = true
                        feedbackMessage = "رمز التحقق غير مطابق. حاول مرة أخرى."
                    }
                    else -> {
                        val key = pendingExchangeKey ?: IdempotencyKeyFactory.create("exchange").also {
                            pendingExchangeKey = it
                        }
                        val recorded = VirtualTxLedger.recordOnce(
                            idempotencyKey = key,
                            type = VirtualTxType.EXCHANGE,
                            label = "تحويل ${formatCompactNumber(parsedPoints)} نقطة افتراضية",
                            deltaText = "+${formatCompactNumber(coinsToReceive)} عملة"
                        )
                        if (recorded) {
                            onVirtualCoinsCredited(coinsToReceive)
                            feedbackIsError = false
                            feedbackMessage = "تم تسجيل طلب الاستبدال الافتراضي بنجاح (المفتاح: ${key.take(18)}…)."
                            pendingExchangeKey = null
                            captchaInput = ""
                            captchaCode = generateFourDigitCode()
                        } else {
                            feedbackIsError = true
                            feedbackMessage = "تم تنفيذ هذه العملية مسبقاً (حماية التكرار مفعّلة)."
                        }
                    }
                }
            },
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(BrandGradient, RoundedCornerShape(50))
                .testTag("exchange_submit_button")
        ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("تأكيد الاستبدال الافتراضي", color = Color.White, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
        }

        // Virtual Transaction History Log
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Rounded.History, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(18.dp))
            Text("سجل العمليات الافتراضية", color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        }

        if (ledgerRecords.isEmpty()) {
            Surface(
                color = MidnightSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DividerPlum),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "لا توجد عمليات مسجلة في هذه الجلسة بعد.",
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(14.dp)
                )
            }
        } else {
            ledgerRecords.take(8).forEach { rec ->
                Surface(
                    color = MidnightSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, DividerPlum.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rec.label, color = TextPrimary, style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp))
                            Text("${rec.type.labelAr} • ${rec.timestampLabel} • ${rec.idempotencyKey.take(12)}…", color = TextMuted, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp))
                        }
                        Text(rec.deltaText, color = MintOnline, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }

        Text(
            text = "تنويه مهم: هذه الشاشة للاستبدال الترفيهي الداخلي للنقاط إلى عملات داخل التطبيق فقط. لا يدعم نبض لايف أي سحب نقدي حقيقي أو عملات مشفرة أو تحويلات بنكية.",
            color = TextMuted,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun generateFourDigitCode(): String = Random.nextInt(1000, 10000).toString()
