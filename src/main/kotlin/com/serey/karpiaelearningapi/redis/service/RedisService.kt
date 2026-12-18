package com.serey.karpiaelearningapi.redis.service

import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Service
import java.time.Duration

@Service
class RedisService(
    private val redisTemplate: RedisTemplate<String, String>,
) {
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
}