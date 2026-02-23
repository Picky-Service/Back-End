package com.example.pickly.report.dto

import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

@Schema(description = "신고 접수 응답")
data class ReportResponse(
    @Schema(description = "생성된 신고 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    val reportId: UUID,

    @Schema(description = "처리 결과 메시지", example = "신고가 접수되었습니다")
    val message: String,
)
