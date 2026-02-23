package com.example.pickly.user.dto

import com.example.pickly.common.domain.SpiceLevel
import com.example.pickly.user.domain.Gender
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Size

@Schema(description = "프로필 수정 요청 (변경할 필드만 전송)")
data class UpdateProfileRequest(
    @Schema(description = "닉네임 (2~20자)", example = "피클리유저")
    @field:Size(min = 2, max = 20, message = "닉네임은 2~20자까지 가능합니다")
    val nickname: String? = null,
    @Schema(description = "프로필 이미지 URL", example = "https://example.com/profile.jpg")
    val profileImageUrl: String? = null,
    @Schema(description = "언어 코드", example = "ko")
    val language: String? = null,
    @Schema(description = "국가 코드", example = "KR")
    val country: String? = null,
    @Schema(description = "출생 연도", example = "1998")
    @field:Min(value = 1900, message = "올바른 출생 연도를 입력하세요")
    @field:Max(value = 2025, message = "올바른 출생 연도를 입력하세요")
    val birthYear: Int? = null,
    @Schema(description = "성별")
    val gender: Gender? = null,
    @Schema(description = "관심사 목록 (1~3개)", example = "[\"음식\", \"영화\"]")
    @field:Size(min = 1, max = 3, message = "관심사는 1~3개까지 선택 가능합니다")
    val interests: List<String>? = null,
    @Schema(description = "선호 자극도")
    val spiceLevel: SpiceLevel? = null,
)
