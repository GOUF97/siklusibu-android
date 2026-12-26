package id.siklusibu.app.security

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Stores a salted, deliberately slow verifier for the optional local app PIN. */
class LocalPinStore(context: Context) {
    private val prefs = context.getSharedPreferences("local_lock", Context.MODE_PRIVATE)

    fun hasPin(): Boolean = prefs.contains("pin_salt") && prefs.contains("pin_hash")

    fun clear() {
        prefs.edit().clear().commit()
    }

    fun save(pin: String): Boolean {
        require(pin.matches(Regex("[0-9]{4,8}")))
        val salt = ByteArray(16).also(SecureRandom()::nextBytes)
        val hash = derive(pin, salt)
        return prefs.edit()
            .putString("pin_salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString("pin_hash", Base64.encodeToString(hash, Base64.NO_WRAP))
            .remove("failed_attempts")
            .commit()
    }

    fun verify(pin: String): Boolean {
        if (!hasPin() || pin.length !in 4..8 || !pin.all(Char::isDigit)) return false
        val now = System.currentTimeMillis()
        val lockUntil = prefs.getLong("lock_until", 0L)
        if (now < lockUntil) return false
        if (lockUntil != 0L) prefs.edit().remove("lock_until").remove("failed_attempts").apply()
        val failed = prefs.getInt("failed_attempts", 0)
        val salt = Base64.decode(prefs.getString("pin_salt", ""), Base64.NO_WRAP)
        val expected = Base64.decode(prefs.getString("pin_hash", ""), Base64.NO_WRAP)
        val valid = MessageDigest.isEqual(expected, derive(pin, salt))
        if (valid) prefs.edit().remove("failed_attempts").apply()
        else {
            val nextFailed = failed + 1
            val edit = prefs.edit().putInt("failed_attempts", nextFailed)
            if (nextFailed >= MAX_ATTEMPTS) edit.putLong("lock_until", now + LOCKOUT_MILLIS).putInt("failed_attempts", 0)
            edit.apply()
        }
        return valid
    }

    fun isTemporarilyLocked(): Boolean = System.currentTimeMillis() < prefs.getLong("lock_until", 0L)

    private fun derive(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, KEY_BITS)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private companion object {
        const val ITERATIONS = 210_000
        const val KEY_BITS = 256
        const val MAX_ATTEMPTS = 5
        const val LOCKOUT_MILLIS = 30_000L
    }
}
