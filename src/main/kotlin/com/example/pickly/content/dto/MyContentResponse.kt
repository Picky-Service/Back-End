package com.example.pickly.content.dto

import com.example.pickly.common.response.PageResponse
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.domain.ContentType
import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant
import java.time.LocalDateTime
import java.util.UUID

@Schema(description = "내 콘텐츠 목록 응답")
data class MyContentResponse(
    @Schema(description = "오늘의 생성 상태")
    val createStatus: CreateStatusResponse,
    @Schema(description = "내 콘텐츠 세트 페이지")
    val sets: PageResponse<MyContentSetResponse>,
)

@Schema(description = "콘텐츠 생성 상태")
data class CreateStatusResponse(
    @Schema(description = "오늘 생성 가능 여부", example = "true")
    val canCreateToday: Boolean,
    @Schema(description = "다음 생성 횟수 초기화 시각 (UTC)")
    val nextResetAt: Instant,
)

@Schema(description = "내 콘텐츠 세트 요약")
data class MyContentSetResponse(
    @Schema(description = "콘텐츠 세트 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    val setId: UUID,
    @Schema(description = "콘텐츠 제목", example = "최고의 한식 월드컵")
    val title: String,
    @Schema(description = "콘텐츠 유형", example = "WORLDCUP")
    val type: ContentType,
    @Schema(description = "콘텐츠 상태", example = "APPROVED")
    val status: ContentStatus,
    @Schema(description = "참여자 수", example = "150")
    val participants: Long,
    @Schema(description = "공유 횟수", example = "30")
    val shareCount: Long,
    @Schema(description = "완주 횟수", example = "80")
    val completionCount: Long,
    @Schema(description = "평균 논쟁 점수 (0.0 ~ 1.0)", example = "0.75")
    val controversyScore: Double,
    @Schema(description = "아이템별 통계")
    val itemStats: List<ItemStatResponse>,
    @Schema(description = "생성 일시")
    val createdAt: LocalDateTime,
)

@Schema(description = "아이템별 통계")
data class ItemStatResponse(
    @Schema(description = "아이템 ID")
    val itemId: UUID,
    @Schema(description = "아이템 텍스트", example = "김치찌개")
    val text: String,
    @Schema(description = "이미지 URL", nullable = true)
    val imageUrl: String?,
    @Schema(description = "승리 횟수", example = "45")
    val winCount: Long,
    @Schema(description = "총 매치업 수", example = "100")
    val totalMatchups: Long,
    @Schema(description = "승률 (0.0 ~ 1.0)", example = "0.45")
    val winRate: Double,
)
