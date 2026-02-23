package com.example.pickly.ranking.dto

import com.example.pickly.content.domain.ContentType
import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

@Schema(description = "랭킹 조회 응답")
data class RankingResponse(
    @Schema(description = "조회 기간", example = "all")
    val period: String,

    @Schema(description = "정렬 기준", example = "popular")
    val sortBy: String,

    @Schema(description = "랭킹 아이템 목록")
    val items: List<RankingItemResponse>,

    @Schema(description = "현재 페이지 번호", example = "0")
    val page: Int,

    @Schema(description = "전체 페이지 수", example = "5")
    val totalPages: Int,
)

@Schema(description = "랭킹 아이템 정보")
data class RankingItemResponse(
    @Schema(description = "순위", example = "1")
    val rank: Int,

    @Schema(description = "콘텐츠 세트 ID")
    val setId: UUID,

    @Schema(description = "콘텐츠 제목", example = "최고의 한식 월드컵")
    val title: String,

    @Schema(description = "콘텐츠 타입 (WORLDCUP, BALANCE)")
    val type: ContentType,

    @Schema(description = "랭킹 점수", example = "95.5")
    val score: Double,

    @Schema(description = "참여자 수", example = "5678")
    val participants: Long,

    @Schema(description = "논쟁 점수 (0.0~1.0)", example = "0.72")
    val controversyScore: Double,

    @Schema(description = "썸네일 이미지 URL", nullable = true)
    val thumbnailUrl: String?,
)
