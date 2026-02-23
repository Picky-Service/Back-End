package com.example.pickly.vote.dto

import com.example.pickly.content.domain.ContentType
import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

@Schema(description = "밸런스 게임 플레이 응답")
data class BalancePlayResponse(
    @Schema(description = "콘텐츠 세트 ID")
    val setId: UUID,

    @Schema(description = "콘텐츠 타입", example = "BALANCE")
    val type: ContentType,

    @Schema(description = "콘텐츠 제목", example = "짜장면 vs 짬뽕")
    val title: String,

    @Schema(description = "A 선택지 아이템")
    val itemA: PlayItemResponse,

    @Schema(description = "B 선택지 아이템")
    val itemB: PlayItemResponse,

    @Schema(description = "이미 투표했는지 여부", example = "false")
    val alreadyVoted: Boolean,

    @Schema(description = "투표 결과 (이미 투표한 경우에만 포함, 미투표 시 null)", nullable = true)
    val result: BalanceResultResponse?,
)

@Schema(description = "밸런스 게임 실시간 결과")
data class BalanceResultResponse(
    @Schema(description = "A 아이템 투표 수", example = "234")
    val itemACount: Long,

    @Schema(description = "A 아이템 투표 비율 (%)", example = "54.2")
    val itemAPercentage: Double,

    @Schema(description = "B 아이템 투표 수", example = "198")
    val itemBCount: Long,

    @Schema(description = "B 아이템 투표 비율 (%)", example = "45.8")
    val itemBPercentage: Double,

    @Schema(description = "전체 투표 수", example = "432")
    val totalVotes: Long,

    @Schema(description = "내가 선택한 아이템 ID (미투표 시 null)", nullable = true)
    val myChoiceItemId: UUID?,
)
