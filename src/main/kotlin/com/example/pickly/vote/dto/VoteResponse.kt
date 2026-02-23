package com.example.pickly.vote.dto

import com.example.pickly.content.domain.ContentType
import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

@Schema(description = "투표 응답")
data class VoteResponse(
    @Schema(description = "투표 ID")
    val voteId: UUID,

    @Schema(description = "실시간 집계 결과")
    val realTimeResult: RealTimeResultResponse,
)

@Schema(description = "실시간 투표 집계 결과")
data class RealTimeResultResponse(
    @Schema(description = "콘텐츠 세트 ID")
    val setId: UUID,

    @Schema(description = "콘텐츠 타입 (WORLDCUP, BALANCE)")
    val type: ContentType,

    @Schema(description = "아이템별 투표 결과 목록")
    val items: List<VoteItemResult>,

    @Schema(description = "전체 투표 수", example = "1234")
    val totalVotes: Long,

    @Schema(description = "내가 선택한 아이템 ID")
    val myChoice: UUID,
)

@Schema(description = "아이템별 투표 결과")
data class VoteItemResult(
    @Schema(description = "아이템 ID")
    val itemId: UUID,

    @Schema(description = "아이템 텍스트", example = "짜장면")
    val text: String,

    @Schema(description = "투표 수", example = "567")
    val voteCount: Long,

    @Schema(description = "투표 비율 (%)", example = "45.9")
    val percentage: Double,
)
