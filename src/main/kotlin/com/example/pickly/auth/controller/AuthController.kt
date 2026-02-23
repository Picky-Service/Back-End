package com.example.pickly.auth.controller

import com.example.pickly.auth.dto.AuthResponse
import com.example.pickly.auth.dto.GoogleLoginRequest
import com.example.pickly.auth.dto.LogoutRequest
import com.example.pickly.auth.dto.RefreshRequest
import com.example.pickly.auth.service.AuthService
import com.example.pickly.common.response.ApiResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "인증 (Auth)", description = "Google 소셜 로그인, 토큰 관리 API")
@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val authService: AuthService,
) {

    @Operation(
        summary = "Google 로그인",
        description = "Google ID Token으로 로그인/회원가입 후 Access Token과 Refresh Token을 발급합니다.",
        security = [SecurityRequirement(name = "")],
    )
    @SwaggerApiResponse(responseCode = "200", description = "로그인 성공")
    @SwaggerApiResponse(responseCode = "400", description = "유효하지 않은 Google 토큰")
    @PostMapping("/google")
    fun googleLogin(
        @Valid @RequestBody request: GoogleLoginRequest,
        httpRequest: HttpServletRequest,
    ): ResponseEntity<ApiResponse<AuthResponse>> {
        val acceptLanguage = httpRequest.getHeader("Accept-Language")
        val countryHeader = httpRequest.getHeader("CF-IPCountry")
            ?: httpRequest.getHeader("X-Forwarded-Country")
        val response = authService.googleLogin(request.idToken, acceptLanguage, countryHeader)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @Operation(
        summary = "토큰 재발급",
        description = "Refresh Token으로 새로운 Access Token과 Refresh Token을 발급합니다. 기존 Refresh Token은 무효화됩니다.",
        security = [SecurityRequirement(name = "")],
    )
    @SwaggerApiResponse(responseCode = "200", description = "토큰 재발급 성공")
    @SwaggerApiResponse(responseCode = "401", description = "유효하지 않거나 만료된 Refresh Token")
    @PostMapping("/refresh")
    fun refresh(@Valid @RequestBody request: RefreshRequest): ResponseEntity<ApiResponse<AuthResponse>> {
        val response = authService.refresh(request.refreshToken)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @Operation(
        summary = "로그아웃",
        description = "Refresh Token을 무효화하여 로그아웃합니다.",
    )
    @SwaggerApiResponse(responseCode = "204", description = "로그아웃 성공")
    @SwaggerApiResponse(responseCode = "401", description = "인증 필요")
    @DeleteMapping("/logout")
    fun logout(@Valid @RequestBody request: LogoutRequest): ResponseEntity<Void> {
        authService.logout(request.refreshToken)
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build()
    }
}
