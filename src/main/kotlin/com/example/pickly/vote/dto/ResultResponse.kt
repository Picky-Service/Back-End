package com.example.pickly.vote.dto

import com.example.pickly.user.domain.Gender
import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

// --- WorldCup Result ---

@Schema(description = "월드컵 결과 응답")
data class WorldCupResultResponse(
    @Schema(description = "나의 최종 우승 아이템 (미참여 시 null)", nullable = true)
    val myTopPick: PlayItemResponse?,

    @Schema(description = "나의 브래킷(대진표) 결과")
    val myBracket: List<BracketRoundResponse>,

    @Schema(description = "글로벌 랭킹 (전체 사용자 기준 아이템 순위)")
    val globalRanking: List<GlobalRankingItem>,

    @Schema(description = "가장 논쟁이 된 매치업 (50:50에 가장 가까운 대결)", nullable = true)
    val mostControversial: ControversialMatchup?,

    @Schema(description = "국가별 1위 아이템 비교")
    val countryComparison: List<CountryComparisonItem>,

    @Schema(description = "성별별 1위 아이템 비교")
    val genderComparison: List<GenderComparisonItem>,

    @Schema(description = "연령대별 1위 아이템 비교")
    val ageGroupComparison: List<AgeGroupComparisonItem>,

    @Schema(description = "총 참여자 수", example = "5678")
    val totalParticipants: Long,
)

@Schema(description = "글로벌 랭킹 아이템")
data class GlobalRankingItem(
    @Schema(description = "순위", example = "1")
    val rank: Int,

    @Schema(description = "아이템 ID")
    val itemId: UUID,

    @Schema(description = "아이템 텍스트", example = "김치찌개")
    val text: String,

    @Schema(description = "아이템 이미지 URL", nullable = true)
    val imageUrl: String?,

    @Schema(description = "승리 횟수", example = "1234")
    val winCount: Long,

    @Schema(description = "승률 (%)", example = "78.5")
    val winRate: Double,
)

@Schema(description = "논쟁 매치업 (가장 접전인 대결)")
data class ControversialMatchup(
    @Schema(description = "A 아이템")
    val itemA: PlayItemResponse,

    @Schema(description = "B 아이템")
    val itemB: PlayItemResponse,

    @Schema(description = "A 아이템 승리 수", example = "512")
    val itemAWins: Long,

    @Schema(description = "B 아이템 승리 수", example = "498")
    val itemBWins: Long,
)

@Schema(description = "국가별 1위 아이템 비교")
data class CountryComparisonItem(
    @Schema(description = "국가 코드", example = "KR")
    val country: String,

    @Schema(description = "해당 국가 1위 아이템 ID")
    val topPickItemId: UUID,

    @Schema(description = "해당 국가 1위 아이템 텍스트", example = "김치찌개")
    val topPickText: String,
)

// --- Balance Result ---

@Schema(description = "밸런스 게임 상세 결과 응답")
data class BalanceResultDetailResponse(
    @Schema(description = "내가 선택한 아이템 ID (미참여 시 null)", nullable = true)
    val myChoice: UUID?,

    @Schema(description = "A 아이템 결과")
    val itemA: BalanceItemResult,

    @Schema(description = "B 아이템 결과")
    val itemB: BalanceItemResult,

    @Schema(description = "국가별 비율 비교")
    val countryComparison: List<BalanceCountryComparison>,

    @Schema(description = "성별별 비율 비교")
    val genderComparison: List<BalanceGenderComparison>,

    @Schema(description = "연령대별 비율 비교")
    val ageGroupComparison: List<BalanceAgeGroupComparison>,

    @Schema(description = "전체 투표 수", example = "8765")
    val totalVotes: Long,
)

@Schema(description = "밸런스 아이템 결과")
data class BalanceItemResult(
    @Schema(description = "아이템 ID")
    val itemId: UUID,

    @Schema(description = "아이템 텍스트", example = "짜장면")
    val text: String,

    @Schema(description = "투표 수", example = "4567")
    val count: Long,

    @Schema(description = "투표 비율 (%)", example = "52.1")
    val percentage: Double,
)

@Schema(description = "밸런스 게임 국가별 비율 비교")
data class BalanceCountryComparison(
    @Schema(description = "국가 코드", example = "KR")
    val country: String,

    @Schema(description = "A 아이템 선택 비율 (%)", example = "55.3")
    val itemAPercentage: Double,

    @Schema(description = "B 아이템 선택 비율 (%)", example = "44.7")
    val itemBPercentage: Double,
)

// --- Gender Comparison ---

@Schema(description = "성별별 1위 아이템 비교")
data class GenderComparisonItem(
    @Schema(description = "성별")
    val gender: Gender,

    @Schema(description = "해당 성별 1위 아이템 ID")
    val topPickItemId: UUID,

    @Schema(description = "해당 성별 1위 아이템 텍스트", example = "김치찌개")
    val topPickText: String,
)

@Schema(description = "밸런스 게임 성별별 비율 비교")
data class BalanceGenderComparison(
    @Schema(description = "성별")
    val gender: Gender,

    @Schema(description = "A 아이템 선택 비율 (%)", example = "60.2")
    val itemAPercentage: Double,

    @Schema(description = "B 아이템 선택 비율 (%)", example = "39.8")
    val itemBPercentage: Double,
)

// --- Age Group Comparison ---

@Schema(description = "연령대별 1위 아이템 비교")
data class AgeGroupComparisonItem(
    @Schema(description = "연령대 (10, 20, 30, ...)", example = "20")
    val ageGroup: Int,

    @Schema(description = "연령대 라벨", example = "20대")
    val label: String,

    @Schema(description = "해당 연령대 1위 아이템 ID")
    val topPickItemId: UUID,

    @Schema(description = "해당 연령대 1위 아이템 텍스트", example = "김치찌개")
    val topPickText: String,
)

@Schema(description = "밸런스 게임 연령대별 비율 비교")
data class BalanceAgeGroupComparison(
    @Schema(description = "연령대 (10, 20, 30, ...)", example = "20")
    val ageGroup: Int,

    @Schema(description = "연령대 라벨", example = "20대")
    val label: String,

    @Schema(description = "A 아이템 선택 비율 (%)", example = "48.5")
    val itemAPercentage: Double,

    @Schema(description = "B 아이템 선택 비율 (%)", example = "51.5")
    val itemBPercentage: Double,
)

// --- Ranking Result ---

@Schema(description = "랭킹 투표 결과 응답")
data class RankingResultResponse(
    @Schema(description = "나의 순위 목록 (미참여 시 null)", nullable = true)
    val myRanking: List<PlayItemResponse>?,

    @Schema(description = "글로벌 랭킹 (전체 사용자 기준 아이템 순위)")
    val globalRanking: List<GlobalRankingItem>,

    @Schema(description = "총 참여자 수", example = "1234")
    val totalParticipants: Long,

    @Schema(description = "국가별 1위 아이템 비교")
    val countryComparison: List<CountryComparisonItem>,

    @Schema(description = "성별별 1위 아이템 비교")
    val genderComparison: List<GenderComparisonItem>,

    @Schema(description = "연령대별 1위 아이템 비교")
    val ageGroupComparison: List<AgeGroupComparisonItem>,
)
