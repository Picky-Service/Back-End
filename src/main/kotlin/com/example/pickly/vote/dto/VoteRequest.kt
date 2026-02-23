package com.example.pickly.vote.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotNull
import java.util.UUID

@Schema(description = "투표 요청")
data class VoteRequest(
    @Schema(description = "콘텐츠 세트 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    @field:NotNull
    val setId: UUID,

    @Schema(description = "라운드 번호 (월드컵 전용, 밸런스는 null)", example = "16", nullable = true)
    val round: Int? = null,

    @Schema(description = "매치 번호 (월드컵 전용, 밸런스는 null)", example = "1", nullable = true)
    val matchNumber: Int? = null,

    @Schema(description = "승리 아이템 ID", example = "550e8400-e29b-41d4-a716-446655440001")
    @field:NotNull
    val winnerItemId: UUID,

    @Schema(description = "패배 아이템 ID", example = "550e8400-e29b-41d4-a716-446655440002")
    @field:NotNull
    val loserItemId: UUID,
)
