package com.example.pickly.common.response

import io.swagger.v3.oas.annotations.media.Schema
import org.springframework.data.domain.Page

@Schema(description = "페이지네이션 응답")
data class PageResponse<T : Any>(
    @Schema(description = "데이터 목록")
    val content: List<T>,

    @Schema(description = "현재 페이지 (0-based)", example = "0")
    val page: Int,

    @Schema(description = "페이지 크기", example = "20")
    val size: Int,

    @Schema(description = "전체 데이터 수", example = "150")
    val totalElements: Long,

    @Schema(description = "전체 페이지 수", example = "8")
    val totalPages: Int,
) {
    companion object {
        fun <T : Any> from(page: Page<T>): PageResponse<T> =
            PageResponse(
                content = page.content,
                page = page.number,
                size = page.size,
                totalElements = page.totalElements,
                totalPages = page.totalPages,
            )
    }
}
