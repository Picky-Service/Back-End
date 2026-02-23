package com.example.pickly.report.controller

import com.example.pickly.auth.security.CurrentUser
import com.example.pickly.common.response.ApiResponse
import com.example.pickly.report.dto.ReportRequest
import com.example.pickly.report.dto.ReportResponse
import com.example.pickly.report.service.ReportService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "신고 (Report)", description = "콘텐츠 신고 관련 API")
@RestController
@RequestMapping("/api/v1/reports")
class ReportController(
    private val reportService: ReportService,
) {

    @Operation(summary = "신고 접수", description = "콘텐츠를 신고합니다. 동일 사용자가 같은 콘텐츠를 중복 신고할 수 없으며, 5건 누적 시 콘텐츠가 자동 비공개 처리됩니다.")
    @ApiResponses(
        SwaggerApiResponse(responseCode = "201", description = "신고 접수 성공"),
        SwaggerApiResponse(responseCode = "401", description = "인증 필요"),
        SwaggerApiResponse(responseCode = "409", description = "이미 신고한 콘텐츠 (중복 신고)"),
    )
    @PostMapping
    fun report(
        @Parameter(hidden = true) @CurrentUser userId: UUID,
        @Valid @RequestBody request: ReportRequest,
    ): ResponseEntity<ApiResponse<ReportResponse>> {
        val response = reportService.report(userId, request)
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response))
    }
}
