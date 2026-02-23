package com.example.pickly.admin.dto

import com.example.pickly.report.domain.ReportReason
import com.example.pickly.report.domain.ReportStatus
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import java.time.LocalDateTime
import java.util.UUID

@Schema(description = "신고 처리 요청")
data class HandleReportRequest(
    @Schema(description = "처리 액션 (RESOLVE: 신고 승인, DISMISS: 신고 기각)", example = "RESOLVE", allowableValues = ["RESOLVE", "DISMISS"])
    @field:NotBlank
    val action: String, // RESOLVE or DISMISS
)

@Schema(description = "운영자용 신고 상세 응답")
data class AdminReportResponse(
    @Schema(description = "신고 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    val reportId: UUID,

    @Schema(description = "신고 사유", example = "HATE")
    val reason: ReportReason,

    @Schema(description = "신고 상세 설명", example = "부적절한 콘텐츠입니다")
    val description: String?,

    @Schema(description = "신고 처리 상태", example = "PENDING")
    val status: ReportStatus,

    @Schema(description = "신고 대상 콘텐츠 세트 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    val setId: UUID,

    @Schema(description = "신고자 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    val reporterId: UUID,

    @Schema(description = "신고 접수 시각", example = "2026-01-15T10:30:00")
    val createdAt: LocalDateTime,
)
