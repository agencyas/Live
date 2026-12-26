package com.example.auth

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom

data class LocalPreviewSession(
    val userId: String,
    val displayName: String
)

/**
 * Device-local salted SHA-256 credential store for ID + Password preview/watch access.
 * Never stores plaintext passwords and never calls Firebase Auth email/password APIs.
 */
class LocalAccessStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun hasCredentials(): Boolean =
        !prefs.getString(KEY_HASH, null).isNullOrBlank() &&
            !prefs.getString(KEY_SALT, null).isNullOrBlank() &&
            !prefs.getString(KEY_USER_ID, null).isNullOrBlank()

    fun getSavedUserId(): String = prefs.getString(KEY_USER_ID, "") ?: ""

    fun getSavedDisplayName(): String = prefs.getString(KEY_DISPLAY_NAME, "") ?: "مشاهد نبض"

    fun getActiveSession(): LocalPreviewSession? {
        if (!prefs.getBoolean(KEY_ACTIVE, false)) return null
        val id = getSavedUserId().ifBlank { return null }
        return LocalPreviewSession(userId = id, displayName = getSavedDisplayName())
    }

    fun registerCredentials(rawId: String, password: String, displayName: String): Result<LocalPreviewSession> {
        val cleanId = rawId.trim()
        val cleanPass = password
        val cleanName = displayName.trim().ifBlank { "مشاهد $cleanId" }.take(50)

        if (cleanId.length < 3 || cleanId.length > 32) {
            return Result.failure(IllegalArgumentException("رقم الآيدي يجب أن يكون بين 3 و 32 حرفاً أو رقماً"))
        }
        if (cleanPass.length < 4 || cleanPass.length > 64) {
            return Result.failure(IllegalArgumentException("كلمة المرور يجب أن تكون 4 أحرف أو أرقام على الأقل"))
        }

        val saltBytes = ByteArray(16)
        SecureRandom().nextBytes(saltBytes)
        val saltB64 = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
        val hashB64 = hashPassword(cleanPass, saltBytes)

        prefs.edit()
            .putString(KEY_USER_ID, cleanId)
            .putString(KEY_DISPLAY_NAME, cleanName)
            .putString(KEY_SALT, saltB64)
            .putString(KEY_HASH, hashB64)
            .putBoolean(KEY_ACTIVE, true)
            .apply()

        return Result.success(LocalPreviewSession(userId = cleanId, displayName = cleanName))
    }

    fun verifyAndSignIn(rawId: String, password: String): Result<LocalPreviewSession> {
        if (!hasCredentials()) {
            return Result.failure(IllegalStateException("لا يوجد آيدي محفوظ بعد، أنشئ آيدي وكلمة مرور أولاً"))
        }
        val cleanId = rawId.trim()
        val savedId = getSavedUserId()
        val saltB64 = prefs.getString(KEY_SALT, null) ?: return Result.failure(IllegalStateException("بيانات الدخول غير صالحة"))
        val expectedHashB64 = prefs.getString(KEY_HASH, null) ?: return Result.failure(IllegalStateException("بيانات الدخول غير صالحة"))

        if (!cleanId.equals(savedId, ignoreCase = false)) {
            return Result.failure(IllegalArgumentException("رقم الآيدي غير صحيح"))
        }
        val saltBytes = Base64.decode(saltB64, Base64.NO_WRAP)
        val computedHashB64 = hashPassword(password, saltBytes)
        val match = MessageDigest.isEqual(
            computedHashB64.toByteArray(Charsets.UTF_8),
            expectedHashB64.toByteArray(Charsets.UTF_8)
        )
        if (!match) {
            return Result.failure(IllegalArgumentException("كلمة المرور غير صحيحة"))
        }

        prefs.edit().putBoolean(KEY_ACTIVE, true).apply()
        return Result.success(LocalPreviewSession(userId = savedId, displayName = getSavedDisplayName()))
    }

    fun updatePassword(oldPassword: String, newPassword: String): Result<Unit> {
        val currentId = getSavedUserId()
        if (currentId.isBlank()) return Result.failure(IllegalStateException("لا يوجد حساب محلي"))
        val verify = verifyAndSignIn(currentId, oldPassword)
        if (verify.isFailure) return Result.failure(IllegalArgumentException("كلمة المرور الحالية غير صحيحة"))
        return registerCredentials(currentId, newPassword, getSavedDisplayName()).map { Unit }
    }

    fun updateDisplayName(newName: String) {
        val clean = newName.trim().ifBlank { return }.take(50)
        prefs.edit().putString(KEY_DISPLAY_NAME, clean).apply()
    }

    fun signOut() {
        prefs.edit().putBoolean(KEY_ACTIVE, false).apply()
    }

    private fun hashPassword(password: String, salt: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        digest.update(password.toByteArray(Charsets.UTF_8))
        val hashed = digest.digest()
        return Base64.encodeToString(hashed, Base64.NO_WRAP)
    }

    private companion object {
        const val PREFS_NAME = "nabd_local_access"
        const val KEY_USER_ID = "user_id"
        const val KEY_DISPLAY_NAME = "display_name"
        const val KEY_SALT = "password_salt"
        const val KEY_HASH = "password_hash"
        const val KEY_ACTIVE = "session_active"
    }
}
