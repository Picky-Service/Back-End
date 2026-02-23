package com.example.pickly.vote.dto

import com.example.pickly.content.domain.ContentType
import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

@Schema(description = "랭킹 투표 플레이 응답")
data class RankingPlayResponse(
    @Schema(description = "콘텐츠 세트 ID")
    val setId: UUID,

    @Schema(description = "콘텐츠 타입", example = "RANKING")
    val type: ContentType,

    @Schema(description = "콘텐츠 제목", example = "최고의 프로그래밍 언어 순위")
    val title: String,

    @Schema(description = "참여 아이템 목록 (5~10개, 셔플됨)")
    val items: List<PlayItemResponse>,

    @Schema(description = "이미 투표했는지 여부", example = "false")
    val alreadyVoted: Boolean,
)
