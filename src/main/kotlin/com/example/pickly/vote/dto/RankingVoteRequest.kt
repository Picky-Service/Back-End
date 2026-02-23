package com.example.pickly.vote.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.util.UUID

@Schema(description = "랭킹 투표 요청 (순위 매기기)")
data class RankingVoteRequest(
    @Schema(description = "콘텐츠 세트 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    @field:NotNull
    val setId: UUID,

    @Schema(
        description = "순위 순서대로 정렬된 아이템 ID 목록 (1위부터 마지막 순위까지)",
    )
    @field:NotNull
    @field:Size(min = 2, max = 10)
    val rankedItemIds: List<UUID>,
)
