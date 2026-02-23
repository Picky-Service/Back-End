package com.example.pickly.auth.dto

import com.example.pickly.user.domain.User
import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

@Schema(description = "인증 응답 (토큰 + 사용자 정보)")
data class AuthResponse(
    @Schema(description = "Access Token (JWT)", example = "eyJhbGciOiJIUzI1NiIs...")
    val accessToken: String,
    @Schema(description = "Refresh Token (Opaque UUID)", example = "550e8400-e29b-41d4-a716-446655440000")
    val refreshToken: String,
    @Schema(description = "토큰 타입", example = "Bearer")
    val tokenType: String = "Bearer",
    @Schema(description = "Access Token 만료 시간 (초)", example = "3600")
    val expiresIn: Long = 3600,
    @Schema(description = "사용자 정보")
    val user: AuthUserResponse,
    @Schema(description = "신규 사용자 여부", example = "true")
    val isNewUser: Boolean,
)

@Schema(description = "인증 응답 내 사용자 정보")
data class AuthUserResponse(
    @Schema(description = "사용자 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    val userId: UUID,
    @Schema(description = "이메일", example = "user@example.com")
    val email: String,
    @Schema(description = "닉네임", example = "피클리유저")
    val nickname: String?,
    @Schema(description = "프로필 이미지 URL", example = "https://lh3.googleusercontent.com/a/example")
    val profileImageUrl: String?,
    @Schema(description = "온보딩 완료 여부", example = "false")
    val onboardingCompleted: Boolean,
) {
    companion object {
        fun from(user: User): AuthUserResponse = AuthUserResponse(
            userId = user.userId!!,
            email = user.email,
            nickname = user.nickname,
            profileImageUrl = user.profileImageUrl,
            onboardingCompleted = user.onboardingCompleted,
        )
    }
}
