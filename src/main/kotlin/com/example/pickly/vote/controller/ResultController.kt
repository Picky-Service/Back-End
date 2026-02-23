package com.example.pickly.vote.controller

import com.example.pickly.auth.security.CurrentUser
import com.example.pickly.common.exception.BusinessException
import com.example.pickly.common.exception.ErrorCode
import com.example.pickly.common.response.ApiResponse
import com.example.pickly.content.domain.ContentType
import com.example.pickly.content.repository.ContentSetRepository
import com.example.pickly.vote.service.ResultService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "결과 (Result)", description = "투표 결과 조회 API")
@RestController
@RequestMapping("/api/v1/sets")
class ResultController(
    private val resultService: ResultService,
    private val contentSetRepository: ContentSetRepository,
) {

    @Operation(
        summary = "결과 조회",
        description = "콘텐츠 타입에 따라 투표 결과를 반환합니다. WORLDCUP: 브래킷, 글로벌 랭킹, 국가별 비교. BALANCE: A/B 투표 비율 및 국가별 비교.",
    )
    @SwaggerApiResponse(responseCode = "200", description = "결과 조회 성공")
    @SwaggerApiResponse(responseCode = "401", description = "인증 필요")
    @SwaggerApiResponse(responseCode = "404", description = "콘텐츠를 찾을 수 없음")
    @GetMapping("/{id}/result")
    fun getResult(
        @Parameter(description = "콘텐츠 세트 ID", required = true)
        @PathVariable id: UUID,
        @CurrentUser userId: UUID,
    ): ResponseEntity<ApiResponse<*>> {
        val contentSet = contentSetRepository.findById(id)
            .orElseThrow { BusinessException(ErrorCode.CONTENT_NOT_FOUND) }

        val result = when (contentSet.type) {
            ContentType.WORLDCUP -> resultService.getWorldCupResult(id, userId)
            ContentType.BALANCE -> resultService.getBalanceResult(id, userId)
            ContentType.RANKING -> resultService.getRankingResult(id, userId)
        }

        return ResponseEntity.ok(ApiResponse.success(result))
    }
}
