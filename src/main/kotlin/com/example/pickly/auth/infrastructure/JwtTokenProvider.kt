package com.example.pickly.auth.infrastructure

import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import io.jsonwebtoken.ExpiredJwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.Date
import java.util.UUID
import javax.crypto.SecretKey

@Component
class JwtTokenProvider(
    @Value("\${jwt.secret}") private val secret: String,
    @Value("\${jwt.access-token-expiry}") private val accessTokenExpiry: Long,
) {

    private val key: SecretKey by lazy {
        Keys.hmacShaKeyFor(secret.toByteArray())
    }

    fun generateAccessToken(userId: UUID, role: String): String {
        val now = Date()
        return Jwts.builder()
            .subject(userId.toString())
            .claim("role", role)
            .issuedAt(now)
            .expiration(Date(now.time + accessTokenExpiry))
            .signWith(key)
            .compact()
    }

    fun validateAccessToken(token: String): Boolean {
        return try {
            parseClaims(token)
            true
        } catch (e: ExpiredJwtException) {
            false
        } catch (e: Exception) {
            false
        }
    }

    fun getUserIdFromToken(token: String): UUID {
        val subject = parseClaims(token).subject
        return UUID.fromString(subject)
    }

    fun getRoleFromToken(token: String): String {
        return parseClaims(token)["role"] as String
    }

    private fun parseClaims(token: String) = try {
        Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .payload
    } catch (e: ExpiredJwtException) {
        throw BusinessException(ErrorCode.TOKEN_EXPIRED)
    } catch (e: Exception) {
        throw BusinessException(ErrorCode.INVALID_TOKEN)
    }
}
