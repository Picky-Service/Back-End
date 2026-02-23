package com.example.pickly.auth.service

import com.example.pickly.auth.dto.AuthResponse
import com.example.pickly.auth.dto.AuthUserResponse
import com.example.pickly.auth.infrastructure.GoogleTokenVerifier
import com.example.pickly.auth.infrastructure.JwtTokenProvider
import com.example.pickly.auth.infrastructure.RefreshTokenService
import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.user.domain.User
import com.example.pickly.user.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class AuthService(
    private val googleTokenVerifier: GoogleTokenVerifier,
    private val jwtTokenProvider: JwtTokenProvider,
    private val refreshTokenService: RefreshTokenService,
    private val userRepository: UserRepository,
) {

    @Transactional
    fun googleLogin(
        idToken: String,
        acceptLanguage: String? = null,
        countryHeader: String? = null,
    ): AuthResponse {
        val googleUser = googleTokenVerifier.verify(idToken)

        val existingUser = userRepository.findByProviderAndProviderId("google", googleUser.sub)
        val isNewUser = existingUser == null

        val user = if (isNewUser) {
            userRepository.save(
                User(
                    provider = "google",
                    providerId = googleUser.sub,
                    email = googleUser.email,
                    nickname = googleUser.name,
                    profileImageUrl = googleUser.picture,
                ).also {
                    it.language = resolveLanguage(acceptLanguage)
                    it.country = resolveCountry(countryHeader, acceptLanguage)
                },
            )
        } else {
            existingUser!!.apply {
                profileImageUrl = googleUser.picture
            }
        }

        return issueTokens(user, isNewUser)
    }

    private fun resolveLanguage(acceptLanguage: String?): String {
        if (acceptLanguage.isNullOrBlank()) return "ko"
        // "ko-KR,ko;q=0.9,en;q=0.8" → "ko"
        val firstTag = acceptLanguage.split(",").firstOrNull()?.trim() ?: return "ko"
        val lang = firstTag.split(";").first().trim()
        return lang.split("-").first().lowercase().ifBlank { "ko" }
    }

    private fun resolveCountry(countryHeader: String?, acceptLanguage: String?): String? {
        // 1순위: CDN 헤더 (CF-IPCountry, X-Forwarded-Country)
        if (!countryHeader.isNullOrBlank()) return countryHeader.trim().uppercase()

        // 2순위: Accept-Language locale ("ko-KR" → "KR")
        if (!acceptLanguage.isNullOrBlank()) {
            val firstTag = acceptLanguage.split(",").firstOrNull()?.trim()
            val locale = firstTag?.split(";")?.first()?.trim()
            val parts = locale?.split("-")
            if (parts != null && parts.size >= 2) {
                return parts[1].uppercase()
            }
        }

        return null
    }

    @Transactional(readOnly = true)
    fun refresh(refreshToken: String): AuthResponse {
        val userId = refreshTokenService.getUserId(refreshToken)
            ?: throw BusinessException(ErrorCode.UNAUTHORIZED, "유효하지 않은 Refresh Token입니다")

        val user = findActiveUser(userId)

        val newRefreshToken = refreshTokenService.rotate(refreshToken, userId)
        val accessToken = jwtTokenProvider.generateAccessToken(userId, user.role.name)

        return AuthResponse(
            accessToken = accessToken,
            refreshToken = newRefreshToken,
            user = AuthUserResponse.from(user),
            isNewUser = false,
        )
    }

    fun logout(refreshToken: String) {
        refreshTokenService.delete(refreshToken)
    }

    private fun issueTokens(user: User, isNewUser: Boolean): AuthResponse {
        val userId = user.userId!!
        val accessToken = jwtTokenProvider.generateAccessToken(userId, user.role.name)
        val refreshToken = refreshTokenService.generate()
        refreshTokenService.save(refreshToken, userId)

        return AuthResponse(
            accessToken = accessToken,
            refreshToken = refreshToken,
            user = AuthUserResponse.from(user),
            isNewUser = isNewUser,
        )
    }

    private fun findActiveUser(userId: UUID): User {
        val user = userRepository.findById(userId)
            .orElseThrow { BusinessException(ErrorCode.USER_NOT_FOUND) }

        if (user.banned) {
            throw BusinessException(ErrorCode.ACCOUNT_BANNED)
        }

        return user
    }
}
