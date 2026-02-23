package com.example.pickly.admin.controller

import com.example.pickly.admin.dto.AdminReportResponse
import com.example.pickly.admin.dto.HandleReportRequest
import com.example.pickly.admin.service.AdminReportService
import com.example.pickly.common.response.ApiResponse
import com.example.pickly.common.response.PageResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "운영자 - 신고 (Admin Report)", description = "운영자 전용 신고 처리 및 사용자 제재 API")
@RestController
@RequestMapping("/api/v1/admin")
class AdminReportController(
    private val adminReportService: AdminReportService,
) {

    @Operation(summary = "신고 대기열 조회", description = "처리 대기 상태(PENDING)인 신고 목록을 페이지네이션으로 조회합니다.")
    @ApiResponses(
        SwaggerApiResponse(responseCode = "200", description = "조회 성공"),
        SwaggerApiResponse(responseCode = "403", description = "ADMIN 권한 필요"),
    )
    @GetMapping("/reports/pending")
    fun getPendingReports(
        @Parameter(description = "페이지 번호 (0-based)", example = "0")
        @RequestParam(defaultValue = "0") page: Int,
        @Parameter(description = "페이지 크기", example = "20")
        @RequestParam(defaultValue = "20") size: Int,
    ): ResponseEntity<ApiResponse<PageResponse<AdminReportResponse>>> {
        val response = adminReportService.getPendingReports(page, size)
        return ResponseEntity.ok(ApiResponse.success(response))
    }

    @Operation(summary = "신고 처리", description = "대기 중인 신고를 처리합니다. RESOLVE(신고 승인) 또는 DISMISS(신고 기각)를 선택합니다.")
    @ApiResponses(
        SwaggerApiResponse(responseCode = "200", description = "처리 성공"),
        SwaggerApiResponse(responseCode = "403", description = "ADMIN 권한 필요"),
        SwaggerApiResponse(responseCode = "404", description = "신고를 찾을 수 없음"),
    )
    @PatchMapping("/reports/{id}")
    fun handleReport(
        @Parameter(description = "신고 ID", example = "550e8400-e29b-41d4-a716-446655440000")
        @PathVariable id: UUID,
        @Valid @RequestBody request: HandleReportRequest,
    ): ResponseEntity<ApiResponse<Unit>> {
        adminReportService.handleReport(id, request.action)
        return ResponseEntity.ok(ApiResponse.success(Unit))
    }

    @Operation(summary = "사용자 제재", description = "특정 사용자를 제재(ban) 처리합니다.")
    @ApiResponses(
        SwaggerApiResponse(responseCode = "200", description = "제재 성공"),
        SwaggerApiResponse(responseCode = "403", description = "ADMIN 권한 필요"),
        SwaggerApiResponse(responseCode = "404", description = "사용자를 찾을 수 없음"),
    )
    @PatchMapping("/users/{id}/ban")
    fun banUser(
        @Parameter(description = "제재 대상 사용자 ID", example = "550e8400-e29b-41d4-a716-446655440000")
        @PathVariable id: UUID,
    ): ResponseEntity<ApiResponse<Unit>> {
        adminReportService.banUser(id)
        return ResponseEntity.ok(ApiResponse.success(Unit))
    }
}
