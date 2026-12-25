package com.serey.karpiaelearningapi.auth.service

import com.serey.karpiaelearningapi.auth.dto.response.GoogleAuthResult
import com.serey.karpiaelearningapi.redis.service.RedisService
import org.springframework.stereotype.Service
import tools.jackson.databind.ObjectMapper
import java.security.SecureRandom
import java.time.Duration
import java.util.Base64

@Service
class GoogleAuthHandoffService(
    private val redisService: RedisService,
    private val objectMapper: ObjectMapper
) {
    companion object {
        private const val KEY_PREFIX = "karpia:oauth:handoff"
        private val CODE_EXPIRATION = Duration.ofSeconds(60)
    }

    fun create(authResult: GoogleAuthResult): String {
        val code = generateCode()
        val key = "$KEY_PREFIX$code"
        val value = objectMapper.writeValueAsString(authResult)
        redisService.set(
            key = key,
            value = value,
            expiration = CODE_EXPIRATION
        )
        return code
    }

    fun consume(code: String): GoogleAuthResult? {
        val key = "$KEY_PREFIX$code"
        val value = redisService.getAndDelete(key) ?: return null
        return objectMapper.readValue(
            value,
            GoogleAuthResult::class.java
        )
    }

    private fun generateCode(): String {
        val bytes = ByteArray(32)
        SecureRandom().nextBytes(bytes)
        return Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes)
    }
}
