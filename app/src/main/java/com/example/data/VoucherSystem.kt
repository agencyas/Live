package com.example.data

import android.content.Context
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class VirtualVoucher(
    val code: String,
    val coins: Long,
    val checksum: String,
    val createdAtLabel: String,
    val redeemed: Boolean = false
)

data class RechargeHistoryEntry(
    val id: String,
    val method: String,
    val amount: Long,
    val reference: String,
    val timestampLabel: String
)

data class DailyRewardMission(
    val id: String,
    val title: String,
    val subtitle: String,
    val rewardCoins: Long
)

/**
 * Generates and verifies SHA-256 checksummed ONE-TIME voucher codes
 * strictly for virtual in-app entertainment coins (not cryptocurrency or real money).
 */
class VirtualVoucherManager(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val timeFormat = SimpleDateFormat("HH:mm • dd/MM", Locale.US)

    private fun deviceKey(): String {
        val existing = prefs.getString(KEY_DEVICE_SIGN, null)
        if (!existing.isNullOrBlank()) return existing
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        val hex = bytes.joinToString("") { "%02X".format(it) }
        prefs.edit().putString(KEY_DEVICE_SIGN, hex).apply()
        return hex
    }

    private fun computeChecksum(payload: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val raw = digest.digest("$payload:${deviceKey()}".toByteArray(Charsets.UTF_8))
        return raw.take(2).joinToString("") { "%02X".format(it) }
    }

    fun generateVoucher(coins: Long): VirtualVoucher {
        val safeCoins = coins.coerceIn(50L, 10000L)
        val amountTag = when (safeCoins) {
            250L -> "A1"
            500L -> "B2"
            1000L -> "C3"
            2500L -> "D4"
            else -> "E5"
        }
        val rand = ByteArray(3)
        SecureRandom().nextBytes(rand)
        val nonce = rand.joinToString("") { "%02X".format(it) }.take(4)
        val payload = "$amountTag$nonce"
        val check = computeChecksum("$payload:$safeCoins")
        val code = "NABD-$payload-$check"

        val stored = getGeneratedVouchers().toMutableList()
        val entry = "$code|$safeCoins|$check|${timeFormat.format(Date())}"
        stored.add(0, entry)
        prefs.edit().putStringSet(KEY_GENERATED, stored.take(25).toSet()).apply()

        return VirtualVoucher(
            code = code,
            coins = safeCoins,
            checksum = check,
            createdAtLabel = timeFormat.format(Date()),
            redeemed = false
        )
    }

    fun getGeneratedVouchers(): List<String> =
        prefs.getStringSet(KEY_GENERATED, emptySet())?.toList()?.sortedDescending() ?: emptyList()

    fun getVouchers(): List<VirtualVoucher> {
        val redeemedSet = prefs.getStringSet(KEY_REDEEMED, emptySet()) ?: emptySet()
        return getGeneratedVouchers().mapNotNull { raw ->
            val parts = raw.split("|")
            if (parts.size < 4) null
            else VirtualVoucher(
                code = parts[0],
                coins = parts[1].toLongOrNull() ?: return@mapNotNull null,
                checksum = parts[2],
                createdAtLabel = parts[3],
                redeemed = redeemedSet.contains(parts[0])
            )
        }
    }

    fun redeemVoucher(rawCode: String): Result<Long> {
        val code = rawCode.trim().uppercase(Locale.US)
        val regex = Regex("^NABD-[A-F0-9]{6}-[A-F0-9]{4}$")
        if (!regex.matches(code)) {
            return Result.failure(IllegalArgumentException("صيغة الكود غير صحيحة (مثال: NABD-A1XXXX-XXXX)"))
        }
        val redeemedSet = (prefs.getStringSet(KEY_REDEEMED, emptySet()) ?: emptySet()).toMutableSet()
        if (redeemedSet.contains(code)) {
            return Result.failure(IllegalStateException("تم استخدام هذا الكود مسبقاً"))
        }

        val matchingVoucher = getVouchers().firstOrNull { it.code == code }
            ?: return Result.failure(IllegalArgumentException("هذا الكود غير مسجل في النظام"))

        val payload = code.removePrefix("NABD-").substringBefore("-")
        val expectedCheck = computeChecksum("$payload:${matchingVoucher.coins}")
        if (expectedCheck != matchingVoucher.checksum) {
            return Result.failure(IllegalArgumentException("فشل التحقق من توقيع الكود المشفر"))
        }

        redeemedSet.add(code)
        prefs.edit().putStringSet(KEY_REDEEMED, redeemedSet).apply()
        recordHistory("كود قسيمة مشفر", matchingVoucher.coins, code)
        return Result.success(matchingVoucher.coins)
    }

    fun recordHistory(method: String, amount: Long, reference: String) {
        val list = getHistoryRaw().toMutableList()
        val id = "${System.currentTimeMillis()}"
        list.add(0, "$id|$method|$amount|$reference|${timeFormat.format(Date())}")
        prefs.edit().putStringSet(KEY_HISTORY, list.take(20).toSet()).apply()
    }

    private fun getHistoryRaw(): List<String> =
        prefs.getStringSet(KEY_HISTORY, emptySet())?.toList()?.sortedDescending() ?: emptyList()

    fun getHistory(): List<RechargeHistoryEntry> =
        getHistoryRaw().mapNotNull { raw ->
            val p = raw.split("|")
            if (p.size < 5) null
            else RechargeHistoryEntry(
                id = p[0],
                method = p[1],
                amount = p[2].toLongOrNull() ?: 0L,
                reference = p[3],
                timestampLabel = p[4]
            )
        }

    fun isMissionClaimedToday(missionId: String): Boolean {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        return prefs.getString("mission_$missionId", null) == today
    }

    fun markMissionClaimedToday(missionId: String) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        prefs.edit().putString("mission_$missionId", today).apply()
    }

    private companion object {
        const val PREFS_NAME = "nabd_virtual_vouchers"
        const val KEY_DEVICE_SIGN = "device_sign_salt"
        const val KEY_GENERATED = "generated_vouchers"
        const val KEY_REDEEMED = "redeemed_vouchers"
        const val KEY_HISTORY = "recharge_history"
    }
}

object VirtualRechargeCatalog {
    val extendedPacks = listOf(
        CoinPack("pack_bronze", 300, "+30 مكافأة", "باقة برونزية"),
        CoinPack("pack_small", 500, "+75 مكافأة", "باقة ترحيبية"),
        CoinPack("pack_silver", 1200, "+200 مكافأة", "باقة فضية"),
        CoinPack("pack_med", 2500, "+500 مكافأة", "الأكثر طلباً"),
        CoinPack("pack_large", 5000, "+1200 مكافأة", "باقة VIP"),
        CoinPack("pack_mega", 10000, "+3000 مكافأة", "باقة النخبة")
    )

    val voucherDenominations = listOf(250L, 500L, 1000L, 2500L)

    val dailyMissions = listOf(
        DailyRewardMission("m_checkin", "تسجيل الدخول اليومي", "مكافأة حضور يومية فورية", 300L),
        DailyRewardMission("m_watch", "حضور بث مباشر", "شاهد أي غرفة لمدة قصيرة", 200L),
        DailyRewardMission("m_share", "مشاركة لحظة جديدة", "شارك حالة في مجتمع اللحظات", 150L),
        DailyRewardMission("m_party", "زيارة حفلة صوتية", "تفاعل في غرفة صوتية جماعية", 250L)
    )
}
