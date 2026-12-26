package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.auth.LocalAccessStore
import com.example.auth.LocalPreviewSession
import com.example.auth.onGoogleSignInClicked
import com.example.data.FollowEntry
import com.example.data.GiftBurstEvent
import com.example.data.GiftItem
import com.example.data.GiftLog
import com.example.data.LiveRoom
import com.example.data.LuckyWinEvent
import com.example.data.MomentPost
import com.example.data.NabdCatalog
import com.example.data.RoomMessage
import com.example.data.UserProfile
import com.example.data.VoiceSeat
import com.example.ui.components.CreateMomentSheet
import com.example.ui.components.GoLiveSheet
import com.example.ui.components.LeaderboardSheet
import com.example.ui.components.NabdBottomBar
import com.example.ui.components.WalletSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveRoomScreen
import com.example.ui.screens.MomentsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MintOnline
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Fully interactive local Watch/Preview shell unlocked via ID + Password.
 * Never issues Firestore queries while unauthenticated in Firebase Auth.
 */
@Composable
fun PreviewModeShell(
    session: LocalPreviewSession,
    localStore: LocalAccessStore,
    onGoogleAuthSuccess: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var selectedCategory by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf(session.displayName) }
    var bio by remember { mutableStateOf("وضع المشاهدة • آيدي الدخول: ${session.userId}") }
    var coins by remember { mutableLongStateOf(2000L) }
    var bonusClaimed by remember { mutableStateOf(false) }

    val customRooms = remember { mutableStateListOf<LiveRoom>() }
    val following = remember { mutableStateListOf<FollowEntry>() }
    val giftLogs = remember { mutableStateListOf<GiftLog>() }
    val moments = remember {
        mutableStateListOf(
            MomentPost(
                id = "preview_m1",
                authorId = "showcase_host_1",
                authorName = "سارة المنصور",
                authorLevel = 28,
                caption = "تحدي القمة الناري يبدأ بعد قليل، كونوا جاهزين! 🔥👑",
                tag = "PK",
                likesCount = 148,
                themeIndex = 0
            ),
            MomentPost(
                id = "preview_m2",
                authorId = "showcase_host_2",
                authorName = "ماجد الخليلي",
                authorLevel = 22,
                caption = "أمسية موسيقية هادئة الليلة على 8 مقاعد صوتية في نبض لايف 🎶",
                tag = "PARTY",
                likesCount = 92,
                themeIndex = 1
            )
        )
    }

    var activeRoom by remember { mutableStateOf<LiveRoom?>(null) }
    val roomMessages = remember { mutableStateListOf<RoomMessage>() }
    val roomSeats = remember { mutableStateListOf<VoiceSeat>() }
    val giftBursts = remember { mutableStateListOf<GiftBurstEvent>() }
    var heartCounter by remember { mutableLongStateOf(0L) }
    var pkSecondsLeft by remember { mutableIntStateOf(180) }
    var seq by remember { mutableLongStateOf(1L) }

    var showGoLiveSheet by remember { mutableStateOf(false) }
    var showWalletSheet by remember { mutableStateOf(false) }
    var showCreateMomentSheet by remember { mutableStateOf(false) }
    var showLeaderboardSheet by remember { mutableStateOf(false) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var luckyWinBanner by remember { mutableStateOf<LuckyWinEvent?>(null) }
    val recentLuckyWins = remember { mutableStateListOf<LuckyWinEvent>() }
    var totalLuckyReturned by remember { mutableLongStateOf(0L) }
    var toast by remember { mutableStateOf<NabdToast?>(null) }

    fun pushToast(msg: String, isError: Boolean = false) {
        toast = NabdToast(id = seq++, message = msg, isError = isError)
    }

    LaunchedEffect(toast?.id) {
        if (toast != null) {
            delay(2600L)
            toast = null
        }
    }

    LaunchedEffect(luckyWinBanner?.id) {
        if (luckyWinBanner != null) {
            delay(3800L)
            luckyWinBanner = null
        }
    }

    LaunchedEffect(activeRoom?.id) {
        val room = activeRoom ?: return@LaunchedEffect
        if (room.category == "PK") {
            pkSecondsLeft = 180
            while (pkSecondsLeft > 0 && activeRoom?.id == room.id) {
                delay(1000L)
                pkSecondsLeft--
            }
        }
    }

    fun openRoom(room: LiveRoom) {
        activeRoom = room
        giftBursts.clear()
        roomMessages.clear()
        roomMessages.addAll(
            listOf(
                RoomMessage(id = "sys_1", senderName = "نبض لايف", senderLevel = 99, text = "أهلاً بك يا $displayName في وضع المشاهدة!", msgType = "SYSTEM"),
                RoomMessage(id = "c_1", senderName = "ريم العتيبي", senderLevel = 14, text = "منور البث! ✨", msgType = "CHAT"),
                RoomMessage(id = "c_2", senderName = "فيصل الدوسري", senderLevel = 21, text = "أرسل وردة حمراء ×5", msgType = "GIFT", giftEmoji = "🌹")
            )
        )
        roomSeats.clear()
        if (room.roomType == "PARTY") {
            roomSeats.addAll(
                listOf(
                    VoiceSeat(seatIndex = 0, occupantId = room.hostId, occupantName = room.hostName, occupantLevel = room.hostLevel, muted = false),
                    VoiceSeat(seatIndex = 1, occupantId = "guest_a", occupantName = "لجين", occupantLevel = 15, muted = false),
                    VoiceSeat(seatIndex = 2, occupantId = "guest_b", occupantName = "زياد", occupantLevel = 11, muted = true)
                )
            )
        }
    }

    val filteredRooms = remember(selectedCategory, searchQuery, customRooms.size) {
        (customRooms + NabdCatalog.featuredShowcaseRooms).filter { room ->
            val catOk = when (selectedCategory) {
                "ALL" -> true
                "PARTY" -> room.roomType == "PARTY" || room.category == "PARTY"
                else -> room.category == selectedCategory
            }
            val q = searchQuery.trim()
            val qOk = q.isEmpty() || room.title.contains(q, ignoreCase = true) || room.hostName.contains(q, ignoreCase = true)
            catOk && qOk
        }
    }

    val previewProfile = remember(displayName, bio, coins, following.size) {
        UserProfile(
            id = session.userId,
            userId = session.userId,
            displayName = displayName,
            bio = bio,
            coins = coins,
            diamonds = 0L,
            level = 1L,
            followersCount = 0L,
            followingCount = following.size.toLong()
        )
    }

    val sendGiftAction: (GiftItem, Int, Boolean) -> Unit = { gift, combo, boostHost ->
        val room = activeRoom
        val total = gift.cost * combo
        if (room != null) {
            if (coins < total) {
                pushToast("رصيدك غير كافٍ، أضف عملات افتراضية من المحفظة", isError = true)
                showWalletSheet = true
            } else {
                val (luckyMultiplier, luckyBonus) = NabdCatalog.rollLuckyReturn(gift, combo)
                coins = coins - total + luckyBonus
                giftLogs.add(
                    0,
                    GiftLog(
                        id = "gl_${seq++}",
                        roomId = room.id,
                        roomTitle = room.title,
                        giftId = gift.id,
                        giftName = gift.name,
                        giftEmoji = gift.emoji,
                        cost = total,
                        combo = combo.toLong(),
                        recipientName = room.hostName
                    )
                )
                val chatText = if (luckyBonus > 0L) {
                    "أرسل ${gift.name} ×$combo وفاز بمردود حظ ×$luckyMultiplier (+$luckyBonus عملة افتراضية)!"
                } else {
                    "أرسل ${gift.name} ×$combo"
                }
                roomMessages.add(
                    RoomMessage(
                        id = "gm_${seq++}",
                        senderId = session.userId,
                        senderName = displayName,
                        senderLevel = 1L,
                        text = chatText,
                        msgType = "GIFT",
                        giftEmoji = gift.emoji
                    )
                )
                if (room.category == "PK") {
                    activeRoom = if (boostHost) room.copy(pkScoreHost = room.pkScoreHost + total)
                    else room.copy(pkScoreOpponent = room.pkScoreOpponent + total)
                }
                val burst = GiftBurstEvent(
                    id = seq++,
                    senderName = displayName,
                    giftName = gift.name,
                    emoji = gift.emoji,
                    combo = combo,
                    isLucky = luckyBonus > 0L,
                    luckyBonus = luckyBonus,
                    luckyMultiplier = luckyMultiplier
                )
                giftBursts.add(burst)
                if (luckyBonus > 0L) {
                    val winEvent = LuckyWinEvent(
                        id = seq++,
                        winnerName = displayName,
                        giftName = gift.name,
                        giftEmoji = gift.emoji,
                        multiplier = luckyMultiplier,
                        bonusCoins = luckyBonus
                    )
                    luckyWinBanner = winEvent
                    recentLuckyWins.add(0, winEvent)
                    if (recentLuckyWins.size > 20) recentLuckyWins.removeAt(recentLuckyWins.lastIndex)
                    totalLuckyReturned += luckyBonus
                }
                heartCounter++
                scope.launch {
                    delay(3000L)
                    giftBursts.removeAll { it.id == burst.id }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        val currentRoom = activeRoom
        if (currentRoom != null) {
            LiveRoomScreen(
                room = currentRoom,
                currentUserId = session.userId,
                coins = coins,
                isFollowingHost = following.any { it.targetId == currentRoom.hostId },
                messages = roomMessages,
                seats = roomSeats,
                giftBursts = giftBursts,
                heartCounter = heartCounter,
                pkSecondsLeft = pkSecondsLeft,
                onClose = { activeRoom = null },
                onToggleFollow = {
                    val idx = following.indexOfFirst { it.targetId == currentRoom.hostId }
                    if (idx >= 0) {
                        following.removeAt(idx)
                        pushToast("تم إلغاء متابعة ${currentRoom.hostName}")
                    } else {
                        following.add(FollowEntry(targetId = currentRoom.hostId, targetName = currentRoom.hostName, targetLevel = currentRoom.hostLevel))
                        pushToast("تمت متابعة ${currentRoom.hostName}")
                    }
                },
                onSendMessage = { txt ->
                    if (txt.isNotBlank()) {
                        roomMessages.add(RoomMessage(id = "m_${seq++}", senderId = session.userId, senderName = displayName, senderLevel = 1L, text = txt.trim().take(200), msgType = "CHAT"))
                    }
                },
                onSendHeart = {
                    heartCounter++
                    activeRoom = currentRoom.copy(likesCount = currentRoom.likesCount + 1L)
                },
                onSendGift = sendGiftAction,
                onOpenWallet = { showWalletSheet = true },
                onSeatClick = { seatIdx ->
                    val existing = roomSeats.firstOrNull { it.seatIndex.toInt() == seatIdx }
                    if (existing != null && existing.occupantId == session.userId) {
                        roomSeats.remove(existing)
                    } else if (existing != null && existing.occupantId.isNotEmpty()) {
                        pushToast("هذا المقعد مشغول حالياً", isError = true)
                    } else {
                        roomSeats.add(VoiceSeat(seatIndex = seatIdx.toLong(), occupantId = session.userId, occupantName = displayName, occupantLevel = 1L, muted = false))
                    }
                },
                onToggleMyMic = {
                    val idx = roomSeats.indexOfFirst { it.occupantId == session.userId }
                    if (idx >= 0) {
                        roomSeats[idx] = roomSeats[idx].copy(muted = !roomSeats[idx].muted)
                    } else {
                        pushToast("اجلس على مقعد صوتي أولاً")
                    }
                },
                totalLuckyReturned = totalLuckyReturned,
                luckyWinBanner = luckyWinBanner,
                onCycleTheme = {
                    activeRoom = currentRoom.copy(themeIndex = (currentRoom.themeIndex + 1L) % 6L)
                }
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isExpanded = maxWidth >= 840.dp
                val content: @Composable () -> Unit = {
                    when (activeTab) {
                        MainTab.HOME -> HomeScreen(
                            isPartyOnlyMode = false,
                            rooms = filteredRooms,
                            coins = coins,
                            selectedCategory = selectedCategory,
                            searchQuery = searchQuery,
                            onCategorySelected = { selectedCategory = it },
                            onSearchQueryChange = { searchQuery = it },
                            onRoomClick = { openRoom(it) },
                            onGoLiveClick = { showGoLiveSheet = true },
                            onWalletClick = { showWalletSheet = true },
                            onDailyBonusClick = {
                                if (bonusClaimed) pushToast("تم استلام مكافأتك اليومية بالفعل")
                                else {
                                    bonusClaimed = true
                                    coins += 300L
                                    pushToast("تمت إضافة 300 عملة افتراضية!")
                                }
                            },
                            onLeaderboardClick = { showLeaderboardSheet = true }
                        )
                        MainTab.PARTY -> HomeScreen(
                            isPartyOnlyMode = true,
                            rooms = filteredRooms,
                            coins = coins,
                            selectedCategory = "PARTY",
                            searchQuery = searchQuery,
                            onCategorySelected = { selectedCategory = it },
                            onSearchQueryChange = { searchQuery = it },
                            onRoomClick = { openRoom(it) },
                            onGoLiveClick = { showGoLiveSheet = true },
                            onWalletClick = { showWalletSheet = true },
                            onDailyBonusClick = {
                                if (!bonusClaimed) {
                                    bonusClaimed = true
                                    coins += 300L
                                    pushToast("تمت إضافة 300 عملة افتراضية!")
                                }
                            },
                            onLeaderboardClick = { showLeaderboardSheet = true }
                        )
                        MainTab.MOMENTS -> MomentsScreen(
                            momentsState = UiState.Success(moments.toList()),
                            currentUserId = session.userId,
                            onCreateMomentClick = { showCreateMomentSheet = true },
                            onLikeMoment = { id ->
                                val idx = moments.indexOfFirst { it.id == id }
                                if (idx >= 0) moments[idx] = moments[idx].copy(likesCount = moments[idx].likesCount + 1L)
                            },
                            onDeleteMoment = { id -> moments.removeAll { it.id == id } }
                        )
                        MainTab.PROFILE -> ProfileScreen(
                            profile = previewProfile,
                            fallbackName = displayName,
                            following = following,
                            giftLogs = giftLogs,
                            bonusClaimedToday = bonusClaimed,
                            onOpenWallet = { showWalletSheet = true },
                            onClaimDailyBonus = {
                                if (!bonusClaimed) {
                                    bonusClaimed = true
                                    coins += 300L
                                    pushToast("تمت إضافة 300 عملة افتراضية!")
                                }
                            },
                            onUpdateProfile = { name, newBio, _ ->
                                displayName = name.trim().ifBlank { displayName }
                                bio = newBio.trim()
                                localStore.updateDisplayName(displayName)
                                pushToast("تم تحديث بياناتك محلياً")
                            },
                            onSignOut = onSignOut,
                            onOpenLeaderboard = { showLeaderboardSheet = true },
                            onGoLiveClick = { showGoLiveSheet = true },
                            onOpenPartyRooms = { activeTab = MainTab.PARTY },
                            topBanner = {
                                Surface(
                                    color = MidnightSurface,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TextButton(
                                            onClick = { showChangePasswordDialog = true },
                                            modifier = Modifier.testTag("change_password_button")
                                        ) {
                                            Icon(Icons.Rounded.Key, contentDescription = null, tint = GoldCoin)
                                            Spacer(modifier = Modifier.padding(2.dp))
                                            Text("تغيير كلمة المرور", color = GoldCoin)
                                        }
                                        TextButton(
                                            onClick = {
                                                onGoogleSignInClicked(
                                                    context = context,
                                                    credentialManager = credentialManager,
                                                    scope = scope,
                                                    onAuthSuccess = onGoogleAuthSuccess,
                                                    onAuthError = { pushToast(it, isError = true) }
                                                )
                                            }
                                        ) {
                                            Text("ربط بحساب Google", color = MintOnline)
                                        }
                                    }
                                }
                            }
                        )
                    }
                }

                if (isExpanded) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        NavigationRail(
                            containerColor = MidnightSurface,
                            header = {
                                FloatingActionButton(
                                    onClick = { showGoLiveSheet = true },
                                    containerColor = CoralPrimary,
                                    contentColor = Color.White,
                                    modifier = Modifier.padding(top = 12.dp)
                                ) { Icon(Icons.Rounded.Videocam, contentDescription = "بدء بث مباشر") }
                            },
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            listOf(
                                Triple(MainTab.HOME, "الرئيسية", Icons.Rounded.Home),
                                Triple(MainTab.PARTY, "حفلات", Icons.Rounded.Groups),
                                Triple(MainTab.MOMENTS, "لحظات", Icons.Rounded.AutoAwesome),
                                Triple(MainTab.PROFILE, "حسابي", Icons.Rounded.Person)
                            ).forEach { (tab, label, icon) ->
                                NavigationRailItem(
                                    selected = activeTab == tab,
                                    onClick = { activeTab = tab },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = CoralPrimary,
                                        selectedTextColor = CoralPrimary,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary
                                    )
                                )
                            }
                        }
                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) { content() }
                    }
                } else {
                    content()
                    NabdBottomBar(
                        activeTab = activeTab,
                        onTabSelected = { activeTab = it },
                        onGoLiveClick = { showGoLiveSheet = true },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }

        if (showGoLiveSheet) {
            GoLiveSheet(
                onDismiss = { showGoLiveSheet = false },
                onLaunchRoom = { title, category, roomType, themeIndex, opponent ->
                    val room = LiveRoom(
                        id = "preview_room_${seq++}",
                        hostId = session.userId,
                        hostName = displayName,
                        hostLevel = 1L,
                        title = title,
                        category = category,
                        roomType = roomType,
                        status = "live",
                        themeIndex = themeIndex.toLong(),
                        viewerCount = 1L,
                        pkOpponentName = opponent,
                        seatCount = if (roomType == "PARTY") 8L else 0L,
                        showcaseOnly = true
                    )
                    customRooms.add(0, room)
                    showGoLiveSheet = false
                    openRoom(room)
                    pushToast("تم تشغيل غرفة المعاينة محلياً")
                }
            )
        }

        if (showWalletSheet) {
            WalletSheet(
                coins = coins,
                bonusClaimedToday = bonusClaimed,
                onDismiss = { showWalletSheet = false },
                onClaimDailyBonus = {
                    if (!bonusClaimed) {
                        bonusClaimed = true
                        coins += 300L
                        pushToast("تمت إضافة 300 عملة افتراضية!")
                    }
                },
                onAddDemoPack = { amt ->
                    coins += amt
                    showWalletSheet = false
                    pushToast("تمت إضافة $amt عملة ترفيهية!")
                }
            )
        }

        if (showCreateMomentSheet) {
            CreateMomentSheet(
                onDismiss = { showCreateMomentSheet = false },
                onPost = { caption, tag, themeIdx ->
                    moments.add(
                        0,
                        MomentPost(
                            id = "pm_${seq++}",
                            authorId = session.userId,
                            authorName = displayName,
                            authorLevel = 1L,
                            caption = caption,
                            tag = tag,
                            likesCount = 0L,
                            themeIndex = themeIdx.toLong()
                        )
                    )
                    showCreateMomentSheet = false
                    pushToast("تم نشر لحظتك في وضع المشاهدة")
                }
            )
        }

        if (showLeaderboardSheet) {
            LeaderboardSheet(
                recentLuckyWins = recentLuckyWins,
                onDismiss = { showLeaderboardSheet = false }
            )
        }

        if (showChangePasswordDialog) {
            var oldPass by remember { mutableStateOf("") }
            var newPass by remember { mutableStateOf("") }
            var err by remember { mutableStateOf<String?>(null) }
            AlertDialog(
                onDismissRequest = { showChangePasswordDialog = false },
                containerColor = MidnightSurface,
                title = { Text("تغيير كلمة المرور المحلية", color = TextPrimary) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = oldPass,
                            onValueChange = { oldPass = it },
                            label = { Text("كلمة المرور الحالية") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = newPass,
                            onValueChange = { newPass = it },
                            label = { Text("كلمة المرور الجديدة (4+ أحرف)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true
                        )
                        if (err != null) Text(err!!, color = LiveCrimson, style = MaterialTheme.typography.bodyMedium)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            localStore.updatePassword(oldPass, newPass)
                                .onSuccess {
                                    showChangePasswordDialog = false
                                    pushToast("تم تحديث كلمة المرور بنجاح")
                                }
                                .onFailure { err = it.message ?: "تعذر تغيير كلمة المرور" }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                    ) { Text("تحديث") }
                },
                dismissButton = {
                    TextButton(onClick = { showChangePasswordDialog = false }) { Text("إلغاء", color = TextSecondary) }
                }
            )
        }

        AnimatedVisibility(
            visible = toast != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp, start = 20.dp, end = 20.dp)
        ) {
            toast?.let { t ->
                Surface(
                    color = if (t.isError) LiveCrimson.copy(alpha = 0.94f) else MintOnline.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(50),
                    shadowElevation = 8.dp
                ) {
                    Text(
                        text = t.message,
                        color = if (t.isError) TextPrimary else ObsidianBg,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
