package com.example.pickly.content.dto

import com.example.pickly.common.domain.SpiceLevel
import com.example.pickly.content.domain.ContentType
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

@Schema(description = "콘텐츠 세트 생성 요청")
data class CreateContentSetRequest(
    @Schema(description = "콘텐츠 유형", example = "WORLDCUP")
    @field:NotNull
    val type: ContentType,

    @Schema(description = "콘텐츠 제목 (최대 100자)", example = "최고의 한식 월드컵")
    @field:NotBlank
    @field:Size(max = 100)
    val title: String,

    @Schema(description = "카테고리 (최대 50자)", example = "음식")
    @field:NotBlank
    @field:Size(max = 50)
    val category: String,

    @Schema(description = "자극도 수준", example = "MILD")
    @field:NotNull
    val spiceLevel: SpiceLevel,

    @Schema(description = "언어 코드", example = "ko")
    @field:NotBlank
    val language: String,

    @Schema(description = "아이템 목록 (2~16개)")
    @field:Valid
    @field:Size(min = 2, max = 16)
    val items: List<CreateItemRequest>,
)

@Schema(description = "콘텐츠 아이템 생성 요청")
data class CreateItemRequest(
    @Schema(description = "아이템 텍스트 (최대 200자)", example = "김치찌개")
    @field:NotBlank
    @field:Size(max = 200)
    val text: String,

    @Schema(description = "아이템 이미지 URL (선택)", example = "https://example.com/kimchi.jpg")
    @field:Size(max = 500)
    val imageUrl: String? = null,
)
