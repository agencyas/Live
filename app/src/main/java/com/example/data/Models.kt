package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val bio: String = "",
    val photoUrl: String? = null,
    val coins: Long = 1500L,
    val diamonds: Long = 0L,
    val level: Long = 1L,
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    val lastCheckInDay: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FollowEntry(
    @DocumentId val id: String = "",
    val targetId: String = "",
    val targetName: String = "",
    val targetLevel: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GiftLog(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val roomTitle: String = "",
    val giftId: String = "",
    val giftName: String = "",
    val giftEmoji: String = "🎁",
    val cost: Long = 0L,
    val combo: Long = 1L,
    val recipientName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LiveRoom(
    @DocumentId val id: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val hostLevel: Long = 1L,
    val title: String = "",
    val category: String = "HOT",
    val roomType: String = "LIVE",
    val status: String = "live",
    val themeIndex: Long = 0L,
    val viewerCount: Long = 1L,
    val likesCount: Long = 0L,
    val pkOpponentName: String? = null,
    val pkScoreHost: Long = 0L,
    val pkScoreOpponent: Long = 0L,
    val seatCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    val showcaseOnly: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class RoomMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderLevel: Long = 1L,
    val text: String = "",
    val msgType: String = "CHAT",
    val roomStatus: String = "live",
    val giftEmoji: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VoiceSeat(
    @DocumentId val id: String = "",
    val seatIndex: Long = 0L,
    val occupantId: String = "",
    val occupantName: String = "",
    val occupantLevel: Long = 0L,
    val muted: Boolean = false,
    val roomStatus: String = "live",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MomentPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorLevel: Long = 1L,
    val caption: String = "",
    val tag: String = "DAILY",
    val visibility: String = "public",
    val likesCount: Long = 0L,
    val themeIndex: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class GiftItem(
    val id: String,
    val name: String,
    val emoji: String,
    val cost: Long,
    val rarity: String,
    val category: String = "POPULAR", // POPULAR, LUCKY, LUXURY, ROMANTIC
    val isLucky: Boolean = false,
    val maxMultiplier: Int = 0
)

data class LuckyWinEvent(
    val id: Long,
    val winnerName: String,
    val giftName: String,
    val giftEmoji: String,
    val multiplier: Int,
    val bonusCoins: Long
)

data class LeaderboardStar(
    val rank: Int,
    val name: String,
    val level: Long,
    val score: Long,
    val badge: String
)

data class CoinPack(
    val id: String,
    val coins: Long,
    val bonusLabel: String,
    val tag: String
)

data class GiftBurstEvent(
    val id: Long,
    val senderName: String,
    val giftName: String,
    val emoji: String,
    val combo: Int,
    val isLucky: Boolean = false,
    val luckyBonus: Long = 0L,
    val luckyMultiplier: Int = 0
)

object NabdCatalog {
    val giftCategories = listOf(
        "LUCKY" to "هدايا الحظ 🍀",
        "POPULAR" to "شائعة",
        "LUXURY" to "فاخرة VIP",
        "ROMANTIC" to "رومانسية"
    )

    val gifts = listOf(
        // LUCKY / RETURN GIFTS (virtual entertainment coin cashback bonuses)
        GiftItem("lucky_star", "نجمة الحظ", "✨", 20, "مردود حتى ×50", "LUCKY", isLucky = true, maxMultiplier = 50),
        GiftItem("lucky_lantern", "فانوس ذهبي", "🏮", 50, "مردود حتى ×100", "LUCKY", isLucky = true, maxMultiplier = 100),
        GiftItem("lucky_butterfly", "فراشة الزمرد", "🦋", 100, "مردود حتى ×200", "LUCKY", isLucky = true, maxMultiplier = 200),
        GiftItem("lucky_chest", "صندوق الكنز", "🧰", 200, "مردود حتى ×500", "LUCKY", isLucky = true, maxMultiplier = 500),
        GiftItem("lucky_crystal", "وردة الكريستال", "🌸", 300, "مردود حتى ×300", "LUCKY", isLucky = true, maxMultiplier = 300),
        GiftItem("lucky_crown", "تاج الفرح", "👑", 500, "مردود حتى ×500", "LUCKY", isLucky = true, maxMultiplier = 500),
        GiftItem("lucky_phoenix", "طائر العنقاء", "🔥", 1000, "مردود حتى ×500", "LUCKY", isLucky = true, maxMultiplier = 500),
        GiftItem("lucky_clover", "زهرة البرسيم", "🍀", 10, "مردود حتى ×25", "LUCKY", isLucky = true, maxMultiplier = 25),

        // POPULAR GIFTS
        GiftItem("rose", "وردة حمراء", "🌹", 10, "شائعة", "POPULAR"),
        GiftItem("heart", "قلب نابض", "❤️", 15, "شائعة", "POPULAR"),
        GiftItem("coffee", "قهوة عربية", "☕", 25, "دافئة", "POPULAR"),
        GiftItem("icecream", "آيس كريم", "🍦", 30, "لطيفة", "POPULAR"),
        GiftItem("balloon", "بالون الحب", "🎈", 40, "مرحة", "POPULAR"),
        GiftItem("chocolate", "شوكولاتة", "🍫", 60, "فاخرة", "POPULAR"),

        // LUXURY VIP GIFTS
        GiftItem("mic", "مايك النجوم", "🎤", 250, "نادرة", "LUXURY"),
        GiftItem("car", "سيارة رياضية", "🏎️", 600, "أسطورية", "LUXURY"),
        GiftItem("yacht", "يخت السهرة", "🛥️", 1200, "VIP", "LUXURY"),
        GiftItem("jet", "طائرة خاصة", "✈️", 2000, "ملكية", "LUXURY"),
        GiftItem("lion", "أسد الصحراء", "🦁", 3000, "أسطورية", "LUXURY"),
        GiftItem("castle", "قصر السحاب", "🏰", 5000, "كونية", "LUXURY"),
        GiftItem("rocket", "صاروخ النجوم", "🚀", 2500, "كونية", "LUXURY"),

        // ROMANTIC GIFTS
        GiftItem("ring", "خاتم ألماس", "💍", 400, "رومانسية", "ROMANTIC"),
        GiftItem("bouquet", "باقة ملكية", "💐", 180, "رومانسية", "ROMANTIC"),
        GiftItem("moon", "قمر الليل", "🌙", 350, "حالمة", "ROMANTIC"),
        GiftItem("carousel", "عربة الأميرة", "🎠", 900, "ساحرة", "ROMANTIC")
    )

    /**
     * Computes a purely virtual entertainment coin return bonus for Lucky Gifts.
     * No real money or cryptocurrency is involved.
     */
    fun rollLuckyReturn(gift: GiftItem, combo: Int): Pair<Int, Long> {
        if (!gift.isLucky) return 0 to 0L
        val roll = kotlin.random.Random.nextInt(100)
        val multiplier = when {
            roll >= 98 -> minOf(50, gift.maxMultiplier)
            roll >= 92 -> minOf(20, gift.maxMultiplier)
            roll >= 80 -> minOf(10, gift.maxMultiplier)
            roll >= 55 -> 3
            roll >= 25 -> 1
            else -> 0
        }
        val bonus = if (multiplier == 0) 0L else gift.cost * multiplier * combo.coerceAtLeast(1)
        // Guard single burst bonus to keep virtual economy balanced
        return multiplier to bonus.coerceAtMost(50000L)
    }

    val topHostsLeaderboard = listOf(
        LeaderboardStar(1, "ليان الحربي", 34, 284500, "ملكة البث"),
        LeaderboardStar(2, "سارة المنصور", 28, 241200, "بطلة PK"),
        LeaderboardStar(3, "عمر زيدان", 31, 198700, "نجم القمة"),
        LeaderboardStar(4, "ماجد الخليلي", 22, 146300, "صوت الليل"),
        LeaderboardStar(5, "ديما الشامي", 19, 118900, "نجمة الطرب")
    )

    val topGiftersLeaderboard = listOf(
        LeaderboardStar(1, "فيصل الدوسري", 42, 412000, "أسطورة الدعم"),
        LeaderboardStar(2, "عبدالعزيز ن.", 37, 326500, "الأمير الذهبي"),
        LeaderboardStar(3, "نورة السعد", 29, 214000, "داعمة VIP"),
        LeaderboardStar(4, "طارق الماجد", 24, 165800, "راعي الهدايا")
    )

    val demoCoinPacks = listOf(
        CoinPack("pack_small", 500, "+50 مكافأة", "باقة ترحيبية"),
        CoinPack("pack_med", 1500, "+250 مكافأة", "الأكثر طلباً"),
        CoinPack("pack_large", 3500, "+800 مكافأة", "باقة VIP"),
        CoinPack("pack_mega", 8000, "+2000 مكافأة", "باقة النخبة")
    )

    val roomCategories = listOf(
        "ALL" to "الكل",
        "HOT" to "شائع",
        "PARTY" to "حفلات صوتية",
        "PK" to "تحديات PK",
        "MUSIC" to "موسيقى",
        "CHAT" to "سوالف"
    )

    // Local preview stages so users can explore live, PK, and voice party UIs immediately
    // before other hosts join; all user-created rooms live in Firestore in real time.
    val featuredShowcaseRooms = listOf(
        LiveRoom(
            id = "stage_pk_01",
            hostId = "showcase_host_1",
            hostName = "سارة المنصور",
            hostLevel = 28,
            title = "تحدي القمة الناري PK 🔥",
            category = "PK",
            roomType = "LIVE",
            status = "live",
            themeIndex = 0,
            viewerCount = 2480,
            likesCount = 18420,
            pkOpponentName = "كريم العلي",
            pkScoreHost = 4650,
            pkScoreOpponent = 3820,
            seatCount = 0,
            showcaseOnly = true
        ),
        LiveRoom(
            id = "stage_party_01",
            hostId = "showcase_host_2",
            hostName = "ماجد الخليلي",
            hostLevel = 22,
            title = "مجلس السهر والأغاني الخليجية",
            category = "PARTY",
            roomType = "PARTY",
            status = "live",
            themeIndex = 1,
            viewerCount = 1320,
            likesCount = 9100,
            seatCount = 8,
            showcaseOnly = true
        ),
        LiveRoom(
            id = "stage_live_01",
            hostId = "showcase_host_3",
            hostName = "ليان الحربي",
            hostLevel = 34,
            title = "دردشة ليلية وألعاب سريعة",
            category = "HOT",
            roomType = "LIVE",
            status = "live",
            themeIndex = 2,
            viewerCount = 3150,
            likesCount = 27840,
            seatCount = 0,
            showcaseOnly = true
        ),
        LiveRoom(
            id = "stage_party_02",
            hostId = "showcase_host_4",
            hostName = "ديما الشامي",
            hostLevel = 19,
            title = "أمسية شعر وعود هادئ 🎶",
            category = "MUSIC",
            roomType = "PARTY",
            status = "live",
            themeIndex = 3,
            viewerCount = 890,
            likesCount = 6340,
            seatCount = 8,
            showcaseOnly = true
        ),
        LiveRoom(
            id = "stage_pk_02",
            hostId = "showcase_host_5",
            hostName = "عمر زيدان",
            hostLevel = 31,
            title = "مواجهة التاج الملكي PK",
            category = "PK",
            roomType = "LIVE",
            status = "live",
            themeIndex = 4,
            viewerCount = 1970,
            likesCount = 15220,
            pkOpponentName = "رنا فؤاد",
            pkScoreHost = 2900,
            pkScoreOpponent = 3150,
            seatCount = 0,
            showcaseOnly = true
        ),
        LiveRoom(
            id = "stage_chat_01",
            hostId = "showcase_host_6",
            hostName = "ياسمين نور",
            hostLevel = 16,
            title = "فضفضة آخر الليل وأصحاب جدد",
            category = "CHAT",
            roomType = "PARTY",
            status = "live",
            themeIndex = 5,
            viewerCount = 640,
            likesCount = 4120,
            seatCount = 8,
            showcaseOnly = true
        )
    )
}
