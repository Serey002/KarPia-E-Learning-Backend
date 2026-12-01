package com.serey.karpiaelearningapi.auth.security

import org.springframework.stereotype.Component
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.HexFormat

@Component
class RefreshTokenGenerator {

    private val secureRandom = SecureRandom()

    fun generateRawToken(): String {
        val bytes = ByteArray(32)
        secureRandom.nextBytes(bytes)

        return Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes)
    }

    fun hashToken(rawToken: String): String {
        val hashedBytes = MessageDigest
            .getInstance("SHA-256")
            .digest(rawToken.toByteArray(Charsets.UTF_8))
        return HexFormat.of().formatHex(hashedBytes)
    }
}