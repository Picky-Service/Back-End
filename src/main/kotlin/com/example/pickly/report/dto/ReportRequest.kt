package com.example.pickly.report.dto

import com.example.pickly.report.domain.ReportReason
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.util.UUID

@Schema(description = "신고 접수 요청")
data class ReportRequest(
    @Schema(description = "신고 대상 콘텐츠 세트 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    @field:NotNull
    val setId: UUID,

    @Schema(description = "신고 사유", example = "HATE")
    @field:NotNull
    val reason: ReportReason,

    @Schema(description = "신고 상세 설명 (선택)", example = "부적절한 콘텐츠입니다", maxLength = 500)
    @field:Size(max = 500)
    val description: String? = null,
)
