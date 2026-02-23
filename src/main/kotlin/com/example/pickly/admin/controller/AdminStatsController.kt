package com.example.pickly.admin.controller

import com.example.pickly.common.response.ApiResponse
import com.example.pickly.stats.service.StatsService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "운영자 - 통계 (Admin Stats)", description = "운영자 전용 통계 재집계 API")
@RestController
@RequestMapping("/api/v1/admin/stats")
class AdminStatsController(
    private val statsService: StatsService,
) {

    @Operation(summary = "전체 통계 재집계", description = "모든 콘텐츠 세트의 통계를 일괄 재집계합니다. 처리 시간이 길 수 있습니다.")
    @ApiResponses(
        SwaggerApiResponse(responseCode = "200", description = "재집계 성공"),
        SwaggerApiResponse(responseCode = "403", description = "ADMIN 권한 필요"),
    )
    @PostMapping("/recalculate")
    fun recalculateAll(): ResponseEntity<ApiResponse<Unit>> {
        statsService.recalculate()
        return ResponseEntity.ok(ApiResponse.success(Unit))
    }

    @Operation(summary = "특정 세트 통계 재집계", description = "지정된 콘텐츠 세트의 통계만 재집계합니다.")
    @ApiResponses(
        SwaggerApiResponse(responseCode = "200", description = "재집계 성공"),
        SwaggerApiResponse(responseCode = "403", description = "ADMIN 권한 필요"),
        SwaggerApiResponse(responseCode = "404", description = "콘텐츠 세트를 찾을 수 없음"),
    )
    @PostMapping("/recalculate/{setId}")
    fun recalculateSet(
        @Parameter(description = "재집계할 콘텐츠 세트 ID", example = "550e8400-e29b-41d4-a716-446655440000")
        @PathVariable setId: UUID,
    ): ResponseEntity<ApiResponse<Unit>> {
        statsService.recalculateSet(setId)
        return ResponseEntity.ok(ApiResponse.success(Unit))
    }
}
