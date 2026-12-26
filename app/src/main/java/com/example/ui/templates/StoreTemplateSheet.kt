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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.formatCompactNumber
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
import com.example.ui.theme.SunsetAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Template Name: StoreTemplate (قالب المتجر)
 * Organized multi-category virtual cosmetics store inspired by the attached store templates.
 */
data class StoreTemplateItem(
    val id: String,
    val name: String,
    val categoryKey: String,
    val categoryLabel: String,
    val rarityTag: String?,
    val emoji: String,
    val description: String,
    val accent: Color,
    val costCoins: Long,
    val isNew: Boolean = false,
    val isFeatured: Boolean = true,
    val isFrameEquipable: Boolean = false
)

private val storeCategories = listOf(
    "ALL" to "الكل",
    "HOT" to "شائع",
    "DECOR" to "ديكوري",
    "AVATAR_FRAME" to "إطار الصورة الرمزية",
    "PROFILE_FRAME" to "إطار الملف الشخصي",
    "CHAT_BUBBLE" to "فقاعة الدردشة",
    "PARTY_DECOR" to "ديكور الحفلة",
    "RIDE" to "ركوب",
    "RARE_ID" to "معرّف نادر",
    "HONOR" to "الشرف الحصري"
)

private val storeCatalog = listOf(
    StoreTemplateItem("frame_vip_anniv", "إطار الماس الملكي", "AVATAR_FRAME", "إطار الصورة", "SSR", "👑", "إطار VIP نيون يضيء حول صورتك", CyanPk, 1500L, isNew = false, isFeatured = true, isFrameEquipable = true),
    StoreTemplateItem("frame_aurora", "إطار الشفق النيون", "AVATAR_FRAME", "إطار الصورة", "SR", "🌌", "هالة شفقية متدرجة حول الصورة الشخصية", AmethystSecondary, 600L, isNew = true, isFeatured = true, isFrameEquipable = true),
    StoreTemplateItem("frame_gold", "إطار الذكرى الذهبي", "AVATAR_FRAME", "إطار الصورة", "SSR", "✨", "إطار ذهبي فاخر متوهج", GoldCoin, 1200L, isNew = true, isFeatured = true, isFrameEquipable = true),
    StoreTemplateItem("profile_palace", "غلاف قصر الليل", "PROFILE_FRAME", "إطار الملف", "SR", "🏰", "خلفية ملف شخصي فاخرة بتدرج بنفسجي", AmethystSecondary, 950L, isNew = true, isFeatured = false),
    StoreTemplateItem("profile_sunset", "إطار غروب الصحراء", "PROFILE_FRAME", "إطار الملف", "HOT", "🌅", "تدرج دافئ يزين بطاقة التعريف", SunsetAccent, 700L, isNew = false, isFeatured = true),
    StoreTemplateItem("bubble_royal", "فقاعة الدردشة الملكية", "CHAT_BUBBLE", "فقاعة دردشة", "HOT", "💬", "تميّز رسائلك داخل غرف البث المباشر", CyanPk, 450L, isNew = false, isFeatured = true),
    StoreTemplateItem("bubble_sakura", "فقاعة الزهر الوردي", "CHAT_BUBBLE", "فقاعة دردشة", "NEW", "🌸", "إطار رسائل ناعم بلون وردي مضيء", CoralPrimary, 520L, isNew = true, isFeatured = false),
    StoreTemplateItem("party_neon", "ستارة الحفلة الصوتية", "PARTY_DECOR", "ديكور الحفلة", "HOT", "🎙️", "تأثير إضاءة محيطي لمقاعد الحفلة", MintOnline, 850L, isNew = false, isFeatured = true),
    StoreTemplateItem("party_confetti", "شرار الاحتفال", "PARTY_DECOR", "ديكور الحفلة", "NEW", "🎉", "مؤثرات احتفال خفيفة عند الصعود للمايك", GoldCoin, 640L, isNew = true, isFeatured = false),
    StoreTemplateItem("ride_car", "ركوب السجادة الحمراء", "RIDE", "ركوب", "SSR", "🏎️", "لافتة دخول فاخرة عند دخول أي غرفة", CoralPrimary, 1900L, isNew = true, isFeatured = true),
    StoreTemplateItem("ride_phoenix", "مركبة العنقاء", "RIDE", "ركوب", "SSR", "🔥", "تأثير دخول مشتعل يظهر للحضور", SunsetAccent, 2400L, isNew = false, isFeatured = true),
    StoreTemplateItem("decor_lantern", "فانوس السهر", "DECOR", "ديكوري", "HOT", "🏮", "زينة جانبية أنيقة للغرفة والملف", GoldSoft, 350L, isNew = false, isFeatured = true),
    StoreTemplateItem("rare_id_777", "معرّف مميز • 777000", "RARE_ID", "معرّف نادر", "SSR", "💎", "معرّف عرض ثلاثي فريد للزينة", CyanPk, 5000L, isNew = true, isFeatured = true),
    StoreTemplateItem("rare_id_888", "معرّف مميز • 888999", "RARE_ID", "معرّف نادر", "SR", "💠", "معرّف عرض متناغم لحسابك", AmethystSecondary, 3200L, isNew = false, isFeatured = false),
    StoreTemplateItem("honor_shield", "درع الشرف الحصري", "HONOR", "الشرف الحصري", "VIP", "🛡️", "شارة شرف ذهبية بجانب اسمك", GoldCoin, 1800L, isNew = true, isFeatured = true),
    StoreTemplateItem("badge_spark", "شارة نجم المجلس", "HONOR", "الشرف الحصري", "SR", "🌟", "شارة متألقة تظهر في البطاقة والغرف", MintOnline, 300L, isNew = false, isFeatured = true, isFrameEquipable = true)
)

@Composable
fun StoreTemplateContent(
    coinsBalance: Long,
    selectedFrameId: String,
    onSelectFrame: (String) -> Unit,
    onOpenWallet: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("ALL") }
    var sortFeatured by remember { mutableStateOf(true) }
    var equippedNotice by remember { mutableStateOf<String?>(null) }

    val filteredItems = remember(selectedCategory, sortFeatured) {
        val byCategory = when (selectedCategory) {
            "ALL" -> storeCatalog
            "HOT" -> storeCatalog.filter { it.isFeatured }
            else -> storeCatalog.filter { it.categoryKey == selectedCategory }
        }
        if (sortFeatured) {
            byCategory.sortedByDescending { if (it.isFeatured) 1 else 0 }
        } else {
            byCategory.sortedByDescending { if (it.isNew) 1 else 0 }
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
                    .background(MintOnline.copy(alpha = 0.18f))
                    .border(1.dp, MintOnline.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Storefront, contentDescription = null, tint = MintOnline, modifier = Modifier.size(25.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "المتجر",
                    style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.ExtraBold)
                )
                Text(
                    text = "9 فئات من الإطارات والزينة الافتراضية والركوب",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                )
            }
        }

        // Category Chips (9 categories + All)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().testTag("store_categories_row")
        ) {
            items(storeCategories, key = { it.first }) { (key, label) ->
                val active = selectedCategory == key
                Surface(
                    color = if (active) CoralPrimary else ElevatedPlum,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, if (active) CoralPrimary else DividerPlum),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { selectedCategory = key }
                        .testTag("store_cat_$key")
                ) {
                    Text(
                        text = label,
                        color = if (active) Color.White else TextSecondary,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        maxLines = 1
                    )
                }
            }
        }

        // Sort Pills (الاختيارات المميزة / الأحدث)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (sortFeatured) GoldCoin.copy(alpha = 0.2f) else MidnightSurface,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, if (sortFeatured) GoldCoin else DividerPlum),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .clickable { sortFeatured = true }
                    .testTag("store_sort_featured")
            ) {
                Text(
                    text = "الاختيارات المميزة",
                    color = if (sortFeatured) GoldSoft else TextSecondary,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
            Surface(
                color = if (!sortFeatured) CyanPk.copy(alpha = 0.2f) else MidnightSurface,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, if (!sortFeatured) CyanPk else DividerPlum),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .clickable { sortFeatured = false }
                    .testTag("store_sort_newest")
            ) {
                Text(
                    text = "الأحدث",
                    color = if (!sortFeatured) CyanPk else TextSecondary,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "${filteredItems.size} عنصر",
                color = TextMuted,
                style = MaterialTheme.typography.labelSmall
            )
        }

        if (!equippedNotice.isNullOrBlank()) {
            Surface(
                color = MintOnline.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MintOnline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = equippedNotice!!,
                    color = MintOnline,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        // Grid-like 2-column listing inside LazyColumn
        LazyColumn(
            modifier = Modifier.fillMaxWidth().height(360.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredItems.chunked(2)) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { item ->
                        val equipped = selectedFrameId == item.id
                        StoreItemCard(
                            item = item,
                            isEquipped = equipped,
                            modifier = Modifier.weight(1f),
                            onAction = {
                                if (item.isFrameEquipable) {
                                    onSelectFrame(item.id)
                                    equippedNotice = "تم تطبيق «${item.name}» على إطار صورتك الشخصية!"
                                } else {
                                    equippedNotice = "تمت معاينة «${item.name}» بنجاح (عنصر تجميلي افتراضي)."
                                }
                            }
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Balance Footer
        Surface(
            color = ElevatedPlum,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(22.dp))
                    Column {
                        Text("رصيد العملات", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                        Text(formatCompactNumber(coinsBalance), color = GoldSoft, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
                    }
                }
                OutlinedButton(
                    onClick = onOpenWallet,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, GoldCoin.copy(alpha = 0.6f)),
                    modifier = Modifier.height(48.dp).testTag("store_open_wallet_button")
                ) {
                    Text("شحن العملات", color = GoldSoft, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Text(
            text = "جميع عناصر المتجر افتراضية ترفيهية لتزيين الحساب داخل التطبيق فقط بدون قيمة نقدية.",
            color = TextMuted,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun StoreItemCard(
    item: StoreTemplateItem,
    isEquipped: Boolean,
    modifier: Modifier = Modifier,
    onAction: () -> Unit
) {
    Surface(
        color = MidnightSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, if (isEquipped) item.accent else DividerPlum),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(78.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(item.accent.copy(alpha = 0.24f), ElevatedPlum)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (!item.rarityTag.isNullOrBlank()) {
                    Surface(
                        color = when (item.rarityTag) {
                            "SSR" -> CoralPrimary
                            "SR" -> AmethystSecondary
                            "VIP" -> GoldCoin
                            else -> CyanPk
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = item.rarityTag,
                            color = if (item.rarityTag == "VIP") ObsidianBg else Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.ExtraBold),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(item.emoji, fontSize = 26.sp)
                }
            }

            Text(
                text = item.name,
                color = TextPrimary,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.categoryLabel,
                color = item.accent,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                maxLines = 1
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(12.dp))
                Text(
                    text = "${formatCompactNumber(item.costCoins)} عملة",
                    color = GoldSoft,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp)
                )
            }
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isEquipped) MintOnline else item.accent,
                    contentColor = ObsidianBg
                ),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("store_item_btn_${item.id}")
            ) {
                Text(
                    text = if (isEquipped) "مُجهّز" else if (item.isFrameEquipable) "تجهيز" else "معاينة",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold)
                )
            }
        }
    }
}
