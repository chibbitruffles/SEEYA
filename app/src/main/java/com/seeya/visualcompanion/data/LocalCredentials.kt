package com.seeya.visualcompanion.data

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Local-only credential helpers.
 *
 * Passwords are never stored in plain text: a random 16-byte salt is generated per password
 * and a salted SHA-256 digest is persisted as "v1:<salt-b64>:<hash-b64>".
 *
 * NOTE: this protects the local profile on-device only. Real cross-device authentication,
 * password recovery, and server-side verification require a backend identity provider.
 */
object LocalCredentials {
    private const val VERSION = "v1"
    private const val SALT_BYTES = 16
    private const val MIN_LENGTH = 6

    val minLength: Int get() = MIN_LENGTH

    fun hashPassword(password: String): String {
        val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
        return "$VERSION:${encode(salt)}:${encode(derive(password, salt))}"
    }

    /** Returns true when [password] matches the stored [storedHash]. */
    fun verify(password: String, storedHash: String): Boolean {
        if (storedHash.isBlank()) return false
        val parts = storedHash.split(":")
        if (parts.size != 3 || parts[0] != VERSION) return false
        return runCatching {
            val salt = Base64.decode(parts[1], Base64.NO_WRAP)
            val actual = encode(derive(password, salt))
            MessageDigest.isEqual(parts[2].toByteArray(), actual.toByteArray())
        }.getOrDefault(false)
    }

    fun isStrongEnough(password: String): Boolean = password.length >= MIN_LENGTH

    private fun derive(password: String, salt: ByteArray): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        return digest.digest(password.toByteArray(Charsets.UTF_8))
    }

    private fun encode(bytes: ByteArray): String = Base64.encodeToString(bytes, Base64.NO_WRAP)
}
