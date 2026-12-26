package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.LocalAccessStore
import com.example.auth.signOutUser
import com.example.data.NabdRepository
import com.example.ui.MainTab
import com.example.ui.NabdViewModel
import com.example.ui.PreviewModeShell
import com.example.ui.UiState
import com.example.ui.components.CreateMomentSheet
import com.example.ui.components.GoLiveSheet
import com.example.ui.components.LeaderboardSheet
import com.example.ui.components.NabdBottomBar
import com.example.ui.components.WalletSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveRoomScreen
import com.example.ui.screens.MomentsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MintOnline
import com.example.ui.theme.NabdLiveTheme
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NabdLiveTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    NabdAppRoot()
                }
            }
        }
    }
}

@Composable
private fun NabdAppRoot() {
    val context = LocalContext.current
    val localStore = remember(context) { LocalAccessStore(context) }
    val auth = remember { Firebase.auth }
    var currentUser by remember { mutableStateOf(auth.currentUser) }
    var previewSession by remember { mutableStateOf(localStore.getActiveSession()) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    when {
        user != null -> {
            val uid = user.uid
            val displayName = user.displayName ?: user.email?.substringBefore("@") ?: "نجم نبض"
            val photoUrl = user.photoUrl?.toString()
            key(uid) {
                NabdMainShell(
                    currentUserId = uid,
                    initialDisplayName = displayName,
                    initialPhotoUrl = photoUrl
                )
            }
        }
        previewSession != null -> {
            val session = previewSession!!
            key("preview_${session.userId}") {
                PreviewModeShell(
                    session = session,
                    localStore = localStore,
                    onGoogleAuthSuccess = {
                        localStore.signOut()
                        previewSession = null
                        currentUser = auth.currentUser
                    },
                    onSignOut = {
                        localStore.signOut()
                        previewSession = null
                    }
                )
            }
        }
        else -> {
            AuthScreen(
                localStore = localStore,
                onGoogleAuthSuccess = {
                    localStore.signOut()
                    previewSession = null
                    currentUser = auth.currentUser
                },
                onLocalPreviewSuccess = { session ->
                    previewSession = session
                }
            )
        }
    }
}

@Composable
private fun NabdMainShell(
    currentUserId: String,
    initialDisplayName: String,
    initialPhotoUrl: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: NabdViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                NabdViewModel(
                    repository = NabdRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName,
                    initialPhotoUrl = initialPhotoUrl
                )
            }
        }
    )

    val activeTab by vm.activeTab.collectAsStateWithLifecycle()
    val selectedCategory by vm.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val rooms by vm.allRooms.collectAsStateWithLifecycle()
    val profileState by vm.userProfileState.collectAsStateWithLifecycle()
    val following by vm.followingState.collectAsStateWithLifecycle()
    val giftLogs by vm.giftLogsState.collectAsStateWithLifecycle()
    val momentsState by vm.momentsState.collectAsStateWithLifecycle()
    val activeRoom by vm.activeRoom.collectAsStateWithLifecycle()
    val roomMessages by vm.roomMessages.collectAsStateWithLifecycle()
    val roomSeats by vm.roomSeats.collectAsStateWithLifecycle()
    val giftBursts by vm.giftBursts.collectAsStateWithLifecycle()
    val heartCounter by vm.heartBurstCounter.collectAsStateWithLifecycle()
    val pkSecondsLeft by vm.pkSecondsLeft.collectAsStateWithLifecycle()
    val showGoLiveSheet by vm.showGoLiveSheet.collectAsStateWithLifecycle()
    val showWalletSheet by vm.showWalletSheet.collectAsStateWithLifecycle()
    val showCreateMomentSheet by vm.showCreateMomentSheet.collectAsStateWithLifecycle()
    val showLeaderboardSheet by vm.showLeaderboardSheet.collectAsStateWithLifecycle()
    val luckyWinBanner by vm.luckyWinBanner.collectAsStateWithLifecycle()
    val recentLuckyWins by vm.recentLuckyWins.collectAsStateWithLifecycle()
    val totalLuckyReturned by vm.totalLuckyReturned.collectAsStateWithLifecycle()
    val toast by vm.toast.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val coins = profile?.coins ?: 2000L
    val bonusClaimedToday = profile?.lastCheckInDay == vm.todayKey()

    LaunchedEffect(toast?.id) {
        if (toast != null) {
            delay(2800L)
            vm.clearToast()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val currentRoom = activeRoom
        if (currentRoom != null) {
            val isFollowingHost = following.any { it.targetId == currentRoom.hostId || it.id == currentRoom.hostId }
            LiveRoomScreen(
                room = currentRoom,
                currentUserId = currentUserId,
                coins = coins,
                isFollowingHost = isFollowingHost,
                messages = roomMessages,
                seats = roomSeats,
                giftBursts = giftBursts,
                heartCounter = heartCounter,
                pkSecondsLeft = pkSecondsLeft,
                onClose = { vm.endActiveRoom() },
                onToggleFollow = { vm.toggleFollow(currentRoom.hostId, currentRoom.hostName, currentRoom.hostLevel) },
                onSendMessage = { vm.sendChatMessage(it) },
                onSendHeart = { vm.sendHeartLike() },
                onSendGift = { gift, combo, boostHost -> vm.sendGift(gift, combo, boostHost) },
                onOpenWallet = { vm.openWalletSheet(true) },
                onSeatClick = { vm.toggleVoiceSeat(it) },
                onToggleMyMic = { vm.toggleMyMicMute() },
                totalLuckyReturned = totalLuckyReturned,
                luckyWinBanner = luckyWinBanner,
                onCycleTheme = { vm.cycleRoomTheme() }
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isExpanded = maxWidth >= 840.dp

                if (isExpanded) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        NavigationRail(
                            containerColor = MidnightSurface,
                            header = {
                                FloatingActionButton(
                                    onClick = { vm.openGoLiveSheet(true) },
                                    containerColor = CoralPrimary,
                                    contentColor = Color.White,
                                    modifier = Modifier.padding(top = 12.dp)
                                ) {
                                    Icon(Icons.Rounded.Videocam, contentDescription = "بدء بث مباشر")
                                }
                            },
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            val items = listOf(
                                Triple(MainTab.HOME, "الرئيسية", Icons.Rounded.Home),
                                Triple(MainTab.PARTY, "حفلات", Icons.Rounded.Groups),
                                Triple(MainTab.MOMENTS, "لحظات", Icons.Rounded.AutoAwesome),
                                Triple(MainTab.PROFILE, "حسابي", Icons.Rounded.Person)
                            )
                            items.forEach { (tab, label, icon) ->
                                NavigationRailItem(
                                    selected = activeTab == tab,
                                    onClick = { vm.selectTab(tab) },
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

                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            ActiveTabContent(
                                activeTab = activeTab,
                                rooms = rooms,
                                coins = coins,
                                selectedCategory = selectedCategory,
                                searchQuery = searchQuery,
                                momentsState = momentsState,
                                currentUserId = currentUserId,
                                profile = profile,
                                fallbackName = initialDisplayName,
                                following = following,
                                giftLogs = giftLogs,
                                bonusClaimedToday = bonusClaimedToday,
                                vm = vm,
                                onSignOut = {
                                    vm.leaveRoom()
                                    signOutUser(credentialManager, scope)
                                }
                            )
                        }
                    }
                } else {
                    ActiveTabContent(
                        activeTab = activeTab,
                        rooms = rooms,
                        coins = coins,
                        selectedCategory = selectedCategory,
                        searchQuery = searchQuery,
                        momentsState = momentsState,
                        currentUserId = currentUserId,
                        profile = profile,
                        fallbackName = initialDisplayName,
                        following = following,
                        giftLogs = giftLogs,
                        bonusClaimedToday = bonusClaimedToday,
                        vm = vm,
                        onSignOut = {
                            vm.leaveRoom()
                            signOutUser(credentialManager, scope)
                        }
                    )

                    NabdBottomBar(
                        activeTab = activeTab,
                        onTabSelected = { vm.selectTab(it) },
                        onGoLiveClick = { vm.openGoLiveSheet(true) },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }

        // Modal Sheets
        if (showGoLiveSheet) {
            GoLiveSheet(
                onDismiss = { vm.openGoLiveSheet(false) },
                onLaunchRoom = { title, category, roomType, themeIndex, opponent ->
                    vm.createAndEnterRoom(title, category, roomType, themeIndex, opponent)
                }
            )
        }

        if (showWalletSheet) {
            WalletSheet(
                coins = coins,
                bonusClaimedToday = bonusClaimedToday,
                onDismiss = { vm.openWalletSheet(false) },
                onClaimDailyBonus = { vm.claimDailyBonus() },
                onAddDemoPack = { vm.addDemoCoinPack(it) }
            )
        }

        if (showCreateMomentSheet) {
            CreateMomentSheet(
                onDismiss = { vm.openCreateMomentSheet(false) },
                onPost = { caption, tag, themeIdx -> vm.createMoment(caption, tag, themeIdx) }
            )
        }

        if (showLeaderboardSheet) {
            LeaderboardSheet(
                recentLuckyWins = recentLuckyWins,
                onDismiss = { vm.openLeaderboardSheet(false) }
            )
        }

        // Animated Feedback Toast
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

@Composable
private fun ActiveTabContent(
    activeTab: MainTab,
    rooms: List<com.example.data.LiveRoom>,
    coins: Long,
    selectedCategory: String,
    searchQuery: String,
    momentsState: UiState<List<com.example.data.MomentPost>>,
    currentUserId: String,
    profile: com.example.data.UserProfile?,
    fallbackName: String,
    following: List<com.example.data.FollowEntry>,
    giftLogs: List<com.example.data.GiftLog>,
    bonusClaimedToday: Boolean,
    vm: NabdViewModel,
    onSignOut: () -> Unit
) {
    when (activeTab) {
        MainTab.HOME -> HomeScreen(
            isPartyOnlyMode = false,
            rooms = rooms,
            coins = coins,
            selectedCategory = selectedCategory,
            searchQuery = searchQuery,
            onCategorySelected = { vm.selectCategory(it) },
            onSearchQueryChange = { vm.updateSearchQuery(it) },
            onRoomClick = { vm.enterRoom(it) },
            onGoLiveClick = { vm.openGoLiveSheet(true) },
            onWalletClick = { vm.openWalletSheet(true) },
            onDailyBonusClick = { vm.claimDailyBonus() },
            onLeaderboardClick = { vm.openLeaderboardSheet(true) }
        )
        MainTab.PARTY -> HomeScreen(
            isPartyOnlyMode = true,
            rooms = rooms,
            coins = coins,
            selectedCategory = "PARTY",
            searchQuery = searchQuery,
            onCategorySelected = { vm.selectCategory(it) },
            onSearchQueryChange = { vm.updateSearchQuery(it) },
            onRoomClick = { vm.enterRoom(it) },
            onGoLiveClick = { vm.openGoLiveSheet(true) },
            onWalletClick = { vm.openWalletSheet(true) },
            onDailyBonusClick = { vm.claimDailyBonus() },
            onLeaderboardClick = { vm.openLeaderboardSheet(true) }
        )
        MainTab.MOMENTS -> MomentsScreen(
            momentsState = momentsState,
            currentUserId = currentUserId,
            onCreateMomentClick = { vm.openCreateMomentSheet(true) },
            onLikeMoment = { vm.likeMoment(it) },
            onDeleteMoment = { vm.deleteMoment(it) }
        )
        MainTab.PROFILE -> ProfileScreen(
            profile = profile,
            fallbackName = fallbackName,
            following = following,
            giftLogs = giftLogs,
            bonusClaimedToday = bonusClaimedToday,
            onOpenWallet = { vm.openWalletSheet(true) },
            onClaimDailyBonus = { vm.claimDailyBonus() },
            onUpdateProfile = { name, bio, photo -> vm.updateProfile(name, bio, photo) },
            onSignOut = onSignOut,
            onOpenLeaderboard = { vm.openLeaderboardSheet(true) },
            onGoLiveClick = { vm.openGoLiveSheet(true) },
            onOpenPartyRooms = { vm.selectTab(MainTab.PARTY) }
        )
    }
}
