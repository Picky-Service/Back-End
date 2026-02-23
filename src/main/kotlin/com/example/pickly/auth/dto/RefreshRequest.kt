package com.example.pickly.auth.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

@Schema(description = "토큰 재발급 요청")
data class RefreshRequest(
    @Schema(description = "Refresh Token", example = "550e8400-e29b-41d4-a716-446655440000")
    @field:NotBlank(message = "refresh_token은 필수입니다")
    val refreshToken: String,
)
