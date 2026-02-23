package com.example.pickly.share.controller

import com.example.pickly.auth.security.CurrentUser
import com.example.pickly.common.response.ApiResponse
import com.example.pickly.share.dto.ReferralTrackRequest
import com.example.pickly.share.dto.ReferralTrackResponse
import com.example.pickly.share.service.ShareService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "리퍼럴 (Referral)", description = "공유 링크 유입 추적 API")
@RestController
@RequestMapping("/api/v1/referral")
class ReferralController(
    private val shareService: ShareService,
) {

    @Operation(
        summary = "리퍼럴 유입 추적",
        description = "공유 링크의 ref 파라미터 기반으로 유입을 기록하고 콘텐츠 세트 정보를 반환합니다.",
    )
    @ApiResponses(
        SwaggerApiResponse(responseCode = "200", description = "리퍼럴 추적 성공"),
        SwaggerApiResponse(responseCode = "400", description = "잘못된 공유 코드"),
        SwaggerApiResponse(responseCode = "404", description = "공유 코드 없음"),
    )
    @PostMapping("/track")
    fun trackReferral(
        @Valid @RequestBody request: ReferralTrackRequest,
        @CurrentUser(required = false) userId: UUID?,
    ): ResponseEntity<ApiResponse<ReferralTrackResponse>> {
        val response = shareService.trackReferral(request, userId)
        return ResponseEntity.ok(ApiResponse.success(response))
    }
}
