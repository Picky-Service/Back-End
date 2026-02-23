package com.example.pickly.share.dto

import com.example.pickly.content.domain.ContentType
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.util.UUID

@Schema(description = "공유 카드 응답")
data class ShareCardResponse(
    @Schema(description = "공유 코드", example = "abc123xyz")
    val shareCode: String,

    @Schema(description = "딥링크 URL", example = "https://pickly.app/t/550e8400-e29b-41d4-a716-446655440000?ref=abc123xyz")
    val deepLink: String,

    @Schema(description = "OG 메타 태그 정보")
    val ogMeta: OgMetaResponse,

    @Schema(description = "콘텐츠 요약 정보")
    val setSummary: ShareSetSummary,
)

@Schema(description = "OG 메타 태그 정보")
data class OgMetaResponse(
    @Schema(description = "OG 제목", example = "최고의 한식 월드컵 - PICKLY")
    val title: String,

    @Schema(description = "OG 설명", example = "당신의 최애 한식은? 지금 투표하세요!")
    val description: String,

    @Schema(description = "OG 이미지 URL", nullable = true)
    val imageUrl: String?,
)

@Schema(description = "공유 콘텐츠 요약 정보")
data class ShareSetSummary(
    @Schema(description = "콘텐츠 세트 ID")
    val setId: UUID,

    @Schema(description = "콘텐츠 타입 (WORLDCUP, BALANCE)")
    val type: ContentType,

    @Schema(description = "콘텐츠 제목", example = "최고의 한식 월드컵")
    val title: String,

    @Schema(description = "카테고리", example = "음식")
    val category: String,
)

@Schema(description = "리퍼럴 트래킹 요청")
data class ReferralTrackRequest(
    @Schema(description = "공유 코드", example = "abc123xyz")
    @field:NotBlank
    @field:Size(min = 8, max = 8)
    val ref: String,

    @Schema(description = "유입 채널(선택)", example = "twitter", nullable = true)
    val channel: String? = null,
)

@Schema(description = "리퍼럴 트래킹 응답")
data class ReferralTrackResponse(
    @Schema(description = "콘텐츠 세트 ID")
    val setId: UUID,

    @Schema(description = "콘텐츠 타입")
    val contentType: ContentType,

    @Schema(description = "공유 코드", example = "abc123xyz")
    val shareCode: String,

    @Schema(description = "채널", example = "twitter", nullable = true)
    val channel: String? = null,
)
