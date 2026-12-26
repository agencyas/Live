package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.GiftItem
import com.example.data.NabdCatalog
import com.example.ui.theme.AmethystSecondary
import com.example.ui.theme.BrandGradient
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.CyanPk
import com.example.ui.theme.DividerPlum
import com.example.ui.theme.ElevatedPlum
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MintOnline
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoomThemeGradients
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoLiveSheet(
    onDismiss: () -> Unit,
    onLaunchRoom: (title: String, category: String, roomType: String, themeIndex: Int, pkOpponentName: String?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var roomType by remember { mutableStateOf("LIVE") }
    var category by remember { mutableStateOf("HOT") }
    var title by remember { mutableStateOf("") }
    var pkOpponent by remember { mutableStateOf("كريم العلي") }
    var themeIndex by remember { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "إطلاق غرفة بث جديدة",
                style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
            )

            // Type Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TypeOptionCard(
                    label = "بث مباشر",
                    subtitle = "دردشة وهدايا وPK",
                    icon = Icons.Rounded.Videocam,
                    selected = roomType == "LIVE",
                    modifier = Modifier.weight(1f).testTag("type_live_option"),
                    onClick = {
                        roomType = "LIVE"
                        if (category == "PARTY") category = "HOT"
                    }
                )
                TypeOptionCard(
                    label = "حفلة صوتية",
                    subtitle = "8 مقاعد ميكروفون",
                    icon = Icons.Rounded.GraphicEq,
                    selected = roomType == "PARTY",
                    modifier = Modifier.weight(1f).testTag("type_party_option"),
                    onClick = {
                        roomType = "PARTY"
                        category = "PARTY"
                    }
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 60) title = it },
                label = { Text("عنوان الغرفة", color = TextSecondary) },
                placeholder = { Text("مثال: سهرة موسيقى وسوالف جميلة", color = TextSecondary.copy(alpha = 0.6f)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CoralPrimary,
                    unfocusedBorderColor = DividerPlum,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = ElevatedPlum,
                    unfocusedContainerColor = ElevatedPlum
                ),
                modifier = Modifier.fillMaxWidth().testTag("go_live_title_input")
            )

            // Category Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val cats = listOf("HOT" to "شائع", "PK" to "تحدي PK", "MUSIC" to "موسيقى", "CHAT" to "سوالف")
                cats.forEach { (key, label) ->
                    val selected = category == key
                    Surface(
                        color = if (selected) CoralPrimary else ElevatedPlum,
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) CoralPrimary else DividerPlum),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { category = key }
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            if (category == "PK") {
                OutlinedTextField(
                    value = pkOpponent,
                    onValueChange = { if (it.length <= 50) pkOpponent = it },
                    label = { Text("اسم المنافس في تحدي PK", color = TextSecondary) },
                    leadingIcon = { Icon(Icons.Rounded.Bolt, contentDescription = null, tint = GoldCoin) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanPk,
                        unfocusedBorderColor = DividerPlum,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = ElevatedPlum,
                        unfocusedContainerColor = ElevatedPlum
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Room Backdrop Theme Swatches
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("أجواء الغرفة", style = MaterialTheme.typography.labelLarge.copy(color = TextSecondary))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    RoomThemeGradients.forEachIndexed { idx, colors ->
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(colors))
                                .border(
                                    width = if (themeIndex == idx) 3.dp else 1.dp,
                                    color = if (themeIndex == idx) GoldCoin else Color.White.copy(alpha = 0.25f),
                                    shape = CircleShape
                                )
                                .clickable { themeIndex = idx },
                            contentAlignment = Alignment.Center
                        ) {
                            if (themeIndex == idx) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val safeTitle = title.trim().ifBlank {
                        if (roomType == "PARTY") "حفلة صوتية مسائية 🎶" else "بث مباشر تفاعلي ✨"
                    }
                    onLaunchRoom(
                        safeTitle,
                        category,
                        roomType,
                        themeIndex,
                        if (category == "PK") pkOpponent else null
                    )
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("launch_live_room_button")
            ) {
                Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("ابدأ البث الآن", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun TypeOptionCard(
    label: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) CoralPrimary.copy(alpha = 0.16f) else ElevatedPlum,
        shape = RoundedCornerShape(18.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) CoralPrimary else DividerPlum
        ),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) CoralPrimary else TextSecondary, modifier = Modifier.size(26.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(label, color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp))
            Text(subtitle, color = TextSecondary, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GiftPanelSheet(
    coins: Long,
    totalLuckyReturned: Long = 0L,
    isPkRoom: Boolean,
    hostName: String,
    opponentName: String?,
    onDismiss: () -> Unit,
    onOpenWallet: () -> Unit,
    onSendGift: (gift: GiftItem, combo: Int, boostHostSide: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeCategory by remember { mutableStateOf("LUCKY") }
    val filteredGifts = remember(activeCategory) {
        NabdCatalog.gifts.filter { it.category == activeCategory }
    }
    var selectedGift by remember(activeCategory) {
        mutableStateOf(filteredGifts.firstOrNull() ?: NabdCatalog.gifts.first())
    }
    var combo by remember { mutableIntStateOf(1) }
    var boostHostSide by remember { mutableStateOf(true) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF140D22),
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 26.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("صندوق الهدايا الملكي", style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary))
                    if (activeCategory == "LUCKY") {
                        Text(
                            text = "هدايا الحظ تمنح مردود عملات افتراضية فورية • إجمالي المردود: +$totalLuckyReturned",
                            color = MintOnline,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                CoinPillButton(coins = coins, onClick = onOpenWallet)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Gift Category Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(ElevatedPlum)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                NabdCatalog.giftCategories.forEach { (key, label) ->
                    val selected = activeCategory == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .then(
                                if (selected) Modifier.background(
                                    if (key == "LUCKY") Brush.horizontalGradient(listOf(Color(0xFF10B981), GoldCoin))
                                    else BrandGradient
                                ) else Modifier
                            )
                            .clickable { activeCategory = key }
                            .padding(vertical = 7.dp)
                            .testTag("gift_tab_$key"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (selected && key == "LUCKY") ObsidianBg else Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }
                }
            }

            if (isPkRoom && !opponentName.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = if (boostHostSide) CoralPrimary.copy(alpha = 0.25f) else ElevatedPlum,
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (boostHostSide) CoralPrimary else DividerPlum),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { boostHostSide = true }
                    ) {
                        Text(
                            text = "دعم $hostName",
                            color = TextPrimary,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                    Surface(
                        color = if (!boostHostSide) CyanPk.copy(alpha = 0.25f) else ElevatedPlum,
                        shape = RoundedCornerShape(50),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (!boostHostSide) CyanPk else DividerPlum),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { boostHostSide = false }
                    ) {
                        Text(
                            text = "دعم $opponentName",
                            color = TextPrimary,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
            ) {
                items(filteredGifts, key = { it.id }) { gift ->
                    val selected = selectedGift.id == gift.id
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                when {
                                    selected && gift.isLucky -> Color(0xFF10B981).copy(alpha = 0.22f)
                                    selected -> CoralPrimary.copy(alpha = 0.22f)
                                    else -> ElevatedPlum.copy(alpha = 0.72f)
                                }
                            )
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = when {
                                    selected -> GoldCoin
                                    gift.isLucky -> MintOnline.copy(alpha = 0.45f)
                                    else -> DividerPlum.copy(alpha = 0.6f)
                                },
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { selectedGift = gift }
                            .padding(vertical = 8.dp, horizontal = 3.dp)
                            .testTag("gift_item_${gift.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (gift.isLucky) {
                            Surface(
                                color = GoldCoin.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "×${gift.maxMultiplier}",
                                    color = GoldCoin,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.ExtraBold),
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                        Text(gift.emoji, fontSize = 27.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = gift.name,
                            color = TextPrimary,
                            maxLines = 1,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(11.dp))
                            Text("${gift.cost}", color = GoldCoin, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf(1, 5, 10, 20).forEach { qty ->
                        val active = combo == qty
                        Surface(
                            color = if (active) AmethystSecondary else ElevatedPlum,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable { combo = qty }
                        ) {
                            Text(
                                text = "×$qty",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Button(
                    onClick = { onSendGift(selectedGift, combo, boostHostSide) },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedGift.isLucky) MintOnline else CoralPrimary,
                        contentColor = if (selectedGift.isLucky) ObsidianBg else Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    modifier = Modifier.testTag("send_gift_confirm_button")
                ) {
                    Text(
                        text = "إرسال (${selectedGift.cost * combo})",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardSheet(
    recentLuckyWins: List<com.example.data.LuckyWinEvent>,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tab by remember { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("🏆 لوحة الصدارة وسجل الحظ", style = MaterialTheme.typography.titleLarge.copy(color = GoldCoin))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(ElevatedPlum)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("نجوم البث", "كبار الداعمين", "سجل الحظ").forEachIndexed { idx, label ->
                    val selected = tab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .then(if (selected) Modifier.background(CoralPrimary) else Modifier)
                            .clickable { tab = idx }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, color = if (selected) Color.White else TextSecondary, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }

            when (tab) {
                0, 1 -> {
                    val list = if (tab == 0) NabdCatalog.topHostsLeaderboard else NabdCatalog.topGiftersLeaderboard
                    list.forEach { star ->
                        val rankColor = when (star.rank) {
                            1 -> GoldCoin
                            2 -> Color(0xFFE2E8F0)
                            3 -> Color(0xFFCD7F32)
                            else -> TextSecondary
                        }
                        Surface(
                            color = ElevatedPlum,
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (star.rank == 1) GoldCoin.copy(alpha = 0.55f) else DividerPlum),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = "#${star.rank}",
                                        color = rankColor,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                                    )
                                    GradientAvatar(name = star.name, size = 38.dp, showLiveRing = star.rank <= 3)
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(star.name, color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp))
                                            LevelBadge(level = star.level)
                                        }
                                        Text(star.badge, color = CoralPrimary, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Text(formatCompactNumber(star.score), color = GoldCoin, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
                else -> {
                    if (recentLuckyWins.isEmpty()) {
                        Surface(color = ElevatedPlum, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "أرسل هدية حظ من أي غرفة لتظهر انتصارات المردود هنا! 🍀",
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(24.dp)
                            )
                        }
                    } else {
                        recentLuckyWins.take(6).forEach { win ->
                            Surface(
                                color = ElevatedPlum,
                                shape = RoundedCornerShape(14.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, MintOnline.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(win.giftEmoji, fontSize = 24.sp)
                                        Column {
                                            Text("${win.winnerName} • ${win.giftName}", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                                            Text("مردود حظ ×${win.multiplier}", color = GoldCoin, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                    Text("+${win.bonusCoins} 🪙", color = MintOnline, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletSheet(
    coins: Long,
    bonusClaimedToday: Boolean,
    onDismiss: () -> Unit,
    onClaimDailyBonus: () -> Unit,
    onAddDemoPack: (Long) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    val voucherManager = remember(context) { com.example.data.VirtualVoucherManager(context) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeTab by remember { mutableIntStateOf(0) }
    var voucherInput by remember { mutableStateOf("") }
    var feedbackText by remember { mutableStateOf<String?>(null) }
    var feedbackError by remember { mutableStateOf(false) }
    var vouchers by remember { mutableStateOf(voucherManager.getVouchers()) }
    var history by remember { mutableStateOf(voucherManager.getHistory()) }
    var missionRefresh by remember { mutableIntStateOf(0) }
    var selectedDenom by remember { mutableStateOf(500L) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Balance Card
            Surface(
                color = ElevatedPlum,
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GoldCoin.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("محفظة العملات الافتراضية", style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(26.dp))
                            Text(
                                text = coins.toString(),
                                style = MaterialTheme.typography.headlineMedium.copy(color = GoldCoin, fontWeight = FontWeight.ExtraBold)
                            )
                        }
                    }
                    Surface(color = MintOnline.copy(alpha = 0.16f), shape = RoundedCornerShape(50)) {
                        Text(
                            text = "ترفيهية • مجانية",
                            color = MintOnline,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Text(
                text = "عملات افتراضية للترفيه داخل التطبيق فقط (لا تتضمن عملات رقمية مشفرة حقيقية أو مدفوعات مالية).",
                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
            )

            // Method Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(ElevatedPlum)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("باقات", "أكواد مشفرة", "مهام", "السجل").forEachIndexed { idx, label ->
                    val selected = activeTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .then(if (selected) Modifier.background(CoralPrimary) else Modifier)
                            .clickable {
                                activeTab = idx
                                feedbackText = null
                            }
                            .padding(vertical = 7.dp)
                            .testTag("wallet_tab_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (selected) Color.White else TextSecondary,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }
                }
            }

            if (feedbackText != null) {
                Surface(
                    color = if (feedbackError) com.example.ui.theme.LiveCrimson.copy(alpha = 0.2f) else MintOnline.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = feedbackText!!,
                        color = if (feedbackError) Color.White else MintOnline,
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            when (activeTab) {
                // TAB 0: Extended Virtual Coin Packs
                0 -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(270.dp)
                    ) {
                        items(com.example.data.VirtualRechargeCatalog.extendedPacks, key = { it.id }) { pack ->
                            Surface(
                                color = ElevatedPlum,
                                shape = RoundedCornerShape(18.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, DividerPlum),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        voucherManager.recordHistory(pack.tag, pack.coins, "PACK-${pack.id.uppercase()}")
                                        history = voucherManager.getHistory()
                                        onAddDemoPack(pack.coins)
                                    }
                                    .testTag("coin_pack_${pack.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Surface(color = CoralPrimary.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                                        Text(
                                            text = pack.tag,
                                            color = CoralPrimary,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = "${pack.coins} 🪙",
                                        style = MaterialTheme.typography.titleMedium.copy(color = GoldCoin, fontWeight = FontWeight.Bold)
                                    )
                                    Text(pack.bonusLabel, color = MintOnline, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }

                // TAB 1: Encrypted One-Time Voucher Codes (SHA-256 Checksum)
                1 -> {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = voucherInput,
                            onValueChange = { if (it.length <= 24) voucherInput = it.uppercase() },
                            label = { Text("أدخل كود القسيمة المشفر", color = TextSecondary) },
                            placeholder = { Text("NABD-XXXXXX-XXXX", color = TextSecondary.copy(alpha = 0.6f)) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldCoin,
                                unfocusedBorderColor = DividerPlum,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                focusedContainerColor = ElevatedPlum,
                                unfocusedContainerColor = ElevatedPlum
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("voucher_code_input")
                        )

                        Button(
                            onClick = {
                                voucherManager.redeemVoucher(voucherInput)
                                    .onSuccess { amt ->
                                        feedbackError = false
                                        feedbackText = "تم تفعيل الكود وإضافة $amt عملة افتراضية!"
                                        voucherInput = ""
                                        vouchers = voucherManager.getVouchers()
                                        history = voucherManager.getHistory()
                                        onAddDemoPack(amt)
                                    }
                                    .onFailure { err ->
                                        feedbackError = true
                                        feedbackText = err.message ?: "الكود غير صالح"
                                    }
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldCoin, contentColor = ObsidianBg),
                            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("redeem_voucher_button")
                        ) {
                            Text("تفعيل الكود المشفر", style = MaterialTheme.typography.labelLarge)
                        }

                        // Generate new encrypted voucher code
                        Text("توليد كود قسيمة مشفر جديد (للمكافآت الافتراضية):", color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            com.example.data.VirtualRechargeCatalog.voucherDenominations.forEach { amt ->
                                val active = selectedDenom == amt
                                Surface(
                                    color = if (active) AmethystSecondary else ElevatedPlum,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .clickable { selectedDenom = amt }
                                ) {
                                    Text(
                                        text = "+$amt",
                                        color = Color.White,
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                val generated = voucherManager.generateVoucher(selectedDenom)
                                voucherInput = generated.code
                                vouchers = voucherManager.getVouchers()
                                clipboard.setText(androidx.compose.ui.text.AnnotatedString(generated.code))
                                feedbackError = false
                                feedbackText = "تم توليد ونسخ الكود: ${generated.code}"
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = AmethystSecondary, contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("generate_voucher_button")
                        ) {
                            Text("توليد كود مشفر (+$selectedDenom عملة)", style = MaterialTheme.typography.labelLarge)
                        }

                        if (vouchers.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                vouchers.take(3).forEach { v ->
                                    Surface(
                                        color = ElevatedPlum,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                if (!v.redeemed) {
                                                    voucherInput = v.code
                                                    clipboard.setText(androidx.compose.ui.text.AnnotatedString(v.code))
                                                    feedbackError = false
                                                    feedbackText = "تم نسخ الكود للحافظة"
                                                }
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = v.code,
                                                color = if (v.redeemed) TextSecondary else GoldCoin,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                            )
                                            Text(
                                                text = if (v.redeemed) "مستخدم" else "+${v.coins} 🪙",
                                                color = if (v.redeemed) TextSecondary else MintOnline,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 2: Daily Missions
                2 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        com.example.data.VirtualRechargeCatalog.dailyMissions.forEach { mission ->
                            val claimed = remember(missionRefresh, bonusClaimedToday) {
                                if (mission.id == "m_checkin") bonusClaimedToday
                                else voucherManager.isMissionClaimedToday(mission.id)
                            }
                            Surface(
                                color = ElevatedPlum,
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (claimed) DividerPlum else MintOnline.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(mission.title, color = TextPrimary, style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp))
                                        Text(mission.subtitle, color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                                    }
                                    Button(
                                        onClick = {
                                            if (mission.id == "m_checkin") {
                                                voucherManager.recordHistory(mission.title, mission.rewardCoins, "DAILY")
                                                history = voucherManager.getHistory()
                                                onClaimDailyBonus()
                                            } else {
                                                voucherManager.markMissionClaimedToday(mission.id)
                                                voucherManager.recordHistory(mission.title, mission.rewardCoins, "MISSION")
                                                missionRefresh++
                                                history = voucherManager.getHistory()
                                                feedbackError = false
                                                feedbackText = "تم استلام +${mission.rewardCoins} عملة!"
                                                onAddDemoPack(mission.rewardCoins)
                                            }
                                        },
                                        enabled = !claimed,
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (claimed) DividerPlum else MintOnline,
                                            contentColor = ObsidianBg
                                        ),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Text(if (claimed) "تم" else "+${mission.rewardCoins}")
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 3: Recharge History
                else -> {
                    if (history.isEmpty()) {
                        Surface(color = ElevatedPlum, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "لا توجد عمليات شحن مسجلة بعد.",
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(24.dp)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            history.take(5).forEach { item ->
                                Surface(color = ElevatedPlum, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(item.method, color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                                            Text("${item.reference} • ${item.timestampLabel}", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                                        }
                                        Text("+${item.amount} 🪙", color = MintOnline, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateMomentSheet(
    onDismiss: () -> Unit,
    onPost: (caption: String, tag: String, themeIndex: Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var caption by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("DAILY") }
    var themeIndex by remember { mutableIntStateOf(1) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MidnightSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("مشاركة لحظة جديدة", style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary))

            OutlinedTextField(
                value = caption,
                onValueChange = { if (it.length <= 300) caption = it },
                label = { Text("ماذا يحدث معك الآن؟", color = TextSecondary) },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CoralPrimary,
                    unfocusedBorderColor = DividerPlum,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = ElevatedPlum,
                    unfocusedContainerColor = ElevatedPlum
                ),
                modifier = Modifier.fillMaxWidth().testTag("moment_caption_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("DAILY" to "يومي", "LIVE" to "بث مباشر", "PARTY" to "حفلة", "PK" to "تحدي PK").forEach { (key, label) ->
                    val active = tag == key
                    Surface(
                        color = if (active) CoralPrimary else ElevatedPlum,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { tag = key }
                    ) {
                        Text(
                            text = label,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            Button(
                onClick = { if (caption.isNotBlank()) onPost(caption, tag, themeIndex) },
                enabled = caption.isNotBlank(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("publish_moment_button")
            ) {
                Text("نشر اللحظة", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
