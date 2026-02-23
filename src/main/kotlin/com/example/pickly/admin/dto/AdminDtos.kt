package com.example.pickly.admin.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

@Schema(description = "콘텐츠 반려 요청")
data class RejectRequest(
    @Schema(description = "반려 사유", example = "부적절한 콘텐츠입니다")
    val reason: String,
)

@Schema(description = "금칙어 목록 응답")
data class BannedWordResponse(
    @Schema(description = "등록된 금칙어 목록", example = "[\"욕설1\", \"욕설2\"]")
    val words: List<String>,
)

@Schema(description = "금칙어 추가 요청")
data class AddBannedWordRequest(
    @Schema(description = "추가할 금칙어", example = "욕설")
    @field:NotBlank
    val word: String,
)
