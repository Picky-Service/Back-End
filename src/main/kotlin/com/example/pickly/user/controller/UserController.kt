package com.example.pickly.user.controller

import com.example.pickly.auth.security.CurrentUser
import com.example.pickly.common.response.ApiResponse
import com.example.pickly.user.dto.UpdateProfileRequest
import com.example.pickly.user.dto.UserProfileResponse
import com.example.pickly.user.service.UserService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "사용자 (User)", description = "사용자 프로필 조회 및 수정 API")
@RestController
@RequestMapping("/api/v1/users")
class UserController(
    private val userService: UserService,
) {

    @Operation(
        summary = "내 프로필 조회",
        description = "현재 로그인한 사용자의 프로필 정보를 조회합니다.",
    )
    @SwaggerApiResponse(responseCode = "200", description = "프로필 조회 성공")
    @SwaggerApiResponse(responseCode = "401", description = "인증 필요")
    @GetMapping("/me")
    fun getMyProfile(@CurrentUser userId: UUID): ResponseEntity<ApiResponse<UserProfileResponse>> {
        val response = userService.getMyProfile(userId)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @Operation(
        summary = "프로필 수정",
        description = "현재 로그인한 사용자의 프로필 정보를 수정합니다. 변경할 필드만 전송하면 됩니다.",
    )
    @SwaggerApiResponse(responseCode = "200", description = "프로필 수정 성공")
    @SwaggerApiResponse(responseCode = "400", description = "유효성 검사 실패")
    @SwaggerApiResponse(responseCode = "401", description = "인증 필요")
    @PatchMapping("/me")
    fun updateMyProfile(
        @CurrentUser userId: UUID,
        @Valid @RequestBody request: UpdateProfileRequest,
    ): ResponseEntity<ApiResponse<UserProfileResponse>> {
        val response = userService.updateMyProfile(userId, request)
        return ResponseEntity.ok(ApiResponse.success(response))
    }
}
