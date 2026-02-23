package com.example.pickly.auth.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

@Schema(description = "Google 로그인 요청")
data class GoogleLoginRequest(
    @Schema(description = "Google ID Token", example = "eyJhbGciOiJSUzI1NiIs...")
    @field:NotBlank(message = "id_token은 필수입니다")
    val idToken: String,
)
