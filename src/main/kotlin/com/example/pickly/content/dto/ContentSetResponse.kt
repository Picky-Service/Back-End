package com.example.pickly.content.dto

import com.example.pickly.common.domain.SpiceLevel
import com.example.pickly.content.domain.ContentSet
import com.example.pickly.content.domain.ContentStatus
import com.example.pickly.content.domain.ContentType
import com.example.pickly.content.domain.Item
import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime
import java.util.UUID

@Schema(description = "콘텐츠 세트 상세 응답")
data class ContentSetResponse(
    @Schema(description = "콘텐츠 세트 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    val setId: UUID,
    @Schema(description = "콘텐츠 유형", example = "WORLDCUP")
    val type: ContentType,
    @Schema(description = "콘텐츠 제목", example = "최고의 한식 월드컵")
    val title: String,
    @Schema(description = "카테고리", example = "음식")
    val category: String,
    @Schema(description = "자극도 수준", example = "MILD")
    val spiceLevel: SpiceLevel,
    @Schema(description = "언어 코드", example = "ko")
    val language: String,
    @Schema(description = "콘텐츠 상태", example = "APPROVED")
    val status: ContentStatus,
    @Schema(description = "생성자 사용자 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    val createdBy: UUID,
    @Schema(description = "아이템 목록")
    val items: List<ItemResponse>,
    @Schema(description = "생성 일시")
    val createdAt: LocalDateTime,
) {
    companion object {
        fun from(contentSet: ContentSet): ContentSetResponse = ContentSetResponse(
            setId = contentSet.setId!!,
            type = contentSet.type,
            title = contentSet.title,
            category = contentSet.category,
            spiceLevel = contentSet.spiceLevel,
            language = contentSet.language,
            status = contentSet.status,
            createdBy = contentSet.createdBy,
            items = contentSet.items.sortedBy { it.position }.map { ItemResponse.from(it) },
            createdAt = contentSet.createdAt,
        )
    }
}

@Schema(description = "콘텐츠 아이템 응답")
data class ItemResponse(
    @Schema(description = "아이템 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    val itemId: UUID,
    @Schema(description = "아이템 텍스트", example = "김치찌개")
    val text: String,
    @Schema(description = "아이템 이미지 URL", example = "https://example.com/kimchi.jpg")
    val imageUrl: String?,
    @Schema(description = "아이템 순서 (0부터 시작)", example = "0")
    val position: Int,
) {
    companion object {
        fun from(item: Item): ItemResponse = ItemResponse(
            itemId = item.itemId!!,
            text = item.text,
            imageUrl = item.imageUrl,
            position = item.position,
        )
    }
}
