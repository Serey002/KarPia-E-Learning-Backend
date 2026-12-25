package com.serey.karpiaelearningapi.redis.service

import org.springframework.data.redis.core.RedisTemplate
import org.springframework.data.redis.core.script.DefaultRedisScript
import org.springframework.stereotype.Service
import java.time.Duration

@Service
class RedisService(private val redisTemplate: RedisTemplate<String, String>, ) {
    fun set(key: String, value: String) {
        redisTemplate.opsForValue().set(key, value)
    }

    fun set(key: String, value: String, expiration: Duration) {
        redisTemplate.opsForValue().set(key, value, expiration)
    }

    fun get(key: String): String? {
        return redisTemplate.opsForValue().get(key)
    }

    fun exists(key: String): Boolean {
        return redisTemplate.hasKey(key) == true
    }

    fun delete(key: String): Boolean {
        return redisTemplate.delete(key)
    }

    fun setIfAbsent(
        key: String,
        value: String,
        expiration: Duration,
    ): Boolean {
        return redisTemplate.opsForValue()
            .setIfAbsent(key, value, expiration)
    }

    fun increment(key: String): Long {
        return  redisTemplate.opsForValue().increment(key)
    }

    fun increment(key: String, expiration: Duration): Long {
        val value =redisTemplate.opsForValue().increment(key) ?: return 0L
        if (value > 1L) {
            redisTemplate.expire(key, expiration)
        }
        return value
    }

    fun deleteIfValueMatches(key: String, expectedValue: String): Boolean {
        val script = DefaultRedisScript<Long>(
            """
                if redis.call('get', KEYS[1]) == ARGV[1] then 
                return redis.call('del', KEYS[1])
                else
                  return 0
                end
            """.trimIndent(), Long::class.java
        )
        return redisTemplate.execute(
            script,
            listOf(key),
            expectedValue
        ) == 1L
    }

    fun getAndDelete(key: String): String? {
        return redisTemplate.opsForValue().getAndDelete(key)
    }
}