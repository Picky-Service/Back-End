package com.example.pickly.auth.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

@Schema(description = "로그아웃 요청")
data class LogoutRequest(
    @Schema(description = "무효화할 Refresh Token", example = "550e8400-e29b-41d4-a716-446655440000")
    @field:NotBlank(message = "refresh_token은 필수입니다")
    val refreshToken: String,
)
