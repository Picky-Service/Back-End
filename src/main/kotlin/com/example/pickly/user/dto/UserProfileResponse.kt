package com.example.pickly.user.dto

import com.example.pickly.common.domain.SpiceLevel
import com.example.pickly.user.domain.Gender
import com.example.pickly.user.domain.User
import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant
import java.util.UUID

@Schema(description = "사용자 프로필 응답")
data class UserProfileResponse(
    @Schema(description = "사용자 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    val userId: UUID,
    @Schema(description = "이메일", example = "user@example.com")
    val email: String,
    @Schema(description = "닉네임", example = "피클리유저")
    val nickname: String?,
    @Schema(description = "프로필 이미지 URL", example = "https://lh3.googleusercontent.com/a/example")
    val profileImageUrl: String?,
    @Schema(description = "언어 코드", example = "ko")
    val language: String,
    @Schema(description = "국가 코드", example = "KR")
    val country: String?,
    @Schema(description = "출생 연도", example = "1998")
    val birthYear: Int?,
    @Schema(description = "성별")
    val gender: Gender?,
    @Schema(description = "관심사 목록", example = "[\"음식\", \"영화\", \"게임\"]")
    val interests: List<String>,
    @Schema(description = "선호 자극도")
    val spiceLevel: SpiceLevel?,
    @Schema(description = "온보딩 완료 여부", example = "true")
    val onboardingCompleted: Boolean,
    @Schema(description = "연속 활동 일수", example = "5")
    val streakCount: Int,
    @Schema(description = "오늘 남은 콘텐츠 생성 횟수", example = "1")
    val dailyCreateRemaining: Int,
    @Schema(description = "다음 생성 횟수 초기화 시각 (UTC)")
    val nextCreateResetTime: Instant,
) {
    companion object {
        fun from(
            user: User,
            streakCount: Int,
            dailyCreateRemaining: Int,
            nextCreateResetTime: Instant,
        ): UserProfileResponse = UserProfileResponse(
            userId = user.userId!!,
            email = user.email,
            nickname = user.nickname,
            profileImageUrl = user.profileImageUrl,
            language = user.language,
            country = user.country,
            birthYear = user.birthYear,
            gender = user.gender,
            interests = parseInterests(user.interests),
            spiceLevel = user.spiceLevel,
            onboardingCompleted = user.onboardingCompleted,
            streakCount = streakCount,
            dailyCreateRemaining = dailyCreateRemaining,
            nextCreateResetTime = nextCreateResetTime,
        )

        private fun parseInterests(json: String?): List<String> {
            if (json.isNullOrBlank()) return emptyList()
            return json.trim('[', ']')
                .split(",")
                .map { it.trim().trim('"') }
                .filter { it.isNotBlank() }
        }
    }
}
