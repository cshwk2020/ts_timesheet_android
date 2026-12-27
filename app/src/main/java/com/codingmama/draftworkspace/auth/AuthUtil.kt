package com.codingmama.draftworkspace.auth

import java.security.MessageDigest

object PasswordHasher {
    fun hash(password: String, salt: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun verify(password: String, user: AuthUserEntity): Boolean {
        val salt = user.passwordSalt ?: return false
        val expectedHash = user.passwordHash ?: return false
        val computedHash = hash(password, salt)
        return MessageDigest.isEqual(
            computedHash.toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8)
        )
    }
}