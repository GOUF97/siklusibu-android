package id.siklusibu.app.backup

import id.siklusibu.app.data.CycleEntry
import id.siklusibu.app.data.DailyLog
import java.nio.ByteBuffer
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import org.json.JSONArray
import org.json.JSONObject

data class SiklusBackup(
    val cycles: List<CycleEntry>,
    val dailyLogs: List<DailyLog>,
)

object EncryptedBackup {
    private val magic = "SIKIBU01".toByteArray(StandardCharsets.US_ASCII)
    private const val SALT_LENGTH = 16
    private const val IV_LENGTH = 12
    private const val ITERATIONS = 240_000
    private const val KEY_BITS = 256

    fun encrypt(backup: SiklusBackup, password: String): ByteArray {
        require(password.length >= 8) { "Password minimal delapan karakter." }
        val salt = ByteArray(SALT_LENGTH).also(SecureRandom()::nextBytes)
        val iv = ByteArray(IV_LENGTH).also(SecureRandom()::nextBytes)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, deriveKey(password, salt), GCMParameterSpec(128, iv))
        val ciphertext = cipher.doFinal(toJson(backup).toByteArray(StandardCharsets.UTF_8))
        return ByteBuffer.allocate(magic.size + salt.size + iv.size + ciphertext.size)
            .put(magic).put(salt).put(iv).put(ciphertext).array()
    }

    fun decrypt(bytes: ByteArray, password: String): SiklusBackup {
        require(password.length >= 8) { "Password minimal delapan karakter." }
        require(bytes.size > magic.size + SALT_LENGTH + IV_LENGTH) { "File backup tidak valid." }
        val buffer = ByteBuffer.wrap(bytes)
        val header = ByteArray(magic.size).also(buffer::get)
        require(MessageDigest.isEqual(header, magic)) { "File bukan backup SiklusIbu." }
        val salt = ByteArray(SALT_LENGTH).also(buffer::get)
        val iv = ByteArray(IV_LENGTH).also(buffer::get)
        val ciphertext = ByteArray(buffer.remaining()).also(buffer::get)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, deriveKey(password, salt), GCMParameterSpec(128, iv))
        return fromJson(String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8))
    }

    private fun deriveKey(password: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_BITS)
        return try {
            SecretKeySpec(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded, "AES")
        } finally {
            spec.clearPassword()
        }
    }

    private fun toJson(backup: SiklusBackup): String {
        val root = JSONObject().put("version", 1)
        root.put("cycles", JSONArray().apply {
            backup.cycles.forEach { row ->
                put(JSONObject().put("id", row.id).put("startDate", row.startDate)
                    .put("endDate", row.endDate ?: JSONObject.NULL).put("flow", row.flow ?: JSONObject.NULL)
                    .put("pain", row.pain ?: JSONObject.NULL).put("mood", row.mood ?: JSONObject.NULL)
                    .put("energy", row.energy ?: JSONObject.NULL).put("sleepHours", row.sleepHours ?: JSONObject.NULL)
                    .put("note", row.note ?: JSONObject.NULL))
            }
        })
        root.put("dailyLogs", JSONArray().apply {
            backup.dailyLogs.forEach { row ->
                put(JSONObject().put("id", row.id).put("date", row.date)
                    .put("flow", row.flow ?: JSONObject.NULL).put("pain", row.pain ?: JSONObject.NULL)
                    .put("mood", row.mood ?: JSONObject.NULL).put("energy", row.energy ?: JSONObject.NULL)
                    .put("sleepHours", row.sleepHours ?: JSONObject.NULL).put("note", row.note ?: JSONObject.NULL))
            }
        })
        return root.toString()
    }

    private fun fromJson(json: String): SiklusBackup {
        val root = JSONObject(json)
        require(root.optInt("version") == 1) { "Versi backup tidak didukung." }
        val cycles = root.getJSONArray("cycles").let { rows ->
            List(rows.length()) { index -> rows.getJSONObject(index).let { row ->
                CycleEntry(
                    id = row.getLong("id"), startDate = row.getString("startDate"),
                    endDate = row.nullableString("endDate"), flow = row.nullableInt("flow"),
                    pain = row.nullableInt("pain"), mood = row.nullableString("mood"),
                    energy = row.nullableInt("energy"), sleepHours = row.nullableFloat("sleepHours"),
                    note = row.nullableString("note"),
                )
            } }
        }
        val logs = root.getJSONArray("dailyLogs").let { rows ->
            List(rows.length()) { index -> rows.getJSONObject(index).let { row ->
                DailyLog(
                    id = row.getLong("id"), date = row.getString("date"), flow = row.nullableInt("flow"),
                    pain = row.nullableInt("pain"), mood = row.nullableString("mood"),
                    energy = row.nullableInt("energy"), sleepHours = row.nullableFloat("sleepHours"),
                    note = row.nullableString("note"),
                )
            } }
        }
        return SiklusBackup(cycles, logs)
    }

    private fun JSONObject.nullableString(key: String): String? = if (isNull(key)) null else getString(key)
    private fun JSONObject.nullableInt(key: String): Int? = if (isNull(key)) null else getInt(key)
    private fun JSONObject.nullableFloat(key: String): Float? = if (isNull(key)) null else getDouble(key).toFloat()
}
