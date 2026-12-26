package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FollowEntry
import com.example.data.GiftBurstEvent
import com.example.data.GiftItem
import com.example.data.GiftLog
import com.example.data.LiveRoom
import com.example.data.MomentPost
import com.example.data.NabdCatalog
import com.example.data.NabdRepository
import com.example.data.RoomMessage
import com.example.data.UserProfile
import com.example.data.VoiceSeat
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class MainTab {
    HOME, PARTY, MOMENTS, PROFILE
}

data class NabdToast(
    val id: Long,
    val message: String,
    val isError: Boolean = false
)

class NabdViewModel(
    private val repository: NabdRepository,
    val currentUserId: String,
    private val initialDisplayName: String,
    private val initialPhotoUrl: String?
) : ViewModel() {

    private companion object {
        const val TAG = "NabdVM"
        const val STOP_TIMEOUT_MS = 5000L
    }

    private val _activeTab = MutableStateFlow(MainTab.HOME)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _selectedCategory = MutableStateFlow("ALL")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _toast = MutableStateFlow<NabdToast?>(null)
    val toast: StateFlow<NabdToast?> = _toast.asStateFlow()

    // Modal sheets
    private val _showGoLiveSheet = MutableStateFlow(false)
    val showGoLiveSheet: StateFlow<Boolean> = _showGoLiveSheet.asStateFlow()

    private val _showWalletSheet = MutableStateFlow(false)
    val showWalletSheet: StateFlow<Boolean> = _showWalletSheet.asStateFlow()

    private val _showCreateMomentSheet = MutableStateFlow(false)
    val showCreateMomentSheet: StateFlow<Boolean> = _showCreateMomentSheet.asStateFlow()

    private val _showLeaderboardSheet = MutableStateFlow(false)
    val showLeaderboardSheet: StateFlow<Boolean> = _showLeaderboardSheet.asStateFlow()

    private val _luckyWinBanner = MutableStateFlow<com.example.data.LuckyWinEvent?>(null)
    val luckyWinBanner: StateFlow<com.example.data.LuckyWinEvent?> = _luckyWinBanner.asStateFlow()

    private val _recentLuckyWins = MutableStateFlow<List<com.example.data.LuckyWinEvent>>(emptyList())
    val recentLuckyWins: StateFlow<List<com.example.data.LuckyWinEvent>> = _recentLuckyWins.asStateFlow()

    private val _totalLuckyReturned = MutableStateFlow(0L)
    val totalLuckyReturned: StateFlow<Long> = _totalLuckyReturned.asStateFlow()

    // Active Live Room
    private val _activeRoom = MutableStateFlow<LiveRoom?>(null)
    val activeRoom: StateFlow<LiveRoom?> = _activeRoom.asStateFlow()

    private val _roomMessages = MutableStateFlow<List<RoomMessage>>(emptyList())
    val roomMessages: StateFlow<List<RoomMessage>> = _roomMessages.asStateFlow()

    private val _roomSeats = MutableStateFlow<List<VoiceSeat>>(emptyList())
    val roomSeats: StateFlow<List<VoiceSeat>> = _roomSeats.asStateFlow()

    private val _giftBursts = MutableStateFlow<List<GiftBurstEvent>>(emptyList())
    val giftBursts: StateFlow<List<GiftBurstEvent>> = _giftBursts.asStateFlow()

    private val _heartBurstCounter = MutableStateFlow(0L)
    val heartBurstCounter: StateFlow<Long> = _heartBurstCounter.asStateFlow()

    private val _pkSecondsLeft = MutableStateFlow(180)
    val pkSecondsLeft: StateFlow<Int> = _pkSecondsLeft.asStateFlow()

    private var roomMessagesJob: Job? = null
    private var roomSeatsJob: Job? = null
    private var pkTimerJob: Job? = null
    private var eventSeq = 1L

    // Real-time Firestore profile
    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
            .catch { error ->
                val fe = unwrapFirestoreError(error)
                if (fe == null && error is CancellationException) throw error
                Log.w(TAG, "Profile observe error", fe ?: error)
                emit(UiState.Error((fe ?: error).localizedMessage ?: "تعذر تحميل الملف الشخصي"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val followingState: StateFlow<List<FollowEntry>> =
        repository.observeFollowing(currentUserId)
            .catch { error ->
                val fe = unwrapFirestoreError(error)
                if (fe == null && error is CancellationException) throw error
                Log.w(TAG, "Following observe error", fe ?: error)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val giftLogsState: StateFlow<List<GiftLog>> =
        repository.observeGiftLogs(currentUserId)
            .catch { error ->
                val fe = unwrapFirestoreError(error)
                if (fe == null && error is CancellationException) throw error
                Log.w(TAG, "Gift logs observe error", fe ?: error)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private val firestoreRoomsFlow = repository.observeLiveRooms()
        .catch { error ->
            val fe = unwrapFirestoreError(error)
            if (fe == null && error is CancellationException) throw error
            Log.w(TAG, "Rooms observe error", fe ?: error)
            emit(emptyList())
        }

    // Merge real Firestore rooms on top of featured preview stages so home looks vibrant instantly
    val allRooms: StateFlow<List<LiveRoom>> =
        combine(firestoreRoomsFlow, _selectedCategory, _searchQuery) { liveRooms, category, query ->
            val combined = liveRooms + NabdCatalog.featuredShowcaseRooms
            combined.filter { room ->
                val matchesCat = when (category) {
                    "ALL" -> true
                    "PARTY" -> room.roomType == "PARTY" || room.category == "PARTY"
                    else -> room.category == category
                }
                val q = query.trim()
                val matchesQuery = q.isEmpty() ||
                    room.title.contains(q, ignoreCase = true) ||
                    room.hostName.contains(q, ignoreCase = true)
                matchesCat && matchesQuery
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            NabdCatalog.featuredShowcaseRooms
        )

    val momentsState: StateFlow<UiState<List<MomentPost>>> =
        repository.observeMoments()
            .map<List<MomentPost>, UiState<List<MomentPost>>> { UiState.Success(it) }
            .catch { error ->
                val fe = unwrapFirestoreError(error)
                if (fe == null && error is CancellationException) throw error
                Log.w(TAG, "Moments observe error", fe ?: error)
                emit(UiState.Error((fe ?: error).localizedMessage ?: "تعذر تحميل اللحظات"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    init {
        viewModelScope.launch {
            repository.ensureUserProfileExists(initialDisplayName, initialPhotoUrl)
        }
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    fun currentProfile(): UserProfile? = (userProfileState.value as? UiState.Success)?.data

    fun selectTab(tab: MainTab) {
        _activeTab.value = tab
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openGoLiveSheet(open: Boolean) {
        _showGoLiveSheet.value = open
    }

    fun openWalletSheet(open: Boolean) {
        _showWalletSheet.value = open
    }

    fun openCreateMomentSheet(open: Boolean) {
        _showCreateMomentSheet.value = open
    }

    fun openLeaderboardSheet(open: Boolean) {
        _showLeaderboardSheet.value = open
    }

    fun cycleRoomTheme() {
        val room = _activeRoom.value ?: return
        _activeRoom.value = room.copy(themeIndex = (room.themeIndex + 1L) % 6L)
    }

    fun clearToast() {
        _toast.value = null
    }

    private fun showToast(message: String, isError: Boolean = false) {
        _toast.value = NabdToast(id = eventSeq++, message = message, isError = isError)
    }

    fun todayKey(): String = repository.todayKey()

    // --- ROOM ENTRY / EXIT ---

    fun enterRoom(room: LiveRoom) {
        leaveRoom()
        _activeRoom.value = room
        _giftBursts.value = emptyList()
        _pkSecondsLeft.value = 180

        if (room.showcaseOnly) {
            seedShowcaseRoomState(room)
        } else {
            attachFirestoreRoomStreams(room.id)
        }

        if (room.category == "PK") {
            pkTimerJob = viewModelScope.launch {
                while (_pkSecondsLeft.value > 0 && _activeRoom.value?.id == room.id) {
                    delay(1000L)
                    _pkSecondsLeft.value = (_pkSecondsLeft.value - 1).coerceAtLeast(0)
                }
            }
        }
    }

    fun leaveRoom() {
        roomMessagesJob?.cancel()
        roomSeatsJob?.cancel()
        pkTimerJob?.cancel()
        roomMessagesJob = null
        roomSeatsJob = null
        pkTimerJob = null
        _activeRoom.value = null
        _roomMessages.value = emptyList()
        _roomSeats.value = emptyList()
        _giftBursts.value = emptyList()
    }

    private fun attachFirestoreRoomStreams(roomId: String) {
        roomMessagesJob = viewModelScope.launch {
            repository.observeRoomMessages(roomId)
                .catch { e ->
                    val fe = unwrapFirestoreError(e)
                    if (fe == null && e is CancellationException) throw e
                    Log.w(TAG, "Room messages error", fe ?: e)
                }
                .collect { _roomMessages.value = it }
        }
        roomSeatsJob = viewModelScope.launch {
            repository.observeRoomSeats(roomId)
                .catch { e ->
                    val fe = unwrapFirestoreError(e)
                    if (fe == null && e is CancellationException) throw e
                    Log.w(TAG, "Room seats error", fe ?: e)
                }
                .collect { seats -> _roomSeats.value = seats }
        }
    }

    private fun seedShowcaseRoomState(room: LiveRoom) {
        _roomMessages.value = listOf(
            RoomMessage(
                id = "sys_1",
                senderName = "نبض لايف",
                senderLevel = 99,
                text = "أهلاً بك في غرفة العرض التفاعلية! يمكنك تجربة الدردشة والمقاعد والهدايا.",
                msgType = "SYSTEM"
            ),
            RoomMessage(
                id = "chat_1",
                senderName = "ريم العتيبي",
                senderLevel = 14,
                text = "مساء النور على أحلى غرفة ✨",
                msgType = "CHAT"
            ),
            RoomMessage(
                id = "chat_2",
                senderName = "فيصل الدوسري",
                senderLevel = 21,
                text = "أرسل وردة حمراء ×5",
                msgType = "GIFT",
                giftEmoji = "🌹"
            ),
            RoomMessage(
                id = "chat_3",
                senderName = "هند السعيد",
                senderLevel = 9,
                text = "صوت رائع والأجواء فخمة جداً!",
                msgType = "CHAT"
            )
        )

        if (room.roomType == "PARTY") {
            _roomSeats.value = listOf(
                VoiceSeat(seatIndex = 0, occupantId = room.hostId, occupantName = room.hostName, occupantLevel = room.hostLevel, muted = false),
                VoiceSeat(seatIndex = 1, occupantId = "guest_a", occupantName = "لجين", occupantLevel = 15, muted = false),
                VoiceSeat(seatIndex = 2, occupantId = "guest_b", occupantName = "زياد", occupantLevel = 11, muted = true),
                VoiceSeat(seatIndex = 3, occupantId = "guest_c", occupantName = "مها", occupantLevel = 19, muted = false)
            )
        } else {
            _roomSeats.value = emptyList()
        }
    }

    // --- CREATE / END LIVE ROOM ---

    fun createAndEnterRoom(
        title: String,
        category: String,
        roomType: String,
        themeIndex: Int,
        pkOpponentName: String?
    ) {
        val profile = currentProfile()
        val hostName = profile?.displayName?.ifBlank { initialDisplayName } ?: initialDisplayName
        val hostLevel = profile?.level ?: 1L
        viewModelScope.launch {
            repository.createRoom(
                title = title,
                category = category,
                roomType = roomType,
                themeIndex = themeIndex,
                pkOpponentName = pkOpponentName,
                hostName = hostName,
                hostLevel = hostLevel
            ).onSuccess { room ->
                _showGoLiveSheet.value = false
                showToast("تم بدء بثك المباشر بنجاح 🎉")
                enterRoom(room)
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "تعذر إنشاء الغرفة", isError = true)
            }
        }
    }

    fun endActiveRoom() {
        val room = _activeRoom.value ?: return
        if (room.showcaseOnly || room.hostId != currentUserId) {
            leaveRoom()
            return
        }
        viewModelScope.launch {
            repository.endRoom(room.id)
                .onSuccess {
                    showToast("تم إنهاء البث بنجاح")
                    leaveRoom()
                }
                .onFailure {
                    showToast("تعذر إنهاء البث", isError = true)
                    leaveRoom()
                }
        }
    }

    // --- IN-ROOM INTERACTIONS ---

    fun sendChatMessage(text: String) {
        val room = _activeRoom.value ?: return
        val clean = text.trim()
        if (clean.isEmpty()) return
        val profile = currentProfile()
        val senderName = profile?.displayName?.ifBlank { initialDisplayName } ?: initialDisplayName
        val senderLevel = profile?.level ?: 1L

        if (room.showcaseOnly) {
            val newMsg = RoomMessage(
                id = "local_${eventSeq++}",
                senderId = currentUserId,
                senderName = senderName,
                senderLevel = senderLevel,
                text = clean.take(200),
                msgType = "CHAT"
            )
            _roomMessages.value = _roomMessages.value + newMsg
            return
        }

        viewModelScope.launch {
            repository.sendRoomMessage(room.id, clean, senderName, senderLevel)
                .onFailure { showToast("تعذر إرسال الرسالة", isError = true) }
        }
    }

    fun sendHeartLike() {
        val room = _activeRoom.value ?: return
        _heartBurstCounter.value += 1L
        _activeRoom.value = room.copy(likesCount = room.likesCount + 1L)
        if (!room.showcaseOnly) {
            viewModelScope.launch {
                repository.incrementRoomLikes(room.id, 1L)
            }
        }
    }

    fun sendGift(gift: GiftItem, combo: Int, boostHostSide: Boolean = true) {
        val room = _activeRoom.value ?: return
        val profile = currentProfile()
        val currentCoins = profile?.coins ?: 0L
        val senderName = profile?.displayName?.ifBlank { initialDisplayName } ?: initialDisplayName
        val senderLevel = profile?.level ?: 1L
        val totalCost = gift.cost * combo

        if (currentCoins < totalCost) {
            showToast("رصيدك غير كافٍ — افتح المحفظة لإضافة عملات افتراضية", isError = true)
            _showWalletSheet.value = true
            return
        }

        val (luckyMultiplier, luckyBonus) = NabdCatalog.rollLuckyReturn(gift, combo)

        viewModelScope.launch {
            repository.spendCoinsAndLogGift(
                room = room,
                gift = gift,
                combo = combo,
                senderName = senderName,
                senderLevel = senderLevel,
                currentCoins = currentCoins,
                boostHostPk = boostHostSide,
                luckyBonusCoins = luckyBonus,
                luckyMultiplier = luckyMultiplier
            ).onSuccess {
                // Visual gift combo banner
                val burst = GiftBurstEvent(
                    id = eventSeq++,
                    senderName = senderName,
                    giftName = gift.name,
                    emoji = gift.emoji,
                    combo = combo,
                    isLucky = gift.isLucky && luckyBonus > 0L,
                    luckyBonus = luckyBonus,
                    luckyMultiplier = luckyMultiplier
                )
                _giftBursts.value = (_giftBursts.value + burst).takeLast(2)
                _heartBurstCounter.value += 1L

                if (luckyBonus > 0L) {
                    val winEvent = com.example.data.LuckyWinEvent(
                        id = eventSeq++,
                        winnerName = senderName,
                        giftName = gift.name,
                        giftEmoji = gift.emoji,
                        multiplier = luckyMultiplier,
                        bonusCoins = luckyBonus
                    )
                    _luckyWinBanner.value = winEvent
                    _recentLuckyWins.value = (listOf(winEvent) + _recentLuckyWins.value).take(20)
                    _totalLuckyReturned.value += luckyBonus
                    launch {
                        delay(3800L)
                        if (_luckyWinBanner.value?.id == winEvent.id) _luckyWinBanner.value = null
                    }
                }

                // Update showcase preview UI immediately
                if (room.showcaseOnly) {
                    val msgText = if (luckyBonus > 0L) {
                        "أرسل ${gift.name} ×$combo وربح مردود حظ ×$luckyMultiplier (+$luckyBonus عملة!)"
                    } else {
                        "أرسل ${gift.name} ×$combo"
                    }
                    _roomMessages.value = _roomMessages.value + RoomMessage(
                        id = "gift_${eventSeq++}",
                        senderId = currentUserId,
                        senderName = senderName,
                        senderLevel = senderLevel,
                        text = msgText,
                        msgType = "GIFT",
                        giftEmoji = gift.emoji
                    )
                    if (room.category == "PK") {
                        _activeRoom.value = if (boostHostSide) {
                            room.copy(pkScoreHost = room.pkScoreHost + totalCost)
                        } else {
                            room.copy(pkScoreOpponent = room.pkScoreOpponent + totalCost)
                        }
                    }
                } else if (room.category == "PK") {
                    _activeRoom.value = if (boostHostSide) {
                        room.copy(pkScoreHost = room.pkScoreHost + totalCost)
                    } else {
                        room.copy(pkScoreOpponent = room.pkScoreOpponent + totalCost)
                    }
                }

                // Auto-clear gift banner after 3.2s
                launch {
                    delay(3200L)
                    _giftBursts.value = _giftBursts.value.filterNot { it.id == burst.id }
                }
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "تعذر إرسال الهدية", isError = true)
            }
        }
    }

    fun toggleVoiceSeat(seatIndex: Int) {
        val room = _activeRoom.value ?: return
        val existing = _roomSeats.value.firstOrNull { it.seatIndex.toInt() == seatIndex }
        val currentOccupant = existing?.occupantId.orEmpty()
        if (currentOccupant.isNotEmpty() && currentOccupant != currentUserId && room.hostId != currentUserId) {
            showToast("هذا المقعد مشغول حالياً", isError = true)
            return
        }
        val profile = currentProfile()
        val myName = profile?.displayName?.ifBlank { initialDisplayName } ?: initialDisplayName
        val myLevel = profile?.level ?: 1L

        if (room.showcaseOnly) {
            val mutable = _roomSeats.value.toMutableList()
            val idx = mutable.indexOfFirst { it.seatIndex.toInt() == seatIndex }
            if (currentOccupant == currentUserId) {
                if (idx >= 0) mutable.removeAt(idx)
            } else {
                val seat = VoiceSeat(
                    seatIndex = seatIndex.toLong(),
                    occupantId = currentUserId,
                    occupantName = myName,
                    occupantLevel = myLevel,
                    muted = false
                )
                if (idx >= 0) mutable[idx] = seat else mutable.add(seat)
            }
            _roomSeats.value = mutable.sortedBy { it.seatIndex }
            return
        }

        viewModelScope.launch {
            repository.occupyOrLeaveSeat(room.id, seatIndex, currentOccupant, myName, myLevel)
                .onFailure { showToast("تعذر تحديث المقعد الصوتي", isError = true) }
        }
    }

    fun toggleMyMicMute() {
        val room = _activeRoom.value ?: return
        val mySeat = _roomSeats.value.firstOrNull { it.occupantId == currentUserId } ?: run {
            showToast("اجلس على أحد المقاعد الصوتية أولاً")
            return
        }
        val nextMute = !mySeat.muted
        if (room.showcaseOnly) {
            _roomSeats.value = _roomSeats.value.map {
                if (it.seatIndex == mySeat.seatIndex) it.copy(muted = nextMute) else it
            }
            return
        }
        viewModelScope.launch {
            repository.toggleSeatMute(room.id, mySeat.seatIndex.toInt(), nextMute)
                .onFailure { showToast("تعذر تغيير حالة الميكروفون", isError = true) }
        }
    }

    // --- FOLLOW / WALLET / PROFILE / MOMENTS ---

    fun toggleFollow(targetId: String, targetName: String, targetLevel: Long) {
        val isFollowing = followingState.value.any { it.targetId == targetId || it.id == targetId }
        viewModelScope.launch {
            repository.toggleFollow(targetId, targetName, targetLevel, isFollowing)
                .onSuccess { nowFollowing ->
                    showToast(if (nowFollowing) "تمت متابعة $targetName" else "تم إلغاء متابعة $targetName")
                }
                .onFailure { showToast("تعذر تحديث المتابعة", isError = true) }
        }
    }

    fun claimDailyBonus() {
        val profile = currentProfile()
        if (profile?.lastCheckInDay == repository.todayKey()) {
            showToast("لقد استلمت مكافأتك اليومية بالفعل اليوم!")
            return
        }
        viewModelScope.launch {
            repository.claimDailyBonus()
                .onSuccess { bonus -> showToast("تم إضافة $bonus عملة افتراضية إلى محفظتك! 🎁") }
                .onFailure { showToast("تعذر استلام المكافأة", isError = true) }
        }
    }

    fun addDemoCoinPack(amount: Long) {
        viewModelScope.launch {
            repository.addCoins(amount)
                .onSuccess {
                    showToast("تمت إضافة $amount عملة ترفيهية افتراضية بنجاح")
                    _showWalletSheet.value = false
                }
                .onFailure { showToast("تعذر إضافة العملات", isError = true) }
        }
    }

    fun updateProfile(displayName: String, bio: String, photoUrl: String? = null) {
        viewModelScope.launch {
            repository.updateProfile(displayName, bio, photoUrl)
                .onSuccess { showToast("تم حفظ التعديلات على ملفك الشخصي") }
                .onFailure { err -> showToast(err.localizedMessage ?: "تعذر حفظ التعديلات", isError = true) }
        }
    }

    fun createMoment(caption: String, tag: String, themeIndex: Int) {
        val profile = currentProfile()
        val name = profile?.displayName?.ifBlank { initialDisplayName } ?: initialDisplayName
        val level = profile?.level ?: 1L
        viewModelScope.launch {
            repository.createMoment(caption, tag, themeIndex, name, level)
                .onSuccess {
                    _showCreateMomentSheet.value = false
                    showToast("تم نشر لحظتك الجديدة بنجاح")
                }
                .onFailure { err -> showToast(err.localizedMessage ?: "تعذر نشر اللحظة", isError = true) }
        }
    }

    fun likeMoment(momentId: String) {
        viewModelScope.launch {
            repository.likeMoment(momentId)
                .onFailure { showToast("تعذر تسجيل الإعجاب", isError = true) }
        }
    }

    fun deleteMoment(momentId: String) {
        viewModelScope.launch {
            repository.deleteMoment(momentId)
                .onSuccess { showToast("تم حذف المنشور") }
                .onFailure { showToast("تعذر حذف المنشور", isError = true) }
        }
    }
}
