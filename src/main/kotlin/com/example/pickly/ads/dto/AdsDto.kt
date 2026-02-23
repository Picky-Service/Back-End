package com.example.pickly.ads.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotNull
import java.util.UUID

@Schema(description = "광고 유형")
enum class AdType {
    @Schema(description = "배너 광고")
    BANNER,

    @Schema(description = "인터스티셜 (전면) 광고")
    INTERSTITIAL,

    @Schema(description = "네이티브 광고")
    NATIVE,
}

@Schema(description = "광고 노출 기록 요청")
data class AdImpressionRequest(
    @Schema(description = "광고 유형", example = "INTERSTITIAL")
    @field:NotNull
    val adType: AdType,

    @Schema(description = "광고 노출 위치 (선택)", example = "round_transition")
    val placement: String? = null,

    @Schema(description = "관련 콘텐츠 세트 ID (선택)", example = "550e8400-e29b-41d4-a716-446655440000")
    val setId: UUID? = null,
)

@Schema(description = "광고 노출 기록 응답")
data class AdImpressionResponse(
    @Schema(description = "노출 기록 성공 여부", example = "true")
    val recorded: Boolean,
)

@Schema(description = "광고 가능 여부 응답")
data class AdAvailabilityResponse(
    @Schema(description = "오늘 인터스티셜 광고 노출 횟수", example = "3")
    val interstitialToday: Long,

    @Schema(description = "오늘 남은 인터스티셜 광고 노출 가능 횟수", example = "2")
    val interstitialRemaining: Long,

    @Schema(description = "인터스티셜 광고 노출 가능 여부", example = "true")
    val canShowInterstitial: Boolean,
)
