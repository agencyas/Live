package com.example.ui.templates

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CyanPk
import com.example.ui.theme.DividerPlum
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MintOnline
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Template Name: SettingsTemplate (قالب الإعدادات)
 * Directly mirrors the dark RTL SettingActivity template screenshot with interactive switches & feedback.
 */
@Composable
fun SettingsTemplateContent(
    shortId: String,
    onEditProfile: () -> Unit,
    onSwitchAccount: () -> Unit,
    onSignOut: () -> Unit
) {
    val scroll = rememberScrollState()
    var messageNotifications by remember { mutableStateOf(true) }
    var floatingPlayerEnabled by remember { mutableStateOf(true) }
    var privacyHideOnline by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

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
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Rounded.Settings, contentDescription = null, tint = CoralPrimary, modifier = Modifier.size(26.dp))
            Text(
                text = "الإعدادات",
                style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.ExtraBold)
            )
        }

        if (!statusBanner.isNullOrBlank()) {
            Surface(
                color = MintOnline.copy(alpha = 0.14f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MintOnline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = statusBanner!!,
                    color = MintOnline,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }

        // Group 1: Account & Security
        SettingsGroupCard {
            SettingsActionRow("الحساب والأمان", "ID $shortId", Icons.Rounded.Security, CyanPk) {
                onEditProfile()
            }
            SettingsDivider()
            SettingsActionRow("كلمة المرور الأمان", "مؤمّن", Icons.Rounded.Lock, MintOnline) {
                statusBanner = "الحساب محمي عبر نظام المصادقة الآمن."
            }
            SettingsDivider()
            SettingsActionRow("إعدادات اللغة", "العربية", Icons.Rounded.Language, CoralPrimary) {
                statusBanner = "واجهة التطبيق مضبوطة حالياً على اللغة العربية (RTL)."
            }
            SettingsDivider()
            SettingsActionRow("قائمة الحظر", "0 محظور", Icons.Rounded.Block, TextSecondary) {
                statusBanner = "لا يوجد أي مستخدمين في قائمة الحظر حالياً."
            }
        }

        // Group 2: Preferences & Switches (matches uploaded screenshot)
        SettingsGroupCard {
            SettingsActionRow("إعدادات الامتياز", "VIP", Icons.Rounded.WorkspacePremium, Color(0xFFFFB800)) {
                statusBanner = "جميع شارات الامتياز مفعلة للعرض داخل غرف البث."
            }
            SettingsDivider()
            SettingsToggleRow(
                title = "إشعارات الرسائل الجديدة",
                icon = Icons.Rounded.NotificationsActive,
                checked = messageNotifications,
                onCheckedChange = {
                    messageNotifications = it
                    statusBanner = if (it) "تم تفعيل إشعارات الرسائل." else "تم كتم إشعارات الرسائل مؤقتاً."
                },
                testTag = "switch_notifications"
            )
            SettingsDivider()
            SettingsActionRow("إعدادات التشغيل", "تلقائي", Icons.Rounded.PlayCircle, CyanPk) {
                statusBanner = "تم ضبط جودة البث لتناسب سرعة الاتصال تلقائياً."
            }
            SettingsDivider()
            SettingsToggleRow(
                title = "الخصوصية (إخفاء الحالة)",
                icon = Icons.Rounded.PrivacyTip,
                checked = privacyHideOnline,
                onCheckedChange = {
                    privacyHideOnline = it
                    statusBanner = if (it) "تم تفعيل إخفاء حالة الاتصال." else "حالتك مرئية للأصدقاء الآن."
                },
                testTag = "switch_privacy"
            )
            SettingsDivider()
            SettingsActionRow("الوضع الداكن", "Neon Majlis", Icons.Rounded.DarkMode, Color(0xFF9D4EDD)) {
                statusBanner = "الوضع الداكن الفاخر (Neon Majlis) مُفعّل افتراضياً."
            }
            SettingsDivider()
            SettingsToggleRow(
                title = "المشغل العائم",
                icon = Icons.Rounded.PictureInPictureAlt,
                checked = floatingPlayerEnabled,
                onCheckedChange = {
                    floatingPlayerEnabled = it
                    statusBanner = if (it) "تم تفعيل المشغل العائم لغرف البث." else "تم إيقاف المشغل العائم."
                },
                testTag = "switch_floating_player"
            )
        }

        // Group 3: App Info & Diagnostics
        SettingsGroupCard {
            SettingsActionRow("الإصدار", "1.0.0", Icons.Rounded.Info, TextSecondary) {
                statusBanner = "أنت تستخدم أحدث إصدار من نبض لايف (1.0.0)."
            }
            SettingsDivider()
            SettingsActionRow("حول نبض لايف", "", Icons.Rounded.WorkspacePremium, CoralPrimary) {
                statusBanner = "نبض لايف منصة بث مباشر وحفلات صوتية ترفيهية آمنة."
            }
            SettingsDivider()
            SettingsActionRow("تشخيص الشبكة", "جاهز", Icons.Rounded.NetworkCheck, MintOnline) {
                statusBanner = "الاتصال مستقر وجاهز للبث المباشر والحفلات الصوتية."
            }
            SettingsDivider()
            SettingsActionRow("مسح ذاكرة التخزين المؤقت", "تنظيف", Icons.Rounded.DeleteSweep, Color(0xFFFF7A45)) {
                statusBanner = "تم مسح ملفات التخزين المؤقت بنجاح."
            }
        }

        // Switch Account & Sign Out Buttons
        Surface(
            color = ElevatedPlum,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, DividerPlum),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onSwitchAccount)
                .testTag("settings_switch_account_btn")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("تبديل الحساب", color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
        }

        Button(
            onClick = onSignOut,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LiveCrimson.copy(alpha = 0.18f), contentColor = LiveCrimson),
            border = BorderStroke(1.dp, LiveCrimson.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("settings_sign_out_btn")
        ) {
            Text("تسجيل الخروج", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
        }
    }
}

@Composable
private fun SettingsGroupCard(content: @Composable () -> Unit) {
    Surface(
        color = MidnightSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, DividerPlum),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column { content() }
    }
}

@Composable
private fun SettingsDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(DividerPlum.copy(alpha = 0.55f))
    )
}

@Composable
private fun SettingsActionRow(
    title: String,
    trailingValue: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(21.dp))
        Text(
            text = title,
            color = TextPrimary,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
            modifier = Modifier.weight(1f)
        )
        if (trailingValue.isNotBlank()) {
            Text(trailingValue, color = TextMuted, style = MaterialTheme.typography.labelSmall)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = CyanPk, modifier = Modifier.size(21.dp))
        Text(
            text = title,
            color = TextPrimary,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF536DFE),
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = ElevatedPlum
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
