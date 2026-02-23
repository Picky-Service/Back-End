package com.example.pickly.vote.dto

import com.example.pickly.content.domain.ContentType
import com.example.pickly.content.domain.Item
import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

@Schema(description = "월드컵 플레이 응답")
data class WorldCupPlayResponse(
    @Schema(description = "콘텐츠 세트 ID")
    val setId: UUID,

    @Schema(description = "콘텐츠 타입", example = "WORLDCUP")
    val type: ContentType,

    @Schema(description = "콘텐츠 제목", example = "최고의 한식 월드컵")
    val title: String,

    @Schema(description = "총 라운드 수 (16강=4, 8강=3 등)", example = "4")
    val totalRounds: Int,

    @Schema(description = "총 매치 수 (16강 토너먼트 = 15)", example = "15")
    val totalMatches: Int,

    @Schema(description = "참여 아이템 목록 (16개)")
    val items: List<PlayItemResponse>,

    @Schema(description = "1라운드(16강) 초기 매치업 목록")
    val initialMatchups: List<MatchupResponse>,
)

@Schema(description = "플레이 아이템 정보")
data class PlayItemResponse(
    @Schema(description = "아이템 ID")
    val itemId: UUID,

    @Schema(description = "아이템 텍스트", example = "김치찌개")
    val text: String,

    @Schema(description = "아이템 이미지 URL", nullable = true)
    val imageUrl: String?,

    @Schema(description = "아이템 위치 (순서)", example = "1")
    val position: Int,
) {
    companion object {
        fun from(item: Item): PlayItemResponse = PlayItemResponse(
            itemId = item.itemId!!,
            text = item.text,
            imageUrl = item.imageUrl,
            position = item.position,
        )
    }
}

@Schema(description = "매치업 정보 (1대1 대결)")
data class MatchupResponse(
    @Schema(description = "매치 번호", example = "1")
    val matchNumber: Int,

    @Schema(description = "A 아이템")
    val itemA: PlayItemResponse,

    @Schema(description = "B 아이템")
    val itemB: PlayItemResponse,
)

@Schema(description = "월드컵 브래킷(대진표) 응답")
data class BracketResponse(
    @Schema(description = "라운드별 대진표 목록")
    val rounds: List<BracketRoundResponse>,
)

@Schema(description = "브래킷 라운드 정보")
data class BracketRoundResponse(
    @Schema(description = "라운드 번호 (16=16강, 8=8강, 4=준결승, 2=결승)", example = "16")
    val round: Int,

    @Schema(description = "해당 라운드의 매치 목록")
    val matches: List<BracketMatchResponse>,
)

@Schema(description = "브래킷 매치 정보")
data class BracketMatchResponse(
    @Schema(description = "매치 번호", example = "1")
    val matchNumber: Int,

    @Schema(description = "A 아이템")
    val itemA: PlayItemResponse,

    @Schema(description = "B 아이템")
    val itemB: PlayItemResponse,

    @Schema(description = "승자 아이템 ID (아직 플레이하지 않은 매치는 null)", nullable = true)
    val winnerId: UUID?,

    @Schema(description = "라운드 번호", example = "16")
    val round: Int,
)
