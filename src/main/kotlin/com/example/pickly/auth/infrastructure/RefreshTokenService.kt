package com.example.pickly.auth.infrastructure

import com.example.pickly.infrastructure.redis.RedisService
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.time.Duration
import java.util.UUID

@Service
class RefreshTokenService(
    private val redisService: RedisService,
    @Value("\${jwt.refresh-token-expiry}") private val refreshTokenExpiry: Long,
) {

    private val ttl: Duration get() = Duration.ofMillis(refreshTokenExpiry)

    fun generate(): String = UUID.randomUUID().toString()

    fun save(refreshToken: String, userId: UUID) {
        redisService.set("refresh:token:$refreshToken", userId.toString(), ttl)
    }

    fun getUserId(refreshToken: String): UUID? {
        val value = redisService.get("refresh:token:$refreshToken") ?: return null
        return try {
            UUID.fromString(value)
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    fun delete(refreshToken: String) {
        redisService.delete("refresh:token:$refreshToken")
    }

    fun rotate(oldRefreshToken: String, userId: UUID): String {
        delete(oldRefreshToken)
        val newToken = generate()
        save(newToken, userId)
        return newToken
    }
}
