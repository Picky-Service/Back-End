package com.example.pickly.feed.dto

import com.example.pickly.content.domain.ContentSet
import com.example.pickly.content.domain.ContentType
import com.example.pickly.feed.domain.FeedSectionType
import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

@Schema(description = "홈 피드 응답")
data class FeedResponse(
    @Schema(description = "피드 섹션 목록 (오늘의 월드컵, 핫한 논쟁, 급상승 등)")
    val sections: List<FeedSectionResponse>,
)

@Schema(description = "피드 섹션 정보")
data class FeedSectionResponse(
    @Schema(description = "섹션 타입 (TODAYS_WORLDCUP, HOT_DEBATE, TRENDING, CATEGORY 등)")
    val sectionType: FeedSectionType,

    @Schema(description = "섹션 제목", example = "오늘의 월드컵")
    val title: String,

    @Schema(description = "섹션 내 콘텐츠 아이템 목록")
    val items: List<FeedItemResponse>,
)

@Schema(description = "피드 콘텐츠 아이템")
data class FeedItemResponse(
    @Schema(description = "콘텐츠 세트 ID")
    val setId: UUID,

    @Schema(description = "콘텐츠 타입 (WORLDCUP, BALANCE)")
    val type: ContentType,

    @Schema(description = "콘텐츠 제목", example = "최고의 한식 월드컵")
    val title: String,

    @Schema(description = "카테고리", example = "음식")
    val category: String,

    @Schema(description = "썸네일 이미지 URL", nullable = true)
    val thumbnailUrl: String?,

    @Schema(description = "참여자 수", example = "1234")
    val participantsCount: Long,

    @Schema(description = "논쟁 점수 (0.0~1.0, 1에 가까울수록 논쟁적)", example = "0.85")
    val controversyScore: Double,
) {
    companion object {
        fun from(
            contentSet: ContentSet,
            participantsCount: Long = 0,
            controversyScore: Double = 0.0,
        ): FeedItemResponse = FeedItemResponse(
            setId = contentSet.setId!!,
            type = contentSet.type,
            title = contentSet.title,
            category = contentSet.category,
            thumbnailUrl = contentSet.items.minByOrNull { it.position }?.imageUrl,
            participantsCount = participantsCount,
            controversyScore = controversyScore,
        )
    }
}
