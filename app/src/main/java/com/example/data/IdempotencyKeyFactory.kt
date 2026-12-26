package com.example.data

import androidx.compose.runtime.mutableStateListOf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Generates unique idempotency keys to guard in-app virtual operations
 * (points-to-coins exchange, task reward claims, promo code redemptions)
 * against accidental duplicate submissions.
 */
object IdempotencyKeyFactory {
    fun create(prefix: String = "tx"): String =
        "$prefix-${UUID.randomUUID()}"
}

enum class VirtualTxType(val labelAr: String) {
    EXCHANGE("استبدال نقاط"),
    TASK_CLAIM("مكافأة مهمة"),
    REDEEM_CODE("كود استرداد"),
    DAILY_BONUS("مكافأة يومية")
}

data class VirtualTxRecord(
    val id: String,
    val idempotencyKey: String,
    val type: VirtualTxType,
    val label: String,
    val deltaText: String,
    val timestampLabel: String,
    val status: String = "مكتمل"
)

/**
 * Lightweight session-scoped virtual ledger backed by idempotency key deduplication.
 * All balances and transactions are purely virtual entertainment items with zero cash value.
 */
object VirtualTxLedger {
    private val processedKeys = mutableSetOf<String>()
    private val _records = mutableStateListOf<VirtualTxRecord>()
    val records: List<VirtualTxRecord> get() = _records

    fun isProcessed(key: String): Boolean = key in processedKeys

    fun recordOnce(
        idempotencyKey: String,
        type: VirtualTxType,
        label: String,
        deltaText: String
    ): Boolean {
        if (idempotencyKey.isBlank() || idempotencyKey in processedKeys) {
            return false
        }
        processedKeys.add(idempotencyKey)
        val formatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        _records.add(
            0,
            VirtualTxRecord(
                id = "vtx_${System.nanoTime()}",
                idempotencyKey = idempotencyKey,
                type = type,
                label = label,
                deltaText = deltaText,
                timestampLabel = formatter.format(Date())
            )
        )
        if (_records.size > 40) {
            _records.removeAt(_records.lastIndex)
        }
        return true
    }
}
