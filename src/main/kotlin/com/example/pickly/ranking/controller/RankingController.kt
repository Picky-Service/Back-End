package com.example.pickly.ranking.controller

import com.example.pickly.auth.security.CurrentUser
import com.example.pickly.common.response.ApiResponse
import com.example.pickly.content.domain.ContentType
import com.example.pickly.ranking.dto.RankingResponse
import com.example.pickly.ranking.service.RankingService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "랭킹 (Ranking)", description = "콘텐츠 랭킹 조회 API")
@RestController
@RequestMapping("/api/v1/rankings")
class RankingController(
    private val rankingService: RankingService,
) {

    @Operation(
        summary = "랭킹 조회",
        description = "기간, 정렬 기준, 카테고리, 콘텐츠 타입 등 다양한 조건으로 콘텐츠 랭킹을 조회합니다. 인증 없이도 사용 가능합니다.",
    )
    @SwaggerApiResponse(responseCode = "200", description = "랭킹 조회 성공")
    @GetMapping
    fun getRankings(
        @CurrentUser(required = false) userId: UUID?,
        @Parameter(description = "기간 필터 (all, daily, weekly, monthly)", example = "all")
        @RequestParam(defaultValue = "all") period: String,
        @Parameter(description = "정렬 기준 (popular, trending, controversial)", example = "popular")
        @RequestParam(defaultValue = "popular") sort: String,
        @Parameter(description = "카테고리 필터", example = "음식")
        @RequestParam(required = false) category: String?,
        @Parameter(description = "콘텐츠 타입 필터 (WORLDCUP, BALANCE)", example = "WORLDCUP")
        @RequestParam(required = false) type: ContentType?,
        @Parameter(description = "페이지 번호 (0부터 시작)", example = "0")
        @RequestParam(defaultValue = "0") page: Int,
        @Parameter(description = "페이지 크기", example = "20")
        @RequestParam(defaultValue = "20") size: Int,
    ): ResponseEntity<ApiResponse<RankingResponse>> {
        val response = rankingService.getRankings(period, sort, category, type, page, size)
        return ResponseEntity.ok(ApiResponse.success(response))
    }
}
