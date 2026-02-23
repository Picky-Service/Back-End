package com.example.pickly.ads.controller

import com.example.pickly.ads.dto.AdAvailabilityResponse
import com.example.pickly.ads.dto.AdImpressionRequest
import com.example.pickly.ads.dto.AdImpressionResponse
import com.example.pickly.ads.service.AdsService
import com.example.pickly.auth.security.CurrentUser
import com.example.pickly.common.response.ApiResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "광고 (Ads)", description = "광고 노출 기록 및 가능 여부 조회 API")
@RestController
@RequestMapping("/api/v1/ads")
class AdsController(
    private val adsService: AdsService,
) {

    @Operation(summary = "광고 노출 기록", description = "광고 노출을 기록합니다. 인터스티셜 광고는 사용자당 하루 5회까지 제한됩니다.")
    @ApiResponses(
        SwaggerApiResponse(responseCode = "200", description = "노출 기록 성공"),
        SwaggerApiResponse(responseCode = "401", description = "인증 필요"),
        SwaggerApiResponse(responseCode = "429", description = "인터스티셜 일일 노출 한도 초과"),
    )
    @PostMapping("/impression")
    fun recordImpression(
        @Parameter(hidden = true) @CurrentUser userId: UUID,
        @Valid @RequestBody request: AdImpressionRequest,
    ): ResponseEntity<ApiResponse<AdImpressionResponse>> {
        val response = adsService.recordImpression(userId, request)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @Operation(summary = "광고 가능 여부 조회", description = "현재 사용자의 광고 노출 가능 여부와 남은 횟수를 조회합니다.")
    @ApiResponses(
        SwaggerApiResponse(responseCode = "200", description = "조회 성공"),
        SwaggerApiResponse(responseCode = "401", description = "인증 필요"),
    )
    @GetMapping("/availability")
    fun getAvailability(
        @Parameter(hidden = true) @CurrentUser userId: UUID,
    ): ResponseEntity<ApiResponse<AdAvailabilityResponse>> {
        val response = adsService.getAvailability(userId)
        return ResponseEntity.ok(ApiResponse.success(response))
    }
}
